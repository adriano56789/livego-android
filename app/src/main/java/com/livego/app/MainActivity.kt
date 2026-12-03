package com.livego.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    LiveGoNavHost()
                    UpdateChecker()
                }
            }
        }
    }
}
