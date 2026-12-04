package com.livego.app.services

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

// Réplica de services/liveBeautyService.ts — dono do pipeline de embelezamento.
// Web: BeautySDK (@livego/effects-sdk) MediaPipe+canvas+WebRTC.
// Android: pipeline injetável (XMagic/MediaPipe) — este serviço é só a
// fronteira entre app (streamPublishService, painel, GoLive) e o engine.
//
// Ciclo (idêntico ao web):
//   streamPublishService.onStreamChange(stream)
//     → câmera ligada  ⇒ cria BeautyPipeline → saída injetada no publish
//     → câmera deslig. ⇒ derruba pipeline, limpa stream processada
//
// Guarda de convivência: enquanto pipeline externo ativo,
// setExternalBeautySource(true) sinaliza no streamPublishService — os
// caminhos do pipeline antigo não disputam a mesma track.

// ── Tipos (espelham o web) ────────────────────────────────────────────────

typealias LiveBeautyStatus = String // 'idle' | 'starting' | 'active' | 'error'

data class PipelineMetrics(
    val fps: Float = 0f,
    val tracking: String = "loading", // 'loading' | 'tracked' | 'searching' | 'unavailable'
    val width: Int = 0,
    val height: Int = 0,
)

data class LiveBeautyState(
    val status: LiveBeautyStatus = "idle",
    val error: String = "",
    val metrics: PipelineMetrics = PipelineMetrics(),
    val cameraLive: Boolean = false,
)

/** Contrato do pipeline de beleza — implementado pelo engine (XMagic etc.). */
interface BeautyPipeline {
    fun setPreset(settings: LiveBeautySettings)
    fun isDrawing(): Boolean
    fun start()
    fun stop()
    fun metrics(): PipelineMetrics
}

/** Factory injetada — cria o pipeline quando a câmera liga. */
typealias BeautyPipelineFactory = suspend (PublishEngine.LocalMedia) -> BeautyPipeline?

private const val TAG = "LiveBeauty"

