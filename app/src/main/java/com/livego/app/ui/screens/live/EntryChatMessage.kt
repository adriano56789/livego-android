package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.User
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.services.translateText
import com.livego.app.ui.screens.icons.PlusIcon
import kotlinx.coroutines.launch

const val MAX_CHAT_TEXT_CHARS = 60

fun limitChatText(text: String, max: Int = MAX_CHAT_TEXT_CHARS): String {
    val trimmed = text.trim()
    return if (trimmed.length <= max) trimmed else trimmed.take(max - 1).trimEnd() + "…"
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun EntryChatMessage(
    user: User,
    currentUser: User,
    onClick: (User) -> Unit,
    onFollow: (User) -> Unit,
    isFollowed: Boolean,
    isBroadcaster: Boolean = false,
    isModerator: Boolean = false,
    onModerationClick: ((User) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isSelf = user.id == currentUser.id
    val showFollowButton = !isSelf && !isBroadcaster && !isFollowed

    val frameColors = mapOf(
        "FrameBlueCrystal" to Color(0x7FFFDD00),
        "FrameRoseGarden" to Color(0x7FEC4899),
        "FrameCopperPearls" to Color(0x7FB45309),
        "FrameOrnateMagenta" to Color(0x7FA855F7),
        "FrameNeonFeathers" to Color(0x7FF59E0B),
        "FrameBaroqueElegance" to Color(0x7FFFDD00),
        "FrameMysticalWings" to Color(0x7F8B5CF6),
        "FrameCosmicFire" to Color(0x7FEF4444),
        "FrameCelestialCrown" to Color(0x7FFBBF24),
        "Frame20275" to Color(0x7FA855F7),
    )

    val entryText = trRaw("entrou na sala")
    var translatedText by remember { mutableStateOf<String?>(null) }
    var translating by remember { mutableStateOf(false) }
    var showTranslated by remember { mutableStateOf(false) }

    val bubble = user.activeBubbleId?.let { BUBBLE_THEMES[it] }

    fun handleTranslate() {
        if (showTranslated) {
            showTranslated = false
        } else if (translatedText != null) {
            showTranslated = true
        } else {
            scope.launch {
                translating = true
                val result = translateText(entryText, trRaw("pt"))
                translating = false
                if (result != null) {
                    translatedText = result
                    showTranslated = true
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .then(
                if (bubble != null) Modifier.shadow(
                    8.dp, RoundedCornerShape(16.dp),
                    ambientColor = bubble.border, spotColor = bubble.border,
                ) else Modifier
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (bubble != null) Brush.linearGradient(bubble.bg)
                else Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.45f)))
            )
            .border(
                if (bubble != null) 2.dp else 0.5.dp,
                bubble?.border ?: Color.White.copy(alpha = 0.05f),
                RoundedCornerShape(16.dp),
            )
            .clickable { onModerationClick?.invoke(user) ?: onClick(user) }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Cauda do balão (quando há bolha equipada)
        if (bubble != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-6).dp, y = (-4).dp)
                    .size(10.dp)
                    .rotate(45f)
                    .background(bubble.bg.firstOrNull() ?: Color.Black.copy(alpha = 0.45f))
                    .border(0.5.dp, bubble.border, RoundedCornerShape(2.dp)),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            FlowRow(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Avatar com frame
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(16.dp)) {
                    user.activeFrameId?.let { frameId ->
                        frameColors[frameId]?.let { frameColor ->
                            Box(
                                modifier = Modifier
                                    .size(19.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(frameColor, Color.Transparent, frameColor)
                                        )
                                    )
                            )
                        }
                    }
                    val avatarModel = user.avatarUrl.ifBlank { user.avatar }
                    if (avatarModel.isNotBlank()) {
                        AsyncImage(
                            model = avatarModel,
                            contentDescription = user.name,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = android.R.drawable.ic_menu_gallery),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = (user.name.firstOrNull() ?: '?').uppercase(),
                                style = TextStyle(color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black),
                            )
                        }
                    }
                    }
                    user.activeFrameId?.let { frameId ->
                        AvatarFrameArt(frameId, Modifier.fillMaxSize(), size = null)
                    }
                }

                // Botão traduzir "A"
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFA855F7).copy(alpha = if (showTranslated) 0.4f else 0.25f))
                        .border(2.dp, Color(0xFFA855F7).copy(alpha = if (showTranslated) 1f else 0.6f), CircleShape)
                        .clickable { handleTranslate() },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = if (translating) "…" else "A",
                        style = TextStyle(
                            color = Color(0xFFE9D5FF),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                        ),
                    )
                }

                // Nome em dourado
                BasicText(
                    text = limitChatText(user.name),
                    style = TextStyle(
                        color = bubble?.accent ?: Color(0xFFF59E0B),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(Color.Black, blurRadius = 1.5f),
                    ),
                )

                // Badge de nível
                Box(
                    modifier = Modifier
                        .background(Color(0xFF64748B), RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    BasicText(
                        text = trRaw("Lvl. ${user.level ?: 1}"),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                        ),
                    )
                }

                // Badge gênero + idade
                AgeBadge(gender = user.gender, age = user.age)

                // Badge Adm
                if (isModerator) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF8B5CF6)),
                                ),
                                shape = RoundedCornerShape(3.dp),
                            )
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                    ) {
                        BasicText(
                            text = trRaw("Adm"),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Black,
                            ),
                        )
                    }
                }

                // Botão seguir
                if (showFollowButton) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA855F7))
                            .clickable { onFollow(user) },
                        contentAlignment = Alignment.Center,
                    ) {
                        PlusIcon(Modifier.size(8.dp), tint = Color.White)
                    }
                }
            }

            // Texto "entrou na sala" abaixo do cabeçalho (largura total, quebra normal)
            BasicText(
                text = limitChatText(if (showTranslated && translatedText != null) translatedText ?: entryText else entryText),
                style = TextStyle(
                    color = bubble?.text ?: Color(0xFFD4D4D8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    shadow = Shadow(Color.Black, blurRadius = 1.5f),
                    fontStyle = if (showTranslated) androidx.compose.ui.text.font.FontStyle.Italic
                    else androidx.compose.ui.text.font.FontStyle.Normal,
                ),
            )
        }
    }
}

@Composable
fun AgeBadge(gender: String?, age: Int?) {
    val isMale = gender == "male"
    val displayAge = if (age != null && age > 0) age else 18

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (isMale) Color(0xFF2979FF) else Color(0xFFFF4081))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BasicText(
            text = if (isMale) "♂" else "♀",
            style = TextStyle(
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
            ),
        )
        BasicText(
            text = "$displayAge",
            style = TextStyle(
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        BasicText(
            text = trRaw("OO"),
            style = TextStyle(
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

/** Bolhas compradas (web: CHAT_BUBBLE_THEMES). Mantido público para Stream/Voice. */
data class BubbleTheme(
    val bg: List<Color>,
    val border: Color,
    val accent: Color,
    val text: Color,
)

val BUBBLE_THEMES = mapOf(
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
