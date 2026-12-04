package com.livego.app.ui.screens.live

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Réplica de components/live/ClubCrestIcon.tsx — escudo listrado borda dourada. */
@Composable
fun ClubCrestIcon(modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val gold = Color(0xFFFBBF24)
        val black = Color(0xFF111111)
        val white = Color.White

        // escudo
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.083f)
            lineTo(w * 0.8125f, h * 0.1875f)
            lineTo(w * 0.8125f, h * 0.479f)
            cubicTo(w * 0.8125f, h * 0.7f, w * 0.658f, h * 0.841f, w * 0.5f, h * 0.896f)
            cubicTo(w * 0.342f, h * 0.841f, w * 0.1875f, h * 0.7f, w * 0.1875f, h * 0.479f)
            lineTo(w * 0.1875f, h * 0.1875f)
            close()
        }
        drawPath(shield, black)
        drawPath(shield, gold, style = Stroke(width = w * 0.05f))

        // metade branca esquerda
        val half = Path().apply {
            moveTo(w * 0.5f, h * 0.125f)
            lineTo(w * 0.758f, h * 0.2f)
            lineTo(w * 0.758f, h * 0.458f)
            cubicTo(w * 0.758f, h * 0.633f, w * 0.633f, h * 0.758f, w * 0.5f, h * 0.8125f)
            lineTo(w * 0.5f, h * 0.125f)
            close()
        }
        drawPath(half, white)

        // listras pretas
        drawRect(black, topLeft = Offset(w * 0.55f, h * 0.217f), size = Size(w * 0.05f, h * 0.55f))
        drawRect(black, topLeft = Offset(w * 0.658f, h * 0.242f), size = Size(w * 0.05f, h * 0.45f))

        // bola/estrela dourada
        drawCircle(gold, radius = w * 0.075f, center = Offset(w * 0.333f, h * 0.342f))
    }
}
