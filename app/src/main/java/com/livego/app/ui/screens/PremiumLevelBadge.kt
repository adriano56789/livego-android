package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/PremiumLevelBadge.tsx — badge de nível com neon por faixa.
@Composable
fun PremiumLevelBadge(
    level: Int,
    modifier: Modifier = Modifier
) {
    val (brush, borderColor, textColor, glow) = when {
        level >= 41 -> Quad(
            Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0369A1))),
            Color.White, Color.White, Color(0xFF0EA5E9).copy(alpha = 0.85f))
        level >= 31 -> Quad(
            Brush.linearGradient(listOf(Color(0xFFF5F3FF), Color(0xFFC084FC), Color(0xFF6B21A8))),
            Color(0xFFD8B4FE), Color.White, Color(0xFFA855F7).copy(alpha = 0.9f))
        level >= 21 -> Quad(
            Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFCA8A04), Color(0xFF713F12))),
            Color(0xFFFEF08A), Color.White, Color(0xFFEAB308).copy(alpha = 0.95f))
        level >= 11 -> Quad(
            Brush.linearGradient(listOf(Color(0xFFFFF7ED), Color(0xFFB45309), Color(0xFF7C2D12))),
            Color(0xFFFED7AA), Color.White, Color(0xFFC2410C).copy(alpha = 0.75f))
        else -> Quad(Brush.linearGradient(listOf(Color.White, Color.White)), Color.White, Color(0xFF111827), Color.Transparent)
    }

    Box(
        modifier = modifier
            .height(28.dp)
            .widthIn(min = 76.dp)
            .clip(CircleShape)
            .background(brush)
            .border(1.5.dp, borderColor, CircleShape)
            .shadow(8.dp, CircleShape, ambientColor = glow, spotColor = glow)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        // brilho superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        )
        Text(
            trRaw("Lvl. $level"), color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp, maxLines = 1
        )
        if (level >= 21) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
            )
        }
    }
}

private data class Quad(val brush: Brush, val border: Color, val text: Color, val glow: Color)
