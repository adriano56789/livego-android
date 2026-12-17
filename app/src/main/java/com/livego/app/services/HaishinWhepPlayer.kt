package com.livego.app.services

import android.content.Context
import android.net.Uri
import com.haishinkit.rtc.RtcConfiguration
import com.haishinkit.rtc.RtcSession
import com.haishinkit.rtc.RtcVideoCodec
import com.haishinkit.view.HkSurfaceView
import java.lang.ref.WeakReference
import kotlinx.coroutines.runBlocking

class HaishinWhepPlayer(private val context: Context) {
    private var session: RtcSession? = null

    suspend fun start(endpoint: String, iceConfig: IceConfig? = null, previewView: HkSurfaceView? = null) {
        val iceServers = mutableListOf<String>()
        iceConfig?.stunUrls?.let { iceServers += it }
        iceConfig?.turnServers?.forEach { t ->
            t.urls.forEach { u -> iceServers += u }
        }
        if (iceServers.isEmpty()) {
            iceServers += listOf("stun:stun.l.google.com:19302", "stun:stun1.l.google.com:19302")
        }
        val config = RtcConfiguration(
            iceServers = iceServers,
            connectionTimeoutMillis = 15_000L,
            httpTimeoutMillis = 15_000,
            // O publisher efetivo da sala força H.264. O SRS não transcodifica
            // H.264 para VP9 durante WHEP; pedir VP9 deixa a oferta sem codec
            // compatível e o player permanece em Connecting.
            playbackVideoCodec = RtcVideoCodec.H264,
        )
        val factory = com.haishinkit.rtc.HttpStreamSessionFactory(config)
        com.haishinkit.stream.StreamSession.Builder.Companion.registerFactory(factory)
        val s = com.haishinkit.stream.StreamSession.Builder(context, Uri.parse(endpoint))
            .setMode(com.haishinkit.stream.StreamSession.Mode.PLAYBACK)
            .build() as RtcSession
        session = s
        previewView?.dataSource = WeakReference(s.stream)
        s.connect().getOrThrow()
    }

    fun stop() {
        runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            try { session?.close()?.getOrNull() } catch (_: Exception) {}
            try { session?.stream?.dispose() } catch (_: Exception) {}
        }
        session = null
    }
}
