package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.livego.app.ui.screens.icons.WalletIcon

// Réplica de components/WalletScreen.tsx — saldo, extrato e ações da carteira.
@Composable
fun WalletScreen(
    balance: Double = 0.0,
    diamonds: Int = 0,
    transactions: List<WebTransaction> = emptyList(),
    onBack: () -> Unit = {},
    onDeposit: () -> Unit = {},
    onWithdraw: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Carteira"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(modifier = Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // card de saldo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95))))
                    .padding(24.dp)
            ) {
                Text(trRaw("Saldo disponível"), color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Text(trRaw("R$ ${"%.2f".format(balance).replace('.', ',')}"), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(trRaw("$diamonds diamantes"), color = Color(0xFFFBBF24), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.15f)).clickable { onDeposit() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(trRaw("Depositar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.15f)).clickable { onWithdraw() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(trRaw("Sacar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // extrato
            Text(trRaw("Extrato"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (transactions.isEmpty()) {
                Text(trRaw("Nenhuma transação ainda."), color = Color(0xFF6B7280), fontSize = 13.sp)
            } else {
                transactions.forEach { tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tx.description, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(tx.date, color = Color(0xFF6B7280), fontSize = 11.sp)
                        }
                        Text(trRaw("${if (tx.amount >= 0) "+" else ""}R$ ${"%.2f".format(tx.amount).replace('.', ',')}"),
                            color = if (tx.amount >= 0) Color(0xFF22C55E) else Color(0xFFEF4444),
                            fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class WebTransaction(val id: String = "", val description: String = "", val amount: Double = 0.0, val date: String = "")
