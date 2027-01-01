package com.livego.app.ui.screens.chatkeyboard

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/chat-keyboard/EmojiPickerMini.tsx */

private data class EmojiCategory(val name: String, val emojis: List<String>)

private val EMOJI_CATEGORIES get() = listOf(
    EmojiCategory(trRaw("AO VIVO"), listOf("❤️", "🔥", "👏", "👑", "🎉", "😍", "✨", "🚀", "💯", "🤩", "💎", "🌹")),
    EmojiCategory(trRaw("EXPRESSÕES"), listOf("😂", "🤣", "😎", "😜", "🤔", "😳", "🥰", "🥳", "😭", "🤯", "🤫", "😴")),
    EmojiCategory("GESTOS", listOf("👍", "👎", "✌️", "🤞", "🙏", "💪", "👋", "👀", "🤙", "🙌", "🤝", "👊")),
)

@Composable
fun EmojiPickerMini(
    onSelectEmoji: (String) -> Unit = {},
    height: Dp = 280.dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Color(0xFF1E1F22))
            .padding(12.dp)
    ) {
        // header com sparkles
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("✦", color = Color(0xFFFBBF24), fontSize = 14.sp)
            Text(trRaw("Emojis"), color = Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
            EMOJI_CATEGORIES.forEach { cat ->
                Text(
                    cat.name,
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(cat.emojis) { emoji ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectEmoji(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(trRaw("Toque em um emoji para adicionar"), color = Color(0xFF6B7280), fontSize = 11.sp)
        }
    }
}
