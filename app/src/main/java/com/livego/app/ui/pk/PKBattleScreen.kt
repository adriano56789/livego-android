package com.livego.app.ui.pk

import com.livego.app.ui.screens.i18n.trRaw

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.livego.app.core.Env
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ChatMessage
import com.livego.app.data.SocketManager
import com.livego.app.data.User
import com.livego.app.ui.components.PKBattleStartAnimation
import com.livego.app.ui.components.ToastType
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.modals.*
import com.livego.app.ui.screens.ContributionRankingModal
import com.livego.app.ui.screens.live.GiftModal
import com.livego.app.ui.screens.live.OnlineUserItem
import com.livego.app.ui.screens.live.OnlineUsersModal
import com.livego.app.hooks.rememberKeyboardInset
import com.livego.app.ui.stream.*
import com.livego.app.ui.theme.*
import io.socket.emitter.Emitter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Batalha PK — réplica fiel de components/PKBattleScreen.tsx (web).
 *
 * Layout idêntico: header "BATALHA PK" + sino + fechar; duas pílulas de
 * perfil (host anel rosa / oponente anel azul) com placar em G; badges
 * AO VIVO + Privada/Pública; barra VS em gradiente com diamante central e
 * cronômetro; split 50/50 dos dois vídeos LiveKit; chat flutuante sobre o vídeo com
 * os MESMOS componentes da sala (StreamChatItem/SystemPill/HostNoticeCard);
 * barra inferior "Diga oi..." + ações (coração, presente, privado, roleta,
 * ferramentas); countdown 3-2-1-GO; overlay de resultado com top
 * contribuidores.
 *
 * Estado global: PkBattleStore (pk_battle_start/end, pk_score_update,
 * pk_heart_update) — mesmo papel do App.tsx do web.
 */
