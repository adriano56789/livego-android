package com.livego.app.services

import com.livego.app.data.ApiClient
import org.json.JSONObject

/**
 * LiveKitTokenClient — chama o backend para ganhar o token de sala do LiveKit.
 *
 * Contratos (backend: LivekitRoutes / LiveKitController / LiveKitLiveController):
 *   POST /api/livekit/live/start  { userId, title, category, isPrivate }
 *   POST /api/livekit/live/join   { roomId, userId }
 *   POST /api/livekit/live/stop   { roomId, userId }
 *   POST /api/livekit/token      { type: "voice", id: roomId }
 *
 * Todos devolvem { token, url, ... }. A URL de sinalização vem do backend,
 * não do app: wss://rtc.livego.lat é só o fallback.
 */
object LiveKitTokenClient {

    class LiveKitToken(
        val token: String,
        val url: String,
        val roomId: String,
        val canPublish: Boolean,
    ) {
        override fun toString(): String =
            "LiveKitToken(room=$roomId, canPublish=$canPublish, url=$url)"
    }

    /**
     * Inicia a transmissão do host no LiveKit.
     * @param streamId stream do app (usado só para guardar referência).
     * @param title título da live (vira o nome da sala no backend).
     */
    suspend fun start(
        userId: String,
        streamId: String,
        title: String? = null,
        category: String = "popular",
        isPrivate: Boolean = false,
    ): LiveKitToken {
        val body = JSONObject().apply {
            put("userId", userId)
            // O backend usa o streamId da sala no banco; o nome da sala no
            // LiveKit fica `live_<hostId>` na nossa conta (o doc do stream tem
            // id = hostId e streamKey = `stream_<hostId>` — o viewer entra na
            // MESMA sala, senão ninguém vê nada).
            // id = hostId e streamKey = `stream_<hostId>` — o viewer entra na
            // MESMA sala, senão ninguém vê nada).
            put("streamId", streamId)
            put("title", title?.takeIf { it.isNotBlank() } ?: streamId)
            put("category", category)
            put("isPrivate", isPrivate)
        }
        val res = ApiClient.api.livekitStart(bodyToMap(body))
        val room = str(res, "roomId").ifBlank { "live_$streamId" }
        return tokenOf(res, room, canPublish = true)
    }

    /** Entra na sala de transmissão como espectador. */
    suspend fun join(userId: String, roomId: String): LiveKitToken {
        val body = JSONObject().apply {
            put("roomId", roomId)
            put("userId", userId)
        }
        val res = ApiClient.api.livekitJoin(bodyToMap(body))
        val room = str(res, "roomId").ifBlank { roomId }
        return tokenOf(res, room, canPublish = false)
    }

    /** Encerra a live no backend (registro). Não derruba a sala no LiveKit. */
    suspend fun stop(userId: String, roomId: String) {
        val body = JSONObject().apply {
            put("roomId", roomId)
            put("userId", userId)
        }
        runCatching { ApiClient.api.livekitStop(bodyToMap(body)) }
    }

    /** Token de uma sala de voz (type=voice). Pode publicar se estiver no palco. */
    suspend fun voiceToken(userId: String, roomId: String): LiveKitToken {
        val body = JSONObject().apply {
            put("type", "voice")
            put("id", roomId)
            put("userId", userId)
        }
        val res = ApiClient.api.livekitVoiceToken(bodyToMap(body))
        val room = str(res, "room").ifBlank { str(res, "roomId").ifBlank { roomId } }
        val canPublish = res["canPublish"] as? Boolean ?: false
        return tokenOf(res, room, canPublish)
    }

    private fun tokenOf(res: Map<String, Any?>, room: String, canPublish: Boolean): LiveKitToken {
        val token = str(res, "token").ifBlank { res["data"]?.toString().orEmpty() }
            .ifBlank { throw IllegalStateException("O backend não devolveu o token LiveKit.") }
        val url = str(res, "url").ifBlank { com.livego.app.core.Env.LIVEKIT_URL }
        return LiveKitToken(token, url, room, canPublish)
    }

    private fun str(m: Map<String, Any?>?, key: String): String =
        m?.get(key)?.let { if (it is String) it else it.toString() } ?: ""

    private fun bodyToMap(json: JSONObject): Map<String, Any?> =
        com.livego.app.ui.modals.bodyToMap(json)
}