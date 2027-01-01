package com.livego.app.ui.voiceroom

import com.livego.app.ui.screens.i18n.trRaw

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.content.ContextCompat
import com.livego.app.ui.screens.ContributionRankingModal
import com.livego.app.ui.screens.live.AgeBadge
import com.livego.app.ui.screens.live.EntryChatMessage
import com.livego.app.ui.screens.live.MAX_CHAT_TEXT_CHARS
import com.livego.app.ui.screens.live.limitChatText
import com.livego.app.ui.screens.live.BUBBLE_THEMES
import com.livego.app.ui.screens.live.HostNoticePlaque as HostNoticeCard
import com.livego.app.ui.screens.live.HostNoticeState as PlaqueState
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.EyeIcon
import com.livego.app.ui.screens.icons.LockIcon
import com.livego.app.ui.screens.live.GiftModal
import com.livego.app.ui.screens.live.OnlineUserItem
import com.livego.app.ui.screens.live.OnlineUsersModal
import com.livego.app.data.*
import com.livego.app.hooks.rememberImeVisible
import com.livego.app.hooks.rememberKeyboardInset
import com.livego.app.hooks.UseHostNotice
import com.livego.app.player.VoiceSfuService
import com.livego.app.ui.components.*
import com.livego.app.ui.modals.*
import com.livego.app.ui.stream.StreamToolsModal
import com.livego.app.ui.stream.StreamUserActionModal
import com.livego.app.ui.theme.*
import io.socket.emitter.Emitter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.abs

// ── Cores fiéis ao VoiceRoom.tsx ──────────────────────────────────────
private val VrBg = Color(0xFF0E0F13)
private val LiveRed = Color(0xFFFF3B56)
private val GoldLive = Color(0xFFE1BA72)
private val MutedTxt = Color(0xFF8B8B9E)
private val GlassPill = Color(0x991A1D1F)
private val GlassBtn = Color(0x73000000)
private val GiftPink = Color(0xFFE85D68)
private val RouletteAmber = Color(0xFFFBBF24)
private val HostCyan = Color(0xFF22D3EE)
private val screenGsonVr = com.google.gson.Gson()

private data class VoiceSlotData(
    val index: Int = 0,
    val userId: String? = null,
    val userName: String = "",
    val avatar: String? = null,
    val level: Int = 1,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = false,
)

