package com.livego.app.ui.stream

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.awaitFirstDown
import androidx.compose.ui.input.pointer.awaitPointerEvent
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.webrtc.EglBase
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoSink

// ── Cores fiéis ao StreamRoom.tsx do web ──────────────────────────────
private val LiveRed = Color(0xFFFF3B56)
private val PkPink = Color(0xFFFF2D85)
private val PkBlue = Color(0xFF38BDF8)
private val GoldLive = Color(0xFFE1BA72)
private val MutedTxt = Color(0xFF8B8B9E)
private val GlassPill = Color(0x991A1D1F)   // bg-black/60 aprox
private val GlassBtn = Color(0x73000000)    // bg-black/45
private val GiftPink = Color(0xFFE85D68)
private val RouletteAmber = Color(0xFFFBBF24)
private val screenGson = Gson()

/** Converte payload do socket 'live_message' para ChatMessage. */
private fun parseLiveMessage(json: JSONObject): ChatMessage? {
    val text = json.optString("message").ifBlank { json.optString("text") }
    if (text.isBlank() && json.optString("type") != "gift") return null
    val uo = json.optJSONObject("user")
    return ChatMessage(
        id = json.optString("_id").ifBlank { json.optString("id") }
            .ifBlank { "msg_${System.currentTimeMillis()}_${(0..9999).random()}" },
        type = json.optString("type", "chat"),
        user = json.optString("userName").ifBlank {
            json.optString("username").ifBlank { uo?.optString("name") ?: "Usuário" }
        },
        userId = json.optString("userId").ifBlank { json.optString("senderId") },
        message = text,
        avatar = json.optString("avatarUrl").ifBlank { json.optString("avatar")
            .ifBlank { uo?.optString("avatar") } },
        avatarUrl = json.optString("avatarUrl").ifBlank { uo?.optString("avatarUrl") },
        level = json.optInt("level", uo?.optInt("level", 1) ?: 1),
        timestamp = json.optLong("timestamp", System.currentTimeMillis()),
        isCaption = json.optBoolean("isCaption", false).takeIf { it },
        captionLang = json.optString("captionLang", "").ifBlank { null },
        isInterim = json.optBoolean("isInterim", false).takeIf { it },
        isGift = json.optBoolean("isGift", json.optString("type") == "gift").takeIf { it },
        isRoulette = json.optBoolean("isRoulette", false).takeIf { it },
        gender = json.optString("gender").ifBlank { uo?.optString("gender") },
        age = json.optInt("age", uo?.optInt("age", 0) ?: 0).takeIf { it > 0 },
        isModerator = json.optBoolean("isModerator", uo?.optBoolean("isModerator", false) ?: false)
            .takeIf { it },
        username = json.optString("username").ifBlank { uo?.optString("username") },
        activeBubbleId = json.optString("activeBubbleId").ifBlank { null },
        activeFrameId = json.optString("activeFrameId").ifBlank { null },
        giftName = json.optString("giftName").ifBlank { null },
        giftIcon = json.optString("giftIcon").ifBlank { null },
        quantity = json.optInt("quantity", 1).takeIf { it > 0 },
    )
}

/**
 * Sala da live — réplica fiel do StreamRoom.tsx do web:
 * vídeo WHEP em tela cheia, header em pill de vidro (avatar+nome+stats),
 * badges AO VIVO/Privada, chat estilo TikTok com balões, barra "Diga oi..."
 * com ações (curtir, presente, privado, roleta, ferramentas do host),
 * banner PK, bloqueio de sala privada, mosaico 18+, presentes fixados.
 */
