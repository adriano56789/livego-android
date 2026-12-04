package com.livego.app.services

import com.livego.app.data.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Réplica de services/xhr.ts — helper HTTP fora da API REST (assets, WHIP/SRS,
// prewarm). No Android usa OkHttp via ApiClient.httpClient com o MESMO contrato
// de resultado (status/ok/data/headers/header).

data class XhrOptions(
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
    val responseType: String = "text", // text|json|blob|arraybuffer
    val timeoutMs: Long = 0,
    val cacheBust: Boolean = false,
)

data class XhrResult<T>(
    val status: Int,
    val ok: Boolean,
    val data: T,
    val headers: Map<String, String>,
    val headerFn: (String) -> String?,
) {
    fun header(name: String): String? = headers[name.lowercase()]
}

suspend fun <T> xhr(url: String, options: XhrOptions = XhrOptions()): XhrResult<T> =
    withContext(Dispatchers.IO) {
        var target = url
        if (options.cacheBust) {
            target += (if (target.contains("?")) "&" else "?") + "_t=" + System.currentTimeMillis()
        }
        val method = options.method.uppercase()
        val reqBuilder = Request.Builder().url(target)
        options.headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        when (method) {
            "GET" -> reqBuilder.get()
            "DELETE" -> reqBuilder.delete()
            else -> reqBuilder.method(method, (options.body ?: "").toRequestBody("text/plain".toMediaTypeOrNull()))
        }
        if (options.timeoutMs > 0) {
            // timeout por call não é trivial no client compartilhado; caller pode usar withTimeout
        }
        ApiClient.httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            val hs = resp.headers.toMultimap().mapValues { it.value.firstOrNull() ?: "" }
                .mapKeys { it.key.lowercase() }
            @Suppress("UNCHECKED_CAST")
            val data: T = when (options.responseType) {
                "json" -> {
                    val text = resp.body?.string().orEmpty()
                    try {
                        org.json.JSONArray(text)
                    } catch (_: Exception) {
                        try { org.json.JSONObject(text) } catch (_: Exception) { null }
                    } as T
                }
                "arraybuffer" -> {
                    val bytes = resp.body?.bytes() ?: ByteArray(0)
                    bytes as T
                }
                "blob" -> {
                    val bytes = resp.body?.bytes() ?: ByteArray(0)
                    bytes as T
                }
                else -> resp.body?.string() as T
            }
            XhrResult(
                status = resp.code,
                ok = resp.isSuccessful,
                data = data,
                headers = hs,
                headerFn = { name -> hs[name.lowercase()] },
            )
        }
    }
