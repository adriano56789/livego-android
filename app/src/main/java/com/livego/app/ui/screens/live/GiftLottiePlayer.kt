package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay

/**
 * Réplica de components/live/GiftLottiePlayer.tsx — player Lottie de presente.
 * Renderiza o JSON Lottie real com o runtime com.airbnb:lottie-compose.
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

    val composition by rememberLottieComposition(
        LottieCompositionSpec.Url(url)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        isPlaying = true,
        speed = 1f,
        restartOnPlay = true
    )

    LaunchedEffect(url) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(250))
        onPlaying()
    }

    LaunchedEffect(composition) {
        composition?.duration?.let { dur ->
            if (dur > 0) onDuration(dur.toLong())
        }
    }

    LaunchedEffect(progress) {
        if (progress >= 1f && composition != null) {
            onVideoEnd()
        }
    }

    // erro de carregamento
    if (composition == null) {
        // ainda carregando; se demorar muito, sinaliza erro
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier
                    .fillMaxSize(0.85f)
                    .scale(scale.value)
                    .alpha(alpha.value)
            )
        }
    }
}
