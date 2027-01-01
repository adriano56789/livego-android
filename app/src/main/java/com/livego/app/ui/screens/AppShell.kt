package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.ToastType
import com.livego.app.ui.nav.Routes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.livego.app.ui.screens.live.AgeVerificationGate
import com.livego.app.ui.screens.live.EndStreamConfirmationModal
import com.livego.app.ui.screens.live.GateTransitionOverlay
import com.livego.app.ui.screens.live.GiftAdminPanel
import com.livego.app.ui.screens.live.LiveNotificationModal
import com.livego.app.ui.screens.settings.LanguageSelectionModal
import com.livego.app.ui.screens.settings.PKBattleTimerSettingsScreen
import com.livego.app.ui.screens.settings.PipSettingsModal
import com.livego.app.ui.screens.settings.WebSettingsScreen
import com.livego.app.ui.screens.i18n.WebI18n
import com.livego.app.ui.screens.i18n.rememberWebT

// ═══════════════════════════════════════════════════════════════════════
// AppShell — réplica do App.tsx do web (shell do app).
//
// O web renderiza na ordem (App.tsx ~5665-6560):
//   1. PKInviteModal (convite de batalha global)
//   2. StageInvite (subir no palco da sala de voz)
//   3. authGate → LoginScreen fullscreen
//   4. ChatScreen (modal sobre a live / página fora dela)
//   5. GateTransitionOverlay (portão 3D entrar/sair da live)
//   6. AgeVerificationGate (verificação 18+)
//   7. StreamRoom + PKBattleScreen (live ativa) OU telas de rota
//   8. FooterNav (só nas abas /, /video, /messages, /profile)
//   9. Modais/telas auxiliares (reminder, region, location, end-stream,
//      viewingProfile, editProfile, wallet, purchase, cadastral, lists,
//      market, faq, settings, pip, language, search, privateInvite,
//      photoViewer, liveHistory, privateChat, pkTimer, vipCenter,
//      paymentSuccess, inAppBanner, liveNotificationModal, toasts)
//
// Aqui o mesmo estado condicional, mesma ordem de pintura (z-order).
// Telas reais são injetadas via slots — o shell só orquestra.
// ═══════════════════════════════════════════════════════════════════════

data class StageInviteData(
    val inviterName: String = "",
    val inviterAvatar: String? = null,
    val roomName: String = "",
    val action: String? = null, // 'accepting' | 'declining' | null
)

data class AuthGateData(val reason: String? = null)

data class PhotoViewerData(
    val photo: FullScreenPhoto? = null,
    val isLiking: Boolean = false,
)

/** Estado global do shell — equivalente aos useState do App.tsx. */
class AppShellState {
    var activePKInvite by mutableStateOf<Any?>(null)
    var pkInviteAction by mutableStateOf<String?>(null)
    var stageInvite by mutableStateOf<StageInviteData?>(null)
    var stageInviteAction by mutableStateOf<String?>(null)
    var authGate by mutableStateOf<AuthGateData?>(null)
    var chattingWith by mutableStateOf<Any?>(null)
    var chatIsModal by mutableStateOf(false)
    var gatePhase by mutableStateOf<String?>(null) // 'enter' | 'exit' | 'idle'
    var ageGatePending by mutableStateOf<Any?>(null)
    var activeStream by mutableStateOf<Any?>(null)
    var streamRoomData by mutableStateOf<Any?>(null)
    var isPKBattleActive by mutableStateOf(false)
    var pkOpponent by mutableStateOf<Any?>(null)
    var isReminderModalOpen by mutableStateOf(false)
    var isRegionModalOpen by mutableStateOf(false)
    var isLocationPermissionModalOpen by mutableStateOf(false)
    var isEndStreamConfirmOpen by mutableStateOf(false)
    var isEndStreamSummaryOpen by mutableStateOf(false)
    var isEndingStream by mutableStateOf(false)
    var viewingProfile by mutableStateOf<Any?>(null)
    var isEditingProfile by mutableStateOf(false)
    var isWalletScreenOpen by mutableStateOf(false)
    var walletInitialTab by mutableStateOf(trRaw("Diamante"))
    var isConfirmingPurchase by mutableStateOf(false)
    var purchasePackage by mutableStateOf<PurchasePackage?>(null)
    var isCadastralScreenOpen by mutableStateOf(false)
    var isFollowingScreenOpen by mutableStateOf(false)
    var isFansScreenOpen by mutableStateOf(false)
    var isFriendRequestsScreenOpen by mutableStateOf(false)
    var isVisitorsScreenOpen by mutableStateOf(false)
    var isTopFansScreenOpen by mutableStateOf(false)
    var isMyLevelScreenOpen by mutableStateOf(false)
    var isBlockListScreenOpen by mutableStateOf(false)
    var isAvatarProtectionScreenOpen by mutableStateOf(false)
    var isMarketScreenOpen by mutableStateOf(false)
    var isFAQScreenOpen by mutableStateOf(false)
    var isSettingsScreenOpen by mutableStateOf(false)
    var isPipSettingsModalOpen by mutableStateOf(false)
    var isLanguageModalOpen by mutableStateOf(false)
    var isSearchScreenOpen by mutableStateOf(false)
    var isPrivateInviteModalOpen by mutableStateOf(false)
    var photoViewerData by mutableStateOf<PhotoViewerData?>(null)
    var isLiveHistoryOpen by mutableStateOf(false)
    var isPrivateChatModalOpen by mutableStateOf(false)
    var isPKTimerSettingsOpen by mutableStateOf(false)
    var isVIPCenterOpen by mutableStateOf(false)
    var isPaymentSuccessOpen by mutableStateOf(false)
    var liveFixed by mutableStateOf(false)
}