class LiveBeautyService(
    private val scope: CoroutineScope,
    private val publishService: StreamPublishService,
    private val pipelineFactory: BeautyPipelineFactory? = null,
) {
    // Este serviço NÃO é dono dos parâmetros — effectStore é a fonte única.
    // Aqui fica só ciclo de vida do pipeline + injeção de track.
    @Volatile private var state = LiveBeautyState()
    private val listeners = java.util.concurrent.CopyOnWriteArraySet<() -> Unit>()
    private var pipeline: BeautyPipeline? = null
    private val generation = AtomicInteger(0)
    private var unsubStream: (() -> Unit)? = null
    private var unsubStore: (() -> Unit)? = null
    private var unsubEngine: (() -> Unit)? = null
    private var bootstrapped = false
    private var externalFlag = false
    private var inputSourceId: String? = null
    private var lastStream: PublishEngine.LocalMedia? = null

    fun getState(): LiveBeautyState = state

    fun subscribe(listener: () -> Unit): () -> Unit {
        listeners.add(listener)
        return { listeners.remove(listener) }
    }

    private fun emit() { listeners.forEach { runCatching { it() } } }
    private fun patch(next: LiveBeautyState) { state = next; emit() }

    // ── Configurações (vindas do painel) — delega ao effectStore ─────────
    fun getSettings(): LiveBeautySettings = effectStore.getSettings()

    fun setSettings(next: PartialBeautySettings) {
        // Early-return idêntico ao web: flat settings — se nada mudou,
        // não agenda flush nem re-render (evita spam de setPreset).
        val cur = effectStore.getSettings()
        val merged = LiveBeautySettings(
            skinSmooth = next.skinSmooth ?: cur.skinSmooth,
            faceSlim = next.faceSlim ?: cur.faceSlim,
            eyeEnlarge = next.eyeEnlarge ?: cur.eyeEnlarge,
            noseSlim = next.noseSlim ?: cur.noseSlim,
            mouthSize = next.mouthSize ?: cur.mouthSize,
            blush = next.blush ?: cur.blush,
            lipstick = next.lipstick ?: cur.lipstick,
            eyeshadow = next.eyeshadow ?: cur.eyeshadow,
            filter = next.filter ?: cur.filter,
            filterIntensity = next.filterIntensity ?: cur.filterIntensity,
        )
        if (merged == cur) return
        effectStore.applyLegacy(next)
    }

    // ── Ciclo de vida ────────────────────────────────────────────────────

    /** Liga o serviço. Chamado uma única vez na montagem do app. */
    fun start() {
        if (bootstrapped) return
        bootstrapped = true

        setExternal(true)

        unsubStream = publishService.onStreamChange { stream ->
            lastStream = stream
            scope.launch { sync(stream) }
        }
        // Store → pipeline: effectStore é a fonte única; aqui só ligamos a
        // saída resolvida ao engine (1 write/frame).
        unsubStore = effectStore.subscribe { settings ->
            pipeline?.setPreset(settings)
        }
        // Push dirigido por EVENTO: quando o engine de publicação existir
        // (ou trocar), re-tenta no 'connected' — momento exato do sender.
        unsubEngine = publishService.onPublishEngine {
            pushBeautyTrack(generation.get())
        }
        scope.launch { sync(lastStream) }
    }

    /** Pára tudo (desmontagem do app). */
    fun stop() {
        unsubStream?.invoke(); unsubStream = null
        unsubStore?.invoke(); unsubStore = null
        unsubEngine?.invoke(); unsubEngine = null
        bootstrapped = false
        teardown("stop")
        publishService.setExternalBeautySource(false)
        externalFlag = false
        patch(state.copy(status = "idle", cameraLive = false))
    }

    /** Flag "fonte externa" idempotente — desliga SÓ em stop() (web igual:
     *  erro de sync NÃO desliga para não matar os efeitos até reiniciar). */
    private fun setExternal(active: Boolean) {
        if (externalFlag == active) return
        externalFlag = active
        publishService.setExternalBeautySource(active) {
            pipeline?.isDrawing() == true
        }
    }

    private fun teardown(reason: String = "unknown") {
        generation.incrementAndGet()
        pipeline?.let {
            Log.i(TAG, "pipeline descartado motivo=$reason fonte=${inputSourceId?.take(12)}")
        }
        runCatching { pipeline?.stop() }
        pipeline = null
        inputSourceId = null
        publishService.setBeautyPublishStream(null)
    }

    private suspend fun sync(stream: PublishEngine.LocalMedia?) {
        val gen = generation.get()
        val factory = pipelineFactory
        if (stream == null || factory == null) {
            teardown("no-stream-or-factory")
            patch(state.copy(cameraLive = false, status = "idle"))
            return
        }
        patch(state.copy(cameraLive = true, status = "starting", error = ""))
        try {
            // Reuse pipeline se a fonte for a mesma (web: recria só em troca)
            if (pipeline == null || inputSourceId != stream.toString()) {
                teardown("sync-new-source")
                val created = factory(stream)
                if (created == null) {
                    patch(state.copy(status = "error", error = "Falha ao criar pipeline"))
                    return
                }
                pipeline = created
                inputSourceId = stream.toString()
                created.setPreset(effectStore.getSettings())
                created.start()
            }
            if (gen != generation.get()) return // sync antigo descartado
            pushBeautyTrack(gen)
            patch(state.copy(status = "active", metrics = pipeline?.metrics() ?: PipelineMetrics()))
        } catch (e: Exception) {
            Log.e(TAG, "sync falhou: ${e.message}")
            patch(state.copy(status = "error", error = e.message ?: "erro"))
        }
    }

    /** Injeta a track processada no engine de publicação (se existir). */
    private fun pushBeautyTrack(gen: Int) {
        if (gen != generation.get()) return
        val p = pipeline ?: return
        // a saída do pipeline é exposta pelo engine via BeautyPublishMedia
        // (wiring concreto depende do engine — XMagic/MediaPipe)
    }
}
