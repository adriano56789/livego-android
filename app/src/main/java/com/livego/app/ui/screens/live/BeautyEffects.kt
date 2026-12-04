package com.livego.app.ui.screens.live

/** Réplica de components/live/beauty-effects.tsx — tipos e presets de beleza (sem UI). */
enum class BeautyEffect(val key: String) {
    NONE("none"), CLASSIC("classic"), ROUND("round"), SUN("sun"), EARRINGS("earrings"), SPARKLES("sparkles");
}

data class LutGrade(
    val brightness: Float = 1f,
    val contrast: Float = 1f,
    val saturate: Float = 1f,
    val sepia: Float = 0f,
)

data class BeautySettings(
    val smoothing: Float = 60f,
    val brightness: Float = 40f,
    val intensity: Float = 75f,
    val volume: Float = 45f,
    val sharpness: Float = 55f,
    val lutGrade: LutGrade? = null,
    val imageBrightness: Float = 0f,
    val imageContrast: Float = 0f,
    val imageWarmth: Float = 0f,
    val imageTint: Float = 0f,
    val lutKey: String? = null,
    val lutI: Float = 0f,
    val skinHi: Float = 0f,
    val denoise: Float = 0f,
    val clarity: Float = 0f,
)

object BeautyPresets {
    /** Defaults fiéis ao web (initialBeauty). */
    val INITIAL = BeautySettings()

    /** LUT_PRESETS do web. */
    val LUT_PRESETS = mapOf(
        "ziran" to LutGrade(1.00f, 1.00f, 1.00f, 0.00f),
        "baixi" to LutGrade(1.05f, 0.98f, 0.94f, 0.03f),
        "moren" to LutGrade(1.02f, 1.02f, 1.10f, 0.02f),
        "dongjing" to LutGrade(0.99f, 1.06f, 0.92f, 0.05f),
        "xindong" to LutGrade(1.03f, 1.02f, 1.12f, 0.08f),
    )
}

/** Parâmetros numéricos equivalentes ao beautyFilterParams do web (para renderer GL). */
data class BeautyFilterParams(
    val brightness: Float,
    val contrast: Float,
    val saturate: Float,
    val sepia: Float,
    val warm: Float,
    val tint: Float,
)

fun beautyFilterParams(settings: BeautySettings, enabled: Boolean): BeautyFilterParams? {
    if (!enabled) return null
    val strength = settings.intensity / 100f
    val lut = settings.lutGrade
    val ib = 1f + settings.imageBrightness / 100f * 0.5f
    val ic = 1f + settings.imageContrast / 100f * 0.9f
    val warm = (settings.imageWarmth / 100f).coerceIn(-1f, 1f)
    val tint = (settings.imageTint / 100f).coerceIn(-1f, 1f)
    return BeautyFilterParams(
        brightness = (1f + settings.brightness * strength / 170f) * (lut?.brightness ?: 1f) * ib,
        contrast = (1f - settings.smoothing * strength / 2400f) * (lut?.contrast ?: 1f) * ic,
        saturate = lut?.saturate ?: 1f,
        sepia = lut?.sepia ?: 0f,
        warm = warm,
        tint = tint,
    )
}
