package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

data class WebPurchase(val id: String = "", val itemName: String = "", val amount: String = "", val date: String = "", val status: String = "")

// Réplica de components/PurchaseHistoryScreen.tsx — histórico de compras.
@Composable
fun PurchaseHistoryScreen(
    purchases: List<WebPurchase> = emptyList(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onSelect: (WebPurchase) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Histórico de compras"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        when {
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            purchases.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(trRaw("Nenhuma compra ainda."), color = Color(0xFF6B7280), fontSize = 14.sp)
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(purchases) { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).clickable { onSelect(p) }.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(p.itemName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(p.date, color = Color(0xFF6B7280), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(p.amount, color = Color(0xFFF59E0B), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(p.status, color = if (p.status == "Concluído") Color(0xFF22C55E) else Color(0xFFF59E0B), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
