package com.livego.app.hooks

import com.livego.app.data.ApiClient
import com.livego.app.data.SocketManager
import com.livego.app.data.TokenStore
import io.socket.emitter.Emitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

// Réplica de hooks/useHostNotice.ts — plaquinha de notificação do host.
// REST (get/post host-notice) + Socket.IO (host_notice_update / host_notice_trigger)
// + reprise a cada 15s — lógica idêntica ao web.

const val HOST_NOTICE_REPEAT_MS = 15_000L
private const val HOST_NOTICE_CHECK_MS = 4_000L

data class HostNoticeState(
    val roomId: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatar: String = "",
    val active: Boolean = false,
    val text: String = "",
    val updatedAt: String = "",
)

class UseHostNotice(
    private val scope: CoroutineScope,
    roomId: String,
    private val userId: String,
    private val isHost: Boolean = false,
    private val hostName: String = "",
    private val hostAvatar: String = "",
    private val disabled: Boolean = false,
) {
    // 🔧 mesma normalização do useStreamChat: backend entra sem prefixo 'stream_'
    private val rid = if (roomId.startsWith("stream_")) roomId.removePrefix("stream_") else roomId

    private val _notice = MutableStateFlow<HostNoticeState?>(null)
    val notice: StateFlow<HostNoticeState?> = _notice
    private val _pulse = MutableStateFlow(0)
    val pulse: StateFlow<Int> = _pulse
    val isActive get() = _notice.value?.active == true
    val text get() = _notice.value?.text ?: ""

    private var jobs = mutableListOf<Job>()
    private var lastTriggerAt = System.currentTimeMillis()
    private var updateListener: Emitter.Listener? = null
    private var triggerListener: Emitter.Listener? = null

    fun start() {
        if (disabled || rid.isEmpty() || userId.isEmpty()) return
        stop()

        // Estado atual (late joiners)
        jobs += scope.launch(Dispatchers.IO) {
            try {
                val res = ApiClient.api.getHostNotice(rid)
                if (res["success"] as? Boolean == true) {
                    @Suppress("UNCHECKED_CAST")
                    val n = res["notice"] as? Map<String, Any?>
                    if (n != null) applyNotice(n, fromServer = true)
                }
            } catch (_: Exception) {}
        }

        // Socket listeners (Emitter.Listener recebe args)
        SocketManager.connect(TokenStore.token, userId)
        val onUpdate = Emitter.Listener { args ->
            val data = args.getOrNull(0) as? JSONObject
            if (data != null) {
                val sid = data.optString("streamId").ifEmpty { data.optString("roomId") }
                if (sid == rid) {
                    data.optJSONObject("notice")?.let { n ->
                        _notice.value = noticeFromJson(n)
                        if (!isHost) _pulse.value++
                    }
                }
            }
        }
        val onTrigger = Emitter.Listener { args ->
            val data = args.getOrNull(0) as? JSONObject
            if (data != null) {
                val sid = data.optString("streamId").ifEmpty { data.optString("roomId") }
                if (sid == rid) {
                    data.optJSONObject("notice")?.let { n -> _notice.value = noticeFromJson(n) }
                    lastTriggerAt = System.currentTimeMillis()
                    if (!isHost) _pulse.value++
                }
            }
        }
        updateListener = onUpdate
        triggerListener = onTrigger
        SocketManager.on("host_notice_update", onUpdate)
        SocketManager.on("host_notice_trigger", onTrigger)

        // Reprise a cada 15s enquanto ativa
        jobs += scope.launch(Dispatchers.Default) {
            while (true) {
                delay(HOST_NOTICE_CHECK_MS)
                val cur = _notice.value ?: continue
                if (!cur.active || cur.text.isEmpty()) continue
                val now = System.currentTimeMillis()
                if (isHost) {
                    if (now - lastTriggerAt >= HOST_NOTICE_REPEAT_MS) {
                        lastTriggerAt = now
                        try {
                            SocketManager.emit("host_notice_trigger", JSONObject().apply {
                                put("streamId", rid)
                                put("notice", noticeToJson(cur))
                            })
                        } catch (_: Exception) {}
                        _pulse.value++
                    }
                } else if (now - lastTriggerAt > HOST_NOTICE_REPEAT_MS + 5000) {
                    lastTriggerAt = now
                    _pulse.value++
                }
            }
        }
    }

    fun stop() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        updateListener?.let { SocketManager.off("host_notice_update", it) }
        triggerListener?.let { SocketManager.off("host_notice_trigger", it) }
        updateListener = null
        triggerListener = null
    }

    private fun noticeFromJson(n: JSONObject): HostNoticeState = HostNoticeState(
        roomId = n.optString("roomId", rid),
        hostId = n.optString("hostId", userId),
        hostName = n.optString("hostName", hostName),
        hostAvatar = n.optString("hostAvatar", hostAvatar),
        active = n.optBoolean("active", false),
        text = n.optString("text", ""),
        updatedAt = n.optString("updatedAt", ""),
    )

    private fun noticeFromJson(n: Map<String, Any?>): HostNoticeState = HostNoticeState(
        roomId = (n["roomId"] ?: rid).toString(),
        hostId = (n["hostId"] ?: userId).toString(),
        hostName = (n["hostName"] ?: hostName).toString(),
        hostAvatar = (n["hostAvatar"] ?: hostAvatar).toString(),
        active = n["active"] as? Boolean ?: false,
        text = (n["text"] ?: "").toString(),
        updatedAt = (n["updatedAt"] ?: "").toString(),
    )

    private fun noticeToJson(n: HostNoticeState): JSONObject = JSONObject().apply {
        put("roomId", n.roomId); put("hostId", n.hostId)
        put("hostName", n.hostName); put("hostAvatar", n.hostAvatar)
        put("active", n.active); put("text", n.text); put("updatedAt", n.updatedAt)
    }

    private suspend fun applyNotice(n: Map<String, Any?>, fromServer: Boolean) {
        val next = noticeFromJson(n)
        val cur = _notice.value
        // só sobrescreve com estado mais recente (mesma regra do web)
        if (cur != null && cur.updatedAt.isNotEmpty() && next.updatedAt.isNotEmpty() &&
            next.updatedAt < cur.updatedAt) return
        _notice.value = next
        _pulse.value++
    }

    /** update — otimista local + persistência REST (host). */
    suspend fun update(partialActive: Boolean? = null, partialText: String? = null) {
        val cur = _notice.value
        val nextActive = partialActive ?: (cur?.active ?: false)
        val nextText = (partialText ?: (cur?.text ?: "")).trim()

        val base = cur ?: HostNoticeState(
            roomId = rid, hostId = userId, hostName = hostName, hostAvatar = hostAvatar,
        )
        // otimista
        _notice.value = base.copy(active = nextActive, text = nextText)
        _pulse.value++

        try {
            val res = ApiClient.api.postHostNotice(rid, mapOf(
                "active" to nextActive,
                "text" to nextText,
                "hostId" to userId,
                "hostName" to (hostName.ifEmpty { cur?.hostName ?: "" }),
                "hostAvatar" to (hostAvatar.ifEmpty { cur?.hostAvatar ?: "" }),
            ))
            @Suppress("UNCHECKED_CAST")
            val n = res["notice"] as? Map<String, Any?>
            if (res["success"] as? Boolean == true && n != null) {
                _notice.value = noticeFromJson(n)
            }
        } catch (e: Exception) {
            // web: console.warn apenas
        }
    }
}
