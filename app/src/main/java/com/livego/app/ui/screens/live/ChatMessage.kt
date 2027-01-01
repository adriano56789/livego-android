package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.screens.icons.PlusIcon
import com.livego.app.ui.screens.icons.SettingsIcon

private val CHAT_FRAME_COLORS = mapOf(
    "FrameBlueCrystal" to Color(0xFFFFD700), "FrameRoseGarden" to Color(0xFFEC4899),
    "FrameCopperPearls" to Color(0xFFB45309), "FrameOrnateMagenta" to Color(0xFFA855F7),
    "FrameNeonFeathers" to Color(0xFFF59E0B), "FrameBaroqueElegance" to Color(0xFFFFD700),
    "FrameMysticalWings" to Color(0xFF8B5CF6), "FrameCosmicFire" to Color(0xFFEF4444),
    "FrameCelestialCrown" to Color(0xFFFBBF24), "Frame20275" to Color(0xFFA855F7),
)

/** Réplica de components/live/ChatMessage.tsx — balão de chat + variantes de sistema. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ChatMessage(
    name: String = "",
    message: String = "",
    avatarUrl: String = "",
    level: Int = 1,
    gender: String = "",
    age: Int = 0,
    activeFrameId: String = "",
    isSystemMessage: Boolean = false,
    isModerator: Boolean = false,
    isFollowed: Boolean = false,
    onAvatarClick: () -> Unit = {},
    onFollow: (() -> Unit)? = null,
    onModerationClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var showTranslated by remember { mutableStateOf(false) }
    var translatedText by remember { mutableStateOf<String?>(null) }
    var translating by remember { mutableStateOf(false) }
    val rawMessage = limitChatText(message)
    val canTranslate = !isSystemMessage && rawMessage.isNotBlank()
    val displayedMessage = limitChatText(if (showTranslated && translatedText != null) translatedText ?: rawMessage else rawMessage)

    // variantes de sistema
    if (isSystemMessage) {
        val isRoulette = message.contains("girou a roleta")
        val isPurple = message.contains("enviou") || message.contains("moedas") || message.contains("moeda") || message.contains("presente") || message.contains("Sent a") || message.contains("Enviou")
        return when {
            isRoulette -> Box(
                modifier.fillMaxWidth().padding(vertical = 2.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    message,
                    color = Color(0xFFFEF3C7), fontSize = 9.5.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.widthIn(max = 280.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.3f))
                        .border(2.dp, Color(0xFFFBBF24).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .clickable { onAvatarClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            isPurple -> SystemBubble(message, purple = true, onClick = onAvatarClick, modifier = modifier)
            else -> SystemBubble(message, purple = false, onClick = onAvatarClick, modifier = modifier)
        }
    }

    val frameColor = CHAT_FRAME_COLORS[activeFrameId]

    Column(
        modifier = modifier
            .widthIn(max = 260.dp)
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onAvatarClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // avatar 16dp + frame
            if (avatarUrl.isNotEmpty() || activeFrameId.isNotBlank()) {
                Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(16.dp)) {
                        if (frameColor != null) {
                            Box(Modifier.fillMaxSize().clip(CircleShape).background(Brush.radialGradient(listOf(frameColor, Color.Transparent))))
                        }
                        Box(Modifier.padding(1.dp).fillMaxSize().clip(CircleShape).background(Color.Black.copy(alpha = 0.3f))) {
                            if (avatarUrl.isNotEmpty()) {
                                AsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                        }
                    }
                    if (activeFrameId.isNotBlank()) {
                        AvatarFrameArt(activeFrameId, Modifier.fillMaxSize(), size = null)
                    }
                }
            }
            // botão traduzir
            if (canTranslate) {
                val active = showTranslated && translatedText != null
                Box(
                    Modifier.size(18.dp).clip(CircleShape)
                        .background(Color(0xFFA855F7).copy(alpha = if (active) 0.4f else 0.25f))
                        .border(2.dp, Color(0xFFA855F7).copy(alpha = if (active) 1f else 0.6f), CircleShape)
                        .clickable {
                            if (showTranslated) showTranslated = false
                            else if (translatedText != null) showTranslated = true
                            else { translating = true; translatedText = "[traduzido]"; translating = false; showTranslated = true }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (translating) "…" else "A", color = Color(0xFFE9D5FF), fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
            // nome dourado clicável p/ moderação
            Text(
                "${limitChatText(name)}:", color = Color(0xFFF59E0B), fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
                modifier = if (onModerationClick != null) Modifier.clickable { onModerationClick() } else Modifier
            )
            if (isModerator) {
                Text(
                    trRaw("Adm"), color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF9333EA))))
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                )
            }
            // nível
            Text(
                trRaw("Lvl. ${level}"), color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF64748B)).padding(horizontal = 6.dp, vertical = 2.dp)
            )
            // gênero+idade
            AgeBadge(gender = gender, age = if (age > 0) age else 18)
            // engrenagem de moderação
            if (onModerationClick != null) {
                SettingsIcon(Modifier.size(12.dp).clickable { onModerationClick() }, tint = Color.White.copy(alpha = 0.4f))
            } else if (onFollow != null && !isFollowed) {
                Box(
                    Modifier.size(12.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFBD00FF), Color(0xFFECB2FF))))
                        .clickable { onFollow() },
                    contentAlignment = Alignment.Center
                ) { PlusIcon(Modifier.size(7.dp), tint = Color.White) }
            }
        }
        // Texto da mensagem abaixo do cabeçalho, com quebra normal dentro do balão.
        Text(
            displayedMessage, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            softWrap = true,
            fontStyle = if (showTranslated) FontStyle.Italic else FontStyle.Normal,
        )
    }
}

@Composable
private fun SystemBubble(message: String, purple: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = if (purple) Color(0xFFC084FC) else Color(0xFFFBBF24)
    val border = if (purple) Color(0xFF9333EA).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f)
    val bg = if (purple) Color(0xFF3B0764).copy(alpha = 0.4f) else Color(0xFF451A03).copy(alpha = 0.4f)
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            Modifier.widthIn(max = 260.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .clickable { onClick() }
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(trRaw("Sistema:"), color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(4.dp))
            Text(message, color = if (purple) Color(0xFFF3E8FF) else Color(0xFFFEF3C7), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}
