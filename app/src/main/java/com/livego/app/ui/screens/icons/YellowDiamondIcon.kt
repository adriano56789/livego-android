package com.livego.app.ui.screens.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Réplica de components/icons/YellowDiamondIcon.tsx — diamante amarelo facetado. */
@Composable
fun YellowDiamondIcon(modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        val s = size.width
        val gold = Color(0xFFFBBF24); val bronze = Color(0xFFB45309)
        // corpo
        val body = Path().apply {
            moveTo(s * 0.25f, s * 0.167f); lineTo(s * 0.083f, s * 0.375f); lineTo(s * 0.5f, s * 0.875f)
            lineTo(s * 0.917f, s * 0.375f); lineTo(s * 0.75f, s * 0.167f); lineTo(s * 0.25f, s * 0.167f); close()
        }
        drawPath(body, gold)
        // linhas de facet
        val st = Stroke(width = s * 0.0625f, join = StrokeJoin.Round)
        drawLine(bronze, androidx.compose.ui.geometry.Offset(0f, s * 0.375f), androidx.compose.ui.geometry.Offset(s, s * 0.375f), strokeWidth = s * 0.0625f)
        drawLine(bronze, androidx.compose.ui.geometry.Offset(s / 2, s * 0.875f), androidx.compose.ui.geometry.Offset(s * 0.292f, s * 0.375f), strokeWidth = s * 0.0625f)
        drawLine(bronze, androidx.compose.ui.geometry.Offset(s / 2, s * 0.875f), androidx.compose.ui.geometry.Offset(s * 0.708f, s * 0.375f), strokeWidth = s * 0.0625f)
        drawPath(Path().apply {
            moveTo(s * 0.25f, s * 0.167f); lineTo(s * 0.5f, s * 0.375f); lineTo(s * 0.75f, s * 0.167f)
        }, bronze, style = st)
    }
}
