package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.UserIcon

/** Réplica de components/live/LiveHeader.tsx — header flutuante da live (glass pills). */
@Composable
fun LiveHeader(
    userName: String = "",
    userAvatar: String = "",
    secondaryText: String = "",
    onlineCount: Int = 0,
    onClose: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onOnlineUsersClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // pill do perfil
        Row(
            Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                .clickable { onProfileClick() }.padding(start = 4.dp, top = 4.dp, bottom = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF374151))) {
                if (userAvatar.isNotEmpty()) {
                    AsyncImage(model = userAvatar, contentDescription = userName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(userName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (secondaryText.isNotEmpty()) Text(secondaryText, color = Color(0xFFD1D5DB), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        // pill viewers
        Row(
            Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                .clickable { onOnlineUsersClick() }.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserIcon(Modifier.size(16.dp), tint = Color.White)
            Spacer(Modifier.width(4.dp))
            Text("$onlineCount", color = Color.White, fontSize = 14.sp)
        }
        Spacer(Modifier.weight(1f))
        // botão fechar
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            CloseIcon(Modifier.size(20.dp), tint = Color.White)
        }
    }
}
