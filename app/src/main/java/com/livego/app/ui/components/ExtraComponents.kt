package com.livego.app.ui.components

import com.livego.app.ui.screens.i18n.trRaw

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay

// ════════════════════════════════════════════════════════════════════
// PremiumLevelBadge — selo dourado "PREMIUM" (web PremiumLevelBadge.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PremiumLevelBadge(modifier: Modifier = Modifier, level: Int = 0) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(listOf(GoldDark, Gold, GoldLight)))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(trRaw("PREMIUM"), color = Color(0xFF3A2A05), fontSize = 9.sp, fontWeight = FontWeight.Black)
        if (level > 0) {
            Spacer(Modifier.width(4.dp))
            Text("$level", color = Color(0xFF3A2A05), fontSize = 9.sp, fontWeight = FontWeight.Black)
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// DiamanteDisplay — saldo de diamantes (web DiamanteDisplay.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun DiamanteDisplay(
    amount: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showPlus: Boolean = true,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BgCard)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(16.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF7DD3FC), AccentBlue)))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            formatDiamonds(amount), color = GoldLight, fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        if (showPlus && onClick != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(16.dp).clip(CircleShape).background(Gold),
                contentAlignment = Alignment.Center,
            ) { Text("+", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Black) }
        }
    }
}

fun formatDiamonds(v: Int): String =
    if (v >= 1000) trRaw("${"%.1f".format(v / 1000.0)}k") else "$v"

// ════════════════════════════════════════════════════════════════════
// GanhosDisplay — ganhos do dia (web GanhosDisplay.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun GanhosDisplay(value: Double, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF14532D), Color(0xFF166534))))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(trRaw("R$"), color = Color(0xFF86EFAC), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(
            "%.2f".format(value), color = Color.White, fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// ════════════════════════════════════════════════════════════════════
// Toast — notificação flutuante (web Toast.tsx)
// ════════════════════════════════════════════════════════════════════
data class ToastData(val message: String, val type: ToastType = ToastType.INFO)

enum class ToastType { INFO, SUCCESS, ERROR, WARNING }

@Composable
fun ToastHost(
    toast: ToastData?,
    modifier: Modifier = Modifier,
) {
    if (toast == null) return
    val bg = when (toast.type) {
        ToastType.SUCCESS -> Color(0xFF166534)
        ToastType.ERROR -> Color(0xFF7F1D1D)
        ToastType.WARNING -> Color(0xFF78350F)
        ToastType.INFO -> BgCard
    }
    val border = when (toast.type) {
        ToastType.SUCCESS -> Color(0xFF22C55E)
        ToastType.ERROR -> DangerRed
        ToastType.WARNING -> AccentGold
        ToastType.INFO -> Gold
    }
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(toast.message, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ════════════════════════════════════════════════════════════════════
// Watermark — marca d'água discreta (web Watermark.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun Watermark(text: String = trRaw("LIVENZA"), modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = Color.White.copy(alpha = 0.05f),
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 4.sp,
    )
}

// ════════════════════════════════════════════════════════════════════
// Loading — spinner em tela cheia (web Loading.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun FullScreenLoading(text: String = trRaw("Carregando...")) {
    Column(
        Modifier.fillMaxSize().background(BgDark),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = Gold, strokeWidth = 3.dp)
        Spacer(Modifier.height(16.dp))
        Text(text, color = TextSecondary, fontSize = 14.sp)
    }
}

