package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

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
import com.livego.app.ui.screens.icons.UserIcon

/** Réplica de components/live/BroadcasterProfileModal.tsx — só design. */
@Composable
fun BroadcasterProfileModal(
    name: String = "",
    avatarUrl: String = "",
    level: Int = 0,
    isSelf: Boolean = false,
    onClose: () -> Unit = {},
    onStartChat: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.9f)).padding(16.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(80.dp).clip(CircleShape)) {
                if (avatarUrl.isNotEmpty()) {
                    AsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Box(Modifier.fillMaxSize().background(Color(0xFF2C2C2E)), contentAlignment = Alignment.Center) {
                        UserIcon(Modifier.size(36.dp), tint = Color(0xFF71717A))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(trRaw("Nível $level"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF4B5563)).clickable { }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(trRaw("Seguir"), color = Color.White, fontSize = 14.sp)
                }
                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF2563EB)).clickable { onStartChat() }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(trRaw("Chat"), color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}
