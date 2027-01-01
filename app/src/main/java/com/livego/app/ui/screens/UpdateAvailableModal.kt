package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/UpdateAvailableModal.tsx — modal bloqueante de nova versão.
@Composable
fun UpdateAvailableModal(
    open: Boolean,
    latestVersion: String = "",
    onUpdate: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!open) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 384.dp)
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF18181B).copy(alpha = 0.8f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚀", fontSize = 36.sp)
            Spacer(Modifier.height(12.dp))
            Text(trRaw("Nova versão disponível"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                trRaw("Uma nova versão do app está disponível. Atualize para continuar usando todos os recursos."),
                color = Color(0xFFA1A1AA), fontSize = 14.sp, textAlign = TextAlign.Center
            )
            if (latestVersion.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(trRaw("v$latestVersion"), color = Color(0xFF71717A), fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF911EFF))
                    .clickable { onUpdate() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Atualizar agora"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
