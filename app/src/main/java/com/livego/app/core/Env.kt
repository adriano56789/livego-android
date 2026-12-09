package com.livego.app.core

/**
 * Configuração de ambiente — equivalente ao src/config/environment.ts do web.
 * REST, Socket e SRS WebRTC usam a origem da API; o nginx encaminha WHEP/WHIP ao SRS.
 */
object Env {
    const val API_BASE_URL = "https://livego.store"
    const val WS_URL = "https://livego.store"
    const val SRS_RTC_BASE_URL = API_BASE_URL

    fun whepPlayUrl(streamId: String): String {
        val normalized = if (streamId.startsWith("stream_")) streamId else "stream_$streamId"
        return "$SRS_RTC_BASE_URL/api/rtc/v1/whep/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }

    fun whipPublishUrl(streamKey: String): String {
        val normalized = if (streamKey.startsWith("stream_")) streamKey else "stream_$streamKey"
        return "$SRS_RTC_BASE_URL/api/rtc/v1/whip/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }
}
