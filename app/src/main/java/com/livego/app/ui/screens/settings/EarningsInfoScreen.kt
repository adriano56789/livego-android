package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/EarningsInfoScreen.tsx — só design. */
@Composable
fun EarningsInfoScreen(
    policyTitle: String = trRaw("Nossa Política de Ganhos"),
    conversionTitle: String = trRaw("Conversão de Ganhos para Dinheiro"),
    conversionBody: String = trRaw("A conversão dos seus 'Ganhos' acumulados na plataforma para Reais (BRL) é totalmente gratuita. Não há nenhuma taxa oculta neste processo."),
    feeTitle: String = trRaw("Taxa de Saque"),
    feeBody: String = trRaw("Quando você solicita um saque, uma taxa de serviço é aplicada para cobrir os custos operacionais e de processamento de pagamento. A divisão é transparente:"),
    streamerShareTitle: String = trRaw("80% para Você (Streamer)"),
    streamerShareBody: String = trRaw("A maior parte do valor é sua! Acreditamos em recompensar nossos criadores de conteúdo."),
    platformShareTitle: String = trRaw("20% para a Plataforma"),
    platformShareBody: String = trRaw("Esta taxa nos ajuda a manter a plataforma segura, desenvolver novos recursos e oferecer suporte à comunidade."),
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(20.dp), tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text(trRaw("Informações de Ganhos"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(policyTitle, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(conversionTitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(conversionBody, color = Color(0xFFA1A1AA), fontSize = 14.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(feeTitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(feeBody, color = Color(0xFFA1A1AA), fontSize = 14.sp)
                }
                // card dourado 80%
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1F26).copy(alpha = 0.6f))
                        .border(1.dp, Color(0xFFC5A880).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(streamerShareTitle, color = Color(0xFFE7C594), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(streamerShareBody, color = Color(0xFFD4D4D8), fontSize = 14.sp)
                }
                // card escuro 20%
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1F26).copy(alpha = 0.4f))
                        .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(platformShareTitle, color = Color(0xFFF4F4F5), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(platformShareBody, color = Color(0xFFA1A1AA), fontSize = 14.sp)
                }
            }
        }
    }
}
