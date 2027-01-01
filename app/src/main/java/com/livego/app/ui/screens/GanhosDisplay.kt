package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon
import java.text.NumberFormat
import java.util.Locale

// Réplica de components/GanhosDisplay.tsx
@Composable
fun GanhosDisplay(earnings: Double, modifier: Modifier = Modifier) {
    val formatted = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).format(earnings.toLong())
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .shadow(1.dp, RoundedCornerShape(24.dp))
            .background(Color(0xFF141316), RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(trRaw("Disponível para saque"), color = Color(0xFF8A8894), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoldCoinWithGIcon(modifier = Modifier.size(width = 50.dp, height = 55.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                formatted,
                color = Color.White,
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            trRaw("GANHOS"),
            color = Color(0xFF3B3A40),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.End)
        )
    }
}
