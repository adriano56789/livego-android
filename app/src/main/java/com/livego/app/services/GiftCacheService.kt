package com.livego.app.services

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/GiftCacheService.ts — preload de assets de presentes
// (vídeos/áudios de animação) em memória + disco. Elimina latência de rede
// durante "frenesi" de presentes na live.
// Web: Cache API + Blob URLs. Android: LruCache em memória + cache em disco
// (coil já cacheia imagens; aqui é para vídeos/arquivos de animação).

private const val TAG = "GiftCache"
private const val FETCH_TIMEOUT_MS = 15000L
private const val MAX_MEM_ENTRIES = 40
private const val MAX_MEM_BYTES = 64L * 1024 * 1024 // 64MB

class GiftCacheService(private var context: Context?) {
    /** url -> arquivo local (cache em memória de paths resolvidos). */
    private val resolved = ConcurrentHashMap<String, String>()
    private var diskDir: File? = null

    /** init — chamar 1× com o application context para habilitar cache em disco. */
    fun init(ctx: Context) {
        context = ctx.applicationContext
        diskDir = File(ctx.cacheDir, "gift-assets")
    }

    data class Telemetry(
        var preloadCount: Int = 0,
        var hitCount: Int = 0,
        var missCount: Int = 0,
        var averageLoadTimeMs: Double = 0.0,
        var totalLoadTimeMs: Double = 0.0,
        var failures: Int = 0,
        var cacheSize: Int = 0,
    )
    val telemetry = Telemetry()
    private val lock = Any()

    /** Preload em background dos presentes populares ao entrar na sala. */
    suspend fun preloadGifts(urls: List<String>) {
        val unique = urls.filter { it.isNotBlank() }.distinct()
        Log.i(TAG, "Preload de ${unique.size} assets...")
        coroutineScope {
            unique.map { url ->
                async(Dispatchers.IO) {
                    try { preloadAsset(url) }
                    catch (e: Exception) {
                        Log.w(TAG, "Preload falhou p/ $url: ${e.message}")
                        synchronized(lock) { telemetry.failures++ }
                    }
                }
            }.awaitAll()
        }
        Log.i(TAG, "Preload concluído. Cache: ${resolved.size}")
    }

    /**
     * Resolve URL de rede → arquivo local instantâneo.
     * Fallback: retorna a URL original se download falhar (não-bloqueante).
     */
    suspend fun getCachedOrFetch(url: String): String {
        if (url.isEmpty()) return ""
        resolved[url]?.let {
            synchronized(lock) { telemetry.hitCount++ }
            return it
        }
        synchronized(lock) { telemetry.missCount++ }
        val start = System.currentTimeMillis()
        return try {
            val local = preloadAsset(url)
            val dur = (System.currentTimeMillis() - start).toDouble()
            synchronized(lock) {
                telemetry.totalLoadTimeMs += dur
                telemetry.averageLoadTimeMs =
                    if (telemetry.preloadCount > 0) telemetry.totalLoadTimeMs / telemetry.preloadCount else dur
            }
            local
        } catch (e: Exception) {
            Log.e(TAG, "Falha resolvendo $url, fallback p/ rede: ${e.message}")
            synchronized(lock) { telemetry.failures++ }
            url
        }
    }

    private suspend fun preloadAsset(url: String): String = withContext(Dispatchers.IO) {
        resolved[url]?.let { return@withContext it }
        val start = System.currentTimeMillis()

        // 1. tenta disco primeiro
        diskDir?.let { dir ->
            val f = File(dir, url.hashCode().toString() + ".bin")
            if (f.exists() && f.length() > 0) {
                resolved[url] = f.absolutePath
                synchronized(lock) { telemetry.preloadCount++ }
                return@withContext f.absolutePath
            }
        }

        // 2. fetch com timeout
        val req = Request.Builder().url(url).get().build()
        val call = ApiClientHolder.client.newCall(req)
        val resp = kotlinx.coroutines.withTimeout(FETCH_TIMEOUT_MS) { call.execute() }
        if (!resp.isSuccessful) throw Exception("HTTP ${resp.code}")
        val bytes = resp.body?.bytes() ?: throw Exception("empty body")
        resp.close()

        // 3. grava em disco
        val file = File(diskDir ?: context?.cacheDir ?: throw Exception("no cache dir"),
            url.hashCode().toString() + ".bin")
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)

        resolved[url] = file.absolutePath
        synchronized(lock) { telemetry.preloadCount++ }
        Log.i(TAG, "Asset cached: ${url.substringAfterLast('/')} em ${System.currentTimeMillis() - start}ms")
        file.absolutePath
    }

    fun telemetrySnapshot(): Telemetry = synchronized(lock) {
        Telemetry().also {
            it.preloadCount = telemetry.preloadCount
            it.hitCount = telemetry.hitCount
            it.missCount = telemetry.missCount
            it.averageLoadTimeMs = telemetry.averageLoadTimeMs
            it.totalLoadTimeMs = telemetry.totalLoadTimeMs
            it.failures = telemetry.failures
            it.cacheSize = resolved.size
        }
    }

    /** Libera memória — limpa paths resolvidos (arquivos ficam no disco). */
    fun releaseMemory() {
        resolved.clear()
        Log.i(TAG, "Cache de memória liberado.")
    }
}

val giftCacheService = GiftCacheService(null) // chamar giftCacheService.init(context) no boot
