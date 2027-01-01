package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Réplica de components/Watermark.tsx — marca d'água do espectador
@Composable
fun Watermark(userName: String, modifier: Modifier = Modifier) {
    val timestamp = SimpleDateFormat(trRaw("yyyy-MM-dd HH:mm:ss"), Locale.US).format(Date())
    Column(modifier = modifier.padding(8.dp)) {
        Text(trRaw("Viewer: $userName"), color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Text("@$userName", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Text(timestamp, color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}
