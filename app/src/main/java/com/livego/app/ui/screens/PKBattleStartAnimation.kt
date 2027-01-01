package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Réplica de components/PKBattleStartAnimation.tsx — overlay "VS" ~1.3s de início de PK.
// Animação: duas espadas convergem, flash radial, texto VS gradiente, leve tremor.
@Composable
fun PKBattleStartAnimation(active: Boolean, onDone: () -> Unit = {}, modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        running = true
        delay(1300)
        running = false
        onDone()
    }
    if (!running) return

    // progresso 0→1 em ~1.15s
    val progress = rememberInfiniteTransition(label = "pk").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Restart),
        label = "p"
    ).value

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // fundo preto 45% + tremor
        val shake = if (progress < 0.5f) (progress * 2f - 0.5f) * 8f else (1f - progress * 2f) * 8f
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        // flash radial
        Box(
            Modifier
                .size(256.dp)
                .blur(24.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFF4F4BE).copy(alpha = 0.95f * (1f - progress)), Color(0xFFFBBF24).copy(alpha = 0.55f * (1f - progress)), Color(0xFFF97316).copy(alpha = 0f)),
                        center = androidx.compose.ui.geometry.Offset.Unspecified
                    )
                )
        )
        // espadas ⚔️ convergindo
        Text(
            "⚔️",
            fontSize = 120.sp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp)
                .offset(x = (-120).dp * (1f - progress))
                .alpha(progress)
        )
        Text(
            "⚔️",
            fontSize = 120.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 24.dp)
                .offset(x = (120).dp * (1f - progress))
                .alpha(progress)
        )
        // VS gradiente
        Text(
            trRaw("VS"),
            fontSize = 90.sp,
            fontWeight = FontWeight.Black,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFBBF24), Color(0xFFF97316)))
            ),
            modifier = Modifier
                .scale(0.5f + 0.5f * progress)
                .alpha(progress)
        )
    }
}
