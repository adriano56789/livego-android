package com.livego.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Density
import com.google.gson.Gson
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.TokenStore
import com.livego.app.hooks.GlobalNotifications
import com.livego.app.ui.components.ToastHost
import com.livego.app.ui.components.outsideTapToDismissKeyboard
import com.livego.app.ui.components.UpdateChecker
import com.livego.app.ui.nav.LiveGoNavHost
import com.livego.app.ui.theme.LiveGoTheme
import com.livego.app.ui.screens.AppShell
import com.livego.app.ui.screens.AppShellBridge
import com.livego.app.ui.screens.PKInviteModalContent
import com.livego.app.ui.screens.live.InAppNotificationBanner

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // SEM edge-to-edge: o conteúdo respeita as barras de status e
        // navegação do sistema — nada fica por baixo delas.
        AuthStore.restore(this)

        // Permissões NÃO são pedidas na abertura: câmera/microfone são
        // solicitadas sob demanda nas telas que precisam (GoLive,
        // StreamRoom) e notificações quando o usuário ativar alertas.
        // Pedir tudo no cold start travava a UI do sistema (ANR).

        setContent {
            LiveGoTheme {
                val configuration = LocalConfiguration.current
                val baseDensity = LocalDensity.current
                // Layout responsivo: normaliza a largura/altura em dp para a
                // mesma referência (360x720) em qualquer aparelho. Ícones,
                // balões, fontes e espaçamentos escalam juntos.
                val responsiveDensity = remember(
                    configuration.screenWidthDp,
                    configuration.screenHeightDp,
                    baseDensity.density,
                    baseDensity.fontScale,
                ) {
                    val width = configuration.screenWidthDp.coerceAtLeast(1)
                    val height = configuration.screenHeightDp.coerceAtLeast(1)
                    val scale = minOf(width / 360f, height / 720f).coerceIn(0.80f, 1.35f)
                    Density(baseDensity.density * scale, baseDensity.fontScale)
                }
                CompositionLocalProvider(LocalDensity provides responsiveDensity) {
                val me by AuthStore.user.collectAsState()

                // A sessão restaurada pode conter apenas o usuário em cache.
                // Sincronize-o com a VPS antes que telas dependentes do ID
                // (como /messages) iniciem suas chamadas reais.
                LaunchedEffect(Unit) {
                    if (!TokenStore.token.isNullOrBlank()) {
                        runCatching {
                            val response = ApiClient.api.getMe()
                            val rawUser = response["user"] ?: response["data"] ?: response
                            val user = Gson().fromJson(Gson().toJson(rawUser), com.livego.app.data.User::class.java)
                            if (!user.id.isNullOrBlank()) {
                                AuthStore.updateUser(user)
                            }
                        }.onFailure {
                            // Token inválido: força novo login.
                            AuthStore.logout()
                        }
                    }
                }



                // Touch anywhere outside a text field clears focus and closes
                // the keyboard. Applied to the root container so it covers every
                // screen in the main window; dialogs/bottom sheets apply the
                // same modifier inside their own window content.
                val rootModifier = Modifier
                    .fillMaxSize()
                    .outsideTapToDismissKeyboard()
                val keyboardController = LocalSoftwareKeyboardController.current
                val scope = rememberCoroutineScope()

                // AppShellBridge — contexto global do App.tsx
                AppShellBridge.appContext = applicationContext
                AppShellBridge.registerSocketListeners(scope)

                // useGlobalNotifications do web — banners socket globais
                LaunchedEffect(me?.id) {
                    val uid = me?.id ?: ""
                    if (uid.isEmpty()) return@LaunchedEffect
                    val gn = GlobalNotifications(
                        scope = scope,
                        enabled = true,
                        userId = uid,
                        streamerLiveEnabled = { true },
                        skipInvitesWhenInStream = { AppShellBridge.state.activeStream != null },
                        onNotification = { n -> AppShellBridge.showNotification(n) },
                    )
                    gn.start()
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) { Box(rootModifier) {
                    // AppShell — shell global do App.tsx: overlays +
                    // modais + banners por cima do NavHost.
                        AppShell(
                            state = AppShellBridge.state,
                            isLoadingCurrentUser = false,
                            hasCurrentUser = true, // auth routing é do NavHost
                            content = { LiveGoNavHost() },
                            pkInviteModal = { invite ->
                                PKInviteModalContent(
                                    invite = invite as? org.json.JSONObject,
                                    onAccept = { AppShellBridge.acceptPKInvite(it) },
                                    onReject = { AppShellBridge.rejectPKInvite(it) },
                                    isAccepting = AppShellBridge.pkInviteAction == "accepting",
                                    isRejecting = AppShellBridge.pkInviteAction == "rejecting",
                                )
                            },
                            toastStack = {
                                // Web App.tsx: toast some sozinho em 3s
                                // (setTimeout 3000). Aqui NADA removia o
                                // toast — ficava preso até outro chegar.
                                AppShellBridge.toasts.lastOrNull()?.let { t ->
                                    LaunchedEffect(t) {
                                        kotlinx.coroutines.delay(3_000)
                                        AppShellBridge.dismissToast(t)
                                    }
                                    ToastHost(
                                        toast = t,
                                        modifier = Modifier.clickable {
                                            AppShellBridge.dismissToast(t)
                                        },
                                    )
                                }
                            },
                            inAppNotificationBanner = {
                                InAppNotificationBanner(
                                    notifications = AppShellBridge.notifications,
                                    onDismiss = { AppShellBridge.dismissNotification(it) },
                                    onAction = { n -> AppShellBridge.onNotificationAction(scope, n) },
                                    onSecondaryAction = { n -> AppShellBridge.onNotificationSecondary(scope, n) },
                                )
                            },
                            updateAvailableModal = { UpdateChecker() },
                        )
                    }
                }
                }
            }
        }
    }
}
