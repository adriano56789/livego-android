package com.livego.app.ui.screens.icons.frames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Réplica de components/icons/frames/FrameNeonFeathers.tsx — dragão dourado + chamas. */
@Composable
fun FrameNeonFeathers(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val gold = Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF78350F)))
    val fire = Brush.linearGradient(listOf(Color(0xFF7F1D1D), Color(0xFFEA580C), Color(0xFFF59E0B), Color(0xFFFDE047)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        // campo circular
        drawCircle(Color(0xFF7F1D1D).copy(alpha = 0.2f), radius = s * 0.41f, center = c, style = Stroke(width = s * 0.04f))
        // anel dourado
        drawCircle(gold, radius = s * 0.415f, center = c, style = Stroke(width = s * 0.028f))
        // borda interna de fogo
        drawCircle(fire, radius = s * 0.385f, center = c, style = Stroke(width = s * 0.012f), alpha = 0.9f)
        // escamas no aro
        for (i in 0 until 15) {
            val a = Math.PI * 2 * i / 15
            val x = s / 2 + s * 0.41f * cos(a).toFloat(); val y = s / 2 + s * 0.41f * sin(a).toFloat()
            drawCircle(Color(0xFFFDE047), radius = s * 0.008f, center = Offset(x, y), alpha = 0.85f)
        }
        // cabeça do dragão (inferior direito ~78,74)
        val hx = s * 0.78f; val hy = s * 0.74f
        val head = Path().apply {
            moveTo(hx - s * 0.06f, hy + s * 0.06f)
            cubicTo(hx - s * 0.08f, hy - s * 0.12f, hx + s * 0.02f, hy - s * 0.16f, hx + s * 0.1f, hy - s * 0.06f)
            cubicTo(hx + s * 0.16f, hy + s * 0.0f, hx + s * 0.14f, hy + s * 0.1f, hx + s * 0.04f, hy + s * 0.14f)
            cubicTo(hx - s * 0.02f, hy + s * 0.16f, hx - s * 0.08f, hy + s * 0.12f, hx - s * 0.06f, hy + s * 0.06f)
            close()
        }
        drawPath(head, gold)
        // focinho
        val snout = Path().apply {
            moveTo(hx + s * 0.08f, hy - s * 0.02f)
            cubicTo(hx + s * 0.14f, hy - s * 0.03f, hx + s * 0.17f, hy, hx + s * 0.18f, hy + s * 0.04f)
            cubicTo(hx + s * 0.18f, hy + s * 0.08f, hx + s * 0.12f, hy + s * 0.09f, hx + s * 0.09f, hy + s * 0.07f)
            close()
        }
        drawPath(snout, gold)
        // olho vermelho
        drawCircle(Color(0xFFEF4444), radius = s * 0.018f, center = Offset(hx + s * 0.03f, hy - s * 0.01f))
        drawCircle(Color(0xFFFDE047), radius = s * 0.007f, center = Offset(hx + s * 0.035f, hy - s * 0.008f))
        // chifre
        val horn = Path().apply {
            moveTo(hx - s * 0.02f, hy - s * 0.08f)
            cubicTo(hx - s * 0.08f, hy - s * 0.2f, hx - s * 0.22f, hy - s * 0.26f, hx - s * 0.2f, hy - s * 0.34f)
            cubicTo(hx - s * 0.14f, hy - s * 0.26f, hx - s * 0.04f, hy - s * 0.18f, hx + s * 0.02f, hy - s * 0.08f)
            close()
        }
        drawPath(horn, gold)
        // boca/fogo
        val maw = Path().apply {
            moveTo(hx + s * 0.09f, hy + s * 0.07f)
            cubicTo(hx + s * 0.13f, hy + s * 0.08f, hx + s * 0.14f, hy + s * 0.12f, hx + s * 0.12f, hy + s * 0.14f)
            cubicTo(hx + s * 0.06f, hy + s * 0.14f, hx + s * 0.04f, hy + s * 0.1f, hx + s * 0.09f, hy + s * 0.07f)
            close()
        }
        drawPath(maw, Color(0xFF5F1603))
        // sopro de fogo
        val breath = Path().apply {
            moveTo(hx + s * 0.14f, hy + s * 0.1f)
            cubicTo(hx + s * 0.2f, hy - s * 0.02f, hx + s * 0.3f, hy - s * 0.04f, hx + s * 0.36f, hy + s * 0.02f)
            cubicTo(hx + s * 0.4f, hy + s * 0.08f, hx + s * 0.3f, hy + s * 0.18f, hx + s * 0.14f, hy + s * 0.12f)
            close()
        }
        drawPath(breath, fire)
        // garra inferior esquerda
        val claw = Path().apply {
            moveTo(s * 0.2f, s * 0.78f)
            cubicTo(s * 0.16f, s * 0.7f, s * 0.08f, s * 0.72f, s * 0.06f, s * 0.78f)
            cubicTo(s * 0.04f, s * 0.82f, s * 0.14f, s * 0.84f, s * 0.2f, s * 0.78f)
            close()
        }
        drawPath(claw, gold)
    }
}
