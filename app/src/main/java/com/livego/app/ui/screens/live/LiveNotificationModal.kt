package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon
import kotlinx.coroutines.delay

/** Réplica de components/live/LiveNotificationModal.tsx — banner "fulano está ao vivo" no topo. */
data class LiveNotificationData(
    val streamerId: String = "",
    val streamerName: String = "",
    val streamerAvatar: String = "",
)

@Composable
fun LiveNotificationModal(
    isOpen: Boolean,
    data: LiveNotificationData?,
    onClose: () -> Unit = {},
    onWatch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(isOpen) {
        if (isOpen) {
            visible = true
            delay(5000)
            visible = false
            onClose()
        }
    }
    if (!visible || data == null) return

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Row(
            modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
                .clickable { onWatch(); visible = false; onClose() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // avatar com anel gradiente + badge AO VIVO
            Box {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF9333EA), Color(0xFFEC4899)))).padding(2.dp)) {
                    Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF18181B)), contentAlignment = Alignment.Center) {
                        if (data.streamerAvatar.isNotEmpty()) {
                            AsyncImage(model = data.streamerAvatar, contentDescription = data.streamerName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(Color(0xFFEF4444)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("●", color = Color.White, fontSize = 8.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(data.streamerName, color = Color(0xFFF4F4F5), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(trRaw("entrou ao vivo"), color = Color(0xFF9CA3AF), fontSize = 12.sp, maxLines = 1)
            }
            CloseIcon(Modifier.size(20.dp).clickable { visible = false; onClose() }, tint = Color(0xFF6B7280))
        }
    }
}
