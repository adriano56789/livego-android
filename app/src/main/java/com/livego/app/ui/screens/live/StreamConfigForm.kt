package com.livego.app.ui.screens.live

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/** Réplica de components/live/StreamConfigForm.tsx — capa + título + descrição + salvar. */
@Composable
fun StreamConfigForm(
    streamTitle: String = "",
    streamDescription: String = "",
    coverUrl: String = "",
    isInviteMode: Boolean = false,
    onTitleChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onAddCover: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        // botão de capa 64x64
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937))
                .clickable(enabled = !isInviteMode) { onAddCover() },
            contentAlignment = Alignment.Center
        ) {
            if (coverUrl.isNotEmpty()) {
                AsyncImage(model = coverUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+", color = Color(0xFFD1D5DB), fontSize = 24.sp, fontWeight = FontWeight.Light)
                    Text(trRaw("Capa"), color = Color(0xFFD1D5DB), fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.TextField(
                value = streamTitle, onValueChange = { if (!isInviteMode) onTitleChange(it) },
                placeholder = { Text(trRaw("Título da live"), color = Color(0xFF6B7280), fontSize = 18.sp) },
                readOnly = isInviteMode,
                singleLine = true,
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Black, unfocusedIndicatorColor = Color(0xFF4B5563),
                    cursorColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black
                ),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.fillMaxWidth()
            )
            androidx.compose.material3.TextField(
                value = streamDescription, onValueChange = { if (!isInviteMode) onDescriptionChange(it) },
                placeholder = { Text(trRaw("Descrição (opcional)"), color = Color(0xFF6B7280), fontSize = 14.sp) },
                readOnly = isInviteMode,
                singleLine = true,
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Black, unfocusedIndicatorColor = Color(0xFF4B5563),
                    cursorColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black
                ),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier.align(Alignment.Bottom).clip(RoundedCornerShape(50))
                .background(Color(0xFF374151).copy(alpha = 0.8f))
                .clickable { onSave() }.padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(trRaw("Salvar"), color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
