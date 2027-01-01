package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/live/ToolsModal.tsx (stub do web) — bottom sheet simples. */
@Composable
fun LiveToolsModal(
    isOpen: Boolean,
    isHost: Boolean = false,
    onClose: () -> Unit = {},
    onOpenCoHostModal: () -> Unit = {},
    onInviteToLive: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    var showCallModal by remember { mutableStateOf(false) }
    var guestUserId by remember { mutableStateOf("") }
    var guestUserName by remember { mutableStateOf("") }

    if (!isOpen) return

    Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { onClose() }, contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)).background(Color(0xFF1C1C1E).copy(alpha = 0.95f)).padding(16.dp)
                .clickable(enabled = false) {}
        ) {
            Text(trRaw("Ferramentas"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF3B82F6))
                    .clickable { onOpenCoHostModal() }.padding(vertical = 8.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) { Text(trRaw("Co-Host"), color = Color.White, fontSize = 14.sp) }
            if (isHost) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF22C55E))
                        .clickable { showCallModal = true }.padding(vertical = 8.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) { Text(trRaw("📞 Convidar para live"), color = Color.White, fontSize = 14.sp) }
            }
        }
    }

    // modal de convite de chamada
    if (showCallModal) {
        Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { showCallModal = false }, contentAlignment = androidx.compose.ui.Alignment.Center) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1C1C1E).copy(alpha = 0.95f)).padding(24.dp)
                    .clickable(enabled = false) {}
            ) {
                Text(trRaw("Convidar usuário"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Usuário"), color = Color(0xFFD1D5DB), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                TextField(
                    value = guestUserId, onValueChange = { guestUserId = it },
                    placeholder = { Text(trRaw("nome de usuário"), color = Color(0xFF6B7280)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1F2937), unfocusedContainerColor = Color(0xFF1F2937),
                        focusedIndicatorColor = Color(0xFF3B82F6), unfocusedIndicatorColor = Color(0xFF4B5563),
                        cursorColor = Color.White, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text(trRaw("Nome do convidado (opcional)"), color = Color(0xFFD1D5DB), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                TextField(
                    value = guestUserName, onValueChange = { guestUserName = it },
                    placeholder = { Text(trRaw("nome"), color = Color(0xFF6B7280)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1F2937), unfocusedContainerColor = Color(0xFF1F2937),
                        focusedIndicatorColor = Color(0xFF3B82F6), unfocusedIndicatorColor = Color(0xFF4B5563),
                        cursorColor = Color.White, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFF4B5563)).clickable { showCallModal = false }.padding(vertical = 8.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(trRaw("Cancelar"), color = Color.White)
                    }
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFF22C55E)).clickable { onInviteToLive(guestUserId, guestUserName); showCallModal = false }.padding(vertical = 8.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(trRaw("Convidar"), color = Color.White)
                    }
                }
            }
        }
    }
}
