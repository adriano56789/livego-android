package com.livego.app.services

// Réplica de services/soundUrl.ts — normaliza URL de som de presente.
// No Android o equivalente é: URL livego.store → caminho local do asset
// (servido pelo próprio app/CDN); relativa/data:/CDN → intacta.

private val LIVEGO_HOSTS = setOf("livego.store", "www.livego.store")

fun toLocalSoundUrl(url: String?): String {
    if (url.isNullOrEmpty()) return ""
    return try {
        val u = java.net.URI(url)
        val host = u.host ?: return url
        if (host in LIVEGO_HOSTS) {
            (u.rawPath ?: "") + (u.rawQuery?.let { "?$it" } ?: "")
        } else url
    } catch (_: Exception) { url }
}
