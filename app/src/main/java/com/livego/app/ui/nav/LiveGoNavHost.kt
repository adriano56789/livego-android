package com.livego.app.ui.nav

import com.livego.app.ui.screens.i18n.trRaw

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.google.gson.Gson
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.PurchasePackage
import com.livego.app.data.Streamer
import com.livego.app.data.TokenStore
import com.livego.app.data.SocketManager
import com.livego.app.data.User
import com.livego.app.ui.components.LiveGoFooterNav
import com.livego.app.ui.components.ToastType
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
import com.livego.app.ui.screens.EditProfilePhoto
import com.livego.app.ui.screens.EditProfileScreen as EditProfileUiScreen
import com.livego.app.ui.screens.FullScreenPhoto
import com.livego.app.ui.screens.PhotoViewerData
import com.livego.app.ui.screens.settings.ConnectedGoogleAccount
import com.livego.app.ui.screens.settings.ConnectedAccountsScreen as ConnectedAccountsUiScreen
import com.livego.app.ui.settings.*
import com.livego.app.ui.shop.MarketScreen
import com.livego.app.ui.shop.ShopScreen
import com.livego.app.ui.stream.StreamRoomScreen
import com.livego.app.ui.voiceroom.VoiceRoomScreen
import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.coroutines.resume

private suspend fun emitLiveStartedAfterConnection(
    streamId: String,
    streamer: Streamer,
    user: User?,
) {
    val uid = user?.id?.takeIf { it.isNotBlank() } ?: return
    val socket = SocketManager.socket() ?: SocketManager.connect(TokenStore.token, uid)
    if (!socket.connected()) {
        val connected = withTimeoutOrNull(10_000L) {
            suspendCancellableCoroutine { continuation ->
                lateinit var listener: Emitter.Listener
                listener = Emitter.Listener {
                    socket.off(Socket.EVENT_CONNECT, listener)
                    if (continuation.isActive) continuation.resume(Unit)
                }
                socket.once(Socket.EVENT_CONNECT, listener)
                continuation.invokeOnCancellation {
                    socket.off(Socket.EVENT_CONNECT, listener)
                }
                if (socket.connected()) {
                    socket.off(Socket.EVENT_CONNECT, listener)
                    if (continuation.isActive) continuation.resume(Unit)
                }
            }
        }
        if (connected == null) {
            android.util.Log.w("LiveGoNavHost", "Socket nao conectou apos publicacao LiveKit")
            return
        }
    }

    SocketManager.emit("live_started", JSONObject().apply {
        put("streamId", streamer.streamId?.takeIf { it.isNotBlank() }
            ?: streamer.streamKey?.takeIf { it.isNotBlank() }
            ?: streamId)
        put("userId", uid)
        put("hostId", streamer.hostId?.takeIf { it.isNotBlank() } ?: uid)
        put("userName", user.name.ifBlank { streamer.name })
        put("avatar", user.avatarUrl.orEmpty())
    })
}

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val STREAM = "stream/{streamId}?hostStreamer={hostStreamer}"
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
    const val TOP_FANS_FOR_USER = "top-fans/user/{userId}"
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

    fun stream(id: String, hostStreamer: Streamer? = null): String {
        val route = "stream/${Uri.encode(id)}"
        return hostStreamer?.let {
            "$route?hostStreamer=${Uri.encode(Gson().toJson(it))}"
        } ?: route
    }
    fun chat(userId: String) = "chat/$userId"
    fun wallet(tab: String = trRaw("Diamante")) = "wallet?tab=$tab"
    fun fans(userId: String) = "fans/$userId"
    fun following(userId: String) = "following/$userId"
    fun visitors(userId: String) = "visitors/$userId"
    fun broadcaster(userId: String) = "broadcaster/$userId"
    fun topFans(userId: String) = "top-fans/user/$userId"
    fun voiceRoom(roomId: String) = "voice-room/$roomId"
    fun pk(pkId: String) = "pk/$pkId"
}

