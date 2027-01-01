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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon

data class MessageNotificationData(
    val senderName: String = "",
    val senderAvatar: String = "",
    val text: String = "",
    val timestamp: String = "",
    val from: String = ""
)

// Réplica de components/MessageNotification.tsx — aviso de chat privado estilo WhatsApp.
@Composable
fun MessageNotification(
    message: MessageNotificationData,
    index: Int = 0,
    onClose: () -> Unit = {},
    onOpen: (MessageNotificationData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = (84 + index * 96).dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0F2027).copy(alpha = 0.95f))
                .border(1.dp, Color(0xFF34D399).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .clickable { onOpen(message) }
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box {
                    AsyncImage(
                        model = message.senderAvatar.ifEmpty { "https://ui-avatars.com/api/?name=${message.senderName}&background=a855f7&color=fff&size=96" },
                        contentDescription = message.senderName,
                        modifier = Modifier.size(44.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399))
                            .border(2.dp, Color(0xFF0F2027), CircleShape)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            message.senderName.ifEmpty { trRaw("Usuário") },
                            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        CloseIcon(modifier = Modifier.size(16.dp).clickable { onClose() }, tint = Color.White.copy(alpha = 0.5f))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        message.text.ifEmpty { trRaw("Enviou uma mensagem") },
                        color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 18.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            trRaw("Responder"), color = Color(0xFF6EE7B7), fontSize = 10.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF34D399).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFF34D399).copy(alpha = 0.3f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF34D399)))
                        Spacer(Modifier.width(4.dp))
                        Text(trRaw("Nova mensagem"), color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                }
            }
            // barra verde inferior
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF10B981))))
            )
        }
    }
}
