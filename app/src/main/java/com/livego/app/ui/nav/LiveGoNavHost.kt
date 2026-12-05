package com.livego.app.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.PurchasePackage
import com.livego.app.ui.components.LiveGoFooterNav
import com.livego.app.ui.explore.ExploreScreen
import com.livego.app.ui.golive.GoLiveScreen
import com.livego.app.ui.home.HomeScreen
import com.livego.app.ui.login.LoginScreen
import com.livego.app.ui.messages.ChatScreen
import com.livego.app.ui.messages.MessagesScreen
import com.livego.app.ui.misc.*
import com.livego.app.ui.onboarding.*
import com.livego.app.ui.pk.PKBattleScreen
import com.livego.app.ui.pk.PkBattleStore
import com.livego.app.ui.profile.*
import com.livego.app.ui.profile.subs.*
import com.livego.app.ui.screens.ConfigureWithdrawalMethodScreen
import com.livego.app.ui.settings.*
import com.livego.app.ui.shop.MarketScreen
import com.livego.app.ui.shop.ShopScreen
import com.livego.app.ui.stream.StreamRoomScreen
import com.livego.app.ui.voiceroom.VoiceRoomScreen
import kotlinx.coroutines.launch

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val STREAM = "stream/{streamId}"
    const val HOST_STREAM = "host-stream/{streamId}"
    const val GOLIVE = "golive"
    const val MESSAGES = "messages"
    const val CHAT = "chat/{userId}"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val FRIEND_REQUESTS = "friend-requests"
    const val LIVE_HISTORY = "live-history"
    const val END_STREAM = "end-stream"
    const val SHOP = "shop"
    const val WALLET = "wallet?tab={tab}"
    const val PURCHASE_HISTORY = "purchase-history"
    const val CONFIRM_PURCHASE = "confirm-purchase"
    const val PAYMENT_SUCCESS = "payment-success"
    const val CONFIGURE_WITHDRAWAL = "configure-withdrawal"
    const val VIP_CENTER = "vip-center"
    const val MY_LEVEL = "my-level"
    const val USER_LEVELS = "user-levels"
    const val TOP_FANS = "top-fans"
    const val FANS = "fans/{userId}"
    const val FOLLOWING = "following/{userId}"
    const val VISITORS = "visitors/{userId}"
    const val MARKET = "market"
    const val BLOCK_LIST = "block-list"
    const val AVATAR_PROTECTION = "avatar-protection"
    const val FAQ = "faq"
    const val SETTINGS = "settings"
    const val EDIT_PROFILE = "edit-profile"
    const val BROADCASTER = "broadcaster/{userId}"
    const val VOICE_ROOM = "voice-room/{roomId}"
    const val PK_BATTLE = "pk/{pkId}"
    const val AGE_VERIFY = "age-verify"
    const val NOTIFICATIONS = "notifications"
    const val ONBOARDING = "onboarding"
    const val FRAMES = "frames"
    const val VIDEO_FEED = "video-feed"
    const val CADASTRAL_DATA = "cadastral-data"
    const val BASIC_INFO = "basic-info"
    // Settings sub-rotas
    const val APP_VERSION = "app-version"
    const val CONNECTED_ACCOUNTS = "connected-accounts"
    const val COPYRIGHT = "copyright"
    const val DELETE_ACCOUNT = "delete-account"
    const val EARNINGS_INFO = "earnings-info"
    const val GIFT_NOTIFICATIONS = "gift-notifications"
    const val NOTIFICATION_SETTINGS = "notification-settings"
    const val PK_TIMER_SETTINGS = "pk-timer-settings"
    const val PRIVACY_SETTINGS = "privacy-settings"
    const val PRIVATE_LIVE_SETTINGS = "private-live-settings"
    const val PUSH_SETTINGS = "push-settings"
    const val WHO_CAN_MESSAGE = "who-can-message"
    const val ZOOM_SETTINGS = "zoom-settings"
    const val VIDEO_QUALITY = "video-quality"
    const val TRANSLATION_SETTINGS = "translation-settings"
    const val AGE_VERIFICATION_SETTINGS = "age-verification-settings"

    fun stream(id: String) = "stream/$id"
    fun hostStream(id: String) = "host-stream/$id"
    fun chat(userId: String) = "chat/$userId"
    fun wallet(tab: String = "Diamante") = "wallet?tab=$tab"
    fun fans(userId: String) = "fans/$userId"
    fun following(userId: String) = "following/$userId"
    fun visitors(userId: String) = "visitors/$userId"
    fun broadcaster(userId: String) = "broadcaster/$userId"
    fun voiceRoom(roomId: String) = "voice-room/$roomId"
    fun pk(pkId: String) = "pk/$pkId"
}

