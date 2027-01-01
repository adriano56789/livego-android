package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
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
import com.livego.app.ui.screens.icons.CloseIcon

data class LiveCategory(val key: String = "", val label: String = "")

/** Réplica de components/live/CategoryModal.tsx — bottom sheet de categorias. */
@Composable
fun CategoryModal(
    categories: List<LiveCategory> = emptyList(),
    selectedCategoryKey: String = "",
    onClose: () -> Unit = {},
    onSelectCategory: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color(0xFF1C1C1E).copy(alpha = 0.95f)).padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(trRaw("Selecionar categoria"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            CloseIcon(Modifier.size(20.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
        }
        Spacer(Modifier.height(16.dp))
        categories.forEach { cat ->
            val selected = cat.key == selectedCategoryKey
            Box(
                Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) Color(0xFF9333EA) else Color.Transparent)
                    .clickable { onSelectCategory(cat.key) }
                    .padding(12.dp)
            ) {
                Text(cat.label, color = if (selected) Color.White else Color(0xFFD1D5DB), fontSize = 15.sp)
            }
        }
    }
}
