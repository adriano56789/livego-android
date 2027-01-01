package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.MicrophoneIcon
import com.livego.app.ui.screens.icons.MicrophoneOffIcon

// Réplica de components/VideoCallPiP.tsx — janela PiP 140x210 arrastável de videochamada.
@Composable
fun VideoCallPiP(
    isOpen: Boolean,
    remoteName: String = "",
    remoteAvatar: String = "",
    isMicMuted: Boolean = false,
    isCameraOff: Boolean = false,
    onClose: () -> Unit = {},
    onToggleMic: () -> Unit = {},
    onToggleCamera: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    // posição inicial (12, 100) como o web
    Box(modifier = modifier.fillMaxSize().padding(start = 12.dp, top = 100.dp)) {
        Box(
            modifier = Modifier
                .size(width = 140.dp, height = 210.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            // vídeo remoto
            Box(Modifier.fillMaxSize().background(Color(0xFF1F2937)))
            // vídeo local (self-view)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .background(Color(0xFF374151))
            )
            // controles
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.6f)).padding(6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    if (isMicMuted) MicrophoneOffIcon(modifier = Modifier.size(14.dp), tint = Color.White)
                    else MicrophoneIcon(modifier = Modifier.size(14.dp), tint = Color.White)
                }
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    Text("📷", fontSize = 12.sp)
                }
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFEF4444)), contentAlignment = Alignment.Center) {
                    Text("📞", fontSize = 12.sp)
                }
            }
        }
        // nome do remoto
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 4.dp, bottom = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(model = remoteAvatar, contentDescription = remoteName,
                modifier = Modifier.size(16.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            Spacer(Modifier.width(6.dp))
            Text(remoteName.ifEmpty { trRaw("Chamada") }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
