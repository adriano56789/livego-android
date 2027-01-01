package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/** Réplica de components/live/FullScreenGiftAnimation.tsx — animação de presente em tela cheia. */
data class GiftAnimationUser(val id: String = "", val name: String = "", val avatarUrl: String = "")
data class GiftAnimationGift(val id: String = "", val name: String = "", val icon: String = "", val price: Int = 0, val animationUrl: String = "", val duration: Int = 5000)
data class GiftAnimationPayload(val id: String = "", val gift: GiftAnimationGift? = null, val fromUser: GiftAnimationUser? = null, val quantity: Int = 1)

private const val MAX_PLAYS_PER_GIFT = 3

// URLs Lottie por nome (mesmo mapa do web)
private val GIFT_LOTTIE_URLS = mapOf(
    "Foguete" to "/animations/foguete.json",
    "Coração" to "/animations/coracao.json",
    "Caixa de Música" to "/animations/musicbox.json",
    "Rosa" to "/animations/rosa.json",
    "Pirulito" to "/animations/pirulito.json",
    "Planta" to "/animations/planta.json",
    "Sorvete" to "/animations/sorvete.json",
    "Anel" to "/animations/anel.json",
    "Champanhe" to "/animations/champanhe.json",
    "Caixa de Presente Rosa" to "/animations/caixa_presente_rosa.json",
    "Meu coração palpita por você" to "/animations/meu_coracao_palpita.json",
    "Asas de Anjo" to "/animations/asas_anjo.json",
)

private val GIFT_ANIMATION_DURATIONS_MS = mapOf(
    "Coração" to 4033, "Rosa" to 5000, "Pirulito" to 4967, "Planta" to 6033,
    "Sorvete" to 10042, "Anel" to 4367, "Champanhe" to 4033, "Caixa de Presente Rosa" to 5042,
    "Meu coração palpita por você" to 7208, "Caixa de Música" to 7067,
    "Foguete" to 4000, "Asas de Anjo" to 8000,
)

private val MUSIC_NOTE_CHARS = listOf('♪', '♫', '♩', '♬', '♫', '♪')

