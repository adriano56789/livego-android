package com.livego.app.services

import com.livego.app.ui.screens.i18n.trRaw

import com.livego.app.data.ApiClient
import com.livego.app.data.SocketManager
import io.socket.emitter.Emitter
import org.json.JSONObject

// Réplica de services/ParticipationService.ts — participação por vídeo.
// Estados: IDLE→REQUESTED→ACCEPTED→CONNECTING→CONNECTED→ENDING→ENDED/REJECTED.
// Socket: participation_state + call_invitation (mesmos tipos do web).

enum class ParticipationState { IDLE, REQUESTED, ACCEPTED, CONNECTING, CONNECTED, ENDING, ENDED, REJECTED }

data class ParticipationInfo(
    val invitationId: String = "",
    val hostId: String = "",
    val guestId: String = "",
    val hostName: String? = null,
    val guestName: String? = null,
    val roomId: String = "",
    val streamId: String = "",
)

private fun mapStatus(status: String): ParticipationState = when (status) {
    "pending" -> ParticipationState.REQUESTED
    "accepted" -> ParticipationState.ACCEPTED
    "connecting" -> ParticipationState.CONNECTING
    "connected" -> ParticipationState.CONNECTED
    "ending" -> ParticipationState.ENDING
    "declined" -> ParticipationState.REJECTED
    else -> ParticipationState.ENDED
}

class ParticipationService {
    private var state = ParticipationState.IDLE
    private var info: ParticipationInfo? = null
    private val listeners = mutableSetOf<(ParticipationState, ParticipationInfo?, ParticipationState) -> Unit>()
    private val offFns = mutableListOf<() -> Unit>()
    private var registered = false
    var role: String = "guest"; private set

    val currentState get() = state
    val currentInfo get() = info

    fun subscribe(fn: (ParticipationState, ParticipationInfo?, ParticipationState) -> Unit): () -> Unit {
        listeners += fn
        fn(state, info, state)
        return { listeners.remove(fn) }
    }

    private fun setState(next: ParticipationState, i: ParticipationInfo? = info) {
        if (state == next && this.info == i) return
        val prev = state
        state = next
        info = i
        listeners.forEach { it(next, i, prev) }
    }

    fun init() {
        if (registered) return
        registered = true

        offFns += listen("participation_state") { data ->
            val id = data.optString("id")
            if (id.isEmpty()) return@listen
            val status = mapStatus(data.optString("status"))
            val i = ParticipationInfo(
                invitationId = id,
                hostId = data.optString("hostId"),
                guestId = data.optString("guestId"),
                hostName = data.optString("hostName").ifEmpty { null },
                guestName = data.optString("guestName").ifEmpty { null },
                roomId = data.optString("roomId"),
                streamId = data.optString("streamId"),
            )
            setState(status, i)
        }

        offFns += listen("call_invitation") { data ->
            val type = data.optString("type")
            val inv = data.optJSONObject("invitation") ?: return@listen
            when (type) {
                "call_request" -> {
                    val i = ParticipationInfo(
                        invitationId = inv.optString("id"),
                        hostId = inv.optString("hostId"),
                        guestId = inv.optString("guestId"),
                        guestName = inv.optString("guestName").ifEmpty { null },
                        streamId = inv.optString("streamId"),
                        roomId = inv.optString("roomId"),
                    )
                    setState(ParticipationState.CONNECTING, i)
                }
                "call_joined", "call_connecting" -> info?.let { setState(ParticipationState.CONNECTING, it) }
                "call_connected" -> info?.let { setState(ParticipationState.CONNECTED, it) }
                "call_ended", "call_removed", "call_left" -> info?.let { setState(ParticipationState.ENDED, it) }
                "invitation_declined", "participation_rejected" -> info?.let { setState(ParticipationState.REJECTED, it) }
            }
        }
    }

    private fun listen(event: String, block: (JSONObject) -> Unit): () -> Unit {
        val l = Emitter.Listener { args ->
            (args.getOrNull(0) as? JSONObject)?.let(block)
        }
        SocketManager.on(event, l)
        return { SocketManager.off(event, l) }
    }

    fun dispose() {
        offFns.forEach { it() }
        offFns.clear()
        registered = false
        state = ParticipationState.IDLE
        info = null
    }

    // ── Ações ────────────────────────────────────────────────────────
    suspend fun requestToJoin(hostId: String, streamId: String): Pair<Boolean, String?> {
        return try {
            val res = ApiClient.api.callRequest(mapOf("hostId" to hostId, "streamId" to streamId))
            if (res["success"] != true) {
                return false to (res["error"]?.toString() ?: trRaw("Não foi possível pedir participação."))
            }
            info = ParticipationInfo(
                invitationId = res["invitationId"]?.toString() ?: "",
                hostId = hostId, streamId = streamId, roomId = streamId,
            )
            role = "guest"
            setState(ParticipationState.REQUESTED)
            true to null
        } catch (e: Exception) {
            false to (e.message ?: trRaw("Erro ao solicitar participação."))
        }
    }

    suspend fun hostAccept(participationId: String): Boolean {
        return try {
            val res = ApiClient.api.callHostRespond(mapOf(
                "participationId" to participationId, "response" to "accept",
            ))
            if (res["success"] == true) {
                role = "host"; setState(ParticipationState.ACCEPTED); true
            } else false
        } catch (_: Exception) { false }
    }

    suspend fun hostReject(participationId: String): Boolean {
        return try {
            val res = ApiClient.api.callHostRespond(mapOf(
                "participationId" to participationId, "response" to "decline",
            ))
            res["success"] == true
        } catch (_: Exception) { false }
    }

    suspend fun reportConnecting() {
        info?.invitationId?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callConnecting(mapOf("invitationId" to it)) } catch (_: Exception) {}
            setState(ParticipationState.CONNECTING)
        }
    }
    suspend fun reportConnected() {
        info?.invitationId?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callConnected(mapOf("invitationId" to it)) } catch (_: Exception) {}
            setState(ParticipationState.CONNECTED)
        }
    }
    suspend fun reportReconnect() {
        info?.invitationId?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callReconnect(mapOf("invitationId" to it)) } catch (_: Exception) {}
            setState(ParticipationState.CONNECTING)
        }
    }
    suspend fun leave() {
        val id = info?.invitationId
        setState(ParticipationState.ENDING)
        id?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callLeave(mapOf("invitationId" to it)) } catch (_: Exception) {}
        }
        setState(ParticipationState.ENDED)
    }
    suspend fun hostRemove(participationId: String? = null) {
        val id = participationId ?: info?.invitationId
        setState(ParticipationState.ENDING)
        id?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callRemove(mapOf("invitationId" to it)) } catch (_: Exception) {}
        }
        setState(ParticipationState.ENDED)
    }
    suspend fun end() {
        val id = info?.invitationId
        setState(ParticipationState.ENDING)
        id?.takeIf { it.isNotEmpty() }?.let {
            try { ApiClient.api.callEnd(mapOf("invitationId" to it)) } catch (_: Exception) {}
        }
        setState(ParticipationState.ENDED)
    }
    fun reset() {
        state = ParticipationState.IDLE
        info = null
    }
}
