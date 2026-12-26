package com.livego.app.core

/**
 * Configuração de ambiente — equivalente ao src/config/environment.ts do web.
 * REST e Socket usam a origem da API. A mídia ao vivo (transmissão, voz e
 * battle) agora passa 100% pelo LiveKit (SFU): não existe mais SRS/WHIP/WHEP.
 */
object Env {
    const val API_BASE_URL = "https://livego.lat"
    const val WS_URL = "https://livego.lat"

    // LiveKit (SFU para voz, chamadas e transmissão ao vivo).
    // O backend entrega a URL no token; aqui é o fallback de sinalização.
    const val LIVEKIT_URL = "wss://rtc.livego.lat"
}