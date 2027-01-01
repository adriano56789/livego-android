package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.livego.app.ui.screens.icons.CloseIcon

data class CoHostUser(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val isCoHost: Boolean = false,
    val micEnabled: Boolean = true,
    val cameraEnabled: Boolean = true
)

// Réplica de components/CoHostModal.tsx — sheet #131124 de co-hosts.
@Composable
fun CoHostModal(
    isOpen: Boolean,
    coHosts: List<CoHostUser> = emptyList(),
    onClose: () -> Unit = {},
    onInvite: () -> Unit = {},
    onRemove: (CoHostUser) -> Unit = {},
    onToggleMic: (CoHostUser) -> Unit = {},
    onToggleCamera: (CoHostUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trRaw("Co-hosts"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.clickable { onClose() }.padding(4.dp)) {
                    CloseIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF9CA3AF))
                }
            }
            // lista
            if (coHosts.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(trRaw("Nenhum co-host"), color = Color(0xFF6B7280), fontSize = 14.sp)
                }
            } else {
                Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    coHosts.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .border(1.dp, Color.White.copy(alpha = 0.02f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                AsyncImage(model = user.avatarUrl, contentDescription = user.name,
                                    modifier = Modifier.size(44.dp).clip(CircleShape).border(1.dp, Color(0xFF374151), CircleShape),
                                    contentScale = ContentScale.Crop)
                                if (user.isOnline) {
                                    Box(Modifier.align(Alignment.BottomEnd).size(12.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(1.dp, Color(0xFF131124), CircleShape))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(if (user.isOnline) trRaw("Online") else trRaw("Offline"), color = if (user.isOnline) Color(0xFF34D399) else Color(0xFF6B7280), fontSize = 12.sp)
                            }
                            // toggles mic/cam
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(32.dp).clip(CircleShape).background(if (user.micEnabled) Color(0xFF22C55E).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f)).clickable { onToggleMic(user) }, contentAlignment = Alignment.Center) {
                                    Text(if (user.micEnabled) "🎤" else "🔇", fontSize = 14.sp)
                                }
                                Box(Modifier.size(32.dp).clip(CircleShape).background(if (user.cameraEnabled) Color(0xFF22C55E).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f)).clickable { onToggleCamera(user) }, contentAlignment = Alignment.Center) {
                                    Text(if (user.cameraEnabled) "📷" else "🚫", fontSize = 14.sp)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFEF4444).copy(alpha = 0.15f)).clickable { onRemove(user) }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text(trRaw("Remover"), color = Color(0xFFF87171), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
            // botão convidar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFBD00FF))
                    .clickable { onInvite() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Convidar co-host"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