/**
 * Sala de voz — réplica fiel do VoiceRoom.tsx do web:
 * header idêntico ao StreamRoom, palco com slots (host 58dp + 8 assentos 46dp),
 * chat TikTok, barra "Diga oi...", footer de microfone, áudio LiveKit.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun VoiceRoomScreen(
    roomId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenVIPCenter: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    val listState = rememberLazyListState()

    // ── Sala ──────────────────────────────────────────────────────
    var room by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var streamEnded by remember { mutableStateOf(false) }

    // ── Chat ──────────────────────────────────────────────────────
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var chatInput by remember { mutableStateOf("") }
    var chatOpen by remember { mutableStateOf(false) }
    var isUiVisible by remember { mutableStateOf(true) }
    val showUi = isUiVisible || chatOpen
    // Teclado real colado na barra branca (referência chat-keyboard-sandbox).
    val imePx by rememberKeyboardInset()
    val imeHeight = with(LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (chatOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "voiceChatKeyboardOffset",
    )
    // Teclado recolhido pelo sistema: a barra branca desce e some — a barra
    // FIXA "Diga oi..." volta a aparecer no rodapé, sem mexer no palco.
    // Usa a visibilidade real do IME (a altura do helper fica 0 quando a
    // janela redimensiona, então não serve para detectar fechamento).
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
    val chatFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    // Voltar com o chat aberto fecha só o chat/teclado (não sai da sala).
    androidx.activity.compose.BackHandler(enabled = chatOpen) {
        chatOpen = false
        chatInput = ""
        focusManager.clearFocus()
    }
    var unreadChat by remember { mutableIntStateOf(0) }

    // ── Social ────────────────────────────────────────────────────
    var likes by remember { mutableStateOf(0) }
    var coins by remember { mutableStateOf(0) }
    var isLiked by remember { mutableStateOf(false) }
    var isFollowed by remember { mutableStateOf(false) }
    // Web: followingUsers (prop do app) — usuários do chat que eu já sigo.
    var followedChatUsers by remember { mutableStateOf<Set<String>>(emptySet()) }
    var onlineCount by remember { mutableIntStateOf(1) }
    var onlineUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var floatingHearts by remember { mutableStateOf<List<Int>>(emptyList()) }
    var heartSeq by remember { mutableIntStateOf(0) }
    var giftEvents by remember { mutableStateOf<List<GiftEvent>>(emptyList()) }
    var pinnedGifts by remember { mutableStateOf<List<Pair<Map<String, Any?>, String>>>(emptyList()) }
    // ── Slots / voz ───────────────────────────────────────────────
    var slots by remember { mutableStateOf<List<VoiceSlotData>>(emptyList()) }
    var isMuted by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val sfu = remember { VoiceSfuService(context) }
    var micPerm by remember { mutableStateOf(false) }

    // ── Modais ────────────────────────────────────────────────────
    var showGift by remember { mutableStateOf(false) }
    var gifts by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var userDiamonds by remember { mutableIntStateOf(user?.diamonds ?: 0) }
    var showTools by remember { mutableStateOf(false) }
    var showRoulette by remember { mutableStateOf(false) }
    var showBeauty by remember { mutableStateOf(false) }
    var showTranslationSettings by remember { mutableStateOf(false) }
    var translationPrefs by remember {
        mutableStateOf(com.livego.app.services.TranslationPrefs())
    }
    var showOnlineUsers by remember { mutableStateOf(false) }
    var showRanking by remember { mutableStateOf(false) }
    // Ranking "Live" da sala de voz (web: liveRanking via voiceRoom.ranking).
    var liveRanking by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var inviteMode by remember { mutableStateOf<InviteMode?>(null) }
    var stageInvite by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var inviteResponding by remember { mutableStateOf(false) }
    var userActionUser by remember { mutableStateOf<User?>(null) }
    var isModerationMode by remember { mutableStateOf(false) }
    var moderatorIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var mutedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    // ── Ferramentas (painel StreamToolsModal) ─────────────────────
    var hostNoticeText by remember { mutableStateOf("") }
    var soundMuted by remember { mutableStateOf(false) }
    var autoFollowEnabled by remember { mutableStateOf(false) }
    var autoInviteEnabled by remember { mutableStateOf(false) }
    var rouletteNotify by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<ToastData?>(null) }
    // Avisos/convites da sala de voz são transitórios: somem sozinhos para
    // nunca ficarem presos bloqueando o uso (toast e convite de palco).
    LaunchedEffect(toast) {
        if (toast != null) { delay(3_000); toast = null }
    }
    LaunchedEffect(stageInvite) {
        if (stageInvite != null) { delay(8_000); stageInvite = null }
    }
    var joinEffect by remember { mutableStateOf<Triple<String, String?, Int>?>(null) }

    // ── Sala privada / bloqueio ───────────────────────────────────
    var isLocked by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf(0) }
    var isPaying by remember { mutableStateOf(false) }
    var entryFeeOpen by remember { mutableStateOf(false) }

    val uid = user?.id ?: ""
    val hostId = (room?.get("hostId") ?: room?.get("host_id"))?.toString() ?: ""
    val isHost = room?.let { hostId.isNotEmpty() && it["hostId"]?.toString() == uid } == true
    val mySlot = slots.firstOrNull { it.userId == uid }
    val canSpeak = mySlot != null
    val hostSlot = slots.firstOrNull { it.index == 0 } ?: slots.firstOrNull()
    val participantSlots = (1..8).map { idx ->
        slots.firstOrNull { it.index == idx }
            ?: VoiceSlotData(index = idx)
    }
    val onStage = slots.count { it.userId != null }
    val maxSlots = ((room?.get("maxSlots") ?: room?.get("max_slots")) as? Number)?.toInt() ?: 8
    val roomName = (room?.get("name") as? String) ?: trRaw("Sala de Voz")
    val hostName = (room?.get("hostName") ?: room?.get("host_name")
        ?: room?.get("name"))?.toString() ?: "Host"
    val hostAvatar = (room?.get("hostAvatar") ?: room?.get("host_avatar"))?.toString()
    val hostLevel = ((room?.get("hostLevel") ?: room?.get("host_level") ?: room?.get("level")) as? Number)?.toInt() ?: 1
    val isPrivate = room?.get("isPrivate") as? Boolean == true
    val roomViewers = ((room?.get("viewers") as? Number)?.toInt()
        ?: (room?.get("viewerCount") as? Number)?.toInt() ?: onlineCount).coerceAtLeast(1)

    // 🪧 Plaquinha do host — REST (GET/POST) + Socket.IO + reprise a cada 15s.
    // Mesma lógica de hooks/useHostNotice.ts usada pelo VoiceRoom.tsx. O estado
    // só existe depois que a sala carrega (isHost depende do hostId real).
    val hostNoticeCtl = remember(roomId, uid, isHost) {
        UseHostNotice(
            scope = scope,
            roomId = roomId,
            userId = uid,
            isHost = isHost,
            hostName = user?.name ?: hostName,
            hostAvatar = user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: hostAvatar ?: "",
        )
    }
    DisposableEffect(hostNoticeCtl) {
        hostNoticeCtl.start()
        onDispose { hostNoticeCtl.stop() }
    }
    val hostNoticeState by hostNoticeCtl.notice.collectAsState()
    val hostNoticePulse by hostNoticeCtl.pulse.collectAsState()
    // Web ToolsModal: ao abrir, o texto é sincronizado com o estado real.
    LaunchedEffect(hostNoticeState?.text) {
        hostNoticeState?.text?.let { if (it.isNotEmpty()) hostNoticeText = it }
    }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> micPerm = granted }
    LaunchedEffect(Unit) {
        micPerm = (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED)
        if (!micPerm) micLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
    // Prefs de tradução/legendas (web: useTranslationPrefs) — persistidas.
    LaunchedEffect(Unit) {
        com.livego.app.services.TranslationPrefsStore.init(context)
        translationPrefs = com.livego.app.services.TranslationPrefsStore.getTranslationPrefs()
    }

    // Ao abrir o ranking, busca o ranking ao vivo da sala de voz.
    LaunchedEffect(showRanking) {
        if (!showRanking) return@LaunchedEffect
        try {
            val res = ApiClient.api.voiceRoomRanking(roomId)
            liveRanking = (res["ranking"] as? List<*>)?.mapNotNull { e ->
                when (e) {
                    is Map<*, *> -> e.entries.associate { (k, v) -> k.toString() to v }
                    is JSONObject -> itToVrMap(e)
                    else -> null
                }
            } ?: emptyList()
        } catch (_: Exception) {
            liveRanking = emptyList()
        }
    }

    fun showToast(msg: String, type: ToastType = ToastType.INFO) {
        toast = ToastData(msg, type)
    }

    // ─── Auto-follow / auto-invite (paridade VoiceRoom.tsx/StreamRoom) ───
    // Host-only, otimista e persistido no backend nos mesmos endpoints.
    fun handleToggleAutoFollow() {
        if (!isHost) return
        val next = !autoFollowEnabled
        autoFollowEnabled = next
        showToast(if (next) trRaw("Seguir automático ativado") else trRaw("Seguir automático desativado"),
            ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.toggleAutoFollow(
                    roomId,
                    mapOf("isEnabled" to next, "userId" to uid)
                )
            } catch (_: Exception) {
                autoFollowEnabled = !next
                showToast(trRaw("Erro ao alterar configuração."), ToastType.ERROR)
            }
        }
    }

    fun handleToggleAutoInvite() {
        if (!isHost) return
        val next = !autoInviteEnabled
        autoInviteEnabled = next
        showToast(if (next) trRaw("Convite automático ativado") else trRaw("Convite automático desativado"),
            ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.toggleAutoInvite(
                    roomId,
                    mapOf("isEnabled" to next, "userId" to uid)
                )
            } catch (_: Exception) {
                autoInviteEnabled = !next
                showToast(trRaw("Erro ao alterar configuração."), ToastType.ERROR)
            }
        }
    }

    fun handleShareRoom() {
        try {
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, "livego.lat/voice/$roomId")
            }
            context.startActivity(
                android.content.Intent.createChooser(send, "Compartilhar sala")
            )
        } catch (_: Exception) {}
    }

    fun appendVrChat(msg: ChatMessage) {
        messages = (messages + msg).takeLast(100)
        // Web/StreamRoom: entrada de outros não rola para quem não é host.
        if (msg.type == "entry" && !isHost && msg.userId != uid) return
        // reverseLayout: índice 0 = mensagem mais nova (embaixo, perto da barra).
        val nearBottom = listState.layoutInfo.visibleItemsInfo
            .any { it.index == 0 }
        if (nearBottom || msg.userId == uid || msg.type == "entry") {
            scope.launch { listState.animateScrollToItem(0) }
        } else unreadChat += 1
    }

    // ── Helpers de dados ──────────────────────────────────────────
    fun parseSlots(raw: Any?): List<VoiceSlotData> {
        val arr = when (raw) {
            is List<*> -> raw
            is org.json.JSONArray -> (0 until raw.length()).map { raw.get(it) }
            else -> emptyList<Any?>()
        }
        return arr.mapNotNull { it ->
            val m = when (it) {
                is Map<*, *> -> it
                is JSONObject -> itToVrMap(it)
                else -> return@mapNotNull null
            }
            VoiceSlotData(
                index = (m["index"] as? Number)?.toInt() ?: 0,
                userId = (m["userId"] ?: m["user_id"])?.toString(),
                userName = (m[trRaw("userName")] ?: m["user_name"] ?: m["name"])?.toString() ?: "",
                avatar = (m["avatar"] ?: m["avatarUrl"] ?: m["avatar_url"])?.toString(),
                level = (m["level"] as? Number)?.toInt() ?: 1,
                isSpeaking = m["isSpeaking"] as? Boolean == true || m["speaking"] as? Boolean == true,
                isMuted = m["isMuted"] as? Boolean == true || m["muted"] as? Boolean == true,
            )
        }
    }

    fun updateVoicePeers() {
        // LiveKit: reproduz quem está no palco (exceto eu)
        val speakerIds = slots.mapNotNull { it.userId }.filter { it != uid }.toSet()
        speakerIds.forEach { sfu.play(it) }
        // para quem saiu do palco — controlado via voice_slot_update completo;
        // aqui só garantimos os atuais (stopPeer é chamado no update de slots)
    }

    // ── Carrega sala + acesso + socket + voz ──────────────────────
    LaunchedEffect(roomId) {
        // 1. Detalhes da sala
        try {
            val res = ApiClient.api.getVoiceRoom(roomId)
            room = (res["room"] as? Map<String, Any?>)
                ?: (res["data"] as? Map<String, Any?>) ?: res
            slots = parseSlots(room?.get("slots"))
            isFollowed = room?.get("isFollowing") as? Boolean == true
            likes = (room?.get("likes") as? Number)?.toInt() ?: 0
            coins = (room?.get("coins") as? Number)?.toInt() ?: 0
            onlineCount = (room?.get("viewers") as? Number)?.toInt()
                ?: (room?.get("onlineCount") as? Number)?.toInt() ?: 1
            entryFee = ((room?.get("entryFee") ?: room?.get("entry_fee")) as? Number)?.toInt() ?: 0
        } catch (_: Exception) {}
        loading = false

        // 2. Presentes
        try { gifts = ApiClient.api.getGifts() } catch (_: Exception) {}

        // 3. Histórico de mensagens
        // Web (components/VoiceRoom.tsx): o chat da sala começa VAZIO — só as
        // entradas do socket viram balão. O endpoint /messages pode devolver
        // registros antigos de entrada (com a idade real, ex. 33), que
        // duplicavam o balão "entrou na sala" com o da join (18). Filtra
        // entradas e mensagens vazias para sobrar apenas conversa.
        try {
            val hist = ApiClient.api.getLiveMessages(roomId, 50)
            val arr = hist["messages"] as? List<*>
            if (arr != null) {
                messages = arr.mapIndexedNotNull { i, m ->
                    val mm = m as? Map<*, *> ?: return@mapIndexedNotNull null
                    val rawId = (mm["id"] ?: mm["_id"])?.toString().orEmpty()
                    val safeId = if (rawId.isBlank() || rawId == "[Circular]") {
                        "hist_${i}_${mm["timestamp"] ?: ""}"
                    } else rawId
                    ChatMessage(
                        id = safeId,
                        type = mm["type"]?.toString()?.ifBlank { "chat" } ?: "chat",
                        user = ((mm[trRaw("userName")] ?: mm["userId"])?.toString() ?: ""),
                        userId = mm["userId"]?.toString() ?: "",
                        message = mm["text"]?.toString() ?: "",
                        text = mm["text"]?.toString() ?: "",
                        avatar = (mm["avatarUrl"] ?: mm["avatar"])?.toString() ?: "",
                        avatarUrl = (mm["avatarUrl"] ?: mm["avatar"])?.toString() ?: "",
                        level = (mm["level"] as? Number)?.toInt() ?: 1,
                        timestamp = mm["timestamp"],
                        activeBubbleId = mm["activeBubbleId"]?.toString() ?: "",
                        activeFrameId = mm["activeFrameId"]?.toString() ?: "",
                    )
                }
                    // Só conversa real: descarta entradas (type "entry"/
                    // "live_entry"/"join"/"system"), mensagens vazias e
                    // qualquer texto que seja notificação de entrada.
                    .filter {
                        val type = it.type?.trim()?.lowercase().orEmpty()
                        val text = (it.message ?: it.text)?.trim().orEmpty()
                        type == "chat" &&
                            text.isNotBlank() &&
                            !text.contains("entrou na sala", ignoreCase = true) &&
                            (it.age == null || it.age == 0)
                    }
                    .map { it.copy(type = "chat") }
                    .takeLast(50)
            }
        } catch (_: Exception) {}
        // Entrada do PRÓPRIO usuário — web: [...history, ...prev] -> a entrada
        // do próprio usuário fica por último (mais nova, embaixo no chat).
        // Mesmo padrão da sala de transmissão (StreamRoomScreen).
        user?.let { me ->
            appendVrChat(
                ChatMessage(
                    id = "entry_self_${System.currentTimeMillis()}",
                    type = "entry",
                    user = me.name,
                    userId = me.id,
                    avatar = me.avatarUrl.ifBlank { me.avatar },
                    avatarUrl = me.avatarUrl.ifBlank { me.avatar },
                    level = me.level ?: 1,
                    age = if ((me.age ?: 0) > 0) me.age ?: 18 else 18,
                    gender = me.gender?.ifBlank { "not_specified" } ?: "not_specified",
                    activeBubbleId = me.activeBubbleId ?: "",
                    activeFrameId = me.activeFrameId ?: "",
                    timestamp = System.currentTimeMillis(),
                )
            )
            scope.launch { listState.animateScrollToItem(0) }
        }

        // 4. Verificação de acesso (sala privada)
        var accessOk = true
        try {
            val acc = ApiClient.api.voiceRoomAccessCheck(roomId, uid)
            if (acc["canJoin"] == false || acc["requiresPayment"] == true) {
                isLocked = true
                entryFee = (acc["entryFee"] as? Number)?.toInt() ?: entryFee
                userDiamonds = (acc["userDiamonds"] as? Number)?.toInt()
                    ?: user?.diamonds ?: 0
                if (isHost) isLocked = false
                else accessOk = false
            }
        } catch (_: Exception) {}

        if (!accessOk) {
            entryFeeOpen = true
            return@LaunchedEffect
        }

        // 5. Join + heartbeat
        try {
            ApiClient.api.joinVoiceRoom(roomId)
        } catch (_: Exception) {}

        // 6. Socket
        val sock = SocketManager.connect(TokenStore.token, uid)
        sock.on("connect", Emitter.Listener {
            SocketManager.joinStream(roomId, uid, user?.name ?: "")
        })
        val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
        fun on(ev: String, l: Emitter.Listener) { listeners += ev to l; SocketManager.on(ev, l) }

        // Dedupe das entradas: o backend emite user_joined_stream + user:join +
        // user_joined_chat para o MESMO join (web: knownEntryIdsRef).
        val seenEntryIds = mutableSetOf<String>()

        on("live_message", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                // Entradas têm canal próprio (user_joined_*). Se a live_message
                // também trouxer um "entry", ignoramos para não duplicar o
                // balão (web: live_message só renderiza chat).
                if (json.optString("type") == "entry") return@launch
                // Web/StreamRoom: self-skip (o remetente já vê a própria msg local).
                val selfUid = json.optString("userId").ifBlank { json.optString("senderId") }
                if (selfUid.isNotBlank() && selfUid == uid &&
                    json.optString("type") != "roulette") return@launch
                val text = json.optString("message").ifBlank { json.optString("text") }
                if (text.isNotBlank()) {
                    val uo = json.optJSONObject("user")
                    val msg = ChatMessage(
                        id = json.optString("_id").ifBlank { json.optString("id") }
                            .ifBlank { "msg_${System.currentTimeMillis()}_${(0..9999).random()}" },
                        type = json.optString("type", "chat"),
                        user = json.optString(trRaw("userName")).ifBlank {
                            json.optString("username").ifBlank { uo?.optString("name") ?: trRaw("Usuário") } },
                        userId = json.optString("userId").ifBlank { json.optString("senderId") },
                        message = text,
                        avatar = json.optString("avatarUrl")
                            .ifBlank { json.optString("avatar") }
                            .ifBlank { uo?.optString("avatarUrl") ?: "" }
                            .ifBlank { uo?.optString("avatar") ?: "" },
                        avatarUrl = json.optString("avatarUrl")
                            .ifBlank { json.optString("avatar") }
                            .ifBlank { uo?.optString("avatarUrl") ?: "" }
                            .ifBlank { uo?.optString("avatar") ?: "" },
                        level = json.optInt("level", uo?.optInt("level", 1) ?: 1),
                        isCaption = json.optBoolean("isCaption", false),
                        isInterim = json.optBoolean("isInterim", false),
                        isGift = json.optBoolean("isGift", json.optString("type") == "gift"),
                        gender = json.optString("gender").ifBlank { uo?.optString("gender") ?: "" },
                        age = json.optInt("age", uo?.optInt("age", 0) ?: 0),
                        isModerator = json.optBoolean("isModerator", uo?.optBoolean("isModerator", false) ?: false),
                        username = json.optString("username").ifBlank { uo?.optString("username") ?: "" },
                        // 🎨 Bolha/quadro equipados vêm no broadcast (web: activeBubbleId).
                        activeBubbleId = json.optString("activeBubbleId").ifBlank { "" },
                        activeFrameId = json.optString("activeFrameId").ifBlank { "" },
                        isRoulette = json.optBoolean("isRoulette", false),
                        giftName = json.optString("giftName").ifBlank { "" },
                        giftIcon = json.optString("giftIcon").ifBlank { "" },
                        quantity = json.optInt("quantity", 0),
                    )
                    appendVrChat(msg)
                }
            }
        })
        // 🚪 Entrada — web escuta user_joined_stream + user:join +
        // user_joined_chat e deduplica por userId (um único balão por join).
        fun handleJoin(json: JSONObject) {
            scope.launch {
                // Web: filtra por sala (evRoom) antes de tudo.
                val evRoom = json.optString("streamId").ifBlank { json.optString("roomId") }
                if (evRoom.isNotBlank() && evRoom != roomId) return@launch
                val userObj = json.optJSONObject("user")
                val juid = json.optString("userId")
                    .ifBlank { json.optString("id") }
                    .ifBlank { userObj?.optString("id") ?: "" }
                    .ifBlank { userObj?.optString("user_id") ?: "" }
                if (juid.isBlank()) return@launch
                if (!seenEntryIds.add("${roomId}_$juid")) return@launch
                val name = json.optString(trRaw("userName"))
                    .ifBlank { json.optString("name") }
                    .ifBlank { userObj?.optString("name") ?: "" }
                    .ifBlank { userObj?.optString("user_name") ?: "" }
                    .ifBlank { trRaw("Alguém") }
                val avatar = json.optString("avatarUrl")
                    .ifBlank { json.optString("avatar") }
                    .ifBlank { json.optString("userAvatar") }
                    .ifBlank { userObj?.optString("avatarUrl") ?: "" }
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
                if (juid != uid) onlineCount += 1
                // Lista de online: mesma regra do web (adiciona o entrante).
                if (onlineUsers.none {
                        (it["userId"] ?: it["id"] ?: "").toString() == juid
                    }) {
                    onlineUsers = onlineUsers + mapOf(
                        "userId" to juid,
                        "id" to juid,
                        "name" to name,
                        "userName" to name,
                        "avatarUrl" to avatar,
                        "avatar" to avatar,
                        "level" to level,
                        "value" to 0,
                    )
                }
                // Efeito de entrada só para VIP com efeito pago e apenas para o
                // host (web: if (isHost && data.entranceEffect)).
                val entrance = json.optString("entranceEffect").ifBlank {
                    json.optString("entrance_effect")
                }
                if (juid != uid && isHost && entrance.isNotBlank()) {
                    joinEffect = Triple(name, avatar, level)
                }
                // Entrada: host v? todas; espectador s? a pr?pria.
                if (juid == uid) return@launch
                if (isHost) {
                    appendVrChat(ChatMessage(
                        id = "entry_${juid}_${System.currentTimeMillis()}",
                        type = "entry",
                        user = name,
                        userId = juid,
                        avatar = avatar,
                        avatarUrl = avatar,
                        level = level,
                        age = if (age > 0) age else 18,
                        gender = gender,
                        activeBubbleId = bubbleId,
                        activeFrameId = frameId,
                        timestamp = System.currentTimeMillis(),
                    ))
                }
            }
        }
        listOf("user_joined_stream", "user:join", "user_joined_chat").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                handleJoin(json)
            })
        }
        fun handleLeft(args: Array<out Any?>?) {
            val json = args?.firstOrNull() as? JSONObject
            val lid = json?.optString("userId")?.ifBlank { json.optString("id") } ?: ""
            if (lid.isNotBlank()) {
                seenEntryIds.remove("${roomId}_$lid")
                // Web: user:left/user:leave/viewer_left removem da lista online.
                onlineUsers = onlineUsers.filterNot {
                    (it["userId"] ?: it["id"] ?: "").toString() == lid
                }
            }
            scope.launch { onlineCount = (onlineCount - 1).coerceAtLeast(1) }
        }
        // Entrada de espectadores (infra da live) alimenta a lista online.
        on("viewer_joined", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            val u = json.optJSONObject("user") ?: json
            val vid = u.optString("id").ifBlank { u.optString("userId") }
            if (vid.isBlank()) return@Listener
            if (onlineUsers.none { (it["userId"] ?: it["id"] ?: "").toString() == vid }) {
                onlineUsers = onlineUsers + mapOf(
                    "userId" to vid,
                    "id" to vid,
                    "name" to u.optString("name").ifBlank { u.optString(trRaw("userName")).ifBlank { vid } },
                    "userName" to u.optString(trRaw("userName")).ifBlank { u.optString("name") },
                    "avatarUrl" to u.optString("avatarUrl").ifBlank { u.optString("avatar") },
                    "avatar" to u.optString("avatar").ifBlank { u.optString("avatarUrl") },
                    "level" to u.optInt("level", 1),
                    "value" to 0,
                )
            }
        })
        listOf("viewer_left", "user_left_stream", "user:left", "user:leave").forEach { ev ->
            on(ev, Emitter.Listener { args -> handleLeft(args) })
        }
        on("voice_slot_update", Emitter.Listener { args ->
            scope.launch {
                val json = args?.firstOrNull() as? JSONObject
                val newSlots = parseSlots(json?.opt("slots") ?: args?.firstOrNull())
                if (newSlots.isNotEmpty()) {
                    val oldSpeakerIds = slots.mapNotNull { it.userId }
                    slots = newSlots
                    val newSpeakerIds = newSlots.mapNotNull { it.userId }
                    // LiveKit: entra quem subiu, sai quem desceu
                    newSpeakerIds.filter { it != uid && it !in oldSpeakerIds }.forEach { sfu.play(it) }
                    oldSpeakerIds.filter { it != uid && it !in newSpeakerIds }.forEach { sfu.stopPeer(it) }
                    // LiveKit: se EU subi/desci do palco, republica
                    val wasOn = oldSpeakerIds.contains(uid)
                    val nowOn = newSpeakerIds.contains(uid)
                    if (nowOn != wasOn && micPerm) {
                        scope.launch {
                            try {
                                sfu.start(roomId, uid, nowOn)
                                if (nowOn) showToast(trRaw("Você está no palco!"), ToastType.SUCCESS)
                            } catch (_: Exception) {}
                        }
                    }
                    // Sync do meu slot local
                    mySlot?.let { }
                }
            }
        })
        on("voice_speaking", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val sid = json.optString("userId").ifBlank { json.optString("id") }
                val sp = json.optBoolean("isSpeaking", json.optBoolean("speaking", false))
                slots = slots.map { if (it.userId == sid) it.copy(isSpeaking = sp) else it }
            }
        })
        on("voice_mute_update", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val sid = json.optString("userId").ifBlank { json.optString("id") }
                val m = json.optBoolean("isMuted", json.optBoolean("muted", false))
                slots = slots.map { if (it.userId == sid) it.copy(isMuted = m) else it }
                // Badge de mudo no modal (web: setMutedIds).
                if (sid.isNotBlank()) {
                    mutedIds = if (m) (mutedIds + sid).distinct() else mutedIds - sid
                }
                // Host silenciou VOCÊ → desliga o microfone local de verdade.
                if (sid == uid) {
                    isMuted = m
                    sfu.setMuted(m)
                }
            }
        })
        on("voice_viewer_count", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            val evRoom = json?.optString("roomId").orEmpty()
            if (evRoom.isNotBlank() && evRoom != roomId) return@Listener
            scope.launch {
                json?.optInt("viewers", -1)?.takeIf { it >= 0 }?.let { onlineCount = it.coerceAtLeast(1) }
                    ?: json?.optInt("count", -1)?.takeIf { it >= 0 }?.let { onlineCount = it.coerceAtLeast(1) }
            }
        })
        on("voice_room_ended", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            val evRoom = json?.optString("roomId").orEmpty()
            if (evRoom.isNotBlank() && evRoom != roomId) return@Listener
            // Web: toast "Sala encerrada" e fecha a sala.
            scope.launch {
                showToast(trRaw("A sala de voz foi encerrada"), ToastType.INFO)
                sfu.stop()
                SocketManager.leaveStream(roomId, uid)
                onBack()
            }
        })
        on("voice_stage_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                stageInvite = itToVrMap(json)
            }
        })
        // 🎁 Presente — mesmo tratamento do web (VoiceRoom.tsx
        // handleLiveGiftReceived): filtro de sala, dedupe de 4s entre
        // live_gift_received/gift_received, ignora o próprio remetente,
        // soma moedas + valor no ranking online e auto-segue (host).
        val recentGiftKeys = mutableSetOf<String>()
        fun handleGiftReceived(json: JSONObject) {
            val evRoom = json.optString("streamId").ifBlank { json.optString("roomId") }
            if (evRoom.isNotBlank() && evRoom != roomId) return
            val giftObj = json.optJSONObject("gift")
            val giftName = giftObj?.optString("name").orEmpty().ifBlank {
                json.optString("giftName")
            }
            if (giftName.isBlank()) return
            val giftIcon = giftObj?.optString("icon").orEmpty().ifBlank {
                json.optString("giftIcon").ifBlank { "🎁" }
            }
            val price = (giftObj?.opt("price") as? Number)?.toInt()
                ?: (json.opt("giftPrice") as? Number)?.toInt()
                ?: (json.opt("price") as? Number)?.toInt() ?: 0
            val from = json.optJSONObject("from") ?: json.optJSONObject("fromUser")
            val senderId = from?.optString("id").orEmpty().ifBlank {
                json.optString("userId").ifBlank {
                    json.optString("senderId").ifBlank { json.optString("fromUserId") }
                }
            }
            val senderName = from?.optString("name").orEmpty().ifBlank {
                json.optString("senderName").ifBlank { json.optString(trRaw("userName"), trRaw("Usuário")) }
            }
            val senderAvatar = from?.optString("avatarUrl").orEmpty().ifBlank {
                json.optString("senderAvatar").ifBlank {
                    json.optString("avatarUrl").ifBlank { json.optString("avatar") }
                }
            }
            val senderLevel = (from?.opt("level") as? Number)?.toInt()
                ?: (json.opt("level") as? Number)?.toInt() ?: 1
            val quantity = (json.opt("quantity") as? Number)?.toInt() ?: 1
            val bucket = System.currentTimeMillis() / 4000
            val key = "$senderId|$giftName|$quantity|$bucket"
            if (!recentGiftKeys.add(key)) return
            if (recentGiftKeys.size > 200) recentGiftKeys.clear()
            // Presente do próprio usuário já foi enfileirado localmente.
            if (senderId.isNotBlank() && senderId == uid) return
            giftEvents = (giftEvents + GiftEvent(
                senderName = senderName,
                giftName = giftName,
                giftIcon = giftIcon,
                quantity = quantity,
                senderAvatar = senderAvatar,
            )).takeLast(6)
            // 🪙 Moedas do host sobem com o valor do presente (web: price * qty).
            val added = price * quantity
            coins += added
            val senderHasRow = onlineUsers.any {
                (it["userId"] ?: it["id"] ?: "").toString() == senderId
            }
            if (senderHasRow) {
                onlineUsers = onlineUsers.map { u ->
                    if ((u["userId"] ?: u["id"] ?: "").toString() == senderId) {
                        val old = (u["value"] as? Number)?.toInt() ?: 0
                        u + mapOf("value" to old + added)
                    } else u
                }.sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
            } else if (senderId.isNotBlank()) {
                onlineUsers = (onlineUsers + mapOf(
                    "userId" to senderId,
                    "id" to senderId,
                    "name" to senderName,
                    "userName" to senderName,
                    "avatarUrl" to senderAvatar,
                    "avatar" to senderAvatar,
                    "level" to senderLevel,
                    "value" to added,
                )).sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
            }
            // ⭐ Auto-seguir quem enviou (só host com "Seguir Auto" ativo).
            if (isHost && autoFollowEnabled && senderId.isNotBlank()) {
                scope.launch { try { ApiClient.api.toggleFollow(senderId) } catch (_: Exception) {} }
            }
        }
        listOf("live_gift_received", "gift_received").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch { handleGiftReceived(json) }
            })
        }
        on("live_coins_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val total = (json.opt("totalCoins") as? Number)?.toInt()
                    ?: (json.opt("coins") as? Number)?.toInt()
                if (total != null) coins = total
            }
        })
        on("online_users_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            val evRoom = json?.optString("streamId").orEmpty().ifBlank {
                json?.optString("roomId").orEmpty()
            }
            if (evRoom.isNotBlank() && evRoom != roomId) return@Listener
            scope.launch {
                val arr = json?.optJSONArray("users")
                if (arr != null) {
                    onlineUsers = (0 until arr.length()).mapNotNull {
                        arr.optJSONObject(it)?.let(::itToVrMap)
                    }
                }
                // Contagem online em tempo real (web: data.count).
                val count = json?.optInt("count", -1) ?: -1
                if (count >= 0) onlineCount = count.coerceAtLeast(1)
                else if (arr != null) onlineCount = arr.length().coerceAtLeast(1)
            }
        })
        on("user_kicked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                if (json?.optString("userId") == uid || json?.optString("id") == uid) {
                    showToast(trRaw("Você foi removido da sala"), ToastType.WARNING)
                    onBack()
                }
            }
        })
        on("moderator_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                val j = json ?: return@launch
                val evRoom = j.optString("roomId").ifBlank { j.optString("streamId") }
                if (evRoom.isNotBlank() && evRoom != roomId) return@launch
                val mid = j.optString("userId")
                if (mid.isNotBlank()) {
                    val isMod = j.optBoolean("isModerator", false)
                    moderatorIds = if (isMod) (moderatorIds + mid).distinct()
                    else moderatorIds - mid
                    val uname = j.optString(trRaw("userName")).ifBlank {
                        j.optString("actorId", mid)
                    }
                    if (mid == uid) {
                        showToast(
                            if (isMod) trRaw("Você agora é administrador") else trRaw("Você não é mais administrador"),
                            if (isMod) ToastType.SUCCESS else ToastType.INFO,
                        )
                    } else {
                        showToast(
                            if (isMod) trRaw("$uname agora é administrador") else trRaw("$uname não é mais administrador"),
                            if (isMod) ToastType.SUCCESS else ToastType.INFO,
                        )
                    }
                } else {
                    val ids = j.optJSONArray("moderatorIds")
                        ?: j.optJSONArray("moderators")
                    if (ids != null) {
                        moderatorIds = (0 until ids.length()).map { ids.optString(it) }
                    }
                }
            }
        })
        on("live_message_blocked", Emitter.Listener { args ->
            scope.launch { showToast(trRaw("Mensagem bloqueada"), ToastType.WARNING) }
        })

        // 7. Voz — entra na sala de áudio
        sfu.setScope(scope)
        sfu.callbacks = object : VoiceSfuService.Callbacks {
            override fun onSpeakingChange(s: Boolean) {
                speaking = s
                if (canSpeak) {
                    scope.launch {
                        try {
                            ApiClient.api.voiceRoomSpeaking(roomId,
                                mapOf("userId" to uid, "isSpeaking" to s))
                        } catch (_: Exception) {}
                    }
                }
            }
            override fun onError(msg: String) { showToast(msg, ToastType.WARNING) }
        }
        // Publica se já estou no palco; senão só o áudio dos falantes
        updateVoicePeers()
        if (canSpeak && micPerm) {
            scope.launch {
                try { sfu.start(roomId, uid, true) } catch (_: Exception) {}
            }
        } else {
            scope.launch {
                try { sfu.start(roomId, uid, false) } catch (_: Exception) {}
            }
        }

        // 8. Heartbeat a cada 25s (mantém a sala viva — igual web)
        while (true) {
            delay(25_000)
            try {
                ApiClient.api.voiceRoomHeartbeat(roomId, mapOf("userId" to uid))
            } catch (_: Exception) {}
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sfu.stop()
            scope.launch {
                try { ApiClient.api.leaveVoiceRoom(roomId, mapOf("userId" to uid)) }
                catch (_: Exception) {}
                SocketManager.leaveStream(roomId, uid)
            }
        }
    }

    // ── Ações ─────────────────────────────────────────────────────
    fun sendMessage() {
        val text = chatInput.trim().take(MAX_CHAT_TEXT_CHARS)
        if (text.isEmpty() || uid.isEmpty()) return
        // Web/StreamRoom: append otimista com bolha/quadro equipados, para o
        // "quadro de boia" aparecer também ao enviar a mensagem.
        appendVrChat(
            ChatMessage(
                id = "local_${System.currentTimeMillis()}",
                type = "chat",
                user = user?.name ?: "",
                userId = uid,
                message = text,
                avatar = user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "",
                avatarUrl = user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "",
                level = user?.level ?: 1,
                timestamp = System.currentTimeMillis(),
                gender = user?.gender ?: "",
                age = user?.age ?: 0,
                activeBubbleId = user?.activeBubbleId ?: "",
                activeFrameId = user?.activeFrameId ?: "",
            )
        )
        SocketManager.sendChat(roomId, uid, user?.name ?: "", text, user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")
        // Envia o quadro equipado também no evento; quem escuta lê
        // activeFrameId do payload.
        SocketManager.emit(
            "send_live_message",
            org.json.JSONObject().apply {
                put("streamId", roomId)
                put("userId", uid)
                put("userName", user?.name ?: "")
                put("text", text)
                put("userAvatar", user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")
                put("activeFrameId", user?.activeFrameId ?: "")
                put("activeBubbleId", user?.activeBubbleId ?: "")
            },
        )
        chatInput = ""
        // Referência chat-keyboard-sandbox: enviar fecha o teclado.
        chatOpen = false
        focusManager.clearFocus()
    }

    fun handleLike() {
        // Web (VoiceRoom.tsx handleLike): curtida é única por sessão; o
        // coração entra no chat via send_live_message (sem unlike/REST).
        if (isLiked) return
        isLiked = true
        likes += 1
        heartSeq += 1
        floatingHearts = floatingHearts + heartSeq
        if (uid.isNotEmpty()) {
            SocketManager.sendChat(roomId, uid, user?.name ?: "", "❤️", user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")
        }
    }

    fun handleFollow() {
        if (hostId.isEmpty()) return
        scope.launch {
            try {
                ApiClient.api.toggleFollow(hostId)
                isFollowed = !isFollowed
            } catch (_: Exception) {}
        }
    }

    // Web: handleFollowChatUser — botão "+" no chat (espectador).
    fun handleFollowChatUser(targetId: String) {
        if (targetId.isBlank() || targetId == uid || targetId == hostId) return
        scope.launch {
            try {
                ApiClient.api.toggleFollow(targetId)
                followedChatUsers = followedChatUsers + targetId
                showToast(trRaw("Seguindo usuário"), ToastType.SUCCESS)
            } catch (_: Exception) {}
        }
    }

    fun handlePayEntry() {
        isPaying = true
        scope.launch {
            try {
                val res = ApiClient.api.voiceRoomPayEntry(roomId, mapOf("userId" to uid))
                if (res["success"] as? Boolean == true) {
                    isLocked = false
                    entryFeeOpen = false
                    showToast(trRaw("Pagamento confirmado! Bem-vindo à sala."), ToastType.SUCCESS)
                    (res["remainingDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                    // Entra de verdade após pagar
                    try { ApiClient.api.joinVoiceRoom(roomId) } catch (_: Exception) {}
                } else {
                    showToast(res["message"]?.toString() ?: trRaw("Erro no pagamento"), ToastType.ERROR)
                }
            } catch (_: Exception) {
                showToast(trRaw("Erro no pagamento"), ToastType.ERROR)
            } finally { isPaying = false }
        }
    }

    fun handleToggleMute() {
        val newMuted = !isMuted
        isMuted = newMuted
        scope.launch {
            sfu.setMuted(newMuted)
            try {
                ApiClient.api.voiceRoomMute(roomId, mapOf("userId" to uid, "isMuted" to newMuted))
            } catch (_: Exception) {}
        }
    }

    // 🛡️ Moderação — paridade com StreamRoom/UserActionModal.tsx.
    fun handleKickUser(target: User) {
        if (target.id in setOf("adriano", "98501723", ":98501723")) {
            showToast(trRaw("Não é possível expulsar o dono"), ToastType.ERROR)
            return
        }
        scope.launch {
            try {
                ApiClient.api.kickUser(
                    roomId,
                    mapOf("userId" to target.id, "kickerId" to uid),
                )
                showToast(trRaw("${target.name} foi expulso"), ToastType.INFO)
            } catch (_: Exception) {}
        }
        slots = slots.map { slot ->
            if (slot.userId == target.id) slot.copy(
                userId = null, userName = "", avatar = null,
                isSpeaking = false, isMuted = false,
            ) else slot
        }
        onlineUsers = onlineUsers.filter {
            (it["id"] ?: it["userId"])?.toString() != target.id
        }
        moderatorIds = moderatorIds - target.id
        mutedIds = mutedIds - target.id
    }

    fun handleMakeModerator(target: User) {
        val isModNow = target.id in moderatorIds
        scope.launch {
            try {
                ApiClient.api.setModerator(
                    roomId,
                    mapOf("userId" to target.id, "hostId" to uid),
                )
            } catch (_: Exception) {}
        }
        moderatorIds = if (isModNow) moderatorIds - target.id else moderatorIds + target.id
        showToast(
            if (isModNow) trRaw("${target.name} removido dos moderadores.")
            else trRaw("${target.name} agora é moderador!"),
            if (isModNow) ToastType.INFO else ToastType.SUCCESS,
        )
    }

    fun handleMuteUser(target: User) {
        if (target.id == uid) return
        val isMutedNow = target.id in mutedIds
        mutedIds = if (isMutedNow) mutedIds - target.id else mutedIds + target.id
        showToast(
            if (isMutedNow) trRaw("${target.name} pode falar novamente.")
            else trRaw("${target.name} foi silenciado."),
            ToastType.INFO,
        )
        scope.launch {
            try {
                ApiClient.api.muteUser(
                    roomId,
                    mapOf(
                        "userId" to target.id,
                        "kickerId" to uid,
                        "muted" to !isMutedNow,
                    ),
                )
            } catch (_: Exception) {}
        }
    }

    fun handleTakeSlot(index: Int) {
        // Web: if (isLocked) return — sala trancada não sobe ao palco.
        if (isLocked) return
        scope.launch {
            try {
                val res = ApiClient.api.voiceRoomSlot(roomId,
                    mapOf("userId" to uid, "slotIndex" to index))
                val newSlots = parseSlots(res["slots"])
                if (newSlots.isNotEmpty()) slots = newSlots
                else {
                    // Recarrega sala se o response não trouxer slots
                    try {
                        val r = ApiClient.api.getVoiceRoom(roomId)
                        val rm = (r["room"] as? Map<String, Any?>) ?: r
                        slots = parseSlots(rm["slots"])
                    } catch (_: Exception) {}
                }
                // Web: setIsMuted(false) + toast "no palco".
                isMuted = false
                sfu.setMuted(false)
                showToast(trRaw("Você está no palco!"), ToastType.SUCCESS)
            } catch (e: Exception) {
                showToast(trRaw("Não foi possível subir no palco"), ToastType.ERROR)
            }
        }
    }

    fun handleReleaseSlot() {
        // Web: só sai se estiver num slot real (index 0 é o host).
        val mine = slots.firstOrNull { it.userId == uid } ?: return
        if (mine.index == 0) return
        scope.launch {
            try {
                ApiClient.api.voiceRoomSlotDelete(roomId, mapOf("userId" to uid))
                slots = slots.map { if (it.userId == uid) it.copy(userId = null, userName = "", avatar = null, isSpeaking = false, isMuted = false) else it }
                isMuted = false
                sfu.setMuted(false)
                sfu.stop()
                if (micPerm) scope.launch { try { sfu.start(roomId, uid, false) } catch (_: Exception) {} }
                // Web: toast "offStage".
                showToast(trRaw("Você saiu do palco"), ToastType.INFO)
            } catch (_: Exception) {}
        }
    }

    fun handleSendGift(gift: Map<String, Any?>, qty: Int) {
        scope.launch {
            try {
                val gname = (gift["name"] ?: gift["giftName"])?.toString() ?: return@launch
                val price = (gift["price"] as? Number)?.toInt() ?: 0
                val res = ApiClient.api.sendStreamGift(roomId, mapOf(
                    "fromUserId" to uid,
                    "toUserId" to hostId,
                    "giftName" to gname,
                    "amount" to qty,
                ))
                // Web: updateUser(updatedSender) — saldo real vindo do backend.
                (res["updatedSender"] as? Map<*, *>)?.get("diamonds")
                    ?.let { (it as? Number)?.toInt()?.let { d -> userDiamonds = d } }
                    ?: (res["userDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                giftEvents = giftEvents + GiftEvent(
                    senderName = user?.name ?: trRaw("Você"),
                    giftName = gname,
                    giftIcon = (gift["icon"] ?: gift["emoji"] ?: "🎁").toString(),
                    quantity = qty,
                )
                coins += price * qty
                // Ranking online: soma o valor doado pelo PRÓPRIO usuário.
                val added = price * qty
                val myRow = onlineUsers.any {
                    (it["userId"] ?: it["id"] ?: "").toString() == uid
                }
                if (myRow) {
                    onlineUsers = onlineUsers.map { u ->
                        if ((u["userId"] ?: u["id"] ?: "").toString() == uid) {
                            val old = (u["value"] as? Number)?.toInt() ?: 0
                            u + mapOf("value" to old + added)
                        } else u
                    }.sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
                } else if (uid.isNotBlank()) {
                    onlineUsers = (onlineUsers + mapOf(
                        "userId" to uid,
                        "id" to uid,
                        "name" to (user?.name ?: ""),
                        "userName" to (user?.name ?: ""),
                        "avatarUrl" to (user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: ""),
                        "avatar" to (user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: ""),
                        "level" to (user?.level ?: 1),
                        "value" to added,
                    )).sortedByDescending { (it["value"] as? Number)?.toInt() ?: 0 }
                }
                // Web: gift.triggersAutoFollow → segue o host se ainda não segue.
                val triggers = (gift["triggersAutoFollow"] as? Boolean) == true ||
                    (gift["autoFollow"] as? Boolean) == true
                if (triggers && !isFollowed && hostId.isNotEmpty()) {
                    try {
                        ApiClient.api.toggleFollow(hostId)
                        isFollowed = true
                    } catch (_: Exception) {}
                }
                showToast(trRaw("Presente enviado!"), ToastType.SUCCESS)
                // Ranking "Live" atualizado após o presente.
                try {
                    val rk = ApiClient.api.voiceRoomRanking(roomId)
                    liveRanking = (rk["ranking"] as? List<*>)?.mapNotNull { e ->
                        when (e) {
                            is Map<*, *> -> e.entries.associate { (k, v) -> k.toString() to v }
                            is JSONObject -> itToVrMap(e)
                            else -> null
                        }
                    } ?: emptyList()
                } catch (_: Exception) {}
            } catch (_: Exception) {
                showToast(trRaw("Falha ao enviar presente"), ToastType.ERROR)
            }
        }
    }

    fun handleLeave() {
        scope.launch {
            try { ApiClient.api.leaveVoiceRoom(roomId, mapOf("userId" to uid)) }
            catch (_: Exception) {}
            sfu.stop()
            SocketManager.leaveStream(roomId, uid)
            onBack()
        }
    }

    fun handleAcceptStageInvite() {
        val inv = stageInvite ?: return
        inviteResponding = true
        scope.launch {
            try {
                val rid = (inv["roomId"] ?: inv["room_id"] ?: roomId).toString()
                val res = ApiClient.api.voiceCohostRespond(rid, mapOf(
                    "userId" to uid, "respond" to "accept",
                    "userName" to (user?.name ?: ""),
                    "avatar" to (user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: ""),
                    "level" to (user?.level ?: 1),
                ))
                // Web: só confirma com res.success; erro mostra mensagem.
                if (res["success"] as? Boolean == true) {
                    val ns = parseSlots(res["slots"])
                    if (ns.isNotEmpty()) slots = ns
                    isMuted = false
                    sfu.setMuted(false)
                    showToast(trRaw("Você subiu no palco!"), ToastType.SUCCESS)
                } else {
                    showToast(
                        (res["error"] ?: res["message"])?.toString()
                            ?: trRaw("Falha ao aceitar convite"),
                        ToastType.ERROR,
                    )
                }
            } catch (_: Exception) {
                showToast(trRaw("Falha ao aceitar convite"), ToastType.ERROR)
            } finally {
                inviteResponding = false
                stageInvite = null
            }
        }
    }

    fun handleDeclineStageInvite() {
        val inv = stageInvite ?: return
        inviteResponding = true
        scope.launch {
            try {
                val rid = (inv["roomId"] ?: inv["room_id"] ?: roomId).toString()
                ApiClient.api.voiceCohostRespond(rid, mapOf(
                    "userId" to uid, "respond" to "decline",
                ))
            } catch (_: Exception) {}
            inviteResponding = false
            stageInvite = null
        }
    }

    // ══════════════════════════════════════════════════════════════
    // UI
    // ══════════════════════════════════════════════════════════════
    Box(Modifier.fillMaxSize().background(VrBg)) {

        // Vídeo/áudio de fundo invisível + gesto horizontal p/ UI
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val downX = down.position.x
                        val downY = down.position.y
                        var toggled = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val dx = change.position.x - downX
                            val dy = change.position.y - downY
                            if (!toggled && abs(dx) > 120f && abs(dx) > abs(dy) * 1.5f) {
                                toggled = true
                                if (!chatOpen) isUiVisible = !isUiVisible
                                change.consume()
                            }
                            if (!change.pressed) break
                        }
                    }
                }
                .clickable {
                    if (chatOpen) { chatOpen = false; chatInput = ""; focusManager.clearFocus() }
                },
        ) {
            if (loading) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = HostCyan, strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("Entrando na sala..."), color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
        }

        // Sala privada — bloqueio total
        if (isLocked && !isHost && !entryFeeOpen) {
            Column(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(
                            Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f))))
                        .border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Lock, null, tint = GoldLive, modifier = Modifier.size(48.dp)) }
                Spacer(Modifier.height(24.dp))
                Text(trRaw("Sala Privada"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(trRaw("Esta sala de voz é privada. Pague a taxa para entrar."),
                    color = MutedTxt, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp))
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
                    Text("$entryFee", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(8.dp))
                    Text(trRaw("taxa de entrada"), color = MutedTxt, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier.padding(horizontal = 32.dp).fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF))))
                        .clickable { handlePayEntry() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (isPaying) trRaw("Pagando...") else trRaw("💎 Pagar e entrar"),
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(trRaw("Saldo: ${userDiamonds}💎"), color = MutedTxt, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Sair"), color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                    modifier = Modifier.clickable { onBack() })
            }
        }

        // Modal de taxa de entrada (estilo PrivateRoomEntryModal)
        if (entryFeeOpen) {
            androidx.compose.ui.window.Dialog(onDismissRequest = {
                entryFeeOpen = false; onBack()
            }) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF181A24))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(72.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(
                                Color(0xFF22D3EE), Color(0xFF3B82F6))))
                            .border(2.dp, Color(0xFF181A24), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarUrl(hostAvatar, hostName, size = 64.dp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("Entrar na sala de @$hostName?"), color = Color.White,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text(trRaw("Esta é uma sala privada. Pague a taxa de entrada para participar."),
                        color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("💎", fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(trRaw("Taxa de entrada"), color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("$entryFee", color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Seu saldo: ${userDiamonds}💎"), color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.weight(1f).height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable { entryFeeOpen = false; onBack() },
                            contentAlignment = Alignment.Center,
                        ) { Text(trRaw("Sair"), color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold) }
                        Box(
                            Modifier.weight(1f).height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(
                                    Color(0xFF22D3EE), Color(0xFF3B82F6))))
                                .clickable(enabled = !isPaying) { handlePayEntry() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (isPaying) "..." else trRaw("Pagar e entrar"),
                                color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(trRaw("Recarregar diamantes"), color = HostCyan, fontSize = 12.sp,
                        modifier = Modifier.clickable { onOpenWallet() }.padding(top = 10.dp))
                }
            }
        }

        // Live encerrada
        if (streamEnded) {
            Column(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("🔴", fontSize = 44.sp)
                Spacer(Modifier.height(12.dp))
                Text(trRaw("Sala encerrada"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("O chat continua disponível"), color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }
        }

        // ═══ HEADER (idêntico ao StreamRoom) ═══
        if (showUi) Column(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                // Pill do host
                Row(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(GlassPill)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape)
                                .border(2.dp, LiveRed, CircleShape)
                                .padding(2.dp).clip(CircleShape).background(Color.Black),
                        ) {
                            UserAvatarUrl(hostAvatar, hostName, size = 36.dp)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f, fill = false)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(hostName, color = Color.White, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp))
                            Spacer(Modifier.width(4.dp))
                            CheckIcon(Modifier.size(14.dp), tint = Color(0xFF10B981))
                            Spacer(Modifier.width(2.dp))
                            LockIcon(Modifier.size(12.dp), tint = GoldLive)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EyeIcon(Modifier.size(12.dp), tint = Color.White.copy(alpha = 0.7f))
                            Spacer(Modifier.width(4.dp))
                            Text(trRaw("$roomViewers assistindo"), color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("  ·  ", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                            Text(trRaw("Nível $hostLevel"), color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (!isHost && hostId.isNotEmpty() && uid != hostId) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFBD00FF), Color(0xFFE7006E))))
                                .clickable { handleFollow() },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Default.Add, trRaw("Seguir"), tint = Color.White, modifier = Modifier.size(16.dp)) }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Top contribuidores
                        onlineUsers.filter { (it["value"] as? Number)?.toInt() != 0 }
                            .take(3).forEachIndexed { i, u ->
                            RankedAvatar(
                                rank = i + 1,
                                avatarUrl = (u["avatarUrl"] ?: u["avatar"])?.toString(),
                                name = (u["name"] ?: u[trRaw("userName")])?.toString(),
                                size = 28.dp,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        // Sino online
                        Box(
                            Modifier.height(40.dp).clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .clickable { showOnlineUsers = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, null, tint = Color.Black,
                                    modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("$onlineCount", color = Color.Black, fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        // Fechar
                        IconButton(
                            onClick = {
                                if (isHost) {
                                    scope.launch {
                                        try { ApiClient.api.endVoiceRoom(roomId, mapOf("userId" to uid)) }
                                        catch (_: Exception) {}
                                        handleLeave()
                                    }
                                } else handleLeave()
                            },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(GlassBtn),
                        ) {
                            Icon(Icons.Default.Close, trRaw("Sair"), tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Badges AO VIVO + Privada/Pública
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.livego.app.ui.screens.ui.LiveBadge()
                Row(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isPrivate) {
                        Icon(Icons.Default.Lock, null, tint = GoldLive, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(if (isPrivate) trRaw("Privada") else trRaw("Pública"), color = Color.White,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Stats: G coins + likes | @host
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.clickable { showRanking = true },
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFBBF24)),
                            contentAlignment = Alignment.Center) {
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
                        Text("$coins", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.width(16.dp))
                    Row(Modifier.clickable { handleLike() },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, trRaw("Curtir"),
                            tint = if (isLiked) Color(0xFFFB7185) else Color.White,
                            modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (likes >= 1000) "%.1fK".format(likes / 1000.0) else "$likes",
                            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("@$hostName", color = Color(0xFF9CA3AF), fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace)
            }
        }

        // ═══ PALCO ═══
        if (!loading && !isLocked) {
            // Ancorado no TOPO (como no web): os avatares ficam sempre acima
            // do chat/barra branca, mesmo com o teclado aberto.
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 140.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Chave de status
                Row(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(4.dp).clip(CircleShape).background(LiveRed))
                    Spacer(Modifier.width(4.dp))
                    Text(trRaw("Ao vivo"), color = Color.White.copy(alpha = 0.5f),
                        fontSize = 8.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(roomName, color = Color.White.copy(alpha = 0.4f),
                        fontSize = 8.sp, fontFamily = FontFamily.Monospace,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 150.dp))
                }
                Spacer(Modifier.height(if (chatOpen) 6.dp else 10.dp))

                // Host
                hostSlot?.let { hs ->
                    VrSlotAvatar(
                        slot = hs,
                        sizeDp = if (chatOpen) 50 else 58,
                        isHost = true,
                        isCurrentUser = hs.userId == uid,
                        onClick = {},
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(trRaw("Apresentador"), color = HostCyan, fontSize = 8.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(HostCyan.copy(alpha = 0.1f))
                            .border(1.dp, HostCyan.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp))
                }
                Spacer(Modifier.height(if (chatOpen) 8.dp else 14.dp))

                // Grade de assentos (4 colunas)
                Column(verticalArrangement = Arrangement.spacedBy(if (chatOpen) 6.dp else 10.dp)) {
                    participantSlots.chunked(4).forEach { rowSlots ->
                        Row(horizontalArrangement = Arrangement.spacedBy(if (chatOpen) 10.dp else 12.dp)) {
                            rowSlots.forEach { slot ->
                                VrSlotAvatar(
                                    slot = slot,
                                    sizeDp = if (chatOpen) 40 else 46,
                                    isHost = false,
                                    isCurrentUser = slot.userId == uid,
                                    onClick = {
                                        if (slot.userId == null) handleTakeSlot(slot.index)
                                    },
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (chatOpen) 6.dp else 10.dp))
                Text(
                    trRaw("$onStage/${maxSlots + 1} no palco · $roomViewers ouvindo"),
                    color = Color.White.copy(alpha = 0.35f), fontSize = 9.sp,
                )
                Text(trRaw("Toque em um slot vazio para subir ao palco"),
                    color = Color.White.copy(alpha = 0.25f), fontSize = 8.sp)
            }
        }

        // ═══ CHAT ═══
        // A barra "Diga oi..." fica FIXA no rodapé. Ao abrir o teclado, só as
        // mensagens sobem e a barra branca sobe colada ACIMA do teclado.
        if (showUi) Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(bottom = if (chatOpen) keyboardOffset + 44.dp else 64.dp),
        ) {
            LaunchedEffect(chatOpen) {
                if (chatOpen) {
                    delay(80)
                    runCatching { chatFocusRequester.requestFocus() }
                    runCatching { listState.animateScrollToItem(0) }
                }
            }
            Box(Modifier.fillMaxWidth()) {
                // Web: itens ocultos (entradas de outros para quem não é host,
                // mensagens vazias) NÃO entram na lista — senão o espaçamento
                // cria um vão e o balão "entrou na sala" sobe para fora da
                // barra "Diga oi...". Mesma regra da sala de transmissão.
                val visibleMessages = messages.filter { m ->
                    when {
                        m.type == "entry" -> isHost || m.userId == uid
                        else -> !(m.message ?: m.text).isNullOrBlank()
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().heightIn(max = if (chatOpen) 125.dp else 220.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    reverseLayout = true,
                ) {
                    // 🪧 Plaquinha do host como item do chat (web: nasce no fim
                    // da lista = embaixo, perto da barra; reverseLayout → first item).
                    val hn = hostNoticeState
                    if (hn != null && hn.active && hn.text.isNotBlank()) {
                        item(key = "host_notice_$hostNoticePulse") {
                            HostNoticeCard(
                                notice = PlaqueState(
                                    active = true,
                                    text = hn.text,
                                    hostName = hn.hostName.ifEmpty { hostName },
                                    hostAvatar = hn.hostAvatar.ifEmpty { hostAvatar ?: "" },
                                ),
                                pulse = hostNoticePulse,
                            )
                        }
                    }
                    items(visibleMessages.asReversed(), key = { it.id }) { msg ->
                        val target = userFromChatMessage(msg)
                        val canMod = (isHost || uid in moderatorIds) &&
                            isModerationMode &&
                            target.id != uid &&
                            msg.user != hostName
                        val showFollow = !isHost &&
                            target.id != uid &&
                            target.id != hostId
                        VrChatItem(
                            msg = msg,
                            isHost = isHost,
                            currentUser = user,
                            hostName = hostName,
                            canModerate = canMod,
                            showFollow = showFollow,
                            isFollowed = target.id in followedChatUsers,
                            onAvatarClick = { m ->
                                val t = userFromChatMessage(m)
                                if (t.id.isNotBlank()) onOpenProfile(t.id)
                            },
                            onModerate = { m -> userActionUser = userFromChatMessage(m) },
                            onFollow = { m ->
                                handleFollowChatUser(userFromChatMessage(m).id)
                            },
                        )
                    }
                }
                if (unreadChat > 0) {
                    Row(
                        Modifier.align(Alignment.TopStart).padding(top = 4.dp, start = 4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xE624181F))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .clickable {
                                unreadChat = 0
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("↓", color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text(trRaw("Novas mensagens${if (unreadChat > 0) " ($unreadChat)" else ""}"),
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        // Barra FIXA "Diga oi..." — não sobe nem desce; só ativa o input.
        // Oculta com o chat aberto: a barra branca já ocupa o rodapé e, com
        // adjustResize, as duas ficavam sobrepostas acima do teclado.
        if (showUi && !chatOpen) Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .height(64.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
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
                            tint = Color(0xFF737373), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(trRaw("Diga oi..."), color = Color(0xFF737373), fontSize = 16.sp,
                            fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(36.dp).clip(CircleShape)
                            .clickable { handleLike() },
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Favorite, trRaw("Curtir"),
                                tint = if (isLiked) Color(0xFFFB7185) else Color(0xFFF87171),
                                modifier = Modifier.size(22.dp))
                        }
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(999.dp))
                            .background(GiftPink)
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                            .clickable { showGift = true },
                            contentAlignment = Alignment.Center) {
                            Text("🎁", fontSize = 20.sp)
                        }
                        Box(Modifier.size(32.dp).clip(CircleShape)
                            .clickable { onOpenChat(hostId) },
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.ChatBubbleOutline, trRaw("Chat privado"),
                                tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                            if (unreadChat > 0) {
                                Box(Modifier.align(Alignment.TopEnd).size(8.dp).clip(CircleShape)
                                    .background(Color(0xFFEF4444)).border(1.dp, Color.Black, CircleShape))
                            }
                        }
                        Box(Modifier.size(32.dp).clip(RoundedCornerShape(999.dp))
                            .background(RouletteAmber.copy(alpha = 0.2f))
                            .clickable { showRoulette = true },
                            contentAlignment = Alignment.Center) {
                            VrRouletteIcon(Modifier.size(20.dp), Color(0xFFFCD34D))
                        }
                        if (isHost) {
                            Box(Modifier.size(32.dp).clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { showTools = true },
                                contentAlignment = Alignment.Center) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    repeat(3) {
                                        Box(Modifier.size(4.dp).clip(CircleShape).background(Color.White))
                                    }
                                }
                            }
                        }
                    }
                }

        // Barra BRANCA do input — sobe/desce colada no teclado.
        if (showUi && chatOpen) Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(999.dp)).background(Color.White)
                .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(MAX_CHAT_TEXT_CHARS) },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF171717), fontSize = 14.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                        modifier = Modifier.weight(1f).focusRequester(chatFocusRequester),
                        decorationBox = { inner ->
                            Box {
                                if (chatInput.isEmpty()) {
                                    Text(trRaw("Diga oi..."), color = Color(0xFF737373), fontSize = 14.sp)
                                }
                                inner()
                            }
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(36.dp).clip(CircleShape)
                        .background(if (chatInput.isNotBlank()) Color(0xFFF43F5E) else Color(0xFFE5E5E5))
                        .clickable(enabled = chatInput.isNotBlank()) { sendMessage() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Send, trRaw("Enviar"), tint = Color.White,
                            modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(32.dp).clip(CircleShape)
                        .clickable { chatOpen = false; chatInput = ""; focusManager.clearFocus() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color(0xFF737373),
                            modifier = Modifier.size(18.dp))
                    }
                }

        // ═══ FOOTER VOZ — microfone (só no palco, oculto com teclado) ═══
        if (canSpeak && !chatOpen && !streamEnded) {
            Row(
                Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 76.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Mic
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .background(if (isMuted) Color(0x40EF4444) else Color(0x4022D3EE))
                            .border(1.dp,
                                if (isMuted) Color(0x66EF4444) else Color(0x6622D3EE), CircleShape)
                            .clickable { handleToggleMute() },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isMuted) {
                            Icon(Icons.Default.MicOff, null, tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.Mic, null, tint = HostCyan, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(if (isMuted) trRaw("Mudo") else trRaw("Falando"),
                        color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
                }
                // Descer (se não for host slot)
                if ((mySlot?.index ?: 0) > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                                .clickable { handleReleaseSlot() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("↓", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(trRaw("Descer"), color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
                    }
                }
            }
        }

        // Presentes fixados
        if (showUi && pinnedGifts.isNotEmpty() && !chatOpen) {
            Column(
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 190.dp),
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
                                Text(label.ifBlank { (gift["name"] ?: trRaw("Presente")).toString() },
                                    color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 90.dp))
                                Spacer(Modifier.height(4.dp))
                                Text((gift["icon"] ?: gift["emoji"] ?: "🎁").toString(), fontSize = 36.sp)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Box(Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFFC10B8)),
                            contentAlignment = Alignment.Center) {
                            Text("♥", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Corações flutuantes
        if (showUi) Box(
            Modifier.align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 140.dp)
                .size(0.dp),
        ) {
            floatingHearts.forEach { id ->
                VrFloatingHeart(key = id, onDone = { floatingHearts = floatingHearts - id })
            }
        }

        // Presente animation
        giftEvents.lastOrNull()?.let { g ->
            Box(Modifier.align(Alignment.Center)) {
                GiftAnimationOverlay(gift = g, onFinished = { giftEvents = giftEvents.dropLast(1) })
            }
        }

        // Efeito de entrada — colado ACIMA da barra "Diga oi..." (web:
        // JoinEffectOverlay `fixed inset-0 flex items-end pb-64px`), nunca no
        // topo/meio da tela.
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

        ToastHost(toast, modifier = Modifier.align(Alignment.TopCenter).padding(top = 190.dp))

        // ═══ MODAIS ═══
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
            moderatorIds = moderatorIds,
            onClose = { showOnlineUsers = false },
            onSelectUser = { u ->
                showOnlineUsers = false
                if (u.id.isNotBlank()) onOpenProfile(u.id)
            },
        )

        StreamToolsModal(
            visible = showTools,
            onClose = { showTools = false },
            isHost = isHost,
            gifts = gifts,
            pinnedGifts = pinnedGifts,
            micMuted = isMuted,
            soundMuted = soundMuted,
            isModerationActive = isModerationMode,
            autoFollowEnabled = autoFollowEnabled,
            autoInviteEnabled = autoInviteEnabled,
            rouletteNotify = rouletteNotify,
            hostNoticeText = hostNoticeText,
            hostNoticeActive = hostNoticeState?.active == true,
            onToggleMic = { handleToggleMute() },
            onToggleSound = { soundMuted = !soundMuted },
            onToggleModeration = { isModerationMode = !isModerationMode },
            onToggleAutoFollow = { handleToggleAutoFollow() },
            onToggleAutoInvite = { handleToggleAutoInvite() },
            onToggleRouletteNotify = {
                rouletteNotify = !rouletteNotify
                if (rouletteNotify) {
                    SocketManager.sendChat(roomId, uid, user?.name ?: "",
                        "🎡 Roleta disponível no chat!", user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")
                }
            },
            onCoHost = { showTools = false; inviteMode = InviteMode.COHOST },
            onBattle = { showTools = false; inviteMode = InviteMode.BATTLE },
            onCall = { showTools = false; inviteMode = InviteMode.CALL },
            onInvite = { showTools = false; inviteMode = InviteMode.COHOST },
            onBeauty = { showTools = false; showToast(trRaw("Embelezamento indisponível na sala de voz"), ToastType.INFO) },
            onClarity = { showTools = false; showToast(trRaw("Clareza indisponível na sala de voz"), ToastType.INFO) },
            onPrivateChat = { showTools = false; com.livego.app.ui.screens.AppShellBridge.state.isPrivateChatModalOpen = true },
            onTranslation = { showTools = false; showTranslationSettings = true },
            onShare = { showTools = false; handleShareRoom() },
            onHostNoticeToggle = { active ->
                scope.launch {
                    hostNoticeCtl.update(
                        partialActive = active,
                        partialText = hostNoticeText.trim(),
                    )
                }
            },
            onHostNoticeSave = { text ->
                hostNoticeText = text
                scope.launch { hostNoticeCtl.update(partialText = text) }
            },
            onHostNoticeTextChange = { hostNoticeText = it.take(140) },
            onSavePinnedGifts = { entries -> pinnedGifts = entries },
            onSwitchCamera = { showToast(trRaw("Câmera indisponível na sala de voz"), ToastType.INFO) },
            onToast = { msg, type -> showToast(msg, type) },
            onReport = { showToast(trRaw("Denúncia enviada. Obrigado pelo feedback!"), ToastType.SUCCESS) },
            onHelp = { showToast(trRaw("Central de ajuda: livego.lat/ajuda"), ToastType.INFO) },
        )

        GiftModal(
            visible = showGift,
            onClose = { showGift = false },
            gifts = gifts,
            userDiamonds = userDiamonds,
            onSendGift = { g, qty -> handleSendGift(g, qty) },
            isBroadcaster = isHost,
            isVIP = user?.isVIP == true,
            currentUserId = user?.id ?: "",
            currentUserName = user?.name ?: "",
            onRecharge = { showGift = false; onOpenWallet() },
            onOpenVIPCenter = onOpenVIPCenter,
        )

        ContributionRankingModal(
            visible = showRanking,
            onClose = { showRanking = false },
            liveRanking = liveRanking,
            currentUser = user,
        )

        // 🛠 Ações do usuário (web: UserActionModal) — host/admin clicam no chat.
        userActionUser?.let { target ->
            StreamUserActionModal(
                user = target,
                currentUser = user,
                streamerId = hostId,
                isBroadcaster = isHost || uid in moderatorIds,
                moderatorIds = moderatorIds.toSet(),
                mutedIds = mutedIds.toSet(),
                canManageModerators = isHost,
                onClose = { userActionUser = null },
                onViewProfile = { id -> userActionUser = null; onOpenProfile(id) },
                onMention = { name ->
                    chatInput = (chatInput + "@$name ").take(MAX_CHAT_TEXT_CHARS)
                    chatOpen = true
                    userActionUser = null
                },
                onMakeModerator = { handleMakeModerator(target); userActionUser = null },
                onKick = { handleKickUser(target); userActionUser = null },
                onMute = { handleMuteUser(target); userActionUser = null },
            )
        }

        RouletteModal(
            visible = showRoulette,
            onClose = { showRoulette = false },
            ownerId = hostId.ifEmpty { uid },
            streamId = roomId,
            canEdit = isHost,
            currentUserId = uid,
            currentUserDiamonds = userDiamonds,
            onDiamondsChanged = { userDiamonds = it },
            onToast = { m, t -> toast = ToastData(m, t) },
        )

        // Tradução/legendas — mesmo modal do web (ToolsModal > Traduzir).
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

        inviteMode?.let { mode ->
            CoHostModal(
                visible = true,
                onClose = { inviteMode = null },
                streamId = roomId,
                mode = mode,
                currentUser = user,
                onInviteSent = { u -> toast = ToastData(trRaw("Convite enviado para ${u.name}"), ToastType.SUCCESS) },
                onOpenTimerSettings = {},
                onToast = { m, t -> toast = ToastData(m, t) },
            )
        }

        // Convite para subir no palco
        stageInvite?.let { inv ->
            val invName = (inv["inviterName"] ?: inv["inviter_name"] ?: trRaw("Usuário")).toString()
            val invAvatar = (inv["inviterAvatar"] ?: inv["inviter_avatar"])?.toString()
            androidx.compose.ui.window.Dialog(onDismissRequest = { stageInvite = null }) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF181A24))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(64.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF3B82F6))))
                            .border(2.dp, Color(0xFF181A24), CircleShape)
                            .padding(3.dp).clip(CircleShape).background(Color(0xFF0E0F13)),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarUrl(invAvatar, invName, size = 54.dp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("@$invName convidou você para o palco"),
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    Text(trRaw("Você poderá falar com microfone nesta sala."),
                        color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    Text(roomName, color = HostCyan.copy(alpha = 0.7f), fontSize = 10.sp,
                        modifier = Modifier.padding(top = 6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(HostCyan.copy(alpha = 0.1f))
                            .border(1.dp, HostCyan.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp))
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.weight(1f).height(42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable(enabled = !inviteResponding) { handleDeclineStageInvite() },
                            contentAlignment = Alignment.Center,
                        ) { Text(trRaw("Recusar"), color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold) }
                        Box(
                            Modifier.weight(1f).height(42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF22D3EE), Color(0xFF3B82F6))))
                                .clickable(enabled = !inviteResponding) { handleAcceptStageInvite() },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (inviteResponding) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text(trRaw("Aceitar"), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── SlotAvatar — avatar do palco (estilo TikTok) ──────────────────────
@Composable
private fun VrSlotAvatar(
    slot: VoiceSlotData,
    sizeDp: Int,
    isHost: Boolean,
    isCurrentUser: Boolean,
    onClick: () -> Unit,
) {
    val filled = slot.userId != null
    val speaking = filled && slot.isSpeaking && !slot.isMuted
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)) {
        Box(
            Modifier.size(sizeDp.dp)
                .clip(CircleShape)
                .then(if (filled) Modifier.background(Color(0xFF161A23)) else Modifier)
                .then(if (onClick != {}) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (filled) {
                // Anel de fala (pulsa) ou anel estático
                if (speaking) {
                    Box(Modifier.fillMaxSize().clip(CircleShape)
                        .border(2.dp, Brush.sweepGradient(
                            listOf(Color(0xFF22D3EE), Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF22D3EE))), CircleShape))
                } else {
                    Box(Modifier.fillMaxSize().clip(CircleShape)
                        .border(1.5.dp, if (isHost) HostCyan.copy(alpha = 0.7f)
                            else Color.White.copy(alpha = 0.15f), CircleShape))
                }
                Box(Modifier.size((sizeDp - 8).dp).clip(CircleShape).background(Color.Black)) {
                    UserAvatarUrl(slot.avatar, slot.userName.ifBlank { "?" }, size = (sizeDp - 8).dp)
                }
                // Badge mute
                if (slot.isMuted) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(14.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF43F5E))))
                            .border(1.5.dp, Color(0xFF0E0F13), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Default.MicOff, null, tint = Color.White, modifier = Modifier.size(8.dp)) }
                }
                // Badge host mic
                if (isHost) {
                    Box(
                        Modifier.align(Alignment.BottomCenter).offset(y = 4.dp).size(18.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF3B82F6))))
                            .border(1.5.dp, Color(0xFF0E0F13), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Default.Mic, null, tint = Color.White, modifier = Modifier.size(10.dp)) }
                }
            } else {
                // Slot vazio — círculo tracejado com "+"
                Box(
                    Modifier.fillMaxSize().clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", color = Color.White.copy(alpha = 0.4f),
                        fontSize = (sizeDp / 3).sp, fontWeight = FontWeight.Light)
                }
            }
        }
        if (filled && !isHost) {
            Text(
                slot.userName.ifBlank { "?" },
                color = if (isCurrentUser) HostCyan else Color.White.copy(alpha = 0.8f),
                fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp).widthIn(max = 72.dp),
            )
        } else if (!filled) {
            Text(trRaw("Subir"), color = Color.White.copy(alpha = 0.3f), fontSize = 8.sp,
                modifier = Modifier.padding(top = 3.dp))
        }
    }
}

// ── Item de chat (mesmos renderers do StreamRoom) ─────────────────────
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun VrChatItem(
    msg: ChatMessage,
    isHost: Boolean,
    currentUser: User?,
    hostName: String,
    canModerate: Boolean = false,
    showFollow: Boolean = false,
    isFollowed: Boolean = false,
    onAvatarClick: (ChatMessage) -> Unit = {},
    onModerate: (ChatMessage) -> Unit = {},
    onFollow: (ChatMessage) -> Unit = {},
) {
    when {
        msg.type == "entry" -> {
            if (!isHost && msg.userId != currentUser?.id) return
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
                onClick = { u -> onAvatarClick(msg) },
                onFollow = { u -> onFollow(msg) },
                isFollowed = isFollowed,
                isBroadcaster = isHost,
                isModerator = msg.isModerator == true,
                onModerationClick = null,
            )
        }
        msg.user == "Sistema" || msg.type == "system" -> {
            val isGift = msg.message?.contains("presente") == true ||
                msg.message?.contains("enviou") == true ||
                msg.message?.contains("moeda") == true
            val bg = if (isGift) Color(0xFF7C3AED).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f)
            val border = if (isGift) Color(0xFFA855F7).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f)
            val nameColor = if (isGift) Color(0xFFC084FC) else Color(0xFFFBBF24)
            val textColor = if (isGift) Color(0xFFEDE9FE) else Color(0xFFFEF3C7)
            Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)) {
                Row(
                    Modifier.widthIn(max = 260.dp)
                        .clip(RoundedCornerShape(10.dp)).background(bg)
                        .border(1.dp, border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(trRaw("Sistema:"), color = nameColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(4.dp))
                    Text(msg.message ?: msg.text ?: "", color = textColor, fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false))
                }
            }
        }
        msg.isCaption == true -> {
            Box(Modifier.fillMaxWidth().padding(vertical = 2.dp), contentAlignment = Alignment.Center) {
                Text("${msg.user ?: trRaw("Legenda")}: ${msg.message ?: msg.text ?: ""}",
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
        else -> {
            val isSelf = currentUser?.id == msg.userId || currentUser?.name == msg.user
            // "Quadro de boia" (bolha equipada) — também ao enviar mensagem.
            val bubble = BUBBLE_THEMES[msg.activeBubbleId]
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
                // Web: clique no avatar abre o perfil (presentes não navegam).
                UserAvatarUrl(
                    msg.avatarUrl.ifBlank { msg.avatar }, msg.user, size = 16.dp,
                    modifier = if (msg.isGift == true) Modifier
                    else Modifier.clickable { onAvatarClick(msg) },
                )
                Spacer(Modifier.width(6.dp))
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
                    Spacer(Modifier.width(4.dp))
                }
                Box(
                    Modifier.weight(1f, fill = false)
                        .widthIn(max = 260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (bubble != null) Modifier.shadow(
                                8.dp, RoundedCornerShape(12.dp),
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
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text("${msg.user ?: "?"}:", color = Color(0xFFF59E0B),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                modifier = if (canModerate) Modifier.clickable { onModerate(msg) }
                                else Modifier)
                            if (msg.isModerator == true) {
                                Box(Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(Brush.horizontalGradient(
                                        listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)) {
                                    Text(trRaw("Adm"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            // Web: engrenagem de moderação (host/adm em modo moderação).
                            if (canModerate) {
                                Box(
                                    Modifier.size(12.dp).clip(CircleShape)
                                        .clickable { onModerate(msg) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("⚙", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                                }
                            } else if (showFollow && !isFollowed) {
                                // Web: botão "+" para seguir quem falou no chat.
                                Box(
                                    Modifier.size(12.dp).clip(CircleShape)
                                        .background(Brush.linearGradient(
                                            listOf(Color(0xFFBD00FF), Color(0xFFECB2FF))))
                                        .clickable { onFollow(msg) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Add, trRaw("Seguir"), tint = Color.White,
                                        modifier = Modifier.size(8.dp))
                                }
                            }
                            VrLevelPill(msg.level ?: 1)
                            msg.age?.let { AgeBadge(msg.gender, it) }
                        }
                        // Texto abaixo do cabeçalho, ocupando a largura do balão.
                        Text(displayedMsg, color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            softWrap = true,
                            fontStyle = if (showTranslated) FontStyle.Italic
                                       else if (msg.isInterim == true) FontStyle.Italic
                                       else FontStyle.Normal)
                    }
                }
            }
        }
    }
}

/** Constrói User a partir de ChatMessage p/ UserActionModal (web: constructUserFromMessage). */
private fun userFromChatMessage(msg: ChatMessage): User {
    val id = msg.userId ?: msg.id
    return User(
        id = id,
        identification = id,
        name = msg.user ?: msg.username ?: trRaw("Usuário"),
        avatarUrl = msg.avatarUrl.ifBlank { msg.avatar },
        avatar = msg.avatar.ifBlank { msg.avatarUrl },
        level = msg.level ?: 1,
        gender = msg.gender,
        age = msg.age,
        activeFrameId = msg.activeFrameId,
        activeBubbleId = msg.activeBubbleId,
    )
}

