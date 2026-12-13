package com.livego.app.services.tebeauty

// Réplica de services/teBeauty/types.ts — tipos do painel TEbeauty.
//effectName atribuídos por categoria (equivalente ao XmagicConstant do SDK).

object UiCategory {
    const val BEAUTY = "BEAUTY"
    const val BEAUTY_IMAGE = "BEAUTY_IMAGE"
    const val BEAUTY_SHAPE = "BEAUTY_SHAPE"
    const val BODY_BEAUTY = "BODY_BEAUTY"
    const val BEAUTY_MAKEUP = "BEAUTY_MAKEUP"
    const val LUT = "LUT"
    const val MOTION = "MOTION"
    const val MAKEUP = "MAKEUP"
    const val LIGHT_MAKEUP = "LIGHT_MAKEUP"
    const val LIGHT_MAKEUP_ITEM = "LIGHT_MAKEUP_ITEM"
    const val LIGHT_MAKEUP_BACK = "LIGHT_MAKEUP_BACK"
    const val BEAUTY_TEMPLATE = "BEAUTY_TEMPLATE"
    const val SEGMENTATION = "SEGMENTATION"
    const val SHAPESET = "SHAPESET"
    const val GREEN_BACKGROUND_V2_ITEM = "GREEN_BACKGROUND_V2_ITEM"
    const val GREEN_BACKGROUND_V2_ITEM_IMPORT_IMAGE = "GREEN_BACKGROUND_V2_ITEM_IMPORT_IMAGE"
}

data class TeName(val zh: String? = null, val en: String? = null, val ja: String? = null, val pt: String? = null)

data class TesdkParam(
    val effectName: String? = null,
    val effectValue: Float,
    val resourcePath: String? = null,
    val extraInfo: Map<String, String>? = null,
    val tag: Any? = null,
)

data class TeUIProperty(
    val id: Int? = null,
    val name: TeName? = null,
    val icon: String? = null,
    val resourceUri: String? = null,
    val downloadPath: String? = null,
    val propertyList: List<TeUIProperty>? = null,
    val sdkParam: TesdkParam? = null,
    val paramList: List<TesdkParam>? = null,
    val itemDisplayMap: Map<String, Pair<String?, String?>>? = null, // name→(icon)
    val parentUIProperty: TeUIProperty? = null,
    val uiCategory: String? = null,
    val titleType: String? = null,
    val verticalLayout: Boolean = false,
    val hasSubTitle: Boolean = false,
    val uiState: Int = 0, // 0 INIT · 1 IN_USE · 2 CHECKED_AND_IN_USE
    val dataList: List<Pair<List<String>?, String?>>? = null,
)

object UIState {
    const val INIT = 0
    const val IN_USE = 1
    const val CHECKED_AND_IN_USE = 2
}

object Effect {
    const val LUT = "lut"
    const val MOTION = "motion"
    const val MAKEUP = "makeup"
    const val SEGMENTATION = "segmentation"
    const val LIGHT_MAKEUP = "light_makeup"
    const val BEAUTY_TEMPLATE = "BEAUTY_TEMPLATE"
}

// Intervalos do slider por effectName (port de TEUIProperty.EffectValueType).
data class EffectRange(val min: Float, val max: Float)
private val R_0_100 = EffectRange(0f, 100f)
private val R_NEG100 = EffectRange(-100f, 100f)
private val R_1_100 = EffectRange(1f, 100f)
private val R_0_3 = EffectRange(0f, 3f)
private val R_0_5 = EffectRange(0f, 5f)
private val R_0_0 = EffectRange(0f, 0f)

private val VALUE_TYPE_MAP = mapOf(
    Effect.MOTION to R_0_0,
    Effect.SEGMENTATION to R_0_0,
    "beauty.contrast" to R_NEG100,
    "beauty.saturation" to R_NEG100,
    "beauty.imageWarmth" to R_NEG100,
    "beauty.imageTint" to R_NEG100,
    "beauty.imageBrightness" to R_NEG100,
    "beauty.eyeDistance" to R_NEG100,
    "beauty.eyeAngle" to R_NEG100,
    "beauty.eyeWidth" to R_NEG100,
    "beauty.eyeHeight" to R_NEG100,
    "beauty.eyeOutCorner" to R_NEG100,
    "beauty.eyePosition" to R_NEG100,
    "beauty.eyebrowAngle" to R_NEG100,
    "beauty.eyebrowDistance" to R_NEG100,
    "beauty.eyebrowHeight" to R_NEG100,
    "beauty.eyebrowLength" to R_NEG100,
    "beauty.eyebrowThickness" to R_NEG100,
    "beauty.eyebrowRidge" to R_NEG100,
    "beauty.noseWing" to R_NEG100,
    "beauty.noseHeight" to R_NEG100,
    "beauty.noseBridgeWidth" to R_NEG100,
    "beauty.nasion" to R_NEG100,
    "beauty.mouthSize" to R_NEG100,
    "beauty.mouthHeight" to R_NEG100,
    "beauty.mouthWidth" to R_NEG100,
    "beauty.mouthPosition" to R_NEG100,
    "beauty.smileFace" to R_NEG100,
    "beauty.faceThinChin" to R_NEG100,
    "beauty.faceForehead" to R_NEG100,
    "beauty.faceForehead2" to R_NEG100,
    "body.enlargeChestStrength" to R_NEG100,
    "body.slimArmStrength" to R_NEG100,
    "green_background_v2.similarity" to R_0_100,
    "green_background_v2.smooth" to R_1_100,
    "green_background_v2.corrosion" to R_0_3,
    "green_background_v2.despill" to R_0_100,
    "green_background_v2.deshadow" to R_0_5,
)

