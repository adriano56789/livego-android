package com.livego.app.ui.screens.ui

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.min

/** Réplica de components/ui/Progress.tsx — Progress + CircularProgress. */

enum class ProgressSize { Sm, Md, Lg }
enum class ProgressColor { Purple, Green, Blue, Red }

private fun progressColor(c: ProgressColor) = when (c) {
    ProgressColor.Purple -> Color(0xFF9333EA)
    ProgressColor.Green -> Color(0xFF16A34A)
    ProgressColor.Blue -> Color(0xFF2563EB)
    ProgressColor.Red -> Color(0xFFDC2626)
}

@Composable
fun UiProgress(
    value: Float,
    modifier: Modifier = Modifier,
    max: Float = 100f,
    size: ProgressSize = ProgressSize.Md,
    color: ProgressColor = ProgressColor.Purple,
    showLabel: Boolean = false,
) {
    val pct = min(value / max, 1f)
    val h = when (size) { ProgressSize.Sm -> 4.dp; ProgressSize.Md -> 8.dp; ProgressSize.Lg -> 12.dp }
    Column(modifier.fillMaxWidth()) {
        if (showLabel) {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
                Text(trRaw("Progresso"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                Text("${(pct * 100).toInt()}%", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            }
        }
        Box(Modifier.fillMaxWidth().height(h).clip(RoundedCornerShape(999.dp)).background(Color(0xFF374151))) {
            Box(Modifier.fillMaxWidth(pct).height(h).clip(RoundedCornerShape(999.dp)).background(progressColor(color)))
        }
    }
}

@Composable
fun CircularProgress(
    value: Float,
    modifier: Modifier = Modifier,
    max: Float = 100f,
    size: ProgressSize = ProgressSize.Md,
    color: ProgressColor = ProgressColor.Purple,
    showLabel: Boolean = false,
) {
    val pct = min(value / max, 1f)
    val dim = when (size) { ProgressSize.Sm -> 32.dp; ProgressSize.Md -> 48.dp; ProgressSize.Lg -> 64.dp }
    Box(modifier.size(dim), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth()) {
            val stroke = dim.toPx() * 0.09f
            val radius = (dim.toPx() - stroke) / 2
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(dim.toPx() - stroke, dim.toPx() - stroke)
            // fundo
            drawArc(Color(0xFF374151), -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            // progresso
            drawArc(progressColor(color), -90f, 360f * pct, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        if (showLabel) {
            Text("${(pct * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
        }
    }
}
