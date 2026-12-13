package com.livego.app.services

import com.haishinkit.rtc.RtcWebSocket

class HaishinWebSocket(caCertificatesPem: String? = null) : AutoCloseable {
    private val ws = RtcWebSocket(caCertificatesPem)

    suspend fun connect(url: String) = ws.connect(url)

    suspend fun receive() = ws.receive()

    fun send(text: String) = ws.send(text)

    override fun close() = ws.close()
}
