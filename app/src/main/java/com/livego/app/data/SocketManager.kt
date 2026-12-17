package com.livego.app.data

import com.livego.app.core.Env
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Socket.IO — equivalente ao services/socketService.ts do web.
 * Eventos usados pela live: live_message, live_caption, user_joined_stream,
 * live_gift_received, stream_liked, viewer presence etc.
 */
object SocketManager {
    private var socket: Socket? = null
    private val listeners = mutableMapOf<String, CopyOnWriteArrayList<Emitter.Listener>>()

    @Synchronized
    fun connect(token: String?, userId: String? = null): Socket {
        if (socket?.connected() == true) return socket!!
        socket?.disconnect()
        val opts = IO.Options().apply {
            transports = arrayOf("websocket")
            reconnection = true
            auth = mutableMapOf(
                // O servidor deve validar o token e identificar o usuário por ele.
                // O campo "userId" existe só para compatibilidade com o web e
                // NÃO deve ser usado para autorizar a sessão.
                "token" to (token ?: ""),
                "userId" to (userId ?: ""),
            )
        }
        socket = IO.socket(Env.WS_URL, opts)
        // Re-registrar listeners após reconnect (socket novo mantém mapa local)
        socket!!.connect()
        return socket!!
    }

    fun socket(): Socket? = socket

    fun on(event: String, listener: Emitter.Listener) {
        listeners.getOrPut(event) { CopyOnWriteArrayList() }.add(listener)
        socket?.on(event, listener)
    }

    fun off(event: String, listener: Emitter.Listener) {
        listeners[event]?.remove(listener)
        socket?.off(event, listener)
    }

    fun emit(event: String, json: JSONObject) {
        socket?.emit(event, json)
    }

    // ── Atalhos do domínio live (payloads idênticos ao web) ──────────
    // Web: emitJoinStream emite APENAS 'join_stream' — o backend responde com
    // user_joined_stream / user:join / online_users_updated / online_counts_updated.
    // O caminho protobuf ('user_joined') está quebrado no backend — não emitir.
    fun joinStream(streamId: String, userId: String, userName: String, userAvatar: String = "") {
        emit("join_stream", JSONObject().apply {
            put("streamId", streamId); put("userId", userId); put("userName", userName)
            put("userAvatar", userAvatar)
        })
    }

    fun sendChat(streamId: String, userId: String, userName: String, text: String, avatarUrl: String = "") {
        // Backend só usa streamId/userId/text (enriquece nome/avatar/nível do DB)
        emit("send_live_message", JSONObject().apply {
            put("streamId", streamId); put("userId", userId); put("userName", userName)
            put("text", text); put("userAvatar", avatarUrl)
        })
    }

    fun leaveStream(streamId: String, userId: String) {
        emit("leave_stream", JSONObject().apply {
            put("streamId", streamId); put("userId", userId)
        })
    }

    fun disconnect() {
        socket?.disconnect()
        socket = null
    }
}
