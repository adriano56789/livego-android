package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

data class AdminGift(
    val id: String = "",
    val name: String = "",
    val icon: String = "",
    val category: String = "",
    val animationUrl: String = "",
)

/** Réplica de components/live/GiftAdminPanel.kt — painel admin de URLs de animação de presentes. */
@Composable
fun GiftAdminPanel(
    gifts: List<AdminGift> = emptyList(),
    isLoading: Boolean = false,
    onClose: () -> Unit = {},
    onSaveAnimationUrl: (AdminGift, String) -> Unit = { _, _ -> },
    onRemoveAnimation: (AdminGift) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var editUrls by remember { mutableStateOf(mapOf<String, String>()) }
    var savingId by remember { mutableStateOf<String?>(null) }

    Column(modifier.fillMaxSize().background(Color.Black)) {
        // header
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            BackIcon(Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            Spacer(Modifier.width(16.dp))
            Text(trRaw("Admin de Presentes"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
        // lista
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF9333EA).copy(alpha = 0.3f)))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(gifts) { gift ->
                    val key = gift.id.ifEmpty { gift.name }
                    val isEditing = editingId == key
                    val isSaving = savingId == key
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1C1C1E).copy(alpha = 0.9f)).padding(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(gift.icon.ifEmpty { "🎁" }, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(gift.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(gift.category, color = Color(0xFF9CA3AF), fontSize = 12.sp)
                            }
                            if (!isEditing) {
                                Text(trRaw("Editar"), color = Color(0xFF60A5FA), fontSize = 14.sp, modifier = Modifier.clickable { editingId = key; editUrls = editUrls + (key to gift.animationUrl) })
                            }
                        }
                        if (isEditing) {
                            Spacer(Modifier.height(8.dp))
                            Text(trRaw("URL da animação"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            TextField(
                                value = editUrls[key] ?: "",
                                onValueChange = { editUrls = editUrls + (key to it) },
                                placeholder = { Text("https://exemplo.com/animacoes/presente.webm", color = Color(0xFF6B7280), fontSize = 12.sp) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Black, unfocusedContainerColor = Color.Black,
                                    focusedIndicatorColor = Color(0xFF3B82F6), unfocusedIndicatorColor = Color(0xFF374151),
                                    cursorColor = Color.White, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (gift.animationUrl.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.size(128.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(if (isSaving) Color(0xFF2563EB).copy(alpha = 0.5f) else Color(0xFF2563EB)).clickable(enabled = !isSaving) {
                                    savingId = key; onSaveAnimationUrl(gift, editUrls[key] ?: ""); savingId = null; editingId = null
                                }.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                    Text(if (isSaving) trRaw("Salvando...") else trRaw("Salvar"), color = Color.White, fontSize = 14.sp)
                                }
                                if (gift.animationUrl.isNotEmpty()) {
                                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFDC2626)).clickable { onRemoveAnimation(gift) }.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                        Text(trRaw("Remover"), color = Color.White, fontSize = 14.sp)
                                    }
                                }
                                Text(trRaw("Cancelar"), color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).clickable { editingId = null })
                            }
                        } else if (gift.animationUrl.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(trRaw("✓ Animação configurada"), color = Color(0xFF4ADE80), fontSize = 12.sp)
                                Spacer(Modifier.width(12.dp))
                                Text(trRaw("Remover"), color = Color(0xFFF87171), fontSize = 12.sp, modifier = Modifier.clickable { onRemoveAnimation(gift) })
                            }
                        } else {
                            Spacer(Modifier.height(4.dp))
                            Text(trRaw("Sem animação configurada"), color = Color(0xFF4B5563), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
