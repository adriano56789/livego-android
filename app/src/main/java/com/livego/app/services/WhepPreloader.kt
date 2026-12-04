package com.livego.app.services

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/WhepPreloader.ts — pré-conexão WHEP.
// TTL 60s, máx 4 entradas, uso único (take remove do cache), falha nunca
// fica guardada. No Android o "connect" é a suspend fun injetada (WhepClient).

private const val TTL_MS = 60_000L
private const val MAX_ENTRIES = 4

private class PreloadEntry(
    val promise: CompletableDeferred<WhepResult>,
    val createdAt: Long,
)

object WhepPreloader {
    private val cache = ConcurrentHashMap<String, PreloadEntry>()

    /** preload — inicia (ou reaproveita) a conexão WHEP. Nunca lança. */
    fun preload(scope: CoroutineScope, streamKey: String, connect: suspend () -> WhepResult) {
        if (streamKey.isEmpty() || cache.containsKey(streamKey)) return
        sweep()

        val promise = CompletableDeferred<WhepResult>()
        val entry = PreloadEntry(promise, System.currentTimeMillis())
        cache[streamKey] = entry

        scope.launch(Dispatchers.IO) {
            try {
                promise.complete(connect())
            } catch (e: Exception) {
                // falha nunca fica guardada — apaga e deixa engine cair pro connect normal
                cache.remove(streamKey, entry)
                promise.completeExceptionally(e)
            }
        }

        // TTL sweep
        scope.launch(Dispatchers.IO) {
            delay(TTL_MS)
            cache.remove(streamKey, entry)
        }
    }

    /** take — uso único: devolve a conexão pronta (dono passa a ser o caller). */
    fun take(streamKey: String): CompletableDeferred<WhepResult>? {
        val entry = cache.remove(streamKey) ?: return null
        if (System.currentTimeMillis() - entry.createdAt > TTL_MS) return null
        return entry.promise
    }

    /** cancel — descarta a pré-conexão. */
    fun cancel(streamKey: String) {
        cache.remove(streamKey)
    }

    private fun sweep() {
        val now = System.currentTimeMillis()
        cache.entries.removeAll { now - it.value.createdAt > TTL_MS }
        while (cache.size > MAX_ENTRIES) {
            val oldest = cache.entries.minByOrNull { it.value.createdAt }?.key ?: break
            cache.remove(oldest)
        }
    }
}
