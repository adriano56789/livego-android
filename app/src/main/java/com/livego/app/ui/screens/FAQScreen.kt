package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import androidx.compose.ui.graphics.Color

// Réplica de components/FAQScreen.tsx — tela de FAQ (shell; conteúdo vem de parâmetro).
@Composable
fun FAQScreen(
    title: String = trRaw("Perguntas frequentes"),
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color(0xFF111111))) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onClose() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(
                title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(trRaw("FAQ"), color = Color(0xFF6B7280), fontSize = 14.sp)
        }
    }
}
