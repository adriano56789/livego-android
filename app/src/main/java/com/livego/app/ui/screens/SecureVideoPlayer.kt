package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/SecureVideoPlayer.tsx — player com badges de status/conexão.
// O <video> vira uma superfície preta; os overlays são fiéis ao web.
@Composable
fun SecureVideoPlayer(
    streamUrl: String = "",
    isLoading: Boolean = false,
    error: String = "",
    connectionStatus: String = "disconnected", // disconnected|connecting|connected|error
    protocol: String = "",
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black)) {
        // video surface
        Box(Modifier.fillMaxSize().background(Color.Black))

        if (isLoading) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(48.dp), strokeWidth = 3.dp)
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Conectando ao stream..."), color = Color.White, fontSize = 14.sp)
            }
        }

        if (error.isNotEmpty()) {
            Column(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.75f)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(trRaw("⚠️ Erro de conexão"), color = Color(0xFFEF4444), fontSize = 20.sp)
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF3B82F6))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(trRaw("Tentar novamente"), color = Color.White, fontSize = 13.sp)
                }
            }
        }

        // badge status (top-left)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Column {
                Text(
                    connectionStatus.uppercase(),
                    color = when (connectionStatus) {
                        "connected" -> Color(0xFF4ADE80)
                        "connecting" -> Color(0xFFFBBF24)
                        "error" -> Color(0xFFEF4444)
                        else -> Color(0xFF9CA3AF)
                    },
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                if (protocol.isNotEmpty()) {
                    Text(protocol, color = Color(0xFFD1D5DB), fontSize = 10.sp)
                }
            }
        }

        // badge protocolo (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(trRaw("PROTOCOLO"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(if (protocol.isNotEmpty()) protocol else "-", color = Color(0xFFD1D5DB), fontSize = 10.sp)
            }
        }

        // badge segurança (bottom-left)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF22C55E).copy(alpha = 0.75f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(trRaw("🔒 Stream seguro"), color = Color.White, fontSize = 10.sp)
        }
    }
}
