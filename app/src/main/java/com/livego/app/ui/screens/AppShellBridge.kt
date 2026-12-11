package com.livego.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.SocketManager
import com.livego.app.hooks.GlobalNotifications
import com.livego.app.hooks.InAppNotification as HookNotification
import com.livego.app.services.CallService
import com.livego.app.services.PublishEngine
import com.livego.app.ui.components.ToastData
import com.livego.app.ui.components.ToastType
import com.livego.app.ui.nav.Routes
import com.livego.app.ui.screens.live.InAppAccent
import com.livego.app.ui.screens.live.InAppNotification
import com.livego.app.ui.screens.live.InAppNotificationType
import io.socket.emitter.Emitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

// ═══════════════════════════════════════════════════════════════════════
// AppShellBridge — o "contexto global" do App.tsx.
//
// No web, App.tsx expõe addToast / handleInAppAction / navigate / streamers
// para todos os componentes. Aqui o equivalente é este singleton:
//   - state        → AppShellState (todos os useState do App.tsx)
//   - toasts       → fila de Toast (addToast do web)
//   - notifications→ fila do InAppNotificationBanner (useGlobalNotifications)
//   - navController→ o navigate() do react-router
//   - callService  → callService.ts (aceite de chamada de vídeo)
// ═══════════════════════════════════════════════════════════════════════

object AppShellBridge {

    val state = AppShellState()
    val toasts = mutableStateListOf<ToastData>()
    val notifications = mutableStateListOf<InAppNotification>()

    // Picture-in-picture (mesmo fluxo do web: X no viewer + pipEnabled => minimiza)
    var pipStreamer by mutableStateOf<com.livego.app.ui.screens.FloatingPlayerStreamer?>(null)
    var pipStreamId by mutableStateOf<String?>(null)

    var navController: NavController? = null
    var appContext: Context? = null
    var pkInviteAction by mutableStateOf<String?>(null) // 'accepting'|'rejecting'

    private var callService: CallService? = null
    private var socketBound = false
    private val seenNotifIds = mutableSetOf<String>()

    // ── Toast (web addToast) ──────────────────────────────────────────
    fun addToast(message: String, type: ToastType = ToastType.INFO) {
        toasts.add(ToastData(message, type))
        if (toasts.size > 3) toasts.removeAt(0)
    }

    fun dismissToast(t: ToastData) { toasts.remove(t) }

    // ── Notificações in-app (web useGlobalNotifications → banner) ─────
    fun showNotification(n: HookNotification) {
        if (!seenNotifIds.add(n.id)) return
        val accent = when (n.accent) {
            "pk" -> InAppAccent.PK
            "invite" -> InAppAccent.INVITE
            else -> InAppAccent.LIVE
        }
        val type = when (n.type) {
            "private_invite" -> InAppNotificationType.PRIVATE_INVITE
            "pk_invite" -> InAppNotificationType.PK_INVITE
            "call_invite" -> InAppNotificationType.CALL_INVITE
            else -> InAppNotificationType.LIVE_STARTED
        }
        notifications.add(InAppNotification(
            id = n.id, type = type, accent = accent,
            title = n.title, name = n.name, avatar = n.avatar,
            message = n.message, actionLabel = n.actionLabel,
            secondaryLabel = n.secondaryLabel, icon = n.icon,
            data = jsonToMap(n.data),
        ))
        if (notifications.size > 3) notifications.removeAt(0)
    }

    fun dismissNotification(id: String) {
        notifications.removeAll { it.id == id }
    }

    private fun jsonToMap(j: JSONObject): Map<String, Any?> {
        val m = mutableMapOf<String, Any?>()
        val keys = j.keys()
        while (keys.hasNext()) {
            val k = keys.next() as String
            m[k] = j.opt(k)
        }
        return m
    }

