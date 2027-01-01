package com.livego.app.ui.components

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.User
import com.livego.app.ui.theme.*

// ── Avatar de usuário (Coil + fallback com inicial) ─────────────────
@Composable
fun UserAvatar(
    user: User?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    online: Boolean? = null,
) {
    Box(modifier.size(size)) {
        val url = user?.let { it.avatarUrl.ifBlank { it.avatar } }
        if (!url.isNullOrEmpty()) {
            AsyncImage(
                model = url, contentDescription = user?.name,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                Modifier.fillMaxSize().clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentPurple, AccentPink))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (user?.name?.firstOrNull() ?: '?').uppercase(),
                    color = Color.White, fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.42f).sp,
                )
            }
        }
        if (online == true) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(size * 0.28f)
                    .clip(CircleShape).background(OnlineGreen)
                    .border(1.5.dp, BgDark, CircleShape),
            )
        }
    }
}

@Composable
fun UserAvatarUrl(
    url: String?,
    name: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    frameId: String? = null,
) {
    Box(modifier.size(size)) {
        Box(Modifier.size(size)) {
            if (!url.isNullOrEmpty()) {
                AsyncImage(
                    model = url, contentDescription = name,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    Modifier.fillMaxSize().clip(CircleShape)
                        .background(Brush.linearGradient(listOf(AccentPurple, AccentPink))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        (name?.firstOrNull() ?: '?').uppercase(),
                        color = Color.White, fontWeight = FontWeight.Black,
                        fontSize = (size.value * 0.42f).sp,
                    )
                }
            }
            // Quadro do avatar por cima da foto (igual ao web)
            if (!frameId.isNullOrBlank()) {
                AvatarFrameArt(frameId, Modifier.fillMaxSize(), size = null)
            }
        }
    }
}

// ── Badge "AO VIVO" ─────────────────────────────────────────────────
@Composable
fun LiveBadge(modifier: Modifier = Modifier) {
    Row(
        modifier.background(LiveRed, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(Color.White, CircleShape))
        Spacer(Modifier.width(4.dp))
        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

// ── Card glass (superfície escura arredondada) ───────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(corner))
            .background(BgCard)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
        content = content,
    )
}

// ── Top bar com voltar + título + ações ──────────────────────────────
@Composable
fun TopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = TextPrimary)
        }
        Text(title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        actions()
    }
}

// ── Estados vazios / loading ─────────────────────────────────────────
@Composable
fun LoadingBox(modifier: Modifier = Modifier, color: Color = AccentPink) {
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = color, modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
    }
}

@Composable
fun EmptyState(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = TextFaint, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(text, color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

// ── Badge de nível (hexágono simplificado) ───────────────────────────
@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(AccentGold, AccentPink))),
        contentAlignment = Alignment.Center,
    ) {
        Text("$level", color = Color.White, fontSize = (size.value * 0.45f).sp, fontWeight = FontWeight.Black)
    }
}

// ── Chip de categoria ────────────────────────────────────────────────
@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) AccentPink else BgCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            label, fontSize = 12.sp,
            color = if (selected) Color.White else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

// ── Bottom sheet simples ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        contentColor = TextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = TextFaint) },
        content = {
            // Bottom sheets live in their own window — the root-level
            // outside-tap modifier does not reach them. Wrap the content so
            // tapping outside a text field clears focus and hides the IME.
            Column(Modifier.fillMaxWidth().outsideTapToDismissKeyboard()) {
                content()
            }
        },
    )
}

// ── Diálogo de confirmação ───────────────────────────────────────────
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = trRaw("Confirmar"),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        title = { Text(title, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(confirmText, color = if (destructive) DangerRed else AccentPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(trRaw("Cancelar"), color = TextSecondary) }
        },
    )
}

// ── Divider sutil ────────────────────────────────────────────────────
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(DividerColor))
}
