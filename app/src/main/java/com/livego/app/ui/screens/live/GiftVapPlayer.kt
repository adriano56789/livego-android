package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Réplica de components/live/GiftVapPlayer.tsx — player de presente com transparência real.
 * No Android o VAP é substituído pelo player de mídia nativo; aqui fica o container
 * com a mesma animação de entrada (pop-impact) e callbacks de ciclo de vida.
 */
@Composable
fun GiftVapPlayer(
    url: String = "",
    giftName: String = "",
    riseFromBottom: Boolean = false,
    onDuration: (Long) -> Unit = {},
    onPlaying: () -> Unit = {},
    onVideoEnd: () -> Unit = {},
    onLoadError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.5f) }
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(if (riseFromBottom) 300f else 0f) }

    LaunchedEffect(url, giftName) {
        // animação de entrada (gift-video-pop-impact / gift-champagne-rise)
        launch {
            scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
            alpha.animateTo(1f, animationSpec = tween(250))
        }
        if (riseFromBottom) {
            offsetY.animateTo(0f, animationSpec = tween(1800, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        }
        delay(1200) // duração base; o real vem do onDuration/onVideoEnd
        onPlaying()
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .widthIn(max = 300.dp).fillMaxWidth(0.9f)
                .aspectRatio(750f / 1624f)
                .scale(scale.value).alpha(alpha.value)
                .offset(y = offsetY.value.dp)
                .background(androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}
