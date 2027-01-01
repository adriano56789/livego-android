package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/** Réplica de components/live/JoinEffectOverlay.tsx — faixa de entrada do usuário (efeito VAP). */
@Composable
fun JoinEffectOverlay(
    userName: String = "",
    avatarUrl: String = "",
    onEnd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // animação pop 1.4s (join-effect-pop do web)
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(300))
        delay(1400)
        alpha.animateTo(0f, animationSpec = tween(400))
        onEnd()
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier.padding(bottom = 96.dp)
                .widthIn(max = 320.dp).fillMaxWidth(0.9f)
                .aspectRatio(750f / 200f)
                .scale(scale.value).alpha(alpha.value)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (avatarUrl.isNotEmpty()) {
                AsyncImage(model = avatarUrl, contentDescription = null, modifier = Modifier.size(56.dp).clip(androidx.compose.foundation.shape.CircleShape))
                Spacer(Modifier.width(12.dp))
            }
            Text(
                trRaw("$userName entrou na live"),
                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
            )
        }
    }
}