@Composable
fun LiveGoNavHost() {
    val nav = rememberNavController()
    // Expoe o navigator pro AppShellBridge (navigate global do App.tsx)
    LaunchedEffect(nav) { com.livego.app.ui.screens.AppShellBridge.navController = nav }
    val user by AuthStore.user.collectAsState()
    val loggedIn = !user?.id.isNullOrEmpty()

    // Estado compartilhado para fluxo de compra
    var pendingPackage by remember { mutableStateOf<PurchasePackage?>(null) }
    var pendingMethod by remember { mutableStateOf("pix_card") }

    // ⚔️ PK global — equivalente ao App.tsx do web: pk_battle_start abre a
    // tela de batalha por cima de qualquer tela (só os dois hosts recebem).
    val pkBattle = PkBattleStore.battle
    var pkNavHandled by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { PkBattleStore.ensureListening() }
    LaunchedEffect(pkBattle?.battleId, pkBattle?.dismissed) {
        val b = pkBattle
        if (b != null && !b.dismissed && b.battleId.isNotBlank() &&
            pkNavHandled != b.battleId) {
            pkNavHandled = b.battleId
            nav.navigate(Routes.pk(b.battleId))
        }
    }

    // Troca de aba inferior — igual ao web (rotas /, /video, /messages, /profile):
    // volta sempre para a HOME na base, sem empilhar telas.
    fun goTab(route: String) {
        nav.navigate(route) {
            popUpTo(Routes.HOME)
            launchSingleTop = true
        }
    }

    // FooterNav compartilhado — visível só nas 4 abas principais (igual web)
    fun tabBar(active: String): @Composable () -> Unit = {
        LiveGoFooterNav(
            activeTab = active,
            user = user,
            onHome = { goTab(Routes.HOME) },
            onVideo = { goTab(Routes.EXPLORE) },
            onGoLive = { nav.navigate(Routes.GOLIVE) },
            onMessages = { goTab(Routes.MESSAGES) },
            onProfile = { goTab(Routes.PROFILE) },
        )
    }

    NavHost(
        navController = nav,
        startDestination = if (loggedIn) Routes.HOME else Routes.LOGIN,
    ) {
        // ── Auth ──────────────────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                nav.navigate(Routes.HOME) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }
        composable(Routes.AGE_VERIFY) {
            AgeVerifyScreen(
                onVerified = { nav.popBackStack() },
                onBack = { nav.popBackStack() },
            )
        }

        // ── Principal ─────────────────────────────────────────────
        composable(Routes.HOME) {
            HomeScreen(
                onOpenStream = { id -> nav.navigate(Routes.stream(id)) },
                onGoLive = { nav.navigate(Routes.GOLIVE) },
                onMessages = { nav.navigate(Routes.MESSAGES) },
                onProfile = { nav.navigate(Routes.PROFILE) },
                onExplore = { nav.navigate(Routes.EXPLORE) },
                onSearch = { nav.navigate(Routes.SEARCH) },
                onOpenVoiceRoom = { id -> nav.navigate(Routes.voiceRoom(id)) },
                // Sino = ReminderModal (port Kotlin de components/ReminderModal.tsx),
                // renderizado pelo AppShell quando isReminderModalOpen = true.
                onOpenNotifications = {
                    com.livego.app.ui.screens.AppShellBridge.state.isReminderModalOpen = true
                },
            )
        }
        composable(Routes.EXPLORE) {
            ExploreScreen(
                onBack = { nav.popBackStack() },
                onOpenPhoto = { _, _ -> },
                onViewProfile = { id -> nav.navigate(Routes.broadcaster(id)) },
                bottomBar = tabBar("video"),
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { id -> nav.navigate(Routes.broadcaster(id)) },
                onOpenStream = { id -> nav.navigate(Routes.stream(id)) },
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationCenter(onBack = { nav.popBackStack() })
        }

        // ── Live / transmissão ────────────────────────────────────
        composable(
            Routes.STREAM,
            arguments = listOf(navArgument("streamId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val streamId = backStackEntry.arguments?.getString("streamId") ?: ""
            StreamRoomScreen(
                streamId = streamId,
                onBack = { nav.popBackStack() },
            )
        }
        composable(
            Routes.HOST_STREAM,
            arguments = listOf(navArgument("streamId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val streamId = backStackEntry.arguments?.getString("streamId") ?: ""
            StreamRoomScreen(
                streamId = streamId,
                isBroadcasterOverride = true,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.GOLIVE) {
            GoLiveScreen(
                onClose = { nav.popBackStack() },
                onOpenStream = { id ->
                    nav.navigate(Routes.hostStream(id)) {
                        popUpTo(Routes.GOLIVE) { inclusive = true }
                    }
                },
                onOpenVoiceRoom = { id ->
                    nav.navigate(Routes.voiceRoom(id)) {
                        popUpTo(Routes.GOLIVE) { inclusive = true }
                    }
                },
            )
        }
        composable(
            Routes.VOICE_ROOM,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            VoiceRoomScreen(roomId = roomId, onBack = { nav.popBackStack() })
        }
        composable(
            Routes.PK_BATTLE,
            arguments = listOf(navArgument("pkId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val pkId = backStackEntry.arguments?.getString("pkId") ?: ""
            PKBattleScreen(
                pkId = pkId,
                onBack = { PkBattleStore.dismiss(); nav.popBackStack() },
                onOpenProfile = { uid -> nav.navigate(Routes.broadcaster(uid)) },
                onOpenPrivateChat = { uid -> nav.navigate(Routes.chat(uid)) },
                onOpenFriendRequests = { nav.navigate(Routes.FRIEND_REQUESTS) },
            )
        }
        composable(Routes.LIVE_HISTORY) {
            LiveHistoryScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.END_STREAM) {
            EndStreamSummaryScreen(
                streamTitle = "", viewers = 0, likes = 0, duration = "00:00",
                onClose = { nav.popBackStack() },
            )
        }

        // ── Mensagens ─────────────────────────────────────────────
        composable(Routes.MESSAGES) {
            MessagesScreen(
                onBack = { nav.popBackStack() },
                onOpenChat = { uid -> nav.navigate(Routes.chat(uid)) },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
                onOpenStream = { id -> nav.navigate(Routes.stream(id)) },
                bottomBar = tabBar("messages"),
            )
        }
        composable(
            Routes.CHAT,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ChatScreen(
                partnerId = userId,
                onBack = { nav.popBackStack() },
                onOpenProfile = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }
        composable(Routes.FRIEND_REQUESTS) {
            FriendRequestsScreen(onBack = { nav.popBackStack() })
        }

        // ── Perfil ────────────────────────────────────────────────
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet("Diamante")) },
                onOpenEarnings = { nav.navigate(Routes.wallet("Ganhos")) },
                onOpenMarket = { nav.navigate(Routes.MARKET) },
                onOpenMyLevel = { nav.navigate(Routes.MY_LEVEL) },
                onOpenTopFans = { nav.navigate(Routes.TOP_FANS) },
                onOpenBlockList = { nav.navigate(Routes.BLOCK_LIST) },
                onOpenAvatarProtection = { nav.navigate(Routes.AVATAR_PROTECTION) },
                onOpenUserLevels = { nav.navigate(Routes.USER_LEVELS) },
                onOpenFAQ = { nav.navigate(Routes.FAQ) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onOpenFollowing = { nav.navigate(Routes.following(user?.id ?: "")) },
                onOpenFans = { nav.navigate(Routes.fans(user?.id ?: "")) },
                onOpenVisitors = { nav.navigate(Routes.visitors(user?.id ?: "")) },
                onEditProfile = { nav.navigate(Routes.EDIT_PROFILE) },
                onEnterMyStream = {},
                bottomBar = tabBar("profile"),
            )
        }
        composable(
            Routes.BROADCASTER,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getString("userId") ?: ""
            BroadcasterProfileScreen(
                userId = uid,
                onBack = { nav.popBackStack() },
                onOpenChat = { id -> nav.navigate(Routes.chat(id)) },
                onOpenStream = { id -> nav.navigate(Routes.stream(id)) },
            )
        }
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onLogout = {
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenRoute = { route ->
                    when (route) {
                        "edit-profile" -> nav.navigate(Routes.EDIT_PROFILE)
                        "faq" -> nav.navigate(Routes.FAQ)
                        "avatar-protection" -> nav.navigate(Routes.AVATAR_PROTECTION)
                        "block-list" -> nav.navigate(Routes.BLOCK_LIST)
                        else -> nav.navigate(route)
                    }
                },
            )
        }

        // ── Onboarding (fluxo Google-style) ───────────────────────
        composable(Routes.ONBOARDING) {
            var step by remember { mutableStateOf(0) }
            when (step) {
                0 -> AddAccountScreen(
                    onBack = { nav.popBackStack() },
                    onLogin = { step = 1 },
                    onCreateAccount = { step = 2 },
                )
                1 -> CreatePasswordScreen(
                    onBack = { step = 0 },
                    onNext = { nav.popBackStack() },
                )
                2 -> CreateAccountScreen(
                    onBack = { step = 0 },
                    onNext = { _, _ -> step = 3 },
                )
                3 -> ChooseGmailScreen(
                    onBack = { step = 2 },
                    onNext = { step = 4 },
                )
                else -> CreatePasswordScreen(
                    onBack = { step = 3 },
                    onNext = { nav.popBackStack() },
                )
            }
        }

        // ── Perfil extra ──────────────────────────────────────────
        composable(Routes.FRAMES) {
            FrameScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet("Diamante")) },
            )
        }
        composable(Routes.VIDEO_FEED) {
            VideoScreen(
                onOpenPhotoViewer = { _, _ -> },
            )
        }
        composable(Routes.CADASTRAL_DATA) {
            CadastralDataScreen(
                onBack = { nav.popBackStack() },
                onSaved = { nav.popBackStack() },
            )
        }
        composable(Routes.BASIC_INFO) {
            BasicInfoScreen(
                onBack = { nav.popBackStack() },
                onNext = { nav.popBackStack() },
            )
        }

        // ── Settings sub-telas ────────────────────────────────────
        composable(Routes.APP_VERSION) { AppVersionScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.CONNECTED_ACCOUNTS) { ConnectedAccountsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.COPYRIGHT) { CopyrightScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.DELETE_ACCOUNT) {
            DeleteAccountScreen(
                onBack = { nav.popBackStack() },
                onDeleted = {
                    nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
            )
        }
        composable(Routes.EARNINGS_INFO) { EarningsInfoScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.GIFT_NOTIFICATIONS) { GiftNotificationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.NOTIFICATION_SETTINGS) { NotificationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PK_TIMER_SETTINGS) { PKBattleTimerSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PRIVACY_SETTINGS) { PrivacySettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PRIVATE_LIVE_SETTINGS) { PrivateLiveSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PUSH_SETTINGS) { PushSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.WHO_CAN_MESSAGE) { WhoCanMessageScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ZOOM_SETTINGS) { ZoomSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.VIDEO_QUALITY) { VideoQualitySettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.TRANSLATION_SETTINGS) { TranslationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.AGE_VERIFICATION_SETTINGS) { AgeVerificationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable("language") { LanguageScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.BLOCK_LIST) {
            BlockListScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.AVATAR_PROTECTION) {
            AvatarProtectionScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.FAQ) {
            FAQScreen(onBack = { nav.popBackStack() })
        }

        // ── Níveis / ranking ──────────────────────────────────────
        composable(Routes.MY_LEVEL) {
            MyLevelScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.USER_LEVELS) {
            UserLevelsScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.TOP_FANS) {
            TopFansScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }
        composable(
            Routes.FANS,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            FansScreen(
                onBack = { nav.popBackStack() },
                userId = backStackEntry.arguments?.getString("userId") ?: "",
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }
        composable(
            Routes.FOLLOWING,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            FollowingScreen(
                onBack = { nav.popBackStack() },
                userId = backStackEntry.arguments?.getString("userId") ?: "",
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }
        composable(
            Routes.VISITORS,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            VisitorsScreen(
                onBack = { nav.popBackStack() },
                userId = backStackEntry.arguments?.getString("userId") ?: "",
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }

        // ── Loja / compras ────────────────────────────────────────
        composable(Routes.SHOP) {
            ShopScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet("Diamante")) },
            )
        }
        composable(Routes.MARKET) {
            MarketScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet("Diamante")) },
            )
        }
        composable(
            Routes.WALLET,
            arguments = listOf(navArgument("tab") {
                type = NavType.StringType
                defaultValue = "Diamante"
            }),
        ) { backStackEntry ->
            WalletScreen(
                onBack = { nav.popBackStack() },
                initialTab = backStackEntry.arguments?.getString("tab") ?: "Diamante",
                onOpenPurchase = { pkg, _ ->
                    pendingPackage = pkg
                    nav.navigate(Routes.CONFIRM_PURCHASE)
                },
                onOpenHistory = { nav.navigate(Routes.PURCHASE_HISTORY) },
                onOpenWithdrawConfig = { nav.navigate(Routes.CONFIGURE_WITHDRAWAL) },
            )
        }
        composable(Routes.PURCHASE_HISTORY) {
            PurchaseHistoryScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.CONFIRM_PURCHASE) {
            pendingPackage?.let { pkg ->
                ConfirmPurchaseScreen(
                    pkg = pkg,
                    onBack = { nav.popBackStack() },
                    onSuccess = { p, m ->
                        pendingMethod = m
                        nav.navigate(Routes.PAYMENT_SUCCESS) {
                            popUpTo(Routes.CONFIRM_PURCHASE) { inclusive = true }
                        }
                    },
                )
            } ?: nav.popBackStack()
        }
        composable(Routes.PAYMENT_SUCCESS) {
            pendingPackage?.let { pkg ->
                PaymentSuccessScreen(
                    pkg = pkg,
                    method = pendingMethod,
                    onClose = {
                        pendingPackage = null
                        nav.popBackStack(Routes.PROFILE, inclusive = false)
                    },
                )
            } ?: nav.popBackStack()
        }
        composable(Routes.CONFIGURE_WITHDRAWAL) {
            val scope = rememberCoroutineScope()
            var isSaving by remember { mutableStateOf(false) }
            val wm = user?.withdrawalMethod
            val wmMethod = wm?.get("method")?.toString() ?: "pix"
            val wmDetails = (wm?.get("details") as? Map<*, *>)
                ?.entries
                ?.associate { it.key.toString() to it.value }
                ?: emptyMap()
            val currentCountry = when (wmMethod) {
                "bank_ph" -> "ph"
                "bank_ec" -> "ec"
                else -> (user?.country ?: "br").lowercase()
            }

            ConfigureWithdrawalMethodScreen(
                currentCountry = currentCountry,
                currentMethod = wmMethod,
                currentDetails = wmDetails,
                isSaving = isSaving,
                onClose = { nav.popBackStack() },
                onSave = { _, method, fields ->
                    scope.launch {
                        isSaving = true
                        try {
                            val response = ApiClient.api.pandaSetMethod(
                                mapOf("method" to method, "details" to fields)
                            )
                            if (response["success"] as? Boolean == true) {
                                val returned = response["withdrawal_method"]
                                    ?: response["user"]
                                val withdrawalMethod = returned as? Map<*, *>
                                user?.let { current ->
                                    if (withdrawalMethod != null) {
                                        AuthStore.updateUser(current.copy(
                                            withdrawalMethod = withdrawalMethod.entries.associate {
                                                it.key.toString() to it.value
                                            }
                                        ))
                                    } else {
                                        AuthStore.updateUser(current.copy(
                                            withdrawalMethod = mapOf(
                                                "method" to method,
                                                "details" to fields,
                                            )
                                        ))
                                    }
                                }
                                nav.popBackStack()
                            }
                        } catch (_: Exception) {
                        } finally {
                            isSaving = false
                        }
                    }
                },
            )
        }

        // ── VIP ───────────────────────────────────────────────────
        composable(Routes.VIP_CENTER) {
            VipCenterScreen(onBack = { nav.popBackStack() })
        }
    }
}