    // ── Ações do banner — espelha handleInAppAction/Secondary do web ──
    fun onNotificationAction(scope: CoroutineScope, n: InAppNotification) {
        scope.launch(Dispatchers.IO) {
            when (n.type) {
                InAppNotificationType.LIVE_STARTED -> {
                    val d = n.data
                    val targetId = (d["streamId"] ?: "stream_${d["streamerId"]}").toString()
                    if (targetId.startsWith("voice_")) {
                        navController?.navigate(Routes.voiceRoom(targetId))
                    } else {
                        navController?.navigate(Routes.stream(targetId))
                    }
                }
                InAppNotificationType.PRIVATE_INVITE -> {
                    val targetId = d_str(n.data, "streamId")
                    if (targetId.isEmpty()) {
                        addToast("Convite inválido", ToastType.ERROR); return@launch
                    }
                    if (targetId.startsWith("voice_")) {
                        navController?.navigate(Routes.voiceRoom(targetId))
                    } else {
                        navController?.navigate(Routes.stream(targetId))
                    }
                }
                InAppNotificationType.PK_INVITE -> acceptLiveInvite(scope, n.data, isSecondary = false)
                InAppNotificationType.CALL_INVITE -> acceptCallInvite(n.data)
            }
        }
    }

    fun onNotificationSecondary(scope: CoroutineScope, n: InAppNotification) {
        scope.launch(Dispatchers.IO) {
            when (n.type) {
                InAppNotificationType.PK_INVITE -> {
                    val inviteId = d_str(n.data, "inviteId")
                    try {
                        if (inviteId.isNotEmpty()) {
                            ApiClient.api.liveInviteRespond(mapOf(
                                "inviteId" to inviteId, "response" to "declined",
                            ))
                        }
                        addToast("Convite recusado", ToastType.INFO)
                    } catch (_: Exception) {}
                }
                InAppNotificationType.CALL_INVITE -> {
                    val invitationId = d_str(n.data, "invitationId")
                    try {
                        if (invitationId.isNotEmpty()) {
                            ApiClient.api.callRespond(mapOf(
                                "invitationId" to invitationId, "response" to "decline",
                            ))
                        }
                        addToast("Chamada recusada", ToastType.INFO)
                    } catch (_: Exception) {}
                }
                else -> {}
            }
        }
    }

    private fun d_str(d: Map<String, Any?>, k: String): String =
        d[k]?.toString() ?: ""

    /** Aceite de convite PK/co-host — web: respondToLiveInvite + navegar. */
    private fun acceptLiveInvite(scope: CoroutineScope, d: Map<String, Any?>, isSecondary: Boolean) {
        val inviteId = d_str(d, "inviteId")
        val streamId = d_str(d, "streamId")
        val inviteType = d_str(d, "inviteType").ifEmpty { d_str(d, "type") }
        val isCohost = inviteType == "co-host"
        scope.launch(Dispatchers.IO) {
            try {
                if (inviteId.isNotEmpty()) {
                    ApiClient.api.liveInviteRespond(mapOf(
                        "inviteId" to inviteId, "response" to "accepted",
                    ))
                }
                addToast(
                    if (isCohost) "Aceitando convite de co-host…" else "Aceitando desafio de PK!",
                    ToastType.INFO,
                )
                if (streamId.isNotEmpty()) {
                    navController?.navigate(Routes.stream(streamId))
                } else {
                    addToast("Convite aceito", ToastType.SUCCESS)
                }
            } catch (_: Exception) {
                addToast("Falha ao aceitar convite", ToastType.ERROR)
            }
        }
    }

