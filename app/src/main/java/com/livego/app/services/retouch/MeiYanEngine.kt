package com.livego.app.services.retouch

// Réplica de services/retouch/meiyanEngine.ts — engine MeiYan/MeiXing/
// MeiZhuang/FengGeZhuang: curvas alpha por faixa etária, LUTs Hald 512,
// malha facial 106 landmarks + triângulos. Android: dados idênticos —
// a renderização é via XMagic SDK (app/libs), estes dados alimentam o panel.

val MEIYAN_AGE_BRACKETS = intArrayOf(0, 5, 15, 35, 60)

typealias MeiYanChannelId = String
typealias MeiYanLutId = String

data class MeiYanAlphaCurve(
    val id: MeiYanChannelId,
    val labelPt: String,
    val female: IntArray,
    val male: IntArray,
)

val MEIYAN_ALPHA_CURVES: Map<MeiYanChannelId, MeiYanAlphaCurve> = mapOf(
    "MeiYan_FaceSmoothAlpha" to MeiYanAlphaCurve("MeiYan_FaceSmoothAlpha", "Suavizar pele", intArrayOf(50, 50, 100, 100, 133), intArrayOf(25, 25, 50, 50, 67)),
    "MeiYan_MeiBaiAlpha" to MeiYanAlphaCurve("MeiYan_MeiBaiAlpha", "Iluminar / Pele clara", intArrayOf(100, 100, 100, 100, 100), intArrayOf(50, 50, 50, 50, 50)),
    "MeiYan_QuEyeDaiAlpha" to MeiYanAlphaCurve("MeiYan_QuEyeDaiAlpha", "Remover olheiras", intArrayOf(50, 50, 100, 100, 160), intArrayOf(25, 25, 50, 50, 80)),
    "MeiYan_QuFalingWenAlpha" to MeiYanAlphaCurve("MeiYan_QuFalingWenAlpha", "Linhas de expressão", intArrayOf(50, 50, 100, 100, 267), intArrayOf(25, 25, 50, 50, 133)),
    "MeiXing_ThinFaceAlpha" to MeiYanAlphaCurve("MeiXing_ThinFaceAlpha", "Afinar rosto", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_BigEyeAlpha" to MeiYanAlphaCurve("MeiXing_BigEyeAlpha", "Aumentar olhos", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_SmallFaceAlpha" to MeiYanAlphaCurve("MeiXing_SmallFaceAlpha", "Rosto pequeno", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_CheekboneAlpha" to MeiYanAlphaCurve("MeiXing_CheekboneAlpha", "Maçãs do rosto", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_SmallNoseAlpha" to MeiYanAlphaCurve("MeiXing_SmallNoseAlpha", "Afinar nariz", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_MouthAlpha" to MeiYanAlphaCurve("MeiXing_MouthAlpha", "Formato da boca", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiXing_ForeHeadAlpha" to MeiYanAlphaCurve("MeiXing_ForeHeadAlpha", "Linha da testa", intArrayOf(50, 50, 100, 100, 100), intArrayOf(25, 25, 50, 50, 50)),
    "MeiZhuang_LipsAlpha" to MeiYanAlphaCurve("MeiZhuang_LipsAlpha", "Batom (LipsAlpha)", intArrayOf(20, 20, 100, 100, 100), intArrayOf(4, 4, 20, 20, 20)),
    "MeiZhuang_BlushAlpha" to MeiYanAlphaCurve("MeiZhuang_BlushAlpha", "Corar (BlushAlpha)", intArrayOf(20, 20, 100, 100, 100), intArrayOf(4, 4, 20, 20, 20)),
    "MeiZhuang_LitiALpha" to MeiYanAlphaCurve("MeiZhuang_LitiALpha", "Cor do hê (LitiAlpha)", intArrayOf(20, 20, 100, 100, 100), intArrayOf(4, 4, 20, 20, 20)),
    "FengGeZhuang_Alpha" to MeiYanAlphaCurve("FengGeZhuang_Alpha", "Maquiagem leve (FengGeZhuang)", intArrayOf(20, 20, 100, 100, 100), intArrayOf(4, 4, 20, 20, 20)),
)

/**
 * Interpolação linear por partes do multiplicador alpha MeiYan
 * (normalizado: 100 → 1.0) nas 5 faixas etárias [0, 5, 15, 35, 60].
 */
fun interpolateMeiYanAlpha(
    channel: MeiYanChannelId,
    age: Int = 22,
    gender: String = "female",
): Double {
    val curve = MEIYAN_ALPHA_CURVES[channel] ?: return 1.0
    val values = if (gender == "male") curve.male else curve.female
    val clampedAge = age.coerceIn(0, 60)
    for (i in 0 until MEIYAN_AGE_BRACKETS.size - 1) {
        val a0 = MEIYAN_AGE_BRACKETS[i]
        val a1 = MEIYAN_AGE_BRACKETS[i + 1]
        if (clampedAge >= a0 && clampedAge <= a1) {
            val t = if (a1 == a0) 0.0 else (clampedAge - a0).toDouble() / (a1 - a0)
            val v = values[i] + (values[i + 1] - values[i]) * t
            return kotlin.math.round(v / 100.0 * 10000.0) / 10000.0
        }
    }
    return kotlin.math.round(values.last() / 100.0 * 10000.0) / 10000.0
}

/** Perfis das 5 LUTs Hald 3D (mesmas do web). */
data class MeiYanLutProfile(
    val lutId: MeiYanLutId,
    val filterId: String,
    val labelPt: String,
    val params: Map<String, Float> = emptyMap(),
)

val MEIYAN_LUT_PROFILES: Map<MeiYanLutId, MeiYanLutProfile> = mapOf(
    "baixi_lf" to MeiYanLutProfile("baixi_lf", "clareador", "Clareador (pele porcelain)"),
    "dongjing_lf" to MeiYanLutProfile("dongjing_lf", "toquio", "Tóquio (cinema teal)"),
    "moren_lf" to MeiYanLutProfile("moren_lf", "refrescante", "Refrescante (dia claro)"),
    "xindong_lf" to MeiYanLutProfile("xindong_lf", "encantador", "Encantador (rosé)"),
    "ziran_lf" to MeiYanLutProfile("ziran_lf", "natural", "Natural (realista)"),
)

data class Point2D(val x: Float, val y: Float)

/** Malha facial 106 landmarks + triângulos — dados completos em
 *  assets/retouch/meiyan_mesh.json (portado do web). */
object MeiYanMesh {
    data class Mesh(val landmarks: List<Point2D>, val triangles: List<IntArray>, val contours: Map<String, List<Point2D>>)

    /** Carrega landmarks/triangles/contours do asset empacotado. */
    fun load(context: android.content.Context): Mesh {
        // asset: app/src/main/assets/retouch/meiyan_mesh.json
        return try {
            val json = context.assets.open("retouch/meiyan_mesh.json")
                .bufferedReader().use { org.json.JSONObject(it.readText()) }
            val pts = json.getJSONArray("landmarks").let { a ->
                (0 until a.length()).map {
                    val p = a.getJSONArray(it)
                    Point2D(p.getDouble(0).toFloat(), p.getDouble(1).toFloat())
                }
            }
            val tris = json.getJSONArray("triangles").let { a ->
                (0 until a.length()).map { i ->
                    val t = a.getJSONArray(i)
                    IntArray(3) { t.getInt(it) }
                }
            }
            val contours = mutableMapOf<String, List<Point2D>>()
            json.optJSONObject("contours")?.let { c ->
                val keys = c.keys()
                while (keys.hasNext()) {
                    val k = keys.next() as String
                    val a = c.getJSONArray(k)
                    contours[k] = (0 until a.length()).map {
                        val p = a.getJSONArray(it)
                        Point2D(p.getDouble(0).toFloat(), p.getDouble(1).toFloat())
                    }
                }
            }
            Mesh(pts, tris, contours)
        } catch (e: Exception) {
            Mesh(emptyList(), emptyList(), emptyMap())
        }
    }
}

fun pointsToSvgPath(pts: List<Point2D>, close: Boolean = true): String {
    if (pts.isEmpty()) return ""
    val sb = StringBuilder()
    sb.append("M ${pts[0].x} ${pts[0].y}")
    for (i in 1 until pts.size) sb.append(" L ${pts[i].x} ${pts[i].y}")
    if (close) sb.append(" Z")
    return sb.toString()
}
