package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CheckCircleIcon
import com.livego.app.ui.screens.icons.CopyIcon
import com.livego.app.ui.screens.icons.CreditCardIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import com.livego.app.ui.screens.icons.PixIcon
import com.livego.app.ui.screens.icons.ShareIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.HorizontalDivider

data class PaymentSuccessData(
    val price: Double = 0.0,
    val diamonds: Int = 0,
    val method: String = "pix", // pix | credit_card
    val currency: String = "BRL",
    val transactionId: String = "",
    val timestamp: Long = 0L
)

// Réplica de components/PaymentSuccessScreen.tsx
@Composable
fun PaymentSuccessScreen(
    onClose: () -> Unit = {},
    data: PaymentSuccessData = PaymentSuccessData(),
    onCopyId: () -> Unit = {},
    onDownload: () -> Unit = {},
    onShare: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val date = if (data.timestamp > 0) Date(data.timestamp) else Date()
    val formattedDate = remember(date) { SimpleDateFormat(trRaw("dd MMM"), Locale("pt", "BR")).format(date).replace(".", "") }
    val formattedTime = remember(date) { SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(date) }
    val symbol = when (data.currency) { "USD" -> "$"; "EUR" -> "€"; else -> trRaw("R$") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
            .verticalScroll(rememberScrollState())
    ) {
        // header
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onClose() }.padding(8.dp)) {
                BackIcon(modifier = Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Pagamento realizado"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
            Box(modifier = Modifier.align(Alignment.CenterEnd).clickable { onShare() }.padding(8.dp)) {
                ShareIcon(modifier = Modifier.size(24.dp), tint = Color.White)
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // sucesso
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF22C55E).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF22C55E)),
                        contentAlignment = Alignment.Center
                    ) {
                        CheckCircleIcon(modifier = Modifier.size(40.dp), tint = Color.Black)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(trRaw("Tudo certo!"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(trRaw("Seu pagamento foi processado com sucesso."), color = Color(0xFF9CA3AF), fontSize = 14.sp)
            Spacer(Modifier.height(32.dp))

            // recibo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("VALOR TOTAL"), color = Color(0xFF9CA3AF), fontSize = 12.sp, letterSpacing = 1.sp)
                    Text("$symbol ${"%.2f".format(data.price).replace('.', ',')}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFF374151).copy(alpha = 0.5f))
                Spacer(Modifier.height(24.dp))
                ReceiptRow(trRaw("Beneficiário"), trRaw("LiveGo Inc."), avatar = "LG")
                Spacer(Modifier.height(16.dp))
                ReceiptRow(
                    trRaw("Método"),
                    if (data.method == "credit_card") trRaw("Cartão de crédito") else trRaw("Pix"),
                    icon = if (data.method == "credit_card") {
                        { CreditCardIcon(modifier = Modifier.size(16.dp), tint = Color(0xFF60A5FA)) }
                    } else {
                        { PixIcon(modifier = Modifier.size(16.dp)) }
                    }
                )
                Spacer(Modifier.height(16.dp))
                ReceiptRow(trRaw("Data e hora"), "$formattedDate, $formattedTime")
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(trRaw("ID da transação"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(data.transactionId.ifEmpty { "-" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.widthIn(max = 160.dp))
                        Spacer(Modifier.width(8.dp))
                        CopyIcon(modifier = Modifier.size(16.dp).clickable { onCopyId() }, tint = Color(0xFF3B82F6))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A56DB))
                    .clickable { onDownload() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DownloadIcon(modifier = Modifier.size(20.dp), tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(trRaw("Baixar comprovante"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .clickable { onClose() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Voltar ao início"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, icon: (@Composable () -> Unit)? = null, avatar: String = "") {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFF9CA3AF), fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.invoke()
            if (avatar.isNotEmpty()) {
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF374151)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
            }
            Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
