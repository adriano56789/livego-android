package com.livego.app.services.retouch

import com.livego.app.services.LiveBeautySettings
import com.livego.app.services.effectStore

// Réplica de services/retouch/deployedStudio.ts + previewBridge.ts.
// Web: deployedStudio é o bundle Minyand (Meiyan) — engine de retouch
// (Ja = liveBeautyService, Zi = push de settings do painel).
// Android: o equivalente é o XMagic SDK (app/libs) + effectStore.
// Aqui ficam o CONTRATO e o bridge de preview — a engine nativa é injetada.

/** Estado visual do preview (compõe os sliders de retouch p/ a UI). */
data class RetouchPreviewVisuals(
    val smoothing: Float = 0f,
    val brightness: Float = 0f,
    val intensity: Float = 0f,
    val enabled: Boolean = false,
)

object RetouchPreviewBridge {
    private var snapshot: RetouchPreviewVisuals? = null
    private val listeners = mutableSetOf<() -> Unit>()

    fun publish(v: RetouchPreviewVisuals?) {
        snapshot = v
        listeners.forEach { runCatching { it() } }
    }

    fun clear() = publish(null)

    fun subscribe(listener: () -> Unit): () -> Unit {
        listeners.add(listener)
        return { listeners.remove(listener) }
    }

    fun getSnapshot(): RetouchPreviewVisuals? = snapshot
}

/**
 * Ja — alias do liveBeautyService no web (deployedStudio exporta Ja =
 * liveBeautyService). No Android a beleza é tratada em outro lugar (o mixer SRS foi removido).
 */
object Ja {
    fun getSettings(): LiveBeautySettings = effectStore.getSettings()
    fun setSettings(s: LiveBeautySettings) {
        effectStore.applyLegacy(com.livego.app.services.PartialBeautySettings(
            skinSmooth = s.skinSmooth, faceSlim = s.faceSlim,
            eyeEnlarge = s.eyeEnlarge, noseSlim = s.noseSlim,
            mouthSize = s.mouthSize, blush = s.blush,
            lipstick = s.lipstick, eyeshadow = s.eyeshadow,
            filter = s.filter, filterIntensity = s.filterIntensity,
        ))
    }
}

/**
 * Zi — push de settings do painel retouch → liveBeautyService (web:
 * studioState → Ja.setSettings). No Android: aplica via effectStore.
 */
fun Zi(studioState: Map<String, Any?>) {
    val s = Ja.getSettings()
    Ja.setSettings(s.copy(
        skinSmooth = ((studioState["skinSmooth"] as? Number)?.toInt() ?: s.skinSmooth),
        faceSlim = ((studioState["faceSlim"] as? Number)?.toInt() ?: s.faceSlim),
        eyeEnlarge = ((studioState["eyeEnlarge"] as? Number)?.toInt() ?: s.eyeEnlarge),
        blush = ((studioState["blush"] as? Number)?.toInt() ?: s.blush),
        lipstick = ((studioState["lipstick"] as? Number)?.toInt() ?: s.lipstick),
    ))
}
