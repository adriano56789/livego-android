package com.livego.app.services

import com.livego.app.data.ApiClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Réplica de services/translate.ts — tradução GRATUITA via endpoint público
// translate.googleapis.com (client=gtx), mesmo do "Traduzir" do Chrome.
// Sem chave, sem custo. Cache em memória igual ao web.
// Android: mesma URL via OkHttp (xhr.ts já faz GET/POST genérico).

private const val TRANSLATE_ENDPOINT = "https://translate.googleapis.com/translate_a/single"
private val cache = ConcurrentHashMap<String, String>()

fun normalizeLang(lang: String): String {
    if (lang.isBlank()) return "pt"
    val base = lang.trim().split('-', '_').first().lowercase()
    val aliases = mapOf(
        "ptbr" to "pt", "pbr" to "pt", "ptpt" to "pt", "pt-br" to "pt",
        "eng" to "en", "enus" to "en", "engb" to "en",
        "eses" to "es", "esmx" to "es",
        "frfr" to "fr", "defr" to "de", "ch" to "zh", "zh-cn" to "zh", "zhhans" to "zh",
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

    return withContext(Dispatchers.IO) {
        try {
            val url = "$TRANSLATE_ENDPOINT?client=gtx&sl=" +
                URLEncoder.encode(source, "UTF-8") +
                "&tl=" + URLEncoder.encode(target, "UTF-8") +
                "&dt=t&q=" + URLEncoder.encode(trimmed, "UTF-8")
            val req = Request.Builder().url(url).get().build()
            ApiClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string() ?: return@withContext null
                val data = JSONArray(body)
                val segments = data.optJSONArray(0) ?: JSONArray()
                val sb = StringBuilder()
                for (i in 0 until segments.length()) {
                    val seg = segments.optJSONArray(i)
                    if (seg != null && seg.length() > 0) {
                        sb.append(seg.optString(0))
                    }
                }
                val translated = sb.toString().trim()
                if (translated.isEmpty()) return@withContext null

                val detected = data.optString(2, "")
                val alreadyInTarget = detected.isNotEmpty() &&
                    detected.lowercase() == target
                val finalText = if (alreadyInTarget) trimmed else translated
                cache[cacheKey] = finalText
                finalText
            }
        } catch (e: Exception) {
            android.util.Log.w("Translate", "Falha ao traduzir, mantendo original: ${e.message}")
            null
        }
    }
}
