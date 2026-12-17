package com.livego.app.hooks

import com.livego.app.data.SocketManager
import com.livego.app.data.TokenStore
import io.socket.emitter.Emitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

// Réplica de hooks/useStreamChat.ts — mesma máquina de eventos do web:
// normalização 'stream_' → sala crua, join_stream, dedupe de mensagens/
// presentes/entradas, deadRoom após stream_ended, listeners socket→callbacks.
// Usa SocketManager.on/off para os listeners sobreviverem a reconnect.

/** Eventos emitidos via onEvent (mesmos nomes do web). */
sealed interface StreamChatEvent {
    data class ChatMessage(val data: JSONObject) : StreamChatEvent
    data class Gift(val data: JSONObject) : StreamChatEvent
    data class Like(val data: JSONObject) : StreamChatEvent
    data class Unlike(val data: JSONObject) : StreamChatEvent
    data class UserJoined(val data: JSONObject) : StreamChatEvent
    data class UserLeft(val data: JSONObject) : StreamChatEvent
    data class Caption(val data: JSONObject) : StreamChatEvent
    data class Blocked(val data: JSONObject) : StreamChatEvent
    data class Notification(val data: JSONObject) : StreamChatEvent
    data class StreamEnded(val data: JSONObject) : StreamChatEvent
    data class DiamondsUpdated(val data: JSONObject) : StreamChatEvent
    data class CoinsUpdated(val data: JSONObject) : StreamChatEvent
    data class EarningsUpdated(val data: JSONObject) : StreamChatEvent
    data class PkBattleStart(val data: JSONObject) : StreamChatEvent
    data class PkBattleEnd(val data: JSONObject) : StreamChatEvent
    data class PkStarted(val data: JSONObject) : StreamChatEvent
    data class PkScore(val data: JSONObject) : StreamChatEvent
    data class PkHeart(val data: JSONObject) : StreamChatEvent
    data class PkInvite(val data: JSONObject) : StreamChatEvent
    data class PkInviteResponse(val data: JSONObject) : StreamChatEvent
    data class LiveInvite(val data: JSONObject) : StreamChatEvent
    data class LiveInviteTimeout(val data: JSONObject) : StreamChatEvent
    data class LiveInviteResponse(val data: JSONObject) : StreamChatEvent
    data class Roulette(val data: JSONObject) : StreamChatEvent
}

/** Normaliza roomId: backend entra sem prefixo 'stream_' — mesma regra do web. */
fun normalizeStreamId(roomId: String): String =
    if (roomId.startsWith("stream_")) roomId.removePrefix("stream_") else roomId

