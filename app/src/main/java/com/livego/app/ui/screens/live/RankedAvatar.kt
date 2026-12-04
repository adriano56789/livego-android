package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/** Réplica de components/live/RankedAvatar.tsx — avatar 32dp com badge de rank top-3. */
@Composable
fun RankedAvatar(
    avatarUrl: String = "",
    name: String = "",
    rank: Int = 0,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(32.dp).clip(CircleShape).background(Color(0xFF374151)).clickable { onClick() }) {
        if (avatarUrl.isNotEmpty()) {
            AsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        if (rank in 1..3) {
            val badgeColor = when (rank) {
                1 -> Color.Black
                2 -> Color(0xFF3B82F6)
                else -> Color(0xFF475569)
            }
            Box(
                Modifier.align(Alignment.TopCenter).offset(y = (-4).dp).size(16.dp)
                    .clip(CircleShape).background(badgeColor)
                    .border(1.dp, if (rank == 1) Color.White.copy(alpha = 0.5f) else Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$rank", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