@Composable
private fun VrLevelPill(level: Int) {
    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF64748B))
        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
        .padding(horizontal = 5.dp, vertical = 1.dp)) {
        Text(trRaw("Lvl. $level"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun VrRouletteIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFFFCD34D)) {
    androidx.compose.foundation.Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2
        drawCircle(tint, radius = r * 0.9f, center = c,
            style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        drawCircle(tint, radius = r * 0.3f, center = c)
        for (i in 0 until 4) {
            val angle = Math.toRadians(i * 90.0)
            drawLine(
                tint,
                androidx.compose.ui.geometry.Offset(
                    c.x + kotlin.math.cos(angle).toFloat() * r * 0.3f,
                    c.y + kotlin.math.sin(angle).toFloat() * r * 0.3f),
                androidx.compose.ui.geometry.Offset(
                    c.x + kotlin.math.cos(angle).toFloat() * r * 0.9f,
                    c.y + kotlin.math.sin(angle).toFloat() * r * 0.9f),
                strokeWidth = 2f,
            )
        }
    }
}

@Composable
private fun VrFloatingHeart(key: Int, onDone: () -> Unit) {
    val alpha = remember { androidx.compose.animation.core.Animatable(1f) }
    val offsetY = remember { androidx.compose.animation.core.Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(key) {
        scope.launch {
            delay(100)
            offsetY.animateTo(-300f, androidx.compose.animation.core.tween(1200))
            alpha.animateTo(0f, androidx.compose.animation.core.tween(400))
            onDone()
        }
    }
    Icon(
        Icons.Default.Favorite, null,
        tint = Color(0xFFFB7185).copy(alpha = alpha.value),
        modifier = Modifier.size(24.dp).graphicsLayer { translationY = offsetY.value },
    )
}

// ── Helpers ──────────────────────────────────────────────────────────
private fun itToVrMap(obj: JSONObject): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val k = keys.next().toString()
        map[k] = when (val v = obj.opt(k)) {
            is JSONObject -> itToVrMap(v)
            is org.json.JSONArray -> (0 until v.length()).map { v.opt(it) }
            JSONObject.NULL -> null
            else -> v
        }
    }
    return map
}
