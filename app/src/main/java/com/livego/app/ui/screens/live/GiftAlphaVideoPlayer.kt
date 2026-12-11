package com.livego.app.ui.screens.live

import android.opengl.GLSurfaceView
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.livego.app.services.vap.VapGiftSpec
import com.livego.app.services.vap.VapGlRenderer
import com.livego.app.services.vap.getGiftVapSpec
import kotlinx.coroutines.launch

@Composable
fun GiftAlphaVideoPlayer(
    url: String = "",
    giftName: String = "",
    onDuration: (Long) -> Unit = {},
    onVideoEnd: () -> Unit = {},
    onLoadError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec: VapGiftSpec = remember(giftName) {
        if (giftName.isBlank()) com.livego.app.services.vap.GIFT_VAP_STANDARD
        else getGiftVapSpec(giftName)
    }

    val scale = remember { Animatable(0.35f) }
    val alpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val renderer = remember(url, giftName) {
        VapGlRenderer(
            context = context,
            spec = spec,
            videoUrl = url,
            onDuration = { dur ->
                onDuration(dur)
                scope.launch {
                    scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
                    alpha.animateTo(1f, animationSpec = tween(300))
                }
            },
            onVideoEnd = onVideoEnd,
            onLoadError = onLoadError,
        )
    }

    DisposableEffect(renderer) {
        onDispose { renderer.release() }
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    renderer.attach(this)
                }
            },
            modifier = Modifier
                .fillMaxHeight(0.72f)
                .fillMaxWidth(0.9f)
                .aspectRatio(spec.w.toFloat() / spec.h.toFloat())
                .scale(scale.value)
                .alpha(alpha.value),
        )
    }
}