@Composable
fun PKBattleScreen(
    pkId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onOpenPrivateChat: (String) -> Unit = {},
    onOpenFriendRequests: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenVIPCenter: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = AuthStore.user.collectAsState().value

    PkBattleStore.ensureListening()
    val battle = PkBattleStore.battle

    // ── Lados da batalha ──────────────────────────────────────────
    val myIsA = battle?.mySideIsA ?: true
    val sideA = battle?.sideA
    val sideB = battle?.sideB
    val oppSide = if (myIsA) sideB else sideA
    val mySide = if (myIsA) sideA else sideB

    fun sideUserId(s: PkBattleStore.Side?) = s?.userId ?: ""
    fun sideName(s: PkBattleStore.Side?) = s?.name ?: trRaw("Streamer")
    fun sideAvatar(s: PkBattleStore.Side?) = s?.avatar

    // IDs de stream p/ LiveKit — streamKey canônico = stream_<hostId>
    val myStreamKey = "stream_${user?.id ?: sideUserId(mySide)}"
    val oppStreamKey = "stream_${sideUserId(oppSide).ifBlank { user?.id ?: "" }}"
    val chatStreamId = battle?.streamId?.ifBlank { null } ?: myStreamKey

    // ── Placar (web: myScore/opponentScore mapeados por isChallenger) ──
    val rawScoreA = battle?.scoreA ?: 0
    val rawScoreB = battle?.scoreB ?: 0
    val myScore = if (myIsA) rawScoreA else rawScoreB
    val oppScore = if (myIsA) rawScoreB else rawScoreA
    val myHeartsCount = if (myIsA) (battle?.heartsA ?: 0) else (battle?.heartsB ?: 0)
    val oppHeartsCount = if (myIsA) (battle?.heartsB ?: 0) else (battle?.heartsA ?: 0)

    // ── Timer (web: countdown 3-2-1-GO → cronômetro oficial) ──────
    var timeLeft by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableStateOf<Int?>(3) }
    var battleDurationMin by remember { mutableIntStateOf(5) }

    // ── UI / gestos ───────────────────────────────────────────────
    var isUiVisible by remember { mutableStateOf(true) }
    var chatOpen by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    val chatFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val imePx by rememberKeyboardInset()
    val imeHeight = with(androidx.compose.ui.platform.LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (chatOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "pkKeyboardOffset",
    )
    var unreadChat by remember { mutableIntStateOf(0) }

    // ── Chat ──────────────────────────────────────────────────────
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    val listState = rememberLazyListState()

    // ── Presença / moderação ──────────────────────────────────────
    var onlineUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var viewers by remember { mutableIntStateOf(1) }
    var moderatorIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mutedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isModerationMode by remember { mutableStateOf(false) }

    // ── Estado da live (toggles do host / mutes locais) ───────────
    var micMuted by remember { mutableStateOf(false) }
    var soundMuted by remember { mutableStateOf(false) }
    var isLocalMuted by remember { mutableStateOf(false) }
    var isOpponentMuted by remember { mutableStateOf(false) }
    var autoFollowEnabled by remember { mutableStateOf(false) }
    var autoInviteEnabled by remember { mutableStateOf(false) }
    var streamInfo by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var userDiamonds by remember { mutableIntStateOf(user?.diamonds ?: 0) }

    // ── Modais ────────────────────────────────────────────────────
    var showTools by remember { mutableStateOf(false) }
    var showOnline by remember { mutableStateOf(false) }
    var showRanking by remember { mutableStateOf(false) }
    var showGift by remember { mutableStateOf(false) }
    var showRoulette by remember { mutableStateOf(false) }
    var showBeauty by remember { mutableStateOf(false) }
    var showCohost by remember { mutableStateOf(false) }
    var actionUser by remember { mutableStateOf<User?>(null) }
    var showBattleStartAnim by remember { mutableStateOf(false) }
    var battleStartShown by remember { mutableStateOf(false) }
    var giftCatalog by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }

    // ── Efeitos visuais ───────────────────────────────────────────
    var hearts by remember { mutableStateOf<List<Triple<Int, Float, Float>>>(emptyList()) }
    var heartSeq by remember { mutableIntStateOf(0) }
    var giftEvents by remember { mutableStateOf<List<GiftEvent>>(emptyList()) }
    var pkContributors by remember { mutableStateOf<Pair<List<Map<String, Any?>>, List<Map<String, Any?>>>?>(null) }

    var toast by remember { mutableStateOf<Pair<String, ToastType>?>(null) }
    fun showToast(msg: String, type: ToastType = ToastType.INFO) { toast = msg to type }

    val isBroadcaster = true // PK só abre p/ os dois hosts (web: isPKBattleActive p/ participantes)
    val streamerName = sideName(mySide)
    val streamerAvatar = sideAvatar(mySide)
    val oppName = sideName(oppSide)
    val oppAvatar = sideAvatar(oppSide)
    val oppUserId = sideUserId(oppSide)

    // ── Players LiveKit (100% SFU, sem SRS) ───────────────────────
    // Esquerda = meu stream, direita = oponente. Cada lado publica na sua
    // sala e assiste à do outro via LiveKit. Duas instâncias (rooms distintas).
    val lkSelf = remember { com.livego.app.services.LiveKitLiveService() }
    val lkOpp = remember { com.livego.app.services.LiveKitLiveService() }
    val eglBase = remember { livekit.org.webrtc.EglBase.create() }
    val rendererA = remember { livekit.org.webrtc.SurfaceViewRenderer(context) }
    val rendererB = remember { livekit.org.webrtc.SurfaceViewRenderer(context) }
    var lkSelfRoom by remember { mutableStateOf<io.livekit.android.room.Room?>(null) }
    var lkOppRoom by remember { mutableStateOf<io.livekit.android.room.Room?>(null) }
    var lkError by remember { mutableStateOf<String?>(null) }

    // ── Mount: dados iniciais (web: getPKBattle sync + online users +
    //    moderadores + kick check) ─────────────────────────────────
    LaunchedEffect(pkId) {
        rendererA.init(eglBase.eglBaseContext, null)
        rendererA.setEnableHardwareScaler(true)
        rendererB.init(eglBase.eglBaseContext, null)
        rendererB.setEnableHardwareScaler(true)
        try {
            val b = ApiClient.api.getPkBattle(pkId)
            val status = (b["status"] ?: "").toString()
            if (status.isNotBlank() && status != "active") return@LaunchedEffect
            val durSec = (b["durationSeconds"] ?: b["duration"])?.let {
                (it as? Number)?.toInt() ?: it.toString().toIntOrNull()
            } ?: 0
            val startedAt = b["startedAt"]?.toString()
            if (durSec > 0) {
                battleDurationMin = maxOf(1, durSec / 60)
                val startedMs = try {
                    java.time.Instant.parse(startedAt).toEpochMilli()
                } catch (_: Exception) { 0L }
                if (startedMs > 0) {
                    val elapsed = ((System.currentTimeMillis() - startedMs) / 1000).toInt()
                    timeLeft = maxOf(0, durSec - elapsed)
                    if (elapsed > 4) countdown = null // battle já corria → pula 3-2-1
                } else timeLeft = durSec
            }
            // Placar real do banco
            val sa = (b["scoreA"] as? Number)?.toInt() ?: 0
            val sb = (b["scoreB"] as? Number)?.toInt() ?: 0
            // PkBattleStore já mapeia; se vazio, semeia via result map não — placar
            // chega via socket; aqui só garantimos mínimo.
            if (battle == null && sa == 0 && sb == 0) { /* offline: local segue */ }
        } catch (_: Exception) {}

        // Info da MINHA live (privacidade, viewers, categoria)
        try {
            val det = ApiClient.api.getLiveDetails(myStreamKey)
            streamInfo = det
            viewers = ((det["viewers"] ?: det["viewerCount"]) as? Number)?.toInt() ?: 1
            autoFollowEnabled = det["isAutoFollowEnabled"] as? Boolean ?: false
            autoInviteEnabled = det["isAutoPrivateInviteEnabled"] as? Boolean
                ?: det["isAutoInviteEnabled"] as? Boolean ?: false
            micMuted = det["isMicrophoneMuted"] as? Boolean ?: false
            soundMuted = det["isStreamMuted"] as? Boolean ?: false
        } catch (_: Exception) {}

        // Espectadores online (web: getStreamOnlineUsers)
        try {
            onlineUsers = ApiClient.api.getStreamOnlineUsers(chatStreamId)
        } catch (_: Exception) { onlineUsers = emptyList() }

        // Moderadores / silenciados (web: getStreamModerators + getStreamMuted)
        try {
            val mods = ApiClient.api.getModerators(chatStreamId)
            val list = (mods["moderators"] ?: mods["moderatorIds"] ?: emptyList<Any>()) as? List<*>
            moderatorIds = list?.map { it.toString() }?.toSet() ?: emptySet()
        } catch (_: Exception) {}
        try {
            val muted = ApiClient.api.getMutedUsers(chatStreamId)
            val list = (muted["muted"] ?: muted["mutedIds"] ?: muted["users"] ?: emptyList<Any>()) as? List<*>
            mutedIds = list?.map { it.toString() }?.toSet() ?: emptySet()
        } catch (_: Exception) {}

        // Kick check na entrada (web: checkStreamKicked ~1.2s)
        delay(1200)
        try {
            val r = ApiClient.api.checkProtectionKick(streamId = chatStreamId, userId = user?.id)
            if (r["kicked"] as? Boolean == true) {
                showToast(trRaw("Você foi removido da sala"), ToastType.ERROR)
                onBack()
            }
        } catch (_: Exception) {}

        // Diamonds atuais
        try {
            val me = ApiClient.api.getUser(user?.id ?: "")
            (me["diamonds"] as? Number)?.toInt()?.let { userDiamonds = it }
        } catch (_: Exception) {}
    }

    // ── Socket: chat + presença + moderação (mesma receita da StreamRoom) ──
    val seenMsgIds = remember { mutableSetOf<String>() }
    val seenEntryIds = remember { mutableSetOf<String>() }
    val seenGiftKeys = remember { mutableSetOf<String>() }

    fun appendChat(msg: ChatMessage) {
        messages = (messages + msg).takeLast(100)
        val nearBottom = listState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
        if (nearBottom || msg.userId == user?.id || msg.type == "entry") {
            scope.launch { listState.animateScrollToItem(0) }
        } else unreadChat += 1
    }
    fun upsertChat(msg: ChatMessage) {
        messages = messages.filter { it.id != msg.id }
        appendChat(msg)
    }

    // ── Handlers ──────────────────────────────────────────────────
    var endRequested by remember { mutableStateOf(false) }
    fun requestBattleEnd() {
        if (endRequested) return
        endRequested = true
        scope.launch {
            try {
                ApiClient.api.endPk(mapOf("userId" to (user?.id ?: ""), "streamId" to chatStreamId))
            } catch (_: Exception) {}
        }
        // Fallback: se pk_battle_end não chegar em 8s e não há resultado → sai
        scope.launch {
            delay(8000)
            if (PkBattleStore.battle?.result == null) {
                PkBattleStore.dismiss()
                onBack()
            }
        }
    }

    // Semeia entrada do próprio usuário (web: useEffect currentUserEntryMessage)
    LaunchedEffect(chatStreamId) {
        user?.let {
            appendChat(ChatMessage(
                id = "entry_self_${System.currentTimeMillis()}", type = "entry",
                user = it.name, userId = it.id,
                avatar = it.avatarUrl.ifBlank { it.avatar },
                avatarUrl = it.avatarUrl.ifBlank { it.avatar },
                level = it.level, timestamp = System.currentTimeMillis(),
            ))
        }
    }

    // Join na sala de chat da PK + handlers socket
    DisposableEffect(chatStreamId) {
        val listeners = mutableListOf<Pair<String, Emitter.Listener>>()
        fun on(ev: String, l: Emitter.Listener) { SocketManager.on(ev, l); listeners += ev to l }

        SocketManager.joinStream(chatStreamId, user?.id ?: "", user?.name ?: "", user?.let { it.avatarUrl.ifBlank { it.avatar } } ?: "")

        on("live_message", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val uid = json.optString("userId")
                if (uid.isNotBlank() && uid == user?.id && !json.optBoolean("isRoulette")) return@launch
                val mid = json.optString("id").ifBlank { json.optString("_id") }
                val key = mid.ifBlank { "${uid}_${json.optString("text")}_${json.optString("timestamp")}" }
                if (!seenMsgIds.add(key)) return@launch
                com.livego.app.ui.stream.parseLiveMessage(json)?.let { appendChat(it) }
            }
        })

        fun handleJoin(json: JSONObject) {
            val juid = json.optString("userId").ifBlank { json.optString("id") }
            if (juid.isBlank()) return
            if (!seenEntryIds.add("${chatStreamId}_$juid")) return
            viewers = (viewers + 1).coerceAtLeast(1)
            if (juid == user?.id) return
            val avatar = json.optString("userAvatar")
                .ifBlank { json.optString("avatarUrl") }
                .ifBlank { json.optString("avatar") }
            appendChat(ChatMessage(
                id = "entry_${juid}_${System.currentTimeMillis()}", type = "entry",
                user = json.optString(trRaw("userName")).ifBlank { json.optString("name", trRaw("Alguém")) },
                userId = juid,
                avatar = avatar,
                avatarUrl = avatar,
                level = json.optInt("userLevel", json.optInt("level", 1)),
                timestamp = System.currentTimeMillis(),
            ))
        }
        listOf("user_joined_stream", "user:join", "user_joined_chat").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                (args?.firstOrNull() as? JSONObject)?.let { scope.launch { handleJoin(it) } }
            })
        }
        listOf("user_left_stream", "user_left", "user_left_chat").forEach { ev ->
            on(ev, Emitter.Listener {
                scope.launch { viewers = (viewers - 1).coerceAtLeast(0) }
            })
        }
        on("online_users_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("count", -1).takeIf { it >= 0 }?.let { viewers = it.coerceAtLeast(1) }
            }
        })
        on("online_counts_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                json.optInt("total", -1).takeIf { it >= 0 }?.let { viewers = it }
            }
        })
        on("live_message_blocked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject
            scope.launch {
                showToast(json?.optString("reason")?.ifBlank { null } ?: trRaw("Você foi proibido de falar"), ToastType.ERROR)
            }
        })
        listOf("live_gift_received", "gift_received").forEach { ev ->
            on(ev, Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch {
                    val fromObj = json.optJSONObject("from")
                    val fromId = fromObj?.optString("id")?.ifBlank { null }
                        ?: json.optString("fromUserId").ifBlank { json.optString("userId") }
                    if (fromId == user?.id) return@launch // eco próprio já tratado otimista
                    val giftObj = json.optJSONObject("gift")
                    val giftName = giftObj?.optString("name")?.ifBlank { null }
                        ?: json.optString("giftName").ifBlank { null } ?: json.optString("name")
                    if (giftName.isBlank()) return@launch
                    val qty = json.optInt("quantity", 1)
                    val ts = json.optString("timestamp").ifBlank { json.optString("createTime") }
                    if (!seenGiftKeys.add("${fromId}_${giftName}_${qty}_$ts")) return@launch
                    giftEvents = giftEvents + GiftEvent(
                        senderName = fromObj?.optString("name")?.ifBlank { null }
                            ?: json.optString("senderName").ifBlank { json.optString(trRaw("userName"), trRaw("Alguém")) },
                        giftName = giftName,
                        giftIcon = giftObj?.optString("icon")?.ifBlank { null }
                            ?: json.optString("giftIcon", "🎁"),
                        quantity = qty,
                    )
                    if (giftEvents.size > 5) giftEvents = giftEvents.takeLast(5)
                    // Mensagem de presente no chat (web: postGiftChatMessage)
                    appendChat(ChatMessage(
                        id = "gift_${System.currentTimeMillis()}", type = "chat",
                        user = trRaw("Sistema"), isGift = true,
                        message = trRaw("${fromObj?.optString("name") ?: "Alguém"} enviou $giftName x$qty"),
                        avatar = fromObj?.optString("avatarUrl") ?: "",
                        timestamp = System.currentTimeMillis(),
                    ))
                }
            })
        }
        listOf("stream_ended", "live_stream_ended").forEach { ev ->
            on(ev, Emitter.Listener {
                scope.launch { showToast(trRaw("Live encerrada"), ToastType.INFO); onBack() }
            })
        }
        // Moderacão (web: moderator_updated / user_muted / user_kicked)
        on("moderator_updated", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != chatStreamId) return@launch
                val uid = json.optString("userId")
                if (uid.isBlank()) return@launch
                moderatorIds = if (json.optBoolean("isModerator")) moderatorIds + uid else moderatorIds - uid
            }
        })
        on("user_muted", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != chatStreamId) return@launch
                val uid = json.optString("userId")
                if (uid.isBlank()) return@launch
                mutedIds = if (json.optBoolean("mute", json.optBoolean("isMuted"))) mutedIds + uid else mutedIds - uid
            }
        })
        on("user_kicked", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                if (json.optString("userId") == user?.id) {
                    showToast(trRaw("Você foi removido da sala"), ToastType.ERROR)
                    onBack()
                }
            }
        })
        // Toggles do host → espectadores (web: mic_toggled/sound_toggled)
        on("mic_toggled", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != chatStreamId) return@launch
                micMuted = json.optBoolean("isMuted", !json.optBoolean("microphoneEnabled", true))
            }
        })
        on("sound_toggled", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val rid = json.optString("roomId").ifBlank { json.optString("streamId") }
                if (rid.isNotBlank() && rid != chatStreamId) return@launch
                soundMuted = json.optBoolean("isMuted", !json.optBoolean("soundEnabled", true))
            }
        })
        // Timer oficial do backend (web: livego:pk_timer_apply ← pk_timer_sync)
        on("pk_timer_sync", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                val tl = (json.opt("timeLeft") as? Number)?.toInt() ?: return@launch
                if (kotlin.math.abs(tl - timeLeft) > 3) timeLeft = tl
            }
        })
        // Comando de fim do oponente (web: pk_battle_command end_battle)
        on("pk_battle_command", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            scope.launch {
                if (json.optString("command") == "end_battle") {
                    showToast(trRaw("O oponente encerrou a batalha"), ToastType.INFO)
                    requestBattleEnd()
                }
            }
        })

        // LiveKit: esquerda = minha sala (publico + assisto), direita = sala do oponente.
        scope.launch {
            try {
                // Meu stream: publico e assisto a mim (mesma sala).
                val myToken = com.livego.app.services.LiveKitTokenClient.start(
                    userId = user?.id ?: sideUserId(mySide),
                    streamId = myStreamKey.removePrefix("stream_"),
                    isPrivate = false,
                )
                lkSelf.onRemoteVideo = { remote ->
                    runCatching { remote.addRenderer(rendererA) }
                }
                lkSelfRoom = lkSelf.publishAsHost(
                    context = context,
                    url = myToken.url,
                    token = myToken.token,
                    roomId = myToken.roomId,
                )
                // Sala do oponente: só assisto.
                val oppToken = com.livego.app.services.LiveKitTokenClient.join(
                    userId = user?.id ?: sideUserId(mySide),
                    roomId = "live_${oppStreamKey.removePrefix("stream_")}",
                )
                lkOpp.onRemoteVideo = { remote ->
                    runCatching { remote.addRenderer(rendererB) }
                }
                lkOppRoom = lkOpp.subscribeAsViewer(
                    context = context,
                    url = oppToken.url,
                    token = oppToken.token,
                    roomId = oppToken.roomId,
                )
            } catch (e: Exception) {
                lkError = e.message ?: trRaw("Falha ao conectar a batalha no LiveKit.")
            }
        }

        onDispose {
            listeners.forEach { (ev, l) -> SocketManager.off(ev, l) }
            SocketManager.leaveStream(chatStreamId, user?.id ?: "")
            lkSelfRoom?.let { runCatching { it.disconnect() } }
            lkOppRoom?.let { runCatching { it.disconnect() } }
            eglBase.release()
        }
    }

    // Mute states → nao tem mais players WHEP; o mute local e feito pelo SDK do LiveKit.
    LaunchedEffect(isLocalMuted) { }
    LaunchedEffect(isOpponentMuted) { }

    // ── Countdown 3-2-1-GO (web: countdown state machine) ─────────
    LaunchedEffect(countdown) {
        val c = countdown ?: return@LaunchedEffect
        delay(if (c > 0) 1000 else 900)
        countdown = when {
            c <= 1 -> if (c == 0) null else 0
            else -> c - 1
        }
    }

    // ── Cronômetro oficial (só depois do GO; zera → requestBattleEnd) ──
    LaunchedEffect(countdown, battle?.result) {
        if (countdown != null || PkBattleStore.battle?.result != null) return@LaunchedEffect
        if (timeLeft <= 0) { requestBattleEnd(); return@LaunchedEffect }
        while (timeLeft > 0 && countdown == null && PkBattleStore.battle?.result == null) {
            delay(1000)
            timeLeft -= 1
        }
        if (timeLeft <= 0 && PkBattleStore.battle?.result == null) requestBattleEnd()
    }

    // Duração inicial do store (se REST não trouxe)
    LaunchedEffect(battle?.durationSeconds) {
        battle?.durationSeconds?.takeIf { it > 0 }?.let {
            battleDurationMin = it / 60
            if (timeLeft == 0) {
                val elapsed = ((System.currentTimeMillis() - (battle?.startedAtMs ?: 0)) / 1000).toInt()
                timeLeft = maxOf(0, it - elapsed)
                if (elapsed > 4) countdown = null
            }
        }
    }

    // Animação VS de início (web: pkBattleStartAnim ao montar com battle ativa)
    LaunchedEffect(pkId) {
        if (!battleStartShown) {
            battleStartShown = true
            showBattleStartAnim = true
        }
    }

    // Catálogo de presentes sob demanda (web: gifts da live room)
    LaunchedEffect(showGift) {
        if (showGift && giftCatalog.isEmpty()) {
            try { giftCatalog = ApiClient.api.getGifts() } catch (_: Exception) {}
        }
    }

    // ── Contribuidores quando o resultado abre (web: getPKContributions) ──
    LaunchedEffect(battle?.result) {
        if (PkBattleStore.battle?.result != null && pkContributors == null) {
            try {
                val r = ApiClient.api.pkContributions(pkId)
                val a = (r["sideA"] as? List<*>)?.map { it as? Map<String, Any?> ?: emptyMap() } ?: emptyList()
                val b = (r["sideB"] as? List<*>)?.map { it as? Map<String, Any?> ?: emptyMap() } ?: emptyList()
                pkContributors = a to b
            } catch (_: Exception) {}
        } else if (PkBattleStore.battle?.result == null) pkContributors = null
    }

    // Vencedor (web: pkWinnerSide — 'mine' | 'opponent' | 'draw')
    val result = battle?.result
    val winnerSide: String? = result?.let { res ->
        val w = (res["winner"] ?: res["winnerId"] ?: "").toString()
        when {
            w.isNotBlank() && w == (user?.id ?: "") -> "mine"
            w.isNotBlank() && (w == oppUserId || w == oppSide?.userId) -> "opponent"
            else -> when {
                myScore > oppScore -> "mine"
                oppScore > myScore -> "opponent"
                else -> "draw"
            }
        }
    }

    fun sendMessage(overrideText: String? = null) {
        val raw = (overrideText ?: chatInput).trim()
        val me = user ?: return
        if (raw.isEmpty() || me.id.isEmpty()) return
        if (me.id in mutedIds) {
            showToast(trRaw("Você foi silenciado pelo host"), ToastType.ERROR)
            chatInput = ""
            return
        }
        val text = raw.take(60)
        appendChat(ChatMessage(
            id = "local_${System.currentTimeMillis()}", type = "chat",
            user = me.name, userId = me.id, message = text,
            avatar = me.avatarUrl.ifBlank { me.avatar },
            avatarUrl = me.avatarUrl.ifBlank { me.avatar }, level = me.level,
            timestamp = System.currentTimeMillis(), gender = me.gender, age = me.age,
            activeBubbleId = me.activeBubbleId ?: "", activeFrameId = me.activeFrameId ?: "",
        ))
        SocketManager.sendChat(chatStreamId, me.id, me.name, text, me.avatarUrl.ifBlank { me.avatar })
        chatInput = ""
    }

    fun handleHeartClick(side: String, x: Float, y: Float) {
        heartSeq += 1
        hearts = hearts + Triple(heartSeq, x, y)
        scope.launch {
            delay(2000)
            hearts = hearts.filter { it.first != heartSeq }
        }
        val team = if (side == "mine") "A" else "B"
        scope.launch {
            try {
                ApiClient.api.pkHeart(mapOf("battleId" to pkId, "team" to team))
            } catch (_: Exception) {}
        }
    }

    fun handleSendGift(gift: Map<String, Any?>, qty: Int) {
        val giftName = (gift["name"] ?: gift["title"])?.toString() ?: return
        // Mensagem otimista de presente no chat (web: postGiftChatMessage)
        val me = user ?: return
        appendChat(ChatMessage(
            id = "gift_local_${System.currentTimeMillis()}", type = "chat",
            user = trRaw("Sistema"), isGift = true,
            message = trRaw("${me.name} enviou $giftName x$qty"),
            avatar = me.avatarUrl.ifBlank { me.avatar },
            avatarUrl = me.avatarUrl.ifBlank { me.avatar },
            timestamp = System.currentTimeMillis(),
        ))
        giftEvents = giftEvents + GiftEvent(
            senderName = me.name, giftName = giftName,
            giftIcon = (gift["icon"] ?: gift["emoji"] ?: "🎁").toString(), quantity = qty,
        )
        scope.launch {
            try {
                val res = ApiClient.api.sendStreamGift(
                    chatStreamId,
                    mapOf(
                        "fromUserId" to (user?.id ?: ""),
                        "toUserId" to chatStreamId,
                        "giftName" to giftName,
                        "amount" to qty,
                    )
                )
                (res["updatedSender"] as? Map<*, *>)?.get("diamonds")
                    ?.let { (it as? Number)?.toInt()?.let { d -> userDiamonds = d } }
            } catch (_: Exception) {
                showToast(trRaw("Falha ao enviar presente"), ToastType.ERROR)
            }
        }
    }

    fun handleKickUser(u: User) {
        if (u.id == "65384127") { showToast(trRaw("Não é possível remover o proprietário"), ToastType.ERROR); return }
        scope.launch {
            try {
                ApiClient.api.kickUser(chatStreamId, mapOf("userId" to u.id, "kickerId" to (user?.id ?: "")))
                moderatorIds = moderatorIds - u.id
                mutedIds = mutedIds - u.id
                showToast(trRaw("${u.name} foi removido"), ToastType.INFO)
            } catch (_: Exception) { showToast(trRaw("Falha ao remover"), ToastType.ERROR) }
        }
    }
    fun handleMakeModerator(u: User) {
        val uid = u.id
        val isMod = uid in moderatorIds
        moderatorIds = if (isMod) moderatorIds - uid else moderatorIds + uid
        showToast(if (isMod) trRaw("${u.name} não é mais admin") else trRaw("${u.name} agora é admin"),
            if (isMod) ToastType.INFO else ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.setModerator(chatStreamId, mapOf("userId" to uid, "hostId" to (user?.id ?: "")))
            } catch (_: Exception) {}
        }
    }
    fun handleMuteUser(u: User) {
        if (u.id == user?.id) return
        val uid = u.id
        val isMuted = uid in mutedIds
        mutedIds = if (isMuted) mutedIds - uid else mutedIds + uid
        showToast(if (isMuted) trRaw("${u.name} foi silenciado") else trRaw("${u.name} foi ativado"),
            if (isMuted) ToastType.INFO else ToastType.SUCCESS)
        scope.launch {
            try {
                ApiClient.api.muteUser(chatStreamId, mapOf("userId" to uid, "kickerId" to (user?.id ?: ""), "muted" to !isMuted))
            } catch (_: Exception) {}
        }
    }

    val canModerateUsers = user?.id in moderatorIds || isModerationMode || isBroadcaster

    // ── UI ────────────────────────────────────────────────────────
    val showUi = isUiVisible && countdown == null
    val endingSoon = countdown == null && result == null && timeLeft in 1..30
    val vsTotal = (myScore + oppScore).coerceAtLeast(0)
    val leftPct = if (vsTotal == 0) 50f else (myScore.toFloat() / vsTotal * 100f).coerceIn(15f, 85f)
    val isPrivate = streamInfo?.get("isPrivate") as? Boolean ?: false

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // ═══ VÍDEO: split 50/50 (web: flex w-1/2) ═══
        Row(Modifier.fillMaxSize()) {
            // Esquerda — meu stream
            Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF171717))) {
                AndroidView(factory = { rendererA }, modifier = Modifier.fillMaxSize())
                // Som + nome (web: bottom-3 left-3)
                Row(
                    Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (isLocalMuted || soundMuted) Icons.Filled.Close else Icons.Filled.Favorite,
                        contentDescription = trRaw("Som"),
                        tint = if (isLocalMuted || soundMuted) Color(0xFFEF4444) else Color.White,
                        modifier = Modifier.size(14.dp).clickable {
                            if (isBroadcaster) {
                                scope.launch {
                                    try { ApiClient.api.toggleStreamSound(chatStreamId, mapOf("userId" to (user?.id ?: ""))) }
                                    catch (_: Exception) {}
                                }
                            } else {
                                isLocalMuted = !isLocalMuted
                                showToast(if (isLocalMuted) trRaw("Som silenciado") else trRaw("Som ativado"), ToastType.INFO)
                            }
                        },
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        streamerName, color = Color.White, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 110.dp),
                    )
                }
            }
            // Direita — oponente
            Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF171717))) {
                AndroidView(factory = { rendererB }, modifier = Modifier.fillMaxSize())
                Row(
                    Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (isOpponentMuted) Icons.Filled.Close else Icons.Filled.Favorite,
                        contentDescription = trRaw("Som"),
                        tint = if (isOpponentMuted) Color(0xFFEF4444) else Color.White,
                        modifier = Modifier.size(14.dp).clickable {
                            isOpponentMuted = !isOpponentMuted
                            showToast(
                                if (isOpponentMuted) trRaw("Áudio do oponente silenciado") else trRaw("Áudio do oponente ativado"),
                                ToastType.INFO,
                            )
                        },
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        oppName, color = Color.White, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 110.dp),
                    )
                }
                // Botão X do oponente (web: top-2 right-2)
                Box(
                    Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp)
                        .size(26.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f))
                        .clickable { PkBattleStore.dismiss(); onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, trRaw("Sair"), tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }

        // Toque no vídeo → coração no lado correspondente (web: handleHeartClick)
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                        val x = down.position.x
                        val y = down.position.y
                        val side = if (x < size.width / 2f) "mine" else "opponent"
                        handleHeartClick(side, x, y)
                    }
                },
        ) {
            // Corações flutuantes
            hearts.forEach { (id, hx, hy) ->
                key(id) {
                    val alpha = remember { Animatable(1f) }
                    val ty = remember { Animatable(0f) }
                    LaunchedEffect(id) {
                        delay(100)
                        ty.animateTo(-300f, tween(1200))
                        alpha.animateTo(0f, tween(400))
                    }
                    Icon(
                        Icons.Filled.Favorite, null,
                        tint = (if (hx < 0) Color(0xFFEC4899) else Color(0xFF3B82F6)).copy(alpha = alpha.value),
                        modifier = Modifier.size(28.dp)
                            .offset(x = (hx / 2).dp, y = (hy / 2).dp + ty.value.dp)
                            .graphicsLayer { this.alpha = alpha.value },
                    )
                }
            }
        }

        // Animação de presente (web: FullScreenGiftAnimation)
        giftEvents.lastOrNull()?.let { g ->
            GiftAnimationOverlay(gift = g, onFinished = { giftEvents = giftEvents.dropLast(1) })
        }

        // ═══ TOPO: título + perfil host + perfil oponente + badges + barra VS ═══
        if (showUi) {
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                // Linha título + sino + fechar
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        trRaw("BATALHA PK"), color = Color.White, fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Sino usuários online
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Color.White).clickable { showOnline = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🔔", fontSize = 15.sp)
                        }
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                                .clickable { PkBattleStore.dismiss(); onBack() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Pílulas de perfil — host (anel rosa) ↔ oponente (anel azul)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Host (eu)
                    Row(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box {
                            Box(
                                Modifier.size(44.dp).clip(CircleShape)
                                    .border(2.dp, Color(0xFFFF3B56), CircleShape)
                                    .padding(2.dp),
                            ) {
                                UserAvatarUrl(streamerAvatar, streamerName, size = 38.dp,
                                    modifier = Modifier.clip(CircleShape))
                            }
                            // Botão seguir (web: + rosa)
                            Box(
                                Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape)
                                    .background(Color(0xFFFF2D85))
                                    .border(2.dp, Color.Black, CircleShape)
                                    .clickable { },
                                contentAlignment = Alignment.Center,
                            ) { Text("+", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(streamerName, color = Color.White, fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                Spacer(Modifier.width(4.dp))
                                Text("✓", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (isPrivate) {
                                    Spacer(Modifier.width(4.dp))
                                    Text("🔒", fontSize = 10.sp)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🪙", fontSize = 11.sp)
                                Spacer(Modifier.width(3.dp))
                                Text(formatNum(myScore), color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    // Oponente
                    Row(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isPrivate) Text("🔒", fontSize = 10.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("✓", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(4.dp))
                                Text(oppName, color = Color.White, fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(formatNum(oppScore), color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.width(3.dp))
                                Text("🪙", fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier.size(44.dp).clip(CircleShape)
                                .border(2.dp, Color(0xFF38BDF8), CircleShape)
                                .padding(2.dp),
                        ) {
                            UserAvatarUrl(oppAvatar, oppName, size = 38.dp,
                                modifier = Modifier.clip(CircleShape))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Badges: AO VIVO + Privada/Pública
                Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFFF3B56))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                        Spacer(Modifier.width(5.dp))
                        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isPrivate) {
                            Text("🔒", fontSize = 10.sp)
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(if (isPrivate) trRaw("Privada") else trRaw("Pública"), color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Barra VS + cronômetro (web: gradiente rosa↔azul + diamante VS)
                Box(Modifier.fillMaxWidth().height(28.dp)) {
                    // Lado A (rosa)
                    Box(
                        Modifier.fillMaxHeight().width(leftPct.dp)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFE84393), Color(0xFFFF2D85))))
                            .clip(RoundedCornerShape(topStart = 999.dp, bottomStart = 999.dp)),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            "${formatNum(myScore)} ($myHeartsCount)", color = Color.White,
                            fontSize = 14.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                    // Lado B (azul)
                    Box(
                        Modifier.fillMaxHeight().width((100 - leftPct).dp)
                            .align(Alignment.CenterEnd)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8))))
                            .clip(RoundedCornerShape(topEnd = 999.dp, bottomEnd = 999.dp)),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp)) {
                            Text(
                                "${formatNum(oppScore)} ($oppHeartsCount)", color = Color.White,
                                fontSize = 14.sp, fontWeight = FontWeight.Black,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("★", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    // Diamante VS central
                    Box(
                        Modifier.align(Alignment.Center).size(38.dp)
                            .graphicsLayer { rotationZ = 45f }
                            .background(Color(0xFF111115), RoundedCornerShape(6.dp))
                            .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (countdown != null) trRaw("VS") else formatTime(timeLeft),
                            color = Color.White, fontSize = 13.sp,
                            fontWeight = FontWeight.Black, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.graphicsLayer { rotationZ = -45f },
                        )
                    }
                }
                // Cronômetro embaixo da barra
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        if (countdown != null) trRaw("VS") else formatTime(timeLeft),
                        color = if (endingSoon) Color(0xFFF87171) else Color.White,
                        fontSize = 15.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }

        // Espaçador do chat (área preta reservada — web: 28dvh / teclado)
        Spacer(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .height(if (chatOpen) 220.dp else 150.dp)
                .background(Color.Black),
        )

        // ═══ CHAT flutuante + barra de ações ═══
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(bottom = keyboardOffset)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Lista de mensagens
            Box(Modifier.fillMaxWidth().height(if (chatOpen) 110.dp else 96.dp)) {
                if (messages.isEmpty()) {
                    Text(
                        trRaw("Seja a primeira pessoa a comentar!"), color = Color.White.copy(alpha = 0.35f),
                        fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomStart).padding(start = 4.dp),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        reverseLayout = true,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(messages.asReversed()) { msg ->
                            StreamChatItem(
                                msg = msg,
                                isBroadcaster = isBroadcaster,
                                currentUser = user,
                                streamerName = streamerName,
                                onUserClick = { uid -> onOpenProfile(uid) },
                                onModerationClick = { m ->
                                    if (canModerateUsers && m.userId != user?.id &&
                                        m.user != streamerName && m.user != oppName) {
                                        actionUser = userFromChatMessage(m)
                                    }
                                },
                                onFollowUser = { uid -> },
                            )
                        }
                    }
                }
                // Botão "Novas mensagens"
                if (unreadChat > 0 && !chatOpen) {
                    Box(
                        Modifier.align(Alignment.TopStart).padding(top = 4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xE617171C))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .clickable {
                                unreadChat = 0
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(trRaw("↓ Novas mensagens ($unreadChat)"), color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Barra inferior fechada: pill "Diga oi..." + ações
            if (!chatOpen) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                chatOpen = true; unreadChat = 0
                                scope.launch {
                                    kotlinx.coroutines.delay(80)
                                    runCatching { chatFocusRequester.requestFocus() }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(trRaw("Diga oi..."), color = Color.White.copy(alpha = 0.55f), fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    // Coração (curtir → coração PK)
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable { handleHeartClick("mine", 100f, 100f) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Favorite, trRaw("Curtir"),
                            tint = Color(0xFFF87171), modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    // Presente
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(Color(0xFFE85D68))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .clickable { showGift = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🎁", fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    // Chat privado
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable { onOpenPrivateChat(oppUserId.ifBlank { sideUserId(mySide) }) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("💬", fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    // Roleta
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable { showRoulette = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🎡", fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    // Ferramentas
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable { showTools = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("⋯", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Barra aberta: input + emoji + enviar
                LaunchedEffect(chatOpen) {
                    if (chatOpen) {
                        kotlinx.coroutines.delay(80)
                        runCatching { chatFocusRequester.requestFocus() }
                    }
                }
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFFF5F5F5))
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(60) },
                        modifier = Modifier.weight(1f).padding(vertical = 11.dp)
                            .focusRequester(chatFocusRequester),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1F2937), fontSize = 13.sp,
                        ),
                        singleLine = true,
                        decorationBox = { inner ->
                            if (chatInput.isEmpty()) {
                                Text(trRaw("Diga oi..."), color = Color(0xFF9CA3AF), fontSize = 13.sp)
                            }
                            inner()
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("😀", fontSize = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.size(30.dp).clip(CircleShape)
                            .background(if (chatInput.isNotBlank()) Color(0xFFF43F5E) else Color(0xFFD1D5DB))
                            .clickable(enabled = chatInput.isNotBlank()) { sendMessage() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("➤", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        // Toast
        toast?.let { (msg, type) ->
            LaunchedEffect(msg) {
                delay(2500)
                if (toast?.first == msg) toast = null
            }
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = 80.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        when (type) {
                            ToastType.ERROR -> Color(0xFFDC2626)
                            ToastType.SUCCESS -> Color(0xFF16A34A)
                            else -> Color(0xFF374151)
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        // ═══ COUNTDOWN 3-2-1-GO ═══
        countdown?.let { c ->
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                key(c) {
                    Text(
                        if (c > 0) c.toString() else trRaw("GO!"),
                        fontSize = 90.sp, fontWeight = FontWeight.Black,
                        style = androidx.compose.ui.text.TextStyle(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFDE68A), Color(0xFFFBBF24), Color(0xFFEA580C))
                            ),
                        ),
                    )
                }
            }
        }

        // ═══ RESULTADO FINAL DA BATALHA ═══
        result?.let {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier.widthIn(max = 340.dp).padding(24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xF21C1C1E))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(trRaw("RESULTADO DA BATALHA"), color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when (winnerSide) {
                            "draw" -> "EMPATE"
                            "mine" -> trRaw("VOCÊ VENCEU!")
                            else -> trRaw("OPONENTE VENCEU")
                        },
                        color = when (winnerSide) {
                            "draw" -> Color(0xFFFCD34D)
                            "mine" -> Color(0xFFFDE047)
                            else -> Color(0xFFFDE047)
                        },
                        fontSize = 30.sp, fontWeight = FontWeight.Black, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    )
                    Spacer(Modifier.height(20.dp))
                    // Placar final com avatares
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            UserAvatarUrl(streamerAvatar, streamerName, size = 52.dp)
                            Text(streamerName, color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(formatNum(myScore), color = Color(0xFFFF2D85),
                                fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Text("×", color = Color.White.copy(alpha = 0.4f), fontSize = 20.sp,
                            fontWeight = FontWeight.Black)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            UserAvatarUrl(oppAvatar, oppName, size = 52.dp)
                            Text(oppName, color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(formatNum(oppScore), color = Color(0xFF38BDF8),
                                fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    // Top contribuidores
                    pkContributors?.let { (a, b) ->
                        if (a.isNotEmpty() || b.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text("TOP CONTRIBUINTEs".uppercase(), color = Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(Modifier.weight(1f)) {
                                    a.take(3).forEachIndexed { i, c ->
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text("${i + 1}. ${(c["name"] ?: c["username"] ?: "").toString().take(10)}",
                                                color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp,
                                                modifier = Modifier.weight(1f), maxLines = 1)
                                            Text(formatNum((c["amount"] as? Number)?.toInt() ?: 0),
                                                color = Color(0xFFFF2D85), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    b.take(3).forEachIndexed { i, c ->
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text("${i + 1}. ${(c["name"] ?: c["username"] ?: "").toString().take(10)}",
                                                color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp,
                                                modifier = Modifier.weight(1f), maxLines = 1)
                                            Text(formatNum((c["amount"] as? Number)?.toInt() ?: 0),
                                                color = Color(0xFF38BDF8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            PkBattleStore.dismiss()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2D55)),
                    ) {
                        Text(trRaw("OK"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ═══ MODAIS ═══
        if (showOnline) OnlineUsersModal(
            users = onlineUsers.map { m ->
                OnlineUserItem(
                    id = (m["userId"] ?: m["id"] ?: "").toString(),
                    name = (m["name"] ?: m["username"] ?: "").toString(),
                    avatarUrl = (m["avatarUrl"] ?: m["avatar"] ?: "").toString(),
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
            onClose = { showOnline = false },
            onSelectUser = { u ->
                showOnline = false
                if (u.id.isNotBlank()) onOpenProfile(u.id)
            },
        )
        ContributionRankingModal(
            visible = showRanking,
            onClose = { showRanking = false },
            liveRanking = onlineUsers,
            currentUser = user,
        )
        GiftModal(
            visible = showGift,
            onClose = { showGift = false },
            gifts = giftCatalog,
            userDiamonds = userDiamonds,
            onSendGift = { g, q -> handleSendGift(g, q) },
            isBroadcaster = isBroadcaster,
            isVIP = user?.isVIP == true,
            inPKBattle = true,
            currentUserId = user?.id ?: "",
            currentUserName = user?.name ?: "",
            onRecharge = { showGift = false; onOpenWallet() },
            onOpenVIPCenter = onOpenVIPCenter,
        )
        RouletteModal(
            visible = showRoulette,
            onClose = { showRoulette = false },
            ownerId = user?.id ?: "",
            streamId = chatStreamId,
            canEdit = isBroadcaster,
            currentUserId = user?.id ?: "",
            currentUserDiamonds = userDiamonds,
            onDiamondsChanged = { userDiamonds = it },
            onToast = { msg, type -> showToast(msg, type) },
        )
        BeautyEffectsPanel(
            visible = showBeauty,
            onClose = { showBeauty = false },
        )
        CoHostModal(
            visible = showCohost,
            onClose = { showCohost = false },
            streamId = chatStreamId,
            mode = InviteMode.BATTLE,
            currentUser = user,
            onToast = { msg, type -> showToast(msg, type) },
            onOpenTimerSettings = { /* nav p/ PK_TIMER_SETTINGS — via callback não disponível; no-op */ },
        )

        // ToolsModal fiel (web: isPKBattleActive=true, onEndPKBattle=requestBattleEnd)
        StreamToolsModal(
            visible = showTools,
            onClose = { showTools = false },
            isHost = isBroadcaster,
            gifts = emptyList(),
            pinnedGifts = emptyList(),
            micMuted = micMuted,
            soundMuted = soundMuted,
            isModerationActive = isModerationMode,
            autoFollowEnabled = autoFollowEnabled,
            autoInviteEnabled = autoInviteEnabled,
            rouletteNotify = false,
            hostNoticeText = "",
            hostNoticeActive = false,
            onToggleMic = {
                scope.launch {
                    try { ApiClient.api.toggleStreamMic(chatStreamId, mapOf("userId" to (user?.id ?: ""))) }
                    catch (_: Exception) {}
                }
            },
            onToggleSound = {
                scope.launch {
                    try { ApiClient.api.toggleStreamSound(chatStreamId, mapOf("userId" to (user?.id ?: ""))) }
                    catch (_: Exception) {}
                }
            },
            onToggleModeration = { isModerationMode = !isModerationMode },
            onToggleAutoFollow = {
                val nv = !autoFollowEnabled
                autoFollowEnabled = nv
                scope.launch {
                    try { ApiClient.api.toggleAutoFollow(chatStreamId, mapOf("isEnabled" to nv, "userId" to (user?.id ?: ""))) }
                    catch (_: Exception) {}
                }
            },
            onToggleAutoInvite = {
                val nv = !autoInviteEnabled
                autoInviteEnabled = nv
                scope.launch {
                    try { ApiClient.api.toggleAutoInvite(chatStreamId, mapOf("isEnabled" to nv, "userId" to (user?.id ?: ""))) }
                    catch (_: Exception) {}
                }
            },
            onToggleRouletteNotify = {},
            onCoHost = { showTools = false; showCohost = true },
            onBattle = { showTools = false; showTools = true },
            onCall = { showTools = false; onOpenPrivateChat(oppUserId) },
            onInvite = { showTools = false; showCohost = true },
            onBeauty = { showTools = false; showBeauty = true },
            onClarity = { showTools = false },
            onPrivateChat = { showTools = false; onOpenPrivateChat(oppUserId) },
            onTranslation = { showTools = false },
            onShare = { showTools = false },
            onHostNoticeToggle = {},
            onHostNoticeSave = {},
            onHostNoticeTextChange = {},
            onSavePinnedGifts = {},
            onToast = { msg, type -> showToast(msg, type) },
            onReport = {},
            onHelp = {},
            isPKBattleActive = true,
            onEndPKBattle = { showTools = false; requestBattleEnd() },
        )

        // UserActionModal fiel (web: painel flutuante 240dp s/ escurecer)
        actionUser?.let { au ->
            StreamUserActionModalContent(
                user = au,
                currentUser = user,
                streamerId = sideUserId(mySide),
                isBroadcaster = isBroadcaster,
                moderatorIds = moderatorIds,
                mutedIds = mutedIds,
                onClose = { actionUser = null },
                onViewProfile = { uid -> actionUser = null; onOpenProfile(uid) },
                onMention = { uname -> chatInput = "$chatInput@$uname ".take(60); chatOpen = true },
                onMakeModerator = { handleMakeModerator(au) },
                onKick = { handleKickUser(au) },
                onMute = { handleMuteUser(au) },
            )
        }

        // Animação VS de início (web: PKBattleStartAnimation)
        if (showBattleStartAnim) {
            PKBattleStartAnimation(onFinished = { showBattleStartAnim = false })
        }
    }
}

// ── Helpers ─────────────────────────────────────────────────────────
private fun formatNum(n: Int): String {
    return when {
        n >= 1_000_000 -> "${"%.1f".format(n / 1_000_000.0)}M"
        n >= 1_000 -> trRaw("${"%.1f".format(n / 1_000.0)}K")
        else -> n.toString()
    }
}
private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

/** Constrói User a partir de ChatMessage p/ UserActionModal (web: constructUserFromMessage). */
private fun userFromChatMessage(msg: ChatMessage): User {
    val uid = msg.userId ?: msg.id
    return User(
        id = uid,
        identification = uid,
        name = msg.user ?: trRaw("Usuário"),
        avatarUrl = msg.avatarUrl.ifBlank { msg.avatar },
        avatar = msg.avatar.ifBlank { msg.avatarUrl },
        level = msg.level ?: 1,
        gender = msg.gender,
        age = msg.age,
        activeFrameId = msg.activeFrameId,
        activeBubbleId = msg.activeBubbleId,
    )
}

/** Wrapper do BoxScope.StreamUserActionModal (internal em ui.stream). */
@Composable
private fun BoxScope.StreamUserActionModalContent(
    user: User,
    currentUser: User?,
    streamerId: String,
    isBroadcaster: Boolean,
    moderatorIds: Set<String>,
    mutedIds: Set<String>,
    onClose: () -> Unit,
    onViewProfile: (String) -> Unit,
    onMention: (String) -> Unit,
    onMakeModerator: () -> Unit,
    onKick: () -> Unit,
    onMute: () -> Unit,
) {
    StreamUserActionModal(
        user = user,
        currentUser = currentUser,
        streamerId = streamerId,
        isBroadcaster = isBroadcaster,
        moderatorIds = moderatorIds,
        mutedIds = mutedIds,
        onClose = onClose,
        onViewProfile = onViewProfile,
        onMention = onMention,
        onMakeModerator = onMakeModerator,
        onKick = onKick,
        onMute = onMute,
    )
}