@Composable
fun LiveGoNavHost() {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    // Expoe o navigator pro AppShellBridge (navigate global do App.tsx)
    LaunchedEffect(nav) { com.livego.app.ui.screens.AppShellBridge.navController = nav }
    val user by AuthStore.user.collectAsState()
    val loggedIn = !user?.id.isNullOrEmpty()

    fun openUserLive(userId: String) {
        if (userId.isBlank()) return
        scope.launch {
            try {
                val streams = ApiClient.api.getLiveStreamers("popular", isLive = true).data?.streams.orEmpty()
                val streamer = streams.firstOrNull { it.hostId == userId || it.id == userId }
                val liveId = streamer?.id?.takeIf { it.isNotBlank() }
                    ?: user?.takeIf { it.id == userId }?.currentStreamId?.takeIf { it.isNotBlank() }
                if (liveId != null) {
                    nav.navigate(Routes.stream(liveId, streamer))
                } else {
                    android.util.Log.w("LiveGoNavHost", "Nenhuma transmissão ativa encontrada para $userId")
                }
            } catch (e: Exception) {
                android.util.Log.e("LiveGoNavHost", "Falha ao abrir transmissão de $userId", e)
            }
        }
    }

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
        // â”€â”€ Auth â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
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

        // â”€â”€ Principal â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.HOME) {
            HomeScreen(
                onOpenStream = { streamer ->
                    nav.navigate(Routes.stream(streamer.id, streamer))
                },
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
                onOpenPhoto = { photo ->
                    com.livego.app.ui.screens.AppShellBridge.state.photoViewerData = PhotoViewerData(photo)
                },
                onViewProfile = { id -> nav.navigate(Routes.broadcaster(id)) },
                bottomBar = tabBar("video"),
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { id -> nav.navigate(Routes.broadcaster(id)) },
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationCenter(onBack = { nav.popBackStack() })
        }

        // ── Live / transmissão ────────────────────────────────────
        composable(
            Routes.STREAM,
            arguments = listOf(
                navArgument("streamId") { type = NavType.StringType },
                navArgument("hostStreamer") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { backStackEntry ->
            val streamId = backStackEntry.arguments?.getString("streamId") ?: ""
            val hostStreamerJson = backStackEntry.arguments?.getString("hostStreamer").orEmpty()
            val hostStreamer = if (hostStreamerJson.isBlank()) null else try {
                Gson().fromJson(hostStreamerJson, Streamer::class.java)
            } catch (e: Exception) {
                android.util.Log.e("LiveGoNavHost", "Falha ao restaurar dados da transmissão", e)
                null
            }
            StreamRoomScreen(
                streamId = streamId,
                initialStreamer = hostStreamer,
                onHostPublishReady = { id ->
                    val base = hostStreamer ?: Streamer(id = id, hostId = user?.id ?: "", name = user?.name.orEmpty(), avatar = user?.avatarUrl ?: "")
                    emitLiveStartedAfterConnection(id, base, user)
                },
                onBack = { nav.popBackStack() },
                onOpenProfile = { uid -> nav.navigate(Routes.broadcaster(uid)) },
                onOpenChat = { uid -> nav.navigate(Routes.chat(uid)) },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
                onOpenVIPCenter = { nav.navigate(Routes.VIP_CENTER) },
            )
        }
        composable(Routes.GOLIVE) {
            GoLiveScreen(
                onClose = { nav.popBackStack() },
                onOpenStream = { streamer ->
                    nav.navigate(Routes.stream(streamer.id, streamer)) {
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
            VoiceRoomScreen(
                roomId = roomId,
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
                onOpenVIPCenter = { nav.navigate(Routes.VIP_CENTER) },
            )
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
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
                onOpenVIPCenter = { nav.navigate(Routes.VIP_CENTER) },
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

        // â”€â”€ Mensagens â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.MESSAGES) {
            MessagesScreen(
                onBack = { nav.popBackStack() },
                onOpenChat = { uid -> nav.navigate(Routes.chat(uid)) },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
                onOpenStream = { id -> nav.navigate(Routes.stream(id)) },
                onOpenFriendRequests = { nav.navigate(Routes.FRIEND_REQUESTS) },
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
                onOpenLive = ::openUserLive,
            )
        }
        composable(Routes.FRIEND_REQUESTS) {
            FriendRequestsScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }

        // â”€â”€ Perfil â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
                onOpenEarnings = { nav.navigate(Routes.wallet(trRaw("Ganhos"))) },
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
                onOpenProfile = {
                    user?.id?.takeIf { it.isNotBlank() }?.let { nav.navigate(Routes.broadcaster(it)) }
                },
                onEnterMyStream = {
                    user?.takeIf { it.isLive == true }?.id?.let(::openUserLive)
                },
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
                onOpenFans = { id -> nav.navigate(Routes.fans(id)) },
                onOpenFollowing = { id -> nav.navigate(Routes.following(id)) },
                onOpenTopFans = { id -> nav.navigate(Routes.topFans(id)) },
                onEditProfile = { nav.navigate(Routes.EDIT_PROFILE) },
            )
        }
        composable(Routes.EDIT_PROFILE) {
            val editUser = user
            val editUserId = editUser?.id.orEmpty()
            val scope = rememberCoroutineScope()
            val context = androidx.compose.ui.platform.LocalContext.current
            var profileValues by remember(editUserId) {
                mutableStateOf(
                    mapOf(
                        "name" to editUser?.name.orEmpty(),
                        "gender" to editUser?.gender.orEmpty(),
                        "birthday" to "",
                        "bio" to editUser?.bio.orEmpty(),
                        "residence" to "",
                        "emotional_status" to "",
                        "tags" to "",
                        "profession" to "",
                    )
                )
            }
            var photos by remember(editUserId) { mutableStateOf(emptyList<EditProfilePhoto>()) }
            var saving by remember { mutableStateOf(false) }

            val photoPicker = rememberLauncherForActivityResult(
                ActivityResultContracts.GetContent(),
            ) { uri ->
                if (uri != null) scope.launch {
                    if (editUserId.isBlank()) {
                        com.livego.app.ui.screens.AppShellBridge.addToast(
                            trRaw("Não foi possível identificar sua conta."),
                            ToastType.ERROR,
                        )
                        return@launch
                    }
                    if (photos.size >= 8) {
                        com.livego.app.ui.screens.AppShellBridge.addToast(
                            trRaw("O perfil pode ter no máximo 8 fotos."),
                            ToastType.ERROR,
                        )
                        return@launch
                    }
                    try {
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            ?: throw IllegalStateException("Não foi possível ler a foto selecionada.")
                        val contentType = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val part = MultipartBody.Part.createFormData(
                            "avatar",
                            "profile-${System.currentTimeMillis()}.jpg",
                            bytes.toRequestBody(contentType.toMediaTypeOrNull()),
                        )
                        val upload = ApiClient.api.uploadProfileAvatar(editUserId, part)
                        check(upload["success"] == true) {
                            upload["error"]?.toString() ?: trRaw("Não foi possível enviar a foto.")
                        }
                        val avatarUrl = upload["avatarUrl"]?.toString()
                            ?.takeIf(String::isNotBlank)
                            ?: throw IllegalStateException("O servidor não retornou o endereço da foto.")
                        val photoId = "obra_${editUserId}_${System.currentTimeMillis()}"
                        val newPhotos = listOf(EditProfilePhoto(photoId, avatarUrl)) + photos
                        val response = ApiClient.api.updateUser(
                            editUserId,
                            mapOf(
                                "avatarUrl" to avatarUrl,
                                "obras" to newPhotos.map { mapOf("id" to it.id, "url" to it.url) },
                            ),
                        )
                        check(response["success"] == true) {
                            response["error"]?.toString() ?: trRaw("A foto foi enviada, mas não pôde ser salva no perfil.")
                        }
                        val rawUser = response["user"] ?: response["data"]
                        if (rawUser != null) {
                            AuthStore.updateUser(
                                Gson().fromJson(Gson().toJson(rawUser), User::class.java)
                            )
                        } else {
                            AuthStore.currentUser?.let { AuthStore.updateUser(it.copy(avatarUrl = avatarUrl)) }
                        }
                        photos = newPhotos
                        com.livego.app.ui.screens.AppShellBridge.addToast(
                            trRaw("Foto adicionada ao perfil."),
                            ToastType.SUCCESS,
                        )
                    } catch (e: Exception) {
                        com.livego.app.ui.screens.AppShellBridge.addToast(
                            e.message ?: trRaw("Não foi possível adicionar a foto."),
                            ToastType.ERROR,
                        )
                    }
                }
            }

            LaunchedEffect(editUserId) {
                if (editUserId.isBlank()) {
                    com.livego.app.ui.screens.AppShellBridge.addToast(
                        trRaw("Faça login para editar seu perfil."),
                        ToastType.ERROR,
                    )
                    return@LaunchedEffect
                }
                val fieldErrors = mutableListOf<String>()
                suspend fun readField(
                    fallback: String,
                    request: suspend () -> Map<String, Any?>,
                ): String = try {
                    request()["value"]?.toString() ?: fallback
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    fieldErrors += e.message ?: "Falha ao carregar um campo do perfil."
                    fallback
                }

                val loadedValues = supervisorScope {
                    val name = async { readField(editUser?.name.orEmpty()) { ApiClient.api.perfilApelido() } }
                    val gender = async { readField(editUser?.gender.orEmpty()) { ApiClient.api.perfilGenero() } }
                    val birthday = async { readField("") { ApiClient.api.perfilAniversario() } }
                    val bio = async { readField(editUser?.bio.orEmpty()) { ApiClient.api.perfilApresentacao() } }
                    val residence = async { readField("") { ApiClient.api.perfilResidencia() } }
                    val emotionalStatus = async { readField("") { ApiClient.api.perfilEstadoEmocional() } }
                    val tags = async { readField("") { ApiClient.api.perfilTags() } }
                    mapOf(
                        "name" to name.await(),
                        "gender" to gender.await(),
                        "birthday" to birthday.await(),
                        "bio" to bio.await(),
                        "residence" to residence.await(),
                        "emotional_status" to emotionalStatus.await(),
                        "tags" to tags.await(),
                    )
                }
                profileValues = profileValues + loadedValues
                if (fieldErrors.isNotEmpty()) {
                    com.livego.app.ui.screens.AppShellBridge.addToast(
                        trRaw("Alguns dados do perfil não puderam ser carregados."),
                        ToastType.ERROR,
                    )
                }
                try {
                    val response = ApiClient.api.getUserPhotoGallery(editUserId)
                    val list = (response["data"] as? List<*>)
                        ?: (response["photos"] as? List<*>)
                        ?: (response["obras"] as? List<*>)
                        ?: emptyList<Any?>()
                    photos = list.mapNotNull { item ->
                        val photo = item as? Map<*, *> ?: return@mapNotNull null
                        val url = (photo["url"] ?: photo["photoUrl"])?.toString().orEmpty()
                        if (url.isBlank()) return@mapNotNull null
                        EditProfilePhoto(
                            id = (photo["id"] ?: photo["_id"] ?: photo["obraId"])?.toString().orEmpty(),
                            url = url,
                            isVideo = url.contains(".mp4", ignoreCase = true) ||
                                url.contains(".webm", ignoreCase = true),
                        )
                    }
                } catch (e: Exception) {
                    com.livego.app.ui.screens.AppShellBridge.addToast(
                        e.message ?: trRaw("Não foi possível carregar as fotos do perfil."),
                        ToastType.ERROR,
                    )
                }
            }

            EditProfileUiScreen(
                photos = photos,
                values = profileValues,
                country = editUser?.country ?: "br",
                isSaving = saving,
                onBack = { nav.popBackStack() },
                onFieldChange = { field, value ->
                    profileValues = profileValues + (field to value)
                },
                onAddPhoto = { photoPicker.launch("image/*") },
                onRemovePhoto = { photoId ->
                    scope.launch {
                        if (photoId.isBlank()) {
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                trRaw("Esta foto não possui um identificador válido."),
                                ToastType.ERROR,
                            )
                            return@launch
                        }
                        try {
                            val response = ApiClient.api.deletePhoto(editUserId, photoId)
                            check(response["success"] == true) {
                                response["error"]?.toString() ?: trRaw("Não foi possível remover a foto.")
                            }
                            photos = photos.filterNot { it.id == photoId }
                        } catch (e: Exception) {
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                e.message ?: trRaw("Não foi possível remover a foto."),
                                ToastType.ERROR,
                            )
                        }
                    }
                },
                onSave = {
                    if (!saving && editUserId.isNotBlank()) {
                        saving = true
                        scope.launch {
                            try {
                                val response = ApiClient.api.updateUser(
                                    editUserId,
                                    profileValues.filterKeys { it != "profession" } +
                                        mapOf("profession" to profileValues["profession"].orEmpty()),
                                )
                                check(response["success"] == true) {
                                    response["error"]?.toString() ?: trRaw("Não foi possível salvar o perfil.")
                                }
                                val rawUser = response["user"] ?: response["data"]
                                if (rawUser != null) {
                                    AuthStore.updateUser(
                                        Gson().fromJson(Gson().toJson(rawUser), User::class.java)
                                    )
                                } else {
                                    AuthStore.currentUser?.let { current ->
                                        AuthStore.updateUser(
                                            current.copy(
                                                name = profileValues["name"].orEmpty(),
                                                gender = profileValues["gender"].orEmpty(),
                                                bio = profileValues["bio"].orEmpty(),
                                            )
                                        )
                                    }
                                }
                                com.livego.app.ui.screens.AppShellBridge.addToast(
                                    trRaw("Perfil atualizado."),
                                    ToastType.SUCCESS,
                                )
                                nav.popBackStack()
                            } catch (e: Exception) {
                                com.livego.app.ui.screens.AppShellBridge.addToast(
                                    e.message ?: trRaw("Não foi possível salvar o perfil."),
                                    ToastType.ERROR,
                                )
                            } finally {
                                saving = false
                            }
                        }
                    }
                },
            )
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

        // â”€â”€ Onboarding (fluxo Google-style) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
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

        // â”€â”€ Perfil extra â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.FRAMES) {
            FrameScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
            )
        }
        composable(Routes.VIDEO_FEED) {
            ExploreScreen(
                onBack = { nav.popBackStack() },
                onOpenPhoto = { photo ->
                    com.livego.app.ui.screens.AppShellBridge.state.photoViewerData = PhotoViewerData(photo)
                },
                onViewProfile = { id -> nav.navigate(Routes.broadcaster(id)) },
                bottomBar = tabBar("video"),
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

        // â”€â”€ Settings sub-telas â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.APP_VERSION) { AppVersionScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.CONNECTED_ACCOUNTS) {
            val scope = rememberCoroutineScope()
            val currentUser by AuthStore.user.collectAsState()
            var accounts by remember { mutableStateOf(emptyList<ConnectedGoogleAccount>()) }
            var loading by remember { mutableStateOf(true) }

            fun logoutAndOpenLogin() {
                scope.launch {
                    try {
                        ApiClient.api.logout()
                    } catch (e: Exception) {
                        com.livego.app.ui.screens.AppShellBridge.addToast(
                            e.message ?: trRaw("Não foi possível encerrar a sessão no servidor."),
                            ToastType.ERROR,
                        )
                    } finally {
                        AuthStore.logout()
                        nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                }
            }

            LaunchedEffect(Unit) {
                try {
                    accounts = ApiClient.api.getGoogleConnected().map { account ->
                        ConnectedGoogleAccount(
                            id = account["id"]?.toString().orEmpty(),
                            email = account["email"]?.toString().orEmpty(),
                        )
                    }
                } catch (e: Exception) {
                    com.livego.app.ui.screens.AppShellBridge.addToast(
                        e.message ?: trRaw("Falha ao carregar contas conectadas."),
                        ToastType.ERROR,
                    )
                } finally {
                    loading = false
                }
            }

            ConnectedAccountsUiScreen(
                accounts = accounts,
                avatarUrl = currentUser?.let { it.avatarUrl.ifBlank { it.avatar } }.orEmpty(),
                isLoading = loading,
                onBack = { nav.popBackStack() },
                onDisconnect = { email ->
                    scope.launch {
                        try {
                            val response = ApiClient.api.disconnectGoogle(mapOf("email" to email))
                            check(response["success"] == true) {
                                response["error"]?.toString() ?: trRaw("Falha ao desconectar a conta.")
                            }
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                trRaw("Conta desconectada com sucesso."),
                                ToastType.SUCCESS,
                            )
                            logoutAndOpenLogin()
                        } catch (e: Exception) {
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                e.message ?: trRaw("Falha ao desconectar a conta."),
                                ToastType.ERROR,
                            )
                        }
                    }
                },
                onLogout = ::logoutAndOpenLogin,
            )
        }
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
        composable(Routes.NOTIFICATION_SETTINGS) {
            NotificationSettingsScreen(
                onBack = { nav.popBackStack() },
                onOpenPushSettings = { nav.navigate(Routes.PUSH_SETTINGS) },
            )
        }
        composable(Routes.PK_TIMER_SETTINGS) { PKBattleTimerSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PRIVACY_SETTINGS) {
            PrivacySettingsScreen(
                onBack = { nav.popBackStack() },
                onOpenWhoCanMessage = { nav.navigate(Routes.WHO_CAN_MESSAGE) },
                onOpenAvatarProtection = { nav.navigate(Routes.AVATAR_PROTECTION) },
            )
        }
        composable(Routes.PRIVATE_LIVE_SETTINGS) { PrivateLiveSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PUSH_SETTINGS) { PushSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.WHO_CAN_MESSAGE) { WhoCanMessageScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ZOOM_SETTINGS) { ZoomSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.VIDEO_QUALITY) { VideoQualitySettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.TRANSLATION_SETTINGS) { TranslationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.AGE_VERIFICATION_SETTINGS) { AgeVerificationSettingsScreen(onBack = { nav.popBackStack() }) }
        composable("language") { LanguageScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.BLOCK_LIST) {
            BlockListScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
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
            Routes.TOP_FANS_FOR_USER,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            TopFansScreen(
                onBack = { nav.popBackStack() },
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
                userId = backStackEntry.arguments?.getString("userId"),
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
                onOpenLive = ::openUserLive,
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
                onOpenLive = ::openUserLive,
            )
        }
        composable(
            Routes.VISITORS,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            com.livego.app.ui.screens.VisitorsScreen(
                onBack = { nav.popBackStack() },
                userId = backStackEntry.arguments?.getString("userId") ?: "",
                onOpenUser = { uid -> nav.navigate(Routes.broadcaster(uid)) },
            )
        }

        // â”€â”€ Loja / compras â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.SHOP) {
            ShopScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
            )
        }
        composable(Routes.MARKET) {
            MarketScreen(
                onBack = { nav.popBackStack() },
                onOpenWallet = { nav.navigate(Routes.wallet(trRaw("Diamante"))) },
            )
        }
        composable(
            Routes.WALLET,
            arguments = listOf(navArgument("tab") {
                type = NavType.StringType
                defaultValue = trRaw("Diamante")
            }),
        ) { backStackEntry ->
            WalletScreen(
                onBack = { nav.popBackStack() },
                initialTab = backStackEntry.arguments?.getString("tab") ?: trRaw("Diamante"),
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
                            check(response["success"] as? Boolean == true) {
                                response["error"]?.toString()?.takeIf(String::isNotBlank)
                                    ?: "Não foi possível salvar o método de saque."
                            }
                            val rawUser = response["user"]
                            if (rawUser != null) {
                                AuthStore.updateUser(
                                    Gson().fromJson(Gson().toJson(rawUser), User::class.java)
                                )
                            } else {
                                val returnedMethod = response["withdrawal_method"] as? Map<*, *>
                                val withdrawalMethod = returnedMethod?.entries?.associate {
                                    it.key.toString() to it.value
                                } ?: mapOf("method" to method, "details" to fields)
                                user?.let { current ->
                                    AuthStore.updateUser(current.copy(withdrawalMethod = withdrawalMethod))
                                }
                            }
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                trRaw("Método de saque salvo."),
                                ToastType.SUCCESS,
                            )
                            nav.popBackStack()
                        } catch (e: Exception) {
                            com.livego.app.ui.screens.AppShellBridge.addToast(
                                e.message?.takeIf(String::isNotBlank)
                                    ?: trRaw("Não foi possível salvar o método de saque."),
                                ToastType.ERROR,
                            )
                        } finally {
                            isSaving = false
                        }
                    }
                },
            )
        }

        // â”€â”€ VIP â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        composable(Routes.VIP_CENTER) {
            VipCenterScreen(onBack = { nav.popBackStack() })
        }
    }
}

