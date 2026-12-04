package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Réplica de components/live/GateTransitionOverlay.tsx — portão de entrada/saída da live. */
@Composable
fun GateTransitionOverlay(
    phase: String = "enter", // "enter" | "exit"
    onCovered: () -> Unit = {},
    onFinished: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isExit = phase == "exit"
    // progresso 0→1 das folhas
    val progress = remember { Animatable(0f) }
    LaunchedEffect(phase) {
        progress.snapTo(0f)
        progress.animateTo(
            1f,
            animationSpec = tween(durationMillis = if (isExit) 1600 else 1500, easing = FastOutSlowInEasing)
        )
        onFinished()
    }
    LaunchedEffect(phase) {
        if (isExit) {
            delay(800)
            onCovered()
        }
    }
    val p = progress.value

    Box(modifier.fillMaxSize()) {
        // dim
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (isExit) p * 0.85f else (1f - p) * 0.85f)))
        Row(Modifier.fillMaxSize()) {
            // folha esquerda
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .offset(x = 400.dp * (if (isExit) -1f else 1f) * (1f - p) - (if (isExit) 400.dp else 0.dp) * (1f - p))
                    .background(Color(0xFF1C1C1E))
            ) {
                Box(Modifier.fillMaxHeight().width(2.dp).align(androidx.compose.ui.Alignment.CenterEnd).background(Color(0xFF3F3F46)))
            }
            // folha direita
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .offset(x = 400.dp * (if (isExit) 1f else -1f) * (1f - p))
                    .background(Color(0xFF1C1C1E))
            ) {
                Box(Modifier.fillMaxHeight().width(2.dp).align(androidx.compose.ui.Alignment.CenterStart).background(Color(0xFF3F3F46)))
            }
        }
    }
}
