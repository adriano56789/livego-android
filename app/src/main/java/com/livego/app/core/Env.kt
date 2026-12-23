package com.livego.app.core

/**
 * Configuração de ambiente — equivalente ao src/config/environment.ts do web.
 * REST, Socket e SRS WebRTC usam a origem da API; o nginx encaminha WHEP/WHIP ao SRS.
 */
object Env {
    const val API_BASE_URL = "https://livego.lat"
    const val WS_URL = "https://livego.lat"
    // Vídeo WebRTC vai direto ao host do SRS (sem Cloudflare). O Cloudflare
    // injeta o próprio IP como candidato ICE, que não aceita UDP 8000, e a
    // conexão WebRTC expira. O LiveKit permanece separado para voz/chamadas.
    const val SRS_RTC_BASE_URL = "https://rtc.livego.lat"

    // STUN/TURN do coturn na VPS (IP direto: livego.lat está atrás do Cloudflare
    // e não roteia as portas 3478/5349).
    const val STUN_URL = "stun:2.25.192.154:3478"
    val defaultStunUrls: List<String>
        get() = listOf(STUN_URL, "stun:stun.l.google.com:19302", "stun:stun1.l.google.com:19302")

    fun whepPlayUrl(streamId: String): String {
        val normalized = if (streamId.startsWith("stream_")) streamId else "stream_$streamId"
        return "$SRS_RTC_BASE_URL/rtc/v1/whep/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }

    fun whipPublishUrl(streamKey: String): String {
        val normalized = if (streamKey.startsWith("stream_")) streamKey else "stream_$streamKey"
        return "$SRS_RTC_BASE_URL/rtc/v1/whip/?app=live&stream=${java.net.URLEncoder.encode(normalized, "UTF-8")}"
    }
}
