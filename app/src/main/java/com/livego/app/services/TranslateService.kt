package com.livego.app.services

// Réplica de services/translate.ts — Google Translate grátis (client=gtx).
// Mesmo endpoint público do web; cache em memória idêntico.

private const val TRANSLATE_ENDPOINT = "https://translate.googleapis.com/translate_a/single"
private val cache = mutableMapOf<String, String>()

private fun normalizeLang(lang: String): String {
    if (lang.isEmpty()) return "pt"
    val base = lang.trim().split('-', '_').first().lowercase()
    val aliases = mapOf(
        "ptbr" to "pt", "pbr" to "pt", "ptpt" to "pt",
        "eng" to "en", "enus" to "en", "engb" to "en",
        "eses" to "es", "esmx" to "es",
        "frfr" to "fr", "defr" to "de", "ch" to "zh", "zhcn" to "zh", "zhhans" to "zh",
        "fil" to "tl", "filipino" to "tl", "tl" to "tl",
    )
    return aliases[base] ?: base.ifEmpty { "pt" }
}

fun getTranslateLang(lang: String): String = normalizeLang(lang)

suspend fun translateText(text: String, targetLang: String, sourceLang: String? = null): String? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return null

    val target = normalizeLang(targetLang)
    val source = sourceLang?.let { normalizeLang(it) } ?: "auto"
    val cacheKey = "$source|$target|$trimmed"
    cache[cacheKey]?.let { return it }

    return try {
        val url = "$TRANSLATE_ENDPOINT?client=gtx&sl=${java.net.URLEncoder.encode(source, "UTF-8")}" +
            "&tl=${java.net.URLEncoder.encode(target, "UTF-8")}" +
            "&dt=t&q=${java.net.URLEncoder.encode(trimmed, "UTF-8")}"
        val res = xhr<Any>(url, XhrOptions(responseType = "json"))
        if (!res.ok) return null
        val data = res.data
        val segments = when (data) {
            is org.json.JSONArray -> data.optJSONArray(0)
            is org.json.JSONObject -> data.optJSONArray("0") ?: data.optJSONArray(0)
            else -> null
        }
        val sb = StringBuilder()
        if (segments != null) {
            for (i in 0 until segments.length()) {
                val seg = segments.optJSONArray(i)
                if (seg != null && seg.length() > 0) sb.append(seg.optString(0))
            }
        }
        val translated = sb.toString().trim()
        if (translated.isEmpty()) return null

        val detected = when (data) {
            is org.json.JSONArray -> data.optString(2, "")
            is org.json.JSONObject -> data.optString("2", "")
            else -> ""
        }
        val alreadyInTarget = detected.isNotEmpty() && detected.lowercase() == target
        val finalText = if (alreadyInTarget) trimmed else translated
        cache[cacheKey] = finalText
        finalText
    } catch (e: Exception) {
        null
    }
}
