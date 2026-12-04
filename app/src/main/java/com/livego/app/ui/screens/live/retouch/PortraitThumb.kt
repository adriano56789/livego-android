package com.livego.app.ui.screens.live.retouch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/** Réplica de components/live/retouch/PortraitThumb.tsx — mini retrato com overlays de beleza. */
@Composable
fun PortraitThumb(
    imageUrl: String = "",
    alt: String = "",
    presetId: String = "",
    intensity: Int = 100,
    isBefore: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var hasError by remember { mutableStateOf(false) }
    val factor = if (isBefore) 0f else intensity / 100f

    // opacidades dos overlays (warm/porcelain/contour) por preset — simplificação
    // dos computeOverlayOpacities do skinPresets.ts
    val (warmOpacity, porcelainOpacity, contourOpacity) = when (presetId) {
        "jovem" -> Triple(0.04f, 0.36f, 0f)
        "textura" -> Triple(0.12f, 0.14f, 0.08f)
        "realista" -> Triple(0.10f, 0.06f, 0.16f)
        "classico" -> Triple(0.42f, 0.08f, 0.04f)
        else -> Triple(0f, 0f, 0f)
    }.let { t -> Triple(t.first * factor, t.second * factor, t.third * factor) }

    Box(modifier.background(Color.White)) {
        if (imageUrl.isNotEmpty() && !hasError) {
            AsyncImage(
                model = imageUrl, contentDescription = alt,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { hasError = true }
            )
        } else {
            // retrato vetorial de fallback (rosto + ombros)
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height
                drawRect(Color.White)
                drawOval(color = Color(0xFF231815), topLeft = Offset(w * 0.25f, h * 0.05f), size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.55f))
                val p = Path().apply {
                    moveTo(w * 0.28f, h); cubicTo(w * 0.29f, h * 0.82f, w * 0.38f, h * 0.77f, w * 0.38f, h * 0.68f)
                    lineTo(w * 0.62f, h * 0.68f); cubicTo(w * 0.62f, h * 0.77f, w * 0.71f, h * 0.82f, w * 0.72f, h)
                    close()
                }
                drawPath(p, Color(0xFFE8BFA2))
            }
        }
        // overlay quente (rosto)
        if (warmOpacity > 0f) {
            Box(Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    listOf(Color(0xFFFFAE80).copy(alpha = 0.95f * warmOpacity), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(0.5f, 0.56f), radius = 0.44f
                )
            ))
        }
        // overlay porcelana
        if (porcelainOpacity > 0f) {
            Box(Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    listOf(Color(0xFFFFF6FA).copy(alpha = 0.95f * porcelainOpacity), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(0.5f, 0.56f), radius = 0.43f
                )
            ))
        }
        // overlay contorno
        if (contourOpacity > 0f) {
            Box(Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFFA57052).copy(alpha = 0.55f * contourOpacity), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(0.5f, 0.56f), radius = 0.45f
                )
            ))
        }
    }
}
