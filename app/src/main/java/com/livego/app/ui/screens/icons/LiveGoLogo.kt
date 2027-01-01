package com.livego.app.ui.screens.icons

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/icons/LiveGoLogo.tsx — logo "livenza" (play + swooshes + texto). */
@Composable
fun LiveGoLogo(modifier: Modifier = Modifier, fontSize: TextUnit = 40.sp) {
    val purple = listOf(Color(0xFFA04D9C), Color(0xFF4F266A))
    val brush = Brush.linearGradient(purple)

    Box(modifier.size(width = 250.dp, height = 150.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val play = Path().apply {
                moveTo(w * 0.38f, h * 0.1f)
                cubicTo(w * 0.37f, h * 0.09f, w * 0.35f, h * 0.095f, w * 0.35f, h * 0.11f)
                lineTo(w * 0.35f, h * 0.39f)
                cubicTo(w * 0.35f, h * 0.41f, w * 0.37f, h * 0.42f, w * 0.38f, h * 0.41f)
                lineTo(w * 0.53f, h * 0.3f)
                cubicTo(w * 0.55f, h * 0.29f, w * 0.55f, h * 0.26f, w * 0.53f, h * 0.25f)
                close()
            }
            drawPath(play, brush)

            val s1 = Path().apply {
                moveTo(w * 0.597f, h * 0.117f)
                cubicTo(w * 0.594f, h * 0.107f, w * 0.587f, h * 0.104f, w * 0.578f, h * 0.11f)
                cubicTo(w * 0.569f, h * 0.116f, w * 0.566f, h * 0.127f, w * 0.571f, h * 0.137f)
                cubicTo(w * 0.6f, h * 0.18f, w * 0.581f, h * 0.27f, w * 0.542f, h * 0.31f)
                cubicTo(w * 0.503f, h * 0.35f, w * 0.45f, h * 0.34f, w * 0.421f, h * 0.297f)
                cubicTo(w * 0.417f, h * 0.287f, w * 0.41f, h * 0.284f, w * 0.401f, h * 0.29f)
                cubicTo(w * 0.393f, h * 0.296f, w * 0.39f, h * 0.307f, w * 0.395f, h * 0.317f)
                cubicTo(w * 0.43f, h * 0.39f, w * 0.503f, h * 0.43f, w * 0.576f, h * 0.395f)
                cubicTo(w * 0.649f, h * 0.36f, w * 0.672f, h * 0.28f, w * 0.637f, h * 0.217f)
                close()
            }
            drawPath(s1, brush)

            val s2 = Path().apply {
                moveTo(w * 0.662f, h * 0.073f)
                cubicTo(w * 0.659f, h * 0.066f, w * 0.652f, h * 0.063f, w * 0.645f, h * 0.069f)
                cubicTo(w * 0.638f, h * 0.075f, w * 0.636f, h * 0.087f, w * 0.642f, h * 0.094f)
                cubicTo(w * 0.69f, h * 0.17f, w * 0.67f, h * 0.31f, w * 0.6f, h * 0.39f)
                cubicTo(w * 0.53f, h * 0.47f, w * 0.42f, h * 0.45f, w * 0.35f, h * 0.37f)
                cubicTo(w * 0.346f, h * 0.363f, w * 0.339f, h * 0.36f, w * 0.332f, h * 0.366f)
                cubicTo(w * 0.326f, h * 0.372f, w * 0.324f, h * 0.384f, w * 0.33f, h * 0.391f)
                cubicTo(w * 0.38f, h * 0.48f, w * 0.55f, h * 0.52f, w * 0.69f, h * 0.4f)
                cubicTo(w * 0.83f, h * 0.28f, w * 0.85f, h * 0.12f, w * 0.762f, h * 0.02f)
                close()
            }
            drawPath(s2, brush)

            drawCircle(brush, radius = w * 0.016f, center = Offset(w * 0.632f, h * 0.05f))
            drawCircle(brush, radius = w * 0.01f, center = Offset(w * 0.676f, h * 0.08f))
        }
        Text(
            trRaw("livenza"),
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-6).dp),
            style = androidx.compose.ui.text.TextStyle(
                brush = brush,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
