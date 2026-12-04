package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Réplica de components/live/GiftAnimationOverlay.tsx — banner de presente sobre a live. */
data class GiftUser(val id: String = "", val name: String = "", val avatarUrl: String = "")
data class GiftInfo(val id: String = "", val name: String = "", val icon: String = "", val price: Int = 0)

@Composable
fun GiftAnimationOverlay(
    giftPayload: GiftPayload? = null,
    giftName: String = "",
    fromUserName: String = "",
    quantity: Int = 1,
    onAnimationEnd: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(giftName, fromUserName) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(250))
        delay(1500)
        alpha.animateTo(0f, animationSpec = tween(300))
        delay(300)
        onAnimationEnd(0L)
    }

    Box(modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier.scale(scale.value).alpha(alpha.value)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ícone do presente
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                GiftSvgHelper.GiftIconFor(giftName.ifEmpty { giftPayload?.giftName ?: "" }, Modifier.size(40.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "${fromUserName.ifEmpty { giftPayload?.fromUserName ?: "" }} enviou",
                    color = Color(0xFFD1D5DB), fontSize = 12.sp
                )
                Text(
                    "${giftName.ifEmpty { giftPayload?.giftName ?: "Presente" }}${if (quantity > 1) " ×$quantity" else ""}",
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
