package com.livego.app.services

import com.livego.app.data.ApiClient
import com.livego.app.hooks.DraftStreamer
import org.json.JSONObject

// Réplica de services/streamService.ts — wrappers finos sobre a API de streams.

object StreamService {
    suspend fun createStream(userId: String, streamData: Map<String, Any?>): DraftStreamer? {
        val response = ApiClient.api.createStream(JSONObject(streamData).put("userId", userId))
        val streamResponse = response["stream"] ?: response
        if (streamResponse !is Map<*, *>) throw Exception("Invalid response format")
        @Suppress("UNCHECKED_CAST")
        val m = streamResponse as Map<String, Any?>
        val id = (m["id"] ?: m["streamId"] ?: m["_id"])?.toString()
            ?: throw Exception("Stream created without valid ID")
        return DraftStreamer(
            id = id,
            hostId = m["hostId"]?.toString() ?: userId,
            name = m["name"]?.toString() ?: "",
            avatar = (m["avatar"] ?: m["avatarUrl"])?.toString() ?: "",
            location = m["location"]?.toString() ?: "",
            time = m["time"]?.toString() ?: "",
            message = (m["message"] ?: m["description"])?.toString() ?: "",
            tags = (m["tags"] as? List<*>)?.map { it.toString() } ?: emptyList(),
            isLive = m["isLive"] as? Boolean ?: false,
            isPrivate = m["isPrivate"] as? Boolean ?: false,
            entryFee = (m["entryFee"] as? Number)?.toInt() ?: 0,
            streamStatus = m["streamStatus"]?.toString() ?: "draft",
            streamKey = m["streamKey"]?.toString() ?: id,
            viewers = (m["viewers"] as? Number)?.toInt() ?: 0,
            country = m["country"]?.toString() ?: "global",
            playbackUrl = m["playbackUrl"]?.toString(),
            webrtcUrl = m["webrtcUrl"]?.toString(),
        )
    }

    suspend fun saveStream(streamId: String, streamData: Map<String, Any?>): Map<String, Any?> =
        ApiClient.api.saveStream(streamId, streamData)

    suspend fun uploadCover(streamId: String, coverUrl: String): Map<String, Any?> =
        ApiClient.api.uploadStreamCover(streamId, mapOf("coverUrl" to coverUrl))

    suspend fun saveStreamUrls(streamId: String, urlsData: Map<String, Any?>): Map<String, Any?> =
        ApiClient.api.saveStreamUrls(streamId, urlsData)

    /** generateDefaultUrls — playback=WHEP play, webrtc=WHIP publish. */
    fun generateDefaultUrls(streamId: String): Map<String, String> = mapOf(
        "rtmpIngestUrl" to "",
        "srtIngestUrl" to "",
        "playbackUrl" to whepPlayUrl(streamId),
        "webrtcUrl" to whipPublishUrl(streamId),
    )

    data class Validation(val isValid: Boolean, val errors: List<String>)

    fun validateStream(stream: DraftStreamer): Validation {
        val errors = mutableListOf<String>()
        if (stream.id.isEmpty()) errors += "Stream ID is required"
        if (stream.name.isEmpty()) errors += "Stream name is required"
        if (stream.hostId.isEmpty()) errors += "Host ID is required"
        if (!stream.isLive) errors += "Stream must be live"
        return Validation(errors.isEmpty(), errors)
    }
}
