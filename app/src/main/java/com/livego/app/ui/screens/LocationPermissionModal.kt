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
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.LiveGoLogo

// Réplica de components/LocationPermissionModal.tsx — sheet de permissão de localização.
@Composable
fun LocationPermissionModal(
    isOpen: Boolean,
    permissionStatus: String = "prompt",
    locationLat: Double? = null,
    locationLng: Double? = null,
    isLoading: Boolean = false,
    onAllow: () -> Unit = {},
    onAllowOnce: () -> Unit = {},
    onDeny: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF1E1E22).copy(alpha = 0.95f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiveGoLogo(modifier = Modifier.size(width = 64.dp, height = 38.dp))
            Spacer(Modifier.height(16.dp))
            Text(trRaw("Permitir que o app BuzzCast acesse a localização deste dispositivo?"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(24.dp))

            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                Text(trRaw("Carregando informações de localização..."), color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            } else {
                Text(
                    trRaw("Status atual: ") + when (permissionStatus) { "granted" -> trRaw("Permitido"); "denied" -> trRaw("Negado"); else -> trRaw("Pendente") },
                    color = Color(0xFFD1D5DB), fontSize = 14.sp
                )
                if (locationLat != null && locationLng != null) {
                    Text(trRaw("Localização salva: [${"%.4f".format(locationLat)}, ${"%.4f".format(locationLng)}]"), color = Color(0xFF6B7280), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(24.dp))

            // dois círculos Exata/Aproximada
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                LocationChoiceCircle(trRaw("Exata"), Color(0xFF60A5FA), Color(0xFF4ADE80), Modifier.weight(1f))
                LocationChoiceCircle(trRaw("Aproximada"), Color(0xFF9CA3AF), Color(0xFFFBBF24), Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LocationPermButton(trRaw("Durante o uso do app"), Color(0xFF007AFF), onAllow)
                LocationPermButton(trRaw("Apenas esta vez"), Color(0xFF3C3C3E), onAllowOnce)
                LocationPermButton(trRaw("Não permitir"), Color(0xFF3C3C3E), onDeny)
            }
        }
    }
}

@Composable
private fun LocationChoiceCircle(label: String, iconColor: Color, dotColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color(0xFF1F2937))
                .border(2.dp, Color(0xFF4B5563), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(Modifier.size(48.dp)) {
                val s = size.width / 24f
                scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                    drawCircle(iconColor, radius = 5.5f, center = androidx.compose.ui.geometry.Offset(12f, 8.5f))
                    drawLine(iconColor, androidx.compose.ui.geometry.Offset(8.5f, 12f), androidx.compose.ui.geometry.Offset(12f, 21f), strokeWidth = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(iconColor, androidx.compose.ui.geometry.Offset(15.5f, 12f), androidx.compose.ui.geometry.Offset(12f, 21f), strokeWidth = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun LocationPermButton(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
