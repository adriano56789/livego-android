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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/live/StreamTypeSelector.tsx — pills WebRTC/RTMP/SRT. */
@Composable
fun StreamTypeSelector(
    streamType: String = trRaw("WebRTC"),
    isInviteMode: Boolean = false,
    onStreamTypeChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (isInviteMode) return
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(trRaw("Tipo de transmissão"), color = Color(0xFFD1D5DB), fontSize = 14.sp)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("WebRTC", "RTMP", "SRT").forEach { type ->
                val selected = streamType == type
                Box(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(if (selected) Color(0xFF3B82F6) else Color(0xFF4B5563).copy(alpha = 0.5f))
                        .clickable { onStreamTypeChange(type) }
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(type, color = if (selected) Color.White else Color(0xFFD1D5DB), fontSize = 14.sp)
                }
            }
        }
    }
}
