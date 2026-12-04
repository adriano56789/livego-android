package com.livego.app.ui.screens.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Réplica de components/icons/NeonMenuIcons.tsx — ícones neon em caixa 48×48
 * com gradiente + glow. NeonWalletIcon já existe em WebIcons.kt.
 */
@Composable
private fun NeonBase(
    colorFrom: Color, colorTo: Color, glowColor: Color,
    modifier: Modifier = Modifier, content: @Composable () -> Unit,
) {
    Box(modifier.size(48.dp)) {
        // glow
        Box(Modifier.align(Alignment.Center).size(36.dp).clip(RoundedCornerShape(10.dp)).background(glowColor.copy(alpha = 0.4f)))
        // caixa gradiente
        Box(
            Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(colorFrom, colorTo)))
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
fun NeonStoreIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF3B82F6), Color(0xFF1E40AF), Color(0xFF3B82F6), modifier) {
    NeonGlyph.Store(Modifier.size(24.dp))
}

@Composable
fun NeonRankIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFFEAB308), Color(0xFFA16207), Color(0xFFEAB308), modifier) {
    NeonGlyph.Star(Modifier.size(24.dp))
}

@Composable
fun NeonFansIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF10B981), Color(0xFF047857), Color(0xFF10B981), modifier) {
    NeonGlyph.Fans(Modifier.size(24.dp))
}

@Composable
fun NeonBlockIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFFEF4444), Color(0xFF991B1B), Color(0xFFEF4444), modifier) {
    NeonGlyph.Block(Modifier.size(24.dp))
}

@Composable
fun NeonShieldIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color(0xFF8B5CF6), modifier) {
    NeonGlyph.Shield(Modifier.size(24.dp))
}

@Composable
fun NeonSupportIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF06B6D4), Color(0xFF155E75), Color(0xFF06B6D4), modifier) {
    NeonGlyph.Support(Modifier.size(24.dp))
}

@Composable
fun NeonMessageIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF374151), Color(0xFF111827), Color(0xFF374151), modifier) {
    NeonGlyph.Message(Modifier.size(24.dp))
}

@Composable
fun NeonFAQIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF374151), Color(0xFF111827), Color(0xFF374151), modifier) {
    NeonGlyph.FAQ(Modifier.size(24.dp))
}

@Composable
fun NeonSettingsIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFF374151), Color(0xFF111827), Color(0xFF374151), modifier) {
    NeonGlyph.Settings(Modifier.size(24.dp))
}

@Composable
fun NeonAdminIcon(modifier: Modifier = Modifier) = NeonBase(Color(0xFFFBBF24), Color(0xFFB45309), Color(0xFFFBBF24), modifier) {
    NeonGlyph.Admin(Modifier.size(24.dp))
}

/** Glifos brancos (stroke) dos ícones neon — desenhados em Canvas 24×24. */
private object NeonGlyph {
    @Composable private fun Glyph(modifier: Modifier, draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
        Canvas(modifier, onDraw = draw)
    }
    private val W = Color.White

    @Composable fun Store(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(s * 0f, s * 0f); lineTo(s, s * 0f); lineTo(s * 0.875f, s * 0.458f); lineTo(s * 0.125f, s * 0.458f); close()
        }
        drawPath(p, W, style = st)
        drawLine(W, Offset(0f, s * 0.125f), Offset(s, s * 0.125f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(s * 0.875f, s * 0.458f); lineTo(s * 0.875f, s * 0.708f)
            cubicTo(s * 0.875f, s * 0.742f, s * 0.85f, s * 0.77f, s * 0.82f, s * 0.77f)
            lineTo(s * 0.18f, s * 0.77f); cubicTo(s * 0.15f, s * 0.77f, s * 0.125f, s * 0.742f, s * 0.125f, s * 0.708f)
            lineTo(s * 0.125f, s * 0.458f); close()
        }, W, style = st)
        drawLine(W, Offset(s * 0.5f, s * 0.458f), Offset(s * 0.5f, s), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
    }