    /** Aceite de chamada de vídeo — web: callService.acceptAsGuest + entrar na live. */
    private fun acceptCallInvite(d: Map<String, Any?>) {
        val invitationId = d_str(d, "invitationId")
        val hostId = d_str(d, "hostId")
        val streamId = d_str(d, "streamId")
        val ctx = appContext ?: run {
            addToast("Contexto indisponível", ToastType.ERROR); return
        }
        val svc = callService ?: CallService(
            scope = kotlinx.coroutines.CoroutineScope(Dispatchers.Main),
            context = ctx,
            currentUserId = { AuthStore.user.value?.id ?: "" },
            publishEngineFactory = null, // câmera do convidado: wiring na fase de captura
        ).also { callService = it }
        kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
            try {
                addToast("Aceitando chamada…", ToastType.INFO)
                if (invitationId.isNotEmpty() && streamId.isNotEmpty()) {
                    svc.acceptAsGuest(invitationId, hostId, streamId)
                } else if (invitationId.isNotEmpty()) {
                    ApiClient.api.callRespond(mapOf(
                        "invitationId" to invitationId, "response" to "accept",
                    ))
                }
                if (streamId.isNotEmpty()) {
                    navController?.navigate(Routes.stream(streamId))
                } else {
                    addToast("Chamada aceita", ToastType.SUCCESS)
                }
            } catch (_: Exception) {
                addToast("Falha ao aceitar chamada", ToastType.ERROR)
            }
        }
    }

    // ── PKInviteModal global (socket pk_invite / live_invite) ─────────
    fun acceptPKInvite(invite: JSONObject) {
        if (pkInviteAction != null) return
        val inviteId = invite.optString("id").ifEmpty { invite.optString("invite_id") }
            .ifEmpty { invite.optString("inviteId") }
        val isCohost = invite.optString("inviteType") == "co-host"
        val streamId = invite.optString("streamId")
        pkInviteAction = "accepting"
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                if (inviteId.isNotEmpty()) {
                    ApiClient.api.liveInviteRespond(mapOf(
                        "inviteId" to inviteId, "response" to "accepted",
                    ))
                }
                addToast(
                    if (isCohost) "Aguardando confirmação do co-host…" else "Batalha PK iniciada!",
                    ToastType.INFO,
                )
            } catch (_: Exception) {
                addToast("Falha ao aceitar", ToastType.ERROR)
            } finally {
                pkInviteAction = null
                state.activePKInvite = null
                if (isCohost && streamId.isNotEmpty()) {
                    navController?.navigate(Routes.stream(streamId))
                }
            }
        }
    }

    fun rejectPKInvite(invite: JSONObject) {
        if (pkInviteAction != null) return
        val inviteId = invite.optString("id").ifEmpty { invite.optString("invite_id") }
            .ifEmpty { invite.optString("inviteId") }
        pkInviteAction = "rejecting"
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                if (inviteId.isNotEmpty()) {
                    ApiClient.api.liveInviteRespond(mapOf(
                        "inviteId" to inviteId, "response" to "declined",
                    ))
                }
                addToast("Convite recusado", ToastType.INFO)
            } catch (_: Exception) {}
            pkInviteAction = null
            state.activePKInvite = null
        }
    }

    /** Registra listeners socket globais (idempotente) — equivale aos
     *  useEffect de socket do App.tsx (pk_invite / live_invite_response /
     *  stage invite / call_invitation). */
    @Synchronized
    fun registerSocketListeners(scope: CoroutineScope) {
        if (socketBound) return
        socketBound = true

        // ⚔️ pk_invite → abre PKInviteModal global
        SocketManager.on("pk_invite", Emitter.Listener { args ->
            val d = args?.firstOrNull() as? JSONObject ?: return@Listener
            state.activePKInvite = d
        })
        // resposta do outro lado → fecha modal se for o mesmo convite
        SocketManager.on("pk_invite_response", Emitter.Listener { args ->
            val d = args?.firstOrNull() as? JSONObject ?: return@Listener
            val cur = state.activePKInvite as? JSONObject ?: return@Listener
            val id = d.optString("inviteId").ifEmpty { d.optString("id") }
            val curId = cur.optString("id").ifEmpty { cur.optString("invite_id") }
                .ifEmpty { cur.optString("inviteId") }
            if (id.isNotEmpty() && curId.isNotEmpty() && id == curId) {
                state.activePKInvite = null
            }
        })
        // live_invite (pk-battle/co-host fora de stream) → mesmo modal
        SocketManager.on("live_invite", Emitter.Listener { args ->
            val d = args?.firstOrNull() as? JSONObject ?: return@Listener
            val type = d.optString("inviteType").ifEmpty { d.optString("type") }
            if (type != "pk-battle" && type != "co-host") return@Listener
            val invId = d.optString("inviteId")
            if (invId.isEmpty()) return@Listener
            state.activePKInvite = JSONObject(d.toString()).apply {
                put("id", invId)
                put("inviteType", type)
            }
        })
        SocketManager.on("live_invite_response", Emitter.Listener { args ->
            val d = args?.firstOrNull() as? JSONObject ?: return@Listener
            val cur = state.activePKInvite as? JSONObject ?: return@Listener
            val id = d.optString("inviteId")
            val curId = cur.optString("id").ifEmpty { cur.optString("invite_id") }
                .ifEmpty { cur.optString("inviteId") }
            if (id.isNotEmpty() && curId.isNotEmpty() && id == curId) {
                state.activePKInvite = null
            }
        })
    }
}

