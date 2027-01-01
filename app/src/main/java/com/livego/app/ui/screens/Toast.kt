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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CheckCircleIcon
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.InfoIcon
import com.livego.app.ui.screens.icons.WarningTriangleIcon

enum class WebToastType { Error, Success, Info }
data class WebToastData(
    val type: WebToastType = WebToastType.Info,
    val message: String = "",
    val avatar: String = "",
    val title: String = ""
)

// Réplica de components/Toast.tsx
@Composable
fun WebToast(
    data: WebToastData,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (data.avatar.isNotEmpty() || data.title.isNotEmpty()) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF18181B).copy(alpha = 0.85f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                .padding(12.dp)
                .widthIn(min = 260.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp)) {
                if (data.avatar.isNotEmpty()) {
                    AsyncImage(
                        model = data.avatar, contentDescription = data.title.ifEmpty { trRaw("usuário") },
                        modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.Black)
                            .border(2.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE80))
                            .border(2.dp, Color(0xFF121218), CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF27272A)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = "https://livego.lat/android-chrome-192x192.png", contentDescription = null,
                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (data.title.isNotEmpty()) {
                    Text(data.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Text(
                    data.message,
                    color = if (data.title.isNotEmpty()) Color.White.copy(alpha = 0.7f) else toastTextColor(data.type),
                    fontSize = 13.sp, lineHeight = 18.sp
                )
            }
            Spacer(Modifier.width(4.dp))
            CloseIcon(modifier = Modifier.size(14.dp).clickable { onClose() }, tint = Color.White.copy(alpha = 0.6f))
        }
        return
    }

    val (bg, border, text) = when (data.type) {
        WebToastType.Error -> Triple(Color(0xFF7F1D1D).copy(alpha = 0.8f), Color(0xFF991B1B).copy(alpha = 0.8f), Color(0xFFFECACA))
        WebToastType.Success -> Triple(Color(0xFF166534).copy(alpha = 0.8f), Color(0xFF15803D).copy(alpha = 0.8f), Color(0xFFBBF7D0))
        WebToastType.Info -> Triple(Color(0xFF1E40AF).copy(alpha = 0.8f), Color(0xFF1D4ED8).copy(alpha = 0.8f), Color(0xFFBFDBFE))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (data.type) {
            WebToastType.Error -> WarningTriangleIcon(modifier = Modifier.size(20.dp).padding(end = 12.dp), tint = text)
            WebToastType.Success -> CheckCircleIcon(modifier = Modifier.size(20.dp).padding(end = 12.dp), tint = text)
            WebToastType.Info -> InfoIcon(modifier = Modifier.size(20.dp).padding(end = 12.dp), tint = text)
        }
        Text(data.message, color = text, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))
        CloseIcon(modifier = Modifier.size(20.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF).copy(alpha = 0.7f))
    }
}

private fun toastTextColor(type: WebToastType) = when (type) {
    WebToastType.Error -> Color(0xFFFECACA)
    WebToastType.Success -> Color(0xFFBBF7D0)
    WebToastType.Info -> Color(0xFFBFDBFE)
}