@Composable
fun StreamRoomScreen(
    streamId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    val listState = rememberLazyListState()

    // ── Dados da sala ──────────────────────────────────────────────
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var chatInput by remember { mutableStateOf("") }
    var chatOpen by remember { mutableStateOf(false) }
    // Web: swipe horizontal esconde/mostra a UI; teclado aberto força visível
    var isUiVisible by remember { mutableStateOf(true) }
    val showUi = isUiVisible || chatOpen
    var streamInfo by remember { mutableStateOf<Streamer?>(null) }
    var streamRaw by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var hostUser by remember { mutableStateOf<User?>(null) }
    var playError by remember { mutableStateOf<String?>(null) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var streamEnded by remember { mutableStateOf(false) }

    // ── Estado social ──────────────────────────────────────────────
    var likes by remember { mutableStateOf(0) }
    var coins by remember { mutableStateOf(0) }
    var isLiked by remember { mutableStateOf(false) }
    var isFollowed by remember { mutableStateOf(false) }
    var viewers by remember { mutableIntStateOf(0) }
    var viewerQuality by remember { mutableStateOf("auto") }
    var qualityOpen by remember { mutableStateOf(false) }

    // ── Sala privada / bloqueios ───────────────────────────────────
    var isLocked by remember { mutableStateOf(false) }
    var canPreviewOnly by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf(0) }
    var isPaying by remember { mutableStateOf(false) }
    var ageVerified by remember { mutableStateOf(user?.ageVerified == true) }
    var ageGateOpen by remember { mutableStateOf(false) }

    // ── PK ─────────────────────────────────────────────────────────
    var pkBanner by remember { mutableStateOf<Map<String, Any?>?>(null) }

    // ── Presentes / eventos ────────────────────────────────────────
    var showGiftModal by remember { mutableStateOf(false) }
    var gifts by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var userDiamonds by remember { mutableIntStateOf(user?.diamonds ?: 0) }
    var giftEvents by remember { mutableStateOf<List<GiftEvent>>(emptyList()) }
    var pinnedGifts by remember { mutableStateOf<List<Pair<Map<String, Any?>, String>>>(emptyList()) }
    var floatingHearts by remember { mutableStateOf<List<Int>>(emptyList()) }
    var heartSeq by remember { mutableIntStateOf(0) }

    // ── Modais ─────────────────────────────────────────────────────
    var showTools by remember { mutableStateOf(false) }
    var showRoulette by remember { mutableStateOf(false) }
    var showBeauty by remember { mutableStateOf(false) }
    var showOnlineUsers by remember { mutableStateOf(false) }
    var showRanking by remember { mutableStateOf(false) }
    var showEndConfirm by remember { mutableStateOf(false) }
    var showResolution by remember { mutableStateOf(false) }
    var inviteMode by remember { mutableStateOf<InviteMode?>(null) }
    var pkInvite by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var userActionUser by remember { mutableStateOf<User?>(null) }
    var toast by remember { mutableStateOf<ToastData?>(null) }
    var unreadChat by remember { mutableIntStateOf(0) }
    var hostNotice by remember { mutableStateOf<String?>(null) }

    val isBroadcaster = streamInfo?.hostId == user?.id ||
        (streamInfo?.hostId == null && streamInfo?.id == user?.id)
    val isSelfStreamer = hostUser?.id == user?.id || streamInfo?.hostId == user?.id

    // ── Player WebRTC ──────────────────────────────────────────────
    val renderer = remember { SurfaceViewRenderer(context) }
    val eglBase = remember { EglBase.create() }
    val player = remember { WhepPlayer(context) }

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

    fun showToast(msg: String, type: ToastType = ToastType.INFO) {
        toast = ToastData(msg, type)
    }

    // ── Chat helpers ───────────────────────────────────────────────
    fun appendChat(msg: ChatMessage) {
        messages = (messages + msg).takeLast(100)
        // Entrada de outros não rola para quem está lendo histórico
        if (msg.type == "entry" && !isBroadcaster && msg.userId != user?.id) return
        val nearBottom = listState.layoutInfo.visibleItemsInfo
            .lastOrNull()?.index == messages.size - 2
        if (nearBottom || msg.userId == user?.id || msg.type == "entry") {
            scope.launch { listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0)) }
        } else {
            unreadChat += 1
        }
    }

    fun sendMessage() {
        val text = chatInput.trim()
        if (text.isEmpty() || user?.id.isNullOrEmpty()) return
        SocketManager.sendChat(streamId, user!!.id, user!!.name, text, user!!.avatarUrl ?: "")
        chatInput = ""
    }

    fun handleLike() {
        val nowLiked = !isLiked
        isLiked = nowLiked
        likes = (likes + if (nowLiked) 1 else -1).coerceAtLeast(0)
        heartSeq += 1
        floatingHearts = floatingHearts + heartSeq
        scope.launch {
            try {
                if (nowLiked) ApiClient.api.likeStream(streamId, emptyMap<String, Any>())
                else ApiClient.api.unlikeStream(streamId)
            } catch (_: Exception) {}
        }
    }

    fun handleFollow() {
        val hid = streamInfo?.hostId ?: hostUser?.id ?: return
        scope.launch {
            try {
                ApiClient.api.toggleFollow(hid)
                isFollowed = !isFollowed
            } catch (_: Exception) {}
        }
    }

    fun handlePayEntry() {
        isPaying = true
        scope.launch {
            try {
                val res = ApiClient.api.payEntryFee(
                    mapOf("streamId" to streamId, "liveId" to streamId)
                )
                if (res["success"] as? Boolean == true) {
                    isLocked = false
                    canPreviewOnly = false
                    showToast("Pagamento confirmado! Aproveite a live.", ToastType.SUCCESS)
                    (res["remainingDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                } else {
                    showToast(res["message"]?.toString() ?: "Erro no pagamento", ToastType.ERROR)
                }
            } catch (_: Exception) {
                showToast("Erro no pagamento", ToastType.ERROR)
            } finally {
                isPaying = false
            }
        }
    }

    fun handleSendGift(gift: Map<String, Any?>, qty: Int) {
        scope.launch {
            try {
                val gid = (gift["_id"] ?: gift["id"])?.toString() ?: return@launch
                ApiClient.api.sendStreamGift(
                    streamId,
                    mapOf(
                        "giftId" to gid,
                        "quantity" to qty,
                        "senderId" to (user?.id ?: ""),
                    )
                )
                showToast("Presente enviado!", ToastType.SUCCESS)
            } catch (e: Exception) {
                showToast("Falha ao enviar presente", ToastType.ERROR)
            }
        }
    }

    fun handleTogglePrivacy() {
        val s = streamInfo ?: return
        val newPrivate = !(s.isPrivate == true)
        scope.launch {
            try {
                ApiClient.api.saveStream(streamId, mapOf("isPrivate" to newPrivate))
                streamInfo = s.copy(isPrivate = newPrivate)
            } catch (_: Exception) {}
        }
    }

    // ── Carrega sala + conecta socket + player ─────────────────────
    LaunchedEffect(streamId) {
        // Dados da transmissão
        try {
            val res = ApiClient.api.getStream(streamId)
            streamRaw = res
            streamInfo = screenGson.fromJson(
                screenGson.toJson(res), Streamer::class.java
            )
            likes = (res["likes"] as? Number)?.toInt()
                ?: (res["likeCount"] as? Number)?.toInt()
                ?: streamInfo?.likeCount ?: 0
            coins = (res["coins"] as? Number)?.toInt()
                ?: (res["session"] as? Map<*, *>)?.get("coins")?.let { (it as? Number)?.toInt() } ?: 0
            viewers = (res["viewers"] as? Number)?.toInt()
                ?: (res["viewerCount"] as? Number)?.toInt()
                ?: streamInfo?.viewers ?: streamInfo?.viewerCount ?: 0
            entryFee = streamInfo?.entryFee ?: 0
            isFollowed = res["isFollowing"] as? Boolean == true
        } catch (_: Exception) {}

        // Perfil do host (avatar c/ moldura, nível, badges)
        streamInfo?.hostId?.let { hid ->
            try {
                val hu = ApiClient.api.getUser(hid)
                hostUser = screenGson.fromJson(
                    screenGson.toJson(hu), User::class.java
                )
                isFollowed = hu["isFollowing"] as? Boolean == true
            } catch (_: Exception) {}
        }

        // Histórico de mensagens
        try {
            messages = ApiClient.api.getStreamMessages(streamId).takeLast(50)
        } catch (_: Exception) {}

        // Acesso / sala privada
        try {
            val access = ApiClient.api.checkAccess(streamId, user?.id ?: "")
            if (access["locked"] as? Boolean == true || access["isPrivate"] as? Boolean == true) {
                isLocked = true
                canPreviewOnly = isBroadcaster
                entryFee = (access["fee"] as? Number)?.toInt()
                    ?: (access["entryFee"] as? Number)?.toInt()
                    ?: streamInfo?.entryFee ?: 0
            }
        } catch (_: Exception) {}

        // PK ativo
        try {
            val pk = ApiClient.api.getActivePk(streamId)
            val data = pk["data"] as? Map<String, Any?> ?: pk
            if (data["active"] as? Boolean == true || data["battle"] != null) {
                pkBanner = data
            }
        } catch (_: Exception) {}

        // Presentes
        try {
            gifts = ApiClient.api.getGifts()
        } catch (_: Exception) {}

        // Aviso do host
        try {
            val hn = ApiClient.api.getHostNotice(streamId)
            (hn["notice"] ?: hn["message"] ?: hn["text"])?.toString()
                ?.takeIf { it.isNotBlank() }?.let { hostNotice = it }
        } catch (_: Exception) {}

        // Socket
        val sock = SocketManager.connect(TokenStore.token, user?.id)
        sock.on("connect", Emitter.Listener {
            SocketManager.joinStream(streamId, user?.id ?: "", user?.name ?: "")
        })

        val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
        fun on(ev: String, l: Emitter.Listener) {
            listeners += ev to l
            SocketManager.on(ev, l)
        }

        on("live_message", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val msg = parseLiveMessage(json)
                if (msg != null) appendChat(msg)
            }
        })
        on("user_joined_stream", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val juid = json.optString("userId").ifBlank { json.optString("id") }
                if (juid.isNotBlank() && juid != user?.id) viewers = viewers + 1
                // Entrada: host vê todas; espectador só a própria (estilo Bigo/TikTok)
                if (isBroadcaster || juid == user?.id) {
                    val entry = ChatMessage(
                        id = "entry_${juid}_${System.currentTimeMillis()}",
                        type = "entry",
                        user = json.optString("userName").ifBlank { json.optString("name", "Alguém") },
                        userId = juid,
                        avatar = json.optString("avatarUrl").ifBlank { null },
                        level = json.optInt("level", 1),
                        timestamp = System.currentTimeMillis(),
                    )
                    appendChat(entry)
                }
            }
        })
        on("user_left_stream", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { viewers = (viewers - 1).coerceAtLeast(0) }
        })
        on("live_caption", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val text = json.optString("text")
                if (text.isNotBlank()) {
                    appendChat(ChatMessage(
                        id = "cap_${json.optString("userId")}_${System.currentTimeMillis()}",
                        type = "chat",
                        user = json.optString("userName", "Legenda"),
                        userId = json.optString("userId"),
                        message = text,
                        isCaption = true,
                        captionLang = json.optString("lang", "pt"),
                    ))
                }
            }
        })
        on("stream_ended", Emitter.Listener {
            scope.launch { streamEnded = true }
        })
        on("stream_liked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                json?.optInt("likes", -1)?.takeIf { it >= 0 }?.let { likes = it }
                    ?: run { likes += 1 }
            }
        })
        on("live_gift_received", Emitter.Listener { args ->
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
        on("diamonds_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("diamonds", -1).takeIf { it >= 0 }?.let { userDiamonds = it }
            }
        })
        on("host_notice", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val t = json.optString("text").ifBlank { json.optString("notice") }
                if (t.isNotBlank()) hostNotice = t
            }
        })
        on("pk_battle_start", Emitter.Listener { args ->
            scope.launch {
                try {
                    val pk = ApiClient.api.getActivePk(streamId)
                    val data = pk["data"] as? Map<String, Any?> ?: pk
                    pkBanner = data
                } catch (_: Exception) {}
            }
        })
        on("pk_battle_end", Emitter.Listener { scope.launch { pkBanner = null } })
        on("pk_ended", Emitter.Listener { scope.launch { pkBanner = null } })
        on("private_chat_unread", Emitter.Listener {
            scope.launch { unreadChat += 1 }
        })

        // Player
        player.setCallbacks(
            scope = scope,
            videoSink = renderer,
            onRemoteStream = {},
            onFailed = { err -> playError = err; isVideoPlaying = false },
        )
        player.play(Env.whepPlayUrl(streamId))

        // Mantém a sala aberta; cleanup ao sair da composição
        try {
            kotlinx.coroutines.delay(Long.MAX_VALUE)
        } finally {
            listeners.forEach { (ev, l) -> SocketManager.off(ev, l) }
            SocketManager.leaveStream(streamId, user?.id ?: "")
            player.release()
        }
    }

    // Player sinaliza quando o vídeo começa (callback interno do WhepPlayer
    // dispara onRemoteStream; usamos um observer simples no renderer)
    LaunchedEffect(Unit) {
        // Polling leve: quando o renderer tem vídeo, marca playing
        repeat(120) {
            delay(1000)
            // SurfaceViewRenderer não expõe estado; consideramos playing
            // após o primeiro segundo sem erro (comportamento equivalente
            // ao onPlaying do <video> do web).
            if (!isVideoPlaying && playError == null) isVideoPlaying = true
        }
    }

    // ── UI ─────────────────────────────────────────────────────────
    Box(Modifier.fillMaxSize().background(Color.Black)) {

        // 1. Vídeo (fundo) — swipe horizontal oculta/mostra a UI (web: handleGestureMove)
        Box(
            Modifier.fillMaxSize()
                .clickable {
                    if (chatOpen) { chatOpen = false; chatInput = "" }
                    if (showBeauty) showBeauty = false
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val downX = down.position.x
                        val downY = down.position.y
                        var toggled = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: break
                            val dx = change.position.x - downX
                            val dy = change.position.y - downY
                            if (!toggled && kotlin.math.abs(dx) > 120f &&
                                kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.5f) {
                                toggled = true
                                if (!chatOpen) isUiVisible = !isUiVisible
                                change.consume()
                            }
                            if (!change.pressed) break
                        }
                    }
                },
        ) {
            AndroidView(factory = { renderer }, modifier = Modifier.fillMaxSize())

            // Loading enquanto o vídeo não toca
            if (!isBroadcaster && !isVideoPlaying && !streamEnded) {
                Column(
                    Modifier.fillMaxSize().background(Color.Black),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFBD00FF), strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Carregando live...", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }

            // Gradiente escuro inferior (só com UI visível)
            Box(
                Modifier.fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.7f),
                        )
                    )
            )

            // Live encerrada
            if (streamEnded) {
                Column(
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("ℹ️", fontSize = 26.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Live encerrada", color = Color.White,
                        fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("O chat continua disponível", color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp)
                }
            }
        }

        // 2. Banner PK
        pkBanner?.let { pk ->
            if (!isBroadcaster) {
                Row(
                    Modifier.align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .fillMaxWidth(0.92f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Lado A
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(PkPink.copy(alpha = 0.3f))
                                .border(1.dp, PkPink.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text("A", color = PkPink, fontSize = 10.sp, fontWeight = FontWeight.Black) }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            (pk["nameA"] ?: "A").toString(), color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // VS + placar
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("VS", color = PkPink, fontSize = 9.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.clip(RoundedCornerShape(4.dp))
                                .background(PkPink.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 1.dp))
                        Text(
                            "${(pk["scoreA"] as? Number)?.toInt() ?: 0} : ${(pk["scoreB"] as? Number)?.toInt() ?: 0}",
                            color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black,
                        )
                        val tl = (pk["timeLeft"] as? Number)?.toInt() ?: 0
                        if (tl > 0) {
                            Text(
                                "%02d:%02d".format(tl / 60, tl % 60),
                                color = if (tl <= 30) Color(0xFFF87171) else Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    // Lado B
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End) {
                        Text(
                            (pk["nameB"] ?: "B").toString(), color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(PkBlue.copy(alpha = 0.3f))
                                .border(1.dp, PkBlue.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text("B", color = PkBlue, fontSize = 10.sp, fontWeight = FontWeight.Black) }
                    }
                }
            }
        }

        // 3. Sala privada — bloqueio total ou barra de prévia (host)
        if (isLocked && !canPreviewOnly) {
            Column(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape)
                        .background(Brush.linearGradient(
                            listOf(Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f))
                        ))
                        .border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Lock, null, tint = GoldLive, modifier = Modifier.size(48.dp)) }
                Spacer(Modifier.height(24.dp))
                Text("Sala Privada", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Esta live é privada. Pague a taxa de entrada para assistir.",
                    color = MutedTxt, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp),
                )
                Spacer(Modifier.height(24.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 32.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("💎", fontSize = 28.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("${entryFee}", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(8.dp))
                    Text("taxa de entrada", color = MutedTxt, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { handlePayEntry() },
                    enabled = !isPaying,
                    modifier = Modifier.padding(horizontal = 32.dp).fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                    ),
                ) {
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(
                                listOf(Color(0xFF9747FF), Color(0xFFBD00FF))
                            )),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (isPaying) "Pagando..." else "💎 Pagar e assistir",
                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
                user?.let {
                    Spacer(Modifier.height(16.dp))
                    Text("Seu saldo: ${it.diamonds}💎", color = MutedTxt, fontSize = 12.sp)
                }
            }
        }
        if (isLocked && canPreviewOnly) {
            // Host em prévia: barra inferior com taxa (vídeo continua visível)
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape)
                        .background(Brush.linearGradient(
                            listOf(Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f))
                        ))
                        .border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Lock, null, tint = GoldLive, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Prévia da sala privada", color = Color.White,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Pague ${entryFee}💎 para entrar", color = MutedTxt, fontSize = 12.sp)
                }
                Button(
                    onClick = { handlePayEntry() },
                    enabled = !isPaying,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Box(
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(
                                listOf(Color(0xFF9747FF), Color(0xFFBD00FF))
                            ))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Text(if (isPaying) "..." else "💎 Entrar",
                            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Mosaico 18+ (espectador sem verificação)
        if (!isBroadcaster && !ageVerified && !(isLocked && !canPreviewOnly) && !streamEnded) {
            Column(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { ageGateOpen = true },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.size(80.dp).clip(CircleShape)
                        .background(Brush.linearGradient(
                            listOf(Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f))
                        ))
                        .border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Lock, null, tint = GoldLive, modifier = Modifier.size(40.dp)) }
                Spacer(Modifier.height(16.dp))
                Text("Verificação 18+", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Esta live contém conteúdo para adultos. Verifique sua idade para assistir.",
                    color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp),
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(
                            listOf(Color(0xFF9747FF), Color(0xFFBD00FF))
                        ))
                        .padding(horizontal = 32.dp, vertical = 14.dp),
                ) {
                    Text("Verificar para assistir", color = Color.White,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Sair da live",
                    color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                    modifier = Modifier.clickable { onBack() },
                )
            }
        }

        // 5. Gate de verificação etária
        if (ageGateOpen) {
            AgeVerifyDialog(
                onVerified = {
                    ageVerified = true
                    ageGateOpen = false
                    scope.launch {
                        try {
                            user?.id?.let {
                                ApiClient.api.updateUser(it, mapOf(
                                    "ageVerified" to true,
                                    "ageVerificationStatus" to "approved",
                                ))
                            }
                        } catch (_: Exception) {}
                    }
                },
                onExit = { ageGateOpen = false; onBack() },
            )
        }

        // 6. Animação de presente
        giftEvents.lastOrNull()?.let { g ->
            Box(Modifier.align(Alignment.Center)) {
                GiftAnimationOverlay(
                    gift = g,
                    onFinished = { giftEvents = giftEvents.dropLast(1) },
                )
            }
        }

        // 7. Header — pill de vidro com info do host + controles
        Column(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Linha 1: pill do host + botões direita
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                // Pill de vidro — avatar+nome+stats+seguir
                Row(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(GlassPill)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Avatar com moldura + anel vermelho
                    Box {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape)
                                .border(2.dp, LiveRed, CircleShape)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(Color.Black),
                        ) {
                            UserAvatarUrl(
                                hostUser?.avatarUrl ?: hostUser?.avatar ?: streamInfo?.avatar ?: streamInfo?.avatarUrl,
                                hostUser?.name ?: streamInfo?.name,
                                size = 36.dp,
                            )
                        }
                        hostUser?.activeFrameId?.let { fid ->
                            AvatarFrameArt(fid, modifier = Modifier.size(48.dp), size = null)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f, fill = false)) {
                        // Nome + verified + cadeado + qualidade
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                hostUser?.name ?: streamInfo?.name ?: "Host",
                                color = Color.White, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp),
                            )
                            if (hostUser?.isVerified == true || hostUser?.isVIP == true) {
                                Spacer(Modifier.width(4.dp))
                                VerifiedBadge()
                            }
                            if (streamInfo?.isPrivate == true) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.Lock, null, tint = GoldLive,
                                    modifier = Modifier.size(12.dp))
                            }
                        }
                        // viewers + nível
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                "${viewers.coerceAtLeast(1)} assistindo",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp, fontWeight = FontWeight.Medium,
                            )
                            Text("  ·  ", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                            Text(
                                "Nível ${hostUser?.level ?: streamInfo?.level ?: 1}",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp, fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    // Botão seguir (esconder pro próprio host)
                    if (!isSelfStreamer && !isBroadcaster) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(Brush.linearGradient(
                                    listOf(Color(0xFFBD00FF), Color(0xFFE7006E))
                                ))
                                .clickable { handleFollow() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Add, "Seguir", tint = Color.White,
                                modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))

                // Direita: sino + qualidade + fechar
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Sino de viewers online
                        Box(
                            Modifier.height(40.dp).clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .clickable { showOnlineUsers = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, null,
                                    tint = Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("$viewers", color = Color.Black,
                                    fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        // Seletor de qualidade (só espectador)
                        if (!isBroadcaster) {
                            Box {
                                IconButton(
                                    onClick = { qualityOpen = !qualityOpen },
                                    modifier = Modifier.size(40.dp)
                                        .clip(CircleShape).background(GlassBtn),
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Image, null,
                                            tint = Color.White, modifier = Modifier.size(18.dp))
                                        Text(
                                            if (viewerQuality == "auto") "Auto" else viewerQuality,
                                            color = Color.White, fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                if (qualityOpen) {
                                    Column(
                                        Modifier.align(Alignment.TopEnd).padding(top = 44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xF214121F))
                                            .border(1.dp, Color.White.copy(alpha = 0.1f),
                                                RoundedCornerShape(12.dp))
                                            .padding(vertical = 6.dp),
                                    ) {
                                        listOf("auto" to "Auto", "480p" to "480p — HD",
                                            "360p" to "360p", "240p" to "240p").forEach { (q, label) ->
                                            Text(
                                                label,
                                                color = if (viewerQuality == q) Color(0xFF26E3FF) else Color(0xFFD4D4D8),
                                                fontSize = 12.sp, fontWeight = FontWeight.Medium,
                                                modifier = Modifier.fillMaxWidth()
                                                    .clickable {
                                                        viewerQuality = q
                                                        qualityOpen = false
                                                    }
                                                    .background(
                                                        if (viewerQuality == q) Color.White.copy(alpha = 0.06f)
                                                        else Color.Transparent
                                                    )
                                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        // Fechar / encerrar
                        IconButton(
                            onClick = { if (isBroadcaster) showEndConfirm = true else onBack() },
                            modifier = Modifier.size(40.dp)
                                .clip(CircleShape).background(GlassBtn),
                        ) {
                            Icon(Icons.Default.Close, "Fechar", tint = Color.White,
                                modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Linha 2: badges AO VIVO + Privada/Pública
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(LiveRed)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(10.dp).clip(CircleShape).background(Color.White),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("AO VIVO", color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                if (isBroadcaster) {
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .clickable { handleTogglePrivacy() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (streamInfo?.isPrivate == true) {
                            Icon(Icons.Default.Lock, null, tint = GoldLive,
                                modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (streamInfo?.isPrivate == true) "Privada" else "Pública",
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                } else {
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (streamInfo?.isPrivate == true) {
                            Icon(Icons.Default.Lock, null, tint = GoldLive,
                                modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (streamInfo?.isPrivate == true) "Privada" else "Pública",
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            // Linha 3: stats (G coins + likes) e @username
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // G coins → ranking
                    Row(
                        Modifier.clickable { showRanking = true },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(12.dp).clip(CircleShape)
                                .background(Color(0xFFFBBF24)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("G", color = Color.Black, fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("$coins", color = Color.White, fontSize = 12.sp,
                            fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.width(16.dp))
                    // Coração / likes
                    Row(
                        Modifier.clickable { handleLike() },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Favorite, "Curtir",
                            tint = if (isLiked) Color(0xFFFB7185) else Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (likes >= 1000) "%.1fK".format(likes / 1000.0) else "$likes",
                            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "@${streamInfo?.name ?: hostUser?.name ?: ""}",
                    color = Color(0xFF9CA3AF), fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }

        // 8. Chat — gradiente + mensagens + botão "novas mensagens"
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 8.dp),
        ) {
            // Mensagens (rolável, âncora embaixo)
            Box(Modifier.fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    reverseLayout = false,
                ) {
                    items(messages, key = { it.id }) { msg ->
                        StreamChatItem(
                            msg = msg,
                            isBroadcaster = isBroadcaster,
                            currentUser = user,
                            streamerName = streamInfo?.name ?: "",
                            onUserClick = { uid -> if (uid.isNotBlank()) onOpenProfile(uid) },
                            onModerationClick = { m ->
                                userActionUser = User(
                                    id = m.userId ?: "", name = m.user ?: "",
                                    avatarUrl = m.avatarUrl ?: m.avatar,
                                    level = m.level ?: 1,
                                )
                            },
                        )
                    }
                }
                // Botão "Novas mensagens"
                if (unreadChat > 0) {
                    Row(
                        Modifier.align(Alignment.TopStart).padding(top = 4.dp, start = 4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xE624181F))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .clickable {
                                unreadChat = 0
                                scope.launch {
                                    listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("↓", color = Color(0xFFFBBF24), fontSize = 12.sp,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Novas mensagens${if (unreadChat > 0) " ($unreadChat)" else ""}",
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // 9. Barra de chat — fechada: pill "Diga oi..." + ações
            if (!chatOpen) {
                Row(
                    Modifier.fillMaxWidth().height(64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Pill "Diga oi..."
                    Row(
                        Modifier.weight(1f).height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .clickable { chatOpen = true }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, null,
                            tint = Color(0xFF737373), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Diga oi...", color = Color(0xFF737373),
                            fontSize = 16.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    // Ações: curtir, presente, privado, roleta, ferramentas
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Curtir
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .clickable { handleLike() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Favorite, "Curtir",
                                tint = if (isLiked) Color(0xFFFB7185) else Color(0xFFF87171),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        // Presente
                        Box(
                            Modifier.size(40.dp).clip(RoundedCornerShape(999.dp))
                                .background(GiftPink)
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                                .clickable { showGiftModal = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🎁", fontSize = 20.sp)
                        }
                        // Chat privado
                        Box(
                            Modifier.size(32.dp).clip(CircleShape)
                                .clickable { onOpenChat(hostUser?.id ?: streamInfo?.hostId ?: "") },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.ChatBubbleOutline, "Chat privado",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp))
                            if (unreadChat > 0) {
                                Box(
                                    Modifier.align(Alignment.TopEnd).size(8.dp)
                                        .clip(CircleShape).background(Color(0xFFEF4444))
                                        .border(1.dp, Color.Black, CircleShape),
                                )
                            }
                        }
                        // Roleta
                        Box(
                            Modifier.size(32.dp).clip(RoundedCornerShape(999.dp))
                                .background(RouletteAmber.copy(alpha = 0.2f))
                                .clickable { showRoulette = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            RouletteIcon(Modifier.size(20.dp), Color(0xFFFCD34D))
                        }
                        // Ferramentas (só host)
                        if (isBroadcaster) {
                            Box(
                                Modifier.size(32.dp).clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { showTools = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    repeat(3) {
                                        Box(Modifier.size(4.dp).clip(CircleShape)
                                            .background(Color.White))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Barra aberta: input branco + enviar + fechar
                Row(
                    Modifier.fillMaxWidth().height(56.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(300) },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF171717), fontSize = 20.sp,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box {
                                if (chatInput.isEmpty()) {
                                    Text("Diga oi...", color = Color(0xFF737373),
                                        fontSize = 20.sp)
                                }
                                inner()
                            }
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    // Enviar
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(
                                if (chatInput.isNotBlank()) Color(0xFFF43F5E)
                                else Color(0xFFE5E5E5)
                            )
                            .clickable(enabled = chatInput.isNotBlank()) { sendMessage() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Enviar",
                            tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    // Fechar teclado
                    Box(
                        Modifier.size(32.dp).clip(CircleShape)
                            .clickable { chatOpen = false; chatInput = "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Close, "Fechar", tint = Color(0xFF737373),
                            modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 10. Presentes fixados — canto inferior direito
        if (pinnedGifts.isNotEmpty() && !chatOpen) {
            Column(
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 180.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pinnedGifts.take(5).forEach { (gift, label) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    label.ifBlank { (gift["name"] ?: "Presente").toString() },
                                    color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 90.dp),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    (gift["icon"] ?: gift["emoji"] ?: "🎁").toString(),
                                    fontSize = 36.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier.size(24.dp).clip(CircleShape)
                                .background(Color(0xFFFC10B8)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("♥", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 11. Corações flutuantes
        Box(
            Modifier.align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 140.dp)
                .size(0.dp),
        ) {
            floatingHearts.forEach { id ->
                FloatingHeart(key = id, onDone = { floatingHearts = floatingHearts - id })
            }
        }

        // 12. Aviso do host
        hostNotice?.let { notice ->
            HostNoticePlaque(
                text = notice,
                onDismiss = { hostNotice = null },
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 140.dp),
            )
        }

        // Toast
        ToastHost(toast, modifier = Modifier.align(Alignment.TopCenter).padding(top = 180.dp))

        // ═══ Modais ════════════════════════════════════════════════
        OnlineUsersModal(
            visible = showOnlineUsers,
            onClose = { showOnlineUsers = false },
            streamId = streamId,
            isHost = isBroadcaster,
        )

        LiveToolsModal(
            visible = showTools,
            onClose = { showTools = false },
            isHost = isBroadcaster,
            onRoulette = { showRoulette = true },
            onCoHost = { inviteMode = InviteMode.COHOST },
            onBattle = { inviteMode = InviteMode.BATTLE },
            onCall = { inviteMode = InviteMode.CALL },
            onBeauty = { showBeauty = true },
            onGiftAdmin = { showGiftModal = true },
            onEndStream = { showEndConfirm = true },
            onCamera = {},
            onMic = {},
            onTranslation = {},
        )

        BeautyEffectsPanel(
            visible = showBeauty,
            onClose = { showBeauty = false },
            onApplyBeauty = { key, value ->
                scope.launch {
                    try {
                        user?.id?.let {
                            ApiClient.api.updateBeautySettings(it, mapOf(key to value))
                        }
                    } catch (_: Exception) {}
                }
            },
        )

        RouletteModal(
            visible = showRoulette,
            onClose = { showRoulette = false },
            ownerId = streamInfo?.hostId ?: streamInfo?.id ?: "",
            streamId = streamId,
            canEdit = isBroadcaster,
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

        GiftModal(
            visible = showGiftModal,
            onClose = { showGiftModal = false },
            gifts = gifts,
            userDiamonds = userDiamonds,
            onSendGift = { g, qty -> handleSendGift(g, qty) },
        )

        ContributionRankingModal(
            visible = showRanking,
            onClose = { showRanking = false },
            streamId = streamId,
        )

        ResolutionPanel(
            visible = showResolution,
            currentQuality = viewerQuality,
            onSelect = { q ->
                viewerQuality = q
                showResolution = false
            },
            onClose = { showResolution = false },
        )

        EndStreamConfirmationModal(
            visible = showEndConfirm,
            stats = mapOf(
                "viewers" to viewers,
                "gifts" to giftEvents.size,
            ),
            onConfirm = {
                scope.launch {
                    try { ApiClient.api.endStream(streamId) } catch (_: Exception) {}
                    onBack()
                }
            },
            onCancel = { showEndConfirm = false },
        )

        userActionUser?.let { u ->
            UserActionModal(
                visible = true,
                onClose = { userActionUser = null },
                userName = u.name ?: u.username ?: "usuário",
                onMessage = { onOpenChat(u.id) },
                onViewProfile = { onOpenProfile(u.id) },
                onFollow = { handleFollow() },
                onBlock = {},
                onUnblock = {},
                onReport = {},
            )
        }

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

// ── Item de chat — replica ChatMessage/EntryChatMessage/etc do web ──
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamChatItem(
    msg: ChatMessage,
    isBroadcaster: Boolean,
    currentUser: User?,
    streamerName: String,
    onUserClick: (String) -> Unit,
    onModerationClick: (ChatMessage) -> Unit,
) {
    when {
        // Entrada na sala
        msg.type == "entry" -> {
            // Espectador só vê a própria entrada; host vê todas
            if (!isBroadcaster && msg.userId != currentUser?.id) return
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatarUrl(msg.avatarUrl ?: msg.avatar, msg.user, size = 16.dp)
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            msg.user ?: "Alguém",
                            color = Color(0xFFF59E0B), fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onUserClick(msg.userId ?: "") },
                        )
                        Spacer(Modifier.width(4.dp))
                        LevelPill(msg.level ?: 1)
                        msg.age?.let { AgePill(msg.gender, it) }
                        Spacer(Modifier.width(6.dp))
                        Text("entrou na sala", color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp)
                    }
                }
            }
        }

        // Sistema (roxo para presentes/moedas, âmbar para genérico)
        msg.user == "Sistema" || msg.type == "system" -> {
            val isGift = msg.message?.contains("presente") == true ||
                msg.message?.contains("enviou") == true ||
                msg.message?.contains("moeda") == true
            val bg = if (isGift) Color(0xFF7C3AED).copy(alpha = 0.4f)
                     else Color(0xFFF59E0B).copy(alpha = 0.4f)
            val border = if (isGift) Color(0xFFA855F7).copy(alpha = 0.4f)
                         else Color(0xFFF59E0B).copy(alpha = 0.4f)
            val nameColor = if (isGift) Color(0xFFC084FC) else Color(0xFFFBBF24)
            val textColor = if (isGift) Color(0xFFEDE9FE) else Color(0xFFFEF3C7)
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Row(
                    Modifier.clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text("Sistema:", color = nameColor, fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(4.dp))
                    Text(msg.message ?: msg.text ?: "", color = textColor,
                        fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Legenda ao vivo
        msg.isCaption == true -> {
            Box(Modifier.fillMaxWidth().padding(vertical = 2.dp),
                contentAlignment = Alignment.Center) {
                Text(
                    "${msg.user ?: "Legenda"}: ${msg.message ?: msg.text ?: ""}",
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Mensagem de chat normal — balão estilo web
        else -> {
            val isSelf = currentUser?.id == msg.userId ||
                currentUser?.name == msg.user
            val canModerate = isBroadcaster && !isSelf && msg.user != streamerName
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Avatar 16dp
                UserAvatarUrl(msg.avatarUrl ?: msg.avatar, msg.user, size = 16.dp)
                Spacer(Modifier.width(6.dp))
                // Balão
                Box(
                    Modifier.weight(1f, fill = false)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .clickable { onUserClick(msg.userId ?: "") }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        // Nome dourado
                        Text(
                            "${msg.user ?: "?"}:",
                            color = Color(0xFFF59E0B), fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                if (canModerate) onModerationClick(msg)
                            },
                        )
                        // Badge Adm
                        if (msg.isModerator == true) {
                            Box(
                                Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(Brush.horizontalGradient(
                                        listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))
                                    ))
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            ) {
                                Text("Adm", color = Color.White, fontSize = 8.sp,
                                    fontWeight = FontWeight.Black)
                            }
                        }
                        // Nível
                        LevelPill(msg.level ?: 1)
                        // Idade/gênero
                        msg.age?.let { AgePill(msg.gender, it) }
                        // Mensagem
                        Text(
                            msg.message ?: msg.text ?: "",
                            color = Color.White, fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = if (msg.isInterim == true) FontStyle.Italic
                                       else FontStyle.Normal,
                        )
                    }
                }
            }
        }
    }
}

// ── Sub-componentes de chat ──────────────────────────────────────────
@Composable
private fun LevelPill(level: Int) {
    Box(
        Modifier.clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF64748B))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    ) {
        Text("Lvl. $level", color = Color.White, fontSize = 9.sp,
            fontWeight = FontWeight.Black)
    }
}

@Composable
private fun AgePill(gender: String?, age: Int?) {
    val isMale = gender == "male"
    val displayAge = if (age != null && age > 0) age else 18
    val bg = if (isMale) Color(0xFF2979FF) else Color(0xFFFF4081)
    Box(
        Modifier.clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            "${if (isMale) "♂" else "♀"} $displayAge",
            color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun VerifiedBadge() {
    Canvas(Modifier.size(14.dp)) {
        // Escudo verde simples
        drawCircle(Color(0xFF10B981), radius = size.minDimension / 2)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.3f, size.height * 0.5f)
            lineTo(size.width * 0.45f, size.height * 0.65f)
            lineTo(size.width * 0.7f, size.height * 0.35f)
        }
        drawPath(path, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
    }
}

@Composable
private fun RouletteIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFFFCD34D)) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2
        drawCircle(tint, radius = r * 0.9f, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        drawCircle(tint, radius = r * 0.3f, center = c)
        for (i in 0 until 4) {
            val angle = Math.toRadians(i * 90.0)
            drawLine(
                tint,
                Offset(c.x + kotlin.math.cos(angle).toFloat() * r * 0.3f, c.y + kotlin.math.sin(angle).toFloat() * r * 0.3f),
                Offset(c.x + kotlin.math.cos(angle).toFloat() * r * 0.9f, c.y + kotlin.math.sin(angle).toFloat() * r * 0.9f),
                strokeWidth = 2f,
            )
        }
    }
}

@Composable
private fun FloatingHeart(key: Int, onDone: () -> Unit) {
    val alpha = remember { Animatable(1f) }
    val offsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(key) {
        scope.launch {
            delay(100)
            offsetY.animateTo(-300f, tween(1200))
            alpha.animateTo(0f, tween(400))
            onDone()
        }
    }
    Icon(
        Icons.Default.Favorite, null,
        tint = Color(0xFFFB7185).copy(alpha = alpha.value),
        modifier = Modifier.size(24.dp)
            .graphicsLayer { translationY = offsetY.value },
    )
}

// ── Gate de verificação etária ───────────────────────────────────────
@Composable
private fun AgeVerifyDialog(onVerified: () -> Unit, onExit: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onExit) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1A1D1F))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🔞", fontSize = 40.sp)
            Spacer(Modifier.height(12.dp))
            Text("Verificação etária", color = Color.White,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Para assistir a este conteúdo, confirme que você tem 18 anos ou mais.",
                color = MutedTxt, fontSize = 14.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onVerified,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD00FF)),
            ) {
                Text("Confirmar — tenho 18+", color = Color.White,
                    fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onExit) {
                Text("Sair", color = MutedTxt)
            }
        }
    }
}