// ═══════════════════════════════════════════════════════════════════════
// PKInviteModal — réplica fiel de components/PKInviteModal.tsx
// ═══════════════════════════════════════════════════════════════════════

@Composable
fun PKInviteModalContent(
    invite: JSONObject?,
    onAccept: (JSONObject) -> Unit,
    onReject: (JSONObject) -> Unit,
    isAccepting: Boolean = false,
    isRejecting: Boolean = false,
) {
    val inv = invite ?: return
    val inviterName = inv.optString("inviterName").ifEmpty { inv.optString("inviter_name") }
        .ifEmpty { inv.optString("inviterUsername") }.ifEmpty { inv.optString("fromUserName") }
        .ifEmpty { inv.optString("fromName") }.ifEmpty { "Usuário" }
    val inviterAvatar = inv.optString("inviterAvatar").ifEmpty { inv.optString("inviter_avatar") }
        .ifEmpty { inv.optString("fromUserAvatar") }
    val inviteeName = AuthStore.user.value?.name ?: "Você"
    val inviteeAvatar = AuthStore.user.value?.avatarUrl ?: ""
    val isCohost = inv.optString("inviteType") == "co-host"
    val isPk = inv.optString("inviteType").ifEmpty { inv.optString("type") } == "pk-battle" || !isCohost
    val busy = isAccepting || isRejecting

    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1C1E))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (isCohost) "Dividir a tela?" else "Desafio de PK!",
                color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                buildString {
                    append("@").append(inviterName)
                    append(if (isCohost) " aceitou — confirme a divisão da tela?" else " desafiou você para uma batalha PK. Aceita?")
                },
                color = Color(0xFF9CA3AF), fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))

            if (isPk) {
                // VS card — dois avatares (web: rounded-2xl bg-zinc-800/80)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF27272A).copy(alpha = 0.8f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarOrEmoji(inviterAvatar, "⚔️")
                        Spacer(Modifier.height(6.dp))
                        Text(inviterName, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text("VS", color = Color(0xFFFF2D55), fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarOrEmoji(inviteeAvatar, "🎤")
                        Spacer(Modifier.height(6.dp))
                        Text(inviteeName, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF27272A)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (inviterAvatar.isNotEmpty()) {
                        AsyncImage(inviterAvatar, inviterName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Text("🤝", fontSize = 40.sp)
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) { Text(inviterName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Recusar — zinc-800
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF27272A))
                        .clickable(enabled = !busy) { onReject(inv) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (isRejecting) "Recusando…" else "Recusar",
                        color = Color(0xFFD1D5DB), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    )
                }
                // Aceitar — #FF2D55
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (busy) Color(0xFFFF2D55).copy(alpha = 0.6f) else Color(0xFFFF2D55))
                        .clickable(enabled = !busy) { onAccept(inv) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        when {
                            isAccepting -> if (isCohost) "Confirmando…" else "Aceitando…"
                            isCohost -> "Confirmar"
                            else -> "Aceitar desafio"
                        },
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarOrEmoji(url: String, emoji: String) {
    Box(
        Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(Color(0xFF18181B))
            .border(2.dp, Color(0xFFEC4899).copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (url.isNotEmpty()) {
            AsyncImage(url, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else {
            Text(emoji, fontSize = 24.sp)
        }
    }
}
