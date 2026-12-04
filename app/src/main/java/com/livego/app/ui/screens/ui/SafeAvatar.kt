package com.livego.app.ui.screens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/** Réplica de components/ui/SafeAvatar.tsx — avatar com fallback de iniciais coloridas. */

enum class AvatarSize { Sm, Md, Lg, Xl }

private val SIZE_MAP = mapOf(AvatarSize.Sm to 40.dp, AvatarSize.Md to 56.dp, AvatarSize.Lg to 80.dp, AvatarSize.Xl to 96.dp)

private val COLORS = listOf(
    Color(0xFF6D28D9), Color(0xFF2563EB), Color(0xFF0891B2), Color(0xFF059669), Color(0xFFD97706),
    Color(0xFFDC2626), Color(0xFF7C3AED), Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFF16A34A),
    Color(0xFFCA8A04), Color(0xFFE11D48), Color(0xFF9333EA), Color(0xFF2DD4BF), Color(0xFFF59E0B),
)

private fun colorFor(name: String): Color {
    var hash = 0
    for (ch in name) hash = ch.code + (hash shl 5) - hash
    return COLORS[kotlin.math.abs(hash) % COLORS.size]
}

private fun initialsFor(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    if (parts.size == 1) return parts[0].take(2).uppercase()
    return (parts[0].first().toString() + parts.last().first().toString()).uppercase()
}

@Composable
fun SafeAvatar(
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    name: String = "?",
    size: AvatarSize = AvatarSize.Md,
    sizeDp: Dp? = null,
    onClick: (() -> Unit)? = null,
) {
    var hasError by remember { mutableStateOf(false) }
    val dim = sizeDp ?: SIZE_MAP[size] ?: 56.dp
    val url = avatarUrl?.takeIf { it.isNotBlank() }
    val showImage = url != null && !hasError
    val bg = colorFor(name)

    Box(
        modifier = modifier
            .size(dim)
            .clip(CircleShape)
            .background(if (showImage) Color.Transparent else bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (showImage) {
            AsyncImage(
                model = url,
                contentDescription = name,
                modifier = Modifier.size(dim).clip(CircleShape),
                contentScale = ContentScale.Crop,
                onError = { hasError = true }
            )
        } else {
            Text(
                initialsFor(name),
                color = Color.White,
                fontSize = (dim.value * 0.38f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
