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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon

// Réplica de components/ToolsModal.tsx — sheet #131124 com ferramentas do host.
// Estrutura idêntica ao StreamToolsModal já implementado na sala.
@Composable
fun WebToolsModal(
    isOpen: Boolean,
    isHost: Boolean = true,
    isPkBattle: Boolean = false,
    noticeEnabled: Boolean = false,
    noticeText: String = "",
    micEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    autoFollow: Boolean = false,
    autoInvite: Boolean = false,
    chatEnabled: Boolean = true,
    rouletteNotify: Boolean = false,
    beautyEnabled: Boolean = false,
    pinnedGiftIds: Set<String> = emptySet(),
    gifts: List<WebModalGift> = emptyList(),
    onClose: () -> Unit = {},
    onNoticeToggle: (Boolean) -> Unit = {},
    onNoticeSave: (String) -> Unit = {},
    onToggleMic: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onToggleAutoFollow: () -> Unit = {},
    onToggleAutoInvite: () -> Unit = {},
    onToggleChat: () -> Unit = {},
    onToggleRoulette: () -> Unit = {},
    onToggleBeauty: () -> Unit = {},
    onCoHost: () -> Unit = {},
    onInvite: () -> Unit = {},
    onCall: () -> Unit = {},
    onBattle: () -> Unit = {},
    onRoulette: () -> Unit = {},
    onModerate: () -> Unit = {},
    onClarity: () -> Unit = {},
    onShare: () -> Unit = {},
    onPinGift: (String) -> Unit = {},
    onClearPinned: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // header
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(trRaw("Ferramentas"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                    CloseIcon(modifier = Modifier.size(18.dp), tint = Color(0xFF9CA3AF))
                }
            }

            if (!isHost) {
                Text(trRaw("Ações do Espectador"), color = Color(0xFF6B7280), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
            } else {
                // Plaquinha
                ToolSection(trRaw("Plaquinha")) {
                    ToolToggleRow(trRaw("Ativar plaquinha"), noticeEnabled) { onNoticeToggle(!noticeEnabled) }
                    androidx.compose.foundation.text.BasicTextField(
                        value = noticeText, onValueChange = { },
                        modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.05f)).padding(12.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Deem likes", "Sigam a live", "Enviem presentes").forEach { chip ->
                            Text(trRaw(chip), color = Color(0xFFA78BFA), fontSize = 11.sp,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFA78BFA).copy(alpha = 0.15f)).padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF911EFF)).clickable { onNoticeSave(noticeText) }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(trRaw("Salvar plaquinha"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Interação
                ToolSection(trRaw("Ferramentas de Interação")) {
                    ToolActionRow(trRaw("Co-host"), "👥") { onCoHost() }
                    ToolActionRow(trRaw("Convidar"), "📨") { onInvite() }
                    ToolActionRow(trRaw("Chamada"), "📞") { onCall() }
                    ToolActionRow(if (isPkBattle) trRaw("Encerrar PK") else trRaw("Batalha PK"), "⚔️") { onBattle() }
                    ToolActionRow(trRaw("Roleta no Chat"), "🎰") { onRoulette() }
                }
                Spacer(Modifier.height(16.dp))
                // Âncora
                ToolSection(trRaw("Ferramentas de Âncora")) {
                    ToolToggleRow(trRaw("Embelezar"), beautyEnabled) { onToggleBeauty() }
                    ToolToggleRow(trRaw("Microfone"), micEnabled) { onToggleMic() }
                    ToolToggleRow(trRaw("Som"), soundEnabled) { onToggleSound() }
                    ToolActionRow(trRaw("Trocar Câm"), "🔄") {}
                    ToolActionRow(trRaw("Moderar"), "🛡️") { onModerate() }
                    ToolActionRow(trRaw("Clareza"), "✨") { onClarity() }
                    ToolToggleRow("Chat", chatEnabled) { onToggleChat() }
                    ToolToggleRow(trRaw("Seguir Auto"), autoFollow) { onToggleAutoFollow() }
                    ToolToggleRow(trRaw("Convite Auto"), autoInvite) { onToggleAutoInvite() }
                    ToolToggleRow(trRaw("Tradução"), false) {}
                    ToolActionRow(trRaw("Compartilhar"), "↗️") { onShare() }
                }
                Spacer(Modifier.height(16.dp))
                // Presentes fixados
                ToolSection(trRaw("Presentes Fixados")) {
                    gifts.take(6).forEach { gift ->
                        val pinned = pinnedGiftIds.contains(gift.id)
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(gift.icon.ifEmpty { "🎁" }, fontSize = 20.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(gift.name, color = Color.White, fontSize = 13.sp)
                                Text("${gift.price} 💎", color = Color(0xFFF59E0B), fontSize = 11.sp)
                            }
                            Text(if (pinned) trRaw("Fixado") else trRaw("Fixar"), color = if (pinned) Color(0xFF34D399) else Color(0xFF6B7280), fontSize = 12.sp,
                                modifier = Modifier.clickable { onPinGift(gift.id) })
                        }
                    }
                    Text(trRaw("Remover todos"), color = Color(0xFFEF4444), fontSize = 12.sp, modifier = Modifier.clickable { onClearPinned() }.padding(top = 8.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToolSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, color = Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun ToolToggleRow(label: String, active: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.03f)).clickable { onToggle() }.padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.sp)
        WebToggle(active, onToggle)
    }
}

@Composable
private fun ToolActionRow(label: String, icon: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.03f)).clickable { onClick() }.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 16.sp)
        Spacer(Modifier.width(12.dp))
        Text(label, color = Color.White, fontSize = 13.sp)
    }
}