fun effectValueRange(param: TesdkParam?): EffectRange {
    if (param?.effectName == null) return R_0_100
    return VALUE_TYPE_MAP[param.effectName] ?: R_0_100
}

// effectNames de "maquiagem de ponto" (exclusão mútua com light makeup).
val POINT_MAKEUP_NAMES = setOf(
    "beauty.faceFeatureLipsLut", "beauty.faceFeatureRedCheek",
    "beauty.faceFeatureSoftlight", "beauty.faceFeatureEyesMakeup.eyeShadow",
    "beauty.faceFeatureEyesMakeup.eyeLiner", "beauty.faceFeatureEyesMakeup.eyelash",
    "beauty.faceFeatureEyesMakeup.eyeSequins", "beauty.faceFeatureEyesMakeup.eyebrow",
    "beauty.faceFeatureEyesMakeup.eyeball", "beauty.faceFeatureEyesMakeup.eyelids",
    "beauty.faceFeatureEyesMakeup.eyewocan", Effect.LUT,
)

// Famílias de beauty mutuamente exclusivas.
private val BEAUTY_WHITEN = setOf("beauty.lutFoundationAlpha0", "beauty.lutFoundationAlpha", "beauty.lutFoundationAlpha2", "beauty.lutFoundationAlpha3")
private val BEAUTY_BLACK = setOf("beauty.lutBlackAlpha1", "beauty.lutBlackAlpha2")
private val BEAUTY_FACE = setOf("beauty.faceNature", "beauty.faceGodness", "beauty.faceMaleGod")
private val BEAUTY_SMOOTH = setOf("smooth.smooth", "smooth.smooth2", "smooth.smooth3", "smooth.smooth4", "smooth.smooth5")

fun isSameEffectName(a: TesdkParam?, b: TesdkParam?): Boolean {
    if (a?.effectName == null || b?.effectName == null) return false
    if (a.effectName == b.effectName) return true
    val inSet = { s: Set<String>, n: String? -> s.contains(n) }
    return (inSet(BEAUTY_WHITEN, a.effectName) && inSet(BEAUTY_WHITEN, b.effectName)) ||
        (inSet(BEAUTY_BLACK, a.effectName) && inSet(BEAUTY_BLACK, b.effectName)) ||
        (inSet(BEAUTY_FACE, a.effectName) && inSet(BEAUTY_FACE, b.effectName)) ||
        (inSet(BEAUTY_SMOOTH, a.effectName) && inSet(BEAUTY_SMOOTH, b.effectName))
}

fun isNoneItem(p: TeUIProperty): Boolean =
    p.sdkParam == null && p.propertyList == null && p.paramList == null

fun isBeautyMakeupNoneItem(p: TeUIProperty): Boolean {
    if (p.uiCategory == UiCategory.LIGHT_MAKEUP_ITEM) return false
    if (p.sdkParam != null && p.sdkParam.resourcePath == null) {
        return listOf(
            "beauty.mouthLipstick", "beauty.faceSoftlight", "beauty.faceRedCheek",
            "beauty.faceMakeupEyeShadow", "beauty.faceMakeupEyeLiner",
            "beauty.faceMakeupEyelash", "beauty.faceMakeupEyeSequins",
            "beauty.faceMakeupEyebrow", "beauty.faceMakeupEyeball",
            "beauty.faceMakeupEyelids", "beauty.faceMakeupEyewocan",
            "beauty.hairColorLut",
        ).contains(p.sdkParam.effectName)
    }
    return false
}

/** Nome de exibição: prefere pt, depois en, depois zh. */
fun displayName(p: TeUIProperty?): String {
    val n = p?.name ?: return ""
    return n.pt ?: n.en ?: n.zh ?: ""
}

/** Caminho público do ícone (assets em /beauty_panel/...). */
fun iconUrl(icon: String?): String {
    if (icon.isNullOrEmpty()) return ""
    if (icon.startsWith("http")) return icon
    if (icon.startsWith("file:")) return icon
    val path = icon.removePrefix("/")
    return "file:///android_asset/$path"
}
