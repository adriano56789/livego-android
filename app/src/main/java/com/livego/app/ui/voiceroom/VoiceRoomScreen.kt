package com.livego.app.ui.voiceroom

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
import com.livego.app.ui.screens.live.EntryChatMessage
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.EyeIcon
import com.livego.app.ui.screens.icons.LockIcon
import com.livego.app.ui.screens.live.GiftModal
import com.livego.app.ui.screens.live.OnlineUserItem
import com.livego.app.ui.screens.live.OnlineUsersModal
import com.livego.app.data.*
import com.livego.app.hooks.rememberKeyboardInset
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
 * chat TikTok, barra "Diga oi...", footer de microfone, WHIP/WHEP de áudio.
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
    val chatFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var unreadChat by remember { mutableIntStateOf(0) }

    // ── Social ────────────────────────────────────────────────────
    var likes by remember { mutableStateOf(0) }
    var coins by remember { mutableStateOf(0) }
    var isLiked by remember { mutableStateOf(false) }
    var isFollowed by remember { mutableStateOf(false) }
    var onlineCount by remember { mutableIntStateOf(1) }
    var onlineUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var floatingHearts by remember { mutableStateOf<List<Int>>(emptyList()) }
    var heartSeq by remember { mutableIntStateOf(0) }
    var giftEvents by remember { mutableStateOf<List<GiftEvent>>(emptyList()) }
    var pinnedGifts by remember { mutableStateOf<List<Pair<Map<String, Any?>, String>>>(emptyList()) }
    var hostNotice by remember { mutableStateOf<String?>(null) }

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
    var joinEffect by remember { mutableStateOf<Pair<String, String?>?>(null) }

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
    val roomName = (room?.get("name") as? String) ?: "Sala de Voz"
    val hostName = (room?.get("hostName") ?: room?.get("host_name")
        ?: room?.get("name"))?.toString() ?: "Host"
    val hostAvatar = (room?.get("hostAvatar") ?: room?.get("host_avatar"))?.toString()
    val hostLevel = ((room?.get("hostLevel") ?: room?.get("host_level") ?: room?.get("level")) as? Number)?.toInt() ?: 1
    val isPrivate = room?.get("isPrivate") as? Boolean == true
    val roomViewers = ((room?.get("viewers") as? Number)?.toInt()
        ?: (room?.get("viewerCount") as? Number)?.toInt() ?: onlineCount).coerceAtLeast(1)

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> micPerm = granted }
    LaunchedEffect(Unit) {
        micPerm = (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED)
        if (!micPerm) micLauncher.launch(Manifest.permission.RECORD_AUDIO)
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

    fun appendVrChat(msg: ChatMessage) {
        messages = (messages + msg).takeLast(100)
        val nearBottom = listState.layoutInfo.visibleItemsInfo
            .lastOrNull()?.index == messages.size - 2
        if (nearBottom || msg.userId == uid || msg.type == "entry") {
            scope.launch { listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0)) }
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
                userName = (m["userName"] ?: m["user_name"] ?: m["name"])?.toString() ?: "",
                avatar = (m["avatar"] ?: m["avatarUrl"] ?: m["avatar_url"])?.toString(),
                level = (m["level"] as? Number)?.toInt() ?: 1,
                isSpeaking = m["isSpeaking"] as? Boolean == true || m["speaking"] as? Boolean == true,
                isMuted = m["isMuted"] as? Boolean == true || m["muted"] as? Boolean == true,
            )
        }
    }

    fun updateVoicePeers() {
        // WHEP: reproduz quem está no palco (exceto eu)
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
        try {
            messages = ApiClient.api.getStreamMessages(roomId).takeLast(50)
        } catch (_: Exception) {}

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

        on("live_message", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val text = json.optString("message").ifBlank { json.optString("text") }
                if (text.isNotBlank()) {
                    val uo = json.optJSONObject("user")
                    val msg = ChatMessage(
                        id = json.optString("_id").ifBlank { json.optString("id") }
                            .ifBlank { "msg_${System.currentTimeMillis()}_${(0..9999).random()}" },
                        type = json.optString("type", "chat"),
                        user = json.optString("userName").ifBlank {
                            json.optString("username").ifBlank { uo?.optString("name") ?: "Usuário" } },
                        userId = json.optString("userId").ifBlank { json.optString("senderId") },
                        message = text,
                        avatar = json.optString("avatarUrl").ifBlank { json.optString("avatar")
                            .ifBlank { uo?.optString("avatar") } },
                        avatarUrl = json.optString("avatarUrl").ifBlank { uo?.optString("avatarUrl") },
                        level = json.optInt("level", uo?.optInt("level", 1) ?: 1),
                        isCaption = json.optBoolean("isCaption", false).takeIf { it },
                        isInterim = json.optBoolean("isInterim", false).takeIf { it },
                        isGift = json.optBoolean("isGift", json.optString("type") == "gift").takeIf { it },
                        gender = json.optString("gender").ifBlank { uo?.optString("gender") },
                        age = json.optInt("age", uo?.optInt("age", 0) ?: 0).takeIf { it > 0 },
                        isModerator = json.optBoolean("isModerator", uo?.optBoolean("isModerator", false) ?: false).takeIf { it },
                        username = json.optString("username").ifBlank { uo?.optString("username") },
                    )
                    appendVrChat(msg)
                }
            }
        })
        on("user_joined_stream", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val juid = json.optString("userId").ifBlank { json.optString("id") }
                if (juid.isNotBlank() && juid != uid) {
                    onlineCount += 1
                    joinEffect = Pair(
                        json.optString("userName").ifBlank { json.optString("name", "Alguém") },
                        json.optString("avatarUrl").ifBlank { json.optString("avatar") },
                    )
                }
                // Entrada: host vê todas; espectador só a própria
                if (isHost || juid == uid) {
                    appendVrChat(ChatMessage(
                        id = "entry_${juid}_${System.currentTimeMillis()}",
                        type = "entry",
                        user = json.optString("userName").ifBlank { json.optString("name", "Alguém") },
                        userId = juid,
                        avatar = json.optString("avatarUrl").ifBlank { json.optString("avatar") },
                        level = json.optInt("level", 1),
                        timestamp = System.currentTimeMillis(),
                    ))
                }
            }
        })
        on("viewer_left", Emitter.Listener { args ->
            scope.launch { onlineCount = (onlineCount - 1).coerceAtLeast(1) }
        })
        on("user_left_stream", Emitter.Listener { args ->
            scope.launch { onlineCount = (onlineCount - 1).coerceAtLeast(1) }
        })
        on("voice_slot_update", Emitter.Listener { args ->
            scope.launch {
                val json = args?.firstOrNull() as? JSONObject
                val newSlots = parseSlots(json?.opt("slots") ?: args?.firstOrNull())
                if (newSlots.isNotEmpty()) {
                    val oldSpeakerIds = slots.mapNotNull { it.userId }
                    slots = newSlots
                    val newSpeakerIds = newSlots.mapNotNull { it.userId }
                    // WHEP: entra quem subiu, sai quem desceu
                    newSpeakerIds.filter { it != uid && it !in oldSpeakerIds }.forEach { sfu.play(it) }
                    oldSpeakerIds.filter { it != uid && it !in newSpeakerIds }.forEach { sfu.stopPeer(it) }
                    // WHIP: se EU subi/desci do palco, republica
                    val wasOn = oldSpeakerIds.contains(uid)
                    val nowOn = newSpeakerIds.contains(uid)
                    if (nowOn != wasOn && micPerm) {
                        scope.launch {
                            try {
                                sfu.start(roomId, uid, nowOn)
                                if (nowOn) showToast("Você está no palco!", ToastType.SUCCESS)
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
                if (sid == uid) isMuted = m
            }
        })
        on("voice_viewer_count", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                json?.optInt("count", -1)?.takeIf { it >= 0 }?.let { onlineCount = it }
                    ?: json?.optInt("viewers", -1)?.takeIf { it >= 0 }?.let { onlineCount = it }
            }
        })
        on("voice_room_ended", Emitter.Listener {
            scope.launch { streamEnded = true }
        })
        on("voice_stage_invite", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                stageInvite = itToVrMap(json)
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
                    senderAvatar = json.optString("senderAvatar", json.optString("avatarUrl", json.optString("avatar", ""))),
                )
                if (giftEvents.size > 5) giftEvents = giftEvents.takeLast(5)
                coins += giftEvents.last().let { 0 }
            }
        })
        on("gift_received", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                giftEvents = giftEvents + GiftEvent(
                    senderName = json.optString("senderName", json.optString("fromName", "Alguém")),
                    giftName = json.optString("giftName", json.optString("name", "Presente")),
                    giftIcon = json.optString("giftIcon", json.optString("icon", "🎁")),
                    quantity = json.optInt("quantity", json.optInt("amount", 1)),
                    senderAvatar = json.optString("senderAvatar", json.optString("avatarUrl", json.optString("avatar", ""))),
                )
                if (giftEvents.size > 5) giftEvents = giftEvents.takeLast(5)
            }
        })
        on("live_coins_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                json?.optInt("coins", -1)?.takeIf { it >= 0 }?.let { coins = it }
            }
        })
        on("online_users_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                val arr = json?.optJSONArray("users")
                if (arr != null) {
                    onlineUsers = (0 until arr.length()).mapNotNull {
                        arr.optJSONObject(it)?.let(::itToVrMap)
                    }
                }
            }
        })
        on("user_kicked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                if (json?.optString("userId") == uid || json?.optString("id") == uid) {
                    showToast("Você foi removido da sala", ToastType.WARNING)
                    onBack()
                }
            }
        })
        on("moderator_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                val ids = json?.optJSONArray("moderatorIds")
                    ?: json?.optJSONArray("moderators")
                if (ids != null) {
                    moderatorIds = (0 until ids.length()).map { ids.optString(it) }
                }
            }
        })
        on("live_message_blocked", Emitter.Listener { args ->
            scope.launch { showToast("Mensagem bloqueada", ToastType.WARNING) }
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
        // Publica se já estou no palco; senão só WHEP dos falantes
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
        val text = chatInput.trim()
        if (text.isEmpty() || uid.isEmpty()) return
        SocketManager.sendChat(roomId, uid, user?.name ?: "", text, user?.avatarUrl ?: "")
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
                if (nowLiked) ApiClient.api.likeStream(roomId, emptyMap<String, Any>())
                else ApiClient.api.unlikeStream(roomId)
            } catch (_: Exception) {}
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

    fun handlePayEntry() {
        isPaying = true
        scope.launch {
            try {
                val res = ApiClient.api.voiceRoomPayEntry(roomId, mapOf("userId" to uid))
                if (res["success"] as? Boolean == true) {
                    isLocked = false
                    entryFeeOpen = false
                    showToast("Pagamento confirmado! Bem-vindo à sala.", ToastType.SUCCESS)
                    (res["remainingDiamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
                    // Entra de verdade após pagar
                    try { ApiClient.api.joinVoiceRoom(roomId) } catch (_: Exception) {}
                } else {
                    showToast(res["message"]?.toString() ?: "Erro no pagamento", ToastType.ERROR)
                }
            } catch (_: Exception) {
                showToast("Erro no pagamento", ToastType.ERROR)
            } finally { isPaying = false }
        }
    }

    fun handleToggleMute() {
        val newMuted = !isMuted
        isMuted = newMuted
        sfu.setMuted(newMuted)
        scope.launch {
            try {
                ApiClient.api.voiceRoomMute(roomId, mapOf("userId" to uid, "isMuted" to newMuted))
            } catch (_: Exception) {}
        }
    }

    // 🛡️ Moderação — paridade com StreamRoom/UserActionModal.tsx.
    fun handleKickUser(target: User) {
        if (target.id in setOf("adriano", "98501723", ":98501723")) {
            showToast("Não é possível expulsar o dono", ToastType.ERROR)
            return
        }
        scope.launch {
            try {
                ApiClient.api.kickUser(
                    roomId,
                    mapOf("userId" to target.id, "kickerId" to uid),
                )
                showToast("${target.name} foi expulso", ToastType.INFO)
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
            if (isModNow) "${target.name} removido dos moderadores."
            else "${target.name} agora é moderador!",
            if (isModNow) ToastType.INFO else ToastType.SUCCESS,
        )
    }

    fun handleMuteUser(target: User) {
        if (target.id == uid) return
        val isMutedNow = target.id in mutedIds
        mutedIds = if (isMutedNow) mutedIds - target.id else mutedIds + target.id
        showToast(
            if (isMutedNow) "${target.name} pode falar novamente."
            else "${target.name} foi silenciado.",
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
            } catch (e: Exception) {
                showToast("Não foi possível subir no palco", ToastType.ERROR)
            }
        }
    }

    fun handleReleaseSlot() {
        scope.launch {
            try {
                ApiClient.api.voiceRoomSlotDelete(roomId, mapOf("userId" to uid))
                slots = slots.map { if (it.userId == uid) it.copy(userId = null, userName = "", avatar = null, isSpeaking = false, isMuted = false) else it }
                sfu.stop()
                if (micPerm) scope.launch { try { sfu.start(roomId, uid, false) } catch (_: Exception) {} }
            } catch (_: Exception) {}
        }
    }

    fun handleSendGift(gift: Map<String, Any?>, qty: Int) {
        scope.launch {
            try {
                val gname = (gift["name"] ?: gift["giftName"])?.toString() ?: return@launch
                val price = (gift["price"] as? Number)?.toInt() ?: 0
                ApiClient.api.sendStreamGift(roomId, mapOf(
                    "fromUserId" to uid,
                    "toUserId" to hostId,
                    "giftName" to gname,
                    "amount" to qty,
                ))
                giftEvents = giftEvents + GiftEvent(
                    senderName = user?.name ?: "Você",
                    giftName = gname,
                    giftIcon = (gift["icon"] ?: gift["emoji"] ?: "🎁").toString(),
                    quantity = qty,
                )
                coins += price * qty
                showToast("Presente enviado!", ToastType.SUCCESS)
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
                showToast("Falha ao enviar presente", ToastType.ERROR)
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
                    "avatar" to (user?.avatarUrl ?: ""),
                    "level" to (user?.level ?: 1),
                ))
                showToast("Você subiu no palco!", ToastType.SUCCESS)
                val ns = parseSlots(res["slots"])
                if (ns.isNotEmpty()) slots = ns
            } catch (_: Exception) {
                showToast("Falha ao aceitar convite", ToastType.ERROR)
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
                    Text("Entrando na sala...", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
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
                Text("Sala Privada", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Esta sala de voz é privada. Pague a taxa para entrar.",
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
                    Text("taxa de entrada", color = MutedTxt, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier.padding(horizontal = 32.dp).fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF))))
                        .clickable { handlePayEntry() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (isPaying) "Pagando..." else "💎 Pagar e entrar",
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text("Saldo: ${userDiamonds}💎", color = MutedTxt, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Text("Sair", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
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
                    Text("Entrar na sala de @$hostName?", color = Color.White,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text("Esta é uma sala privada. Pague a taxa de entrada para participar.",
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
                        Text("Taxa de entrada", color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("$entryFee", color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Seu saldo: ${userDiamonds}💎", color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.weight(1f).height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable { entryFeeOpen = false; onBack() },
                            contentAlignment = Alignment.Center,
                        ) { Text("Sair", color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold) }
                        Box(
                            Modifier.weight(1f).height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(
                                    Color(0xFF22D3EE), Color(0xFF3B82F6))))
                                .clickable(enabled = !isPaying) { handlePayEntry() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (isPaying) "..." else "Pagar e entrar",
                                color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Recarregar diamantes", color = HostCyan, fontSize = 12.sp,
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
                Text("Sala encerrada", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("O chat continua disponível", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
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
                            Text("$roomViewers assistindo", color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("  ·  ", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                            Text("Nível $hostLevel", color = Color.White.copy(alpha = 0.7f),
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
                        ) { Icon(Icons.Default.Add, "Seguir", tint = Color.White, modifier = Modifier.size(16.dp)) }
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
                                name = (u["name"] ?: u["userName"])?.toString(),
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
                            Icon(Icons.Default.Close, "Sair", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Badges AO VIVO + Privada/Pública
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.clip(RoundedCornerShape(999.dp)).background(LiveRed)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White))
                    Spacer(Modifier.width(5.dp))
                    Text("AO VIVO", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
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
                    Text(if (isPrivate) "Privada" else "Pública", color = Color.White,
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
                            Text("G", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("$coins", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.width(16.dp))
                    Row(Modifier.clickable { handleLike() },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, "Curtir",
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
            Column(
                Modifier.align(Alignment.Center).fillMaxWidth().padding(top = 140.dp, bottom = 220.dp),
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
                    Text("Ao vivo", color = Color.White.copy(alpha = 0.5f),
                        fontSize = 8.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(roomName, color = Color.White.copy(alpha = 0.4f),
                        fontSize = 8.sp, fontFamily = FontFamily.Monospace,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 150.dp))
                }
                Spacer(Modifier.height(10.dp))

                // Host
                hostSlot?.let { hs ->
                    VrSlotAvatar(
                        slot = hs,
                        sizeDp = 58,
                        isHost = true,
                        isCurrentUser = hs.userId == uid,
                        onClick = {},
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Apresentador", color = HostCyan, fontSize = 8.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(HostCyan.copy(alpha = 0.1f))
                            .border(1.dp, HostCyan.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp))
                }
                Spacer(Modifier.height(14.dp))

                // Grade de assentos (4 colunas)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    participantSlots.chunked(4).forEach { rowSlots ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowSlots.forEach { slot ->
                                VrSlotAvatar(
                                    slot = slot,
                                    sizeDp = 46,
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
                Spacer(Modifier.height(10.dp))
                Text(
                    "$onStage/${maxSlots + 1} no palco · $roomViewers ouvindo",
                    color = Color.White.copy(alpha = 0.35f), fontSize = 9.sp,
                )
                Text("Toque em um slot vazio para subir ao palco",
                    color = Color.White.copy(alpha = 0.25f), fontSize = 8.sp)
            }
        }

        // ═══ CHAT ═══
        if (showUi) Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(bottom = keyboardOffset),
        ) {
            LaunchedEffect(chatOpen) {
                if (chatOpen) {
                    delay(80)
                    runCatching { chatFocusRequester.requestFocus() }
                    runCatching { listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0)) }
                }
            }
            Box(Modifier.fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().heightIn(max = if (chatOpen) 125.dp else 220.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        VrChatItem(
                            msg = msg,
                            isHost = isHost,
                            currentUser = user,
                            hostName = hostName,
                            onUserClick = { m ->
                                val target = userFromChatMessage(m)
                                if (target.id == uid) {
                                    onOpenProfile(target.id)
                                } else if (isHost || uid in moderatorIds) {
                                    userActionUser = target
                                } else {
                                    onOpenProfile(target.id)
                                }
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
                                scope.launch { listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0)) }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("↓", color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text("Novas mensagens${if (unreadChat > 0) " ($unreadChat)" else ""}",
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))

            // Barra de chat (mesma da live)
            if (!chatOpen) {
                Row(Modifier.fillMaxWidth().height(64.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .clickable { isUiVisible = true; chatOpen = true }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, null,
                            tint = Color(0xFF737373), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Diga oi...", color = Color(0xFF737373), fontSize = 16.sp,
                            fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(36.dp).clip(CircleShape)
                            .clickable { handleLike() },
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Favorite, "Curtir",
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
                            Icon(Icons.Outlined.ChatBubbleOutline, "Chat privado",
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
            } else {
                Row(Modifier.fillMaxWidth().height(44.dp)
                    .clip(RoundedCornerShape(999.dp)).background(Color.White)
                    .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(300) },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF171717), fontSize = 14.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                        modifier = Modifier.weight(1f).focusRequester(chatFocusRequester),
                        decorationBox = { inner ->
                            Box {
                                if (chatInput.isEmpty()) {
                                    Text("Diga oi...", color = Color(0xFF737373), fontSize = 14.sp)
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
                        Icon(Icons.AutoMirrored.Filled.Send, "Enviar", tint = Color.White,
                            modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(32.dp).clip(CircleShape)
                        .clickable { chatOpen = false; chatInput = ""; focusManager.clearFocus() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, "Fechar", tint = Color(0xFF737373),
                            modifier = Modifier.size(18.dp))
                    }
                }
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
                    Text(if (isMuted) "Mudo" else "Falando",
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
                        Text("Descer", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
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
                                Text(label.ifBlank { (gift["name"] ?: "Presente").toString() },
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

        // Efeito de entrada
        joinEffect?.let { (name, _) ->
            JoinEffectOverlay(
                userName = name,
                onFinished = { joinEffect = null },
            )
        }

        // Aviso do host
        hostNotice?.let { notice ->
            HostNoticePlaque(text = notice, onDismiss = { hostNotice = null },
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 150.dp))
        }

        ToastHost(toast, modifier = Modifier.align(Alignment.TopCenter).padding(top = 190.dp))

        // ═══ MODAIS ═══
        if (showOnlineUsers) OnlineUsersModal(
            users = onlineUsers.map { m ->
                OnlineUserItem(
                    id = (m["userId"] ?: m["id"] ?: "").toString(),
                    name = (m["name"] ?: m["username"] ?: "").toString(),
                    avatarUrl = (m["avatarUrl"] ?: m["avatar"] ?: "").toString(),
                    level = (m["level"] as? Number)?.toInt() ?: 1,
                    value = (m["value"] as? Number)?.toInt() ?: 0,
                    quality = (m["quality"] as? Number)?.toInt(),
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
            hostNoticeActive = hostNotice != null,
            onToggleMic = { handleToggleMute() },
            onToggleSound = { showToast("Som indisponível na sala de voz", ToastType.INFO) },
            onToggleModeration = { isModerationMode = !isModerationMode },
            onToggleAutoFollow = { autoFollowEnabled = !autoFollowEnabled },
            onToggleAutoInvite = { autoInviteEnabled = !autoInviteEnabled },
            onToggleRouletteNotify = {
                rouletteNotify = !rouletteNotify
                if (rouletteNotify) {
                    SocketManager.sendChat(roomId, uid, user?.name ?: "",
                        "🎡 Roleta disponível no chat!", user?.avatarUrl ?: "")
                }
            },
            onCoHost = { showTools = false; inviteMode = InviteMode.COHOST },
            onBattle = { showTools = false; inviteMode = InviteMode.BATTLE },
            onCall = { showTools = false; inviteMode = InviteMode.CALL },
            onInvite = { showTools = false; inviteMode = InviteMode.COHOST },
            onBeauty = { showTools = false; showToast("Embelezamento indisponível na sala de voz", ToastType.INFO) },
            onClarity = { showTools = false; showToast("Clareza indisponível na sala de voz", ToastType.INFO) },
            onPrivateChat = { showTools = false; com.livego.app.ui.screens.AppShellBridge.state.isPrivateChatModalOpen = true },
            onTranslation = { showTools = false; showToast("Tradução indisponível na sala de voz", ToastType.INFO) },
            onShare = { showTools = false; showToast("Compartilhar indisponível na sala de voz", ToastType.INFO) },
            onHostNoticeToggle = { active ->
                hostNotice = if (active && hostNoticeText.isNotBlank()) hostNoticeText.trim() else null
            },
            onHostNoticeSave = { text -> hostNotice = text },
            onHostNoticeTextChange = { hostNoticeText = it.take(140) },
            onSavePinnedGifts = { entries -> pinnedGifts = entries },
            onSwitchCamera = { showToast("Câmera indisponível na sala de voz", ToastType.INFO) },
            onToast = { msg, type -> showToast(msg, type) },
            onReport = { showToast("Denúncia enviada. Obrigado pelo feedback!", ToastType.SUCCESS) },
            onHelp = { showToast("Central de ajuda: livego.store/ajuda", ToastType.INFO) },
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
                    chatInput = (chatInput + "@$name ").take(300)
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

        inviteMode?.let { mode ->
            CoHostModal(
                visible = true,
                onClose = { inviteMode = null },
                streamId = roomId,
                mode = mode,
                currentUser = user,
                onInviteSent = { u -> toast = ToastData("Convite enviado para ${u.name}", ToastType.SUCCESS) },
                onOpenTimerSettings = {},
                onToast = { m, t -> toast = ToastData(m, t) },
            )
        }

        // Convite para subir no palco
        stageInvite?.let { inv ->
            val invName = (inv["inviterName"] ?: inv["inviter_name"] ?: "Usuário").toString()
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
                    Text("@$invName convidou você para o palco",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    Text("Você poderá falar com microfone nesta sala.",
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
                        ) { Text("Recusar", color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold) }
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
                                Text("Aceitar", color = Color.White, fontWeight = FontWeight.Bold)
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
            Text("Subir", color = Color.White.copy(alpha = 0.3f), fontSize = 8.sp,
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
    onUserClick: (ChatMessage) -> Unit,
) {
    when {
        msg.type == "entry" -> {
            if (!isHost && msg.userId != currentUser?.id) return
            EntryChatMessage(
                name = msg.user ?: "Alguém",
                avatarUrl = msg.avatarUrl ?: msg.avatar ?: "",
                level = msg.level ?: 1,
                gender = msg.gender ?: "",
                age = msg.age ?: 0,
                activeFrameId = msg.activeFrameId ?: "",
                isSelf = msg.userId == currentUser?.id,
                isBroadcaster = isHost,
                isModerator = msg.isModerator == true,
                entryText = "entrou na sala",
                onClick = { onUserClick(msg) },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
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
                    Modifier.clip(RoundedCornerShape(10.dp)).background(bg)
                        .border(1.dp, border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text("Sistema:", color = nameColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(4.dp))
                    Text(msg.message ?: msg.text ?: "", color = textColor, fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
        msg.isCaption == true -> {
            Box(Modifier.fillMaxWidth().padding(vertical = 2.dp), contentAlignment = Alignment.Center) {
                Text("${msg.user ?: "Legenda"}: ${msg.message ?: msg.text ?: ""}",
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
        else -> {
            val isSelf = currentUser?.id == msg.userId || currentUser?.name == msg.user
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatarUrl(msg.avatarUrl ?: msg.avatar, msg.user, size = 16.dp)
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier.weight(1f, fill = false)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .clickable { onUserClick(msg) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text("${msg.user ?: "?"}:", color = Color(0xFFF59E0B),
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onUserClick(msg) })
                        if (msg.isModerator == true) {
                            Box(Modifier.clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(
                                    listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))))
                                .padding(horizontal = 4.dp, vertical = 1.dp)) {
                                Text("Adm", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        VrLevelPill(msg.level ?: 1)
                        msg.age?.let { VrAgePill(msg.gender, it) }
                        Text(msg.message ?: msg.text ?: "", color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            fontStyle = if (msg.isInterim == true) FontStyle.Italic else FontStyle.Normal)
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
        name = msg.user ?: msg.username ?: "Usuário",
        avatarUrl = msg.avatarUrl ?: msg.avatar,
        avatar = msg.avatar,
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
        Text("Lvl. $level", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun VrAgePill(gender: String?, age: Int?) {
    val isMale = gender == "male"
    val displayAge = if (age != null && age > 0) age else 18
    Box(Modifier.clip(RoundedCornerShape(999.dp))
        .background(if (isMale) Color(0xFF2979FF) else Color(0xFFFF4081))
        .padding(horizontal = 6.dp, vertical = 2.dp)) {
        Text("${if (isMale) "♂" else "♀"} $displayAge", color = Color.White,
            fontSize = 9.sp, fontWeight = FontWeight.Bold)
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
