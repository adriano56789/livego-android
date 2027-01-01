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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

// Réplica de components/ConfirmPurchaseScreen.tsx — confirmar compra de diamantes (PandaBlue).
data class PurchasePackage(
    val id: String = "",
    val diamonds: Double = 0.0,
    val price: Double = 0.0,
    val currency: String = "BRL"
)

enum class PayMethod { PIX_CARD, PIX, CARD }

@Composable
fun ConfirmPurchaseScreen(
    packageDetails: PurchasePackage,
    onClose: () -> Unit = {},
    onConfirmPurchase: (PurchasePackage, PayMethod) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val diamonds = packageDetails.diamonds.toLong()
    val isBRL = packageDetails.currency == "BRL"
    var method by remember { mutableStateOf(if (isBRL) PayMethod.PIX_CARD else PayMethod.CARD) }
    var processing by remember { mutableStateOf(false) }

    val locale = Locale.forLanguageTag("pt-BR")
    val displayPrice = trRaw("R$ ") + NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2
    }.format(packageDetails.price)

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0F1015))) {
        // header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.65f, size.height * 0.2f)
                        lineTo(size.width * 0.3f, size.height * 0.5f)
                        lineTo(size.width * 0.65f, size.height * 0.8f)
                    }
                    drawPath(p, color = Color(0xFFD1D5DB), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
            Text(trRaw("Confirmar Compra"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            // resumo do pacote
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF17181C))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(trRaw("Pacote selecionado"), color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(trRaw("${NumberFormat.getNumberInstance(locale).format(diamonds)} diamantes"), color = Color(0xFFFBBF24), fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(trRaw("Valor a pagar"), color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(displayPrice, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(trRaw("Como você quer pagar?"), color = Color(0xFFD1D5DB), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            // métodos
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isBRL) PayMethodRow("⚡", trRaw("Pix + Cartão"), trRaw("Escolha o método que preferir no checkout"), method == PayMethod.PIX_CARD) { method = PayMethod.PIX_CARD }
                PayMethodRow("⚡", trRaw("Pix"), trRaw("Pagamento instantâneo (somente BRL)"), method == PayMethod.PIX) { method = PayMethod.PIX }
                PayMethodRow("💳", trRaw("Cartão de crédito"), trRaw("Visa • Mastercard • Elo • Amex • Hipercard"), method == PayMethod.CARD) { method = PayMethod.CARD }
            }
            Spacer(Modifier.height(24.dp))

            // nota segura
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(trRaw("🔒 Pagamento 100% seguro"), color = Color(0xFFD1D5DB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (method == PayMethod.CARD)
                        trRaw("O formulário de cartão seguro será exibido aqui mesmo, sem sair do app. Os diamantes são creditados automaticamente assim que o pagamento for aprovado.")
                    else
                        trRaw("Você será redirecionado(a) à página segura de pagamento para concluir a compra. Os diamantes são creditados automaticamente assim que o pagamento for aprovado."),
                    color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFBBF24).copy(alpha = 0.1f))
                    .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(trRaw("⚠️ Política de reembolso e chargeback"), color = Color(0xFFFCD34D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    trRaw("Solicitar reembolso ou abrir chargeback após o pagamento aprovado bloqueia novas compras na sua conta e os diamantes comprados são estornados. Se os diamantes já foram enviados como presentes, o valor é recuperado do saldo das criadoras e sua conta permanece bloqueada para compras."),
                    color = Color(0xFFFDE68A).copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
        }

        // footer
        Column(modifier = Modifier.padding(20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF7A3BE9))
                    .clickable(enabled = !processing) {
                        processing = true
                        onConfirmPurchase(packageDetails, method)
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (processing) trRaw("Abrindo checkout...") else trRaw("Pagar ${NumberFormat.getNumberInstance(locale).format(diamonds)} diamantes por $displayPrice"),
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold
                )
            }
            Text(trRaw("Seguro e criptografado • Powered by PandaBlue"), color = Color(0xFF4B5563), fontSize = 11.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun PayMethodRow(icon: String, title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF7A3BE9).copy(alpha = 0.15f) else Color(0xFF17181C))
            .border(1.dp, if (selected) Color(0xFF7A3BE9) else Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF241A38)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(2.dp, if (selected) Color(0xFF7A3BE9) else Color(0xFF4B5563), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF7A3BE9)))
        }
    }
}
