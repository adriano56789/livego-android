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

/** Réplica de components/live/CategorySelector.tsx — pills de categoria + região. */
val LIVE_CATEGORIES get() = listOf(
    "popular" to trRaw("Populares"), "followed" to trRaw("Seguindo"), "nearby" to trRaw("Próximos"),
    "pk" to "PK", "new" to trRaw("Novos"), "voice_chat" to trRaw("Chat de voz"),
    "dance" to trRaw("Dança"), "private" to trRaw("Privadas"),
)

private val REGION_NAMES get() = mapOf(
    "br" to trRaw("Brasil"), "us" to "EUA", "pt" to trRaw("Portugal"), "es" to trRaw("Espanha"),
    "mx" to trRaw("México"), "it" to trRaw("Itália"), "fr" to trRaw("França"), "de" to trRaw("Alemanha"),
    "gb" to trRaw("Reino Unido"), "ca" to trRaw("Canadá"),
)

@Composable
fun CategorySelector(
    selectedCategoryLabel: String = trRaw("Populares"),
    selectedRegion: String = "",
    isInviteMode: Boolean = false,
    onCategoryClick: () -> Unit = {},
    onRegionSelectClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (isInviteMode) return
    val regionName = REGION_NAMES[selectedRegion.lowercase()] ?: trRaw("Global")

    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .background(Color(0xFF2A2A2E).copy(alpha = 0.8f))
                .clickable { onCategoryClick() }
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(selectedCategoryLabel, color = Color(0xFFE2E2E2), fontSize = 13.sp)
        }
        Row(
            Modifier.clip(RoundedCornerShape(50))
                .background(Color(0xFF2A2A2E).copy(alpha = 0.8f))
                .clickable { onRegionSelectClick() }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (selectedRegion.isEmpty()) "🌍" else "🏳️", fontSize = 14.sp)
            Spacer(Modifier.width(6.dp))
            Text(regionName, color = Color(0xFFE2E2E2), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(4.dp))
            Text("▾", color = Color(0xFFE2E2E2).copy(alpha = 0.8f), fontSize = 10.sp)
        }
    }
}
