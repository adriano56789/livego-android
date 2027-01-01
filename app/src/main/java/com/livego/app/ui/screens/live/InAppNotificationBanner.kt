package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class InAppAccent { LIVE, INVITE, PK }
enum class InAppNotificationType { LIVE_STARTED, PRIVATE_INVITE, PK_INVITE, CALL_INVITE }

data class InAppNotification(
    val id: String = "",
    val type: InAppNotificationType = InAppNotificationType.LIVE_STARTED,
    val accent: InAppAccent = InAppAccent.LIVE,
    val title: String = "",
    val name: String = "",
    val avatar: String = "",
    val message: String = "",
    val actionLabel: String = "",
    val secondaryLabel: String? = null,
    val icon: String? = null,
    val data: Map<String, Any?> = emptyMap(),
)

private val AUTO_DISMISS_MS = 6500L

private data class Theme(
    val ringColors: List<Color>,
    val badgeBg: Brush?,
    val badgeColor: Brush?,
    val badgeText: String,
    val actionBrush: Brush,
)

private fun themeFor(accent: InAppAccent): Theme = when (accent) {
    InAppAccent.LIVE -> Theme(
        ringColors = listOf(Color(0xFFFF2D55), Color(0xFFFF6B35), Color(0xFFFFD60A)),
        badgeBg = null, badgeColor = null, badgeText = trRaw("AO VIVO"),
        actionBrush = Brush.horizontalGradient(listOf(Color(0xFFFF2D55), Color(0xFFFF6B35)))
    )
    InAppAccent.INVITE -> Theme(
        ringColors = listOf(Color(0xFF26E3FF), Color(0xFF7C3AED), Color(0xFFFF2D9B)),
        badgeBg = null, badgeColor = null, badgeText = trRaw("CONVITE"),
        actionBrush = Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFA855F7)))
    )
    InAppAccent.PK -> Theme(
        ringColors = listOf(Color(0xFFFF2D55), Color(0xFFFF9F0A), Color(0xFFFFD60A)),
        badgeBg = Brush.horizontalGradient(listOf(Color(0xFFFF2D55), Color(0xFFFF9F0A))),
        badgeColor = null, badgeText = "PK ⚔️",
        actionBrush = Brush.horizontalGradient(listOf(Color(0xFFFF2D55), Color(0xFFFF9F0A)))
    )
}

/** Réplica de components/live/InAppNotificationBanner.tsx — faixa de notificações in-app. */
@Composable
fun InAppNotificationBanner(
    notifications: List<InAppNotification> = emptyList(),
    onDismiss: (String) -> Unit = {},
    onAction: (InAppNotification) -> Unit = {},
    onSecondaryAction: (InAppNotification) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (notifications.isEmpty()) return
    val visible = notifications.takeLast(3)
    val exitingIds = remember { mutableStateOf(setOf<String>()) }
    var viewer by remember { mutableStateOf<InAppNotification?>(null) }

    Column(modifier.fillMaxWidth().padding(top = 8.dp, start = 12.dp, end = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        visible.forEachIndexed { i, n ->
            val isTop = i == visible.lastIndex
            val depth = visible.lastIndex - i
            val theme = themeFor(n.accent)
            val exiting = exitingIds.value.contains(n.id)

            val dismiss = {
                exitingIds.value = exitingIds.value + n.id
                // animação de saída ~220ms
                kotlinx.coroutines.GlobalScope.launch {
                    delay(220); exitingIds.value = exitingIds.value - n.id; onDismiss(n.id)
                }
            }

            Column(
                Modifier.fillMaxWidth(0.95f)
                    .graphicsLayer {
                        translationY = (if (isTop) 0f else -depth * 10f).dp.toPx()
                        scaleX = 1f - depth * 0.04f; scaleY = scaleX
                        alpha = if (isTop) 1f else 0.72f - depth * 0.08f
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF121218).copy(alpha = 0.95f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .then(
                        if (isTop && n.type != InAppNotificationType.PK_INVITE && !exiting) Modifier.clickable { dismiss(); onAction(n) }
                        else Modifier
                    )
            ) {
                // hairline gradiente no topo
                Box(Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(theme.ringColors)))
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    // avatar com anel gradiente + badge logo
                    Box(
                        Modifier.size(64.dp).clip(CircleShape)
                            .background(Brush.sweepGradient(theme.ringColors)).padding(2.dp)
                            .clip(CircleShape).background(Color.Black)
                            .clickable { viewer = n },
                        contentAlignment = Alignment.Center
                    ) {
                        if (n.avatar.isNotEmpty()) {
                            AsyncImage(model = n.avatar, contentDescription = n.name, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        } else {
                            Box(Modifier.fillMaxSize().background(Color(0xFF27272A)), contentAlignment = Alignment.Center) {
                                Text(n.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        // badge quadrado app
                        Box(Modifier.align(Alignment.BottomEnd).size(18.dp).clip(RoundedCornerShape(5.dp)).background(Color.Black).border(1.dp, Color.Black.copy(alpha = 0.6f), RoundedCornerShape(5.dp)))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(n.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(n.message, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1)
                    }
                    CloseIcon(Modifier.size(16.dp).clickable { dismiss() }, tint = Color.White.copy(alpha = 0.5f))
                }
                // ações
                Row(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(theme.actionBrush)
                            .clickable { dismiss(); onAction(n) }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(n.actionLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (n.secondaryLabel != null) {
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.06f))
                                .clickable { dismiss(); onSecondaryAction(n) }.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(n.secondaryLabel ?: "", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                // Barra de progresso + auto-dismiss de TODOS os tipos (inclusive
                // "AO VIVO"): nenhuma notificação pode ficar presa na tela.
                if (isTop) {
                    var progress by remember(n.id) { mutableStateOf(0f) }
                    LaunchedEffect(n.id) {
                        val start = System.currentTimeMillis()
                        while (true) {
                            val p = ((System.currentTimeMillis() - start).toFloat() / AUTO_DISMISS_MS).coerceIn(0f, 1f)
                            progress = p
                            if (p >= 1f) { dismiss(); break }
                            delay(50)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color.White.copy(alpha = 0.05f))) {
                        Box(Modifier.fillMaxWidth(progress).height(2.dp).background(Brush.horizontalGradient(theme.ringColors)))
                    }
                }
            }
        }
        val extra = notifications.size - visible.size
        if (extra > 0) {
            Box(Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.7f)).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(trRaw("+$extra mais"), color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // visualizador de foto — fecha sozinho para não prender a tela
    LaunchedEffect(viewer) {
        if (viewer != null) { kotlinx.coroutines.delay(6000); viewer = null }
    }
    viewer?.let { n ->
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.95f)).clickable { viewer = null }, contentAlignment = Alignment.Center) {
            CloseIcon(Modifier.align(Alignment.TopEnd).padding(16.dp).size(24.dp).clickable { viewer = null }, tint = Color.White)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(model = n.avatar.ifEmpty { null }, contentDescription = n.name, modifier = Modifier.sizeIn(maxWidth = 320.dp, maxHeight = 400.dp).clip(RoundedCornerShape(24.dp)), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(20.dp))
                Text(n.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(n.message, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}
