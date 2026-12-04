package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/live/CaptionChatMessage.tsx — legenda de voz flutuante no chat. */
private val LANG_FLAGS = mapOf(
    "pt" to "🇧🇷", "en" to "🇺🇸", "es" to "🇪🇸", "fr" to "🇫🇷", "de" to "🇩🇪",
    "it" to "🇮🇹", "ja" to "🇯🇵", "ar" to "🇸🇦", "id" to "🇮🇩", "fil" to "🇵🇭", "tl" to "🇵🇭",
)

@Composable
fun CaptionChatMessage(
    user: String = "",
    message: String = "",
    lang: String = "",
    interim: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = 300.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF164E63).copy(alpha = 0.6f), Color(0xFF3B0764).copy(alpha = 0.6f))))
            .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(LANG_FLAGS[lang] ?: "🎙️", fontSize = 10.sp)
        Spacer(Modifier.width(4.dp))
        Text("$user:", color = Color(0xFF67E8F9), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(
            message,
            color = Color(0xFFEFF6FF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}
