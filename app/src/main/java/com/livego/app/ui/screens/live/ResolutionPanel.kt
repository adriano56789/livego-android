package com.livego.app.ui.screens.live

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.CloseIcon

/** Réplica de components/live/ResolutionPanel.tsx — bottom sheet de qualidade. */
@Composable
fun ResolutionPanel(
    isOpen: Boolean,
    currentResolution: String = "",
    onClose: () -> Unit = {},
    onSelectResolution: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!isOpen) return
    val options = listOf("1080p", "720p", "480p", "360p")

    Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable { onClose() }, contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.95f))
                .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp))
                .padding(horizontal = 24.dp).padding(top = 24.dp, bottom = 32.dp)
                .clickable(enabled = false) {}
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(trRaw("Qualidade"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseIcon(Modifier.size(20.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Escolha a resolução do vídeo da transmissão."), color = Color(0xFF9CA3AF), fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            options.forEach { res ->
                val selected = currentResolution == res || (res == "480p" && currentResolution.isEmpty())
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color(0xFFBD00FF) else Color.Transparent)
                        .clickable { onSelectResolution(res); onClose() }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(res, color = if (selected) Color.White else Color(0xFFE5E7EB), fontSize = 16.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.weight(1f))
                    if (selected) CheckIcon(Modifier.size(18.dp), tint = Color.White)
                }
            }
        }
    }
}