    @Composable fun Star(m: Modifier) = Glyph(m) {
        val s = size.width; val cx = s / 2; val cy = s / 2; val R = s * 0.42f; val r = s * 0.17f
        val p = Path()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) R else r
            val a = Math.PI / 180.0 * (i * 36.0 - 90.0)
            val x = cx + rad * kotlin.math.cos(a).toFloat(); val y = cy + rad * kotlin.math.sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, W.copy(alpha = 0.2f))
        drawPath(p, W, style = Stroke(width = s * 0.083f, join = StrokeJoin.Round))
    }

    @Composable fun Fans(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f, cap = StrokeCap.Round)
        drawCircle(W, s * 0.125f, Offset(s * 0.375f, s * 0.125f), style = st)
        drawArc(W, -90f, 180f, false, Offset(s * 0.208f, s * 0.208f), androidx.compose.ui.geometry.Size(s * 0.333f, s * 0.333f), style = st)
        drawArc(W, 90f, 180f, false, Offset(s * 0.458f, s * 0.458f), androidx.compose.ui.geometry.Size(s * 0.333f, s * 0.333f), style = st)
        drawPath(Path().apply { moveTo(s * 0.708f, s * 0.875f); lineTo(s * 0.708f, s * 0.792f); cubicTo(s * 0.708f, s * 0.71f, s * 0.65f, s * 0.63f, s * 0.54f, s * 0.63f); lineTo(s * 0.46f, s * 0.63f) }, W, style = st)
        drawArc(W, -60f, 120f, false, Offset(s * 0.6f, s * 0.4f), androidx.compose.ui.geometry.Size(s * 0.25f, s * 0.25f), style = st)
    }

    @Composable fun Block(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f)
        drawCircle(W, s * 0.417f, Offset(s / 2, s / 2), style = st)
        drawLine(W, Offset(s * 0.2f, s * 0.2f), Offset(s * 0.8f, s * 0.8f), strokeWidth = s * 0.083f)
    }

    @Composable fun Shield(m: Modifier) = Glyph(m) {
        val s = size.width; val p = Path().apply {
            moveTo(s / 2, s * 0.083f); cubicTo(s * 0.83f, s * 0.25f, s, s * 0.5f, s, s * 0.5f)
            lineTo(s, s * 0.208f); lineTo(s / 2, s * 0.083f); lineTo(0f, s * 0.208f); lineTo(0f, s * 0.5f)
            cubicTo(0f, s * 0.5f, s * 0.17f, s * 0.75f, s / 2, s * 0.917f); close()
        }
        drawPath(p, W, style = Stroke(width = s * 0.083f, join = StrokeJoin.Round))
    }

    @Composable fun Support(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawArc(W, 180f, 180f, false, Offset(s * 0.125f, s * 0.25f), androidx.compose.ui.geometry.Size(s * 0.75f, s * 0.5f), style = st)
        drawRect(W, topLeft = Offset(s * 0.79f, s * 0.625f), size = androidx.compose.ui.geometry.Size(s * 0.21f, s * 0.375f), style = st)
        drawRect(W, topLeft = Offset(0f, s * 0.625f), size = androidx.compose.ui.geometry.Size(s * 0.21f, s * 0.375f), style = st)
    }

    @Composable fun Message(m: Modifier) = Glyph(m) {
        val s = size.width; val p = Path().apply {
            moveTo(s * 0.167f, s * 0f); lineTo(s * 0.833f, s * 0f); lineTo(s * 0.833f, s * 0.667f)
            lineTo(s * 0.375f, s * 0.667f); lineTo(s * 0.083f, s); lineTo(s * 0.083f, s * 0.167f); close()
        }
        drawPath(p, W, style = Stroke(width = s * 0.083f, join = StrokeJoin.Round))
    }

    @Composable fun FAQ(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f, cap = StrokeCap.Round)
        drawCircle(W, s * 0.417f, Offset(s / 2, s / 2), style = st)
        drawArc(W, -30f, 240f, false, Offset(s * 0.33f, s * 0.33f), androidx.compose.ui.geometry.Size(s * 0.34f, s * 0.34f), style = st)
        drawLine(W, Offset(s * 0.375f, s * 0.71f), Offset(s * 0.625f, s * 0.71f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
    }

    @Composable fun Settings(m: Modifier) = Glyph(m) {
        val s = size.width
        drawCircle(W, s * 0.25f, Offset(s / 2, s / 2), style = Stroke(width = s * 0.083f))
        for (i in 0 until 8) {
            val a = Math.PI / 180.0 * (i * 45.0)
            drawLine(
                W, Offset(s / 2 + kotlin.math.cos(a).toFloat() * s * 0.38f, s / 2 + kotlin.math.sin(a).toFloat() * s * 0.38f),
                Offset(s / 2 + kotlin.math.cos(a).toFloat() * s * 0.48f, s / 2 + kotlin.math.sin(a).toFloat() * s * 0.48f),
                strokeWidth = s * 0.06f, cap = StrokeCap.Round
            )
        }
    }

    @Composable fun Admin(m: Modifier) = Glyph(m) {
        val s = size.width; val st = Stroke(width = s * 0.083f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(W, Offset(s * 0.125f, s * 0.875f), Offset(s * 0.875f, s * 0.875f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
        drawLine(W, Offset(s * 0.208f, s * 0.875f), Offset(s * 0.208f, s * 0.417f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
        drawLine(W, Offset(s * 0.792f, s * 0.875f), Offset(s * 0.792f, s * 0.417f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
        drawPath(Path().apply { moveTo(s * 0.208f, s * 0.417f); lineTo(s / 2, s * 0.125f); lineTo(s * 0.792f, s * 0.417f) }, W, style = st)
        drawLine(W, Offset(s / 2, s * 0.5f), Offset(s / 2, s * 0.75f), strokeWidth = s * 0.083f, cap = StrokeCap.Round)
    }
}
