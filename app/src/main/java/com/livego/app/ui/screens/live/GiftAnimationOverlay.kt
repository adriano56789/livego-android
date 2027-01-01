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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/** Réplica de components/live/GiftAnimationOverlay.tsx — banner de presente sobre a live. */
data class GiftUser(val id: String = "", val name: String = "", val avatarUrl: String = "", val level: Int = 1)
data class GiftInfo(val id: String = "", val name: String = "", val icon: String = "", val price: Int = 0, val category: String = "", val animationUrl: String = "")

@Composable
fun GiftAnimationOverlay(
    giftPayload: GiftPayload? = null,
    giftName: String = "",
    fromUserName: String = "",
    quantity: Int = 1,
    onAnimationEnd: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val resolvedName = giftName.ifEmpty { giftPayload?.giftName ?: trRaw("Presente") }
    val resolvedSender = fromUserName.ifEmpty { giftPayload?.fromUserName ?: "" }
    val resolvedAvatar = ""
    val resolvedQty = quantity.coerceAtLeast(1)
    val icon = ""
    val isPremium = false

    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(resolvedName, resolvedSender, resolvedQty) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(250))
        delay(4800)
        alpha.animateTo(0f, animationSpec = tween(300))
        delay(300)
        onAnimationEnd(0L)
    }

    Box(modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .background(
                    if (isPremium) Color(0xCC1E1B4B) else Color.Black.copy(alpha = 0.8f),
                    RoundedCornerShape(50)
                )
                .border(
                    if (isPremium) 1.dp else 1.dp,
                    if (isPremium) Color(0x80FACC15) else Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // avatar do remetente
            Box(Modifier.size(40.dp).clip(CircleShape).border(
                if (isPremium) 2.dp else 1.dp,
                if (isPremium) Color(0xFFFACC15) else Color(0xFF4B5563),
                CircleShape
            ), contentAlignment = Alignment.Center) {
                if (resolvedAvatar.isNotBlank()) {
                    AsyncImage(
                        model = resolvedAvatar,
                        contentDescription = resolvedSender,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(resolvedSender.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    resolvedSender.ifBlank { trRaw("Usuário") },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    trRaw("enviou ${resolvedName}"),
                    color = Color(0xFFD4D4D8),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.width(12.dp))
            // ícone do presente
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                GiftSvgHelper.GiftIconFor(resolvedName, Modifier.size(40.dp))
            }
            Spacer(Modifier.width(8.dp))
            // multiplicador
            Text(
                trRaw("x$resolvedQty"),
                color = Color(0xFFFACC15),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic
            )
        }
    }
}