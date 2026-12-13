package com.livego.app.services.beauty

/**
 * Parâmetros do efeito de beleza já convertidos para valores de shader.
 * Todos os campos vão de 0 a 1 (ou -0,5 a 0,5 quando indicado), exceto
 * [filterIndex], [slimX] e [slimY].
 */
data class BeautyParams(
    val smooth: Float = 0f,
    val whiten: Float = 0f,
    val rosy: Float = 0f,
    val warm: Float = 0f,
    val highlight: Float = 0f,
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val filterIndex: Int = 0,
    val filterAmount: Float = 0f,
    val lip: Float = 0f,
    val blush: Float = 0f,
    val slimX: Float = 1f,
    val slimY: Float = 1f,
)
