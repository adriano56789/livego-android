package com.livego.app.ui.stream

import com.livego.app.ui.screens.i18n.trRaw

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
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
import com.livego.app.hooks.rememberImeVisible
import com.livego.app.hooks.rememberKeyboardInset
import com.livego.app.core.Env
import com.livego.app.data.*
import com.livego.app.services.LiveKitLiveService
import com.livego.app.services.LiveKitTokenClient
import com.livego.app.services.LiveGoDebug
import com.livego.app.services.LT_LANG
import com.livego.app.services.translateText
import com.livego.app.ui.screens.ContributionRankingModal
import com.livego.app.ui.screens.live.AgeBadge
import com.livego.app.ui.screens.live.EndStreamConfirmationModal
import com.livego.app.ui.screens.live.EntryChatMessage
import com.livego.app.ui.screens.live.MAX_CHAT_TEXT_CHARS
import com.livego.app.ui.screens.live.limitChatText
import com.livego.app.ui.screens.live.GiftModal
import com.livego.app.ui.screens.live.OnlineUserItem
import com.livego.app.ui.screens.live.OnlineUsersModal
import com.livego.app.ui.screens.live.BeautyEffectsPanel
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.ToolIcons
import com.livego.app.ui.components.*
import com.livego.app.ui.modals.*
import com.livego.app.ui.screens.AppShellBridge
import com.livego.app.ui.screens.FloatingPlayerStreamer
import com.livego.app.ui.theme.*
import io.socket.emitter.Emitter
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// ── Cores fiéis ao StreamRoom.tsx  ──────────────────────────────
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

/**
 * Renderer LiveKit que usa o MESMO EglBase da Room (room.initVideoRenderer).
 * Criar um EglBase separado deixava o preview local do host preto, porque a
 * textura da câmera pertence ao contexto EGL da Room e não é compartilhada
 * com um EglBase avulso.
 */
private class LiveKitSurfaceRenderer(context: Context) :
    io.livekit.android.renderer.SurfaceViewRenderer(context) {
    private var initializedRoom: io.livekit.android.room.Room? = null

    fun initialize(room: io.livekit.android.room.Room) {
        if (initializedRoom === room) return
        room.initVideoRenderer(this)
        setScalingType(livekit.org.webrtc.RendererCommon.ScalingType.SCALE_ASPECT_FILL)
        initializedRoom = room
    }
}

/** Observa o primeiro frame de um VideoTrack (sem substituir o renderer). */
private class FirstFrameVideoSink(
    private val onFirstFrame: () -> Unit,
) : livekit.org.webrtc.VideoSink {
    private val first = java.util.concurrent.atomic.AtomicBoolean(false)

    override fun onFrame(frame: livekit.org.webrtc.VideoFrame) {
        if (first.compareAndSet(false, true)) {
            Handler(Looper.getMainLooper()).post { onFirstFrame() }
        }
    }
}

/** Converte payload do socket 'live_message' para ChatMessage. */
internal fun parseLiveMessage(json: JSONObject): ChatMessage? {
    val text = json.optString("message").ifBlank { json.optString("text") }
    if (text.isBlank() && json.optString("type") != "gift") return null
    val uo = json.optJSONObject("user")
    // Backend VPS serializa _id como "[Circular]" — preferir o campo `id`
    // (mesmo usado pelo web). Sem isso, várias mensagens do socket recebem
    // a mesma key e o LazyColumn do chat derruba o app.
    val rawMsgId = json.optString("id").ifBlank { json.optString("_id") }
    val avatar = json.optString("avatarUrl")
        .ifBlank { json.optString("avatar") }
        .ifBlank { uo?.optString("avatarUrl") ?: "" }
        .ifBlank { uo?.optString("avatar") ?: "" }
    return ChatMessage(
        id = rawMsgId.takeIf { it.isNotBlank() && it != "[Circular]" }
            .orEmpty().ifBlank { "msg_${System.currentTimeMillis()}_${(0..9999).random()}" },
        type = json.optString("type", "chat"),
        user = json.optString(trRaw("userName")).ifBlank {
            json.optString("username").ifBlank { uo?.optString("name") ?: trRaw("Usuário") }
        },
        userId = json.optString("userId").ifBlank { json.optString("senderId") },
        message = text,
        avatar = avatar,
        avatarUrl = avatar,
        level = json.optInt("level", uo?.optInt("level", 1) ?: 1),
        timestamp = json.optLong("timestamp", System.currentTimeMillis()),
        isCaption = json.optBoolean("isCaption", false),
        captionLang = json.optString("captionLang", "").ifBlank { "pt" },
        isInterim = json.optBoolean("isInterim", false),
        isGift = json.optBoolean("isGift", json.optString("type") == "gift"),
        isRoulette = json.optBoolean("isRoulette", false),
        gender = json.optString("gender").ifBlank { uo?.optString("gender") ?: "" },
        age = json.optInt("age", uo?.optInt("age", 0) ?: 0),
        isModerator = json.optBoolean("isModerator", uo?.optBoolean("isModerator", false) ?: false),
        username = json.optString("username").ifBlank { uo?.optString("username") ?: "" },
        activeBubbleId = json.optString("activeBubbleId").ifBlank { "" },
        activeFrameId = json.optString("activeFrameId").ifBlank { "" },
        giftName = json.optString("giftName").ifBlank { "" },
        giftIcon = json.optString("giftIcon").ifBlank { "" },
        quantity = json.optInt("quantity", 1),
        violationUserId = json.optString("violationUserId").ifBlank { "" },
        violationUserName = json.optString("violationUserName").ifBlank { "" },
        violationType = json.optString("violationType").ifBlank { "" },
    )
}

/** JSONObject → Map aninhado (para helpers que consomem payloads de socket). */
internal fun jsonToMap(json: JSONObject): Map<String, Any?> {
    fun conv(v: Any?): Any? = when (v) {
        is JSONObject -> jsonToMap(v)
        is JSONArray -> (0 until v.length()).map { conv(v.opt(it)) }
        JSONObject.NULL -> null
        else -> v
    }
    val out = LinkedHashMap<String, Any?>()
    val keys = json.keys()
    while (keys.hasNext()) {
        val k = keys.next().toString()
        out[k] = conv(json.opt(k))
    }
    return out
}

/** Normaliza payload de pk_started/pk_battle para o banner do web:
 *  nomes/avatares dos dois lados, placar scoreA/scoreB e countdown
 *  (durationSeconds + startedAt → endsAt em epoch ms). */
internal fun pkBannerFrom(src: Map<String, Any?>): Map<String, Any?> {
    fun pick(vararg keys: String): Any? =
        keys.firstNotNullOfOrNull { src[it] }
    fun side(prefix: String): Pair<String?, String?> {
        val obj = (src["streamer$prefix"] as? Map<*, *>)
            ?: (src["user$prefix"] as? Map<*, *>)
            ?: (src["side$prefix"] as? Map<*, *>)
        val name = pick(
            "streamer${prefix}Name", "name$prefix", "user${prefix}Name",
            "streamer${prefix}Username",
        )?.toString() ?: obj?.get("name")?.toString()
            ?: obj?.get("username")?.toString()
        val avatar = pick(
            "streamer${prefix}Avatar", "avatar$prefix", "user${prefix}Avatar",
        )?.toString() ?: obj?.get("avatarUrl")?.toString()
            ?: obj?.get("avatar")?.toString()
        return name to avatar
    }
    val (nameA, avatarA) = side("A")
    val (nameB, avatarB) = side("B")
    val scoreA = (pick("scoreA", "pointsA", "aScore") as? Number)?.toInt() ?: 0
    val scoreB = (pick("scoreB", "pointsB", "bScore") as? Number)?.toInt() ?: 0
    val dur = (pick("durationSeconds", "duration") as? Number)?.toInt()
        ?: (((src["battle"] as? Map<*, *>)?.get("durationSeconds")
            ?: (src["battle"] as? Map<*, *>)?.get("duration")) as? Number)?.toInt()
        ?: 0
    val started = pick("startedAt", "startTime", "createTime", "createdAt")
    val startMs = when (started) {
        is Number -> started.toLong()
        is String -> runCatching {
            java.time.Instant.parse(started).toEpochMilli()
        }.getOrElse { started.toLongOrNull() ?: System.currentTimeMillis() }
        else -> System.currentTimeMillis()
    }
    return linkedMapOf(
        "nameA" to nameA, "avatarA" to avatarA,
        "nameB" to nameB, "avatarB" to avatarB,
        "scoreA" to scoreA, "scoreB" to scoreB,
        "endsAt" to (startMs + dur * 1000L).takeIf { dur > 0 },
    )
}

