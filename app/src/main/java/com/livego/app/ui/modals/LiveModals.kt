package com.livego.app.ui.modals

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.SocketManager
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.screens.live.GiftSvgHelper
import com.livego.app.ui.theme.*
import coil.compose.AsyncImage
import io.socket.emitter.Emitter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// PKInviteModal â€” convite PK/co-host (web PKInviteModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun PKInviteModal(
    invite: Map<String, Any?>,
    currentUserId: String,
    inviteeName: String = "",
    inviteeAvatar: String? = null,
    isAccepting: Boolean = false,
    isRejecting: Boolean = false,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    val inviterName = (invite["inviterName"] ?: invite["inviter_name"] ?: invite["inviterUsername"] ?: "UsuÃ¡rio").toString()
    val inviterAvatar = (invite["inviterAvatar"] ?: invite["inviter_avatar"] ?: "").toString()
    val inviteType = invite["inviteType"]?.toString() ?: invite["type"]?.toString() ?: ""
    val isCohost = inviteType == "co-host"
    val isPk = inviteType == "pk-battle" || !isCohost

    Dialog(onDismissRequest = onReject) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (isCohost) "Dividir tela com @$inviterName?" else "âš”ï¸ @$inviterName desafiou vocÃª para Batalha PK!",
                color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isCohost) "Aceitou o convite â€” confirme a divisÃ£o da tela."
                else "Aceita o desafio? A batalha comeÃ§a quando os dois aceitarem.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            if (isPk) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(BgSurface).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 64.dp)
                        Text(inviterName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text("VS", color = DangerRed, fontSize = 16.sp, fontWeight = FontWeight.Black, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(inviteeAvatar, inviteeName.ifEmpty { "VocÃª" }, size = 64.dp)
                        Text(inviteeName.ifEmpty { "VocÃª" }, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp))
                        .background(BgSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 80.dp)
                    Box(
                        Modifier.align(Alignment.TopStart).padding(8.dp)
                            .clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha=0.6f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(DangerRed))
                            Spacer(Modifier.width(4.dp))
                            Text(inviterName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = !isRejecting && !isAccepting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DividerColor),
                ) {
                    Text(if (isRejecting) "Recusando..." else "Recusar", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onAccept,
                    enabled = !isAccepting && !isRejecting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                ) {
                    if (isAccepting) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (isAccepting) "Aceitando..." else if (isCohost) "Confirmar" else "Aceitar desafio", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// CoHostModal â€” convidar co-host / batalha PK / chamada (web CoHostModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
enum class InviteMode { COHOST, BATTLE, CALL }

@Composable
fun CoHostModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
    mode: InviteMode = InviteMode.COHOST,
    currentUser: User?,
    onInviteSent: (User) -> Unit = {},
    onOpenTimerSettings: () -> Unit = {},
    onToast: ((String, ToastType) -> Unit)? = null,
) {
    if (!visible || currentUser == null) return
    val scope = rememberCoroutineScope()
    val api = ApiClient.api

    var friends by remember { mutableStateOf<List<User>>(emptyList()) }
    var liveUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var searchTerm by remember { mutableStateOf("") }
    var remoteResults by remember { mutableStateOf<List<User>>(emptyList()) }
    var invitingId by remember { mutableStateOf<String?>(null) }

    // Busca remota
    LaunchedEffect(searchTerm, visible) {
        val q = searchTerm.trim()
        if (q.length < 2) { remoteResults = emptyList(); return@LaunchedEffect }
        delay(350)
        try {
            val res = api.searchUsers(q, 10)
            remoteResults = res.users.map { u ->
                val display = u.displayName.ifBlank { u.name }
                User(
                    id = u.id,
                    name = u.name.ifBlank { display },
                    displayName = display,
                    username = u.username.ifBlank { display },
                    avatarUrl = u.avatarUrl,
                    level = u.level,
                )
            }.filter { it.id.isNotEmpty() && it.id != currentUser.id }
        } catch (_: Exception) { remoteResults = emptyList() }
    }

    // Carrega amigos + usuÃ¡rios ao vivo
    LaunchedEffect(visible, streamId) {
        if (!visible) return@LaunchedEffect
        loading = true
        try {
            friends = api.getUserFriends(currentUser.id)
        } catch (_: Exception) { friends = emptyList() }
        try {
            val r = api.liveOnlineUsers(streamId, "battle")
            liveUsers = (r["users"] as? List<*>)?.mapNotNull { it as? Map<*, *> }?.map { it as Map<String, Any?> } ?: emptyList()
        } catch (_: Exception) { liveUsers = emptyList() }
        loading = false
    }

    // Merge + dedup
    val allUsers = remember(friends, liveUsers, remoteResults, searchTerm) {
        val map = LinkedHashMap<String, User>()
        friends.forEach { map[it.id] = it }
        liveUsers.forEach { lu ->
            val uid = (lu["userId"] ?: "").toString()
            if (uid.isNotEmpty() && !map.containsKey(uid)) {
                map[uid] = User(
                    id = uid,
                    name = (lu["name"] ?: lu["username"] ?: "UsuÃ¡rio").toString(),
                    username = (lu["username"] ?: "").toString(),
                    avatarUrl = (lu["avatarUrl"] ?: "").toString(),
                )
            }
        }
        remoteResults.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        var list = map.values.toList()
        if (searchTerm.isNotBlank()) {
            val t = searchTerm.lowercase()
            list = list.filter { it.name.lowercase().contains(t) || it.id.lowercase().contains(t) }
        }
        // Filtra contas incompletas (sem nome/avatar/id)
        list.filter { it.name.isNotBlank() && it.id.isNotBlank() }
    }

    fun invite(user: User) {
        if (invitingId == user.id) return
        invitingId = user.id
        scope.launch {
            try {
                when (mode) {
                    InviteMode.CALL -> {
                        val r = api.callInvite(bodyToMap(JSONObject().apply {
                            put("guestId", user.id); put("guestName", user.name); put("streamId", streamId)
                        }))
                        if (r["success"] as? Boolean == true) {
                            onToast?.invoke("Chamada enviada para ${user.name}", ToastType.SUCCESS)
                            onInviteSent(user)
                        } else onToast?.invoke((r["error"] ?: "Falha ao enviar").toString(), ToastType.ERROR)
                    }
                    else -> {
                        val inviteType = if (mode == InviteMode.BATTLE) "pk-battle" else "co-host"
                        val r = api.liveInvite(bodyToMap(JSONObject().apply {
                            put("inviteeUsername", user.id)
                            put("inviteeName", user.name)
                            put("streamId", streamId)
                            put("inviteType", inviteType)
                        }))
                        if (r["success"] as? Boolean == true) {
                            onToast?.invoke("Convite enviado para ${user.name}", ToastType.SUCCESS)
                            onInviteSent(user)
                        } else onToast?.invoke((r["error"] ?: "Falha ao enviar").toString(), ToastType.ERROR)
                    }
                }
            } catch (e: Exception) {
                onToast?.invoke("Erro de rede", ToastType.ERROR)
            }
            invitingId = null
        }
    }

    val title = when (mode) {
        InviteMode.BATTLE -> "Batalha PK com criadores"
        InviteMode.CALL -> "Chamada de vÃ­deo com criadores"
        InviteMode.COHOST -> "Co-apresentador com criadores"
    }
    val btnLabel = when (mode) {
        InviteMode.BATTLE -> "Batalha"; InviteMode.CALL -> "Chamar"; InviteMode.COHOST -> "Convidar"
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
                Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                IconButton(onClick = onOpenTimerSettings) { Icon(Icons.Filled.Schedule, "Timer", tint = TextSecondary) }
                Spacer(Modifier.width(8.dp))
            }
            OutlinedTextField(
                value = searchTerm, onValueChange = { searchTerm = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Pesquisar por nome ou usuÃ¡rio", color = TextFaint, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextFaint) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(10.dp))
            if (loading) {
                LoadingBox(Modifier.fillMaxWidth().height(200.dp))
            } else if (allUsers.isEmpty()) {
                EmptyState(Icons.Filled.PersonOff, "Nenhum usuÃ¡rio encontrado")
            } else {
                LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 420.dp)) {
                    items(allUsers, key = { it.id }) { user ->
                        val isLive = liveUsers.any { (it["userId"] ?: "").toString() == user.id && it["status"] == "broadcasting" }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box {
                                UserAvatar(user, size = 44.dp, online = isLive)
                                if (isLive) {
                                    Box(
                                        Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape)
                                            .background(DangerRed).border(2.dp, BgSurface, CircleShape),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(if (isLive) "AO VIVO" else "@${user.username.ifEmpty { user.id }}", color = if (isLive) DangerRed else TextSecondary, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { invite(user) },
                                enabled = invitingId != user.id,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (invitingId == user.id) BgCard2 else DangerRed,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    if (invitingId == user.id) "..." else btnLabel,
                                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// PrivateInviteModal â€” convite para sala privada (web PrivateInviteModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun PrivateInviteModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
    hostName: String,
    fee: Int,
    onSendInvite: (String) -> Unit,
) {
    if (!visible) return
    var targetUser by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp),
        ) {
            Text("ðŸ”’ Sala Privada", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "$hostName convidou vocÃª para a sala privada (taxa: $fee??)",
                color = TextSecondary, fontSize = 13.sp,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = targetUser, onValueChange = { targetUser = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ID do usuÃ¡rio", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Cancelar", color = TextSecondary)
                }
                Button(
                    onClick = { if (targetUser.isNotBlank()) { onSendInvite(targetUser); onClose() } },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Convidar", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// PrivateRoomEntryModal â€” entrar em sala privada (web PrivateRoomEntryModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun PrivateRoomEntryModal(
    visible: Boolean,
    onClose: () -> Unit,
    fee: Int,
    hasAccess: Boolean,
    onPayAndEnter: () -> Unit,
    onRequestAccess: () -> Unit,
) {
    if (!visible) return
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ðŸ”’ Sala Privada", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                if (hasAccess) "VocÃª tem acesso a esta sala."
                else "Esta Ã© uma sala privada. Pague $fee?? para entrar ou peÃ§a acesso ao host.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            if (hasAccess) {
                Button(onClick = { onPayAndEnter(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Entrar", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = { onPayAndEnter(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)) {
                    Text("Pagar $fee?? e entrar", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onRequestAccess(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Pedir acesso ao host", color = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onClose) { Text("Cancelar", color = TextFaint) }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// PrivateChatModal â€” chat privado dentro da live (web PrivateChatModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun PrivateChatModal(
    visible: Boolean,
    onClose: () -> Unit,
    partnerName: String,
    partnerAvatar: String? = null,
    messages: List<Map<String, Any?>>,
    onSend: (String) -> Unit,
) {
    if (!visible) return
    var input by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().padding(16.dp)
                .clip(RoundedCornerShape(20.dp)).background(BgSurface)
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary) }
                UserAvatarUrl(partnerAvatar, partnerName, size = 36.dp)
                Spacer(Modifier.width(8.dp))
                Text(partnerName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text("ðŸ”’", fontSize = 11.sp)
            }
            Hairline(Modifier.padding(vertical = 6.dp))
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(messages) { m ->
                    val mine = m["mine"] as? Boolean ?: false
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Column(
                            Modifier.widthIn(max = 260.dp)
                                .clip(RoundedCornerShape(if (mine) 14.dp else 4.dp))
                                .background(if (mine) AccentPink else BgCard)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text((m["text"] ?: "").toString(), color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }
            ChatKeyboardBar(
                value = input, onValueChange = { input = it },
                onSend = { if (input.isNotBlank()) { onSend(input); input = "" } },
                placeholder = "Mensagem privada...",
            )
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// BlockReportModal â€” bloquear/reportar (web BlockReportModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun BlockReportModal(
    visible: Boolean,
    onClose: () -> Unit,
    userName: String,
    userId: String,
    onBlock: () -> Unit,
    onReport: (String) -> Unit,
) {
    if (!visible) return
    var reportReason by remember { mutableStateOf("") }
    var showReportForm by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp),
        ) {
            Text("OpÃ§Ãµes", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("O que deseja fazer com @$userName?", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            if (!showReportForm) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onBlock, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    ) { Text("Bloquear", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = { showReportForm = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentGold),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f)),
                    ) { Text("Reportar", fontWeight = FontWeight.Bold) }
                }
            } else {
                OutlinedTextField(
                    value = reportReason, onValueChange = { reportReason = it },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    placeholder = { Text("Descreva o motivo do reporte", color = TextFaint) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onReport(reportReason); onClose() },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                    enabled = reportReason.isNotBlank(),
                ) { Text("Enviar reporte", fontWeight = FontWeight.Bold, color = Color.Black) }
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancelar", color = TextFaint) }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// UnfriendModal â€” remover amigo (web UnfriendModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun UnfriendModal(
    visible: Boolean,
    userName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    ConfirmDialog(
        title = "Remover amigo",
        message = "Tem certeza que deseja remover @$userName dos seus amigos?",
        confirmText = "Remover",
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// RegionModal â€” seleÃ§Ã£o de regiÃ£o/paÃ­s (web RegionModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
private val REGIONS = listOf(
    "Brasil", "Argentina", "MÃ©xico", "ColÃ´mbia", "Chile", "Peru", "Equador",
    "Portugal", "Espanha", "Estados Unidos", "Filipinas", "Ãndia", "Outros",
)

@Composable
fun RegionModal(
    visible: Boolean,
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("RegiÃ£o", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            LazyColumn {
                items(REGIONS) { region ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(region); onClose() }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(region, color = if (region == selected) Gold else TextPrimary, fontSize = 15.sp,
                            fontWeight = if (region == selected) FontWeight.Bold else FontWeight.Normal)
                        Spacer(Modifier.weight(1f))
                        if (region == selected) Text("âœ“", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// CameraPermissionModal / LocationPermissionModal (web equivalents)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun CameraPermissionModal(visible: Boolean, onAllow: () -> Unit, onDeny: () -> Unit) {
    if (!visible) return
    Dialog(onDismissRequest = onDeny) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ðŸ“·", fontSize = 40.sp)
            Spacer(Modifier.height(10.dp))
            Text("Acesso Ã  cÃ¢mera", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Precisamos da cÃ¢mera para transmitir ao vivo e fazer videochamadas.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDeny, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Agora nÃ£o", color = TextSecondary)
                }
                Button(onClick = onAllow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Permitir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LocationPermissionModal(visible: Boolean, onAllow: () -> Unit, onDeny: () -> Unit) {
    if (!visible) return
    Dialog(onDismissRequest = onDeny) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ðŸ“", fontSize = 40.sp)
            Spacer(Modifier.height(10.dp))
            Text("Acesso Ã  localizaÃ§Ã£o", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Usamos sua localizaÃ§Ã£o para mostrar lives e usuÃ¡rios prÃ³ximos.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDeny, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Agora nÃ£o", color = TextSecondary)
                }
                Button(onClick = onAllow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Permitir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ReminderModal â€” lembretes de live (web ReminderModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun ReminderModal(
    visible: Boolean,
    onClose: () -> Unit,
    reminders: List<Map<String, Any?>>,
    onToggleReminder: (String, Boolean) -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸ”” Lembretes", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (reminders.isEmpty()) {
                Text("Nenhum lembrete ativo", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(reminders) { r ->
                        val id = (r["_id"] ?: r["id"] ?: "").toString()
                        val name = (r["name"] ?: r["username"] ?: "UsuÃ¡rio").toString()
                        val avatar = (r["avatarUrl"] ?: r["avatar"] ?: "").toString()
                        val enabled = r["enabled"] as? Boolean ?: r["isActive"] as? Boolean ?: true
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatarUrl(avatar.ifEmpty { null }, name, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Avisar quando entrar ao vivo", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { onToggleReminder(id, it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = AccentPink),
                            )
                        }
                    }
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// GoogleAccountModal â€” contas Google vinculadas (web GoogleAccountModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun GoogleAccountModal(
    visible: Boolean,
    onClose: () -> Unit,
    accounts: List<Map<String, Any?>>,
    onConnect: () -> Unit,
    onDisconnect: (String) -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸ”— Contas Google", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (accounts.isEmpty()) {
                Text("Nenhuma conta vinculada", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            } else {
                accounts.forEach { acc ->
                    val email = (acc["email"] ?: "").toString()
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ðŸ‡¬", fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(email, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Conta Google vinculada", color = TextSecondary, fontSize = 11.sp)
                        }
                        TextButton(onClick = { onDisconnect(email) }) { Text("Desvincular", color = DangerRed, fontSize = 12.sp) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onConnect, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = BgCard2),
            ) { Text("+ Vincular conta Google", color = TextPrimary, fontWeight = FontWeight.Bold) }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// PandaBlueCardCheckout â€” checkout cartÃ£o (web PandaBlueCardCheckout.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun PandaBlueCheckout(
    visible: Boolean,
    amount: Double,
    onClose: () -> Unit,
    onSuccess: () -> Unit,
    onToast: ((String, ToastType) -> Unit)? = null,
) {
    if (!visible) return
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var processing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("ðŸ’³ Checkout â€” PandaBlue", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Valor: R$ %.2f".format(amount), color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            CheckoutField("NÃºmero do cartÃ£o", cardNumber) { cardNumber = it.filter(Char::isDigit).take(16) }
            Spacer(Modifier.height(10.dp))
            CheckoutField("Nome no cartÃ£o", cardName) { cardName = it }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { CheckoutField("MM/AA", expiry) { expiry = it.take(5) } }
                Box(Modifier.weight(1f)) { CheckoutField("CVV", cvv) { cvv = it.filter(Char::isDigit).take(4) } }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (cardNumber.length < 13 || cardName.isBlank() || cvv.length < 3) {
                        onToast?.invoke("Preencha os dados do cartÃ£o", ToastType.WARNING); return@Button
                    }
                    processing = true
                    scope.launch {
                        try {
                            val r = ApiClient.api.pandaPaymentIntent(bodyToMap(JSONObject().apply {
                                put("amount", amount); put("cardNumber", cardNumber)
                                put("cardName", cardName); put("expiry", expiry); put("cvv", cvv)
                            }))
                            if (r["success"] as? Boolean == true || r["clientSecret"] != null) {
                                onSuccess()
                            } else onToast?.invoke((r["error"] ?: "Pagamento recusado").toString(), ToastType.ERROR)
                        } catch (e: Exception) {
                            onToast?.invoke("Erro no pagamento", ToastType.ERROR)
                        }
                        processing = false
                    }
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                enabled = !processing,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) {
                if (processing) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Pagar R$ %.2f".format(amount), fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancelar", color = TextFaint) }
        }
    }
}

@Composable
private fun CheckoutField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(label, color = TextFaint, fontSize = 13.sp) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
        ),
        shape = RoundedCornerShape(12.dp),
    )
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// TranslationSettingsModal â€” traduÃ§Ã£o de chat (web TranslationSettingsModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
private val LANGUAGES = listOf(
    "pt" to "PortuguÃªs", "en" to "English", "es" to "EspaÃ±ol",
    "fr" to "FranÃ§ais", "de" to "Deutsch", "it" to "Italiano",
    "ja" to "æ—¥æœ¬èªž", "ko" to "í•œêµ­ì–´", "zh" to "ä¸­æ–‡", "ru" to "",
    "ar" to "Ø§Ù„Ø¹Ø±Ø¨ÙŠØ©", "hi" to "à¤¹à¤¿à¤¨à¥à¤¦à¥€",
)

@Composable
fun TranslationSettingsModal(
    visible: Boolean,
    userId: String,
    onClose: () -> Unit,
    onSave: (String, Boolean) -> Unit,
) {
    if (!visible) return
    var targetLang by remember { mutableStateOf("pt") }
    var autoTranslate by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible, userId) {
        if (!visible) return@LaunchedEffect
        try {
            val r = ApiClient.api.getTranslationSettings(userId)
            val s = r["settings"] as? Map<*, *>
            targetLang = (s?.get("lang") ?: s?.get("targetLang") ?: "pt").toString()
            autoTranslate = s?.get("chat") as? Boolean ?: s?.get("autoTranslate") as? Boolean ?: true
        } catch (_: Exception) { }
        loading = false
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸŒ TraduÃ§Ã£o do chat", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (loading) LoadingBox(Modifier.fillMaxWidth().height(100.dp)) else {
                Text("Traduzir mensagens para:", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    items(LANGUAGES) { (code, name) ->
                        Row(
                            Modifier.fillMaxWidth().clickable { targetLang = code }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(name, color = if (code == targetLang) Gold else TextPrimary, fontSize = 14.sp,
                                fontWeight = if (code == targetLang) FontWeight.Bold else FontWeight.Normal)
                            Spacer(Modifier.weight(1f))
                            if (code == targetLang) Text("âœ“", color = Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("TraduÃ§Ã£o automÃ¡tica", color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(checked = autoTranslate, onCheckedChange = { autoTranslate = it }, colors = SwitchDefaults.colors(checkedTrackColor = AccentPink))
                }
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                ApiClient.api.updateTranslationSettings(userId, mapOf(
                                    "settings" to mapOf(
                                        "lang" to targetLang,
                                        "chat" to autoTranslate,
                                    )
                                ))
                            } catch (_: Exception) { }
                        }
                        onSave(targetLang, autoTranslate); onClose()
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Salvar", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// CategoryModal / CategorySelector â€” escolher categoria da live
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
private val LIVE_CATEGORIES = listOf(
    "Just Chatting" to "ðŸ’¬", "Music" to "ðŸŽµ", "Gaming" to "ðŸŽ®",
    "IRL" to "ðŸŒ", "Cooking" to "ðŸ³", "Fitness" to "ðŸ’ª",
    "Art" to "ðŸŽ¨", "Dance" to "ðŸ’ƒ", "ASMR" to "ðŸŽ§", "Talk" to "ðŸ—£ï¸",
)

@Composable
fun CategorySelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        LIVE_CATEGORIES.forEach { (cat, emoji) ->
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (cat == selected) AccentPink.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(emoji, fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text(cat, color = if (cat == selected) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (cat == selected) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (cat == selected) Text("âœ“", color = Gold)
            }
        }
    }
}

@Composable
fun CategoryModal(
    visible: Boolean,
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("Escolha a categoria", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            CategorySelector(selected = selected, onSelect = { onSelect(it); onClose() })
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// HostNoticePlaque â€” aviso do host sobre a live (web HostNoticePlaque.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun HostNoticePlaque(text: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E3A8A).copy(alpha = 0.95f))
            .border(1.dp, AccentBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("ðŸ“¢", fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Filled.Close, "Fechar", tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ResolutionPanel â€” qualidade do stream (web ResolutionPanel.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun ResolutionPanel(
    visible: Boolean,
    currentQuality: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    val qualities = listOf("Auto", "1080p", "720p", "480p", "360p", "160p")
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸ“º Qualidade", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            qualities.forEach { q ->
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(q); onClose() }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(q, color = if (q == currentQuality) Gold else TextPrimary, fontSize = 15.sp,
                        fontWeight = if (q == currentQuality) FontWeight.Bold else FontWeight.Normal)
                    Spacer(Modifier.weight(1f))
                    if (q == currentQuality) Text("âœ“", color = Gold)
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// StreamTypeSelector â€” tipo de transmissÃ£o (web StreamTypeSelector.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun StreamTypeSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val types = listOf(
        "camera" to ("ðŸ“¹" to "CÃ¢mera"),
        "screen" to ("ðŸ–¥ï¸" to "Tela"),
        "both" to ("ðŸ“¹ðŸ–¥ï¸" to "CÃ¢mera + Tela"),
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { (key, pair) ->
            val (emoji, label) = pair
            val sel = key == selected
            Column(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) AccentPink.copy(alpha = 0.25f) else BgCard)
                    .border(1.dp, if (sel) AccentPink else DividerColor, RoundedCornerShape(12.dp))
                    .clickable { onSelect(key) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(emoji, fontSize = 24.sp)
                Text(label, color = if (sel) Gold else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// StreamConfigForm â€” formulÃ¡rio de config da live (web StreamConfigForm.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun StreamConfigForm(
    title: String,
    onTitleChange: (String) -> Unit,
    category: String,
    onCategorySelect: () -> Unit,
    streamType: String,
    onTypeSelect: (String) -> Unit,
    isPrivate: Boolean,
    onPrivateToggle: (Boolean) -> Unit,
    entryFee: String,
    onFeeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title, onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("TÃ­tulo da live", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(12.dp),
        )
        // Categoria
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard)
                .clickable(onClick = onCategorySelect).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("ðŸ·ï¸", fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text("Categoria", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(category, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        // Tipo
        StreamTypeSelector(selected = streamType, onSelect = onTypeSelect)
        // Privada
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("ðŸ”’ Live privada", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("SÃ³ entra quem pagar ou for convidado", color = TextSecondary, fontSize = 11.sp)
            }
            Switch(checked = isPrivate, onCheckedChange = onPrivateToggle, colors = SwitchDefaults.colors(checkedTrackColor = AccentPink))
        }
        if (isPrivate) {
            OutlinedTextField(
                value = entryFee, onValueChange = { onFeeChange(it.filter(Char::isDigit)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Taxa de entrada (diamantes)", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// StreamUrlConfig â€” config de URLs RTMP/HLS (web StreamUrlConfig.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun StreamUrlConfig(
    rtmpUrl: String,
    streamKey: String,
    onRtmpChange: (String) -> Unit,
    onKeyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ðŸ”— ConfiguraÃ§Ã£o de stream", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = rtmpUrl, onValueChange = onRtmpChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("URL RTMP", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(10.dp),
        )
        OutlinedTextField(
            value = streamKey, onValueChange = onKeyChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Stream Key", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(10.dp),
        )
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// LiveNotificationModal â€” notificaÃ§Ãµes da live (web LiveNotificationModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun LiveNotificationModal(
    visible: Boolean,
    onClose: () -> Unit,
    notifications: List<Map<String, Any?>>,
    onMarkRead: (String) -> Unit = {},
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ðŸ”” NotificaÃ§Ãµes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { notifications.forEach { (it["_id"] ?: it["id"])?.let { id -> onMarkRead(id.toString()) } } }) {
                    Text("Marcar todas", color = Gold, fontSize = 12.sp)
                }
            }
            if (notifications.isEmpty()) Text("Nenhuma notificaÃ§Ã£o", color = TextSecondary, modifier = Modifier.padding(16.dp))
            else LazyColumn {
                items(notifications.take(50)) { n ->
                    val id = (n["_id"] ?: n["id"] ?: "").toString()
                    val read = n["read"] as? Boolean ?: false
                    val title = (n["title"] ?: n["message"] ?: "NotificaÃ§Ã£o").toString()
                    val time = (n["createdAt"] ?: "").toString().take(16)
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (read) Color.Transparent else AccentPink.copy(alpha = 0.06f))
                            .clickable { onMarkRead(id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = if (read) FontWeight.Normal else FontWeight.Bold, maxLines = 2)
                            Text(time, color = TextFaint, fontSize = 10.sp)
                        }
                        if (!read) Box(Modifier.size(8.dp).clip(CircleShape).background(AccentPink))
                    }
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// LiveStreamManualModal â€” configurar live manual/externa (web LiveStreamManualModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun LiveStreamManualModal(
    visible: Boolean,
    onClose: () -> Unit,
    onStart: (String, String) -> Unit,
) {
    if (!visible) return
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Just Chatting") }
    var streamUrl by remember { mutableStateOf("") }
    var showCategory by remember { mutableStateOf(false) }

    AppBottomSheet(onDismiss = onClose) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        ) {
            Text("ðŸ“¡ Live manual/externa", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("TÃ­tulo da transmissÃ£o", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp)).background(BgCard)
                    .clickable { showCategory = true }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ðŸ·ï¸", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text("Categoria", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(category, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = streamUrl, onValueChange = { streamUrl = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("URL do stream (HLS/RTMP)", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onStart(title, streamUrl); onClose() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                enabled = title.isNotBlank() && streamUrl.isNotBlank(),
            ) { Text("Iniciar transmissÃ£o", fontWeight = FontWeight.Bold) }
        }
    }

    if (showCategory) {
        CategoryModal(visible = true, selected = category, onSelect = { category = it }, onClose = { showCategory = false })
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// CoHostInvitationScreen â€” tela de convite co-host recebida (web CoHostInvitationScreen.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun CoHostInvitationScreen(
    invite: Map<String, Any?>,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    val inviterName = (invite["inviterName"] ?: invite["fromName"] ?: "UsuÃ¡rio").toString()
    val inviterAvatar = (invite["inviterAvatar"] ?: invite["fromAvatar"] ?: "").toString()
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("ðŸ¤", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("Convite de Co-apresentador", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("@$inviterName quer dividir a tela com vocÃª ao vivo!", color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 80.dp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDecline, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Text("Recusar", color = TextSecondary, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onAccept, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                Text("Aceitar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// FriendRequestNotification â€” notificaÃ§Ã£o de pedido de amizade (web FriendRequestNotification.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun FriendRequestNotification(
    requesterName: String,
    requesterAvatar: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(1.dp, AccentPink.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatarUrl(requesterAvatar, requesterName, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("$requesterName", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("enviou um pedido de amizade", color = TextSecondary, fontSize = 11.sp)
        }
        TextButton(onClick = onDecline) { Text("âœ•", color = DangerRed, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onAccept) { Text("âœ“", color = OnlineGreen, fontWeight = FontWeight.Bold) }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// JoinEffectOverlay â€” efeito de entrada na live (web JoinEffectOverlay.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun JoinEffectOverlay(
    userName: String,
    avatarUrl: String? = null,
    level: Int = 1,
    onFinished: () -> Unit,
) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2500)
        visible = false
        onFinished()
    }
    if (!visible) return
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(AccentPurple.copy(alpha = 0.8f), AccentPink.copy(alpha = 0.8f))))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatarUrl(avatarUrl, userName, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        userName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(6.dp))
                    LevelBadge(level = level)
                }
                Text("entrou na sala", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// GiftAnimationPanel â€” Ãºltimos presentes recebidos
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
data class GiftEvent(
    val senderName: String,
    val giftName: String,
    val giftIcon: String,
    val quantity: Int,
    val senderAvatar: String = "",
)

/** RÃ©plica de components/live/GiftAnimationOverlay.tsx â€” presente grande no centro. */
@Composable
fun GiftAnimationOverlay(gift: GiftEvent?, onFinished: () -> Unit) {
    if (gift == null) return
    var visible by remember(gift) { mutableStateOf(true) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(300), label = "giftAlpha")
    val scale by animateFloatAsState(
        if (visible) 1f else 0.85f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "giftScale",
    )
    LaunchedEffect(gift) {
        delay(2600)
        visible = false
        delay(350)
        onFinished()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .graphicsLayer { this.alpha = alpha; scaleX = scale; scaleY = scale }
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                when {
                    GiftSvgHelper.hasSvg(gift.giftName) ->
                        GiftSvgHelper.GiftIconFor(gift.giftName, Modifier.size(120.dp))
                    gift.giftIcon.startsWith("http") ->
                        AsyncImage(
                            model = gift.giftIcon,
                            contentDescription = gift.giftName,
                            modifier = Modifier.size(120.dp),
                        )
                    gift.giftIcon.isNotBlank() -> Text(gift.giftIcon, fontSize = 92.sp)
                    else -> GiftSvgHelper.GiftIconFor(gift.giftName, Modifier.size(120.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatarUrl(gift.senderAvatar.ifBlank { null }, gift.senderName, size = 28.dp)
                Spacer(Modifier.width(8.dp))
                Text(gift.senderName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(6.dp))
                Text("enviou", color = Color(0xFFD4D4D8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(6.dp))
                Text(gift.giftName, color = Color(0xFFFDE047), fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "X ${gift.quantity}",
                    color = Color(0xFFFFD700), fontSize = 30.sp,
                    fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "PRESENTE DE LUXO",
                    color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// GiftAnimationPanel â€” Ãºltimos presentes recebidos
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun GiftAnimationPanel(gifts: List<GiftEvent>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        gifts.takeLast(3).forEach { g ->
            Row(
                Modifier.clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(g.giftIcon, fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text("${g.senderName}: ${g.giftName}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// GiftAdminPanel â€” painel admin de presentes (web GiftAdminPanel.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun GiftAdminPanel(
    visible: Boolean,
    onClose: () -> Unit,
    gifts: List<Map<String, Any?>>,
    onAddGift: (name: String, price: Int, emoji: String) -> Unit,
    onDeleteGift: (String) -> Unit,
) {
    if (!visible) return
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("ðŸŽ") }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸŽ Gerenciar presentes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            // Lista
            LazyColumn(Modifier.heightIn(max = 200.dp)) {
                items(gifts) { g ->
                    val gid = (g["_id"] ?: g["id"] ?: "").toString()
                    val gname = (g["name"] ?: g["title"] ?: "").toString()
                    val gprice = (g["price"] ?: g["diamonds"] ?: 0).toString()
                    val gemoji = (g["icon"] ?: g["emoji"] ?: g["image"] ?: "ðŸŽ").toString()
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(gemoji, fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(gname, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("$gprice??", color = Gold, fontSize = 11.sp)
                        }
                        IconButton(onClick = { onDeleteGift(gid) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, "Excluir", tint = DangerRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            // Form novo
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 24.sp, modifier = Modifier.clickable { emoji = if (emoji == "ðŸŽ") "â¤ï¸" else "ðŸŽ" })
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nome", color = TextFaint, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = price, onValueChange = { price = it.filter(Char::isDigit) },
                    modifier = Modifier.width(80.dp),
                    placeholder = { Text("ðŸ’Ž", color = TextFaint, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                IconButton(onClick = {
                    val p = price.toIntOrNull() ?: 0
                    if (name.isNotBlank() && p > 0) { onAddGift(name, p, emoji); name = ""; price = "" }
                }) { Icon(Icons.Filled.AddCircle, "Adicionar", tint = AccentPink) }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// LiveHeader â€” header da live (web LiveHeader.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun LiveHeader(
    hostName: String,
    hostAvatar: String?,
    viewerCount: Int,
    category: String,
    onBack: () -> Unit,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=0.7f), Color.Transparent)))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
        }
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha=0.4f)).clickable(onClick = onProfileClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatarUrl(hostAvatar, hostName, size = 34.dp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(hostName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("ðŸ‘ $viewerCount  â€¢  $category", color = Color.White.copy(alpha=0.8f), fontSize = 10.sp)
            }
        }
        Box(
            Modifier.clip(RoundedCornerShape(12.dp))
                .background(DangerRed).padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(4.dp))
                Text("AO VIVO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// StreamLikeButton â€” botÃ£o de like animado (web StreamLikeButton.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun StreamLikeButton(
    liked: Boolean,
    likeCount: Int,
    onLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heartScale = remember { Animatable(1f) }
    val heartScope = rememberCoroutineScope()
    Column(
        modifier.clickable {
            heartScope.launch {
                heartScale.snapTo(1.4f)
                heartScale.animateTo(1f, tween(300))
            }
            onLike()
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "â¤ï¸", fontSize = (24 * heartScale.value).sp,
            modifier = Modifier.graphicsLayer(scaleX = heartScale.value, scaleY = heartScale.value),
        )
        Text("$likeCount", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// StreamToolsPanel â€” painel de ferramentas da live (web StreamToolsPanel.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun StreamToolsPanel(
    isHost: Boolean,
    micOn: Boolean,
    cameraOn: Boolean,
    soundOn: Boolean,
    onToggleMic: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRoulette: () -> Unit = {},
    onOpenCoHost: () -> Unit = {},
    onOpenPK: () -> Unit = {},
    onOpenCall: () -> Unit = {},
    onOpenBeauty: () -> Unit = {},
    onOpenTranslation: () -> Unit = {},
    onOpenGiftAdmin: () -> Unit = {},
    onEndStream: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isHost) {
            ToolButton("ðŸŽ¡", "Roleta", onOpenRoulette)
            ToolButton("ðŸ¤", "Co-host", onOpenCoHost)
            ToolButton("âš”ï¸", "Batalha PK", onOpenPK)
            ToolButton("ðŸ“ž", "Chamada", onOpenCall)
            ToolButton("ðŸ’„", "Beleza", onOpenBeauty)
            ToolButton("ðŸŒ", "TraduÃ§Ã£o", onOpenTranslation)
            ToolButton("ðŸŽ", "Presentes", onOpenGiftAdmin)
            ToolButton("ðŸ”´", "Encerrar", onEndStream, danger = true)
        }
        ToolButton(if (micOn) "ðŸŽ¤" else "ðŸ”‡", "Mic", onToggleMic)
        ToolButton(if (cameraOn) "ðŸ“¹" else "ðŸ“·", "CÃ¢mera", onToggleCamera)
        ToolButton(if (soundOn) "ðŸ”Š" else "ðŸ”‡", "Som", onToggleSound)
    }
}

@Composable
private fun ToolButton(emoji: String, label: String, onClick: () -> Unit, danger: Boolean = false) {
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (danger) DangerRed.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 22.sp)
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// GateTransitionOverlay â€” transiÃ§Ã£o de verificaÃ§Ã£o etÃ¡ria (web GateTransitionOverlay.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun GateTransitionOverlay(visible: Boolean, message: String = "Verificando...") {
    if (!visible) return
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Gold, strokeWidth = 3.dp, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(16.dp))
            Text(message, color = TextSecondary, fontSize = 14.sp)
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// AgeVerificationGate â€” portÃ£o de verificaÃ§Ã£o etÃ¡ria (web AgeVerificationGate.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun AgeVerificationGate(
    required: Boolean,
    verified: Boolean,
    onVerify: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!required || verified) {
        content()
        return
    }
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("ðŸ”ž", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text("VerificaÃ§Ã£o etÃ¡ria", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Este conteÃºdo Ã© para maiores de 18 anos. Verifique sua idade para continuar.",
            color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onVerify, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
            Text("Verificar idade", fontWeight = FontWeight.Bold)
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ConnectionQualityIndicator â€” indicador de qualidade (web ConnectionQualityIndicator.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun ConnectionQualityIndicator(quality: String, modifier: Modifier = Modifier) {
    val (color, label) = when (quality.lowercase()) {
        "good", "alta", "excellent" -> OnlineGreen to "Boa"
        "medium", "mÃ©dia", "fair" -> AccentGold to "MÃ©dia"
        "poor", "baixa", "bad" -> DangerRed to "Ruim"
        else -> TextSecondary to "â€”"
    }
    Row(modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=0.5f)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// BroadcasterProfileModal â€” mini perfil do broadcaster (web BroadcasterProfileModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun BroadcasterProfileModal(
    visible: Boolean,
    onClose: () -> Unit,
    userId: String,
    name: String,
    avatarUrl: String?,
    level: Int = 1,
    isFollowing: Boolean = false,
    onFollow: () -> Unit = {},
    onMessage: () -> Unit = {},
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UserAvatarUrl(avatarUrl, name, size = 72.dp)
            Spacer(Modifier.height(10.dp))
            Text(name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelBadge(level, size = 22.dp)
                Spacer(Modifier.width(6.dp))
                if (level >= 5) PremiumLevelBadge(level = level)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onMessage, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("ðŸ’¬ Msg", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Button(
                    onClick = onFollow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFollowing) BgCard2 else AccentPink),
                ) {
                    Text(if (isFollowing) "Seguindo" else "Seguir", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// RankedAvatar â€” avatar com cor de ranking (web RankedAvatar.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun RankedAvatar(rank: Int, avatarUrl: String?, name: String?, size: Dp = 44.dp) {
    val ringColor = when (rank) {
        1 -> Color(0xFFFFD700); 2 -> Color(0xFFC0C0C0); 3 -> Color(0xFFCD7F32)
        else -> AccentPink
    }
    Box(Modifier.size(size + 6.dp).clip(CircleShape).border(3.dp, ringColor, CircleShape), contentAlignment = Alignment.Center) {
        UserAvatarUrl(avatarUrl, name, size = size)
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ClubCrestIcon â€” Ã­cone de clÃ£ (web ClubCrestIcon.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun ClubCrestIcon(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(AccentPurple, AccentPink))),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = (size.value * 0.35f).sp)
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ChatMessage / EntryChatMessage / CaptionChatMessage â€” bolhas de chat da live
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
data class LiveChatMsg(
    val id: String,
    val userId: String,
    val userName: String,
    val avatarUrl: String?,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystem: Boolean = false,
    val isEntry: Boolean = false,
    val level: Int = 1,
    val badge: String? = null,
)

@Composable
fun LiveChatMessageBubble(msg: LiveChatMsg, isBroadcaster: Boolean = false, modifier: Modifier = Modifier) {
    if (msg.isSystem) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                msg.text, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=0.5f)).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        return
    }
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.Top) {
        UserAvatarUrl(msg.avatarUrl, msg.userName, size = 28.dp)
        Spacer(Modifier.width(6.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(msg.userName, color = if (isBroadcaster) Gold else AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                msg.badge?.let { Text(" $it", fontSize = 10.sp) }
                LevelBadge(msg.level, size = 14.dp)
                Spacer(Modifier.width(4.dp))
                Text(msg.text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun EntryChatMessage(userName: String, avatarUrl: String?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        UserAvatarUrl(avatarUrl, userName, size = 24.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            "$userName entrou na live", color = OnlineGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CaptionChatMessage(text: String, userName: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(
            "$userName: $text", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha=0.6f)).padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// BeautyEffectsPanel / TeBeautyPanel â€” painel de efeitos de beleza
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun BeautyEffectsPanel(
    visible: Boolean,
    onClose: () -> Unit,
    onApplyBeauty: (String, Float) -> Unit = { _, _ -> },
    onReset: () -> Unit = {},
) {
    if (!visible) return
    val effects = listOf(
        "Suavizar" to "smooth", "Clarear" to "whiten", "Rosar" to "rosy",
        "Afinar" to "slim", "RealÃ§ar olhos" to "eyes", "RealÃ§ar nariz" to "nose",
        "Esticar rosto" to "face", "Engrandecer olhos" to "eyeSize",
    )
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ðŸ’„ Efeitos de beleza", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onReset) { Text("Resetar", color = DangerRed, fontSize = 12.sp) }
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
            }
            LazyColumn {
                items(effects) { (label, key) ->
                    var value by remember { mutableFloatStateOf(0.5f) }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("${(value * 100).toInt()}%", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = value, onValueChange = { value = it; onApplyBeauty(key, it) },
                            colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = AccentPink),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeBeautyPanel(
    visible: Boolean,
    onClose: () -> Unit,
    onApplyEffect: (String, Float) -> Unit = { _, _ -> },
    onReset: () -> Unit = {},
) {
    // Painel alternativo â€” mesma funÃ§Ã£o, categorias diferentes
    BeautyEffectsPanel(visible, onClose, onApplyEffect, onReset)
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// LiveCallInvitation â€” UI de chamada recebida (web LiveCallInvitation.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun LiveCallInvitation(
    callerName: String,
    callerAvatar: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    isVideo: Boolean = true,
) {
    Column(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(if (isVideo) "ðŸ“¹" else "ðŸ“ž", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text("Chamada ${if (isVideo) "de vÃ­deo" else "de Ã¡udio"} recebida", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(callerName, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        UserAvatarUrl(callerAvatar, callerName, size = 90.dp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(DangerRed).clickable(onClick = onDecline),
                    contentAlignment = Alignment.Center,
                ) { Text("âœ•", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(6.dp))
                Text("Recusar", color = Color.White, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(OnlineGreen).clickable(onClick = onAccept),
                    contentAlignment = Alignment.Center,
                ) { Text("âœ“", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(6.dp))
                Text("Aceitar", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// ToolsModal â€” grade de ferramentas da live (web live/ToolsModal.tsx)
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
@Composable
fun LiveToolsModal(
    visible: Boolean,
    onClose: () -> Unit,
    isHost: Boolean,
    onRoulette: () -> Unit = {},
    onCoHost: () -> Unit = {},
    onBattle: () -> Unit = {},
    onCall: () -> Unit = {},
    onCamera: () -> Unit = {},
    onBeauty: () -> Unit = {},
    onMic: () -> Unit = {},
    onTranslation: () -> Unit = {},
    onGiftAdmin: () -> Unit = {},
    onEndStream: () -> Unit = {},
    micOn: Boolean = true,
    cameraOn: Boolean = true,
) {
    if (!visible) return
    val tools = mutableListOf<Triple<String, String, () -> Unit>>()
    if (isHost) {
        tools += Triple("ðŸŽ¡", "Roleta", onRoulette)
        tools += Triple("ðŸ¤", "Co-host", onCoHost)
        tools += Triple("âš”ï¸", "Batalha", onBattle)
        tools += Triple("ðŸ“ž", "Chamada", onCall)
        tools += Triple("ðŸŽ", "Presentes", onGiftAdmin)
    }
    tools += Triple("ðŸ“¹", "CÃ¢mera", onCamera)
    tools += Triple("ðŸ’„", "Beleza", onBeauty)
    tools += Triple("ðŸŽ¤", "Mic", onMic)
    tools += Triple("ðŸŒ", "TraduÃ§Ã£o", onTranslation)
    if (isHost) tools += Triple("ðŸ”´", "Encerrar", onEndStream)

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("ðŸ› ï¸ Ferramentas", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tools.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { (emoji, label, action) ->
                            Column(
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BgCard)
                                    .clickable { action(); onClose() }
                                    .padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(emoji, fontSize = 26.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
// UtilitÃ¡rios
// â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
internal fun itToMap(obj: JSONObject): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val k = keys.next().toString()
        map[k] = when (val v = obj.opt(k)) {
            JSONObject.NULL -> null
            is JSONObject -> itToMap(v)
            is org.json.JSONArray -> (0 until v.length()).map { i -> v.opt(i)?.let { if (it is JSONObject) itToMap(it) else it } }
            else -> v
        }
    }
    return map
}

internal fun bodyToMap(obj: JSONObject): Map<String, Any?> = itToMap(obj)

private fun parseUsersList(resp: Map<String, Any?>): List<User> {
    val list = (resp["friends"] ?: resp["users"] ?: resp["data"] ?: emptyList<Any>()) as? List<*> ?: return emptyList()
    return list.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        User(
            id = (m["id"] ?: m["userId"] ?: m["_id"] ?: "").toString(),
            name = (m["name"] ?: m["displayName"] ?: m["username"] ?: "UsuÃ¡rio").toString(),
            username = (m["username"] ?: "").toString(),
            avatarUrl = (m["avatarUrl"] ?: m["avatar"] ?: "").toString(),
            level = (m["level"] as? Number)?.toInt() ?: 1,
        )
    }.filter { it.id.isNotEmpty() }
}