@Composable
fun rememberAppShellState(): AppShellState = remember { AppShellState() }

/**
 * AppShell — o <div className="app-container"> do web.
 * Renderiza overlays globais + conteúdo principal + modais auxiliares
 * na MESMA ordem do JSX do App.tsx.
 */
@Composable
fun AppShell(
    state: AppShellState,
    isLoadingCurrentUser: Boolean = false,
    hasCurrentUser: Boolean = true,
    /** Conteúdo principal — as rotas/telas do app (NavHost ou equivalente). */
    content: @Composable () -> Unit,
    // ── Slots de telas/overlays (componentes web já portados) ──────────
    pkInviteModal: @Composable (Any?) -> Unit = {},
    loginScreen: @Composable (String?) -> Unit = {},
    chatScreen: @Composable (Any?, Boolean) -> Unit = { _, _ -> },
    streamRoom: @Composable () -> Unit = {},
    pkBattleScreen: @Composable () -> Unit = {},
    mainScreen: @Composable () -> Unit = {},
    footerNav: @Composable () -> Unit = {},
    toastStack: @Composable () -> Unit = {},
    inAppNotificationBanner: @Composable () -> Unit = {},
    liveNotificationModal: @Composable () -> Unit = {},
    floatingChatNotification: @Composable () -> Unit = {},
    giftAdminPanel: @Composable () -> Unit = {},
    updateAvailableModal: @Composable () -> Unit = {},
) {
    val currentUser by AuthStore.user.collectAsState()
    val t = rememberWebT()
    val reminderScope = rememberCoroutineScope()
    val languageContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(languageContext, currentUser?.language) {
        WebI18n.initialize(languageContext, currentUser?.language)
    }
    val translate = rememberWebT(WebI18n.language)
    var reminderStreamers by remember { mutableStateOf<List<ReminderStreamer>>(emptyList()) }
    var reminderFollowingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var reminderLoading by remember { mutableStateOf(false) }
    var reminderError by remember { mutableStateOf<String?>(null) }
    var reminderReloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(state.isReminderModalOpen, currentUser?.id, reminderReloadKey) {
        if (!state.isReminderModalOpen) return@LaunchedEffect
        val userId = currentUser?.id?.takeIf { it.isNotBlank() }
        if (userId == null) {
            reminderError = trRaw("Faça login para ver os lembretes.")
            return@LaunchedEffect
        }

        reminderLoading = true
        reminderError = null
        try {
            val reminders = ApiClient.api.getReminders()
            val following = ApiClient.api.getFollowing(userId)
            val live = ApiClient.api.getLiveStreamers(
                category = "popular",
                isLive = true,
                userId = userId,
            ).data?.streams.orEmpty().filter { it.isLive == true }
            val followingIds = following.map { it.id }.filter { it.isNotBlank() }.toSet()
            val liveFollowed = live.filter { (it.hostId ?: it.id) in followingIds }
            val reminderLives = live.filter { stream ->
                reminders.any { reminder ->
                    val reminderId = reminder.id
                    stream.hostId == reminderId || stream.id == reminderId
                }
            }
            reminderStreamers = (liveFollowed + reminderLives)
                .distinctBy { it.id }
                .map { stream ->
                    ReminderStreamer(
                        id = stream.id,
                        streamId = stream.streamId?.takeIf { it.isNotBlank() } ?: stream.id,
                        hostId = stream.hostId?.takeIf { it.isNotBlank() } ?: stream.id,
                        isVoiceRoom = stream.isVoiceRoom == true ||
                            stream.streamStatus == "voice_room" ||
                            stream.id.startsWith("stream_voice_"),
                        name = stream.name,
                        avatar = stream.avatar.orEmpty(),
                        avatarUrl = stream.avatarUrl.orEmpty(),
                        location = stream.country.orEmpty(),
                        time = "agora",
                        message = stream.message.orEmpty(),
                        isLive = true,
                        isHot = stream.isHot == true,
                    )
                }
            reminderFollowingIds = followingIds
        } catch (e: Exception) {
            android.util.Log.e("AppShell", "Falha ao carregar lembretes", e)
            reminderError = "Não foi possível carregar os lembretes."
        } finally {
            reminderLoading = false
        }
    }

    // Convites/overlays transitórios: fecham sozinhos. Sem isto um convite
    // PK/palco antigo (ou que o outro lado cancelou sem avisar) ficava por
    // cima de tudo, esperando um clique para liberar o app.
    LaunchedEffect(state.activePKInvite) {
        val inv = state.activePKInvite ?: return@LaunchedEffect
        delay(10_000)
        if (state.activePKInvite === inv) state.activePKInvite = null
    }
    LaunchedEffect(state.stageInvite) {
        val inv = state.stageInvite ?: return@LaunchedEffect
        delay(10_000)
        if (state.stageInvite === inv) state.stageInvite = null
    }

    // Guards do web: loading → spinner; sem user → spinner
    if (isLoadingCurrentUser || !hasCurrentUser) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // live-fixed: trava o layout quando live/chat/voice-room ativos
        val liveFixed = state.liveFixed ||
            (state.activeStream != null && state.streamRoomData != null) ||
            state.chattingWith != null

        // ── 1. PKInviteModal ──────────────────────────────────────────
        state.activePKInvite?.let { pkInviteModal(it) }

        // ── 2. StageInvite (subir no palco) ───────────────────────────
        state.stageInvite?.let { inv ->
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                // card #181a24 rounded-2xl border white/10 p-5 (web ~5685)
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .background(Color(0xFF181A24), androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TextWeb(inv.inviterName, color = Color.White)
                    TextWeb(trRaw("para subir no palco da sala de voz"), color = Color.White.copy(alpha = 0.5f))
                    TextWeb(inv.roomName, color = Color(0xFF67E8F9).copy(alpha = 0.7f))
                    // botões Recusar / Aceitar (cyan→blue gradient)
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.padding(top = 20.dp),
                    ) {
                        // Recusar
                        Box(
                            Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.06f), androidx.compose.foundation.shape.CircleShape)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) { TextWeb(trRaw("Recusar"), color = Color.White.copy(alpha = 0.8f)) }
                        Box(Modifier.padding(horizontal = 12.dp)) {}
                        // Aceitar
                        Box(
                            Modifier
                                .weight(1f)
                                .background(
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(Color(0xFF06B6D4), Color(0xFF2563EB))
                                    ),
                                    androidx.compose.foundation.shape.CircleShape,
                                )
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) { TextWeb(trRaw("Aceitar"), color = Color.White) }
                    }
                }
            }
        }

        // ── 3. authGate → LoginScreen fullscreen ─────────────────────
        state.authGate?.let { gate ->
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                loginScreen(gate.reason)
            }
        }

        // ── 4. ChatScreen (modal sobre live / página fora) ────────────
        if (state.chattingWith != null) {
            if (state.chatIsModal) {
                // modal: fundo escurecido, fecha ao tocar fora (web onClick)
                Box(
                    Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                ) {
                    chatScreen(state.chattingWith, true)
                }
            } else {
                Box(Modifier.fillMaxSize()) {
                    chatScreen(state.chattingWith, false)
                }
            }
        }

        // ── 5. GateTransitionOverlay (portão 3D) ──────────────────────
        if (state.gatePhase != null && state.gatePhase != "idle") {
            GateTransitionOverlay(
                phase = state.gatePhase ?: "enter",
                onFinished = { state.gatePhase = "idle" },
            )
        }

        // ── 6. AgeVerificationGate ────────────────────────────────────
        AgeVerificationGate(
            open = state.ageGatePending != null,
            onVerified = { state.ageGatePending = null },
            onExit = { state.ageGatePending = null },
            onRequireAuth = { state.authGate = AuthGateData("continue") },
        )

        // ── 7. Conteúdo principal ─────────────────────────────────────
        // StreamRoom + PKBattle têm precedência; senão as rotas normais.
        val showStream = state.activeStream != null && state.streamRoomData != null
        val showPK = state.isPKBattleActive && state.pkOpponent != null
        when {
            showStream && showPK -> {
                // sala escondida enquanto PK ativa (publish/socket vivos atrás)
                pkBattleScreen()
            }
            showStream -> streamRoom()
            else -> {
                Box(Modifier.fillMaxSize()) {
                    content()
                    // FooterNav só nas abas principais
                    if (!state.chattingWith.let { it != null }) {
                        footerNav()
                    }
                }
            }
        }

        // ── 8. Modais/telas auxiliares (z-order do web) ───────────────
        if (state.isReminderModalOpen) {
            ReminderModal(
                isOpen = true,
                streamers = reminderStreamers,
                followedIds = reminderFollowingIds,
                isLoading = reminderLoading,
                error = reminderError,
                onClose = { state.isReminderModalOpen = false },
                onRetry = { reminderReloadKey++ },
                onSelectStream = { streamer ->
                    state.isReminderModalOpen = false
                    val destination = if (streamer.isVoiceRoom) {
                        Routes.voiceRoom(streamer.streamId)
                    } else {
                        Routes.stream(streamer.streamId)
                    }
                    AppShellBridge.navController?.navigate(destination)
                },
                onFollow = { streamId ->
                    val streamer = reminderStreamers.firstOrNull { it.id == streamId }
                    val userId = currentUser?.id.orEmpty()
                    if (streamer == null || streamer.hostId.isBlank() || userId == streamer.hostId) {
                        AppShellBridge.addToast(trRaw("Não foi possível seguir este usuário."), ToastType.ERROR)
                    } else {
                        reminderScope.launch {
                            try {
                                val response = ApiClient.api.toggleFollowById(
                                    streamer.hostId,
                                )
                                if (response["success"] == false) {
                                    throw IllegalStateException("O servidor recusou a solicitação.")
                                }
                                val isFollowing = response["isFollowing"] as? Boolean
                                    ?: response["following"] as? Boolean
                                    ?: (streamer.hostId !in reminderFollowingIds)
                                reminderFollowingIds = if (isFollowing) {
                                    reminderFollowingIds + streamer.hostId
                                } else {
                                    reminderFollowingIds - streamer.hostId
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("AppShell", "Falha ao seguir usuário pelo lembrete", e)
                                AppShellBridge.addToast(trRaw("Não foi possível atualizar o seguimento."), ToastType.ERROR)
                            }
                        }
                    }
                },
                onOpenLiveHistory = {
                    state.isReminderModalOpen = false
                    AppShellBridge.navController?.navigate(Routes.LIVE_HISTORY)
                        ?: AppShellBridge.addToast(trRaw("Não foi possível abrir o histórico."), ToastType.ERROR)
                },
            )
        }
        if (state.isRegionModalOpen) {
            RegionModal(isOpen = true, onClose = { state.isRegionModalOpen = false })
        }
        state.photoViewerData?.let { pv ->
            FullScreenPhotoViewer(
                photo = pv.photo,
                isLiking = pv.isLiking,
                onClose = { state.photoViewerData = null },
                onLike = {
                    val photo = pv.photo
                    val userId = currentUser?.id?.takeIf { it.isNotBlank() }
                    when {
                        pv.isLiking -> Unit
                        photo == null || photo.id.isBlank() ->
                            AppShellBridge.addToast(trRaw("Esta publicação não pode ser curtida."), ToastType.ERROR)
                        userId == null ->
                            AppShellBridge.addToast(trRaw("Faça login para curtir."), ToastType.ERROR)
                        else -> {
                            state.photoViewerData = pv.copy(isLiking = true)
                            reminderScope.launch {
                                try {
                                    val result = ApiClient.api.likePhoto(
                                        photo.id,
                                        mapOf("userId" to userId, "photoUrl" to photo.mediaUrl),
                                    )
                                    if (result["success"] != true) {
                                        throw IllegalStateException("A API não confirmou a curtida.")
                                    }
                                    val current = state.photoViewerData
                                    if (current?.photo?.id == photo.id) {
                                        val isLiked = result["isLiked"] as? Boolean ?: !photo.isLiked
                                        val likes = (result["likes"] as? Number)?.toInt()
                                            ?: (photo.likes + if (isLiked) 1 else -1).coerceAtLeast(0)
                                        state.photoViewerData = current.copy(
                                            photo = current.photo?.copy(likes = likes, isLiked = isLiked),
                                            isLiking = false,
                                        )
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("AppShell", "Falha ao curtir publicação", e)
                                    val current = state.photoViewerData
                                    if (current?.photo?.id == photo.id) {
                                        state.photoViewerData = current.copy(isLiking = false)
                                    }
                                    AppShellBridge.addToast(
                                        e.message ?: trRaw("Não foi possível curtir a publicação."),
                                        ToastType.ERROR,
                                    )
                                }
                            }
                        }
                    }
                },
                onViewProfile = { user ->
                    state.photoViewerData = null
                    if (user.id.isBlank()) {
                        AppShellBridge.addToast(trRaw("Perfil indisponível."), ToastType.ERROR)
                    } else {
                        AppShellBridge.navController?.navigate(Routes.broadcaster(user.id))
                            ?: AppShellBridge.addToast(trRaw("Não foi possível abrir o perfil."), ToastType.ERROR)
                    }
                },
            )
        }
        if (state.isEndStreamSummaryOpen) {
            EndStreamSummaryScreen(
                data = StreamSummaryData(),
                onClose = { state.isEndStreamSummaryOpen = false },
            )
        }
        if (state.isEditingProfile) {
            EditProfileScreen(onBack = { state.isEditingProfile = false })
        }
        if (state.isWalletScreenOpen) {
            WalletScreen(onBack = { state.isWalletScreenOpen = false })
        }
        state.purchasePackage?.let { pkg ->
            ConfirmPurchaseScreen(
                packageDetails = pkg,
                onClose = { state.purchasePackage = null },
            )
        }
        if (state.isCadastralScreenOpen) {
            CadastralDataScreen(onClose = { state.isCadastralScreenOpen = false })
        }
        if (state.isFollowingScreenOpen) {
            FollowingScreen(onBack = { state.isFollowingScreenOpen = false })
        }
        if (state.isFansScreenOpen) {
            FansScreen(onBack = { state.isFansScreenOpen = false })
        }
        if (state.isFriendRequestsScreenOpen) {
            FriendRequestsScreen(onBack = { state.isFriendRequestsScreenOpen = false })
        }
        if (state.isVisitorsScreenOpen) {
            VisitorsScreen(onBack = { state.isVisitorsScreenOpen = false })
        }
        if (state.isTopFansScreenOpen) {
            TopFansScreen(onBack = { state.isTopFansScreenOpen = false })
        }
        if (state.isMyLevelScreenOpen) {
            MyLevelScreen(onBack = { state.isMyLevelScreenOpen = false })
        }
        if (state.isBlockListScreenOpen) {
            BlockListScreen(onClose = { state.isBlockListScreenOpen = false })
        }
        if (state.isAvatarProtectionScreenOpen) {
            AvatarProtectionScreen(onClose = { state.isAvatarProtectionScreenOpen = false })
        }
        if (state.isMarketScreenOpen) {
            MarketScreen(onBack = { state.isMarketScreenOpen = false })
        }
        if (state.isFAQScreenOpen) {
            FAQScreen(onClose = { state.isFAQScreenOpen = false })
        }
        if (state.isSettingsScreenOpen) {
            WebSettingsScreen(
                currentLanguage = WebI18n.language,
                translate = { key -> translate(key, null) },
                onLanguageSelected = { code ->
                    reminderScope.launch { WebI18n.setLanguage(languageContext, code, currentUser?.id) }
                },
                onClose = { state.isSettingsScreenOpen = false },
            )
        }
        if (state.isPipSettingsModalOpen) {
            PipSettingsModal(isOpen = true, onClose = { state.isPipSettingsModalOpen = false })
        }
        if (state.isLanguageModalOpen) {
            LanguageSelectionModal(
                isOpen = true,
                currentLanguage = WebI18n.language,
                title = translate("languageModal.title", null),
                saveText = translate("common.save", null),
                onClose = { state.isLanguageModalOpen = false },
                onSave = { code ->
                    reminderScope.launch { WebI18n.setLanguage(languageContext, code, currentUser?.id) }
                    state.isLanguageModalOpen = false
                },
            )
        }
        if (state.isSearchScreenOpen) {
            SearchScreen(onBack = { state.isSearchScreenOpen = false })
        }
        if (state.isPrivateInviteModalOpen) {
            PrivateInviteModal(isOpen = true, onClose = { state.isPrivateInviteModalOpen = false })
        }
        if (state.isLiveHistoryOpen) {
            LiveHistoryScreen(isOpen = true, onClose = { state.isLiveHistoryOpen = false })
        }
        if (state.isPrivateChatModalOpen) {
            PrivateChatModal(
                isOpen = true,
                onClose = { state.isPrivateChatModalOpen = false },
                onStartChat = { friend ->
                    AppShellBridge.navController?.navigate(Routes.chat(friend.id))
                    state.isPrivateChatModalOpen = false
                },
            )
        }
        if (state.isPKTimerSettingsOpen) {
            PKBattleTimerSettingsScreen(isOpen = true, onBack = { state.isPKTimerSettingsOpen = false })
        }
        if (state.isVIPCenterOpen) {
            VIPCenterScreen(
                isOpen = true,
                user = VipUser(),
                onClose = { state.isVIPCenterOpen = false },
            )
        }
        if (state.isPaymentSuccessOpen) {
            PaymentSuccessScreen(onClose = { state.isPaymentSuccessOpen = false })
        }
        if (state.isEndStreamConfirmOpen) {
            EndStreamConfirmationModal(
                onCancel = { if (!state.isEndingStream) state.isEndStreamConfirmOpen = false },
                onConfirm = { state.isEndStreamConfirmOpen = false },
                isPK = state.isPKBattleActive,
                disabled = state.isEndingStream,
            )
        }
        if (state.isLocationPermissionModalOpen) {
            LocationPermissionModal(
                isOpen = true,
                onAllow = { state.isLocationPermissionModalOpen = false },
                onDeny = { state.isLocationPermissionModalOpen = false },
            )
        }

        // ── Banners/notificações/toasts (sempre por cima) ──────────────
        inAppNotificationBanner()
        liveNotificationModal()
        floatingChatNotification()
        giftAdminPanel()
        updateAvailableModal()
        toastStack()

        // Picture-in-picture (mesmo comportamento do web: mini-player flutuante ao fechar live como viewer)
        AppShellBridge.pipStreamer?.let { st ->
            FloatingPlayer(
                streamer = st,
                visible = true,
                onClose = {
                    AppShellBridge.pipStreamer = null
                    AppShellBridge.pipStreamId = null
                },
                onRestore = {
                    val sid = AppShellBridge.pipStreamId
                    AppShellBridge.pipStreamer = null
                    AppShellBridge.pipStreamId = null
                    if (!sid.isNullOrBlank()) {
                        AppShellBridge.navController?.navigate(Routes.stream(sid))
                    }
                },
            )
        }
    }
}

/** Text helper local (componentes web usam Text próprio, mas no shell
 *  precisamos de algo simples para o card de stage invite). */
@Composable
private fun TextWeb(text: String, color: Color, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(
        text = text,
        color = color,
        modifier = modifier,
        fontSize = androidx.compose.ui.unit.TextUnit(13f, androidx.compose.ui.unit.TextUnitType.Sp),
    )
}
