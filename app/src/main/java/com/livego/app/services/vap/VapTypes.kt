package com.livego.app.services.vap

// Réplica de services/vap/vapTypes.ts — tipos do VAP (Video Animation Player)
// Tencent: vídeo mp4 com canal alfa embutido + slots de fusão (texto/img).
// Android: o player é o VAP SDK nativo (com.tencent.qgame.animplayer) —
// estes tipos são o CONTRATO de dados, idênticos ao web.

/** Região de um elemento de fusão (imagem/texto) num frame específico. */
data class VapFrameRegion(
    val srcId: String,
    val z: Int,
    /** [x, y, w, h] posição final de exibição. */
    val frame: FloatArray,
    /** [x, y, w, h] máscara correspondente (coordenadas do vídeo). */
    val mFrame: FloatArray,
    val mt: Float? = null,
)

/** Frame que contém elementos de fusão. */
data class VapFrameData(
    val i: Int,
    val obj: List<VapFrameRegion>? = null,
)

/** Item declarado em `src` (imagem ou texto a ser fundido). */
data class VapSrcItem(
    val srcId: String,
    val srcType: String, // 'img' | 'txt'
    val srcTag: String,  // placeholder tipo [imgUser]
    val w: Int,
    val h: Int,
    val color: String? = null,
    val style: String? = null,
    val fitType: String? = null,
    val imgUrl: String? = null,
    val textStr: String? = null,
)

/** Bloco `info` do config JSON do VAP. */
data class VapInfo(
    val v: Int,
    val w: Int,
    val h: Int,
    val videoW: Int,
    val videoH: Int,
    val orien: Int? = null,
    val fps: Int,
    val aFrame: FloatArray,
    val rgbFrame: FloatArray,
)

/** Config JSON do VAP. */
data class VapConfig(
    val info: VapInfo,
    val src: List<VapSrcItem>? = null,
    val frame: List<VapFrameData>? = null,
)

/** Opções de reprodução do player VAP. */
data class VapPlayerOptions(
    val src: String,
    val config: VapConfig,
    val fps: Int? = null,
    val width: Int? = null,
    val height: Int? = null,
    val loop: Boolean = true,
    val mute: Boolean = true,
    val precache: Boolean = false,
    val accurate: Boolean = false,
    val beginPoint: Float? = null,
    val offset: Int? = null,
    val headData: Map<String, String> = emptyMap(), // campos de fusão (imgUser, textUser...)
    val onLoadError: ((Throwable) -> Unit)? = null,
    val onDestroy: (() -> Unit)? = null,
)
