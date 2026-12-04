package com.livego.app.services.vap

import android.content.Context
import android.util.Log
import org.json.JSONObject

// Réplica de services/vap/index.ts + vapFactory.ts + vapWebglRender.ts.
// Web: WebGL renderer do Tencent VAP (canvas transparente sobre o vídeo).
// Android: o equivalente é o VAP SDK nativo (com.tencent.qgame.animplayer)
// — este arquivo é o ADAPTADOR: mesma API createVap(), render nativo.

private const val TAG = "VapPlayer"

/** canWebGL — WebGL2 no web; Android: SurfaceView/TextureView sempre ok. */
fun canVapRender(context: Context): Boolean = true

/** Player VAP — interface do renderer (VAP SDK nativo por baixo). */
interface VapPlayer {
    fun play()
    fun pause()
    fun stop()
    fun setHeadData(data: Map<String, String>)
    fun release()
    val isPlaying: Boolean
}

/**
 * createVap — equivalente ao vapFactory.createVap() do web.
 * Retorna um player que renderiza o mp4 VAP com transparência real.
 * A implementação concreta usa o VAP SDK Android (app/libs).
 */
fun createVap(
    context: Context,
    options: VapPlayerOptions,
): VapPlayer {
    if (!canVapRender(context)) {
        throw IllegalStateException("vap: renderer não suportado")
    }
    return NativeVapPlayer(context, options)
}

/** Implementação via VAP SDK nativo — wiring na fase de funções. */
private class NativeVapPlayer(
    private val context: Context,
    private val options: VapPlayerOptions,
) : VapPlayer {
    private var playing = false
    override val isPlaying get() = playing

    override fun play() {
        Log.i(TAG, "play ${options.src} (config v=${options.config.info.v} " +
            "${options.config.info.w}x${options.config.info.h} @${options.config.info.fps}fps)")
        playing = true
        // TODO: instanciar com.tencent.qgame.animplayer.VAPPlayer com o
        // mp4 + vapc.json e anexar ao SurfaceView/TextureView do Compose.
    }
    override fun pause() { playing = false }
    override fun stop() { playing = false }
    override fun setHeadData(data: Map<String, String>) {
        // headData → slots de fusão do vapc.json
    }
    override fun release() { playing = false }
}

/** Fetch do vapc.json por URL → VapConfig parseado. */
suspend fun fetchVapConfig(jsonUrl: String): VapConfig? {
    return try {
        val res = com.livego.app.services.xhr<Any>(jsonUrl,
            com.livego.app.services.XhrOptions(responseType = "json"))
        val json = res.data as? JSONObject ?: return null
        parseVapConfig(json)
    } catch (e: Exception) {
        Log.w(TAG, "fetchVapConfig falhou: ${e.message}")
        null
    }
}
