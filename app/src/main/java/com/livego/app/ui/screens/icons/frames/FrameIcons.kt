package com.livego.app.ui.screens.icons.frames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// Réplicas de components/icons/frames/*.tsx — viewBox 100×100, default 96dp.
// Frame20275 no web é vídeo VAP (/frames/primavera.mp4); aqui fica o placeholder
// estático (o web também mostra o ícone 20275_bmp.png enquanto o vídeo carrega).

internal fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + r * 0.3f, c.y - r * 0.3f); lineTo(c.x + r, c.y)
        lineTo(c.x + r * 0.3f, c.y + r * 0.3f); lineTo(c.x, c.y + r)
        lineTo(c.x - r * 0.3f, c.y + r * 0.3f); lineTo(c.x - r, c.y)
        lineTo(c.x - r * 0.3f, c.y - r * 0.3f); close()
    }
    drawPath(p, color)
}

@Composable
fun Frame20275(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    Box(modifier.size(iconSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(iconSize)) {
            val s = minOf(size.width, size.height)
            drawCircle(
                Brush.sweepGradient(listOf(Color(0xFFF9A8D4), Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFF472B6))),
                radius = s * 0.44f, center = Offset(s / 2, s / 2), style = Stroke(width = s * 0.04f)
            )
            drawCircle(Color(0xFFFBCFE8).copy(alpha = 0.5f), radius = s * 0.36f, center = Offset(s / 2, s / 2), style = Stroke(width = s * 0.015f))
            for (i in 0 until 5) {
                val a = Math.PI * 2 * i / 5
                val c = Offset(s / 2 + (s * 0.42f * cos(a)).toFloat(), s / 2 + (s * 0.42f * sin(a)).toFloat())
                drawCircle(Color(0xFFF9A8D4), radius = s * 0.03f, center = c)
            }
        }
    }
}

@Composable
fun FrameBaroqueElegance(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val ice = Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFFE0F2FE)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.6f), radius = s * 0.4f, center = c, style = Stroke(width = s * 0.04f))
        drawCircle(ice, radius = s * 0.43f, center = c, style = Stroke(width = s * 0.02f))
        for (i in 0 until 8) {
            val a = Math.PI / 4 * i
            val cx = s / 2 + s * 0.38f * cos(a).toFloat(); val cy = s / 2 + s * 0.38f * sin(a).toFloat()
            val p = Path().apply {
                moveTo(cx - s * 0.03f, cy + s * 0.04f); lineTo(cx, cy - s * 0.06f)
                lineTo(cx + s * 0.03f, cy + s * 0.04f); lineTo(cx, cy + s * 0.08f); close()
            }
            drawPath(p, ice)
            drawLine(Color(0xFFF0F9FF), Offset(cx, cy - s * 0.06f), Offset(cx, cy + s * 0.08f), strokeWidth = s * 0.005f)
        }
        for (i in 0 until 8) {
            val a = Math.PI / 4 * i + Math.PI / 8
            val cx = s / 2 + s * 0.38f * cos(a).toFloat(); val cy = s / 2 + s * 0.38f * sin(a).toFloat()
            val p = Path().apply {
                moveTo(cx - s * 0.02f, cy + s * 0.04f); lineTo(cx, cy + s * 0.01f)
                lineTo(cx + s * 0.02f, cy + s * 0.04f); lineTo(cx, cy + s * 0.06f); close()
            }
            drawPath(p, Color(0xFF7DD3FC).copy(alpha = 0.8f))
        }
    }
}

@Composable
fun FrameBlueCrystal(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val gold = Brush.linearGradient(listOf(Color(0xFFFFF2A8), Color(0xFFFFD363), Color(0xFFC48C24), Color(0xFFFFDB73), Color(0xFFA36B15)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(gold, radius = s * 0.46f, center = c, style = Stroke(width = s * 0.06f, cap = StrokeCap.Round))
        drawCircle(Color(0xFFFFDF73), radius = s * 0.41f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(Color(0xFFFFDF73), radius = s * 0.51f, center = c, style = Stroke(width = s * 0.01f))
        sparkle(Offset(s * 0.18f, s * 0.18f), s * 0.09f, Color.White)
        sparkle(Offset(s * 0.85f, s * 0.27f), s * 0.075f, Color(0xFFFFFBE6))
        sparkle(Offset(s * 0.5f, s * 0.92f), s * 0.105f, Color.White)
    }
}

@Composable
fun FrameCelestialCrown(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val cosmic = Brush.linearGradient(listOf(Color(0xFFC084FC), Color(0xFF3B82F6), Color(0xFF0EA5E9)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(cosmic, radius = s * 0.43f, center = c, style = Stroke(width = s * 0.06f), alpha = 0.3f)
        drawCircle(cosmic, radius = s * 0.43f, center = c, style = Stroke(width = s * 0.04f))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = s * 0.43f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(Color(0xFF818CF8), radius = s * 0.46f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(Color(0xFF38BDF8), radius = s * 0.4f, center = c, style = Stroke(width = s * 0.01f))
        val f = Offset(s / 2, s * 0.07f)
        drawOval(Color.White, topLeft = Offset(f.x - s * 0.1f, f.y - s * 0.02f), size = Size(s * 0.2f, s * 0.04f))
        drawOval(Color.White, topLeft = Offset(f.x - s * 0.02f, f.y - s * 0.1f), size = Size(s * 0.04f, s * 0.2f))
        drawCircle(Color(0xFFE0F2FE), radius = s * 0.04f, center = f)
    }
}

@Composable
fun FrameCopperPearls(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val gold = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFA16207), Color(0xFFFDE047)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height)
        drawRoundRect(gold, topLeft = Offset(s * 0.06f, s * 0.06f), size = Size(s * 0.88f, s * 0.88f), cornerRadius = CornerRadius(s * 0.08f), style = Stroke(width = s * 0.04f))
        drawRoundRect(gold, topLeft = Offset(s * 0.12f, s * 0.12f), size = Size(s * 0.76f, s * 0.76f), cornerRadius = CornerRadius(s * 0.04f), style = Stroke(width = s * 0.01f))
        drawRoundRect(gold, topLeft = Offset(s * 0.18f, s * 0.18f), size = Size(s * 0.64f, s * 0.64f), cornerRadius = CornerRadius(s * 0.02f), style = Stroke(width = s * 0.02f))
        val pts = listOf(0.06f to 0.06f, 0.82f to 0.06f, 0.06f to 0.82f, 0.82f to 0.82f,
            0.44f to 0.02f, 0.44f to 0.86f, 0.02f to 0.44f, 0.86f to 0.44f)
        for ((x, y) in pts) {
            val cx = s * x + s * 0.06f; val cy = s * y + s * 0.06f
            val p = Path().apply {
                moveTo(cx + s * 0.06f, cy); lineTo(cx + s * 0.12f, cy + s * 0.06f)
                lineTo(cx + s * 0.06f, cy + s * 0.12f); lineTo(cx, cy + s * 0.06f); close()
            }
            drawPath(p, Color(0xFF10B981))
            val p2 = Path().apply {
                moveTo(cx + s * 0.06f, cy + s * 0.02f); lineTo(cx + s * 0.1f, cy + s * 0.06f)
                lineTo(cx + s * 0.06f, cy + s * 0.1f); lineTo(cx + s * 0.02f, cy + s * 0.06f); close()
            }
            drawPath(p2, Color(0xFF6EE7B7))
        }
    }
}
