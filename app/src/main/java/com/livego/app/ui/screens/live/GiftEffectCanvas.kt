package com.livego.app.ui.screens.live

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    var x: Float, var y: Float, var vx: Float, var vy: Float,
    var size: Float, var color: Color, var alpha: Float,
    var life: Int, var maxLife: Int, val type: Int, // 0 circle, 1 star, 2 sparkle
)

/** Réplica de components/live/GiftEffectCanvas.tsx — explosão de partículas neon por categoria. */
@Composable
fun GiftEffectCanvas(
    category: String = "",
    modifier: Modifier = Modifier,
) {
    val colors = when (category) {
        "Luxo" -> listOf(Color(0xFFFFD700), Color(0xFFFDB931), Color(0xFFFFFACD), Color(0xFFDAA520), Color.White)
        "VIP" -> listOf(Color(0xFFFF00FF), Color(0xFFBC13FE), Color(0xFF00FFFF), Color(0xFFE0AAFF), Color(0xFFF0ABFC))
        "Entrada" -> listOf(Color(0xFFFF4500), Color(0xFFFF6347), Color(0xFFFFD700), Color.White)
        "Efeito" -> listOf(Color(0xFFFF1493), Color(0xFF00BFFF), Color(0xFFFFD700), Color.White, Color(0xFFFF69B4))
        else -> listOf(Color(0xFFFF0099), Color(0xFF493240), Color(0xFFFF00CC), Color(0xFF9900FF), Color.White, Color(0xFF00FFFF))
    }

    val particles = remember(category) {
        val rand = Random.Default
        List(150) {
            val speed = rand.nextFloat() * 15f + 5f
            val angle = rand.nextFloat() * Math.PI.toFloat() * 2f
            val typeRand = rand.nextFloat()
            Particle(
                x = 0f, y = 0f,
                vx = cos(angle) * speed * (rand.nextFloat() * 0.8f + 0.2f),
                vy = sin(angle) * speed * (rand.nextFloat() * 0.8f + 0.2f),
                size = rand.nextFloat() * 6f + 2f,
                color = colors.random(),
                alpha = 1f,
                life = 0,
                maxLife = (rand.nextFloat() * 60f + 40f).toInt(),
                type = if (typeRand > 0.9f) 1 else if (typeRand > 0.7f) 2 else 0
            )
        }.toMutableList()
    }

    val progress = rememberInfiniteTransition(label = "giftFx")
    val frame by progress.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "giftFxFrame"
    )

    Canvas(modifier.fillMaxSize()) {
        val t = frame * 100f // frames simulados
        val cx = size.width / 2f
        val cy = size.height / 2f
        particles.forEach { p ->
            // posição inicial no centro na primeira avaliação
            if (p.life == 0 && p.x == 0f && p.y == 0f) { p.x = cx; p.y = cy }
            val frameIdx = (t + p.maxLife).toInt()
            // avança física uma vez por frame real — usamos frame como relógio
            p.x += p.vx * 0.016f * 60f * 0.016f
            p.y += p.vy * 0.016f * 60f * 0.016f
            p.vx *= 0.92f; p.vy *= 0.92f; p.vy += 0.15f
            p.life++
            if (p.life > p.maxLife - 20) p.alpha -= 0.05f
            if (p.alpha <= 0f) return@forEach

            drawParticle(p)
        }
    }
}

private fun DrawScope.drawParticle(p: Particle) {
    val alpha = p.alpha.coerceIn(0f, 1f)
    when (p.type) {
        0 -> drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(p.x, p.y))
        1 -> {
            // estrela 5 pontas
            val spikes = 5
            val outer = p.size * 2f
            val inner = p.size
            val rot = Math.PI.toFloat() / 2f * 3f
            val step = Math.PI.toFloat() / spikes
            val path = androidx.compose.ui.graphics.Path()
            var x = p.x; var y = p.y
            path.moveTo(p.x, p.y - outer)
            for (i in 0 until spikes) {
                val a1 = rot + i * step * 2
                val a2 = a1 + step
                path.lineTo(p.x + cos(a1) * outer, p.y + sin(a1) * outer)
                path.lineTo(p.x + cos(a2) * inner, p.y + sin(a2) * inner)
            }
            path.close()
            drawPath(path, color = p.color.copy(alpha = alpha))
        }
        else -> {
            // cruz de brilho (sparkle)
            drawRect(color = p.color.copy(alpha = alpha), topLeft = Offset(p.x - p.size, p.y - p.size / 4f), size = androidx.compose.ui.geometry.Size(p.size * 2f, p.size / 2f))
            drawRect(color = p.color.copy(alpha = alpha), topLeft = Offset(p.x - p.size / 4f, p.y - p.size), size = androidx.compose.ui.geometry.Size(p.size / 2f, p.size * 2f))
        }
    }
}
