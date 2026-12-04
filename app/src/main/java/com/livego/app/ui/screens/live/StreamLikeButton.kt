package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.HeartIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Réplica de components/live/StreamLikeButton.tsx — pill de like com coração animado. */
@Composable
fun StreamLikeButton(
    likes: Int = 0,
    isLiked: Boolean = false,
    isLoading: Boolean = false,
    onToggle: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var animating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var displayLikes by remember(likes) { mutableIntStateOf(likes) }

    LaunchedEffect(likes) { displayLikes = likes }

    fun formatNumber(num: Int): String = when {
        num >= 1_000_000 -> "%.1fM".format(num / 1_000_000f)
        num >= 1_000 -> "%.1fK".format(num / 1_000f)
        else -> num.toString()
    }

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isLiked) Color(0xFFEF4444) else Color.White.copy(alpha = 0.2f))
                    .clickable(enabled = !isLoading) {
                        onToggle()
                        if (!isLiked) {
                            animating = true
                            scope.launch { delay(600); animating = false }
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .scale(if (isLiked) 1.1f else 1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeartIcon(Modifier.size(20.dp), tint = if (isLiked) Color.White else Color.White)
                Spacer(Modifier.width(4.dp))
                Text(formatNumber(displayLikes), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            if (animating) {
                repeat(3) { i ->
                    HeartIcon(
                        Modifier.align(Alignment.Center).padding(start = (20 + i * 10).dp).size(12.dp),
                        tint = Color(0xFFEF4444)
                    )
                }
            }
        }
        if (isLoading) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(16.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.3f)))
        }
    }
}
