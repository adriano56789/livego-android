package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Réplica de components/live/GiftLottiePlayer.tsx — player Lottie de presente.
 * No Android usa o renderer de animação nativo; aqui o container com pop-impact.
 */
@Composable
fun GiftLottiePlayer(
    url: String = "",
    giftName: String = "",
    onDuration: (Long) -> Unit = {},
    onPlaying: () -> Unit = {},
    onVideoEnd: () -> Unit = {},
    onLoadError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.5f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(url) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(250))
        delay(1200)
        onPlaying()
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxSize(0.85f)
                .scale(scale.value).alpha(alpha.value)
                .background(Color.Transparent)
        )
    }
}
