package com.livego.app.services

import android.util.Log
import com.livego.app.core.Env
import com.livego.app.data.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Carrega STUN/TURN do backend (`GET /api/api/ice-servers`).
 * O backend devolve o TURN do coturn com credencial temporária HMAC (TTL 5 min).
 * Sem usuário/stream ou se a API falhar, usa apenas STUN como fallback.
 */
object IceConfigLoader {
    private const val TAG = "IceConfigLoader"

    suspend fun load(userId: String?, streamId: String?): IceConfig = withContext(Dispatchers.IO) {
        val fallback = IceConfig(stunUrls = Env.defaultStunUrls, turnServers = emptyList())
        if (userId.isNullOrBlank() || streamId.isNullOrBlank()) return@withContext fallback
        try {
            val body = ApiClient.api.getIceServersForStream(userId, streamId)
            parse(body) ?: fallback
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao obter ICE do backend: ${e.message}")
            fallback
        }
    }

    private fun parse(body: Map<String, Any?>): IceConfig? {
        val rawServers = body["iceServers"] as? List<*> ?: return null
        val stunUrls = mutableListOf<String>()
        val turnServers = mutableListOf<TurnServer>()

        for (item in rawServers) {
            val map = item as? Map<*, *> ?: continue
            val urls = when (val value = map["urls"]) {
                is List<*> -> value.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } }
                is String -> listOf(value).filter { it.isNotBlank() }
                else -> emptyList()
            }
            if (urls.isEmpty()) continue

            val stun = urls.filter {
                it.startsWith("stun:", ignoreCase = true) || it.startsWith("stuns:", ignoreCase = true)
            }
            val turn = urls.filter {
                it.startsWith("turn:", ignoreCase = true) || it.startsWith("turns:", ignoreCase = true)
            }
            stunUrls += stun

            val username = map["username"]?.toString()?.takeIf { it.isNotBlank() }
            val credential = map["credential"]?.toString()?.takeIf { it.isNotBlank() }
            if (turn.isNotEmpty() && username != null && credential != null) {
                turnServers += TurnServer(urls = turn, username = username, credential = credential)
            }
        }

        if (stunUrls.isEmpty() && turnServers.isEmpty()) return null
        return IceConfig(
            stunUrls = (listOf(Env.STUN_URL) + stunUrls).distinct(),
            turnServers = turnServers,
        )
    }
}
