package com.livego.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon

data class WebContribution(val rank: Int, val userName: String, val avatarUrl: String, val amount: Int, val percentage: Float)

// Réplica de components/ContributionRankingModal.kt — modal de ranking de contribuições.
@Composable
fun ContributionRankingModal(
    isOpen: Boolean,
    contributions: List<WebContribution> = emptyList(),
    totalAmount: Int = 0,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ranking de Contribuições", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White.copy(alpha = 0.06f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                    CloseIcon(modifier = Modifier.size(18.dp), tint = Color(0xFF9CA3AF))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Total arrecadado: $totalAmount 💎", color = Color(0xFFF59E0B), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                contributions.forEach { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.03f)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${c.rank}", color = Color(0xFFD0AE69), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.userName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Box(Modifier.fillMaxWidth(c.percentage / 100f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF911EFF)).padding(top = 4.dp))
                        }
                        Text("${c.amount} 💎", color = Color(0xFFF59E0B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
