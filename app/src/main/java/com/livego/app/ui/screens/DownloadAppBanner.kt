package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.DownloadIcon

// Réplica de components/DownloadAppBanner.tsx — banner flutuante "Instale o App Nativo LiveGo".
@Composable
fun DownloadAppBanner(
    visible: Boolean = true,
    onDismiss: () -> Unit = {},
    onDownload: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!visible) return
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 80.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF241232), Color(0xFF1A1024), Color(0xFF131317))))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            // botão fechar
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-8).dp)
                    .size(28.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                CloseIcon(modifier = Modifier.size(16.dp), tint = Color.White)
            }
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF9333EA), Color(0xFFEC4899)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("L", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(trRaw("Instale o App Nativo LiveGo"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        trRaw("Tenha a melhor experiência no seu celular! Notificações em tempo real, transmissão com mais qualidade e muito mais."),
                        color = Color(0xFF9CA3AF), fontSize = 12.sp, lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF9333EA), Color(0xFFEC4899))))
                            .clickable { onDownload() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DownloadIcon(modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(trRaw("Baixar APK nativo"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
