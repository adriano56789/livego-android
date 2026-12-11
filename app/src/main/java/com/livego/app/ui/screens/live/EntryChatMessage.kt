package com.livego.app.ui.screens.live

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.PlusIcon

/** Réplica fiel de components/live/EntryChatMessage.tsx — balão "X entrou na sala". */
private val FRAME_COLORS = mapOf(
    "FrameBlueCrystal" to Color(0xFFFFD700), "FrameRoseGarden" to Color(0xFFEC4899),
    "FrameCopperPearls" to Color(0xFFB45309), "FrameOrnateMagenta" to Color(0xFFA855F7),
    "FrameNeonFeathers" to Color(0xFFF59E0B), "FrameBaroqueElegance" to Color(0xFFFFD700),
    "FrameMysticalWings" to Color(0xFF8B5CF6), "FrameCosmicFire" to Color(0xFFEF4444),
    "FrameCelestialCrown" to Color(0xFFFBBF24), "Frame20275" to Color(0xFFA855F7),
)

/** Bolhas compradas (web: src/data/bubblesData.ts → CHAT_BUBBLE_THEMES). */
private data class BubbleTheme(
    val bg: List<Color>,
    val border: Color,
    val accent: Color,
    val text: Color,
)

private val BUBBLE_THEMES = mapOf(
    "fenix-de-fogo" to BubbleTheme(
        listOf(Color(0xF51C0A0E), Color(0xF0370C12), Color(0xF523080C)),
        Color(0xD9F59E0B), Color(0xFFF97316), Color(0xFFFFEDD5),
    ),
    "festa-morada" to BubbleTheme(
        listOf(Color(0xF5140A2A), Color(0xF02A0E4C), Color(0xF5120826)),
        Color(0xD9C084FC), Color(0xFFA855F7), Color(0xFFF5F3FF),
    ),
    "dragao" to BubbleTheme(
        listOf(Color(0xF5082018), Color(0xF00E3426), Color(0xF0061A12)),
        Color(0xD9EAB308), Color(0xFF10B981), Color(0xFFECFDF5),
    ),
    "feliz-2026" to BubbleTheme(
        listOf(Color(0xF50A193C), Color(0xF012306E), Color(0xF5081432)),
        Color(0xE660A5FA), Color(0xFF3B82F6), Color(0xFFEFF6FF),
    ),
    "carnaval-aquarela" to BubbleTheme(
        listOf(Color(0xF5201018), Color(0xF03A1828), Color(0xF51C0C14)),
        Color(0xD9F472B6), Color(0xFFEC4899), Color(0xFFFFF1F2),
    ),
    "coroa-de-joias" to BubbleTheme(
        listOf(Color(0xF5160A26), Color(0xF02D0F44), Color(0xF5120620)),
        Color(0xD9FACC15), Color(0xFFEAB308), Color(0xFFFEFCE8),
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryChatMessage(
    name: String = "",
    avatarUrl: String = "",
    level: Int = 1,
    gender: String = "",
    age: Int = 0,
    activeFrameId: String = "",
    isSelf: Boolean = false,
    isBroadcaster: Boolean = false,
    isModerator: Boolean = false,
    isFollowed: Boolean = false,
    entryText: String = "entrou na sala",
    activeBubbleId: String = "",
    onClick: () -> Unit = {},
    onFollow: () -> Unit = {},
    onModerationClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var showTranslated by remember { mutableStateOf(false) }
    var translatedText by remember { mutableStateOf<String?>(null) }
    var translating by remember { mutableStateOf(false) }
    val displayedText = if (showTranslated && translatedText != null) translatedText!! else entryText
    val showFollowButton = !isSelf && !isBroadcaster && !isFollowed
    val frameColor = FRAME_COLORS[activeFrameId]
    val isMale = gender == "male"
    val ageText = "${if (age > 0) age else 18}"
    // Sombra de texto do web: textShadow 0 1px 1.5px rgba(0,0,0,0.85)
    val textShadow = Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 1f), 1.5f)
    // Bolha equipada (web: fundo gradiente + borda 2px + brilho + cauda)
    val bubble = BUBBLE_THEMES[activeBubbleId]

    // Web: o balão é um item "self-start" da coluna do chat (alinhado à
    // esquerda), com largura fixa de 260px, 52px de altura e `top-1`
    // (offset de 4px para baixo). O Row abaixo garante esse alinhamento.
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(260.dp)
                .heightIn(min = 52.dp)
                .offset(y = 4.dp)
                .then(
                    if (bubble != null) Modifier.shadow(
                        8.dp, RoundedCornerShape(16.dp),
                        ambientColor = bubble.border, spotColor = bubble.border,
                    ) else Modifier
                )
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (bubble != null) Brush.linearGradient(bubble.bg)
                    else Brush.linearGradient(
                        listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.45f))
                    )
                )
                .border(
                    if (bubble != null) 2.dp else 1.dp,
                    bubble?.border ?: Color.White.copy(alpha = 0.05f),
                    RoundedCornerShape(16.dp),
                )
                .clickable { if (onModerationClick != null) onModerationClick() else onClick() }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Avatar 16dp com anel de frame (web: -inset-[1.5px] + glow)
                Box(Modifier.size(16.dp).align(Alignment.CenterVertically)) {
                    if (frameColor != null) {
                        Box(
                            Modifier.fillMaxSize().clip(CircleShape).background(
                                Brush.linearGradient(
                                    listOf(
                                        frameColor.copy(alpha = 0.7f),
                                        Color.Transparent,
                                        frameColor.copy(alpha = 0.7f),
                                    )
                                )
                            )
                        )
                    }
                    Box(
                        Modifier.padding(1.dp).fillMaxSize().clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    ) {
                        if (avatarUrl.isNotEmpty()) {
                            AsyncImage(
                                model = avatarUrl, contentDescription = name,
                                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
                // Botão traduzir "A"
                Box(
                    Modifier.size(18.dp).clip(CircleShape)
                        .background(Color(0xFFA855F7).copy(alpha = if (showTranslated) 0.4f else 0.25f))
                        .border(2.dp, Color(0xFFA855F7).copy(alpha = if (showTranslated) 1f else 0.6f), CircleShape)
                        .clickable {
                            if (showTranslated) showTranslated = false
                            else if (translatedText != null) showTranslated = true
                            else { translating = true; translatedText = "[traduzido]"; translating = false; showTranslated = true }
                        }
                        .align(Alignment.CenterVertically),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (translating) "…" else "A",
                        color = Color(0xFFE9D5FF), fontSize = 9.sp, fontWeight = FontWeight.Black,
                    )
                }
                // Nome dourado (quebra linha, nunca corta com reticências)
                Text(
                    name, color = bubble?.accent ?: Color(0xFFF59E0B), fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = textShadow),
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
                // Cápsula de nível — prata (web: bg-slate-500 text-white border-slate-300)
                Text(
                    "Lvl. ${if (level > 0) level else 1}",
                    color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black,
                    maxLines = 1,
                    style = TextStyle(shadow = Shadow(Color.White.copy(alpha = 0.4f), Offset(0f, 0.5f), 1f)),
                    modifier = Modifier
                        .height(15.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF64748B))
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                        .shadow(3.dp, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                        .align(Alignment.CenterVertically),
                )
                // Cápsula gênero + idade (♀/♂ + OO)
                Row(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(if (isMale) Color(0xFF2979FF) else Color(0xFFFF4081))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (isMale) "♂" else "♀", color = Color.White, fontSize = 10.sp,
                        fontWeight = FontWeight.Black, style = TextStyle(shadow = textShadow),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        ageText, color = Color.White, fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold, style = TextStyle(shadow = textShadow),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "OO", color = Color.White.copy(alpha = 0.8f), fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp,
                    )
                }
                if (isModerator) {
                    Text(
                        "Adm", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF9333EA))
                                )
                            )
                            .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                            .align(Alignment.CenterVertically),
                    )
                }
                // Texto "entrou na sala"
                Text(
                    displayedText,
                    color = bubble?.text ?: Color(0xFFE4E4E7), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.3.sp,
                    fontStyle = if (showTranslated) androidx.compose.ui.text.font.FontStyle.Italic
                                else androidx.compose.ui.text.font.FontStyle.Normal,
                    style = TextStyle(shadow = textShadow),
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
                if (showFollowButton) {
                    Box(
                        Modifier.size(14.dp).clip(CircleShape).background(Color(0xFFA855F7))
                            .clickable { onFollow() }
                            .align(Alignment.CenterVertically),
                        contentAlignment = Alignment.Center,
                    ) {
                        PlusIcon(Modifier.size(8.dp), tint = Color.White)
                    }
                }
            }
        }
    }
}