// ════════════════════════════════════════════════════════════════════
// FullScreenPhotoViewer — visualizador de fotos com zoom/pager
//          (web FullScreenPhotoViewer.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun FullScreenPhotoViewer(
    photos: List<String>,
    initialIndex: Int = 0,
    names: List<String?> = emptyList(),
    onClose: () -> Unit,
    onDelete: ((Int) -> Unit)? = null,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, (photos.size - 1).coerceAtLeast(0))) { photos.size }
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var liked by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = photos.getOrNull(page), contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    scale = (scale * zoom).coerceIn(1f, 5f)
                                    offset = if (scale > 1f) offset + pan else Offset.Zero
                                }
                            },
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${pagerState.currentPage + 1}/${photos.size}",
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Row {
                    IconButton(onClick = { liked = !liked }) {
                        Icon(
                            Icons.Filled.Favorite, trRaw("Curtir"),
                            tint = if (liked) DangerRed else Color.White,
                        )
                    }
                    IconButton(onClick = {
                        photos.getOrNull(pagerState.currentPage)?.let { url ->
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }) {
                        Icon(Icons.Filled.Share, trRaw("Compartilhar"), tint = Color.White)
                    }
                    if (onDelete != null) {
                        IconButton(onClick = { onDelete(pagerState.currentPage); onClose() }) {
                            Icon(Icons.Filled.Close, trRaw("Excluir"), tint = Color.White)
                        }
                    } else {
                        IconButton(onClick = onClose) {
                            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = Color.White)
                        }
                    }
                }
            }
            // Nome do dono da foto
            names.getOrNull(pagerState.currentPage)?.takeIf { it.isNotBlank() }?.let { name ->
                Text(
                    name, color = Color.White, fontSize = 14.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PKBattleStartAnimation — "3, 2, 1, LUTA!" (web PKBattleStartAnimation.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PKBattleStartAnimation(onFinished: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        for (i in 0..3) { step = i; delay(900) }
        onFinished()
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                when (step) { 0 -> "3"; 1 -> "2"; 2 -> "1"; else -> "LUTA!" },
                color = if (step == 3) Gold else Color.White,
                fontSize = if (step == 3) 72.sp else 96.sp,
                fontWeight = FontWeight.Black,
            )
            if (step == 3) {
                Spacer(Modifier.height(8.dp))
                Text(trRaw("Batalha PK iniciada!"), color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// SecureVideoPlayer — vídeo via ExoPlayer (web SecureVideoPlayer.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun SecureVideoPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    loop: Boolean = false,
    onError: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            repeatMode = if (loop) ExoPlayer.REPEAT_MODE_ONE else ExoPlayer.REPEAT_MODE_OFF
            prepare()
            if (autoPlay) play()
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
            }
        },
        modifier = modifier,
    )
}

// ════════════════════════════════════════════════════════════════════
// FloatingPlayer — mini player flutuante (web FloatingPlayer.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun FloatingPlayer(
    url: String,
    title: String,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .clickable(onClick = onExpand)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(BgCard2)) {
            SecureVideoPlayer(url = url, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(trRaw("Tocando"), color = TextSecondary, fontSize = 11.sp)
        }
        IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// VideoCallPiP — janela PiP de chamada (web VideoCallPiP.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun VideoCallPiP(
    streamUrl: String?,
    userName: String,
    avatarUrl: String?,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(120.dp, 160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .clickable(onClick = onExpand),
    ) {
        if (!streamUrl.isNullOrEmpty()) {
            SecureVideoPlayer(url = streamUrl, modifier = Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                UserAvatarUrl(avatarUrl, userName, size = 48.dp)
            }
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                .padding(6.dp),
        ) {
            Text(userName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(LiveRed))
                Spacer(Modifier.width(4.dp))
                Text(trRaw("AO VIVO"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// MessageNotification / FloatingChatNotification — banner de msg
//          (web MessageNotification.tsx, FloatingChatNotification.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun MessageNotificationBanner(
    senderName: String,
    message: String,
    avatarUrl: String?,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(5000); visible = false; onDismiss() }
    if (!visible) return
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(1.dp, AccentBlue.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatarUrl(avatarUrl, senderName, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(senderName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(message, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
        }
        IconButton(onClick = { visible = false; onDismiss() }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// InAppNotificationBanner — banner dentro do app (web InAppNotificationBanner.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun InAppNotificationBanner(
    title: String,
    body: String,
    iconEmoji: String? = null,
    onClick: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(AccentPurple.copy(alpha = 0.9f), AccentPink.copy(alpha = 0.9f))))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!iconEmoji.isNullOrEmpty()) {
            Text(iconEmoji, fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            if (body.isNotEmpty()) Text(body, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 2)
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PWAInstallBanner / DownloadAppBanner — no Android nativo vira
//          banner "compartilhar app" (web PWAInstallBanner.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun InstallAppBanner(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(trRaw("LiveGO"), color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Black)
            Text(trRaw("Compartilhe o app com seus amigos"), color = TextSecondary, fontSize = 12.sp)
        }
        Button(
            onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Baixe o app LiveGO: https://livego.lat")
                }
                context.startActivity(Intent.createChooser(send, "Compartilhar"))
            },
            colors = ButtonDefaults.buttonColors(containerColor = Gold),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) { Text(trRaw("Compartilhar"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, trRaw("Fechar"), tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ContentShield — aviso de conteúdo (web ContentShield.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ContentShield(text: String = trRaw("Conteúdo adulto — apenas maiores de 18 anos"), modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF7F1D1D).copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("🔞", fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

// ════════════════════════════════════════════════════════════════════
// UpdateAvailableModal — modal de atualização (web UpdateAvailableModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun UpdateAvailableModal(version: String, onUpdate: () -> Unit, onLater: () -> Unit) {
    AlertDialog(
        onDismissRequest = onLater,
        containerColor = BgCard,
        title = { Text(trRaw("Atualização disponível"), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(trRaw("Nova versão $version pronta para download."), color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = onUpdate) { Text(trRaw("Atualizar"), color = AccentPink, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onLater) { Text(trRaw("Depois"), color = TextSecondary) }
        },
    )
}

// ════════════════════════════════════════════════════════════════════
// EmojiPicker — grade de emojis (web EmojiPickerMini.tsx)
// ════════════════════════════════════════════════════════════════════
private val EMOJI_LIST = listOf(
    "😀","😁","😂","🤣","😊","😍","🥰","😘","😜","🤪","😎","🤩","🥳","😏","😢","😭",
    "😡","😱","🤯","🥺","😴","🤔","🙄","😬","😴","🤗","🤝","👍","👎","👏","🙏","💪",
    "❤️","🧡","💛","💚","💙","💜","🖤","🤍","💔","💕","💖","💗","💘","💝","💞","💟",
    "🔥","✨","⭐","🌟","💫","🎉","🎊","🎈","🎁","🏆","🥇","🥈","🥉","⚽","🏀","🎮",
    "🍕","🍔","🍟","🌮","🍣","🍦","🍩","☕","🍺","🍷","🎂","🍰","🧁","🍫","🍬","🥤",
)

@Composable
fun EmojiPicker(onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        modifier = modifier.height(200.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(EMOJI_LIST) { emoji ->
            Box(
                Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(emoji) },
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 22.sp)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ChatKeyboardBar — barra de input do chat com emoji (web LiveChatKeyboardBar.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ChatKeyboardBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    placeholder: String = trRaw("Digite uma mensagem..."),
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var showEmoji by remember { mutableStateOf(false) }
    // Modal (Dialog) tem janela própria: o adjustResize da Activity não cobre
    // essa janela, então o padding do IME é aplicado direto na barra.
    Column(
        modifier.fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .background(BgSurface),
    ) {
        if (showEmoji) {
            EmojiPicker(onSelect = { emoji ->
                onValueChange(value + emoji)
                showEmoji = false
            })
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { showEmoji = !showEmoji }, enabled = enabled, modifier = Modifier.size(36.dp)) {
                Text(if (showEmoji) "⌨️" else "😀", fontSize = 20.sp)
            }
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(placeholder, color = TextFaint, fontSize = 13.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = BgInput,
                    unfocusedContainerColor = BgInput,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                enabled = enabled,
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = onSend, enabled = enabled && value.isNotBlank(), modifier = Modifier.size(36.dp)) {
                Text("➤", color = if (value.isNotBlank()) AccentPink else TextFaint, fontSize = 20.sp)
            }
        }
    }
}