/**
 * Sala da live — réplica fiel do StreamRoom.tsx do web:
 * vídeo LiveKit (SFU) em tela cheia, header em pill de vidro (avatar+nome+stats),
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
    onOpenWallet: () -> Unit = {},
    onOpenVIPCenter: () -> Unit = {},
    initialStreamer: Streamer? = null,
    onHostPublishReady: suspend (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    val listState = rememberLazyListState()
    // Web: isUserScrolledUp — botão "Novas mensagens" aparece ao rolar p/ cima
    val chatScrolledUp by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    // Bounce do botão "Novas mensagens" (web: animate-bounce)
    val chatBounceTransition = rememberInfiniteTransition(label = "chatBounce")
    val chatBounce by chatBounceTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "chatBounceY",
    )
    // Foco automático do input ao abrir a barra (web: inputRef.focus())
    val chatFocusRequester = remember { FocusRequester() }

    // ── Dados da sala ──────────────────────────────────────────────
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var chatInput by remember { mutableStateOf("") }
    var chatOpen by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    // Altura efetiva do teclado: 0 quando o sistema redimensiona a janela
    // (adjustResize) e a altura real do IME quando o aparelho não redimensiona.
    // Antes ficava fixo em 0.dp e, nos aparelhos sem resize, a barra de input
    // ficava escondida atrás do teclado.
    val imePx by rememberKeyboardInset()
    val imeHeight = with(LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (chatOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "streamChatKeyboardOffset",
    )
    // Fecha o chat quando o teclado é recolhido pelo sistema.
    val imeVisible by rememberImeVisible()
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible, chatOpen) {
        if (chatOpen && imeVisible) {
            imeWasVisible = true
        } else if (chatOpen && imeWasVisible && !imeVisible) {
            chatOpen = false
            chatInput = ""
            imeWasVisible = false
        }
        if (!chatOpen) {
            imeWasVisible = false
        }
    }
    // Voltar com o chat aberto fecha só o chat/teclado (não sai da sala).
    androidx.activity.compose.BackHandler(enabled = chatOpen) {
        chatOpen = false
        chatInput = ""
    }
    val focusManager = LocalFocusManager.current
    // Web: swipe horizontal esconde/mostra a UI; teclado aberto força visível
    var isUiVisible by remember { mutableStateOf(true) }
    val showUi = isUiVisible || chatOpen
    var streamInfo by remember(streamId, initialStreamer) { mutableStateOf(initialStreamer) }
    var streamInfoLoaded by remember(streamId, initialStreamer) {
        mutableStateOf(initialStreamer != null)
    }
    var streamRaw by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var hostUser by remember { mutableStateOf<User?>(null) }
    var playError by remember { mutableStateOf<String?>(null) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var viewerRetryDisplay by remember { mutableIntStateOf(0) }
    var streamEnded by remember { mutableStateOf(false) }
    var hostPublishError by remember { mutableStateOf<String?>(null) }
    var hostPublishRetry by remember { mutableIntStateOf(0) }
    var publishAnnounced by remember(streamId) { mutableStateOf(false) }
    val hostPublishReady by rememberUpdatedState(onHostPublishReady)

    // ── Estado social ──────────────────────────────────────────────
    var likes by remember { mutableStateOf(0) }
    var coins by remember { mutableStateOf(0) }
    var isLiked by remember { mutableStateOf(false) }
    var isFollowed by remember { mutableStateOf(false) }
    var viewers by remember { mutableIntStateOf(0) }
    // online_users (web: onlineUsers/onlineCount — fonte do sino + ranked avatars)
    var onlineUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var onlineCount by remember { mutableIntStateOf(0) }
    var viewerQuality by remember { mutableStateOf("auto") }
    var qualityOpen by remember { mutableStateOf(false) }
    // Efeito de entrada (web: joinEffect — só VIP, 1x ao conectar)
    var joinEffect by remember { mutableStateOf<Triple<String, String?, Int>?>(null) }
    var joinEffectShown by remember { mutableStateOf(false) }
    // Convite ao vivo recebido (web: activeLiveInvite — popup aceitar/recusar)
    var liveInvite by remember { mutableStateOf<Map<String, Any?>?>(null) }

    // ── Sala privada / bloqueios ───────────────────────────────────
    var isLocked by remember { mutableStateOf(false) }
    var canPreviewOnly by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf(0) }
    var isPaying by remember { mutableStateOf(false) }
    var ageVerified by remember { mutableStateOf(user?.ageVerified == true) }
    var ageGateOpen by remember { mutableStateOf(false) }

    // ── PK ─────────────────────────────────────────────────────────
    var pkBanner by remember { mutableStateOf<Map<String, Any?>?>(null) }
    // Countdown do banner PK (web: tick a cada segundo até pk_battle_end)
    var pkNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(pkBanner != null) {
        while (pkBanner != null) {
            delay(1000)
            pkNowMs = System.currentTimeMillis()
        }
    }
    // Banner de PK também é transitório: encerra sozinho quando o tempo
    // acaba, mesmo que o evento pk_battle_end não chegue do servidor.
    LaunchedEffect(pkBanner) {
        val pk = pkBanner ?: return@LaunchedEffect
        val endsAt = (pk["endsAt"] as? Number)?.toLong() ?: return@LaunchedEffect
        val waitMs = (endsAt - System.currentTimeMillis()).coerceAtLeast(0L) + 5_000L
        delay(waitMs)
        if (pkBanner === pk) pkBanner = null
    }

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
    // Ranking "Live" — web: rankingData.live (api.getRankingForPeriod('live')).
    var liveRanking by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var showEndConfirm by remember { mutableStateOf(false) }
    var showResolution by remember { mutableStateOf(false) }
    var inviteMode by remember { mutableStateOf<InviteMode?>(null) }
    var pkInvite by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var userActionUser by remember { mutableStateOf<User?>(null) }
    var toast by remember { mutableStateOf<ToastData?>(null) }
    // Avisos/convites da sala são transitórios: aparecem e somem sozinhos.
    // Sem isto o ToastHost ficava para sempre na tela e os popups de convite
    // (live/PK) bloqueavam a sala esperando um clique que nunca vinha.
    LaunchedEffect(toast) {
        if (toast != null) { delay(3_000); toast = null }
    }
    LaunchedEffect(liveInvite) {
        if (liveInvite != null) { delay(8_000); liveInvite = null }
    }
    LaunchedEffect(pkInvite) {
        if (pkInvite != null) { delay(10_000); pkInvite = null }
    }
    // Ao abrir o ranking, busca o ranking ao vivo da API (fonte do modal).
    LaunchedEffect(showRanking) {
        if (!showRanking) return@LaunchedEffect
        try {
            liveRanking = ApiClient.api.getRankingForPeriod("live", user?.id)
        } catch (_: Exception) {
            liveRanking = emptyList()
        }
    }
    var unreadChat by remember { mutableIntStateOf(0) }
    var privateUnread by remember { mutableIntStateOf(0) }
    var chatModalPartnerId by remember { mutableStateOf<String?>(null) }
    var privateChatListOpen by remember { mutableStateOf(false) }
    var privateConversations by remember {
        mutableStateOf<List<com.livego.app.ui.screens.PrivateChatConversation>>(emptyList())
    }
    LaunchedEffect(privateChatListOpen, user?.id) {
        if (!privateChatListOpen) return@LaunchedEffect
        val currentUserId = user?.id?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        try {
            val loaded = ApiClient.api.getUserMessages(currentUserId)
            privateConversations = loaded.mapNotNull { convo ->
                val partner = listOf(convo.friend, convo.partner, convo.otherUser, convo.participant)
                    .firstOrNull { it.id.isNotBlank() && it.id != currentUserId }
                val partnerId = partner?.id?.takeIf { it.isNotBlank() }
                    ?: convo.otherUserId.takeIf { it.isNotBlank() && it != currentUserId }
                    ?: convo.participantId.takeIf { it.isNotBlank() && it != currentUserId }
                    ?: convo.userId.takeIf { it.isNotBlank() && it != currentUserId }
                    ?: return@mapNotNull null
                val rawTime = convo.lastMessageAt ?: convo.updatedAt ?: convo.timestamp
                val formattedTime = formatPrivateConvoTime(rawTime)
                com.livego.app.ui.screens.PrivateChatConversation(
                    id = convo.id.ifBlank { partnerId },
                    friend = com.livego.app.ui.screens.PrivateChatFriend(
                        id = partnerId,
                        name = partner?.name?.ifBlank { trRaw("Usuário") } ?: trRaw("Usuário"),
                        avatarUrl = partner?.let { it.avatarUrl.ifBlank { it.avatar } }.orEmpty(),
                        level = partner?.level ?: 1,
                    ),
                    lastMessage = convo.lastMessage.ifBlank { convo.lastMessageText },
                    timestamp = formattedTime,
                    unreadCount = convo.unreadCount.takeIf { it > 0 } ?: convo.unread,
                )
            }
        } catch (_: Exception) {
            privateConversations = emptyList()
        }
    }
    fun openPrivateChatModal() {
        val currentUserId = user?.id?.trim().orEmpty()
        val targetId = hostUser?.id?.takeIf { it.isNotBlank() }
            ?: streamInfo?.hostId?.takeIf { it.isNotBlank() }
            ?: streamInfo?.id?.takeIf { it.isNotBlank() && !it.startsWith("stream_") }
            ?: ""
        privateUnread = 0
        unreadChat = 0
        if (targetId.isBlank() || (currentUserId.isNotEmpty() && targetId == currentUserId)) {
            privateChatListOpen = true
        } else {
            chatModalPartnerId = targetId
        }
    }
    // Dedup de legendas finais (web: knownMessageIdsRef)
    val seenCaptionKeys = remember { mutableSetOf<String>() }
    var hostNotice by remember { mutableStateOf<String?>(null) }
    // Web: each pulse remonta a plaquinha (HostNoticePlaque key={pulse}).
    var hostNoticePulse by remember { mutableIntStateOf(0) }
    // 🛡️ Moderadores + silenciados (web: moderatorIds/mutedIds persistidos)
    var moderatorIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mutedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    // 🛠️ Estado do painel de ferramentas (web ToolsModal.tsx)
    var isModerationMode by remember { mutableStateOf(false) }
    var micMuted by remember { mutableStateOf(false) }
    var soundMuted by remember { mutableStateOf(false) }
    var autoFollowEnabled by remember { mutableStateOf(false) }
    var autoInviteEnabled by remember { mutableStateOf(false) }
    var hostNoticeText by remember { mutableStateOf("") }
    var hostNoticeActive by remember { mutableStateOf(false) }
    var showTranslationSettings by remember { mutableStateOf(false) }
    // 🌐 Prefs de tradução/legendas (web: useTranslationPrefs) — persistidas
    // em SharedPreferences e sincronizadas com /api/translation-settings.
    var translationPrefs by remember {
        mutableStateOf(com.livego.app.services.TranslationPrefs())
    }
    var rouletteNotify by remember {
        mutableStateOf(
            context.getSharedPreferences("livego_prefs", android.content.Context.MODE_PRIVATE)
                .getBoolean("livego_roulette_notify", true)
        )
    }

    fun isCurrentHost(): Boolean {
        val currentId = user?.id?.trim().orEmpty()
        if (currentId.isEmpty()) return false
        val hostId = streamInfo?.hostId?.trim().orEmpty()
        val identification = user?.identification?.trim().orEmpty()
        if (hostId.isNotEmpty() && (hostId.equals(currentId, ignoreCase = true) ||
                (identification.isNotEmpty() && hostId.equals(identification, ignoreCase = true)))) return true
        // Fallbacks: stream id / rota igual ao usuário logado => é o broadcaster.
        if (streamInfo?.id?.trim()?.equals(currentId, ignoreCase = true) == true) return true
        if (streamInfo?.streamId?.trim()?.equals(currentId, ignoreCase = true) == true) return true
        if (streamId.trim().equals(currentId, ignoreCase = true)) return true
        // Sem hostId conhecido, mas a sala foi aberta por este usuário.
        if (hostId.isEmpty() && initialStreamer?.hostId?.trim()?.equals(currentId, ignoreCase = true) == true) return true
        return false
    }
    val isBroadcaster = isCurrentHost()
    val isSelfStreamer = isBroadcaster || hostUser?.id == user?.id
    // 🛡️ PODE MODERAR: host da sala ou moderador ativo (web: canModerateUsers)
    val canModerateUsers = isBroadcaster || user?.id in moderatorIds

    // 🌐 Carrega prefs de tradução locais + servidor (web: initTranslationSync)
    LaunchedEffect(user?.id) {
        com.livego.app.services.TranslationPrefsStore.init(context)
        com.livego.app.services.TranslationPrefsStore.initTranslationSync(user?.id)
        translationPrefs = com.livego.app.services.TranslationPrefsStore.getTranslationPrefs()
    }

    // 🎙️ Host: STT contínuo → send_live_caption (web: startCaptionRecognition).
    // Só roda para o broadcaster com "Traduzir legendas" ligado; viewers
    // recebem live_caption pelo socket (handle abaixo).
    LaunchedEffect(isBroadcaster, streamEnded, translationPrefs.subtitles, translationPrefs.sourceLang, streamId, user?.id) {
        if (!isBroadcaster || streamEnded || !translationPrefs.subtitles) return@LaunchedEffect
        val uid = user?.id ?: return@LaunchedEffect
        val stop = com.livego.app.services.CaptionService.start(
            context = context,
            lang = translationPrefs.sourceLang,
            streamId = streamId,
            userId = uid,
            handlers = object : com.livego.app.services.CaptionService.Handlers {
                override fun onFinal(text: String) {}
                override fun onError(error: String) {}
            },
        )
        try { awaitCancellation() } finally { stop() }
    }

    // ── Player LiveKit (SFU) ──────────────────────────────────────
    // O host publica câmera/mic no LiveKit; o espectador assiste pela mesma
    // sala. Não existe mais WHEP/WHIP do SRS no caminho de vídeo.
    // EglBase do LiveKit (package próprio do SDK)
    // (renderers usam o EglBase da Room via room.initVideoRenderer)
    // ── LiveKit (SFU) — mídia ao vivo ──────────────────────────────
    // O host publica câmera/mic no LiveKit; o espectador entra na mesma sala.
    // O caminho WHIP/WHEP do SRS foi removido: vídeo é 100% LiveKit.
    var lkRoom by remember { mutableStateOf<io.livekit.android.room.Room?>(null) }
    var lkLiveError by remember { mutableStateOf<String?>(null) }
    var lkLiveConnected by remember { mutableStateOf(false) }
    var lkHostPublishing by remember { mutableStateOf(false) }
    // Preview do host: o próprio vídeo local publicado no LiveKit.
    var lkLocalTrack by remember { mutableStateOf<io.livekit.android.room.track.LocalVideoTrack?>(null) }
    var lkRemoteTrack by remember { mutableStateOf<io.livekit.android.room.track.RemoteVideoTrack?>(null) }
    var viewerConnectKey by remember { mutableIntStateOf(0) }
    // SurfaceView do LiveKit para o vídeo do espectador (package próprio).
    var hostMediaPermissionsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val hostMediaPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hostMediaPermissionsGranted =
            grants[Manifest.permission.CAMERA] == true &&
                grants[Manifest.permission.RECORD_AUDIO] == true
        if (!hostMediaPermissionsGranted) {
            hostPublishError = trRaw("Permita o acesso à câmera e ao microfone para iniciar a transmissão.")
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { com.livego.app.live.LiveForegroundService.stop(context) }
            runCatching { LiveKitLiveService.INSTANCE.leave() }
        }
    }

    // Som da live: o SDK 2.18 não expõe mute por participante remotamente,
    // então o mute segue o flag local (a UI já reflete). O áudio continua
    // no audio session padrão; o mute do botão é tratado na sessão de áudio.
    LaunchedEffect(soundMuted, isBroadcaster) { }

    fun showToast(msg: String, type: ToastType = ToastType.INFO) {
        toast = ToastData(msg, type)
    }

    // Erro de publicação do host vira toast (web: addToast(streamError)) —
    // não cobre o preview da câmera com tela preta. Só mostra 1x por erro.
    LaunchedEffect(hostPublishError) {
        hostPublishError?.let { showToast(it, ToastType.ERROR) }
    }

    fun restartViewerPlayback() {
        // Cancela a tentativa atual e reinicia o fluxo completo (novo token,
        // novo connect/subscribe). O antigo só esperava e nunca reconectava.
        playError = null
        lkLiveError = null
        isVideoPlaying = false
        lkLiveConnected = false
        lkRemoteTrack = null
        lkRoom = null
        runCatching { LiveKitLiveService.INSTANCE.leave() }
        viewerConnectKey++
    }

    // Entra na sala do host pelo LiveKit e mostra o vídeo remoto — é o
    // ÚNICO caminho de vídeo (não existe mais WHIP/WHEP).
    val viewerRoomId = streamInfo?.hostId?.takeIf { it.isNotBlank() }
        ?: streamInfo?.id?.takeIf { it.isNotBlank() && !it.startsWith("stream_") }
        ?: streamId.removePrefix("stream_").ifBlank { streamId }

    LaunchedEffect(streamId, isBroadcaster, user?.id, viewerRoomId, viewerConnectKey) {
        if (isBroadcaster) return@LaunchedEffect
        val uid = user?.id ?: return@LaunchedEffect
        var retries = 0
        while (true) {
            if (streamEnded) return@LaunchedEffect
            lkLiveConnected = false
            isVideoPlaying = false
            lkLiveError = null
            lkRemoteTrack = null
            lkRoom = null
            playError = null

            // Callbacks ANTES de conectar: vídeo/erro que chega durante o
            // connect não pode cair num callback null (tela preta sem erro).
            LiveKitLiveService.INSTANCE.onLocalVideo = null
            LiveKitLiveService.INSTANCE.onRemoteVideo = { remote ->
                lkRemoteTrack = remote
                lkLiveConnected = true
                lkLiveError = null
                LiveGoDebug.log("VIEWER", "track remoto recebido room=$viewerRoomId track=${remote.name}")
            }
            LiveKitLiveService.INSTANCE.onDisconnected = {
                lkLiveConnected = false
                isVideoPlaying = false
                if (lkLiveError == null) lkLiveError = trRaw("Conexão com a transmissão foi perdida.")
                LiveGoDebug.log("VIEWER", "LiveKit desconectado room=$viewerRoomId")
            }
            LiveKitLiveService.INSTANCE.onError = { msg ->
                lkLiveError = msg
                lkLiveConnected = false
                isVideoPlaying = false
                LiveGoDebug.error("VIEWER", "erro LiveKit room=$viewerRoomId: $msg")
            }

            var joined = false
            try {
                val token = LiveKitTokenClient.join(uid, viewerRoomId)
                val room = LiveKitLiveService.INSTANCE.subscribeAsViewer(
                    context = context,
                    url = token.url,
                    token = token.token,
                    roomId = token.roomId,
                )
                lkRoom = room
                joined = true
                LiveGoDebug.log("VIEWER", "conectado room=${token.roomId} url=${token.url}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lkLiveError = e.message ?: "Falha ao entrar no LiveKit."
                android.util.Log.e("StreamRoomLiveKit", "Falha ao entrar na sala", e)
                LiveGoDebug.error("VIEWER", "falha ao entrar na sala room=$viewerRoomId", e)
            }

            if (joined) {
                // Espera o primeiro frame real; só então esconde o loading.
                var waitedMs = 0
                while (waitedMs < 15_000 && !isVideoPlaying && lkLiveError == null && !streamEnded) {
                    delay(200)
                    waitedMs += 200
                }
                if (isVideoPlaying && !streamEnded) {
                    retries = 0
                    while (isVideoPlaying && lkLiveError == null && !streamEnded) {
                        delay(300)
                    }
                }
            }

            if (streamEnded) return@LaunchedEffect
            lkLiveConnected = false
            isVideoPlaying = false
            lkRemoteTrack = null
            runCatching { lkRoom?.disconnect() }
            lkRoom = null
            LiveKitLiveService.INSTANCE.leave()

            if (retries >= 8) {
                playError = lkLiveError ?: trRaw("Transmissão indisponível. Tente novamente.")
                return@LaunchedEffect
            }
            retries++
            viewerRetryDisplay = retries
            LiveGoDebug.log(
                "VIEWER",
                "retry#$retries room=$viewerRoomId motivo=${lkLiveError ?: trRaw("timeout sem primeiro frame")}",
            )
            delay((1500L * retries).coerceAtMost(5000L))
        }
    }

    DisposableEffect(streamId) {
        onDispose {
            LiveKitLiveService.INSTANCE.onRemoteVideo = null
            LiveKitLiveService.INSTANCE.onDisconnected = null
            LiveKitLiveService.INSTANCE.onError = null
            LiveKitLiveService.INSTANCE.onLocalVideo = null
            runCatching { LiveKitLiveService.INSTANCE.leave() }
            lkRoom = null
            runCatching { com.livego.app.live.LiveForegroundService.stop(context) }
        }
    }

    // ── Chat helpers ───────────────────────────────────────────────
    fun appendChat(msg: ChatMessage) {
        messages = (messages + msg).takeLast(100)
        // Entrada de outros não rola para quem está lendo histórico
        if (msg.type == "entry" && !isBroadcaster && msg.userId != user?.id) return
        val nearBottom = listState.layoutInfo.visibleItemsInfo
            .any { it.index == 0 } // reverseLayout: índice 0 = mensagem mais nova (embaixo)
        if (nearBottom || msg.userId == user?.id || msg.type == "entry") {
            scope.launch { listState.animateScrollToItem(0) }
        } else {
            unreadChat += 1
        }
    }

    /** Substitui mensagem com mesmo id (legendas interim atualizam a bolha). */
    fun upsertChat(msg: ChatMessage) {
        messages = messages.filter { it.id != msg.id }
        appendChat(msg)
    }

    fun sendMessage() {
        val text = chatInput.trim().take(MAX_CHAT_TEXT_CHARS)
        if (text.isEmpty() || user?.id.isNullOrEmpty()) return
        val me = user ?: return
        // 🔇 SILÊNCIO PELO HOST (web: mutedIds → toast + não envia)
        if (me.id in mutedIds) {
            showToast(trRaw("Você foi silenciado pelo host"), ToastType.ERROR)
            chatInput = ""
            return
        }
        // Web: append otimista + send_live_message; o eco do próprio userId
        // é ignorado no handler live_message (self-skip por userId).
        appendChat(
            ChatMessage(
                id = "local_${System.currentTimeMillis()}",
                type = "chat",
                user = me.name,
                userId = me.id,
                message = text,
                avatar = me.avatarUrl.ifBlank { me.avatar },
                avatarUrl = me.avatarUrl.ifBlank { me.avatar },
                level = me.level,
                timestamp = System.currentTimeMillis(),
                gender = me.gender,
                age = me.age,
                activeBubbleId = me.activeBubbleId ?: "",
                activeFrameId = me.activeFrameId ?: "",
            )
        )
        SocketManager.sendChat(
            streamId, me.id, me.name, text, me.avatarUrl.ifBlank { me.avatar }
        )
        // Envia o quadro equipado também no evento. O web e outros clientes
        // leem activeFrameId do payload; sem isso ninguém vê o quadro novo.
        SocketManager.emit(
            "send_live_message",
            org.json.JSONObject().apply {
                put("streamId", streamId)
                put("userId", me.id)
                put("userName", me.name)
                put("text", text)
                put("userAvatar", me.avatarUrl.ifBlank { me.avatar })
                put("activeFrameId", me.activeFrameId ?: "")
                put("activeBubbleId", me.activeBubbleId ?: "")
            },
        )
        chatInput = ""
        // Referência chat-keyboard-sandbox: enviar fecha o teclado.
        chatOpen = false
        focusManager.clearFocus()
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

    // 🛡️ Ações de moderação — web: handleKickUser / handleMakeModerator /
    //    handleMuteUser / handleMentionUser (POST /api/interactions/streams/*)
    fun handleKickUser(target: User) {
        // 🔐 PROTEÇÃO DO DONO (web: APP_OWNER_ID — verificação dupla)
        if (target.id in setOf("adriano", "98501723", ":98501723")) {
            showToast(trRaw("Não é possível expulsar o dono"), ToastType.ERROR)
            return
        }
        scope.launch {
            try {
                ApiClient.api.kickUser(
                    streamId,
                    mapOf("userId" to target.id, "kickerId" to (user?.id ?: ""))
                )
                showToast(trRaw("${target.name} foi expulso"), ToastType.INFO)
            } catch (_: Exception) {}
        }
    }

    fun handleMakeModerator(target: User) {
        val isModNow = target.id in moderatorIds
        scope.launch {
            try {
                ApiClient.api.setModerator(
                    streamId,
                    mapOf("userId" to target.id, "hostId" to (user?.id ?: ""))
                )
            } catch (_: Exception) {}
        }
        moderatorIds = if (isModNow) moderatorIds - target.id else moderatorIds + target.id
        showToast(
            if (isModNow) trRaw("${target.name} removido como admin")
            else trRaw("${target.name} agora é admin da sala"),
            if (isModNow) ToastType.INFO else ToastType.SUCCESS,
        )
    }

    fun handleMuteUser(target: User) {
        if (target.id == user?.id) return
        val shouldUnmute = target.id in mutedIds
        mutedIds = if (shouldUnmute) mutedIds - target.id else mutedIds + target.id
        showToast(
            if (shouldUnmute) trRaw("Silêncio de ${target.name} removido")
            else trRaw("${target.name} foi silenciado"),
            ToastType.INFO,
        )
        scope.launch {
            try {
                ApiClient.api.muteUser(
                    streamId,
                    mapOf(
                        "userId" to target.id,
                        "kickerId" to (user?.id ?: ""),
                        "muted" to !shouldUnmute,
                    )
                )
            } catch (_: Exception) {}
        }
    }

    // ── Ferramentas do painel (web ToolsModal handlers) ────────────
    fun handleToggleMic() {
        if (!isBroadcaster) return
        val newMuted = !micMuted
        micMuted = newMuted // otimista (web: updateLiveSession imediato)
        showToast(if (newMuted) trRaw("Microfone desativado.") else trRaw("Microfone ativado."),
            ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.toggleStreamMic(
                    streamId,
                    mapOf("userId" to (user?.id ?: ""), "microphoneEnabled" to !newMuted)
                )
            } catch (_: Exception) {
                micMuted = !newMuted // reverte
                showToast(trRaw("Falha ao alternar o microfone."), ToastType.ERROR)
            }
        }
    }

    fun handleToggleSound() {
        if (!isBroadcaster) {
            // Espectador: mudo local (web: isLocalMuted)
            soundMuted = !soundMuted
            showToast(
                if (soundMuted) trRaw("Áudio da live silenciado")
                else trRaw("Áudio da live ativado"),
                ToastType.INFO,
            )
            return
        }
        val newMuted = !soundMuted
        soundMuted = newMuted // otimista
        showToast(if (newMuted) trRaw("Som da live desativado") else trRaw("Som da live ativado"),
            ToastType.INFO)
        scope.launch {
            try {
                ApiClient.api.toggleStreamSound(
                    streamId,
                    mapOf("userId" to (user?.id ?: ""), "soundEnabled" to !newMuted)
                )
            } catch (_: Exception) {
                soundMuted = !newMuted
                showToast(trRaw("Erro ao alterar o som."), ToastType.ERROR)
            }
        }
    }

    fun handleToggleAutoFollow() {
        if (!isBroadcaster) return
        val next = !autoFollowEnabled
        autoFollowEnabled = next // otimista
        showToast(if (next) trRaw("Seguir automático ativado") else trRaw("Seguir automático desativado"),
            ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.toggleAutoFollow(
                    streamId,
                    mapOf("isEnabled" to next, "userId" to (user?.id ?: ""))
                )
            } catch (_: Exception) {
                autoFollowEnabled = !next
                showToast(trRaw("Erro ao alterar configuração."), ToastType.ERROR)
            }
        }
    }

    fun handleToggleAutoInvite() {
        if (!isBroadcaster) return
        val next = !autoInviteEnabled
        autoInviteEnabled = next // otimista
        showToast(if (next) trRaw("Convite automático ativado") else trRaw("Convite automático desativado"),
            ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.toggleAutoInvite(
                    streamId,
                    mapOf("isEnabled" to next, "userId" to (user?.id ?: ""))
                )
            } catch (_: Exception) {
                autoInviteEnabled = !next
                showToast(trRaw("Erro ao alterar configuração."), ToastType.ERROR)
            }
        }
    }

    fun handleSaveHostNotice(text: String, active: Boolean) {
        hostNoticeText = text
        hostNoticeActive = active
        val payload = JSONObject().apply {
            put("text", text)
            put("active", active)
            put("streamId", streamId)
            put("hostName", user?.name ?: streamInfo?.name ?: "Host")
            put("hostAvatar", user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")
            put("hostId", user?.id ?: "")
            put("interval", 15000)
        }
        scope.launch {
            try {
                ApiClient.api.postHostNotice(streamId, mapOf(
                    "text" to text,
                    "active" to active,
                    "streamId" to streamId,
                    "hostName" to (user?.name ?: streamInfo?.name ?: "Host"),
                    "hostAvatar" to (user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: ""),
                    "hostId" to (user?.id ?: ""),
                    "interval" to 15000,
                ))
            } catch (_: Exception) {}
            // Web: emite host_notice_update p/ toda a sala
            SocketManager.emit("host_notice_update", payload)
        }
        // Emite imediatamente (web: broadcastNotice ao ativar)
        if (isBroadcaster && active && text.isNotBlank()) {
            val trig = JSONObject(payload.toString())
            trig.put("id", "notice_${System.currentTimeMillis()}")
            trig.put("type", "host_notice")
            trig.put("user", user?.name ?: streamInfo?.name ?: "Host")
            trig.put("message", text.trim())
            trig.put("timestamp", System.currentTimeMillis())
            SocketManager.emit("host_notice_trigger", trig)
            hostNotice = text.trim()
            hostNoticePulse += 1
        }
    }

    fun toggleRouletteNotify() {
        val next = !rouletteNotify
        rouletteNotify = next
        context.getSharedPreferences("livego_prefs", android.content.Context.MODE_PRIVATE)
            .edit().putBoolean("livego_roulette_notify", next).apply()
        SocketManager.emit("roulette_notify_update", JSONObject().apply {
            put("streamId", streamId); put("active", next)
        })
        showToast(if (next) trRaw("Roleta no chat ativada") else trRaw("Roleta no chat desativada"),
            if (next) ToastType.SUCCESS else ToastType.INFO)
    }

    fun handleShareLive() {
        try {
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT,
                    "livego.lat/live/$streamId")
            }
            context.startActivity(
                android.content.Intent.createChooser(send, "Compartilhar live")
            )
        } catch (_: Exception) {}
    }

    // 🪧 Host: reemite o aviso a cada 15s ("paradinha curta" — web: setInterval 15000)
    LaunchedEffect(isBroadcaster, hostNoticeActive, hostNoticeText, streamId) {
        if (!isBroadcaster || !hostNoticeActive || hostNoticeText.isBlank()) {
            return@LaunchedEffect
        }
        while (true) {
            val payload = JSONObject().apply {
                put("id", "notice_${System.currentTimeMillis()}_${(0..9999).random()}")
                put("type", "host_notice")
                put("user", user?.name ?: streamInfo?.name ?: "Host")
                put("message", hostNoticeText.trim())
                put("text", hostNoticeText.trim())
                put("streamId", streamId)
                put("timestamp", System.currentTimeMillis())
            }
            SocketManager.emit("host_notice_trigger", payload)
            hostNotice = hostNoticeText.trim()
            hostNoticePulse += 1
            kotlinx.coroutines.delay(15000)
        }
    }

    fun handlePayEntry() {
        isPaying = true
        scope.launch {
            try {
                // Web: POST /api/live/pay-fee {liveId, expectedFee?}
                val res = ApiClient.api.payEntryFee(
                    mapOf("liveId" to streamId, "expectedFee" to entryFee)
                )
                if (res["success"] as? Boolean == true) {
                    isLocked = false
                    canPreviewOnly = false
                    showToast(trRaw("Pagamento confirmado! Aproveite a live."), ToastType.SUCCESS)
                    (res["remainingDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                } else {
                    showToast(res["message"]?.toString() ?: trRaw("Erro no pagamento"), ToastType.ERROR)
                }
            } catch (_: Exception) {
                showToast(trRaw("Erro no pagamento"), ToastType.ERROR)
            } finally {
                isPaying = false
            }
        }
    }

    fun handleSendGift(gift: Map<String, Any?>, qty: Int) {
        // Web: api.sendGift → POST /api/streams/{streamId}/gift
        //   {fromUserId, toUserId(=streamKey), giftName, amount}
        val giftName = (gift["name"] ?: gift["title"])?.toString() ?: return
        scope.launch {
            try {
                val res = ApiClient.api.sendStreamGift(
                    streamId,
                    mapOf(
                        "fromUserId" to (user?.id ?: ""),
                        "toUserId" to streamId,
                        "giftName" to giftName,
                        "amount" to qty,
                    )
                )
                (res["updatedSender"] as? Map<*, *>)?.get("diamonds")
                    ?.let { (it as? Number)?.toInt()?.let { d -> userDiamonds = d } }
                    ?: (res["userDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                showToast(trRaw("Presente enviado!"), ToastType.SUCCESS)
                // Web: refreshStreamRoomData() atualiza rankingData.live após o presente.
                try {
                    liveRanking = ApiClient.api.getRankingForPeriod("live", user?.id)
                } catch (_: Exception) {}
            } catch (e: Exception) {
                showToast(trRaw("Falha ao enviar presente"), ToastType.ERROR)
            }
        }
    }

    fun handleTogglePrivacy() {
        val s = streamInfo ?: return
        val newPrivate = !(s.isPrivate == true)
        scope.launch {
            try {
                ApiClient.api.updateStream(streamId, mapOf("isPrivate" to newPrivate))
                streamInfo = s.copy(isPrivate = newPrivate)
            } catch (_: Exception) {}
        }
    }

    // ── Carrega sala + conecta socket + player ─────────────────────
    LaunchedEffect(streamId) {
        // Dedupe dos eventos de socket (web: knownEntryIdsRef/knownMessageIdsRef)
        val seenEntryIds = mutableSetOf<String>()
        val seenMsgIds = mutableSetOf<String>()
        val seenGiftKeys = mutableSetOf<String>()

        // 📥 Dados da sala — MESMA fonte do web: o objeto `streamer` vem do
        // card LiveCard. Aqui o equivalente canônico é GET /api/lives/:id
        // (Streamer doc: id=hostId, streamKey, viewers, isPrivate, entryFee...).
        try {
            val det = ApiClient.api.getLiveDetails(streamId)
            val data = det["data"] as? Map<String, Any?>
            val st = (det["stream"] as? Map<String, Any?>)
                ?: (data?.get("stream") as? Map<String, Any?>)
                ?: det.takeIf {
                    it.containsKey("streamKey") || it.containsKey("streamId") ||
                        it.containsKey("hostId")
                }
            if (st != null) {
                streamRaw = st
                val fetched = screenGson.fromJson(screenGson.toJson(st), Streamer::class.java)
                val current = streamInfo
                streamInfo = if (current == null) fetched else fetched.copy(
                    hostId = fetched.hostId ?: current.hostId,
                    streamId = fetched.streamId ?: current.streamId,
                    streamKey = fetched.streamKey ?: current.streamKey,
                )
            }
        } catch (e: Exception) {
            android.util.Log.w("StreamRoom", "Falha ao carregar detalhes da live $streamId", e)
        }
        // Fallback: card da listagem de lives (mesmo payload do feed)
        if (streamInfo == null) {
            try {
                val res = ApiClient.api.getLiveStreamers(category = "popular", isLive = true)
                val card = res.data?.streams?.firstOrNull {
                    it.id == streamId || it.streamId == streamId || it.streamKey == streamId ||
                        it.id == streamId.removePrefix("stream_") ||
                        it.streamId == streamId.removePrefix("stream_") ||
                        it.streamKey == streamId.removePrefix("stream_")
                }
                card?.let { streamInfo = it }
            } catch (e: Exception) {
                android.util.Log.w("StreamRoom", "Falha ao localizar live no feed $streamId", e)
            }
        }
        streamInfoLoaded = true
        if (streamInfo == null) {
            android.util.Log.e("StreamRoom", "Live $streamId não encontrada; usando chave da rota.")
        }

        streamInfo?.let { s ->
            viewers = (s.viewers ?: s.viewerCount ?: s.onlineTotal ?: 0)
            entryFee = s.entryFee ?: 0
        }
        // Likes reais (web: api.getStreamLikes → totalLikes)
        try {
            val lk = ApiClient.api.getStreamLikes(streamId)
            (lk["totalLikes"] as? Number)?.toInt()?.let { likes = it }
                ?: (lk["likes"] as? Number)?.toInt()?.let { likes = it }
        } catch (_: Exception) {}
        // Moedas da live (web: liveSession.coins ← diamonds do Streamer)
        try {
            val det = ApiClient.api.getLiveDetails(streamId)
            val st = det["stream"] as? Map<String, Any?>
            coins = (st?.get("diamonds") as? Number)?.toInt()
                ?: (st?.get("coins") as? Number)?.toInt() ?: 0
        } catch (_: Exception) {}

        // Perfil do host (avatar c/ moldura, nível, badges)
        val hid = streamInfo?.hostId?.takeIf { it.isNotBlank() }
            ?: streamInfo?.id?.takeIf { it.isNotBlank() && !it.startsWith("stream_") }
        hid?.let {
            try {
                val hu = ApiClient.api.getUser(it)
                val rawHost = hu["user"] ?: hu["data"] ?: hu
                hostUser = screenGson.fromJson(
                    screenGson.toJson(rawHost), User::class.java
                )
            } catch (_: Exception) {}
        }

        // Histórico — web: GET /api/streams/:id/live-messages?limit=50 → {messages}
        try {
            val hist = ApiClient.api.getLiveMessages(streamId, 50)
            val arr = hist["messages"] as? List<*>
            if (arr != null) {
                messages = arr.mapIndexedNotNull { i, m ->
                    val mm = m as? Map<*, *> ?: return@mapIndexedNotNull null
                    // Web (StreamRoom.tsx): o sanitizer do backend troca refs
                    // circulares por "[Circular]" — usar isso como key duplicava
                    // a chave no LazyColumn e fechava o app. Id quebrado vira
                    // chave determinística por posição.
                    val rawId = (mm["id"] ?: mm["_id"])?.toString().orEmpty()
                    val safeId = if (rawId.isBlank() || rawId == "[Circular]") {
                        "hist_${i}_${mm["timestamp"] ?: ""}"
                    } else rawId
                    ChatMessage(
                        id = safeId,
                        type = "chat",
                        user = ((mm[trRaw("userName")] ?: mm["userId"])?.toString() ?: ""),
                        userId = mm["userId"]?.toString() ?: "",
                        message = mm["text"]?.toString() ?: "",
                        avatar = mm["avatarUrl"]?.toString() ?: "",
                        level = (mm["level"] as? Number)?.toInt() ?: 1,
                        timestamp = mm["timestamp"],
                        activeBubbleId = mm["activeBubbleId"]?.toString() ?: "",
                        activeFrameId = mm["activeFrameId"]?.toString() ?: "",
                    )
                }.filter { it.id.isNotBlank() }
            }
        } catch (_: Exception) {}

        // Entrada do PR?PRIO usu?rio ? web: [...history, ...prev] -> a entrada
        // do pr?prio usu?rio fica por ?ltimo (mais nova, embaixo no chat).
        user?.let { me ->
            messages = messages + listOf(
                ChatMessage(
                    id = "entry_self_${System.currentTimeMillis()}",
                    type = "entry",
                    user = me.name,
                    userId = me.id,
                    avatar = me.avatarUrl.ifBlank { me.avatar },
                    avatarUrl = me.avatarUrl.ifBlank { me.avatar },
                    level = me.level,
                    age = if ((me.age ?: 0) > 0) me.age ?: 18 else 18,
                    gender = me.gender?.ifBlank { "not_specified" } ?: "not_specified",
                    activeBubbleId = me.activeBubbleId ?: "",
                    activeFrameId = me.activeFrameId ?: "",
                    timestamp = System.currentTimeMillis(),
                )
            )
            scope.launch { listState.animateScrollToItem(0) }
        }
        // 🔒 SALA PRIVADA — MESMA lógica do web (checkPrivateStreamAccess):
        // requiresPayment+entryFee → bloqueia; canPreview → só prévia (admin/dono);
        // canJoin sem pagamento → livre. Fail-closed só quando SABEMOS que é paga.
        if (!isBroadcaster) {
            val propsFee = streamInfo?.entryFee ?: 0
            val mustLockKnown = streamInfo?.isPrivate == true && propsFee > 0
            try {
                val access = ApiClient.api.checkAccess(streamId, user?.id ?: "")
                val fee = (access["entryFee"] as? Number)?.toInt() ?: 0
                when {
                    access["requiresPayment"] == true && fee > 0 -> {
                        isLocked = true
                        canPreviewOnly = access["canPreview"] == true
                        entryFee = fee
                    }
                    access["canJoin"] == true && access["requiresPayment"] != true -> {
                        isLocked = false; canPreviewOnly = false
                    }
                    mustLockKnown -> {
                        isLocked = true
                        canPreviewOnly = access["canPreview"] == true
                        entryFee = propsFee
                    }
                }
            } catch (_: Exception) {
                if (mustLockKnown) { isLocked = true; canPreviewOnly = false; entryFee = propsFee }
            }
        } else {
            isLocked = false
        }

        // 🚫 Banido pelo host / já expulso desta sessão (web: checkStreamBan + checkStreamKicked)
        if (!isBroadcaster && hid != null && !user?.id.isNullOrEmpty()) {
            val uId = user?.id ?: return@LaunchedEffect
            try {
                val ban = ApiClient.api.checkProtectionBan(hostId = hid, userId = uId)
                if (ban["banned"] == true) {
                    showToast(trRaw("Você foi bloqueado pelo host desta live"), ToastType.ERROR)
                    kotlinx.coroutines.delay(1600)
                    onBack()
                    return@LaunchedEffect
                }
            } catch (_: Exception) {}
            try {
                val kick = ApiClient.api.checkProtectionKick(streamId = streamId, userId = uId)
                if (kick["kicked"] == true) {
                    showToast(trRaw("Você foi expulso desta live"), ToastType.ERROR)
                    kotlinx.coroutines.delay(1600)
                    onBack()
                    return@LaunchedEffect
                }
            } catch (_: Exception) {}
        }

        // PK ativo (banner de quem entra no meio)
        try {
            val pk = ApiClient.api.getActivePk(streamId)
            val data = (pk["battle"] as? Map<String, Any?>)
                ?: (pk["data"] as? Map<String, Any?>) ?: pk
            if (data["status"] == "active" || data["active"] == true || data["scoreA"] != null) {
                pkBanner = pkBannerFrom(data)
            }
        } catch (_: Exception) {}

        // Presentes + aviso do host
        try { gifts = ApiClient.api.getGifts() } catch (_: Exception) {}
        try {
            val hn = ApiClient.api.getHostNotice(streamId)
            val notice = hn["notice"] as? Map<*, *>
            val active = notice?.get("active") as? Boolean == true
            val txt = (notice?.get("text") ?: hn["text"])?.toString()
            if (active && !txt.isNullOrBlank()) { hostNotice = txt; hostNoticePulse += 1 }
            // ToolsModal: texto + toggle da plaquinha (web: hostNoticeText/Active)
            hostNoticeText = (notice?.get("text") ?: hn["text"])?.toString() ?: ""
            hostNoticeActive = active
        } catch (_: Exception) {}

        // Usuários online (web: baseline REST getStreamOnlineUsers → array)
        try {
            val users = ApiClient.api.getStreamOnlineUsers(streamId)
            onlineUsers = users
            if (users.isNotEmpty()) onlineCount = users.size.coerceAtLeast(1)
        } catch (_: Exception) {}

        // 🛡️ Moderadores + silenciados (web: getStreamModerators + getMutedUsers)
        try {
            val mods = ApiClient.api.getModerators(streamId)
            (mods["moderators"] as? List<*>)?.mapNotNull { it?.toString() }
                ?.takeIf { it.isNotEmpty() }?.let { moderatorIds = it.toSet() }
        } catch (_: Exception) {}
        try {
            val muts = ApiClient.api.getMutedUsers(streamId)
            (muts["muted"] as? List<*>)?.mapNotNull { it?.toString() }
                ?.takeIf { it.isNotEmpty() }?.let { mutedIds = it.toSet() }
        } catch (_: Exception) {}

        // Socket
        val sock = SocketManager.connect(TokenStore.token, user?.id)
        // join_stream — web: emitJoinStream {streamId,userId,userName,userAvatar}
        // + efeito de entrada 1x só para VIP (joinEffectShownRef).
        fun doJoin() {
                SocketManager.joinStream(
                    streamId, user?.id ?: "", user?.name ?: "",
                    user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "",
                )
                if (!isBroadcaster && !joinEffectShown) {
                    joinEffectShown = true
                    val exp = user?.vipExpirationDate
                val vipActive = user?.isVIP == true && (
                    exp.isNullOrBlank() ||
                    runCatching {
                        java.time.Instant.parse(exp).toEpochMilli() > System.currentTimeMillis()
                    }.getOrDefault(true)
                )
                    if (vipActive) {
                        joinEffect = Triple(
                            user?.name ?: trRaw("Você"),
                            (user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: ""),
                            user?.level ?: 1,
                        )                }
            }
        }
        sock.on("connect", Emitter.Listener { scope.launch { doJoin() } })
        if (sock.connected()) scope.launch { doJoin() }

        val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
        fun on(ev: String, l: Emitter.Listener) {
            listeners += ev to l
            SocketManager.on(ev, l)
        }

        // 💬 live_message — payload {id,userId,userName,avatarUrl,level,text,
        //    timestamp,isRoulette,isCaption,captionLang,activeBubbleId...}
        on("live_message", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val uid = json.optString("userId")
                // Web: self-skip (o remetente já vê a própria msg local)
                if (uid.isNotBlank() && uid == user?.id &&
                    !json.optBoolean("isRoulette")) return@launch
                // Entradas têm canal próprio (handleJoin) — ignorar eventuais
                // "entry" no live_message evita balão duplicado (web: só chat).
                if (json.optString("type") == "entry") return@launch
                val mid = json.optString("id").ifBlank { json.optString("_id") }
                val key = mid.ifBlank {
                    "${uid}_${json.optString("text")}_${json.optString("timestamp")}"
                }
                if (!seenMsgIds.add(key)) return@launch
                val msg = parseLiveMessage(json)
                if (msg != null) appendChat(msg)
            }
        })

        // 🚪 Entrada — web escuta user_joined_stream + user:join + user_joined_chat
        // (dedupe por userId); saída idem com user_left_stream/user_left/user_left_chat.
        fun handleJoin(json: JSONObject) {
            val userObj = json.optJSONObject("user")
            val juid = json.optString("userId")
                .ifBlank { json.optString("id") }
                .ifBlank { userObj?.optString("id") ?: "" }
                .ifBlank { userObj?.optString("user_id") ?: "" }
            if (juid.isBlank()) return
            if (!seenEntryIds.add("${streamId}_$juid")) return
            onlineCount = (onlineCount + 1).coerceAtLeast(1)
            viewers = (viewers + 1).coerceAtLeast(1)
            if (juid == user?.id) return // pr?prio j? semeado no mount
            val name = json.optString(trRaw("userName"))
                .ifBlank { json.optString("name") }
                .ifBlank { userObj?.optString("name") ?: "" }
                .ifBlank { userObj?.optString("user_name") ?: "" }
                .ifBlank { "Algu?m" }
            val avatar = json.optString("userAvatar")
                .ifBlank { json.optString("avatarUrl") }
                .ifBlank { json.optString("avatar") }
                .ifBlank { userObj?.optString("avatarUrl") ?: "" }
                .ifBlank { userObj?.optString("avatar") ?: "" }
                .ifBlank { userObj?.optString("user_avatar") ?: "" }
            val level = json.optInt(
                "userLevel",
                json.optInt("level", userObj?.optInt("user_level", 1) ?: 1),
            )
            val frameId = json.optString("activeFrameId")
                .ifBlank { json.optString("avatarFrameId") }
                .ifBlank { userObj?.optString("activeFrameId") ?: "" }
                .ifBlank { userObj?.optString("avatarFrameId") ?: "" }
            val bubbleId = json.optString("activeBubbleId")
                .ifBlank { userObj?.optString("activeBubbleId") ?: "" }
            val gender = json.optString("gender")
                .ifBlank { userObj?.optString("gender") ?: "" }
                .ifBlank { "not_specified" }
            val age = json.optInt("age", userObj?.optInt("age", 18) ?: 18)
            appendChat(
                ChatMessage(
                    id = "entry_${juid}_${System.currentTimeMillis()}",
                    type = "entry",
                    user = name,
                    userId = juid,
                    avatar = avatar,
                    avatarUrl = avatar,
                    level = level,
                    age = if (age > 0) age else 18,
                    gender = gender,
                    timestamp = System.currentTimeMillis(),
                    activeBubbleId = bubbleId,
                    activeFrameId = frameId,
                )
            )
        }
        listOf("user_joined_stream", "user:join", "user_joined_chat").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch { handleJoin(json) }
            })
        }
        listOf("user_left_stream", "user_left", "user_left_chat").forEach { ev ->
            on(ev, Emitter.Listener {
                scope.launch {
                    onlineCount = (onlineCount - 1).coerceAtLeast(0)
                    viewers = (viewers - 1).coerceAtLeast(0)
                }
            })
        }

        // Contadores oficiais (web: online_users_updated / online_counts_updated)
        on("online_users_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("count", -1).takeIf { it >= 0 }
                    ?.let { onlineCount = it.coerceAtLeast(1); viewers = it }
            }
        })
        on("online_counts_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("total", -1).takeIf { it >= 0 }
                    ?.let { viewers = it; onlineCount = it.coerceAtLeast(1) }
            }
        })

        // 🎙️ Legendas ao vivo — réplica de hooks/useStreamChat.ts.
        //    Só aparece com "Traduzir legendas" ligado; parciais mostram na
        //    hora no idioma falado e o final substitui a MESMA bolha (cid)
        //    traduzido para o idioma do espectador.
        on("live_caption", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val text = json.optString("text").trim()
                if (text.isBlank()) return@launch
                val prefs = com.livego.app.services.TranslationPrefsStore.getTranslationPrefs()
                if (!prefs.subtitles) return@launch
                val srcCode = json.optString("lang", "pt").ifEmpty { "pt" }
                val interim = json.optBoolean("interim", false)
                val cid = json.optString("cid")
                val capUserId = json.optString("userId")
                val capKey = "cap_${capUserId}_${json.optString("timestamp")}_${text.take(40)}"
                if (!interim && !seenCaptionKeys.add(capKey)) return@launch
                val viewerCode = LT_LANG[prefs.lang] ?: "pt"
                val msgId = if (cid.isNotBlank()) "cap_${capUserId}_$cid" else capKey
                val display = when {
                    interim -> "$text…"
                    viewerCode == srcCode || viewerCode == "auto" -> text
                    else -> translateText(text, prefs.lang, srcCode) ?: text
                }
                upsertChat(
                    ChatMessage(
                        id = msgId,
                        type = "chat",
                        user = json.optString(trRaw("userName")).ifEmpty { trRaw("Legenda") },
                        userId = capUserId,
                        message = display,
                        isCaption = true,
                        captionLang = srcCode,
                        isInterim = interim,
                        timestamp = System.currentTimeMillis(),
                    )
                )
            }
        })

        on("live_message_blocked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                showToast(
                    json?.optString("reason")?.ifBlank { null }
                        ?: trRaw("Você foi proibido de falar"),
                    ToastType.ERROR,
                )
            }
        })

        on("stream_ended", Emitter.Listener {
            scope.launch { streamEnded = true }
        })
        on("live_stream_ended", Emitter.Listener {
            scope.launch { streamEnded = true }
        })
        // Likes — payload {totalLikes} (stream_liked e stream_unliked)
        listOf("stream_liked", "stream_unliked").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch {
                    json.optInt("totalLikes", -1).takeIf { it >= 0 }
                        ?.let { likes = it }
                }
            })
        }

        // 🪙 Moedas da live — {totalCoins}
        on("live_coins_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                (json.opt("totalCoins") as? Number)?.toInt()?.let { coins = it }
            }
        })

        // 🎁 Presente — payload aninhado {from:{name,avatarUrl},gift:{name,icon},quantity}
        listOf("live_gift_received", "gift_received").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch {
                    val evRoom = json.optString("roomId").ifBlank {
                        json.optString("streamId")
                    }
                    if (evRoom.isNotBlank() && evRoom != streamId &&
                        evRoom != streamId.removePrefix("stream_")) return@launch
                    val giftObj = json.optJSONObject("gift")
                    val giftName = giftObj?.optString("name")?.ifBlank { null }
                        ?: json.optString("giftName").ifBlank { null }
                        ?: ""
                    if (giftName.isBlank()) return@launch
                    val fromObj = json.optJSONObject("from")
                    val fromId = fromObj?.optString("id")?.ifBlank { null }
                        ?: json.optString("fromUserId").ifBlank {
                            json.optString("userId")
                        }
                    val qty = json.optInt("quantity", 1)
                    val ts = json.optString("timestamp").ifBlank {
                        json.optString("createTime")
                    }
                    val gkey = "${fromId}_${giftName}_${qty}_$ts"
                    if (!seenGiftKeys.add(gkey)) return@launch
                    val sName = fromObj?.optString("name")?.ifBlank { null }
                        ?: json.optString("senderName")
                        .ifBlank { json.optString(trRaw("userName"), trRaw("Alguém")) }
                    val sAvatar = fromObj?.optString("avatarUrl")?.ifBlank { null }
                        ?: json.optString("senderAvatar").ifBlank { "" }
                    val sId = fromId.orEmpty()

                    val toObj = json.optJSONObject("to") ?: json.optJSONObject("toUser")
                    val recName = toObj?.optString("name")?.ifBlank { null }
                        ?: json.optString("recipientName").ifBlank { null }
                        ?: json.optString("toUserName").ifBlank { hostUser?.name ?: streamInfo?.name ?: "" }

                    giftEvents = giftEvents + GiftEvent(
                        senderName = sName,
                        giftName = giftName,
                        giftIcon = giftObj?.optString("icon")?.ifBlank { null }
                            ?: json.optString("giftIcon", "🎁"),
                        quantity = qty,
                        senderAvatar = sAvatar,
                        recipientName = recName,
                    )
                    if (giftEvents.size > 5) giftEvents = giftEvents.takeLast(5)

                    val giftPrice = json.optInt("price", 0).takeIf { it > 0 }
                        ?: giftObj?.optInt("price", 0) ?: 0
                    val addedVal = (giftPrice * qty).coerceAtLeast(qty)

                    if (sId.isNotBlank()) {
                        val senderHasRow = onlineUsers.any {
                            (it["userId"] ?: it["id"] ?: "").toString() == sId
                        }
                        if (senderHasRow) {
                            onlineUsers = onlineUsers.map { u ->
                                if ((u["userId"] ?: u["id"] ?: "").toString() == sId) {
                                    val old = (u["value"] as? Number)?.toInt()
                                        ?: (u["diamonds"] as? Number)?.toInt() ?: 0
                                    u + mapOf("value" to old + addedVal)
                                } else u
                            }.sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
                        } else {
                            onlineUsers = (onlineUsers + mapOf(
                                "userId" to sId,
                                "id" to sId,
                                "name" to sName,
                                "userName" to sName,
                                "avatarUrl" to sAvatar,
                                "avatar" to sAvatar,
                                "level" to json.optInt("senderLevel", 1),
                                "value" to addedVal,
                            )).sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
                        }
                    }
                }
            })
        }

        on("diamonds_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                (json.opt("diamonds") as? Number)?.toInt()?.let { userDiamonds = it }
            }
        })

        // 🪧 Aviso do host — host_notice_update / host_notice_trigger {notice:{active,text,...}}
        listOf("host_notice_update", "host_notice_trigger").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch {
                    val notice = json.optJSONObject("notice")
                    val active = notice?.optBoolean("active", false) ?: false
                    val t = notice?.optString("text")?.ifBlank { null }
                        ?: json.optString("text").ifBlank { null }
                    hostNotice = if (active && !t.isNullOrBlank()) t else null
                    if (active && !t.isNullOrBlank()) hostNoticePulse += 1
                }
            })
        }

        // ⚔️ PK — viewers recebem pk_started nas salas de stream dos DOIS hosts;
        // placar vem em pk_score_update / pk_heart_update; fim em pk_battle_end.
        fun mergePkScores(json: JSONObject) {
            pkBanner = pkBanner?.let { cur ->
                val m = cur.toMutableMap()
                json.optInt("scoreA", -1).takeIf { it >= 0 }?.let { m["scoreA"] = it }
                json.optInt("scoreB", -1).takeIf { it >= 0 }?.let { m["scoreB"] = it }
                m
            }
        }
        on("pk_started", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { pkBanner = pkBannerFrom(jsonToMap(json)) }
        })
        on("pk_battle_start", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                if (json.has("streamerA") || json.has("streamerAName") ||
                    json.has("battleId")) pkBanner = pkBannerFrom(jsonToMap(json))
            }
        })
        on("pk_score_update", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { mergePkScores(json) }
        })
        on("pk_heart_update", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { mergePkScores(json) }
        })
        listOf("pk_battle_end", "pk_ended").forEach { ev ->
            on(ev, Emitter.Listener { scope.launch { pkBanner = null } })
        }

        // 🤝 Convites ao vivo (web: live_invite → popup aceitar/recusar)
        on("live_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val inviteId = json.optString("inviteId").ifBlank {
                    json.optString("_id")
                }
                if (inviteId.isBlank()) return@launch
                liveInvite = mapOf(
                    "inviteId" to inviteId,
                    "type" to json.optString("inviteType")
                        .ifBlank { json.optString("type", "co-host") },
                    "from" to json.optString("fromUserId").ifBlank {
                        json.optString("from")
                    },
                    "fromName" to json.optString("fromUserName").ifBlank {
                        json.optString("fromName", trRaw("Usuário"))
                    },
                    "streamId" to json.optString("streamId"),
                )
            }
        })
        listOf("live_invite_timeout", "live_invite_response").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject
                scope.launch {
                    val iid = json?.optString("inviteId")?.ifBlank { null }
                    if (iid == null ||
                        liveInvite?.get("inviteId") == iid) liveInvite = null
                }
            })
        }
        on("pk_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch { pkInvite = jsonToMap(json) }
        })
        on("pk_invite_response", Emitter.Listener {
            scope.launch { pkInvite = null }
        })

        // 🔴 Badge do chat privado (web: chat_notification type=new_message)
        on("chat_notification", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                if (json.optString("type") != "new_message") return@launch
                val to = json.optString("toUserId").ifBlank {
                    json.optString("receiverId")
                }
                if (to.isBlank() || to == user?.id) privateUnread += 1
            }
        })

        // 👢 Expulso em tempo real pelo host
        on("user_kicked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                if (json.optString("userId") == user?.id) {
                    showToast(
                        json.optString("reason").ifBlank { trRaw("Você foi expulso da live") },
                        ToastType.ERROR,
                    )
                    kotlinx.coroutines.delay(1200)
                    onBack()
                }
            }
        })

        // 🖼️ Avatar do host atualizado em tempo real
        on("avatar_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val uid = json.optString("userId").ifBlank { json.optString("id") }
                val av = json.optString("avatarUrl").ifBlank { json.optString("avatar") }
                if (uid.isNotBlank() && uid == hostUser?.id && av.isNotBlank()) {
                    hostUser = hostUser?.copy(avatarUrl = av, avatar = av)
                }
            }
        })

        // 🛡️ moderator_updated / user_muted — sincroniza badge Adm e silêncio
        // em tempo real (web: mesmos eventos de socket)
        on("moderator_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId")
                if (rid.isNotBlank() && rid != streamId) return@launch
                val uid = json.optString("userId")
                if (uid.isBlank()) return@launch
                moderatorIds = if (json.optBoolean("isModerator"))
                    moderatorIds + uid else moderatorIds - uid
            }
        })
        on("user_muted", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId")
                if (rid.isNotBlank() && rid != streamId) return@launch
                val uid = json.optString("userId")
                if (uid.isBlank()) return@launch
                mutedIds = if (json.optBoolean("mute"))
                    mutedIds + uid else mutedIds - uid
            }
        })

        // 🎙️🔊 mic_toggled / sound_toggled — host muda mic/som da live e
        // TODOS os espectadores recebem (web: App.tsx syncSocket)
        on("mic_toggled", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != streamId) return@launch
                micMuted = json.optBoolean("isMuted",
                    !json.optBoolean("microphoneEnabled", true))
            }
        })
        on("sound_toggled", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != streamId) return@launch
                soundMuted = json.optBoolean("isMuted",
                    !json.optBoolean("soundEnabled", true))
            }
        })

        // O LaunchedEffect do viewer acima já inicia/retenta a conexão.

        // Mantém a sala aberta; cleanup ao sair da composição
        try {
            kotlinx.coroutines.delay(Long.MAX_VALUE)
        } finally {
            listeners.forEach { (ev, l) -> SocketManager.off(ev, l) }
            SocketManager.leaveStream(streamId, user?.id ?: "")
            runCatching { lkRoom?.disconnect() }
            lkRoom = null
        }
    }

    // ── LiveKit (SFU) — host ───────────────────────────────────────
    // O host publica câmera + microfone no LiveKit e avisa o backend que
    // entrou. O espectador assiste pela MESMA sala (ver caminho do viewer).
    LaunchedEffect(isBroadcaster, streamId) {
        if (!isBroadcaster) {
            // Sai da sala ao parar de ser o host
            LiveKitLiveService.INSTANCE.leave()
            runCatching { com.livego.app.live.LiveForegroundService.stop(context) }
            lkRoom = null
            lkLocalTrack = null
            lkHostPublishing = false
            lkLiveConnected = false
            isVideoPlaying = false
            return@LaunchedEffect
        }
        if (lkRoom != null || lkHostPublishing) return@LaunchedEffect
        if (!hostMediaPermissionsGranted) {
            hostPublishError = trRaw("Permita o acesso à câmera e ao microfone para iniciar a transmissão.")
            hostMediaPermissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
            return@LaunchedEffect
        }
        // Android 14+: mantém câmera/mic ativos em foreground service tipado.
        runCatching { com.livego.app.live.LiveForegroundService.start(context) }
        val uid = user?.id ?: return@LaunchedEffect
        if (hostPublishRetry > 0) delay(2_000L * hostPublishRetry.coerceAtMost(3))
        hostPublishError = null
        lkLiveError = null
        isVideoPlaying = false
        lkLocalTrack = null
        // Limpa callbacks de espectador que possam ter ficado de uma sessão
        // anterior — senão onDisconnected/onError do host disparam o retry
        // do viewer (função errada para a tela).
        LiveKitLiveService.INSTANCE.onRemoteVideo = null
        LiveKitLiveService.INSTANCE.onDisconnected = null
        LiveKitLiveService.INSTANCE.onError = null
        runCatching { lkRoom?.disconnect() }
        lkRoom = null
        try {
            val token = LiveKitTokenClient.start(
                userId = uid,
                streamId = streamId,
                title = streamInfo?.title ?: streamInfo?.name,
                category = streamInfo?.category ?: "popular",
                isPrivate = streamInfo?.isPrivate == true,
            )

            LiveKitLiveService.INSTANCE.onLocalVideo = { track ->
                lkLocalTrack = track
                LiveGoDebug.log("PUBLISH", "track local recebido stream=$streamId track=${track.name}")
            }

            val room = LiveKitLiveService.INSTANCE.publishAsHost(
                context = context,
                url = token.url,
                token = token.token,
                roomId = token.roomId,
                enableCamera = true,
                enableMicrophone = true,
            )
            lkRoom = room
            lkHostPublishing = true
            // isVideoPlaying só vira true no primeiro frame real do renderer
            // local (FirstFrameVideoSink em VideoLayer).

            // Obtém a track de vídeo local do LiveKit; o renderer é ligado
            // em VideoLayer quando lkRoom + lkLocalTrack existirem.
            val localTrack = room.localParticipant.videoTrackPublications.firstOrNull()?.second as? io.livekit.android.room.track.LocalVideoTrack
                ?: lkLocalTrack
            if (localTrack != null) {
                lkLocalTrack = localTrack
                LiveGoDebug.log("PUBLISH", "track local pronta stream=$streamId track=${localTrack.name}")
            }

            if (!publishAnnounced) {
                runCatching { hostPublishReady(streamId) }
                publishAnnounced = true
            }
            LiveGoDebug.log(
                "PUBLISH",
                "LiveKit conectado stream=$streamId room=${token.roomId}",
            )
        } catch (e: Exception) {
            lkHostPublishing = false
            isVideoPlaying = false
            lkLocalTrack = null
            runCatching { com.livego.app.live.LiveForegroundService.stop(context) }
            hostPublishError = e.message ?: trRaw("Não foi possível iniciar a transmissão.")
            LiveGoDebug.error("PUBLISH", "Falha ao publicar no LiveKit", e)
            android.util.Log.e("StreamRoomLiveKit", "Falha ao publicar no LiveKit", e)
        }
    }

    @Composable
    fun BoxScope.VideoLayer() {
    // 1. Vídeo (fundo) — swipe horizontal oculta/mostra a UI (web: handleGestureMove)
    Box(
        Modifier.fillMaxSize()
            .clickable {
                if (chatOpen) { chatOpen = false; chatInput = ""; focusManager.clearFocus() }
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
        if (isBroadcaster) {
            // Preview do host: renderer usa o EglBase da própria Room.
            val room = lkRoom
            if (room != null) {
                val renderer = remember(room) {
                    LiveKitSurfaceRenderer(context).also { r ->
                        runCatching { r.initialize(room) }
                            .onFailure { LiveGoDebug.error("PUBLISH", "Falha ao iniciar renderer local", it) }
                    }
                }
                DisposableEffect(renderer) {
                    onDispose { runCatching { renderer.release() } }
                }
                val localTrack = lkLocalTrack
                LaunchedEffect(renderer, localTrack) {
                    if (localTrack == null) return@LaunchedEffect
                    val watcher = FirstFrameVideoSink {
                        isVideoPlaying = true
                        lkHostPublishing = true
                        hostPublishError = null
                        LiveGoDebug.log("PUBLISH", "primeiro frame local renderizado stream=$streamId")
                    }
                    runCatching { localTrack.addRenderer(renderer) }
                    runCatching { localTrack.addRenderer(watcher) }
                    try {
                        awaitCancellation()
                    } finally {
                        runCatching { localTrack.removeRenderer(watcher) }
                        runCatching { localTrack.removeRenderer(renderer) }
                    }
                }
                AndroidView(
                    factory = { renderer },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(Color.Black))
            }
        } else {
            // Vídeo do espectador pela sala LiveKit (SFU).
            val room = lkRoom
            if (room != null) {
                val renderer = remember(room) {
                    LiveKitSurfaceRenderer(context).also { r ->
                        runCatching { r.initialize(room) }
                            .onFailure { LiveGoDebug.error("VIEWER", "Falha ao iniciar renderer remoto", it) }
                    }
                }
                DisposableEffect(renderer) {
                    onDispose { runCatching { renderer.release() } }
                }
                val remoteTrack = lkRemoteTrack
                LaunchedEffect(renderer, remoteTrack) {
                    if (remoteTrack == null) return@LaunchedEffect
                    val watcher = FirstFrameVideoSink {
                        isVideoPlaying = true
                        lkLiveError = null
                        LiveGoDebug.log("VIEWER", "primeiro frame remoto renderizado stream=$streamId")
                    }
                    runCatching { remoteTrack.addRenderer(renderer) }
                    runCatching { remoteTrack.addRenderer(watcher) }
                    try {
                        awaitCancellation()
                    } finally {
                        runCatching { remoteTrack.removeRenderer(watcher) }
                        runCatching { remoteTrack.removeRenderer(renderer) }
                    }
                }
                AndroidView(
                    factory = { renderer },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(Color.Black))
            }
        }

        // Loading enquanto o vídeo não toca
        if (!isBroadcaster && !isVideoPlaying && !streamEnded) {
            Column(
                Modifier.fillMaxSize().background(Color.Black),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (playError == null) {
                    CircularProgressIndicator(
                        color = Color(0xFFA855F7), strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("Carregando live..."), color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                } else {
                    Text(
                        playError.orEmpty(),
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { restartViewerPlayback() }) {
                        Text(trRaw("Tentar novamente"))
                    }
                }
            }
        }
        if (isBroadcaster && !isVideoPlaying && !streamEnded) {
            Column(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (hostPublishError == null) {
                    CircularProgressIndicator(
                        color = Color(0xFFA855F7),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("Conectando transmissão..."), color = Color.White, fontSize = 14.sp)
                } else {
                    Text(
                        hostPublishError.orEmpty(),
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { hostPublishRetry++ }) {
                        Text(trRaw("Tentar novamente"))
                    }
                }
            }
        }

        // Gradiente escuro inferior (só com UI visível — web: opacity-0 quando escondida)
        if (showUi) {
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
        }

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
                    Text("i", color = Color.White.copy(alpha = 0.8f),
                        fontSize = 30.sp, fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif)
                }
                Spacer(Modifier.height(12.dp))
                Text(trRaw("Live encerrada"), color = Color.White,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(trRaw("O chat continua disponível"), color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp)
            }
        }
    }

    }

    // ── Sub-seção: PkBannerLayer ──
    @Composable
    fun BoxScope.PkBannerLayer() {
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
                // Lado A — web: avatar w-7 h-7 c/ borda rosa OU letra "A"
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    val avA = pk["avatarA"]?.toString()
                    if (!avA.isNullOrBlank()) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .border(1.dp, PkPink.copy(alpha = 0.6f), CircleShape),
                        ) {
                            UserAvatarUrl(avA, pk["nameA"]?.toString(), size = 28.dp)
                        }
                    } else {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(PkPink.copy(alpha = 0.3f))
                                .border(1.dp, PkPink.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text("A", color = PkPink, fontSize = 10.sp, fontWeight = FontWeight.Black) }
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        (pk["nameA"] ?: "A").toString(), color = Color.White,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                // VS + placar — web: scoreA : scoreB + countdown sempre
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("VS"), color = PkPink, fontSize = 9.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(PkPink.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 1.dp))
                    Text(
                        "${java.text.NumberFormat.getIntegerInstance().format((pk["scoreA"] as? Number)?.toInt() ?: 0)} : ${java.text.NumberFormat.getIntegerInstance().format((pk["scoreB"] as? Number)?.toInt() ?: 0)}",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black,
                    )
                    val endsAt = (pk["endsAt"] as? Number)?.toLong()
                    if (endsAt != null) {
                        val tl = ((endsAt - pkNowMs) / 1000).toInt().coerceAtLeast(0)
                        Text(
                            "%02d:%02d".format(tl / 60, tl % 60),
                            color = if (tl <= 30) Color(0xFFF87171) else Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
                // Lado B — web: avatar w-7 h-7 c/ borda azul OU letra "B"
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End) {
                    Text(
                        (pk["nameB"] ?: "B").toString(), color = Color.White,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    val avB = pk["avatarB"]?.toString()
                    if (!avB.isNullOrBlank()) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .border(1.dp, PkBlue.copy(alpha = 0.6f), CircleShape),
                        ) {
                            UserAvatarUrl(avB, pk["nameB"]?.toString(), size = 28.dp)
                        }
                    } else {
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
    }

    }

    // ── Sub-seção: PrivateAgeLayers ──
    @Composable
    fun BoxScope.PrivateAgeLayers() {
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
            Text(trRaw("Sala Privada"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("Esta live é privada. Pague a taxa de entrada para assistir."),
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
                Text(trRaw("taxa de entrada"), color = MutedTxt, fontSize = 12.sp)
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
                        if (isPaying) trRaw("Pagando...") else trRaw("💎 Pagar e assistir"),
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    )
                }
            }
            user?.let {
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Seu saldo: ${it.diamonds}💎"), color = MutedTxt, fontSize = 12.sp)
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
                Text(trRaw("Prévia da sala privada"), color = Color.White,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("Pague ${entryFee}💎 para entrar"), color = MutedTxt, fontSize = 12.sp)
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
                    Text(if (isPaying) "..." else trRaw("💎 Entrar"),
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
            Text(trRaw("Verificação 18+"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("Esta live contém conteúdo para adultos. Verifique sua idade para assistir."),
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
                Text(trRaw("Verificar para assistir"), color = Color.White,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                trRaw("Sair da live"),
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

    }

    // ── Sub-seção: GiftAnimLayer ──
    @Composable
    fun BoxScope.GiftAnimLayer() {
    // 6. Animação de presente
    giftEvents.lastOrNull()?.let { g ->
        Box(Modifier.align(Alignment.Center)) {
            GiftAnimationOverlay(
                gift = g,
                onFinished = { giftEvents = giftEvents.dropLast(1) },
            )
        }
    }

    }

    // ── Sub-seção: HeaderLayer ──
    @Composable
    fun BoxScope.HeaderLayer() {
    // 7. Header — pill de vidro com info do host + controles
    if (showUi) Column(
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
                            hostUser?.let { it.avatarUrl.ifBlank { it.avatar } }
                                ?.ifBlank { streamInfo?.avatar.orEmpty() }
                                ?.ifBlank { streamInfo?.avatarUrl.orEmpty() },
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
                            hostUser?.name ?: streamInfo?.name ?: trRaw("Host"),
                            color = Color.White, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 100.dp),
                        )
                        // Escudo verde — web mostra SEMPRE (visual do layout)
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadge()
                        if (streamInfo?.isPrivate == true) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.Lock, null, tint = Color(0xFFF2D7A2),
                                modifier = Modifier.size(12.dp))
                        }
                    }
                    // viewers + nível — web: EyeIcon + "X watching · Level N"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            trRaw("${onlineCount.coerceAtLeast(1)} assistindo · Nível ${hostUser?.level ?: 1}"),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                }
                // Botão seguir — web: !isFollowed && !isSelfStreamer
                if (!isFollowed && !isSelfStreamer) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(28.dp).clip(CircleShape)
                            .background(Brush.linearGradient(
                                listOf(Color(0xFFBD00FF), Color(0xFFE7006E))
                            ))
                            .clickable { handleFollow() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Add, trRaw("Seguir"), tint = Color.White,
                            modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Direita: ranked avatars + sino + qualidade + fechar
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Top contribuidores — web: RankedAvatar inline (top 3)
                    onlineUsers
                        .mapNotNull { u ->
                            val rankVal = (u["value"] as? Number)?.toInt()
                                ?: (u["contribution"] as? Number)?.toInt() ?: 0
                            Triple(rankVal, u, 0)
                        }
                        .sortedByDescending { it.first }
                        .take(3)
                        .forEachIndexed { i, (_, u, _) ->
                            val av = (u["avatarUrl"] ?: u["avatar"])?.toString()
                            val nm = (u["name"] ?: u["username"])?.toString()
                            Box(Modifier.padding(end = 4.dp)) {
                                Box(
                                    Modifier.size(32.dp).clip(CircleShape)
                                        .background(Color(0xFF374151)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    UserAvatarUrl(av, nm, size = 32.dp)
                                }
                                // Badge de rank — web: 1=preto, 2=azul, 3=slate
                                val badgeBg = when (i) {
                                    0 -> Color.Black
                                    1 -> Color(0xFF3B82F6)
                                    else -> Color(0xFF475569)
                                }
                                Box(
                                    Modifier.align(Alignment.TopCenter)
                                        .offset(y = (-4).dp)
                                        .size(16.dp).clip(CircleShape)
                                        .background(badgeBg)
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${i + 1}", color = Color.White,
                                        fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    // Sino de viewers online — web: pill BRANCA c/ sino preto + count
                    Box(
                        Modifier.height(40.dp).clip(RoundedCornerShape(999.dp))
                            .background(Color.White)
                            .clickable { showOnlineUsers = true }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, null,
                                tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${onlineCount.coerceAtLeast(1)}", color = Color.Black,
                                fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    // Seletor de qualidade (só espectador) — web: botão
                    // texto simples text-white/70, SEM círculo de fundo
                    if (!isBroadcaster) {
                        Box {
                            Row(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .clickable { qualityOpen = !qualityOpen }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Image, null,
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (viewerQuality == "auto") trRaw("Auto") else viewerQuality,
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                )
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
                                    listOf("auto" to "Auto", "480p" to trRaw("480p — HD"),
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
                    // Fechar / encerrar — web: bg-black/45 border-white/10 w-10 h-10
                    IconButton(
                        onClick = {
                            if (isBroadcaster) {
                                showEndConfirm = true
                            } else {
                                // Mesma regra do web (App.tsx handleLeaveStreamView):
                                // viewer + pipEnabled => minimiza para picture-in-picture; sen?o sai.
                                val me = user
                                val pipOn = me?.pipEnabled == true
                                if (pipOn) {
                                    val st = streamInfo
                                    AppShellBridge.pipStreamer = FloatingPlayerStreamer(
                                        id = st?.id ?: streamId,
                                        name = st?.name?.takeIf { it.isNotBlank() } ?: "Live",
                                        avatarUrl = st?.let { it.avatarUrl.ifBlank { it.avatar } }.orEmpty(),
                                        streamKey = st?.streamKey ?: (st?.id ?: streamId),
                                    )
                                    AppShellBridge.pipStreamId = st?.id ?: streamId
                                }
                                onBack()
                            }
                        },
                        modifier = Modifier.size(40.dp)
                            .clip(CircleShape).background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                    ) {
                        Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color.White,
                            modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Linha 2: badges AO VIVO + Privada/Pública
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            com.livego.app.ui.screens.ui.LiveBadge()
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
                        Icon(Icons.Default.Lock, null, tint = Color(0xFFF6B432),
                            modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        if (streamInfo?.isPrivate == true) trRaw("Privada") else trRaw("Pública"),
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
                        Icon(Icons.Default.Lock, null, tint = Color(0xFFF6B432),
                            modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        if (streamInfo?.isPrivate == true) trRaw("Privada") else trRaw("Pública"),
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
                // G coins → ranking — web: w-3 h-3 bg-yellow-500 c/ "G" 8px
                Row(
                    Modifier.clickable { showRanking = true },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(12.dp).clip(CircleShape)
                            .background(Color(0xFFEAB308)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "G",
                            color = Color.Black,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.offset(y = (-0.5).dp),
                            style = androidx.compose.ui.text.TextStyle(
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false,
                                ),
                            ),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        java.text.NumberFormat.getIntegerInstance()
                            .format(coins),
                        color = Color.White, fontSize = 12.sp,
                        fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(16.dp))
                // Coração / likes — web: svg w-3 h-3 rose-500 se curtido
                Row(
                    Modifier.clickable { handleLike() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Favorite, trRaw("Curtir"),
                        tint = if (isLiked) Color(0xFFF43F5E) else Color.White,
                        modifier = Modifier.size(12.dp),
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

    }

    // ── Sub-seção: ChatLayer ──
    @Composable
    fun BoxScope.ChatLayer() {
    // 8. Chat — gradiente + mensagens + botão "novas mensagens"
    // Sombreamento do chat no FUNDO da coluna (web: from-black/95
    // via-black/45 to-transparent atrás da área de chat + barra)
    // Regra: a barra "Diga oi..." é TOTALMENTE FIXA no rodapé (não sobe nem
    // desce). Ao tocar, apenas as mensagens deslizam para cima e a barra
    // branca sobe colada logo ACIMA do teclado.
    val whiteBarHeight = 52.dp
    if (showUi) Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(bottom = if (chatOpen) keyboardOffset + whiteBarHeight else 64.dp),
    ) {
        // Área rolável estilo TikTok — web: h-48 (192px) fechado /
        // h-32 (128px) teclado aberto, mt-auto (ancora embaixo),
        // máscara de fade no topo (chat-mask). reverseLayout = chat
        // nativo: itens nascem embaixo e o transbordo sobe pra cima.
        Box(Modifier.fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth()
                    .heightIn(max = if (chatOpen) 180.dp else 300.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                reverseLayout = true,
                contentPadding = PaddingValues(bottom = 0.dp),
            ) {
                // 🪧 Aviso do host — web: SEMPRE o último item do chat
                // (HostNoticePlaque renderiza no fim da lista de mensagens).
                // Cada pulse (update + reprise de 15s) remonta/anima a plaquinha.
                hostNotice?.let { notice ->
                    item(key = "host_notice_$hostNoticePulse") {
                        com.livego.app.ui.screens.live.HostNoticePlaque(
                            notice = com.livego.app.ui.screens.live.HostNoticeState(
                                active = true,
                                text = notice,
                                hostName = hostUser?.name ?: streamInfo?.name ?: "Host",
                                hostAvatar = hostUser?.let { it.avatarUrl.ifBlank { it.avatar } }
                                    ?.ifBlank { streamInfo?.avatar.orEmpty() }
                                    ?.ifBlank { streamInfo?.avatarUrl.orEmpty() }
                                    ?: "",
                            ),
                            pulse = hostNoticePulse,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
                // Web: itens ocultos (entrada de outros usuários para quem não é
                // host, violações para quem não é host) NÃO entram na lista — se
                // entrassem, o `spacedBy(4.dp)` criaria um vão vazio e o balão
                // subiria para fora da barra de chat.
                val visibleMessages = messages.filter { m ->
                    when {
                        !m.violationUserId.isNullOrBlank() -> isBroadcaster
                        m.type == "entry" -> isBroadcaster || m.userId == user?.id
                        m.type == "host_notice" -> true
                        else -> !(m.message ?: m.text).isNullOrBlank()
                    }
                }
                items(visibleMessages.asReversed(), key = { it.id }) { msg ->
                    StreamChatItem(
                        msg = msg,
                        isBroadcaster = isBroadcaster,
                        currentUser = user,
                        streamerName = streamInfo?.name ?: "",
                        onUserClick = { uid -> if (uid.isNotBlank()) onOpenProfile(uid) },
                        onModerationClick = { m ->
                            // Web: canModerateUsers + não abre p/ si mesmo nem pro host
                            if (!canModerateUsers) return@StreamChatItem
                            val tid = m.userId ?: ""
                            if (tid.isBlank() || tid == user?.id) return@StreamChatItem
                            val hid = streamInfo?.hostId ?: streamInfo?.id
                            if (tid == hid) return@StreamChatItem
                            userActionUser = User(
                                id = tid, name = m.user ?: "",
                                avatarUrl = m.avatarUrl.ifBlank { m.avatar },
                                avatar = m.avatar.ifBlank { m.avatarUrl },
                                level = m.level ?: 1,
                            )
                        },
                        onFollowUser = { uid ->
                            scope.launch {
                                try { ApiClient.api.toggleFollow(uid) } catch (_: Exception) {}
                            }
                        },
                        onBanViolator = { m ->
                            // Web: handleBanViolator → api.banUserForever
                            // → POST /api/protection/ban {hostId,userId,userName,violationType}
                            val violId = m.violationUserId?.takeIf { it.isNotBlank() } ?: return@StreamChatItem
                            scope.launch {
                                try {
                                    ApiClient.api.protectionBan(
                                        mapOf(
                                            "hostId" to (streamInfo?.hostId
                                                ?: streamInfo?.id ?: ""),
                                            "userId" to violId,
                                            "userName" to (m.violationUserName
                                                ?: m.violationUserId),
                                            "violationType" to (m.violationType ?: "print"),
                                            "streamId" to streamId,
                                        )
                                    )
                                    // Web: remove as msgs de violação desse usuário
                                    messages = messages.filter { it.violationUserId != violId }
                                    showToast(trRaw("Usuário banido das lives"), ToastType.SUCCESS)
                                } catch (_: Exception) {
                                    showToast(trRaw("Falha ao banir usuário"), ToastType.ERROR)
                                }
                            }
                        },
                    )
                }
            }
            // Botão "Novas mensagens ↓" — web: absolute -top-8 left-2,
            // bg-neutral-900/90 border-white/20, animate-bounce, seta âmbar
            if (chatScrolledUp || unreadChat > 0) {
                Row(
                    Modifier.align(Alignment.TopStart)
                        .offset(y = (-30).dp, x = 8.dp)
                        .graphicsLayer { translationY = chatBounce * 4f }
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xE617171F))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                        .clickable {
                            unreadChat = 0
                            scope.launch { listState.animateScrollToItem(0) }
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, null,
                        tint = Color(0xFFFBBF24), modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        trRaw("Novas mensagens${if (unreadChat > 0) " ($unreadChat)" else ""}"),
                        color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }

    // 9. Barra FIXA "Diga oi..." — NUNCA sobe nem desce; só ativa o input.
    // web LiveChatKeyboardBar: h-64px, px-3, pill "Diga oi..." h-10 + ações.
    // Oculta com o chat aberto: a barra branca já ocupa o rodapé e, com
    // adjustResize, as duas ficavam sobrepostas acima do teclado.
    if (showUi && !chatOpen) Row(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .height(64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
                // Pill "Diga oi..." — web: h-10 rounded-full bg-black/45
                // border-white/10, MessageCircle w-6 + text-xl neutral-400
                Row(
                    Modifier.weight(1f).height(40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .clickable {
                            isUiVisible = true
                            chatOpen = true
                            scope.launch {
                                kotlinx.coroutines.delay(80)
                                runCatching { chatFocusRequester.requestFocus() }
                                runCatching { listState.animateScrollToItem(0) }
                            }
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, null,
                        tint = Color(0xFFA3A3A3), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(trRaw("Diga oi..."), color = Color(0xFFA3A3A3),
                        fontSize = 18.sp, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(10.dp))
                // Ações — web: flex items-center gap-2
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Curtir — p-1, heart w-5 #f87171 / #ff4949
                    Box(
                        Modifier.clickable { handleLike() }.padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Favorite, trRaw("Curtir"),
                            tint = if (isLiked) Color(0xFFFF4949) else Color(0xFFF87171),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    // Presente — w-10 h-10 rounded-full bg-[#e85d68]
                    // border-white/30, GiftIcon w-5 branco
                    Box(
                        Modifier.size(40.dp).clip(CircleShape)
                            .background(Color(0xFFE85D68))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .clickable { showGiftModal = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.CardGiftcard, trRaw("Presente"),
                            tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    // Chat privado — p-1 MessageIcon w-5 white/80 + dot vermelho
                    Box(
                        Modifier.clickable { openPrivateChatModal() }.padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Message, trRaw("Chat privado"),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp),
                        )
                        if (privateUnread > 0 || unreadChat > 0) {
                            Box(
                                Modifier.align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-6).dp)
                                    .size(8.dp)
                                    .clip(CircleShape).background(Color(0xFFEF4444))
                                    .border(1.dp, Color.Black, CircleShape),
                            )
                        }
                    }
                    // Roleta — w-8 h-8 rounded-full bg-amber-500/20, wheel w-5 amber-300
                    Box(
                        Modifier.size(32.dp).clip(CircleShape)
                            .background(Color(0x33F59E0B))
                            .clickable { showRoulette = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        RouletteIcon(Modifier.size(20.dp), Color(0xFFFCD34D))
                    }
                    // Ferramentas (só host) — w-8 h-8 bg-white/20, 3 dots w-5
                    if (isBroadcaster) {
                        Box(
                            Modifier.size(32.dp).clip(CircleShape)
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

    if (showUi && chatOpen) Row(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .height(52.dp)
            .background(Color.White)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

                chatFocusRequester.let { fr ->
                    LaunchedEffect(chatOpen) {
                        if (chatOpen) {
                            kotlinx.coroutines.delay(80)
                            runCatching { fr.requestFocus() }
                            // Mantém a última mensagem visível acima da barra/teclado.
                            runCatching { listState.animateScrollToItem(0) }
                        }
                    }
                }
                // Pill de input cinza — web: h-11 rounded-full bg-neutral-100
                Box(
                    Modifier.weight(1f).height(40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFFF5F5F5))
                        .border(1.dp, Color(0xFFE5E5E5), RoundedCornerShape(999.dp)),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(MAX_CHAT_TEXT_CHARS) },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF171717), fontSize = 14.sp,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onSend = { sendMessage() },
                        ),
                        modifier = Modifier.fillMaxWidth()
                            .focusRequester(chatFocusRequester)
                            .padding(horizontal = 16.dp),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (chatInput.isEmpty()) {
                                    Text(trRaw("Diga oi..."), color = Color(0xFF737373),
                                        fontSize = 14.sp)
                                }
                                inner()
                            }
                        },
                    )
                }
                Spacer(Modifier.width(8.dp))
                // Emoji/teclado — web: w-9 h-9 Smile / KeyboardIcon rose-500
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .clickable {
                            runCatching { chatFocusRequester.requestFocus() }
                            showEmojiPicker = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.EmojiEmotions, trRaw("Emojis"),
                        tint = Color(0xFF525252), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(6.dp))
                // Enviar — web: w-9 h-9 rose-500 / neutral-200, Send w-4
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .background(
                            if (chatInput.isNotBlank()) Color(0xFFF43F5E)
                            else Color(0xFFE5E5E5)
                        )
                        .clickable(enabled = chatInput.isNotBlank()) { sendMessage() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, trRaw("Enviar"),
                        tint = if (chatInput.isNotBlank()) Color.White
                               else Color(0xFFA3A3A3),
                        modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(6.dp))
                // Recolher — web: w-8 h-8 ChevronDown neutral-400
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .clickable { chatOpen = false; chatInput = ""; focusManager.clearFocus() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, trRaw("Fechar"),
                        tint = Color(0xFFA3A3A3), modifier = Modifier.size(16.dp))
                }
            }

    // Grade de emojis no topo da barra branca.
    if (showEmojiPicker && chatOpen) {
        Box(
            Modifier.fillMaxWidth()
                .padding(bottom = 52.dp + keyboardOffset)
        ) {
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                        .background(Color(0xFFF3F3F3))
                        .clickable { showEmojiPicker = false },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(trRaw("Emojis"), color = Color(0xFF374151), fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                }
                EmojiPicker(
                    onSelect = { emoji ->
                        chatInput = (chatInput + emoji).take(MAX_CHAT_TEXT_CHARS)
                        showEmojiPicker = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    }

    // ── Sub-seção: PinnedGiftsLayer ──
    @Composable
    fun BoxScope.PinnedGiftsLayer() {
    // 10. Presentes fixados — web: absolute bottom-96 right-3,
    // card bg-black/55 rounded-2xl c/ NOME EM CIMA + ícone 56dp,
    // círculo rosa #FC10B8 c/ ícone de fita embaixo. Máx 5.
    if (showUi && pinnedGifts.isNotEmpty() && !chatOpen) {
        Column(
            Modifier.align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 300.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pinnedGifts.take(5).forEach { (gift, label) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(
                        Modifier.clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            label.ifBlank { (gift["name"] ?: trRaw("Presente")).toString() },
                            color = Color.White, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 90.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                            val iconUrl = (gift["iconUrl"] ?: gift["imageUrl"]
                                ?: gift["icon"])?.toString()
                            if (!iconUrl.isNullOrBlank() &&
                                (iconUrl.startsWith("http") || iconUrl.startsWith("/"))) {
                                coil.compose.AsyncImage(
                                    model = iconUrl, contentDescription = null,
                                    modifier = Modifier.size(48.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                )
                            } else {
                                Text(
                                    (gift["icon"] ?: gift["emoji"] ?: "🎁").toString()
                                        .takeIf { it.length <= 4 } ?: "🎁",
                                    fontSize = 36.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    // Círculo rosa c/ ícone de fita (web svg bookmark w-3)
                    Box(
                        Modifier.size(24.dp).clip(CircleShape)
                            .background(Color(0xFFFC10B8)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Bookmark, null, tint = Color.White,
                            modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }

    }

    // ── Sub-seção: HeartsLayer ──
    @Composable
    fun BoxScope.HeartsLayer() {
    // 11. Corações flutuantes
    if (showUi) Box(
        Modifier.align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 140.dp)
            .size(0.dp),
    ) {
        floatingHearts.forEach { id ->
            FloatingHeart(key = id, onDone = { floatingHearts = floatingHearts - id })
        }
    }

    }

    // ── Sub-seção: EffectsLayer ──
    @Composable
    fun BoxScope.EffectsLayer() {
    // 12. Efeito de entrada VIP (web: JoinEffectOverlay — 1x ao conectar)
    // 📍 POSIÇÃO = a mesma do web (components/live/JoinEffectOverlay.tsx:
    //    "fixed inset-0 flex items-end justify-center pb-64px"): a faixa fica
    //    colada ACIMA da barra de digitação — não no meio nem no topo da tela.
    joinEffect?.let { (name, avatar, lvl) ->
        val entryBottom = (if (chatOpen) 48.dp + keyboardOffset else 64.dp)
        Box(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = entryBottom)
        ) {
            JoinEffectOverlay(
                userName = name,
                avatarUrl = avatar,
                level = lvl,
                onFinished = { joinEffect = null },
            )
        }
    }

    // 13. Convite ao vivo recebido (web: activeLiveInvite —
    // card central aceitar/recusar, respondToLiveInvite {inviteId,action})
    liveInvite?.let { inv ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { liveInvite = null }) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF214121F))
                    .border(1.dp, Color(0x99A855F7), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (inv["type"] == "call") trRaw("📞 Convite de chamada") else trRaw("🤝 Convite para live"),
                    color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    buildString {
                        append((inv["fromName"] ?: trRaw("Usuário")).toString())
                        append(if (inv["type"] == "call") trRaw(" convidou você para uma chamada")
                               else trRaw(" convidou você para a live"))
                    },
                    color = Color(0xFFD4D4D8), fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Recusar — web: bg-red-500
                    Box(
                        Modifier.weight(1f).height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444))
                            .clickable {
                                scope.launch {
                                    try {
                                        ApiClient.api.liveInviteRespond(
                                            mapOf(
                                                "inviteId" to (inv["inviteId"] ?: ""),
                                                "action" to "declined",
                                            )
                                        )
                                    } catch (_: Exception) {}
                                    liveInvite = null
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(trRaw("Recusar"), color = Color.White,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    // Aceitar — web: bg-green-500
                    Box(
                        Modifier.weight(1f).height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF22C55E))
                            .clickable {
                                scope.launch {
                                    try {
                                        ApiClient.api.liveInviteRespond(
                                            mapOf(
                                                "inviteId" to (inv["inviteId"] ?: ""),
                                                "action" to "accepted",
                                            )
                                        )
                                    } catch (_: Exception) {}
                                    liveInvite = null
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(trRaw("Aceitar"), color = Color.White,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    }

    // ── Sub-seção: ModalsLayer ──
    @Composable
    fun BoxScope.ModalsLayer() {
    // Toast
    ToastHost(toast, modifier = Modifier.align(Alignment.TopCenter).padding(top = 180.dp))

    // ═══ Modais ════════════════════════════════════════════════
    // Web: OnlineUsersModal busca getStreamOnlineUsers(streamId) ao abrir
    LaunchedEffect(showOnlineUsers) {
        if (showOnlineUsers) {
            try { onlineUsers = ApiClient.api.getStreamOnlineUsers(streamId) } catch (_: Exception) {}
        }
    }
    if (showOnlineUsers) OnlineUsersModal(
        users = onlineUsers.map { m ->
            OnlineUserItem(
                id = (m["userId"] ?: m["id"] ?: "").toString(),
                name = (m["name"] ?: m["username"] ?: "").toString(),
                avatarUrl = (m["avatarUrl"] ?: m["avatar"] ?: "").toString(),
                frameId = run {
                    val f = (m["activeFrameId"] ?: m["avatarFrameId"] ?: m["frameId"]?.toString())?.toString()
                    f?.takeIf { it.isNotBlank() }.orEmpty()
                },
                level = (m["level"] as? Number)?.toInt() ?: 1,
                value = (m["value"] as? Number)?.toInt() 
                    ?: (m["diamonds"] as? Number)?.toInt() 
                    ?: (m["coins"] as? Number)?.toInt() 
                    ?: (m["totalCoins"] as? Number)?.toInt() 
                    ?: (m["contribution"] as? Number)?.toInt() ?: 0,
                quality = (m["quality"] as? Number)?.toInt() ?: 0,
            )
        },
        moderatorIds = moderatorIds.toList(),
        onClose = { showOnlineUsers = false },
        onSelectUser = { u ->
            showOnlineUsers = false
            if (u.id.isNotBlank()) onOpenProfile(u.id)
        },
    )

    // Réplica fiel do ToolsModal.tsx (bottom sheet #131124, seções do host/
    // espectador, toggles de mic/som/auto-follow/convite, plaquinha, presentes)
    StreamToolsModal(
        visible = showTools,
        onClose = { showTools = false },
        isHost = isBroadcaster,
        gifts = gifts,
        pinnedGifts = pinnedGifts,
        micMuted = micMuted,
        soundMuted = soundMuted,
        isModerationActive = isModerationMode,
        autoFollowEnabled = autoFollowEnabled,
        autoInviteEnabled = autoInviteEnabled,
        rouletteNotify = rouletteNotify,
        hostNoticeText = hostNoticeText,
        hostNoticeActive = hostNoticeActive,
        onToggleMic = { handleToggleMic() },
        onToggleSound = { handleToggleSound() },
        onToggleModeration = { isModerationMode = !isModerationMode },
        onToggleAutoFollow = { handleToggleAutoFollow() },
        onToggleAutoInvite = { handleToggleAutoInvite() },
        onToggleRouletteNotify = { toggleRouletteNotify() },
        onCoHost = { showTools = false; inviteMode = InviteMode.COHOST },
        onBattle = { showTools = false; inviteMode = InviteMode.BATTLE },
        onCall = { showTools = false; inviteMode = InviteMode.CALL },
        onInvite = { showTools = false; inviteMode = InviteMode.COHOST },
        onBeauty = { showTools = false; showBeauty = true },
        onClarity = { showTools = false; showResolution = true },
        // Web: onOpenPrivateChat abre o privado COM O HOST da live
        onPrivateChat = {
            showTools = false
            openPrivateChatModal()
        },
        onTranslation = { showTools = false; showTranslationSettings = true },
        onShare = { handleShareLive() },
        onHostNoticeToggle = { active ->
            handleSaveHostNotice(hostNoticeText, active)
        },
        onHostNoticeSave = { text ->
            handleSaveHostNotice(text, hostNoticeActive)
        },
        onHostNoticeTextChange = { hostNoticeText = it.take(140) },
        onSavePinnedGifts = { entries -> pinnedGifts = entries },
        onSwitchCamera = {
            // No LiveKit a troca de câmera é feita trocando a track local;
            // por ora avisa que não está disponível no caminho ao vivo.
            toast = ToastData(
                trRaw("Troca de câmera não disponível na transmissão LiveKit."),
                ToastType.INFO,
            )
        },
        onToast = { msg, type -> toast = ToastData(msg, type) },
        onReport = {
            showToast(trRaw("Denúncia enviada. Obrigado pelo feedback!"), ToastType.SUCCESS)
        },
        onHelp = {
            showToast(trRaw("Central de ajuda: livego.lat/ajuda"), ToastType.INFO)
        },
    )
    com.livego.app.ui.screens.TranslationSettingsModal(
        isOpen = showTranslationSettings,
        prefs = com.livego.app.ui.screens.TranslationPrefs(
            subtitles = translationPrefs.subtitles,
            chat = translationPrefs.chat,
            lang = translationPrefs.lang,
            sourceLang = translationPrefs.sourceLang,
        ),
        onClose = { showTranslationSettings = false },
        onPrefsChange = { p ->
            translationPrefs = com.livego.app.services.TranslationPrefsStore.patch(
                subtitles = p.subtitles,
                chat = p.chat,
                lang = p.lang,
                sourceLang = p.sourceLang,
            )
        },
    )

    if (showBeauty) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { showBeauty = false }
            )
            com.livego.app.ui.screens.live.BeautyEffectsPanel(
                onClose = { showBeauty = false },
                onParamsChange = { params ->
                    // Efeitos de beleza via LiveKit ainda não ligados (o
                    // mixer de SRS foi removido). Sem previsão de uso aqui.
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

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
            onInviteSent = { u -> toast = ToastData(trRaw("Convite enviado para ${u.name}"), ToastType.SUCCESS) },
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
        isBroadcaster = isBroadcaster,
        isVIP = user?.isVIP == true,
        currentUserId = user?.id ?: "",
        currentUserName = user?.name ?: "",
        onRecharge = { showGiftModal = false; onOpenWallet() },
        onOpenVIPCenter = onOpenVIPCenter,
    )

    ContributionRankingModal(
        visible = showRanking,
        onClose = { showRanking = false },
        liveRanking = liveRanking,
        currentUser = user,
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
        isPK = false,
        onConfirm = {
            scope.launch {
                try { ApiClient.api.endStream(streamId) } catch (_: Exception) {}
                // Avisa o backend LiveKit para encerrar o registro da sala.
                val uid = user?.id
                val roomName = lkRoom?.name
                if (uid != null && roomName != null) {
                    runCatching { LiveKitTokenClient.stop(uid, roomName) }
                }
                onBack()
            }
        },
        onCancel = { showEndConfirm = false },
    )

    userActionUser?.let { u ->
        // Réplica fiel do UserActionModal.tsx (painel flutuante s/ escurecer)
        StreamUserActionModal(
            user = u,
            currentUser = user,
            streamerId = streamInfo?.hostId ?: streamInfo?.id ?: "",
            isBroadcaster = isBroadcaster,
            moderatorIds = moderatorIds,
            mutedIds = mutedIds,
            onClose = { userActionUser = null },
            onViewProfile = { uid -> userActionUser = null; onOpenProfile(uid) },
            onMention = { name ->
                        chatInput = (chatInput + "@$name ").take(MAX_CHAT_TEXT_CHARS)
                chatOpen = true
                userActionUser = null
            },
            onMakeModerator = { handleMakeModerator(u); userActionUser = null },
            onKick = { handleKickUser(u); userActionUser = null },
            onMute = { handleMuteUser(u); userActionUser = null },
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
                        // Web: api.respondToLiveInvite → POST /api/live/invite/respond {inviteId, action}
                        val inviteId = (inv["id"] ?: inv["_id"] ?: inv["inviteId"] ?: inv["invite_id"] ?: "").toString()
                        ApiClient.api.liveInviteRespond(
                            mapOf("inviteId" to inviteId, "action" to "accepted")
                        )
                    } catch (_: Exception) {}
                    pkInvite = null
                }
            },
            onReject = {
                scope.launch {
                    try {
                        val inviteId = (inv["id"] ?: inv["_id"] ?: inv["inviteId"] ?: inv["invite_id"] ?: "").toString()
                        ApiClient.api.liveInviteRespond(
                            mapOf("inviteId" to inviteId, "action" to "declined")
                        )
                    } catch (_: Exception) {}
                    pkInvite = null
                }
            },
        )
    }

    // ── UI ─────────────────────────────────────────────────────────
    // Fecha a função local ModalsLayer() ANTES da UI raiz. Sem este `}` a
    // composição inteira (vídeo, header, chat, modais) fica presa dentro de
    // ModalsLayer(), que nunca é chamada no nível superior → tela preta.
    }
    androidx.activity.compose.BackHandler(enabled = chatModalPartnerId != null || privateChatListOpen) {
        if (chatModalPartnerId != null) {
            chatModalPartnerId = null
        } else {
            privateChatListOpen = false
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {

        VideoLayer()
        PkBannerLayer()
        PrivateAgeLayers()
        GiftAnimLayer()
        HeaderLayer()
        ChatLayer()
        PinnedGiftsLayer()
        HeartsLayer()
        EffectsLayer()
        ModalsLayer()

        if (privateChatListOpen) {
            Box(
                Modifier.fillMaxSize().clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
            ) {
                com.livego.app.ui.screens.PrivateChatModal(
                    isOpen = true,
                    conversations = privateConversations,
                    onClose = { privateChatListOpen = false },
                    onStartChat = { friend ->
                        privateChatListOpen = false
                        if (friend.id.isNotBlank()) chatModalPartnerId = friend.id
                    },
                )
            }
        }

        chatModalPartnerId?.let { partnerId ->
            Box(
                Modifier.fillMaxSize()
                    .background(Color(0xFF131317))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
            ) {
                com.livego.app.ui.messages.ChatScreen(
                    partnerId = partnerId,
                    onBack = { chatModalPartnerId = null },
                    onOpenProfile = onOpenProfile,
                    onOpenLive = { uid ->
                        if (uid == hostUser?.id || uid == streamInfo?.hostId) {
                            chatModalPartnerId = null
                        } else {
                            onOpenProfile(uid)
                        }
                    },
                )
            }
        }
    }
}

private fun formatPrivateConvoTime(value: Any?): String {
    val raw = value?.toString()?.trim().orEmpty()
    if (raw.isEmpty()) return ""
    return try {
        val ms = when (value) {
            is Number -> value.toLong()
            else -> raw.toLongOrNull() ?: run {
                val iso = if (raw.contains('T')) raw else raw.replace(' ', 'T')
                val withZone = if (iso.contains('Z') || iso.substringAfter('T').any { it == '+' || it == '-' }) iso else "${iso}Z"
                java.time.Instant.parse(withZone.take(25)).toEpochMilli()
            }
        }
        val cal = java.util.Calendar.getInstance().apply { time = java.util.Date(ms) }
        val today = java.util.Calendar.getInstance()
        if (cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) &&
            cal.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR)
        ) {
            java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(cal.time)
        } else {
            java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault()).format(cal.time)
        }
    } catch (_: Exception) {
        raw.take(16)
    }
}

// ── Item de chat — replica ChatMessage/EntryChatMessage/CaptionChatMessage/
//    HostNoticePlaque do web (components/live/*.tsx) ──────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StreamChatItem(
    msg: ChatMessage,
    isBroadcaster: Boolean,
    currentUser: User?,
    streamerName: String,
    onUserClick: (String) -> Unit,
    onModerationClick: (ChatMessage) -> Unit,
    onFollowUser: (String) -> Unit = {},
    onBanViolator: (ChatMessage) -> Unit = {},
) {
    when {
        // 🚨 Violação de live (captura de tela) — bolha vermelha + ban p/ host
        !msg.violationUserId.isNullOrBlank() -> {
            if (!isBroadcaster) return
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Row(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(Color(0xB91F0B14))
                        .border(1.dp, Color(0x66EF4444), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("⚠️", fontSize = 12.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        msg.message ?: trRaw("${msg.violationUserName ?: msg.violationUserId} violou as regras"),
                        color = Color(0xFFFECACA), fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        trRaw("Banir"),
                        color = Color.White, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFDC2626))
                            .clickable { onBanViolator(msg) }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // Entrada na sala — web: EntryChatMessage (components/live/EntryChatMessage.tsx)
        msg.type == "entry" -> {
            if (!isBroadcaster && msg.userId != currentUser?.id) return
            val cur = currentUser ?: return
            val entryUser = User(
                id = msg.userId ?: "",
                name = msg.user ?: trRaw("Alguém"),
                avatarUrl = msg.avatarUrl.ifBlank { msg.avatar },
                avatar = msg.avatar.ifBlank { msg.avatarUrl },
                level = msg.level ?: 1,
                gender = msg.gender,
                age = msg.age,
                activeBubbleId = msg.activeBubbleId,
                activeFrameId = msg.activeFrameId,
            )
            EntryChatMessage(
                user = entryUser,
                currentUser = cur,
                onClick = { u -> onUserClick(u.id) },
                onFollow = { u -> onFollowUser(u.id) },
                isFollowed = false,
                isBroadcaster = isBroadcaster,
                isModerator = msg.isModerator == true,
                onModerationClick = if (isBroadcaster) ({ u -> onModerationClick(msg) }) else null,
            )
        }

        // Sistema — web: 3 variantes (roleta dourada / roxo presentes / âmbar)
        msg.user == "Sistema" || msg.type == "system" -> {
            val text = msg.message ?: msg.text ?: ""
            if (text.isBlank()) return
            val isRoulette = msg.isRoulette == true || text.contains("girou a roleta")
            val isPurple = !isRoulette && (
                text.contains("enviou") || text.contains("moedas") ||
                text.contains("moeda") || text.contains("presente") ||
                text.contains("Sent a") || text.contains("Enviou")
            )
            when {
                // 🎡 Prêmio da roleta — bg-yellow-500/30 border-2 yellow-400/60
                isRoulette -> {
                    Box(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text, color = Color(0xFFFEF9C3), fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.widthIn(max = 320.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x4DEAB308))
                                .border(2.dp, Color(0x99FACC15), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                isPurple -> SystemPill(
                    labelColor = Color(0xFFC084FC), textColor = Color(0xFFF3E8FF),
                    bg = Color(0x663B0764), border = Color(0x66A855F7), text = text,
                )
                else -> SystemPill(
                    labelColor = Color(0xFFFBBF24), textColor = Color(0xFFFEF3C7),
                    bg = Color(0x66451A03), border = Color(0x66F59E0B), text = text,
                )
            }
        }

        // Legenda ao vivo — web: CaptionChatMessage (pílula ciano/roxa,
        // flag + "user:" cyan-300 + texto cyan-50 itálico)
        msg.isCaption == true -> {
            val interim = msg.isInterim == true
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.widthIn(max = 300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0x9932414E), Color(0x99314056))
                            )
                        )
                        .border(1.dp, Color(0x4D22D3EE), RoundedCornerShape(16.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🎙️", fontSize = 10.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("${msg.user ?: trRaw("Legenda")}:", color = Color(0xFF67E8F9),
                        fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        msg.message ?: msg.text ?: "",
                        color = Color(0xFFECFEFF), fontSize = 11.sp,
                        fontWeight = FontWeight.Medium, fontStyle = FontStyle.Italic,
                        softWrap = true,
                        modifier = Modifier.weight(1f, fill = false)
                            .graphicsLayer { alpha = if (interim) 0.6f else 1f },
                    )
                }
            }
        }

        // Follow — web: FollowChatMessage (msg.followedUser pode não vir;
        // renderiza msg.message quando presente)
        msg.type == "follow" -> {
            val text = msg.message ?: msg.text
            if (text.isNullOrBlank()) return
            SystemPill(
                labelColor = Color(0xFFFBBF24), textColor = Color(0xFFFEF3C7),
                bg = Color(0x66451A03), border = Color(0x66F59E0B), text = text,
                prefix = null,
            )
        }

        // Mensagem de chat normal — web ChatMessage.tsx:
        // balão FIXO w-[260px] h-[52px] max-w-[80%] rounded-2xl bg-black/45
        // border-white/5, avatar 16px, nome #f59e0b 11.5px bold, Adm badge
        // gradiente, LevelPill slate, AgeBadge, texto branco 11px semibold.
        else -> {
            val isSelf = currentUser?.id == msg.userId ||
                currentUser?.name == msg.user ||
                currentUser?.username == msg.username
            val canModerate = isBroadcaster && !isSelf && msg.user != streamerName
            // "Quadro de boia" (bolha equipada) — antes só na entrada; agora
            // também quando você envia a mensagem.
            val bubble = com.livego.app.ui.screens.live.BUBBLE_THEMES[msg.activeBubbleId]
            val showFollow = !isBroadcaster && !isSelf &&
                msg.userId?.isNotBlank() == true && msg.user != streamerName
            // Tradução (ícone 'A') — paridade com EntryChatMessage / ChatMessage web.
            val scope = rememberCoroutineScope()
            var showTranslated by remember(msg.id) { mutableStateOf(false) }
            var translatedText by remember(msg.id) { mutableStateOf<String?>(null) }
            var translating by remember(msg.id) { mutableStateOf(false) }
            val rawMsg = limitChatText(msg.message ?: msg.text ?: "")
            val displayedMsg = limitChatText(if (showTranslated && translatedText != null) translatedText ?: rawMsg else rawMsg)
            val canTranslate = rawMsg.isNotBlank()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    Modifier.widthIn(max = 260.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (bubble != null) Modifier.shadow(
                                8.dp, RoundedCornerShape(16.dp),
                                ambientColor = bubble.border, spotColor = bubble.border,
                            ) else Modifier
                        )
                        .background(
                            if (bubble != null) Brush.linearGradient(bubble.bg)
                            else Brush.linearGradient(
                                listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.45f))
                            )
                        )
                        .border(
                            if (bubble != null) 2.dp else 1.dp,
                            bubble?.border ?: Color.White.copy(alpha = 0.05f),
                            RoundedCornerShape(16.dp),
                        )
                        .clickable { onUserClick(msg.userId ?: "") }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        // Avatar 16dp (web: w-4 h-4 rounded-full)
                        if (!msg.avatarUrl.isNullOrBlank() || !msg.avatar.isNullOrBlank()) {
                            UserAvatarUrl(msg.avatarUrl.ifBlank { msg.avatar }, msg.user, size = 16.dp)
                        }
                        // Ícone 'A' de tradução (ao lado do avatar) — paridade web.
                        if (canTranslate) {
                            val active = showTranslated && translatedText != null
                            Box(
                                Modifier.size(18.dp).clip(CircleShape)
                                    .background(Color(0xFFA855F7).copy(alpha = if (active) 0.4f else 0.25f))
                                    .border(2.dp, Color(0xFFA855F7).copy(alpha = if (active) 1f else 0.6f), CircleShape)
                                    .clickable {
                                        if (showTranslated) showTranslated = false
                                        else if (translatedText != null) showTranslated = true
                                        else {
                                            translating = true
                                            scope.launch {
                                                val res = com.livego.app.services.translateText(rawMsg, trRaw("pt"))
                                                translating = false
                                                if (res != null) { translatedText = res; showTranslated = true }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (translating) "…" else "A", color = Color(0xFFE9D5FF), fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        // Nome dourado — clique = moderação (host) ou perfil
                        Text(
                            "${msg.user ?: "?"}:",
                            color = Color(0xFFF59E0B), fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                if (canModerate) onModerationClick(msg)
                                else onUserClick(msg.userId ?: "")
                            },
                        )
                        // Badge Adm — gradiente blue→indigo→purple, 6-7px
                        if (msg.isModerator == true) {
                            Box(
                                Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(Brush.horizontalGradient(
                                        listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFFA855F7))
                                    ))
                                    .padding(horizontal = 3.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(trRaw("Adm"), color = Color.White, fontSize = 6.sp,
                                    fontWeight = FontWeight.Black)
                            }
                        }
                        LevelPill(msg.level ?: 1)
                        msg.age?.let { AgeBadge(msg.gender, it) }
                        // Follow "+" — web: onFollow p/ viewers (não self/host)
                        if (showFollow) {
                            Box(
                                Modifier.size(16.dp).clip(CircleShape)
                                    .background(Color(0xFFA855F7))
                                    .clickable { onFollowUser(msg.userId ?: "") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("+", color = Color.White, fontSize = 10.sp,
                                    fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    // Texto da mensagem — fora do FlowRow para não ser cortado
                    // quando a linha de badges é longa.
                    Text(
                        displayedMsg,
                        color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        softWrap = true,
                        fontStyle = if (showTranslated) FontStyle.Italic
                                   else if (msg.isInterim == true) FontStyle.Italic
                                   else FontStyle.Normal,
                    )
                }
            }
        }
    }
}

/** Balão de sistema "Sistema:" + texto — variantes roxa (presentes/moedas)
 *  e âmbar (genérico), igual ao ChatMessage.tsx do web. */
@Composable
internal fun SystemPill(
    labelColor: Color,
    textColor: Color,
    bg: Color,
    border: Color,
    text: String,
    prefix: String? = trRaw("Sistema:"),
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Row(
            Modifier.widthIn(max = 280.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            if (prefix != null) {
                Text(prefix, color = labelColor, fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(4.dp))
            }
            Text(text, color = textColor, fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold, softWrap = true,
                modifier = Modifier.weight(1f, fill = false))
        }
    }
}

/** Ícone de sinal AO VIVO — web: svg de ondas c/ animate-pulse. */
@Composable
internal fun LiveSignalIcon() {
    val transition = rememberInfiniteTransition(label = "livePulse")
    val alpha by transition.animateFloat(
        initialValue = 0.55f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "livePulseA",
    )
    Canvas(Modifier.size(14.dp).graphicsLayer { this.alpha = alpha }) {
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        val dotX = size.width / 2f
        val dotY = size.height * 0.82f
        // 3 arcos de sinal (wifi) brancos saindo do ponto inferior
        for (i in 1..3) {
            val r = size.height * 0.30f * i
            drawArc(
                color = Color.White,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(dotX - r, dotY - r),
                size = Size(r * 2, r * 2),
                style = stroke,
            )
        }
        drawCircle(Color.White, radius = 1.6.dp.toPx(), center = Offset(dotX, dotY))
    }
}

// ── Sub-componentes de chat ──────────────────────────────────────────
@Composable
internal fun LevelPill(level: Int) {
    // Web: bg-slate-500 border-slate-300 text-[9.5px] font-black h-[15px]
    Box(
        Modifier.height(15.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF64748B))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(trRaw("Lvl. $level"), color = Color.White, fontSize = 9.sp,
            fontWeight = FontWeight.Black)
    }
}

@Composable
internal fun VerifiedBadge() {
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
internal fun RouletteIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFFFCD34D)) {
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
internal fun FloatingHeart(key: Int, onDone: () -> Unit) {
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
            Text(trRaw("Verificação etária"), color = Color.White,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("Para assistir a este conteúdo, confirme que você tem 18 anos ou mais."),
                color = MutedTxt, fontSize = 14.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onVerified,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD00FF)),
            ) {
                Text(trRaw("Confirmar — tenho 18+"), color = Color.White,
                    fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onExit) {
                Text(trRaw("Sair"), color = MutedTxt)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamUserActionModal — réplica fiel de components/UserActionModal.tsx
// Painel flutuante 240dp sobre overlay TRANSPARENTE (o vídeo continua
// visível ao redor — igual ao web, sem escurecer a tela).
// ════════════════════════════════════════════════════════════════════
@Composable
internal fun BoxScope.StreamUserActionModal(
    user: User,
    currentUser: User?,
    streamerId: String,
    isBroadcaster: Boolean,
    moderatorIds: Set<String>,
    mutedIds: Set<String>,
    // Web: canManageModerators é separado de canModerate — só o host promove ADM.
    canManageModerators: Boolean = isBroadcaster,
    onClose: () -> Unit,
    onViewProfile: (String) -> Unit,
    onMention: (String) -> Unit,
    onMakeModerator: () -> Unit,
    onKick: () -> Unit,
    onMute: () -> Unit,
) {
    // ── Permissões — MESMA lógica do web ──────────────────────────
    val ownerIds = setOf("adriano", "98501723", ":98501723")
    val isAppOwner = user.id in ownerIds
    val isStreamer = user.id == streamerId || isAppOwner
    val canModEffective = isBroadcaster || currentUser?.id in moderatorIds
    val canManageMods = canManageModerators && !isStreamer && !isAppOwner
    val canModThisUser = canModEffective && !isAppOwner && !isStreamer
    val canKick = canModThisUser
    val canMute = canKick
    val isAlreadyModerator = user.id in moderatorIds
    val isMuted = user.id in mutedIds
    val displayLevel = if (isAppOwner) (user.level.takeIf { it > 0 } ?: 5)
        else (user.level.takeIf { it > 0 } ?: 1)

    Box(
        Modifier.fillMaxSize()
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.width(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xE61A1A24))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                .padding(16.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar com anel roxo brilhante (web: border-purple-500/80 + glow)
            Box(
                Modifier.size(64.dp)
                    .border(3.dp, Color(0xCC8B5CF6), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(Color.Black),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatarUrl(
                        user.avatarUrl.ifBlank { user.avatar }, user.name,
                        modifier = Modifier.size(56.dp).clip(CircleShape),
                        size = 56.dp,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                user.name ?: user.username ?: trRaw("usuário"),
                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                "@${user.id}", color = Color(0xFF71717A), fontSize = 10.sp,
                fontFamily = FontFamily.Monospace, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))

            // Stats box — web: bg-white/[0.02] border-white/[0.04] rounded-xl
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.02f))
                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModalStatRow(trRaw("Nível")) { ModalLevelBadge(displayLevel) }
                ModalStatRow(trRaw("Seguidores")) {
                    Text("${user.fans}", color = Color(0xFFE4E4E7),
                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                ModalStatRow(trRaw("Função")) {
                    when {
                        isStreamer -> Box(
                            Modifier.clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF26E3FF))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(trRaw("HOST"), color = Color(0xFF09090B), fontSize = 9.sp,
                                fontWeight = FontWeight.Black)
                        }
                        isAlreadyModerator -> Box(
                            Modifier.clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF9333EA))
                                    )
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(trRaw("ADM"), color = Color.White, fontSize = 9.sp,
                                fontWeight = FontWeight.Black)
                        }
                        else -> Text(trRaw("Usuário"), color = Color(0xFFD4D4D8),
                            fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
                ModalStatRow(trRaw("Emblemas")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        ModalLevelBadge(displayLevel)
                        if (user.isVIP == true) Box(
                            Modifier.clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                                    )
                                )
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        ) {
                            Text(trRaw("VIP"), color = Color(0xFF09090B), fontSize = 8.sp,
                                fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Grid 2x2 + botao full-width — web: grid-cols-2 gap-2.5
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModalGridButton("👤", trRaw("Ver perfil"), Modifier.weight(1f)) {
                        onViewProfile(user.id)
                    }
                    ModalGridButton("@", trRaw("Mencionar"), Modifier.weight(1f)) {
                        onMention(user.name ?: user.username ?: user.id)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Colocar como Administrador — só o host (canManageMods)
                    ModalGridButton(
                        if (isAlreadyModerator) "⭐" else "🌟",
                        if (isAlreadyModerator) trRaw("Remover admin") else trRaw("Tornar admin"),
                        Modifier.weight(1f),
                        enabled = canManageMods,
                        accent = if (isAlreadyModerator) Color(0xFFC084FC)
                            else Color(0xFFFBBF24),
                    ) { onMakeModerator() }
                    // Silenciar / Reativar — canMute
                    ModalGridButton(
                        if (isMuted) "🎙️" else "🔇",
                        if (isMuted) trRaw("Reativar voz") else trRaw("Silenciar"),
                        Modifier.weight(1f),
                        enabled = canMute,
                        accent = if (isMuted) Color(0xFF34D399) else Color(0xFFFBBF24),
                    ) { onMute() }
                }
                // Host ou Expulsar (full width) — web: kickButton
                val isProtected = isAppOwner || isStreamer
                Box(
                    Modifier.fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.03f))
                        .then(
                            if (!isProtected && canKick)
                                Modifier.clickable { onKick() }
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isProtected) "🛡️" else "🚫",
                            fontSize = 16.sp)
                        Text(
                            if (isProtected) trRaw("Host") else trRaw("Expulsar"),
                            color = Color(0xFFD4D4D8), fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ModalStatRow(label: String, content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFFA1A1AA), fontSize = 10.sp,
            fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        content()
    }
}

/** LevelBadge do modal — gradiente por tier (web: prata/bronze/ouro/rose). */
@Composable
internal fun ModalLevelBadge(level: Int) {
    val (from, to, text) = when {
        level >= 41 -> Triple(Color(0xFFFFE4E6), Color(0xFF9F1239), Color.White)
        level >= 21 -> Triple(Color(0xFFFFFBEB), Color(0xFF78350F), Color.White)
        level >= 11 -> Triple(Color(0xFFFFEDD5), Color(0xFF7C2D12), Color.White)
        else -> Triple(Color(0xFFF3F4F6), Color(0xFFD1D5DB), Color(0xFF374151))
    }
    Box(
        Modifier.height(18.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(listOf(from, to)))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(trRaw("Lvl. $level"), color = text, fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
internal fun ModalGridButton(
    icon: String, label: String, modifier: Modifier = Modifier,
    enabled: Boolean = true, accent: Color? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier.height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.01f), RoundedCornerShape(12.dp))
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(icon, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            label, fontSize = 10.sp,
            fontWeight = if (accent != null) FontWeight.Bold else FontWeight.Medium,
            color = accent ?: Color(0xFFD4D4D8),
            maxLines = 1,
        )
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamToolsModal — réplica fiel de components/ToolsModal.tsx
// Bottom sheet bg-[#131124] rounded-t-3xl sobre overlay transparente.
// Host: Plaquinha → Interação → Conversa por Vídeo → Âncora → Presentes.
// Espectador: Ações do Espectador. Ícones = mesmos SVGs do web (ToolIcons).
// ════════════════════════════════════════════════════════════════════
internal const val MAX_PINNED_GIFTS = 5

internal data class ToolItem(
    val icon: ImageVector? = null,
    val label: String,
    val hasDot: Boolean = false,
    val isActive: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** Pedido de participação por vídeo (web: ParticipationRequest). */
internal data class ToolParticipationRequest(
    val invitationId: String,
    val guestName: String,
    val guestAvatar: String? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StreamToolsModal(
    visible: Boolean,
    onClose: () -> Unit,
    isHost: Boolean,
    gifts: List<Map<String, Any?>>,
    pinnedGifts: List<Pair<Map<String, Any?>, String>>,
    micMuted: Boolean,
    soundMuted: Boolean,
    isModerationActive: Boolean,
    autoFollowEnabled: Boolean,
    autoInviteEnabled: Boolean,
    rouletteNotify: Boolean,
    hostNoticeText: String,
    hostNoticeActive: Boolean,
    onToggleMic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleModeration: () -> Unit,
    onToggleAutoFollow: () -> Unit,
    onToggleAutoInvite: () -> Unit,
    onToggleRouletteNotify: () -> Unit,
    onCoHost: () -> Unit,
    onBattle: () -> Unit,
    onCall: () -> Unit,
    onInvite: () -> Unit,
    onBeauty: () -> Unit,
    onClarity: () -> Unit,
    onPrivateChat: () -> Unit,
    onTranslation: () -> Unit,
    onShare: () -> Unit,
    onHostNoticeToggle: (Boolean) -> Unit,
    onHostNoticeSave: (String) -> Unit,
    onHostNoticeTextChange: (String) -> Unit,
    onSavePinnedGifts: (List<Pair<Map<String, Any?>, String>>) -> Unit,
    onReport: () -> Unit,
    onHelp: () -> Unit,
    isPKBattleActive: Boolean = false,
    onEndPKBattle: (() -> Unit)? = null,
    // Trocar câmera (web: streamPublishService.switchCamera) — null = não publica
    onSwitchCamera: (() -> Unit)? = null,
    // Toasts do web (noticeOn, pinnedSaved, cameraOk…)
    onToast: ((String, ToastType) -> Unit)? = null,
    // Conversa por vídeo (web: participationRequests / activeParticipantName)
    participationRequests: List<ToolParticipationRequest> = emptyList(),
    activeParticipantName: String? = null,
    onAcceptParticipation: ((String) -> Unit)? = null,
    onRejectParticipation: ((String) -> Unit)? = null,
    onRemoveParticipant: (() -> Unit)? = null,
    onRequestParticipation: (() -> Unit)? = null,
    isParticipationActive: Boolean = false,
    participationLabel: String = "",
) {
    if (!visible) return

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    // Seleção local de presentes para fixar (web: selectedPinnedGifts)
    var selGifts by remember { mutableStateOf<List<Pair<Map<String, Any?>, String>>>(emptyList()) }
    LaunchedEffect(visible, pinnedGifts) {
        if (visible) selGifts = pinnedGifts.toList()
    }

    fun giftKey(g: Map<String, Any?>) =
        (g["id"] ?: g["_id"] ?: g["name"] ?: "").toString()
    fun giftName(g: Map<String, Any?>) = (g["name"] ?: trRaw("Presente")).toString()
    fun giftIcon(g: Map<String, Any?>): String {
        val ic = (g["icon"] ?: g["emoji"] ?: "").toString()
        return ic.ifBlank { "🎁" }
    }
    fun isSel(g: Map<String, Any?>) = selGifts.any { giftKey(it.first) == giftKey(g) }
    fun isPin(g: Map<String, Any?>) = pinnedGifts.any { giftKey(it.first) == giftKey(g) }
    fun toast(type: ToastType, msg: String) { onToast?.invoke(msg, type) }

    // Web: handleToggleHostNotice — só ativa com texto
    fun toggleHostNotice() {
        val next = !hostNoticeActive
        if (next && hostNoticeText.isBlank()) {
            toast(ToastType.ERROR, trRaw("Digite o texto da plaquinha antes de ativar."))
            return
        }
        onHostNoticeToggle(next)
        toast(if (next) ToastType.SUCCESS else ToastType.INFO,
            if (next) trRaw("Plaquinha ativada no chat!") else trRaw("Plaquinha desativada."))
    }

    // Web: handleSaveHostNoticeText
    fun saveHostNotice() {
        val trimmed = hostNoticeText.trim()
        if (trimmed.isEmpty()) {
            toast(ToastType.ERROR, trRaw("Digite o texto da plaquinha primeiro."))
            return
        }
        onHostNoticeSave(trimmed)
        toast(ToastType.SUCCESS, trRaw("Texto da plaquinha salvo!"))
    }

    // Web: handleToggleGift
    fun toggleGift(g: Map<String, Any?>) {
        selGifts = when {
            isSel(g) -> selGifts.filter { giftKey(it.first) != giftKey(g) }
            selGifts.size < MAX_PINNED_GIFTS -> selGifts + (g to giftName(g))
            else -> {
                toast(ToastType.ERROR, trRaw("Limite de $MAX_PINNED_GIFTS presentes fixados atingido."))
                selGifts
            }
        }
    }

    // Web: handleSavePinnedGifts
    fun savePinnedGifts() {
        if (selGifts.isEmpty()) {
            toast(ToastType.ERROR, trRaw("Selecione ao menos um presente para fixar na tela."))
            return
        }
        val normalized = selGifts.map { (g, label) ->
            g to label.trim().ifBlank { giftName(g) }
        }
        onSavePinnedGifts(normalized)
        toast(ToastType.SUCCESS, trRaw("${normalized.size} presente(s) fixado(s) na tela!"))
        onClose()
    }

    // Web: handleRemovePinnedGifts
    fun removePinnedGifts() {
        onSavePinnedGifts(emptyList())
        selGifts = emptyList()
        toast(ToastType.INFO, trRaw("Presentes fixados removidos da tela."))
        onClose()
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sheetMaxHeight = maxHeight * 0.88f
        // web: fixed inset-0 + painel max-h-[88vh]
        Box(
            Modifier.fillMaxSize().clickable(onClick = onClose),
            contentAlignment = Alignment.BottomCenter,
        ) {
        Box(
            Modifier.fillMaxWidth()
                .heightIn(max = sheetMaxHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clickable(enabled = false) {},
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // ── Header: "Ferramentas" + X ───────────────────────
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(trRaw("Ferramentas"), color = Color.White, fontSize = 20.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) {
                        CloseIcon(Modifier.size(20.dp), tint = Color(0xFFD1D5DB))
                    }
                }

                if (isHost) {
                    // ── 1. Placa de Notificação ─────────────────────
                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.15f),
                                RoundedCornerShape(22.dp))
                            .padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(36.dp).clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFA855F7))
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(ToolIcons.Sign, null, tint = Color.White,
                                    modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(trRaw("Placa de Notificação"), color = Color.White,
                                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (hostNoticeActive) trRaw("● Ativa no Chat") else trRaw("Desativada"),
                                    color = if (hostNoticeActive) Color(0xFF34D399)
                                        else Color(0xFF6B7280),
                                    fontSize = 10.sp, fontWeight = FontWeight.Medium,
                                )
                            }
                            ToolSwitch(hostNoticeActive) { toggleHostNotice() }
                        }
                        Spacer(Modifier.height(12.dp))
                        // textarea rows=3 + contador 140
                        Box(
                            Modifier.fillMaxWidth().height(84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            if (hostNoticeText.isEmpty()) {
                                Text(trRaw("Digite o aviso que será enviado no chat..."),
                                    color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = hostNoticeText,
                                onValueChange = { onHostNoticeTextChange(it.take(140)) },
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = Color.White, fontSize = 14.sp,
                                ),
                                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                            )
                            Text("${hostNoticeText.length}/140",
                                color = Color(0xFF6B7280), fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.BottomEnd))
                        }
                        Spacer(Modifier.height(8.dp))
                        // Chips de sugestão (web: WELCOME_SUGGESTIONS, flex-wrap)
                        val suggestions = listOf(
                            "👋 Bem-vindos à transmissão!",
                            "Você é especial por aqui! ❤️",
                            "Siga para não perder as próximas lives 🔔",
                            "Deixe seu like e dê as boas-vindas 💜",
                        )
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            suggestions.forEach { s ->
                                Box(
                                    Modifier.height(28.dp).clip(RoundedCornerShape(999.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .clickable { onHostNoticeTextChange(s) }
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(s, color = Color(0xFFD1D5DB), fontSize = 10.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.fillMaxWidth().height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFA855F7))
                                    )
                                )
                                .clickable { saveHostNotice() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(trRaw("SALVAR TEXTO"), color = Color.White, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                    }

                    // ── 2. Ferramentas de Interação ─────────────────
                    ToolsSectionCard(trRaw("Ferramentas de Interação")) {
                        ToolGrid(listOf(
                            ToolItem(ToolIcons.CoHost, trRaw("Co-host")) { onCoHost() },
                            ToolItem(ToolIcons.Invite, trRaw("Convidar")) { onInvite() },
                            ToolItem(ToolIcons.Call, trRaw("Chamada"), hasDot = true) { onCall() },
                            ToolItem(ToolIcons.Battle, if (isPKBattleActive) trRaw("Encerrar PK") else trRaw("Batalha")) {
                                if (isPKBattleActive && onEndPKBattle != null) onEndPKBattle()
                                else onBattle()
                            },
                            ToolItem(ToolIcons.ChatBubble, trRaw("Roleta no Chat"),
                                isActive = rouletteNotify) { onToggleRouletteNotify() },
                        ))
                    }

                    // ── 3. Conversa por Vídeo ───────────────────────
                    if (participationRequests.isNotEmpty() || activeParticipantName != null ||
                        isParticipationActive
                    ) {
                        Column(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.02f))
                                .border(1.dp, Color(0xFFFC10B8).copy(alpha = 0.2f),
                                    RoundedCornerShape(22.dp))
                                .padding(14.dp),
                        ) {
                            Text(trRaw("Conversa por Vídeo"), color = Color(0xFF9CA3AF), fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 6.dp, bottom = 16.dp))
                            participationRequests.forEach { req ->
                                Row(
                                    Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    UserAvatarUrl(req.guestAvatar, req.guestName, size = 36.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(req.guestName.ifBlank { trRaw("Convidado") },
                                            color = Color.White, fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold, maxLines = 1,
                                            overflow = TextOverflow.Ellipsis)
                                        Text(trRaw("quer entrar no vídeo"), color = Color(0xFF9CA3AF),
                                            fontSize = 11.sp)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        Modifier.height(32.dp).clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFF00E5FF), Color(0xFFBD00FF))
                                                )
                                            )
                                            .clickable { onAcceptParticipation?.invoke(req.invitationId) }
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(trRaw("Aceitar"), color = Color.White, fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        Modifier.height(32.dp).clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .clickable { onRejectParticipation?.invoke(req.invitationId) }
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(trRaw("Recusar"), color = Color(0xFFD1D5DB), fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            activeParticipantName?.let { name ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box {
                                        UserAvatarUrl(null, name, size = 36.dp)
                                        Box(
                                            Modifier.align(Alignment.BottomEnd).size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF4ADE80))
                                                .border(2.dp, Color(0xFF131124), CircleShape),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(name, color = Color.White, fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold, maxLines = 1,
                                            overflow = TextOverflow.Ellipsis)
                                        Text(trRaw("ao vivo na chamada"), color = Color(0xFF4ADE80),
                                            fontSize = 11.sp)
                                    }
                                    Box(
                                        Modifier.height(32.dp).clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                            .clickable { onRemoveParticipant?.invoke() }
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(trRaw("Remover"), color = Color(0xFFFCA5A5), fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    // ── 4. Ferramentas de Âncora (ordem do web) ─────
                    ToolsSectionCard(trRaw("Ferramentas de Âncora")) {
                        ToolGrid(listOf(
                            // Plaquinha — atalho: rola até o card da plaquinha
                            ToolItem(ToolIcons.Sign, trRaw("Plaquinha"), isActive = hostNoticeActive) {
                                scope.launch { scrollState.animateScrollTo(0) }
                            },
                            ToolItem(ToolIcons.Beautify, trRaw("Embelezar"), hasDot = true) { onBeauty() },
                            ToolItem(if (micMuted) ToolIcons.MicOff else ToolIcons.Mic, trRaw("Microfone"),
                                isActive = !micMuted) { onToggleMic() },
                            ToolItem(if (soundMuted) ToolIcons.SoundOff else ToolIcons.SoundOn, trRaw("Som"),
                                isActive = !soundMuted) { onToggleSound() },
                            ToolItem(ToolIcons.SwitchCamera, trRaw("Trocar Câm")) { onSwitchCamera?.invoke() },
                            ToolItem(ToolIcons.Moderate, trRaw("Moderar"), isActive = isModerationActive) {
                                onToggleModeration()
                            },
                            ToolItem(ToolIcons.Clarity, trRaw("Clareza")) { onClarity() },
                            ToolItem(ToolIcons.ChatBubble, "Chat", hasDot = true) { onPrivateChat() },
                            ToolItem(ToolIcons.Invite, trRaw("Seguir Auto"), isActive = autoFollowEnabled) {
                                onToggleAutoFollow()
                            },
                            ToolItem(ToolIcons.Invite, trRaw("Convite Auto"), isActive = autoInviteEnabled) {
                                onToggleAutoInvite()
                            },
                            ToolItem(ToolIcons.Translate, trRaw("Tradução")) { onTranslation() },
                            ToolItem(ToolIcons.Share, trRaw("Compartilhar")) { onShare() },
                        ))
                    }

                    // ── 5. Presentes Fixados ────────────────────────
                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .border(1.dp, Color.White.copy(alpha = 0.02f), RoundedCornerShape(22.dp))
                            .padding(14.dp),
                    ) {
                        Text(trRaw("Presentes Fixados na Tela"), color = Color(0xFF9CA3AF),
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 6.dp))
                        Text(trRaw("Selecione até $MAX_PINNED_GIFTS presentes para fixá-los no canto da transmissão, como no Guzzcast."),
                            color = Color(0xFF6B7280), fontSize = 11.sp,
                            modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 12.dp))
                        if (gifts.isEmpty()) {
                            Text(trRaw("Nenhum presente disponível."), color = Color(0xFF6B7280),
                                fontSize = 11.sp, modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
                        } else {
                            Column(
                                Modifier.fillMaxWidth().heightIn(max = 176.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                gifts.chunked(5).forEach { row ->
                                    Row(Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { g ->
                                            val sel = isSel(g)
                                            val pin = isPin(g)
                                            Column(
                                                Modifier.weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (sel) Color(0xFF00E5FF).copy(alpha = 0.05f)
                                                        else Color.Transparent
                                                    )
                                                    .border(1.dp,
                                                        if (sel) Color(0xFF00E5FF) else Color.Transparent,
                                                        RoundedCornerShape(12.dp))
                                                    .clickable { toggleGift(g) }
                                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                Box(Modifier.height(44.dp), contentAlignment = Alignment.Center) {
                                                    Text(giftIcon(g), fontSize = 26.sp)
                                                    if (sel || pin) {
                                                        Text("📌", fontSize = 9.sp,
                                                            modifier = Modifier.align(Alignment.TopEnd))
                                                    }
                                                    if (sel) {
                                                        Box(
                                                            Modifier.align(Alignment.TopEnd).offset(x = 4.dp)
                                                                .size(14.dp).clip(CircleShape)
                                                                .background(Color(0xFF00E5FF)),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Text("✓", color = Color.Black, fontSize = 8.sp,
                                                                fontWeight = FontWeight.Black)
                                                        }
                                                    }
                                                }
                                                Text(giftName(g), color = Color(0xFFD1D5DB),
                                                    fontSize = 10.sp, maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                                    textAlign = TextAlign.Center)
                                            }
                                        }
                                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                            Text(trRaw("Selecionados: ${selGifts.size}/$MAX_PINNED_GIFTS"),
                                color = Color(0xFF6B7280), fontSize = 11.sp,
                                modifier = Modifier.padding(start = 6.dp, top = 8.dp))
                        }
                        if (selGifts.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            selGifts.forEach { (g, label) ->
                                val key = giftKey(g)
                                Row(
                                    Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                                        Text(giftIcon(g), fontSize = 18.sp)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier.weight(1f).height(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(1.dp, Color.White.copy(alpha = 0.1f),
                                                RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (label.isEmpty()) {
                                            Text(trRaw("Nome: ${giftName(g)}"), color = Color(0xFF6B7280),
                                                fontSize = 12.sp)
                                        }
                                        androidx.compose.foundation.text.BasicTextField(
                                            value = label,
                                            onValueChange = { v ->
                                                selGifts = selGifts.map { p ->
                                                    if (giftKey(p.first) == key) p.first to v.take(40) else p
                                                }
                                            },
                                            singleLine = true,
                                            textStyle = androidx.compose.ui.text.TextStyle(
                                                color = Color.White, fontSize = 12.sp,
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                Modifier.weight(1f).height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (selGifts.isNotEmpty())
                                            Modifier.background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFF00E5FF), Color(0xFFBD00FF))
                                                )
                                            )
                                        else Modifier.background(Color.White.copy(alpha = 0.06f))
                                    )
                                    .clickable(enabled = selGifts.isNotEmpty()) { savePinnedGifts() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(trRaw("FIXAR NA TELA (${selGifts.size}/$MAX_PINNED_GIFTS)"),
                                    color = Color.White.copy(alpha = if (selGifts.isEmpty()) 0.4f else 1f),
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp)
                            }
                            Box(
                                Modifier.height(40.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable(enabled = pinnedGifts.isNotEmpty()) { removePinnedGifts() }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(trRaw("REMOVER"),
                                    color = Color(0xFFD1D5DB).copy(
                                        alpha = if (pinnedGifts.isEmpty()) 0.4f else 1f
                                    ),
                                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp)
                            }
                        }
                    }
                } else {
                    // ── Espectador: Ações do Espectador ─────────────
                    ToolsSectionCard(trRaw("Ações do Espectador")) {
                        val spectatorTools = buildList {
                            if (onRequestParticipation != null) {
                                add(
                                    ToolItem(
                                        ToolIcons.Call,
                                        participationLabel.ifBlank { trRaw("Participe por vídeo") },
                                        isActive = isParticipationActive,
                                        enabled = !isParticipationActive,
                                        onClick = { onRequestParticipation?.invoke() },
                                    )
                                )
                            }
                            add(ToolItem(ToolIcons.Share, trRaw("Compartilhar")) { onShare() })
                            add(ToolItem(if (soundMuted) ToolIcons.SoundOff else ToolIcons.SoundOn,
                                trRaw("Som"), isActive = !soundMuted) { onToggleSound() })
                            add(ToolItem(ToolIcons.ChatBubble, "Chat", hasDot = true) { onPrivateChat() })
                            add(ToolItem(ToolIcons.Translate, trRaw("Tradução")) { onTranslation() })
                            add(ToolItem(ToolIcons.Report, trRaw("Denunciar")) { onReport() })
                            add(ToolItem(ToolIcons.Help, trRaw("Ajuda")) { onHelp() })
                        }
                        ToolGrid(spectatorTools)
                    }
                }
            }
        }
        }
    }
}

/** Card de seção — bg-white/[0.02] rounded-[22px] border-white/[0.02]. */
@Composable
internal fun ToolsSectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .border(1.dp, Color.White.copy(alpha = 0.02f), RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) {
        Text(title, color = Color(0xFF9CA3AF), fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 16.dp))
        content()
    }
}

/** Grid de ToolButtons — web: grid-cols-5, círculo 56dp + label 12sp (2 linhas). */
@Composable
internal fun ToolGrid(tools: List<ToolItem>) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        tools.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { tool ->
                    Column(
                        Modifier.weight(1f).widthIn(max = 78.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.size(56.dp).clip(CircleShape)
                                    .then(
                                        if (tool.isActive)
                                            Modifier.background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFF00E5FF), Color(0xFFBD00FF))
                                                )
                                            )
                                        else Modifier
                                    )
                                    .clickable(enabled = tool.enabled) { tool.onClick() },
                                contentAlignment = Alignment.Center,
                            ) {
                                tool.icon?.let {
                                    Icon(it, null,
                                        tint = if (tool.isActive) Color.White else Color(0xFF9EA3B5),
                                        modifier = Modifier.size(28.dp))
                                }
                            }
                            if (tool.hasDot) {
                                Box(
                                    Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = 2.dp)
                                        .size(11.dp).clip(CircleShape)
                                        .background(Color(0xFFFC10B8))
                                        .border(2.dp, Color(0xFF131124), CircleShape),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tool.label, color = Color(0xFFD1D5DB), fontSize = 12.sp,
                            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                            maxLines = 2, lineHeight = 16.sp,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 1.dp),
                        )
                    }
                }
                repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
/** Switch custom — web: w-11 h-6 rounded-full, gradiente quando ativo. */
@Composable
internal fun ToolSwitch(checked: Boolean, onToggle: () -> Unit) {
    Box(
        Modifier.width(44.dp).height(24.dp)
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (checked)
                    Modifier.background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFA855F7))
                        )
                    )
                else Modifier.background(Color.White.copy(alpha = 0.1f))
            )
            .clickable(onClick = onToggle),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier.padding(2.dp).size(20.dp).clip(CircleShape)
                .background(Color.White),
        )
    }
}
