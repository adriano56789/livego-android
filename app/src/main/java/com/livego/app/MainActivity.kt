package com.livego.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.UpdateChecker
import com.livego.app.ui.nav.LiveGoNavHost
import com.livego.app.ui.theme.LiveGoTheme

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
                val me by AuthStore.user.collectAsState()

                // "Bloquear prints e gravação de tela" (screenSecurityEnabled):
                // quando ativo, a janela fica FLAG_SECURE — screenshots e
                // gravações saem pretas, igual ao comportamento do app web.
                LaunchedEffect(me?.screenSecurityEnabled == true) {
                    if (me?.screenSecurityEnabled == true) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                val focusManager = LocalFocusManager.current
                val keyboardController = LocalSoftwareKeyboardController.current

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    // Tocar fora de um campo de texto fecha o teclado.
                    // Filhos que consomem o toque (botões, campos) não
                    // disparam este detector — só áreas vazias.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            },
                    ) {
                        LiveGoNavHost()
                        UpdateChecker()
                    }
                }
            }
        }
    }
}
