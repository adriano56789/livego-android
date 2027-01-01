package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/** Réplica de components/live/HostNoticePlaque.tsx — plaquinha de aviso do host (gradiente âmbar→rosa→roxo). */
data class HostNoticeState(
    val active: Boolean = false,
    val text: String = "",
    val hostName: String = "",
    val hostAvatar: String = "",
)

@Composable
fun HostNoticePlaque(
    notice: HostNoticeState?,
    pulse: Int = 0,
    showTitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (notice == null || !notice.active || notice.text.isEmpty()) return
    val hostName = notice.hostName.ifEmpty { "Host" }

    // Web: `key={host-notice-${pulse}}` + classe CSS host-notice-in →
    // remonta a plaquinha a cada reprise e anima a entrada (fade + slide).
    var appeared by remember(pulse) { mutableStateOf(false) }
    LaunchedEffect(pulse) { appeared = true }
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(260),
        label = "hostNoticeAlpha",
    )
    val slide by animateDpAsState(
        targetValue = if (appeared) 0.dp else 12.dp,
        animationSpec = tween(260),
        label = "hostNoticeSlide",
    )

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)
            .graphicsLayer { this.alpha = alpha; translationY = slide.toPx() },
    ) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFA855F7))))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (showTitle) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notice.hostAvatar.isNotEmpty()) {
                        AsyncImage(model = notice.hostAvatar, contentDescription = hostName, modifier = Modifier.size(28.dp).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape), contentScale = ContentScale.Crop)
                    } else {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                            Text(hostName.firstOrNull()?.uppercase() ?: "H", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(hostName, color = Color.White.copy(alpha = 0.95f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Spacer(Modifier.weight(1f))
                    Text(trRaw("AVISO"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.3f)).padding(horizontal = 8.dp, vertical = 2.dp))
                }
                Spacer(Modifier.height(6.dp))
            }
            Text(notice.text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
