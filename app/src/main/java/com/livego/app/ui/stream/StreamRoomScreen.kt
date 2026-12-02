package com.livego.app.ui.stream

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.livego.app.core.Env
import com.livego.app.data.*
import com.livego.app.player.SdpObserverAdapter
import com.livego.app.player.WhepPlayer
import com.livego.app.ui.components.*
import com.livego.app.ui.modals.*
import com.livego.app.ui.theme.*
import io.socket.emitter.Emitter
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.webrtc.EglBase
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoSink

/**
 * Sala da live — player WHEP (WebRTC) + chat Socket.IO em tempo real.
 * Equivalente ao StreamRoom.tsx do web.
 */
@Composable
fun StreamRoomScreen(streamId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    val listState = rememberLazyListState()

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var streamInfo by remember { mutableStateOf<Streamer?>(null) }
    var playError by remember { mutableStateOf<String?>(null) }
    var likes by remember { mutableStateOf(0) }
    var isLiked by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf(0) }
    var isPaying by remember { mutableStateOf(false) }
    var pkBanner by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var showGifts by remember { mutableStateOf(false) }
    var gifts by remember { mutableStateOf<List<Gift>>(emptyList()) }

    // ── Modais da live (paridade com o web) ─────────────────────────
    var showTools by remember { mutableStateOf(false) }
    var showRoulette by remember { mutableStateOf(false) }
    var inviteMode by remember { mutableStateOf<InviteMode?>(null) }
    var showOnlineUsers by remember { mutableStateOf(false) }
    var showEndConfirm by remember { mutableStateOf(false) }
    var pkInvite by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var toast by remember { mutableStateOf<ToastData?>(null) }
    var userDiamonds by remember { mutableIntStateOf(user?.diamonds ?: 0) }
    var giftEvents by remember { mutableStateOf<List<GiftEvent>>(emptyList()) }
    var hostNotice by remember { mutableStateOf<String?>(null) }

    val isHost = streamInfo?.hostId == user?.id || streamInfo?.hostId == null && user?.id == streamInfo?.id

    val renderer = remember { SurfaceViewRenderer(context) }
    val eglBase = remember { EglBase.create() }
    val player = remember { WhepPlayer(context) }

    // Permissão de áudio (WebRTC precisa pra tocar o áudio da live)
    val micPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
        renderer.init(eglBase.eglBaseContext, null)
        renderer.setEnableHardwareScaler(true)
    }
    DisposableEffect(Unit) {
        onDispose { eglBase.release() }
    }

    // Carrega dados da sala + conecta socket + inicia player
    LaunchedEffect(streamId) {
        try {
            val res = ApiClient.api.getStream(streamId)
            streamInfo = GsonHolder.gson.fromJson(
                GsonHolder.gson.toJson(res), Streamer::class.java
            )
            // Sala privada?
            val access = ApiClient.api.checkAccess(streamId, user?.id ?: "")
            if (access["locked"] as? Boolean == true || access["isPrivate"] as? Boolean == true) {
                isLocked = true
                entryFee = (access["fee"] as? Number)?.toInt()
                    ?: (access["entryFee"] as? Number)?.toInt() ?: 0
            }
        } catch (_: Exception) {}

        // PK ativo?
        try {
            val pk = ApiClient.api.getActivePk(streamId)
            val data = pk["data"] as? Map<String, Any?> ?: pk
            if (data["active"] as? Boolean == true || data["battle"] != null) {
                pkBanner = data
            }
        } catch (_: Exception) {}

        // Presentes disponíveis
        try {
            val g = ApiClient.api.getGifts()
            @Suppress("UNCHECKED_CAST")
            gifts = (g["gifts"] as? List<Map<String, Any?>>)?.map {
                Gift(
                    id = (it["id"] ?: "") as String,
                    name = (it["name"] ?: "Presente") as String,
                    icon = (it["icon"] ?: "🎁") as String,
                    price = (it["price"] as? Number)?.toInt() ?: 0,
                )
            } ?: emptyList()
        } catch (_: Exception) {}

        val sock = SocketManager.connect(AuthStore.let { TokenStore.token }, user?.id)
        sock.on("connect", Emitter.Listener {
            SocketManager.joinStream(streamId, user?.id ?: "", user?.name ?: "")
        })

        val onMessage = Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val msg = parseSocketMessage(json)
                if (msg != null) {
                    messages = messages + msg
                }
            }
        }
        SocketManager.on("live_message", onMessage)
        SocketManager.on("live_caption", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val text = json.optString("text")
                if (text.isNotBlank()) {
                    messages = messages + ChatMessage(
                        id = "cap_${json.optString("userId")}_${json.optString("timestamp")}_$text",
                        type = "chat",
                        user = json.optString("userName", "Legenda"),
                        userId = json.optString("userId"),
                        message = text,
                        isCaption = true,
                        captionLang = json.optString("lang", "pt"),
                    )
                }
            }
        })

        // Aviso do host
        try {
            val hn = ApiClient.api.getHostNotice(streamId)
            (hn["notice"] ?: hn["message"] ?: hn["text"])?.toString()?.takeIf { it.isNotBlank() }?.let { hostNotice = it }
        } catch (_: Exception) {}

        // Convites PK / co-host recebidos
        SocketManager.on("pk_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { pkInvite = itToMap(json) }
        })
        SocketManager.on("cohost_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { pkInvite = itToMap(json) + ("inviteType" to "co-host") }
        })
        SocketManager.on("call_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                pkInvite = itToMap(json) + ("inviteType" to "call")
            }
        })
        // Saldo de diamantes em tempo real
        SocketManager.on("diamonds_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("diamonds", -1).takeIf { it >= 0 }?.let { userDiamonds = it }
            }
        })
        // Presente recebido → animação
        SocketManager.on("live_gift_received", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                giftEvents = giftEvents + GiftEvent(
                    senderName = json.optString("senderName", json.optString("userName", "Alguém")),
                    giftName = json.optString("giftName", json.optString("name", "Presente")),
                    giftIcon = json.optString("giftIcon", json.optString("icon", "🎁")),
                    quantity = json.optInt("quantity", 1),
                )
                if (giftEvents.size > 5) giftEvents = giftEvents.takeLast(5)
            }
        })

        player.setCallbacks(
            scope = scope,
            videoSink = renderer,
            onRemoteStream = {},
            onFailed = { err -> playError = err },
        )
        player.play(Env.whepPlayUrl(streamId))

        // cleanup no dispose
        try {
            kotlinx.coroutines.delay(Long.MAX_VALUE)
        } finally {
            SocketManager.off("live_message", onMessage)
            SocketManager.leaveStream(streamId, user?.id ?: "")
            player.release()
        }
    }

    // Scroll pro fim quando chega mensagem
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // Vídeo
        AndroidView(
            factory = { renderer },
            modifier = Modifier.fillMaxSize(),
        )

        playError?.let {
            Text(
                it, color = Color.White, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.Center)
                    .background(Color(0x88000000), RoundedCornerShape(8.dp))
                    .padding(12.dp),
            )
        }

        // Banner PK (placa do VS no topo)
        pkBanner?.let { pk ->
            Row(
                Modifier.align(Alignment.TopCenter)
                    .statusBarsPadding().padding(top = 64.dp)
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xB3000000))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text((pk["nameA"] ?: "A") as String, color = Color.White,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f), maxLines = 1)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VS", color = Color(0xFFFF2D85), fontSize = 9.sp,
                        fontWeight = FontWeight.Black)
                    Text(
                        "${(pk["scoreA"] as? Number)?.toInt() ?: 0} : ${(pk["scoreB"] as? Number)?.toInt() ?: 0}",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black,
                    )
                }
                Text((pk["nameB"] ?: "B") as String, color = Color.White,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f), maxLines = 1)
            }
        }

        // Overlay sala privada bloqueada
        if (isLocked) {
            Column(
                Modifier.fillMaxSize().background(Color(0xCC000000))
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("🔒", fontSize = 48.sp)
                Spacer(Modifier.height(16.dp))
                Text("Sala Privada", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Black)
                Text("Pague para entrar na sala",
                    color = Color(0xFF8B8B9E), fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "💎 ${if (entryFee > 0) entryFee else 0}",
                    color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black,
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        isPaying = true
                        scope.launch {
                            try {
                                val res = ApiClient.api.payEntryFee(mapOf("streamId" to streamId))
                                if (res["success"] as? Boolean == true) {
                                    isLocked = false
                                }
                            } catch (_: Exception) {}
                            isPaying = false
                        }
                    },
                    enabled = !isPaying,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9747FF)),
                ) {
                    Text(if (isPaying) "Pagando..." else "💎 Pagar e assistir",
                        color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Topo: voltar + info do host + botão de ferramentas
        Row(
            Modifier.fillMaxWidth().statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    streamInfo?.name ?: "Live",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                )
                Text(
                    "${streamInfo?.viewerCount ?: streamInfo?.viewers ?: 0} assistindo",
                    color = Color(0xCCFFFFFF), fontSize = 11.sp,
                )
            }
            // Ferramentas da live (roleta, co-host, PK, etc.)
            IconButton(
                onClick = { showTools = true },
                modifier = Modifier.size(40.dp)
                    .clip(CircleShape).background(Color(0x66000000)),
            ) {
                Text("🛠️", fontSize = 18.sp)
            }
        }

        // Aviso do host
        hostNotice?.let { notice ->
            HostNoticePlaque(
                text = notice,
                onDismiss = { hostNotice = null },
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 56.dp),
            )
        }

        // Toast
        ToastHost(toast, modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 100.dp))

        // Animação de presente recebido
        giftEvents.lastOrNull()?.let { g ->
            GiftAnimationOverlay(gift = g, onFinished = { giftEvents = giftEvents.dropLast(1) })
        }

        // Chat (metade inferior)
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding().imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(messages, key = { it.id }) { m ->
                    ChatBubble(m)
                }
            }
            // Input
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.take(200) },
                    placeholder = { Text("Diga oi...", color = Color(0x99FFFFFF), fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                    ),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val text = input.trim()
                        if (text.isNotEmpty() && user?.id?.isNotEmpty() == true) {
                            SocketManager.sendChat(streamId, user!!.id, user!!.name, text)
                            input = ""
                        }
                    },
                    modifier = Modifier.background(AccentPink, CircleShape),
                ) {
                    Icon(Icons.Default.Send, "Enviar", tint = Color.White)
                }
            }
        }

        // Botões laterais: curtir + presente
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Curtir
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {
                        isLiked = !isLiked
                        likes += if (isLiked) 1 else -1
                        if (likes < 0) likes = 0
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        "Curtir",
                        tint = if (isLiked) Color(0xFFFF2D55) else Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text("$likes", color = Color.White, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
            // Presente
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { showGifts = !showGifts },
                    modifier = Modifier.size(44.dp),
                ) {
                    Text("🎁", fontSize = 24.sp)
                }
                Text("Presentes", color = Color.White, fontSize = 10.sp)
            }
        }

        // Painel de presentes
        if (showGifts) {
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color(0xF2111111))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enviar presente", color = Color.White,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    TextButton(onClick = { showGifts = false }) {
                        Text("✕", color = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
                    modifier = Modifier.heightIn(max = 200.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(gifts) { g ->
                        Column(
                            Modifier.clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1C1C1E))
                                .clickable {
                                    // Envia presente via socket
                                    SocketManager.sendChat(
                                        streamId, user?.id ?: "", user?.name ?: "",
                                        "🎁 ${g.name} x1",
                                    )
                                    showGifts = false
                                }
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(g.icon, fontSize = 26.sp)
                            Text(g.name, color = Color.White, fontSize = 10.sp,
                                maxLines = 1)
                            Text("💎${g.price}", color = Color(0xFFFBBF24),
                                fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ═══ Modais da live ════════════════════════════════════════
        LiveToolsModal(
            visible = showTools,
            onClose = { showTools = false },
            isHost = isHost,
            onRoulette = { showRoulette = true },
            onCoHost = { inviteMode = InviteMode.COHOST },
            onBattle = { inviteMode = InviteMode.BATTLE },
            onCall = { inviteMode = InviteMode.CALL },
            onGiftAdmin = { showGifts = true },
            onEndStream = { showEndConfirm = true },
        )

        RouletteModal(
            visible = showRoulette,
            onClose = { showRoulette = false },
            ownerId = streamInfo?.hostId ?: streamInfo?.id ?: "",
            streamId = streamId,
            canEdit = isHost,
            currentUserId = user?.id ?: "",
            currentUserDiamonds = userDiamonds,
            onDiamondsChanged = { userDiamonds = it },
            onToast = { msg, type -> toast = ToastData(msg, type) },
        )

        inviteMode?.let { mode ->
            CoHostModal(
                visible = true,
                onClose = { inviteMode = null },
                streamId = streamId,
                mode = mode,
                currentUser = user,
                onInviteSent = { u -> toast = ToastData("Convite enviado para ${u.name}", ToastType.SUCCESS) },
                onOpenTimerSettings = { },
                onToast = { msg, type -> toast = ToastData(msg, type) },
            )
        }

        OnlineUsersModal(
            visible = showOnlineUsers,
            onClose = { showOnlineUsers = false },
            streamId = streamId,
            isHost = isHost,
        )

        EndStreamConfirmationModal(
            visible = showEndConfirm,
            stats = mapOf(
                "viewers" to (streamInfo?.viewerCount ?: 0),
                "gifts" to gifts.size,
            ),
            onConfirm = {
                scope.launch {
                    try { ApiClient.api.endStream(streamId) } catch (_: Exception) {}
                    onBack()
                }
            },
            onCancel = { showEndConfirm = false },
        )

        pkInvite?.let { inv ->
            PKInviteModal(
                invite = inv,
                currentUserId = user?.id ?: "",
                inviteeName = user?.name ?: "",
                inviteeAvatar = user?.avatarUrl,
                onAccept = {
                    scope.launch {
                        try {
                            ApiClient.api.pkRespondInvite(
                                (inv["_id"] ?: inv["id"] ?: "").toString(),
                                bodyToMap(JSONObject().put("response", "accept")),
                            )
                        } catch (_: Exception) {}
                        pkInvite = null
                    }
                },
                onReject = {
                    scope.launch {
                        try {
                            ApiClient.api.pkRespondInvite(
                                (inv["_id"] ?: inv["id"] ?: "").toString(),
                                bodyToMap(JSONObject().put("response", "reject")),
                            )
                        } catch (_: Exception) {}
                        pkInvite = null
                    }
                },
            )
        }
    }
}

@Composable
private fun ChatBubble(m: ChatMessage) {
    val isCaption = m.isCaption == true
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${m.user ?: "?"}: ",
            color = if (isCaption) AccentCyan else Color(0xFFFFD700),
            fontSize = 12.sp, fontWeight = FontWeight.Bold,
        )
        Text(
            m.message ?: m.text ?: "",
            color = Color.White, fontSize = 13.sp,
            fontStyle = if (isCaption) androidx.compose.ui.text.font.FontStyle.Italic
                        else androidx.compose.ui.text.font.FontStyle.Normal,
        )
    }
}

private object GsonHolder {
    val gson = com.google.gson.Gson()
}

private fun parseSocketMessage(json: JSONObject): ChatMessage? {
    val text = json.optString("text").ifBlank { json.optString("message") }
    if (text.isBlank()) return null
    return ChatMessage(
        id = json.optString("id").ifBlank { "${json.optString("userId")}_${json.optString("timestamp")}_$text" },
        type = "chat",
        user = json.optString("userName", json.optString("user", "?")),
        userId = json.optString("userId"),
        message = text,
        avatar = json.optString("avatarUrl"),
        level = json.optInt("level", 1),
        timestamp = json.opt("timestamp"),
        isCaption = json.optBoolean("isCaption"),
        captionLang = json.optString("captionLang").ifBlank { null },
        isInterim = json.optBoolean("isInterim"),
        isRoulette = json.optBoolean("isRoulette"),
    )
}
