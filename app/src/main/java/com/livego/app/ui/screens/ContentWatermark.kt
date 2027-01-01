package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Réplica de components/ContentShield.tsx — ContentWatermark.
// No web reposiciona sozinha a cada 25s; aqui o design fica no primeiro slot
// (a lógica de rotação será conectada depois, junto com as funções).
@Composable
fun ContentWatermark(userId: String = "", modifier: Modifier = Modifier) {
    val clock = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    Box(modifier = modifier.fillMaxWidth().padding(top = 48.dp, start = 24.dp)) {
        Text(
            trRaw("@${userId.ifEmpty { trRaw("user") }} · $clock · LiveGO"),
            color = Color.White.copy(alpha = 0.16f),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}
