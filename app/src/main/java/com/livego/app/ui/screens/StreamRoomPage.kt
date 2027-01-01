package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/StreamRoomPage.tsx — wrapper da sala: loading, erro e delega p/ StreamRoom.
@Composable
fun StreamRoomPage(
    streamId: String = "",
    loading: Boolean = false,
    error: String? = null,
    streamer: WebStreamer? = null,
    isAuthenticated: Boolean = false,
    onBackHome: () -> Unit = {},
    onEndStream: () -> Unit = {},
    onLeaveStream: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color(0xFF111827))) {
        when {
            loading -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(48.dp), strokeWidth = 4.dp)
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Carregando sala..."), color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center)
            }
            error != null -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("❌ $error", color = Color(0xFFEF4444), fontSize = 20.sp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFF9333EA), RoundedCornerShape(8.dp))
                        .clickable { onBackHome() }
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(trRaw("Voltar ao início"), color = Color.White, fontSize = 16.sp)
                }
            }
            streamer == null -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(trRaw("Stream não encontrada"), color = Color(0xFF9CA3AF), fontSize = 20.sp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFF9333EA), RoundedCornerShape(8.dp))
                        .clickable { onBackHome() }
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(trRaw("Voltar ao início"), color = Color.White, fontSize = 16.sp)
                }
            }
            !isAuthenticated -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(trRaw("Não autenticado"), color = Color(0xFFEAB308), fontSize = 20.sp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFF9333EA), RoundedCornerShape(8.dp))
                        .clickable { onBackHome() }
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(trRaw("Voltar ao início"), color = Color.White, fontSize = 16.sp)
                }
            }
            else -> StreamRoom(
                streamer = streamer,
                onEndStream = onEndStream,
                onLeaveStream = onLeaveStream,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
