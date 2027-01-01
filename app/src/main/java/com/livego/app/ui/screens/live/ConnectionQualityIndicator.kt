package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Constantes fiéis a components/live/ConnectionQualityIndicator.tsx */
object ConnectionQuality {
    const val UNKNOWN = 0
    const val POOR = 1
    const val GOOD = 2
    const val EXCELLENT = 3
    const val LOST = 4
}

/** Réplica de components/live/ConnectionQualityIndicator.tsx — 4 barras de sinal. */
@Composable
fun ConnectionQualityIndicator(
    quality: Int?,
    modifier: Modifier = Modifier,
) {
    if (quality == null || quality == ConnectionQuality.UNKNOWN) return
    val (bars, color) = when (quality) {
        ConnectionQuality.EXCELLENT -> 4 to Color(0xFF22C55E)
        ConnectionQuality.GOOD -> 3 to Color(0xFFEAB308)
        ConnectionQuality.POOR -> 2 to Color(0xFFF97316)
        ConnectionQuality.LOST -> 1 to Color(0xFFEF4444)
        else -> 0 to Color(0xFF6B7280)
    }
    val isLost = quality == ConnectionQuality.LOST

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(width = 16.dp, height = 12.dp)) {
            val w = size.width / 4f
            for (i in 0..3) {
                val h = (3f + i * 2.5f) / 12f * size.height
                drawRoundRect(
                    color = if (i < bars) color else Color.White.copy(alpha = 0.25f),
                    topLeft = Offset(i * w, size.height - h),
                    size = Size(w * 0.75f, h),
                    cornerRadius = CornerRadius(0.8f * density)
                )
            }
        }
        if (isLost) {
            Spacer(Modifier.width(4.dp))
            Text(trRaw("Reconectando"), color = Color(0xFFF87171), fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        }
    }
}
