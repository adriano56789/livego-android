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
 * Réplica de components/live/GiftAlphaVideoPlayer.tsx — player de animação de
 * presente com canal alpha embutido (side-by-side RGB+Alpha).
 * No Android o frame alpha é processado via MediaCodec/GL; aqui fica o container
 * com a mesma proporção (750×1624) e ciclo de vida de callbacks.
 */
@Composable
fun GiftAlphaVideoPlayer(
    url: String = "",
    onDuration: (Long) -> Unit = {},
    onVideoEnd: () -> Unit = {},
    onLoadError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.35f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(url) {
        // pop-in impact (gift-video-pop-impact)
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        alpha.animateTo(1f, animationSpec = tween(300))
        // duração real viria do metadata do vídeo; aqui simulada
        onDuration(5000)
        delay(5250)
        onVideoEnd()
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxHeight(0.72f).fillMaxWidth(0.9f)
                .aspectRatio(700f / 1624f)
                .scale(scale.value).alpha(alpha.value)
                .background(Color.Transparent)
        )
    }
}
