package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

// Réplica de components/AgeVerifyScreen.tsx — verificação de idade (18+).
@Composable
fun AgeVerifyScreen(
    birthDate: String = "",
    onBirthDateChange: (String) -> Unit = {},
    isLoading: Boolean = false,
    error: String = "",
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().background(Color.Black).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.align(Alignment.Start).clickable { onBack() }.padding(bottom = 24.dp)) {
            BackIcon(modifier = Modifier.size(24.dp))
        }
        Text("🔞", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(trRaw("Verificação de idade"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(trRaw("Este conteúdo é exclusivo para maiores de 18 anos. Confirme sua data de nascimento."), color = Color(0xFF9CA3AF), fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))

        // campo data
        androidx.compose.foundation.text.BasicTextField(
            value = birthDate,
            onValueChange = onBirthDateChange,
            modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF1C1C1E)).border(1.dp, Color(0xFF374151), RoundedCornerShape(14.dp)).padding(horizontal = 16.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
            singleLine = true,
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (birthDate.isEmpty()) Text(trRaw("DD/MM/AAAA"), color = Color(0xFF6B7280), fontSize = 15.sp)
                    inner()
                }
            }
        )
        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFEF4444), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                .background(if (isLoading) Color(0xFF374151) else Color(0xFF911EFF))
                .clickable(enabled = !isLoading && birthDate.length >= 8) { onConfirm() },
            contentAlignment = Alignment.Center
        ) {
            Text(if (isLoading) trRaw("Verificando...") else trRaw("Confirmar"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Text(trRaw("Ao continuar, você declara que tem 18 anos ou mais."), color = Color(0xFF6B7280), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp))
    }
}