@Composable
fun FullScreenGiftAnimation(
    payload: GiftAnimationPayload?,
    onEnd: () -> Unit = {},
    slot: Int = 0,
    modifier: Modifier = Modifier,
) {
    if (payload?.gift == null) return
    val gift = payload.gift
    val fromUser = payload.fromUser ?: GiftAnimationUser()
    val quantity = payload.quantity

    var playIndex by remember { mutableStateOf(0) }
    var lottieFailed by remember { mutableStateOf(false) }
    var mp4Failed by remember { mutableStateOf(false) }
    var realDurationMs by remember { mutableStateOf<Int?>(null) }

    val totalPlays = quantity.coerceIn(1, MAX_PLAYS_PER_GIFT)
    val hasEnded = remember { mutableStateOf(false) }

    val finishPlay: () -> Unit = finishPlay@{
        if (hasEnded.value) return@finishPlay
        hasEnded.value = true
        if (playIndex + 1 < totalPlays) {
            hasEnded.value = false
            playIndex += 1
        } else onEnd()
    }

    // timer backup
    LaunchedEffect(payload.id, playIndex) {
        hasEnded.value = false; lottieFailed = false; mp4Failed = false; realDurationMs = null
        val lottieUrl = GIFT_LOTTIE_URLS[gift.name]
        val base = if (lottieUrl != null) (GIFT_ANIMATION_DURATIONS_MS[gift.name] ?: 5000) else gift.duration
        delay(base.toLong() + 250)
        finishPlay()
    }

    val lottieUrl = GIFT_LOTTIE_URLS[gift.name]
    val showLottie = lottieUrl != null && !lottieFailed
    val showMp4 = lottieUrl == null && gift.animationUrl.isNotEmpty() && !mp4Failed
    val showFallback = !showLottie && !showMp4

    // layout por slot
    val slotAlign = when (slot) { 1 -> Alignment.CenterEnd; 2 -> Alignment.CenterStart; else -> Alignment.Center }
    val slotSize = when (slot) {
        1 -> Modifier.fillMaxHeight().fillMaxWidth(0.44f).padding(end = 8.dp)
        2 -> Modifier.fillMaxHeight().fillMaxWidth(0.44f).padding(start = 8.dp)
        else -> Modifier.fillMaxSize()
    }

    Box(modifier.fillMaxSize()) {
    Box(Modifier.align(slotAlign).then(slotSize), contentAlignment = Alignment.Center) {
        when {
            showLottie -> GiftLottiePlayer(
                url = lottieUrl ?: "", giftName = gift.name,
                onDuration = { realDurationMs = it.toInt() },
                onPlaying = {},
                onVideoEnd = { finishPlay() },
                onLoadError = { lottieFailed = true },
                modifier = Modifier.fillMaxSize()
            )
            showMp4 -> GiftAlphaVideoPlayer(
                url = gift.animationUrl,
                onDuration = { realDurationMs = it.toInt() },
                onVideoEnd = { finishPlay() },
                onLoadError = { mp4Failed = true },
                modifier = Modifier.fillMaxSize()
            )
            else -> {
                // fallback: ícone gigante + banner
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(300.dp), contentAlignment = Alignment.Center) {
                        GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(112.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    // banner remetente
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(model = fromUser.avatarUrl.ifEmpty { null }, contentDescription = fromUser.name, modifier = Modifier.size(28.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(8.dp))
                        Text(fromUser.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(6.dp))
                        Text(trRaw("enviou"), color = Color(0xFFD4D4D8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Text(gift.name, color = Color(0xFFFCD34D), fontSize = 14.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("X $quantity"), color = Color(0xFFFFD700), fontSize = 30.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                        Spacer(Modifier.width(6.dp))
                        Text(trRaw("PRESENTE DE LUXO"), color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // legenda compacta (quando lottie/mp4)
        if (showLottie || showMp4) {
            val isLuxury = gift.price >= 100
            val compact = slot > 0
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = if (isLuxury) 0.55f else 0.45f))
                    .border(1.dp, if (isLuxury) Color(0xFFFBBF24).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                    .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 4.dp else 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(model = fromUser.avatarUrl.ifEmpty { null }, contentDescription = fromUser.name, modifier = Modifier.size(if (compact) 16.dp else 20.dp).clip(CircleShape).border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f), CircleShape), contentScale = ContentScale.Crop)
                Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
                Text(fromUser.name, color = Color.White, fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 80.dp))
                Text(trRaw("enviou"), color = Color(0xFFD4D4D8), fontSize = if (compact) 8.sp else 10.sp)
                Spacer(Modifier.width(4.dp))
                Text(gift.name, color = Color(0xFFFCD34D), fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 90.dp))
                if (quantity > 1) {
                    Spacer(Modifier.width(4.dp))
                    Text(trRaw("x$quantity"), color = Color(0xFFFFD700), fontSize = if (compact) 9.sp else 10.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        // notas musicais — Caixa de Música
        if (gift.name == "Caixa de Música" && showLottie) {
            Box(Modifier.fillMaxSize()) {
                MUSIC_NOTE_CHARS.forEachIndexed { i, ch ->
                    val noteAnim = rememberInfiniteTransition(label = "note$i")
                    val y by noteAnim.animateFloat(
                        initialValue = 0f, targetValue = -300f,
                        animationSpec = infiniteRepeatable(tween(4000 + i * 700, delayMillis = i * 350, easing = LinearEasing)),
                        label = "noteY$i"
                    )
                    val alpha by noteAnim.animateFloat(
                        initialValue = 0f, targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(4000 + i * 700, delayMillis = i * 350, easing = LinearEasing)),
                        label = "noteA$i"
                    )
                    Text(
                        ch.toString(),
                        color = if (i % 2 == 0) Color(0xFFFFD700) else Color.White,
                        fontSize = (28 + (i * 13) % 34).sp,
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .offset(x = ((i * 17) % 76 - 38).dp, y = (38 + y / 8).dp)
                            .alpha(if (alpha < 0.5f) alpha * 2 else (1f - alpha) * 2)
                    )
                }
            }
        }
    }
    }
}
