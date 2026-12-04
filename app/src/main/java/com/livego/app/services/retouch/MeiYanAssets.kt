package com.livego.app.services.retouch

import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

// Réplica de services/retouch/meiyanAssets.ts — assets procedurais MeiYan.
// Web gera SVGs data-URL (máscaras/LUTs); Android gera Bitmaps equivalentes.
// Aqui ficam as funções puras: LUT Hald 512 buffer + sampling.

/** Params de tom das LUTs procedurais (mesmos do web). */
data class LutToneParams(
    val rGain: Double = 1.0, val gGain: Double = 1.0, val bGain: Double = 1.0,
    val gamma: Double = 1.0, val contrast: Double = 1.0, val saturation: Double = 1.0,
)

val MEIYAN_LUT_TONES: Map<String, LutToneParams> = mapOf(
    "baixi_lf" to LutToneParams(1.09, 1.08, 1.13, 0.91, 0.96, 0.92),
    "color_tone_baixi" to LutToneParams(1.11, 1.09, 1.14, 0.9, 0.95, 0.9),
    "color_tone_hongrun" to LutToneParams(1.12, 1.02, 1.05, 0.93, 1.0, 1.14),
    "eye_lut" to LutToneParams(1.06, 1.07, 1.1, 0.92, 1.12, 1.05),
)

/**
 * Gera buffer RGBA 512×512 da LUT Hald 3D (grade 8×8 de fatias 64×64)
 * em memória — equivalente ao Uint8ClampedArray do web.
 */
fun generateProceduralHald512LutBuffer(
    rGain: Double = 1.08, gGain: Double = 1.05, bGain: Double = 1.1,
    gamma: Double = 0.93,
): ByteArray {
    val buf = ByteArray(512 * 512 * 4)
    for (bIdx in 0 until 64) {
        val cellX = bIdx % 8
        val cellY = bIdx / 8
        val bVal = min(255.0, (bIdx / 63.0 * bGain).pow(gamma) * 255).toInt()
        for (gIdx in 0 until 64) {
            val py = cellY * 64 + gIdx
            val gVal = min(255.0, (gIdx / 63.0 * gGain).pow(gamma) * 255).toInt()
            for (rIdx in 0 until 64) {
                val px = cellX * 64 + rIdx
                val rVal = min(255.0, (rIdx / 63.0 * rGain).pow(gamma) * 255).toInt()
                val offset = (py * 512 + px) * 4
                buf[offset] = rVal.toByte()
                buf[offset + 1] = gVal.toByte()
                buf[offset + 2] = bVal.toByte()
                buf[offset + 3] = 255.toByte()
            }
        }
    }
    return buf
}

/**
 * Lookup na LUT Hald 512×512 — dado pixel RGB [0..255] e buffer RGBA,
 * retorna RGB color-grading blended por intensity (0..100).
 */
fun sampleHald512LutRgb(
    r: Int, g: Int, b: Int,
    lutData: ByteArray,
    intensity: Int = 100,
): Triple<Int, Int, Int> {
    val alpha = (intensity.coerceIn(0, 100) / 100.0)
    if (alpha == 0.0 || lutData.size < 512 * 512 * 4) {
        return Triple(r, g, b)
    }
    // Hald 512: rgb → índice na grade 8×8 de fatias 64×64
    val ri = r.coerceIn(0, 255) * 63 / 255
    val gi = g.coerceIn(0, 255) * 63 / 255
    val bi = b.coerceIn(0, 255) * 63 / 255
    val cellX = (bi / 64).toInt() % 8
    val cellY = (bi / 64).toInt() / 8
    val sliceR = ri % 64
    val sliceG = gi % 64
    val sliceB = bi % 64
    val px = cellX * 64 + sliceR.toInt()
    val py = cellY * 64 + sliceG.toInt()
    // dentro da fatia: r varia em x, g em y... (Hald ordering)
    val offset = ((py * 512 + px) * 4)
    val lr = lutData[offset].toInt() and 0xFF
    val lg = lutData[offset + 1].toInt() and 0xFF
    val lb = lutData[offset + 2].toInt() and 0xFF
    val outR = (r + (lr - r) * alpha).toInt().coerceIn(0, 255)
    val outG = (g + (lg - g) * alpha).toInt().coerceIn(0, 255)
    val outB = (b + (lb - b) * alpha).toInt().coerceIn(0, 255)
    return Triple(outR, outG, outB)
}
