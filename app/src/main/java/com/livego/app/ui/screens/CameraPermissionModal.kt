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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class WebPermType { IDLE, CAMERA, MICROPHONE }

// Réplica de components/CameraPermissionModal.tsx — sheet de permissão câmera/mic.
@Composable
fun CameraPermissionModal(
    isOpen: Boolean,
    permissionType: WebPermType = WebPermType.IDLE,
    onAllowAlways: () -> Unit = {},
    onAllowOnce: () -> Unit = {},
    onDeny: () -> Unit = {},
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen || permissionType == WebPermType.IDLE) return
    val title = when (permissionType) {
        WebPermType.CAMERA -> trRaw("Permitir que o app LiveGo tire fotos e grave vídeos?")
        WebPermType.MICROPHONE -> trRaw("Permitir que o app LiveGo grave áudio?")
        else -> ""
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 340.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1E1E22).copy(alpha = 0.95f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
                .padding(24.dp)
        ) {
            // X fechar
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF201F23))
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
                    val s = 2.5.dp.toPx()
                    drawLine(Color.White.copy(alpha = 0.9f), androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.15f), androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.85f), strokeWidth = s, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.9f), androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.15f), androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.85f), strokeWidth = s, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(12.dp))
                // ícone
                when (permissionType) {
                    WebPermType.CAMERA -> CameraPermIcon()
                    WebPermType.MICROPHONE -> MicPermIcon()
                    else -> {}
                }
                Spacer(Modifier.height(20.dp))
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp))
                Spacer(Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PermButton(trRaw("Durante o uso do app"), Color(0xFF137FFB), onAllowAlways)
                    PermButton(trRaw("Apenas esta vez"), Color(0xFF201F23), onAllowOnce)
                    PermButton(trRaw("Não permitir"), Color(0xFF201F23), onDeny)
                }
            }
        }
    }
}

@Composable
private fun PermButton(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
    }
}

@Composable
private fun MicPermIcon() {
    androidx.compose.foundation.Canvas(Modifier.size(52.dp)) {
        val w = size.width; val h = size.height
        val stroke = Stroke(width = 2.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        // cápsula
        drawRoundRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(w*0.42f, h*0.17f), size = androidx.compose.ui.geometry.Size(w*0.17f, h*0.37f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w*0.08f))
        // colchetes do U
        drawArc(color = Color.White, startAngle = 200f, sweepAngle = 140f, useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w*0.29f, h*0.33f), size = androidx.compose.ui.geometry.Size(w*0.42f, h*0.35f), style = stroke)
        // haste
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(w*0.5f, h*0.62f), androidx.compose.ui.geometry.Offset(w*0.5f, h*0.77f), strokeWidth = 2.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        // base
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(w*0.38f, h*0.77f), androidx.compose.ui.geometry.Offset(w*0.62f, h*0.77f), strokeWidth = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

@Composable
private fun CameraPermIcon() {
    androidx.compose.foundation.Canvas(Modifier.size(52.dp)) {
        val w = size.width; val h = size.height
        val stroke = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        // corpo
        drawRoundRect(color = Color.White.copy(alpha = 0.15f), topLeft = androidx.compose.ui.geometry.Offset(w*0.21f, h*0.31f), size = androidx.compose.ui.geometry.Size(w*0.58f, h*0.44f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w*0.1f), style = stroke)
        // hump topo
        val hump = androidx.compose.ui.graphics.Path().apply {
            moveTo(w*0.375f, h*0.31f); lineTo(w*0.42f, h*0.21f); lineTo(w*0.58f, h*0.21f); lineTo(w*0.625f, h*0.31f)
        }
        drawPath(hump, color = Color.White, style = stroke)
        // lente
        drawCircle(color = Color.White, radius = w*0.115f, center = androidx.compose.ui.geometry.Offset(w*0.5f, h*0.53f), style = stroke)
        drawCircle(color = Color.White, radius = w*0.04f, center = androidx.compose.ui.geometry.Offset(w*0.5f, h*0.53f))
    }
}
