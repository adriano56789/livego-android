package com.livego.app.services

import android.content.Context
import android.util.Log
import com.livego.app.data.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.webrtc.MediaStreamTrack
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/callService.ts — chamada de vídeo 1:1.
// Mesma máquina de estados (idle→requesting→ringing→connecting→active→ending),
// mesmos endpoints REST (call-invitation/*) e mesma convenção de streamKey
// (guest_<id> WHIP / stream_<id> host). Mídia via PublishEngine/WhepClient.

enum class CallState { idle, requesting, ringing, connecting, active, ending }

data class CallInfo(
    val invitationId: String,
    val hostId: String,
    val guestId: String = "",
    val guestName: String? = null,
    val guestAvatar: String? = null,
    val guestStreamKey: String = "",
    val hostStreamKey: String = "",
    val roomId: String = "",
    val streamId: String = "",
)

interface CallListeners {
    fun stateChanged(prev: CallState, next: CallState) {}
    fun error(code: String, message: String) {}
}

class CallService(
    private val scope: CoroutineScope,
    private val context: Context?,
    private val currentUserId: () -> String,
    private val publishEngineFactory: (suspend () -> PublishEngine.LocalMedia?)? = null,
) {
    private var state = CallState.idle
    private var role: String? = null  // 'guest' | 'host'
    private var callInfo: CallInfo? = null
    private var publishEngine: PublishEngine? = null
    private var remoteResult: WhepResult? = null
    private var micEnabled = true
    private var cameraEnabled = true
    private var destroyed = false
    private var listeners: CallListeners = object : CallListeners {}

    val currentState get() = state
    val info get() = callInfo
    val currentRole get() = role
    /** Sessão de convidado ativa — usada pela StreamRoom p/ recuperar o PiP. */
    val guestSession: CallInfo?
        get() = if (role == "guest" && state != CallState.idle) callInfo else null

    fun on(l: CallListeners) { listeners = l }

    companion object {
        /** StreamKey WHIP/WHEP da câmera do convidado — convenção do PiP do host. */
        fun guestStreamKey(guestId: String) = "guest_$guestId"
    }

    private fun setState(next: CallState) {
        if (state == next) return
        val prev = state
        state = next
        listeners.stateChanged(prev, next)
    }

    private fun emitError(code: String, msg: String) {
        Log.e("CallService", "$code: $msg")
        listeners.error(code, msg)
    }

    /** requestCall — convidado solicita chamada ao host. */
    suspend fun requestCall(hostId: String, streamId: String) {
        if (destroyed || state != CallState.idle) return
        setState(CallState.requesting)
        try {
            val res = ApiClient.api.callRequest(mapOf(
                "hostId" to hostId, "streamId" to streamId,
            ))
            if (res["success"] != true) throw Exception("Falha ao solicitar chamada")
            callInfo = CallInfo(
                invitationId = res["invitationId"]?.toString() ?: "",
                hostId = hostId,
                guestStreamKey = res["guestStreamKey"]?.toString() ?: "",
                hostStreamKey = "stream_$hostId",
                roomId = streamId,
                streamId = streamId,
            )
            setState(CallState.ringing)
        } catch (e: Exception) {
            setState(CallState.idle)
            emitError("REQUEST_FAILED", e.message ?: "Erro ao solicitar chamada")
            throw e
        }
    }

    /** respondToCall — resposta genérica (host ou guest). */
    suspend fun respondToCall(invitationId: String, accept: Boolean, guestStreamKey: String? = null) {
        try {
            val res = ApiClient.api.callRespond(mapOf(
                "invitationId" to invitationId,
                "response" to if (accept) "accept" else "decline",
            ))
            if (res["success"] != true) throw Exception("Falha ao responder chamada")
            val key = guestStreamKey ?: res["guestStreamKey"]?.toString() ?: ""
            callInfo = callInfo?.copy(guestStreamKey = key)
        } catch (e: Exception) {
            emitError("RESPOND_FAILED", e.message ?: "Erro ao responder chamada")
            throw e
        }
    }

    /**
     * acceptAsGuest — convidado aceita dentro da live:
     * 1. responde 'accept' (notifica host via socket);
     * 2. publica a própria câmera via WHIP sob guest_<id> — é esse stream
     *    que o PiP do host reproduz via WHEP. O convidado não dá play em
     *    nada: o vídeo do host já é a transmissão principal (self-view).
     */
    suspend fun acceptAsGuest(invitationId: String, hostId: String, streamId: String) {
        if (destroyed || state != CallState.idle) return
        val guestId = currentUserId()
        if (guestId.isEmpty()) {
            emitError("NO_USER", "Usuário não identificado para a chamada")
            return
        }
        setState(CallState.requesting)

        // captura de câmera EM PARALELO com o respond (regra do web — gesto)
        val camDeferred = scope.async(Dispatchers.IO) {
            publishEngineFactory?.invoke()
        }

        try {
            val res = ApiClient.api.callRespond(mapOf(
                "invitationId" to invitationId, "response" to "accept",
            ))
            if (res["success"] != true) throw Exception("Falha ao aceitar chamada")
        } catch (e: Exception) {
            setState(CallState.idle)
            emitError("RESPOND_FAILED", e.message ?: "Erro ao aceitar chamada")
            throw e
        }

        val guestKey = guestStreamKey(guestId)
        callInfo = CallInfo(
            invitationId = invitationId,
            hostId = hostId,
            guestId = guestId,
            guestStreamKey = guestKey,
            hostStreamKey = streamId,
            roomId = streamId,
            streamId = streamId,
        )
        role = "guest"

        try {
            val media = camDeferred.await()
            if (media != null) {
                publishEngine = PublishEngine(context, scope) { media }
                publishEngine?.start(guestKey, preCaptured = media)
            }
            setState(CallState.active)
        } catch (e: Exception) {
            emitError("PUBLISH_FAILED", e.message ?: "Falha ao publicar câmera")
            setState(CallState.idle)
        }
    }

    /** resumeAsGuest — retoma sessão sem chamar respond de novo. */
    suspend fun resumeAsGuest(invitationId: String, hostId: String, streamId: String) {
        if (destroyed || state != CallState.idle) return
        val guestId = currentUserId()
        callInfo = CallInfo(
            invitationId = invitationId, hostId = hostId, guestId = guestId,
            guestStreamKey = guestStreamKey(guestId), hostStreamKey = streamId,
            roomId = streamId, streamId = streamId,
        )
        role = "guest"
        setState(CallState.active)
    }

    /** acceptAsHost — host aceita a chamada do convidado. */
    suspend fun acceptAsHost(invitationId: String, guestStreamKey: String, streamId: String) {
        try {
            val res = ApiClient.api.callHostRespond(mapOf(
                "invitationId" to invitationId, "response" to "accept",
            ))
            if (res["success"] != true) throw Exception("Falha ao aceitar chamada")
        } catch (e: Exception) {
            emitError("RESPOND_FAILED", e.message ?: "Erro ao aceitar chamada")
            throw e
        }
        val guestId = callInfo?.guestId ?: ""
        callInfo = CallInfo(
            invitationId = invitationId, hostId = currentUserId(), guestId = guestId,
            guestStreamKey = guestStreamKey, hostStreamKey = streamId,
            roomId = streamId, streamId = streamId,
        )
        role = "host"
        setState(CallState.active)
        // host dá play no guestStreamKey via WHEP — wiring na fase de funções
    }

    /** endCall — encerra a chamada (REST + cleanup). */
    suspend fun endCall() {
        val info = callInfo ?: return
        try {
            ApiClient.api.callEnd(mapOf("invitationId" to info.invitationId))
        } catch (_: Exception) {}
        setState(CallState.ending)
        cleanup()
        setState(CallState.idle)
    }

    /** leaveCall — convidado sai sem encerrar pro host. */
    suspend fun leaveCall() {
        val info = callInfo ?: return
        try {
            ApiClient.api.callLeave(mapOf("invitationId" to info.invitationId))
        } catch (_: Exception) {}
        setState(CallState.ending)
        cleanup()
        setState(CallState.idle)
    }

    /** notifyConnected/notifyConnecting — sinalização de estado pro outro lado. */
    suspend fun notifyConnected() {
        callInfo?.let {
            try { ApiClient.api.callConnected(mapOf("invitationId" to it.invitationId)) } catch (_: Exception) {}
        }
    }
    suspend fun notifyConnecting() {
        callInfo?.let {
            try { ApiClient.api.callConnecting(mapOf("invitationId" to it.invitationId)) } catch (_: Exception) {}
        }
    }

    fun setMicEnabled(enabled: Boolean) {
        micEnabled = enabled
        // emite call_media_state pro outro lado (badge mic off no PiP)
        callInfo?.let {
            scope.launch(Dispatchers.IO) {
                try {
                    com.livego.app.data.SocketManager.emit("call_media_state", org.json.JSONObject().apply {
                        put("invitationId", it.invitationId)
                        put("micEnabled", micEnabled)
                        put("cameraEnabled", cameraEnabled)
                    })
                } catch (_: Exception) {}
            }
        }
    }
    fun setCameraEnabled(enabled: Boolean) {
        cameraEnabled = enabled
        callInfo?.let {
            scope.launch(Dispatchers.IO) {
                try {
                    com.livego.app.data.SocketManager.emit("call_media_state", org.json.JSONObject().apply {
                        put("invitationId", it.invitationId)
                        put("micEnabled", micEnabled)
                        put("cameraEnabled", cameraEnabled)
                    })
                } catch (_: Exception) {}
            }
        }
    }

    private fun cleanup() {
        publishEngine?.stop()
        publishEngine = null
        remoteResult?.let { WhepClient.close(it) }
        remoteResult = null
        micEnabled = true; cameraEnabled = true
        callInfo = null
    }

    fun destroy() {
        destroyed = true
        cleanup()
        role = null
        state = CallState.idle
    }
}
