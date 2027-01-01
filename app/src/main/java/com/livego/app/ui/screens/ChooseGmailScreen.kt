package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/ChooseGmailScreen.tsx — escolha do endereço Gmail.
@Composable
fun ChooseGmailScreen(onBack: () -> Unit = {}, onNext: () -> Unit = {}, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf("") }
    var customEmail by remember { mutableStateOf("") }
    val suggestions = listOf("santosspadriano61@gmail.com", "asantossp721@gmail.com")
    val isNextDisabled = selected == "create_own" && customEmail.isBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 32.dp)
            .padding(top = 64.dp, bottom = 32.dp)
    ) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).widthIn(max = 448.dp)) {
            Text(trRaw("Google"), color = Color.White, fontSize = 24.sp)
            Spacer(Modifier.height(32.dp))
            Text(trRaw("Escolha seu endereço do Gmail"), color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Escolha um endereço do Gmail ou crie seu próprio endereço"), color = Color(0xFF9CA3AF), fontSize = 16.sp)
            Spacer(Modifier.height(32.dp))

            // lista radio
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
                suggestions.forEach { email ->
                    WebRadioOption(email, selected == email) { selected = email }
                }
                WebRadioOption(trRaw("Crie seu próprio endereço do Gmail"), selected == "create_own") { selected = "create_own" }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
            }

            if (selected == "create_own") {
                Spacer(Modifier.height(24.dp))
                Box(Modifier.fillMaxWidth()) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = customEmail,
                        onValueChange = { customEmail = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp)
                            .border(1.dp, Color(0xFF4B5563), androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                    if (customEmail.isEmpty()) {
                        Text(trRaw("Criar endereço"), color = Color(0xFF9CA3AF), fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp))
                    }
                    Text(trRaw("@gmail.com"), color = Color(0xFF9CA3AF), fontSize = 16.sp,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp))
                }
            }

            Spacer(Modifier.height(32.dp))
            Text(trRaw("Usar celular"), color = Color(0xFF60A5FA), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { }.padding(4.dp))
        }
        Row(Modifier.fillMaxWidth().widthIn(max = 448.dp), horizontalArrangement = Arrangement.End) {
            Button(
                onClick = onNext,
                enabled = !isNextDisabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8AB4F8),
                    disabledContainerColor = Color(0xFF3C4043)
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(trRaw("Avançar"), color = if (!isNextDisabled) Color.Black else Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WebRadioOption(label: String, checked: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onSelect() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(20.dp)
                    .border(2.dp, if (checked) Color(0xFF60A5FA) else Color(0xFF6B7280), CircleShape)
            )
            if (checked) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF60A5FA)))
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(label, color = Color(0xFFE5E7EB), fontSize = 16.sp)
    }
}