class StreamChat(
    private val scope: CoroutineScope,
    private val streamId: String,
    private val userId: String,
    private val userName: String = "",
    private val onEvent: (StreamChatEvent) -> Unit = {},
) {
    // dedupe (mesmos refs do web)
    private val knownMessageIds = mutableSetOf<String>()
    private val knownGiftIds = mutableMapOf<String, Long>()   // key → timestamp
    private val knownEntryIds = mutableSetOf<String>()        // user:join + user_joined_stream duplicados
    private var deadRoom = false                               // live encerrada (404)

    private val sid = normalizeStreamId(streamId)
    private val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
    private var joinJob: Job? = null

    /** connect — equivalente ao useEffect do hook web. */
    fun connect() {
        if (sid.isEmpty() || userId.isEmpty()) return
        disconnect()
        deadRoom = false
        knownMessageIds.clear()
        knownGiftIds.clear()
        knownEntryIds.clear()

        SocketManager.connect(TokenStore.token, userId)
        val sock = SocketManager.socket() ?: return

        fun joinRoom() {
            // emitJoinStream — backend responde user_joined_stream/user:join/etc.
            // (web: caminho protobuf 'user_joined' está quebrado — não emitir)
            SocketManager.joinStream(sid, userId, userName.ifEmpty { userId })
        }

        if (sock.connected()) {
            joinRoom()
        } else {
            // late connect — mesma regra do web (once('connect'))
            val once = Emitter.Listener { joinRoom() }
            sock.once("connect", once)
            joinJob = scope.launch(Dispatchers.IO) {
                var tries = 0
                while (!sock.connected() && tries < 40) { delay(500); tries++ }
            }
        }

        // retryOnce — re-join após disconnect (web: socket.on('disconnect'))
        on("disconnect") {
            joinJob?.cancel()
            joinJob = scope.launch(Dispatchers.IO) {
                delay(1000)
                if (!sock.connected()) joinRoom()
            }
        }
        on("connect") { joinRoom() }

        registerListeners()
    }

    private fun on(event: String, block: () -> Unit) {
        val l = Emitter.Listener { block() }
        listeners += event to l
        SocketManager.on(event, l)
    }

    private fun onData(event: String, block: (JSONObject) -> Unit) {
        val l = Emitter.Listener { args ->
            (args.getOrNull(0) as? JSONObject)?.let(block)
        }
        listeners += event to l
        SocketManager.on(event, l)
    }

    private fun registerListeners() {
        // user_joined_stream / user:join / user_joined_chat — dedupe de entrada
        val joinBlock: (JSONObject) -> Unit = joinBlock@{ data ->
            val entryKey = "${data.optString("streamId").ifEmpty { data.optString("roomId") }}_${data.optString("userId").ifEmpty { data.optString("id") }}"
            if (entryKey.endsWith("_") || knownEntryIds.contains(entryKey)) return@joinBlock
            knownEntryIds.add(entryKey)
            if (!deadRoom) onEvent(StreamChatEvent.UserJoined(data))
        }
        listOf("user_joined_stream", "user:join", "user_joined_chat").forEach { onData(it, joinBlock) }

        val leftBlock: (JSONObject) -> Unit = { data ->
            val leftId = data.optString("userId").ifEmpty { data.optString("id") }
            val sid2 = data.optString("streamId").ifEmpty { data.optString("roomId") }
            if (sid2 == sid) knownEntryIds.remove("${sid2}_$leftId")
            if (!deadRoom) onEvent(StreamChatEvent.UserLeft(data))
        }
        listOf("user_left_stream", "user_left", "user_left_chat").forEach { onData(it, leftBlock) }

        // live_message — dedupe por id; ignora eco do próprio envio
        onData("live_message") { data ->
            val msgId = data.optString("id").ifEmpty { data.optString("messageId") }
            val senderId = data.optString("userId").ifEmpty { data.optString("senderId") }
            val key = "${data.optString("streamId").ifEmpty { sid }}_$msgId"
            if (msgId.isNotEmpty() && !knownMessageIds.add(key)) return@onData
            if (senderId == userId) return@onData
            if (!deadRoom) onEvent(StreamChatEvent.ChatMessage(data))
        }

        // live_caption
        onData("live_caption") { data ->
            val capKey = "cap_${data.optString("streamId")}_${data.optString("id").ifEmpty { data.optString("timestamp").toString() }}"
            if (!knownMessageIds.add(capKey)) return@onData
            if (!deadRoom) onEvent(StreamChatEvent.Caption(data))
        }

        onData("live_message_blocked") { data -> if (!deadRoom) onEvent(StreamChatEvent.Blocked(data)) }
        onData("chat_notification") { data -> if (!deadRoom) onEvent(StreamChatEvent.Notification(data)) }

        // presentes — dedupe 10s por remetente+presente (mesma janela do web)
        val giftBlock: (JSONObject) -> Unit = { data ->
            val key = "${data.optString("fromUserId").ifEmpty { data.optString("senderId") }}_${data.optString("giftId").ifEmpty { data.optString("giftName") }}"
            val now = System.currentTimeMillis()
            val lastAt = knownGiftIds[key] ?: 0L
            if (!deadRoom && now - lastAt > 10_000) {
                knownGiftIds[key] = now
                onEvent(StreamChatEvent.Gift(data))
            }
        }
        listOf("live_gift_received", "gift_received").forEach { onData(it, giftBlock) }

        onData("stream_liked") { data -> if (!deadRoom) onEvent(StreamChatEvent.Like(data)) }
        onData("stream_unliked") { data -> if (!deadRoom) onEvent(StreamChatEvent.Unlike(data)) }

        // stream_ended — marca sala morta, para de emitir eventos dela
        onData("stream_ended") { data ->
            val endedId = data.optString("streamId").ifEmpty { data.optString("roomId") }
            if (endedId == sid || endedId == streamId || endedId.isEmpty()) {
                deadRoom = true
                onEvent(StreamChatEvent.StreamEnded(data))
            }
        }

        // wallet/earnings/pk/invites/roleta — repassa tudo que o web repassa
        val passthrough = mapOf(
            "diamonds_updated" to StreamChatEvent::DiamondsUpdated,
            "live_coins_updated" to StreamChatEvent::CoinsUpdated,
            "earnings_updated" to StreamChatEvent::EarningsUpdated,
            "pk_battle_start" to StreamChatEvent::PkBattleStart,
            "pk_battle_end" to StreamChatEvent::PkBattleEnd,
            "pk_started" to StreamChatEvent::PkStarted,
            "pk_score_update" to StreamChatEvent::PkScore,
            "pk_heart_update" to StreamChatEvent::PkHeart,
            "pk_invite" to StreamChatEvent::PkInvite,
            "pk_invite_response" to StreamChatEvent::PkInviteResponse,
            "live_invite" to StreamChatEvent::LiveInvite,
            "live_invite_timeout" to StreamChatEvent::LiveInviteTimeout,
            "live_invite_response" to StreamChatEvent::LiveInviteResponse,
            "roulette_spin" to StreamChatEvent::Roulette,
        )
        passthrough.forEach { (ev, ctor) ->
            onData(ev) { data ->
                if (deadRoom && ev != "pk_battle_end") return@onData
                onEvent(ctor(data))
            }
        }
    }

    fun disconnect() {
        joinJob?.cancel(); joinJob = null
        listeners.forEach { (ev, l) -> SocketManager.off(ev, l) }
        listeners.clear()
        knownMessageIds.clear(); knownGiftIds.clear(); knownEntryIds.clear()
    }

    /** sendChat — mesmo payload do web (send_live_message via SocketManager). */
    fun sendChat(text: String, avatarUrl: String = "") {
        if (deadRoom) return
        SocketManager.sendChat(sid, userId, userName.ifEmpty { userId }, text, avatarUrl)
    }

    /** sendGift — mesmo evento do web (send_gift), não 'live_gift'. */
    fun sendGift(giftId: String, quantity: Int = 1, extras: JSONObject = JSONObject()) {
        if (deadRoom) return
        SocketManager.emit("send_gift", JSONObject().apply {
            put("streamId", sid)
            put("fromUserId", userId)
            put("giftId", giftId)
            put("giftName", extras.optString("giftName").ifEmpty {
                extras.optString("name").ifEmpty { giftId }
            })
            put("giftPrice", extras.optDouble("giftPrice", extras.optDouble("price",
                extras.optDouble("amount", 0.0))))
            put("quantity", quantity)
            extras.keys().forEach { k ->
                val key = k.toString()
                val v = extras.opt(key)
                if (v != null) put(key, v)
            }
        })
    }

    /** sendLike — mesmo endpoint do web (REST POST /streams/:id/like). */
    suspend fun sendLike(streamId: String = this.sid) {
        try {
            com.livego.app.data.ApiClient.api.likeStream(streamId)
        } catch (_: Exception) {}
    }
}
