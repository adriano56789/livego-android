package com.livego.app.services

import android.content.Context
import com.haishinkit.rtc.RtcDuplexSession
import kotlinx.coroutines.runBlocking

/**
 * Wrapper fino sobre [RTCDuplexSession] do HaishinKit (audio sendrecv + data channel).
 * Uso: registrar `outgoing` no MediaMixer de captura e reproduzir `incoming`.
 */
class HaishinDuplexSession(private val context: Context) {
    private val session = RtcDuplexSession(context)

    val outgoing get() = session.outgoing
    val incoming get() = session.incoming

    suspend fun run(
        dataChannelLabel: String,
        iceServers: List<String> = emptyList(),
        timeoutMillis: Long = 15_000L,
        exchange: suspend (String) -> String,
        onText: (String) -> Unit = {},
        onConnected: () -> Unit = {},
    ) {
        session.run(
            dataChannelLabel,
            iceServers,
            timeoutMillis,
            exchange,
            onText,
            onConnected,
        )
    }

    fun send(text: String) = session.send(text)

    fun dispose() = session.dispose()
}
