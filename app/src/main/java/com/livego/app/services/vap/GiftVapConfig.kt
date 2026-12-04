package com.livego.app.services.vap

// Réplica de services/vap/giftVapConfig.ts — especificações de geometria
// VAP de cada presente. 10 presentes padrão: mp4 SIDE-BY-SIDE 1500×1624
// (esquerda = conteúdo RGB, direita = máscara alfa). Caixa de Música usa
// webm ZEGO 752×304 (regiões do vapc.json: v=2, w=750, h=200, fps=15).

/** Especificação de geometria VAP de cada presente. */
data class VapGiftSpec(
    val w: Int,
    val h: Int,
    val videoW: Int,
    val videoH: Int,
    val rgbFrame: FloatArray,
    val aFrame: FloatArray,
    val fps: Int,
) {
    override fun equals(other: Any?) = other is VapGiftSpec &&
        w == other.w && h == other.h && videoW == other.videoW &&
        videoH == other.videoH && fps == other.fps &&
        rgbFrame.contentEquals(other.rgbFrame) && aFrame.contentEquals(other.aFrame)
    override fun hashCode() = w * 31 + h
}

val GIFT_VAP_STANDARD = VapGiftSpec(
    w = 750, h = 1624, videoW = 1500, videoH = 1624,
    rgbFrame = floatArrayOf(0f, 0f, 750f, 1624f),
    aFrame = floatArrayOf(750f, 0f, 750f, 1624f),
    fps = 24,
)

val GIFT_VAP_MUSIC_BOX = VapGiftSpec(
    w = 750, h = 200, videoW = 752, videoH = 304,
    rgbFrame = floatArrayOf(0f, 0f, 750f, 200f),
    aFrame = floatArrayOf(0f, 204f, 375f, 100f),
    fps = 15,
)

val GIFT_VAP_FOGUETE = VapGiftSpec(
    w = 750, h = 1624, videoW = 1500, videoH = 1624,
    rgbFrame = floatArrayOf(0f, 0f, 750f, 1624f),
    aFrame = floatArrayOf(750f, 0f, 750f, 1624f),
    fps = 25,
)

val GIFT_VAP_ASAS_DE_ANJO = VapGiftSpec(
    w = 750, h = 1624, videoW = 1136, videoH = 1632,
    rgbFrame = floatArrayOf(0f, 0f, 750f, 1624f),
    aFrame = floatArrayOf(754f, 0f, 375f, 812f),
    fps = 30,
)

/** fps real de cada arquivo (ffprobe). */
val GIFT_VAP_FPS = mapOf(
    "Rosa" to 24, "Pirulito" to 30, "Planta" to 30, "Sorvete" to 24,
    "Anel" to 30, "Champanhe" to 30, "Caixa de Presente Rosa" to 24,
    "Meu coração palpita por você" to 24, "Asas de Anjo" to 30,
)

val GIFT_VAP_FRAME_PRIMAVERA = VapGiftSpec(
    w = 400, h = 400, videoW = 608, videoH = 400,
    rgbFrame = floatArrayOf(0f, 0f, 400f, 400f),
    aFrame = floatArrayOf(404f, 0f, 200f, 200f),
    fps = 15,
)

private val GIFT_VAP_SPECIAL = mapOf(
    "Caixa de Música" to GIFT_VAP_MUSIC_BOX,
    "Foguete" to GIFT_VAP_FOGUETE,
    "Asas de Anjo" to GIFT_VAP_ASAS_DE_ANJO,
)

private val FRAME_VAP_SPECS = mapOf(
    "Frame20275" to GIFT_VAP_FRAME_PRIMAVERA,
)

const val GIFT_VAP_DEFAULT_FPS = 24

/** Retorna a especificação VAP de um gift (geometria + fps). */
fun getGiftVapSpec(giftName: String): VapGiftSpec {
    GIFT_VAP_SPECIAL[giftName]?.let { return it }
    return GIFT_VAP_STANDARD.copy(fps = GIFT_VAP_FPS[giftName] ?: GIFT_VAP_DEFAULT_FPS)
}

/** Monta o config VAP para um gift (sem fusão — transparência via máscara). */
fun buildGiftVapConfig(giftName: String): VapConfig = buildVapConfigFromSpec(getGiftVapSpec(giftName))

/** Monta o config VAP para uma MOLDURA de avatar (id do frame). */
fun buildFrameVapConfig(frameId: String): VapConfig {
    val spec = FRAME_VAP_SPECS[frameId]
        ?: throw IllegalArgumentException("[VAP] sem spec de moldura: $frameId")
    return buildVapConfigFromSpec(spec)
}

private fun buildVapConfigFromSpec(spec: VapGiftSpec): VapConfig = VapConfig(
    info = VapInfo(
        v = 2, w = spec.w, h = spec.h,
        videoW = spec.videoW, videoH = spec.videoH, orien = 0,
        fps = spec.fps,
        aFrame = spec.aFrame.copyOf(), rgbFrame = spec.rgbFrame.copyOf(),
    ),
    src = emptyList(),
    frame = emptyList(),
)
