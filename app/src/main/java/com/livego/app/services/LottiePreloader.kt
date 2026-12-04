package com.livego.app.services

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/LottiePreloader.ts — pré-carrega JSONs de animação
// (presentes) + frames/áudio para o 1º envio tocar instantâneo.
// No Android: JSON via OkHttp+JSONObject; "frames" via HEAD/GET leve no
// cache do Coil/OkHttp (aquece o HTTP cache).

private val dataCache = ConcurrentHashMap<String, JSONObject>()
private val inflight = ConcurrentHashMap<String, Deferred<JSONObject>>()

/** preloadLottieJson — download em background (idempotente). */
fun preloadLottieJson(scope: CoroutineScope, url: String) {
    if (dataCache.containsKey(url) || inflight.containsKey(url)) return
    val deferred = scope.async(Dispatchers.IO) {
        val res = xhr<String>(url, XhrOptions(responseType = "text"))
        if (!res.ok) throw Exception("HTTP ${res.status}")
        val data = JSONObject(res.data)
        dataCache[url] = data
        data
    }
    inflight[url] = deferred
    deferred.invokeOnCompletion { inflight.remove(url) }
}

/** getLottieJson — JSON já em memória. */
fun getLottieJson(url: String): JSONObject? = dataCache[url]

/** ensureLottieJson — cache ou download em andamento. */
suspend fun ensureLottieJson(scope: CoroutineScope, url: String): JSONObject? {
    dataCache[url]?.let { return it }
    inflight[url]?.let { return it.await() }
    preloadLottieJson(scope, url)
    return inflight[url]?.await()
}

// ── Frames/áudio warm — fila de concorrência 6 (regra do web) ──────
private val warmedImages = mutableSetOf<String>()
private const val IMAGE_CONCURRENCY = 6
private val imagePermits = Semaphore(IMAGE_CONCURRENCY)

/** URL exata que o player vai pedir — mesma regra do web (assetsPath). */
private fun lottieAssetUrl(jsonUrl: String, asset: JSONObject): String? {
    val p = asset.optString("p")
    if (p.isEmpty() || asset.optInt("e", 0) == 1 || p.startsWith("data:")) return null
    if (p.matches(Regex("^https?://.*"))) return p
    val assetsPath = jsonUrl.replace(Regex("\\.json(\\?.*)?$", RegexOption.IGNORE_CASE), "") + "/"
    val imagePath = if (p.contains("images/")) p.split("/")[1] else p
    return assetsPath + imagePath
}

/** fetchImageWarm — baixa o asset (aquece HTTP cache) sem bloquear. */
private suspend fun fetchImageWarm(url: String) {
    imagePermits.withPermit {
        try {
            val req = okhttp3.Request.Builder().url(url).build()
            com.livego.app.data.ApiClient.httpClient.newCall(req).execute().use {
                it.body?.bytes() // lê o corpo para aquecer o cache
            }
        } catch (_: Exception) {}
    }
}

/** preloadLottieAssets — JSON + frames de uma animação de presente. */
fun preloadLottieAssets(scope: CoroutineScope, url: String) {
    scope.launch(Dispatchers.IO) {
        val data = ensureLottieJson(scope, url) ?: return@launch
        val assets = data.optJSONArray("assets") ?: return@launch
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            lottieAssetUrl(url, asset)?.let { assetUrl ->
                if (warmedImages.add(assetUrl)) {
                    launch { fetchImageWarm(assetUrl) }
                }
            }
        }
    }
}
