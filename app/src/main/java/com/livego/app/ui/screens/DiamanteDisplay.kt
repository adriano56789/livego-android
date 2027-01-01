package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush 
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon
import java.text.NumberFormat
import java.util.Locale

// Réplica de components/DiamanteDisplay.tsx
@Composable
fun DiamanteDisplay(
    diamonds: Int = 0,
    modifier: Modifier = Modifier
) {
    val count = rememberCountUp(diamonds)
    val formatted = remember(count) {
        NumberFormat.getNumberInstance(Locale("pt", "BR")).format(count)
    }
    val isGlowing by animateFloatAsState(if (diamonds > 0) 1f else 0f, label = "glow")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF17161B), Color(0xFF0C0D10))))
            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .padding(24.dp)
    ) {
        Column {
            Text(trRaw("MEUS DIAMANTES"), color = Color(0xFF8E9196), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A0A0D).copy(alpha = 0.9f))
                        .border(1.dp, Color(0xFFD97706).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GoldCoinWithGIcon(modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(formatted, color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black)
                    Text(trRaw("diamantes"), color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun rememberCountUp(target: Int, durationMs: Int = 1000): Int {
    var count by remember { mutableIntStateOf(target) }
    LaunchedEffect(target) {
        val start = count
        if (start == target) return@LaunchedEffect
        val steps = 20
        repeat(steps) { i ->
            count = start + ((target - start) * (i + 1) / steps)
            kotlinx.coroutines.delay((durationMs / steps).toLong())
        }
        count = target
    }
    return count
}
