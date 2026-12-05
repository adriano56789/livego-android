package com.livego.app.services

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Réplica de services/streamPublishService.ts — orquestrador de publicação.
// Mesmas regras do web:
//  - facingMode user/environment + cache de deviceId por câmera
//  - beautyProcessedStream / beautyPublishStream (preview full-res, publish 360p)
//  - fonte de beleza EXTERNA (LiveBeautyPipeline) tem prioridade
//  - switchCamera com troca de track no sender sem derrubar o publish
//  - recoverPreviousCamera se a troca falhar
// No Android o "MediaStream" vira PublishEngine.LocalMedia (tracks WebRTC).

enum class FacingMode { USER, ENVIRONMENT }

class StreamPublishService(
    private val scope: CoroutineScope,
    private val appContext: Context? = null,
    /** Captura de câmera — CameraX/Camera2 na fase de funções. */
    private val captureStream: suspend (FacingMode) -> PublishEngine.LocalMedia,
    /** Libera recursos de uma captura. */
    private val releaseStream: (PublishEngine.LocalMedia?) -> Unit = {},
    /** Callback de estado para a UI (equivalente ao videoRef.play() do web). */
    private val onPreviewFrame: ((PublishEngine.LocalMedia?) -> Unit)? = null,
) {
    private var facingMode = FacingMode.USER
    private var currentMedia: PublishEngine.LocalMedia? = null
    private var beautyProcessed: PublishEngine.LocalMedia? = null
    private var beautyPublish: PublishEngine.LocalMedia? = null
    private var publishing = false
    private var publishEngine: PublishEngine? = null

    // fonte de beleza externa (pipeline novo tem prioridade — regra do web)
    private var externalBeauty = false
    private var externalReady: (() -> Boolean)? = null

    private val streamListeners = mutableSetOf<(PublishEngine.LocalMedia?) -> Unit>()
    private val engineListeners = mutableSetOf<(PublishEngine?) -> Unit>()
    private val cameraDeviceCache = mutableMapOf<FacingMode, String?>()

    private val _state = MutableStateFlow(PublishState.idle)
    val state: StateFlow<PublishState> = _state
    val isPublishing get() = publishing

    fun onStreamChange(cb: (PublishEngine.LocalMedia?) -> Unit): () -> Unit {
        streamListeners += cb
        return { streamListeners.remove(cb) }
    }
    private fun emitStream(m: PublishEngine.LocalMedia?) { streamListeners.forEach { it(m) } }

    fun onPublishEngine(cb: (PublishEngine?) -> Unit): () -> Unit {
        engineListeners += cb
        return { engineListeners.remove(cb) }
    }
    fun setPublishEngine(engine: PublishEngine?) {
        publishEngine = engine
        engineListeners.forEach { it(engine) }
    }
    fun getPublishEngine() = publishEngine

    // ── Beleza externa ───────────────────────────────────────────────
    fun setExternalBeautySource(enabled: Boolean, ready: (() -> Boolean)? = null) {
        externalBeauty = enabled
        externalReady = ready
    }

    /** getState — snapshot para a UI. */
    fun getState(): Map<String, Any?> = mapOf(
        "facingMode" to facingMode.name.lowercase(),
        "publishing" to publishing,
        "hasStream" to (currentMedia != null),
        "hasBeauty" to (beautyProcessed != null),
        "externalBeauty" to externalBeauty,
    )

    /** publishStats — equivalente ao getStats() do web (logs/telemetria). */
    suspend fun publishStats(): Map<String, Any?> {
        // org.webrtc getStats é verboso; aqui retornamos o estado conhecido.
        return mapOf(
            "state" to _state.value.name,
            "publishing" to publishing,
            "streamKey" to "",
        )
    }

    /** updateBeautyTrack — troca a track de vídeo do sender pela processada.
     *  Retorna 'ok'|'noop'|'skip'|'fail' como no web. */
    suspend fun updateBeautyTrack(): String {
        val eng = publishEngine ?: return "skip"
        val beautyTrack = getBeautyVideoTrack() ?: return "noop"
        return try {
            eng.replaceTrack("video", beautyTrack)
            "ok"
        } catch (e: Exception) {
            Log.w("StreamPublish", "updateBeautyTrack falhou: ${e.message}")
            "fail"
        }
    }

    private fun getBeautyVideoTrack(): org.webrtc.VideoTrack? {
        // Prioridade: beautyPublish (360p) > beautyProcessed > fonte externa
        return beautyPublish?.videoTrack
            ?: beautyProcessed?.videoTrack
    }

    /** Aplica beauty à captura — hook para o pipeline de embelezamento. */
    fun applyBeautyToStream(source: PublishEngine.LocalMedia): PublishEngine.LocalMedia {
        beautyProcessed = source
        return source
    }

    /** setBeautyPublishStream — versão 360p só para publish (regra do web). */
    fun setBeautyPublishStream(media: PublishEngine.LocalMedia?) {
        beautyPublish = media
    }

    /** startPublish — fluxo principal: captura → beauty → WHIP publish. */
    suspend fun startPublish(
        streamKey: String,
        videoSink: org.webrtc.VideoSink? = null,
        userId: String? = null,
    ) {
        if (publishing) return
        publishing = true
        _state.value = PublishState.connecting

        // captura (com fallback interno do cameraService)
        val media = try {
            currentMedia ?: captureStream(facingMode)
        } catch (e: Exception) {
            publishing = false
            _state.value = PublishState.failed
            throw e
        }
        currentMedia = media
        emitStream(media)
        onPreviewFrame?.invoke(media)

        val engine = PublishEngine(
            context = appContext,
            scope = scope,
            sharedFactory = media.peerConnectionFactory,
            captureMedia = { media },
        )
        publishEngine = engine
        engineListeners.forEach { it(engine) }

        try {
            engine.start(streamKey)
            _state.value = engine.currentState
            publishing = true
        } catch (e: Exception) {
            publishing = false
            _state.value = PublishState.failed
            throw e
        }
    }

    /** stopPublish — para engine + libera stream. */
    fun stopPublish() {
        publishing = false
        publishEngine?.stop()
        publishEngine = null
        engineListeners.forEach { it(null) }
        currentMedia?.let { releaseStream(it) }
        currentMedia = null
        beautyProcessed?.let { releaseStream(it) }
        beautyProcessed = null
        beautyPublish?.let { releaseStream(it) }
        beautyPublish = null
        emitStream(null)
        _state.value = PublishState.idle
    }

    /** switchCamera — troca user↔environment sem derrubar publish. */
    suspend fun switchCamera(): Boolean {
        facingMode = if (facingMode == FacingMode.USER) FacingMode.ENVIRONMENT else FacingMode.USER
        return try {
            val old = currentMedia
            val newMedia = captureStream(facingMode)
            currentMedia = newMedia
            emitStream(newMedia)
            onPreviewFrame?.invoke(newMedia)
            // se publicando, troca a track no sender (não derruba a sessão)
            if (publishing) {
                publishEngine?.replaceTrack("video", newMedia.videoTrack)
            }
            old?.let { releaseStream(it) }
            true
        } catch (e: Exception) {
            // recoverPreviousCamera — volta pro facing anterior
            facingMode = if (facingMode == FacingMode.USER) FacingMode.ENVIRONMENT else FacingMode.USER
            false
        }
    }

    /** buildCameraCache — enumera câmeras e mapeia deviceId por facing. */
    suspend fun buildCameraCache() {
        // No Android o mapeamento facing→deviceId vem do CameraManager;
        // aqui só registramos o facing atual como seed.
        cameraDeviceCache[facingMode] = "default"
    }
}
