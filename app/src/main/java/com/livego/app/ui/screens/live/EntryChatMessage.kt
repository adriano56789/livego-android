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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.PlusIcon

/** Réplica de components/live/EntryChatMessage.tsx — balão "X entrou na sala". */
private val FRAME_COLORS = mapOf(
    "FrameBlueCrystal" to Color(0xFFFFD700), "FrameRoseGarden" to Color(0xFFEC4899),
    "FrameCopperPearls" to Color(0xFFB45309), "FrameOrnateMagenta" to Color(0xFFA855F7),
    "FrameNeonFeathers" to Color(0xFFF59E0B), "FrameBaroqueElegance" to Color(0xFFFFD700),
    "FrameMysticalWings" to Color(0xFF8B5CF6), "FrameCosmicFire" to Color(0xFFEF4444),
    "FrameCelestialCrown" to Color(0xFFFBBF24), "Frame20275" to Color(0xFFA855F7),
)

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

    Row(
        modifier = modifier
            .widthIn(max = 280.dp)
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { if (onModerationClick != null) onModerationClick() else onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // avatar 16dp com anel de frame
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
        Spacer(Modifier.width(4.dp))
        // botão traduzir "A"
        Box(
            Modifier.size(18.dp).clip(CircleShape)
                .background(Color(0xFFA855F7).copy(alpha = if (showTranslated) 0.4f else 0.25f))
                .border(2.dp, Color(0xFFA855F7).copy(alpha = if (showTranslated) 1f else 0.6f), CircleShape)
                .clickable {
                    if (showTranslated) showTranslated = false
                    else if (translatedText != null) showTranslated = true
                    else { translating = true; translatedText = "[traduzido]"; translating = false; showTranslated = true }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(if (translating) "…" else "A", color = Color(0xFFE9D5FF), fontSize = 9.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(6.dp))
        // nome dourado
        Text(
            name, color = Color(0xFFF59E0B), fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
            maxLines = 2, overflow = TextOverflow.Visible, modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(4.dp))
        // badge nível
        Text(
            "Lvl. $level",
            color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black,
            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF64748B)).padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Spacer(Modifier.width(4.dp))
        // badge gênero+idade
        val isMale = gender == "male"
        Row(
            Modifier.clip(RoundedCornerShape(50))
                .background(if (isMale) Color(0xFF2979FF) else Color(0xFFFF4081))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isMale) "♂" else "♀", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.width(2.dp))
            Text("${if (age > 0) age else 18}", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        }
        if (isModerator) {
            Spacer(Modifier.width(4.dp))
            Text(
                "Adm", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF9333EA))))
                    .padding(horizontal = 2.dp, vertical = 1.dp)
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            displayedText,
            color = Color(0xFFE4E4E7), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            fontStyle = if (showTranslated) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal
        )
        if (showFollowButton) {
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier.size(14.dp).clip(CircleShape).background(Color(0xFFA855F7))
                    .clickable { onFollow() },
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(Modifier.size(8.dp), tint = Color.White)
            }
        }
    }
}
