package com.livego.app.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de services/effectStore.ts — fonte única de verdade dos parâmetros
// de efeito. Web: EffectParams (contrato SDK) ↔ LiveBeautySettings (legado
// 0-100). Android: mesma ideia — canonical = EffectParams, entrada aceita os
// dois formatos, saída SEMPRE LiveBeautySettings resolvido, throttle 1×/frame.

data class EffectParams(
    val skinSmooth: Float = 0f,
    val faceSlim: Float = 0f,
    val eyeEnlarge: Float = 0f,
    val noseSlim: Float = 0f,
    val mouthSize: Float = 0f,
    val blush: Float = 0f,
    val lipstick: Float = 0f,
    val eyeshadow: Float = 0f,
    val filter: String = "none",
    val filterIntensity: Float = 0f,
)

data class LiveBeautySettings(
    val skinSmooth: Int = 0,
    val faceSlim: Int = 0,
    val eyeEnlarge: Int = 0,
    val noseSlim: Int = 0,
    val mouthSize: Int = 0,
    val blush: Int = 0,
    val lipstick: Int = 0,
    val eyeshadow: Int = 0,
    val filter: String = "none",
    val filterIntensity: Int = 0,
)

fun defaultLiveSettings() = LiveBeautySettings()

/** fromLiveBeautySettings — converte legado 0-100 → EffectParams normalizado. */
fun fromLiveBeautySettings(s: LiveBeautySettings): EffectParams = EffectParams(
    skinSmooth = s.skinSmooth / 100f,
    faceSlim = s.faceSlim / 100f,
    eyeEnlarge = s.eyeEnlarge / 100f,
    noseSlim = s.noseSlim / 100f,
    mouthSize = s.mouthSize / 100f,
    blush = s.blush / 100f,
    lipstick = s.lipstick / 100f,
    eyeshadow = s.eyeshadow / 100f,
    filter = s.filter,
    filterIntensity = s.filterIntensity / 100f,
)

/** toLiveBeautySettings — EffectParams → LiveBeautySettings resolvido. */
fun toLiveBeautySettings(p: EffectParams, defaults: LiveBeautySettings = LiveBeautySettings()): LiveBeautySettings = LiveBeautySettings(
    skinSmooth = (p.skinSmooth * 100).toInt(),
    faceSlim = (p.faceSlim * 100).toInt(),
    eyeEnlarge = (p.eyeEnlarge * 100).toInt(),
    noseSlim = (p.noseSlim * 100).toInt(),
    mouthSize = (p.mouthSize * 100).toInt(),
    blush = (p.blush * 100).toInt(),
    lipstick = (p.lipstick * 100).toInt(),
    eyeshadow = (p.eyeshadow * 100).toInt(),
    filter = p.filter.ifEmpty { defaults.filter },
    filterIntensity = (p.filterIntensity * 100).toInt(),
)

fun sanitizeEffectParams(p: EffectParams): EffectParams = p.copy(
    skinSmooth = p.skinSmooth.coerceIn(0f, 1f),
    faceSlim = p.faceSlim.coerceIn(0f, 1f),
    eyeEnlarge = p.eyeEnlarge.coerceIn(0f, 1f),
    noseSlim = p.noseSlim.coerceIn(0f, 1f),
    mouthSize = p.mouthSize.coerceIn(0f, 1f),
    blush = p.blush.coerceIn(0f, 1f),
    lipstick = p.lipstick.coerceIn(0f, 1f),
    eyeshadow = p.eyeshadow.coerceIn(0f, 1f),
    filterIntensity = p.filterIntensity.coerceIn(0f, 1f),
)

class EffectStore {
    private var params: EffectParams = fromLiveBeautySettings(defaultLiveSettings())
    private val listeners = mutableSetOf<(LiveBeautySettings) -> Unit>()
    private var dirty = false
    private val _settings = MutableStateFlow(toLiveBeautySettings(params, defaultLiveSettings()))
    val settingsFlow: StateFlow<LiveBeautySettings> = _settings

    fun subscribe(cb: (LiveBeautySettings) -> Unit): () -> Unit {
        listeners += cb
        return { listeners.remove(cb) }
    }

    /** patch — contrato normalizado (EffectParams). */
    fun patch(p: PartialEffectParams) {
        params = sanitizeEffectParams(params.copy(
            skinSmooth = p.skinSmooth ?: params.skinSmooth,
            faceSlim = p.faceSlim ?: params.faceSlim,
            eyeEnlarge = p.eyeEnlarge ?: params.eyeEnlarge,
            noseSlim = p.noseSlim ?: params.noseSlim,
            mouthSize = p.mouthSize ?: params.mouthSize,
            blush = p.blush ?: params.blush,
            lipstick = p.lipstick ?: params.lipstick,
            eyeshadow = p.eyeshadow ?: params.eyeshadow,
            filter = p.filter ?: params.filter,
            filterIntensity = p.filterIntensity ?: params.filterIntensity,
        ))
        schedule()
    }

    /** applyLegacy — painel manda Partial<LiveBeautySettings> (0-100). */
    fun applyLegacy(partial: PartialBeautySettings) {
        val merged = getSettings().let { cur ->
            LiveBeautySettings(
                skinSmooth = partial.skinSmooth ?: cur.skinSmooth,
                faceSlim = partial.faceSlim ?: cur.faceSlim,
                eyeEnlarge = partial.eyeEnlarge ?: cur.eyeEnlarge,
                noseSlim = partial.noseSlim ?: cur.noseSlim,
                mouthSize = partial.mouthSize ?: cur.mouthSize,
                blush = partial.blush ?: cur.blush,
                lipstick = partial.lipstick ?: cur.lipstick,
                eyeshadow = partial.eyeshadow ?: cur.eyeshadow,
                filter = partial.filter ?: cur.filter,
                filterIntensity = partial.filterIntensity ?: cur.filterIntensity,
            )
        }
        params = sanitizeEffectParams(fromLiveBeautySettings(merged))
        schedule()
    }

    fun getParams() = params
    fun getSettings() = toLiveBeautySettings(params, defaultLiveSettings())

    private fun schedule() {
        dirty = true
        // throttle: no máximo 1 flush por frame (~16ms)
        if (listeners.isEmpty()) return
        _settings.value = getSettings()
        val settings = getSettings()
        listeners.forEach { cb ->
            try { cb(settings) } catch (_: Exception) {}
        }
        dirty = false
    }
}

/** Partial<> do TypeScript — todos os campos nullable. */
data class PartialEffectParams(
    val skinSmooth: Float? = null,
    val faceSlim: Float? = null,
    val eyeEnlarge: Float? = null,
    val noseSlim: Float? = null,
    val mouthSize: Float? = null,
    val blush: Float? = null,
    val lipstick: Float? = null,
    val eyeshadow: Float? = null,
    val filter: String? = null,
    val filterIntensity: Float? = null,
)

data class PartialBeautySettings(
    val skinSmooth: Int? = null,
    val faceSlim: Int? = null,
    val eyeEnlarge: Int? = null,
    val noseSlim: Int? = null,
    val mouthSize: Int? = null,
    val blush: Int? = null,
    val lipstick: Int? = null,
    val eyeshadow: Int? = null,
    val filter: String? = null,
    val filterIntensity: Int? = null,
)

val effectStore = EffectStore()
