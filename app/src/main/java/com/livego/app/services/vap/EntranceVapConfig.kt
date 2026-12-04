package com.livego.app.services.vap

// Réplica de services/vap/entranceVapConfig.ts — efeito de ENTRADA na live
// (igual ti.live/Bigo). Pacote ZEGO real: entrada_efeito.mp4 (VAP 752×304
// @15fps, 5s) + entrada_efeito.json (4 slots de fusão).
// O player VAP renderiza mp4 com transparência real e funde os slots.

const val ENTRANCE_EFFECT_URL = "/animations/entrada_efeito.mp4"
const val ENTRANCE_VAP_CONFIG_URL = "/animations/entrada_efeito.json"
const val ENTRANCE_W = 750
const val ENTRANCE_H = 200

/** Geometria VAP do efeito de entrada (regiões do vapc.json). */
val ENTRANCE_VAP_SPEC = VapGiftSpec(
    w = ENTRANCE_W,
    h = ENTRANCE_H,
    videoW = 752,
    videoH = 304,
    rgbFrame = floatArrayOf(0f, 0f, 750f, 200f),
    aFrame = floatArrayOf(0f, 204f, 375f, 100f),
    fps = 15,
)

/** URL absoluta do efeito (resolve contra o host do app). */
fun entranceEffectUrl(baseUrl: String): String = baseUrl.trimEnd('/') + ENTRANCE_EFFECT_URL
fun entranceVapConfigUrl(baseUrl: String): String = baseUrl.trimEnd('/') + ENTRANCE_VAP_CONFIG_URL

/**
 * Slots de fusão preenchidos com os dados do usuário que entrou na live.
 * Chaves = srcTag do vapc.json ("01", "02", "03", "04").
 */
fun buildEntranceHeadData(userName: String, avatarUrl: String? = null): Map<String, String> {
    val m = mutableMapOf("01" to userName, "02" to "entrou na live")
    avatarUrl?.let { m["03"] = it }
    return m
}
