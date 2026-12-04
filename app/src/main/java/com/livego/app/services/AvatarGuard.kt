package com.livego.app.services

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.util.Log
import com.livego.app.data.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Réplica de services/avatarGuard.ts — bloqueia foto de perfil idêntica à
// de outra conta (anti-impersonação). 100% local: hash perceptual aHash
// 8x8 (64 bits) + distância de Hamming. Nome continua salvando — só a FOTO
// copiada é bloqueada com "Não permitido".

private const val HASH_SIZE = 8
private const val HAMMING_THRESHOLD = 8
private const val TAG = "AvatarGuard"

private val hashCache = java.util.concurrent.ConcurrentHashMap<String, String?>()

/** aHash perceptual 8x8 — equivalente ao canvas 8x8 do web. */
fun computeAHash(bitmap: Bitmap): String? {
    return try {
        // Recorte quadrado central (cover) — ignora diferença de proporção
        val side = minOf(bitmap.width, bitmap.height)
        if (side <= 0) return null
        val sx = (bitmap.width - side) / 2f
        val sy = (bitmap.height - side) / 2f
        val scaled = Bitmap.createScaledBitmap(
            Bitmap.createBitmap(bitmap, sx.toInt(), sy.toInt(), side, side),
            HASH_SIZE, HASH_SIZE, true,
        )
        val pixels = IntArray(HASH_SIZE * HASH_SIZE)
        scaled.getPixels(pixels, 0, HASH_SIZE, 0, 0, HASH_SIZE, HASH_SIZE)
        scaled.recycle()

        val grays = DoubleArray(pixels.size) { i ->
            val p = pixels[i]
            0.299 * ((p shr 16) and 0xFF) +
                0.587 * ((p shr 8) and 0xFF) +
                0.114 * (p and 0xFF)
        }
        val avg = grays.average()
        buildString(HASH_SIZE * HASH_SIZE) {
            for (g in grays) append(if (g >= avg) '1' else '0')
        }
    } catch (e: Exception) {
        Log.w(TAG, "computeHash falhou: ${e.message}")
        null
    }
}

fun hammingDistance(a: String?, b: String?): Int {
    if (a == null || b == null || a.length != b.length) return 64
    var d = 0
    for (i in a.indices) if (a[i] != b[i]) d++
    return d
}

private suspend fun hashFromUrl(url: String): String? = withContext(Dispatchers.IO) {
    if (hashCache.containsKey(url)) return@withContext hashCache[url]
    val h = try {
        val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.instanceFollowRedirects = true
        val bmp = android.graphics.BitmapFactory.decodeStream(conn.inputStream)
        conn.disconnect()
        bmp?.let { computeAHash(it) }
    } catch (e: Exception) {
        null
    }
    hashCache[url] = h
    h
}

/** Hashes de todos os avatares existentes (com cache em memória). */
private suspend fun getExistingAvatarHashes(): List<String> {
    return try {
        val users = ApiClient.api.getAllUsers()
        val urls = users.mapNotNull { u ->
            (u["avatarUrl"] as? String)?.takeIf { it.startsWith("http") }
        }
        urls.mapNotNull { hashFromUrl(it) }
    } catch (e: Exception) {
        emptyList()
    }
}

data class AvatarCheckResult(
    val blocked: Boolean,
    val reason: String? = null, // 'copy' | 'error'
)

/**
 * Verifica se o bitmap escolhido é cópia da foto de outra conta.
 * Chamar ANTES de aplicar/salvar o novo avatar.
 */
suspend fun checkAvatarIsCopy(bitmap: Bitmap): AvatarCheckResult {
    return try {
        val fileHash = computeAHash(bitmap)
        val existing = getExistingAvatarHashes()
        if (fileHash == null) return AvatarCheckResult(blocked = false)
        for (h in existing) {
            if (hammingDistance(fileHash, h) <= HAMMING_THRESHOLD) {
                return AvatarCheckResult(blocked = true, reason = "copy")
            }
        }
        AvatarCheckResult(blocked = false)
    } catch (e: Exception) {
        // Falha na verificação NÃO bloqueia (não pune usuário por bug)
        AvatarCheckResult(blocked = false, reason = "error")
    }
}
