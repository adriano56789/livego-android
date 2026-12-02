package com.livego.app.core

/**
 * Configuração de ambiente — equivalente ao src/config/environment.ts do web.
 * Produção fala direto com a VPS livego.store (mesma API/Socket/SRS do PWA).
 */
object Env {
    const val API_BASE_URL = "https://livego.store"
    const val WS_URL = "https://livego.store"

    fun whepPlayUrl(streamId: String): String {
        val normalized = if (streamId.startsWith("stream_")) streamId else "stream_$streamId"
        return "$API_BASE_URL/api/rtc/v1/whep/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }

    fun whipPublishUrl(streamKey: String): String {
        val normalized = if (streamKey.startsWith("stream_")) streamKey else "stream_$streamKey"
        return "$API_BASE_URL/api/rtc/v1/whip/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }
}
