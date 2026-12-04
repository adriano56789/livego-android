package com.livego.app.services

// Réplica de services/GiftAnimationUrls.ts — mapa local de URLs de
// animação + durações + sanitizeMediaUrl (firebase→local) + getAnimationUrl.
// IDs idênticos aos do web.

val GIFT_ANIMATION_URLS: Map<String, String> = mapOf(
    "Rosa" to "/animations/rosa_cristal.mp4?v=2",
    "Pirulito" to "/animations/pirulito.mp4?v=2",
    "Planta" to "/animations/planta.mp4?v=2",
    "Sorvete" to "/animations/sorvete.mp4?v=2",
    "Anel" to "/animations/anel_de_ouro.mp4?v=2",
    "Champanhe" to "/animations/champanhe_dourado.mp4?v=2",
    "Caixa de Presente Rosa" to "/animations/caixa_de_presente_rosa.mp4?v=2",
    "Meu coração palpita por você" to "/animations/meu_coracao_palpita_por_voce.mp4?v=2",
    "Caixa de Música" to "/animations/musicbox.mp4?v=2",
    "Foguete" to "/animations/foguete.mp4?v=2",
    "Asas de Anjo" to "/animations/asas_de_anjo.mp4?v=1",
)

val GIFT_ANIMATION_DURATIONS: Map<String, Int> = mapOf(
    "Rosa" to 5000,
    "Pirulito" to 4967,
    "Planta" to 6033,
    "Sorvete" to 10042,
    "Anel" to 4367,
    "Champanhe" to 4033,
    "Caixa de Presente Rosa" to 5042,
    "Meu coração palpita por você" to 7208,
    "Caixa de Música" to 5000,
    "Foguete" to 4000,
    "Asas de Anjo" to 8000,
)

/** sanitizeMediaUrl — NUNCA buscar mídia externa; firebase→path local. */
fun sanitizeMediaUrl(url: String?): String? {
    if (url.isNullOrEmpty()) return null
    if (url.contains("firebasestorage.googleapis.com")) {
        return try {
            val m = Regex("/o/([^?]+)").find(url)?.groupValues?.get(1)
            if (m != null) {
                val p = java.net.URLDecoder.decode(m, "UTF-8")
                if (p.startsWith("/")) p else "/$p"
            } else null
        } catch (_: Exception) { null }
    }
    return url
}

/** getAnimationUrl — mapa local tem PRIORIDADE sobre animationUrl da API. */
fun getAnimationUrl(giftName: String, animationUrl: String? = null): String? =
    GIFT_ANIMATION_URLS[giftName] ?: sanitizeMediaUrl(animationUrl)

/** getAnimationDuration — gift.duration ou fallback do mapa. */
fun getAnimationDuration(giftName: String, duration: Int? = null): Int? =
    duration ?: GIFT_ANIMATION_DURATIONS[giftName]
