package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.WalletIcon

data class WebEarning(val id: String = "", val description: String = "", val amount: Int = 0, val date: String = "", val type: String = "")

// Réplica de components/GanhosTab.tsx — aba de ganhos do perfil (resumo + extrato).
@Composable
fun GanhosTab(
    totalEarnings: Int = 0,
    todayEarnings: Int = 0,
    earnings: List<WebEarning> = emptyList(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Ganhos"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(modifier = Modifier.weight(1f).padding(16.dp)) {
            // resumo
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EarningCard(trRaw("Total"), "$totalEarnings 💎", Modifier.weight(1f))
                EarningCard(trRaw("Hoje"), "$todayEarnings 💎", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Text(trRaw("Extrato"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            when {
                isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
                earnings.isEmpty() -> Text(trRaw("Nenhum ganho ainda."), color = Color(0xFF6B7280), fontSize = 13.sp)
                else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(earnings) { e ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(e.description, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(e.date, color = Color(0xFF6B7280), fontSize = 11.sp)
                            }
                            Text("+${e.amount} 💎", color = Color(0xFF22C55E), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarningCard(label: String, value: String, modifier: Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C1E)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color(0xFF9CA3AF), fontSize = 12.sp)
        Text(value, color = Color(0xFFFBBF24), fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
