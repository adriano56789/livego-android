package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon
import kotlinx.coroutines.delay

data class FloatingNotifSender(val id: String = "", val name: String = "", val avatarUrl: String = "")
data class FloatingNotificationData(
    val id: String = "",
    val sender: FloatingNotifSender = FloatingNotifSender(),
    val text: String = "",
    val timestamp: Long = 0L
)

// Réplica de components/FloatingChatNotification.tsx — banner flutuante estilo TikTok (embaixo).
@Composable
fun FloatingChatNotification(
    notifications: List<FloatingNotificationData> = emptyList(),
    onDismiss: (String) -> Unit = {},
    onOpen: (FloatingNotificationData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val visible = notifications.takeLast(3)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        visible.forEach { notif ->
            FloatingNotifBanner(notif, onDismiss, onOpen)
        }
    }
}

@Composable
private fun FloatingNotifBanner(
    notification: FloatingNotificationData,
    onDismiss: (String) -> Unit,
    onOpen: (FloatingNotificationData) -> Unit
) {
    // Aviso rápido: some sozinho depois de alguns segundos (nunca fica preso).
    LaunchedEffect(notification.id) {
        delay(5_000)
        onDismiss(notification.id)
    }
    val senderName = notification.sender.name.ifEmpty { trRaw("Usuário") }
    val preview = notification.text.take(60)
    Column(modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).clickable { onOpen(notification) }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF121218).copy(alpha = 0.97f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = notification.sender.avatarUrl.ifEmpty { "https://picsum.photos/seed/${notification.sender.id.ifEmpty { "default" }}/200/200.jpg" },
                    contentDescription = senderName,
                    modifier = Modifier.size(40.dp).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50))
                        .border(2.dp, Color(0xFF121218), CircleShape)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(senderName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(preview, color = Color.White.copy(alpha = 0.6f), fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onDismiss(notification.id) },
                contentAlignment = Alignment.Center
            ) {
                CloseIcon(modifier = Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.4f))
            }
        }
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .width(40.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .align(Alignment.CenterHorizontally)
        )
    }
}
