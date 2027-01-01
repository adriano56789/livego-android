package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import java.text.NumberFormat
import java.util.Locale

// Réplica de components/PandaBlueCardCheckout.tsx — checkout de cartão via PandaBlue Fragments SDK.
// No web o formulário de cartão é renderizado pelo SDK; aqui fica a moldura idêntica
// (header + resumo do pacote + área do formulário + rodapé seguro).
@Composable
fun PandaBlueCardCheckout(
    packageDiamonds: Double,
    checkoutToken: String = "",
    loadError: String? = null,
    isLoading: Boolean = true,
    onSuccess: () -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val diamonds = packageDiamonds.toLong()
    val formatted = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).format(diamonds)

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0F1015))) {
        // header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(32.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.65f, size.height * 0.2f)
                        lineTo(size.width * 0.3f, size.height * 0.5f)
                        lineTo(size.width * 0.65f, size.height * 0.8f)
                    }
                    drawPath(p, color = Color(0xFFD1D5DB), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
            Text(trRaw("Pagamento com Cartão"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 20.dp)) {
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
                    Text(trRaw("$formatted diamantes"), color = Color(0xFFFBBF24), fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(24.dp))

            when {
                loadError != null -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(loadError, color = Color(0xFFFCA5A5), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFF7A3BE9))
                            .clickable { onBack() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Voltar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                isLoading -> Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = Color(0xFF7A3BE9),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Carregando checkout seguro…"), color = Color(0xFF6B7280), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                else -> {
                    // área do CreditCardForm do PandaBlue Fragments SDK.
                    // O SDK web renderiza o formulário completo aqui; no nativo a
                    // ligação do SDK é uma etapa posterior — a moldura visual é idêntica.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF17181C))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Text(trRaw("Formulário de cartão"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        listOf("Número do cartão", "Validade (MM/AA)", "CVV", "Parcelas").forEach { f ->
                            val label = trRaw(f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0F1015))
                                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(label, color = Color(0xFF4B5563), fontSize = 14.sp)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(Color(0xFF7A3BE9))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(trRaw("Pagar"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // footer
        Text(trRaw("🔒 Pagamento seguro processado pela PandaBlue"), color = Color(0xFF4B5563), fontSize = 11.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
