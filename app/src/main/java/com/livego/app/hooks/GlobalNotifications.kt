package com.livego.app.hooks

import com.livego.app.ui.screens.i18n.trRaw

import com.livego.app.data.ApiClient
import com.livego.app.data.SocketManager
import com.livego.app.data.TokenStore
import io.socket.emitter.Emitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

// Réplica de hooks/useGlobalNotifications.ts — banners globais fora da sala.
// Socket: unread_notification / private_stream_invite / live_invite /
// call_invitation. Dedupe 120s por id. Bridge app:show_in_app_notification
// → aqui vira fun showBridge (push foreground chama direto).

/** InAppNotification — modelo do web (fields usados pela faixa). */
data class InAppNotification(
    val id: String,
    val type: String,
    val accent: String,
    val title: String,
    val name: String,
    val avatar: String,
    val message: String,
    val actionLabel: String,
    val secondaryLabel: String? = null,
    val icon: String,
    val data: JSONObject = JSONObject(),
)

class GlobalNotifications(
    private val scope: CoroutineScope,
    private val enabled: Boolean,
    private val userId: String,
    private val streamerLiveEnabled: () -> Boolean,
    private val skipInvitesWhenInStream: () -> Boolean,
    private val onNotification: (InAppNotification) -> Unit,
) {
    companion object { const val DEDUPE_TTL_MS = 120_000L }

    private val seen = mutableMapOf<String, Long>()
    private var disposed = false
    private var socketWaitJob: Job? = null
    private val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
    private var optionsUserId = userId

    private fun isSeen(id: String): Boolean {
        val now = System.currentTimeMillis()
        val last = seen[id]
        if (last != null && now - last < DEDUPE_TTL_MS) return true
        seen[id] = now
        if (seen.size > 80) {
            seen.entries.removeAll { now - it.value > DEDUPE_TTL_MS }
        }
        return false
    }

    private fun push(n: InAppNotification) {
        if (disposed || isSeen(n.id)) return
        onNotification(n)
    }

    private fun buildLive(d: JSONObject): InAppNotification {
        val streamerName = d.optString("streamerName").ifEmpty { trRaw("Alguém") }
        val msg = d.optString("message")
        val name = if (streamerName.isNotEmpty()) streamerName
            else msg.replace(Regex(" (está ao vivo!?|entrou ao vivo)$"), "").ifEmpty { "Alguém" }
        return InAppNotification(
            id = "live_${d.optString("streamId").ifEmpty { d.optString("streamerId").ifEmpty { d.optString("streamerName") } }}",
            type = "live_started",
            accent = "live",
            title = trRaw("Ao vivo agora"),
            name = name,
            avatar = d.optString("avatar").ifEmpty { d.optString("streamerAvatar") },
            message = msg.ifEmpty { trRaw("$streamerName entrou ao vivo") },
            actionLabel = trRaw("Assistir"),
            icon = "🔴",
            data = d,
        )
    }

    private suspend fun handleLiveStarted(d: JSONObject) {
        if (d.optString("type") != "live_started") return
        if (!streamerLiveEnabled()) return
        // nunca mostrar "X está ao vivo" para o próprio X
        val meId = optionsUserId
        listOf("streamerId", "hostId", "userId").forEach { k ->
            val v = d.optString(k)
            if (v.isNotEmpty() && v == meId) return
        }
        // foto sempre no banner — se veio sem avatar, busca na API
        var avatar = d.optString("avatar").ifEmpty { d.optString("streamerAvatar") }
        val whoId = d.optString("streamerId").ifEmpty { d.optString("hostId") }
        if (whoId.isNotEmpty() && avatar.isEmpty()) {
            try {
                val u = ApiClient.api.getUser(whoId)
                avatar = (u["avatarUrl"] ?: u["avatar"])?.toString() ?: ""
            } catch (_: Exception) {}
        }
        if (disposed) return
        push(buildLive(d.apply { put("avatar", avatar) }))
    }

    fun start() {
        if (!enabled || userId.isEmpty()) return
        disposed = false
        // Passa o token real da sessão; userId é só compatibilidade.
        SocketManager.connect(TokenStore.token, userId)

        // setup async — espera a instância do socket existir (web: até 60s)
        socketWaitJob = scope.launch(Dispatchers.IO) {
            var tries = 0
            while (SocketManager.socket() == null && !disposed && tries < 60) {
                delay(1000); tries++
            }
            if (disposed || SocketManager.socket() == null) return@launch
            registerListeners()
        }
    }

    private fun on(event: String, block: (JSONObject) -> Unit) {
        val l = Emitter.Listener { args ->
            (args.getOrNull(0) as? JSONObject)?.let(block)
        }
        listeners += event to l
        SocketManager.on(event, l)
    }

    private fun registerListeners() {
        on("unread_notification") { d ->
            if (d.optString("type") == "live_started") {
                scope.launch(Dispatchers.IO) { handleLiveStarted(d) }
            }
        }

        on("private_stream_invite") { d ->
            push(InAppNotification(
                id = "priv_${d.optString("streamId").ifEmpty { d.optString("fromUserId") }}",
                type = "private_invite",
                accent = "invite",
                title = trRaw("Convite privado"),
                name = d.optString("fromUserName").ifEmpty { d.optString("fromName").ifEmpty { trRaw("Alguém") } },
                avatar = d.optString("fromUserAvatar"),
                message = d.optString("message").ifEmpty {
                    val sn = d.optString("streamName")
                    if (sn.isNotEmpty()) trRaw("Convidado para $sn") else trRaw("Te convidou para uma transmissão privada")
                },
                actionLabel = trRaw("Entrar"),
                icon = "🔑",
                data = d,
            ))
        }

        on("live_invite") { d ->
            val inviteType = d.optString("inviteType").ifEmpty { d.optString("type") }
            // ⚔️ pk-battle e co-host ganham banner global (convite expira em 30s)
            if (inviteType != "pk-battle" && inviteType != "co-host") return@on
            if (skipInvitesWhenInStream()) return@on
            val inviteId = d.optString("inviteId")
            if (inviteId.isEmpty()) return@on
            val dedupeId = "pk_$inviteId"
            if (isSeen(dedupeId)) return@on
            val fromId = d.optString("fromUserId").ifEmpty { d.optString("from") }
            val fromName = d.optString("fromUserName").ifEmpty { d.optString("fromName").ifEmpty { trRaw("Alguém") } }
            scope.launch(Dispatchers.IO) {
                var avatar = d.optString("fromUserAvatar")
                if (fromId.isNotEmpty() && avatar.isEmpty()) {
                    try {
                        val u = ApiClient.api.getUser(fromId)
                        avatar = (u["avatarUrl"] ?: u["avatar"])?.toString() ?: ""
                    } catch (_: Exception) {}
                }
                if (disposed) return@launch
                val isCoHost = inviteType == "co-host"
                push(InAppNotification(
                    id = dedupeId,
                    type = "pk_invite",
                    accent = "pk",
                    title = if (isCoHost) trRaw("Convite de Co-host") else trRaw("Desafio de PK!"),
                    name = fromName,
                    avatar = avatar,
                    message = if (isCoHost)
                        trRaw("$fromName te convidou para dividir a tela como co-host")
                    else d.optString("message").ifEmpty { trRaw("Você recebeu um convite de PK de $fromName") },
                    actionLabel = trRaw("Aceitar"),
                    secondaryLabel = trRaw("Recusar"),
                    icon = if (isCoHost) "🤝" else "⚔️",
                    data = d,
                ))
            }
        }

        on("call_invitation") { d ->
            if (d.optString("type") != "invitation_received") return@on
            if (skipInvitesWhenInStream()) return@on // dentro da sala a StreamRoom cuida
            val inv = d.optJSONObject("invitation") ?: return@on
            val inviteId = inv.optString("id")
            if (inviteId.isEmpty()) return@on
            val dedupeId = "call_$inviteId"
            if (isSeen(dedupeId)) return@on
            push(InAppNotification(
                id = dedupeId,
                type = "call_invite",
                accent = "live",
                title = trRaw("Chamada de vídeo"),
                name = inv.optString("hostName").ifEmpty { trRaw("Alguém") },
                avatar = inv.optString("hostAvatar"),
                message = trRaw("${inv.optString("hostName").ifEmpty { "Alguém" }} quer fazer uma chamada de vídeo com você"),
                actionLabel = trRaw("Aceitar"),
                secondaryLabel = trRaw("Recusar"),
                icon = "📞",
                data = JSONObject().apply {
                    put("invitationId", inviteId)
                    put("hostId", inv.optString("hostId"))
                    put("streamId", inv.optString("streamId"))
                },
            ))
        }
    }

    /** Bridge push foreground — equivalente ao 'app:show_in_app_notification'. */
    fun showBridge(d: JSONObject) {
        scope.launch(Dispatchers.IO) { handleLiveStarted(d) }
    }

    fun stop() {
        disposed = true
        socketWaitJob?.cancel()
        listeners.forEach { (ev, l) -> SocketManager.off(ev, l) }
        listeners.clear()
        seen.clear()
    }
}
