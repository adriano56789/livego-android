package com.livego.app.ui.screens.icons.frames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// Frames 5–9 das réplicas de components/icons/frames/*.tsx.

@Composable
fun FrameCosmicFire(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val rose = Brush.linearGradient(listOf(Color(0xFFFECDD3), Color(0xFFF43F5E), Color(0xFF9F1239)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(rose, radius = s * 0.44f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(rose, radius = s * 0.4f, center = c, style = Stroke(width = s * 0.01f), alpha = 0.5f)
        drawCircle(Color(0xFFFECDD3), radius = s * 0.44f, center = c, style = Stroke(width = s * 0.008f), alpha = 0.4f)
    }
}

@Composable
fun FrameMysticalWings(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val bronze = Brush.linearGradient(listOf(Color(0xFFD4AF37), Color(0xFF8B4513), Color(0xFFCD7F32), Color(0xFF8B4513), Color(0xFFB87333)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(Color(0xFF5C4033), radius = s * 0.46f, center = c, style = Stroke(width = s * 0.02f))
        // dentes da engrenagem
        for (i in 0 until 12) {
            val a = Math.PI / 6 * i
            val x = s / 2 + s * 0.44f * cos(a).toFloat(); val y = s / 2 + s * 0.44f * sin(a).toFloat()
            drawRoundRect(bronze, topLeft = Offset(x - s * 0.06f, y - s * 0.06f), size = Size(s * 0.12f, s * 0.12f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.02f))
        }
        drawCircle(bronze, radius = s * 0.42f, center = c, style = Stroke(width = s * 0.08f))
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.4f), radius = s * 0.4f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.4f), radius = s * 0.44f, center = c, style = Stroke(width = s * 0.01f))
        // rebites
        for (i in 0 until 6) {
            val a = Math.PI / 3 * i + Math.PI / 12
            drawCircle(Color(0xFF78350F), radius = s * 0.02f, center = Offset(s / 2 + s * 0.4f * cos(a).toFloat(), s / 2 + s * 0.4f * sin(a).toFloat()))
        }
    }
}

@Composable
fun FrameOrnateMagenta(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val galaxy = Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF111827)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height); val c = Offset(s / 2, s / 2)
        drawCircle(galaxy, radius = s * 0.44f, center = c, style = Stroke(width = s * 0.08f))
        drawCircle(Color(0xFF60A5FA).copy(alpha = 0.5f), radius = s * 0.46f, center = c, style = Stroke(width = s * 0.01f))
        drawCircle(Color(0xFFA78BFA).copy(alpha = 0.5f), radius = s * 0.42f, center = c, style = Stroke(width = s * 0.01f))
        for (i in 0 until 8) {
            val a = Math.PI / 4 * i
            val x = s / 2 + s * 0.44f * cos(a).toFloat(); val y = s / 2 + s * 0.44f * sin(a).toFloat()
            drawCircle(Color(0xFFDBEAFE), radius = s * 0.02f, center = Offset(x, y))
            drawLine(Color.White, Offset(x - s * 0.04f, y), Offset(x + s * 0.04f, y), strokeWidth = s * 0.005f)
            drawLine(Color.White, Offset(x, y - s * 0.04f), Offset(x, y + s * 0.04f), strokeWidth = s * 0.005f)
        }
        sparkle(Offset(s * 0.2f, s * 0.2f), s * 0.015f, Color.White)
        sparkle(Offset(s * 0.8f, s * 0.3f), s * 0.01f, Color.White)
        sparkle(Offset(s * 0.3f, s * 0.8f), s * 0.015f, Color.White)
    }
}

@Composable
fun FrameRoseGarden(modifier: Modifier = Modifier, iconSize: Dp = 96.dp) {
    val neon = Brush.linearGradient(listOf(Color(0xFF4D9BFF), Color(0xFF9C6BFF), Color(0xFFFF4DDE)))
    Canvas(modifier.size(iconSize)) {
        val s = minOf(size.width, size.height)
        drawRoundRect(neon, topLeft = Offset(s * 0.04f, s * 0.04f), size = Size(s * 0.92f, s * 0.92f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.16f), style = Stroke(width = s * 0.03f))
        drawRoundRect(Color(0xFF4D9BFF), topLeft = Offset(s * 0.12f, s * 0.12f), size = Size(s * 0.76f, s * 0.76f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.1f), style = Stroke(width = s * 0.01f))
        drawRoundRect(Color(0xFF9C6BFF), topLeft = Offset(s * 0.16f, s * 0.16f), size = Size(s * 0.68f, s * 0.68f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.08f), style = Stroke(width = s * 0.01f))
        // cantos sci-fi
        val st = Stroke(width = s * 0.05f, cap = StrokeCap.Round)
        drawPath(Path().apply { moveTo(s * 0.04f, s * 0.2f); lineTo(s * 0.04f, s * 0.16f); cubicTo(s * 0.04f, s * 0.09f, s * 0.09f, s * 0.04f, s * 0.16f, s * 0.04f); lineTo(s * 0.2f, s * 0.04f) }, Color(0xFFFF4DDE), style = st)
        drawPath(Path().apply { moveTo(s * 0.8f, s * 0.04f); lineTo(s * 0.84f, s * 0.04f); cubicTo(s * 0.91f, s * 0.04f, s * 0.96f, s * 0.09f, s * 0.96f, s * 0.16f); lineTo(s * 0.96f, s * 0.2f) }, Color(0xFF4D9BFF), style = st)
        drawPath(Path().apply { moveTo(s * 0.96f, s * 0.8f); lineTo(s * 0.96f, s * 0.84f); cubicTo(s * 0.96f, s * 0.91f, s * 0.91f, s * 0.96f, s * 0.84f, s * 0.96f); lineTo(s * 0.8f, s * 0.96f) }, Color(0xFFFF4DDE), style = st)
        drawPath(Path().apply { moveTo(s * 0.2f, s * 0.96f); lineTo(s * 0.16f, s * 0.96f); cubicTo(s * 0.09f, s * 0.96f, s * 0.04f, s * 0.91f, s * 0.04f, s * 0.84f); lineTo(s * 0.04f, s * 0.8f) }, Color(0xFF4D9BFF), style = st)
    }
}
