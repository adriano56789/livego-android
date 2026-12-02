package com.livego.app.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*

// ════════════════════════════════════════════════════════════════════
// LegacyModals — conjunto de modais da sala de live
// (web components/Modals.tsx: profile/gift/settings/private/
//  liveInfo/mission/exit)
// ════════════════════════════════════════════════════════════════════
enum class LiveModalType { PROFILE, GIFT, SETTINGS, PRIVATE, LIVE_INFO, MISSION, EXIT }

data class LegacyGift(val id: String, val name: String, val icon: String, val price: Int, val effect: String = "sparkles")

val LEGACY_GIFTS = listOf(
    LegacyGift("rose", "Rosa", "🌹", 1),
    LegacyGift("coffee", "Café", "☕", 5),
    LegacyGift("guitar", "Violão", "🎸", 20),
    LegacyGift("fire", "Chama", "🔥", 30),
    LegacyGift("crown", "Coroa VIP", "👑", 50),
    LegacyGift("rocket", "Foguete", "🚀", 100),
)

@Composable
fun LegacyModals(
    activeModal: LiveModalType?,
    onClose: () -> Unit,
    onSelectGift: (LegacyGift) -> Unit = {},
    isMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    isAmbiancePlaying: Boolean = false,
    onToggleAmbiance: () -> Unit = {},
    streamerName: String = "",
    streamerAvatar: String? = null,
    streamInfo: Map<String, Any?> = emptyMap(),
    missionInfo: Map<String, Any?> = emptyMap(),
    onExit: () -> Unit = {},
    onShare: () -> Unit = {},
    onReport: () -> Unit = {},
) {
    if (activeModal == null) return
    Dialog(onDismissRequest = onClose) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable(onClick = onClose),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BgSurface)
                    .clickable(enabled = false) {}
                    .padding(20.dp),
            ) {
                when (activeModal) {
                    LiveModalType.PROFILE -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.size(80.dp)) {
                                UserAvatarUrl(streamerAvatar, streamerName, size = 80.dp)
                                Box(
                                    Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape).background(OnlineGreen)
                                        .border(2.dp, BgSurface, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(streamerName, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LevelBadge(5, size = 20.dp)
                                Spacer(Modifier.width(6.dp))
                                Text("Streamer verificado", color = OnlineGreen, fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Compartilhar", color = TextSecondary, fontSize = 13.sp)
                                }
                                OutlinedButton(onClick = onReport, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                    Text("Reportar", color = DangerRed, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    LiveModalType.GIFT -> {
                        Text("🎁 Presentes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        LEGACY_GIFTS.chunked(3).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { gift ->
                                    Column(
                                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(BgCard)
                                            .clickable { onSelectGift(gift); onClose() }.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(gift.icon, fontSize = 32.sp)
                                        Text(gift.name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("${gift.price}💎", color = Gold, fontSize = 11.sp)
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                    LiveModalType.SETTINGS -> {
                        Text("⚙️ Configurações", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        LegacySettingRow(if (isMuted) "🔇" else "🔊", "Som", if (isMuted) "Desativado" else "Ativado", onToggleMute)
                        LegacySettingRow(if (isAmbiancePlaying) "🎵" else "🎶", "Música ambiente", if (isAmbiancePlaying) "Tocando" else "Parada", onToggleAmbiance)
                        LegacySettingRow("🌐", "Tradução", "Configurar") { onClose() }
                        LegacySettingRow("📺", "Qualidade", "Automática") { onClose() }
                    }
                    LiveModalType.PRIVATE -> {
                        Text("🔒 Sala Privada", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("Esta live é privada. Apenas convidados podem assistir.", color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onClose, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                            Text("Entendi", fontWeight = FontWeight.Bold)
                        }
                    }
                    LiveModalType.LIVE_INFO -> {
                        Text("ℹ️ Sobre a live", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        streamInfo.forEach { (k, v) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Text(k, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(v.toString(), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    LiveModalType.MISSION -> {
                        Text("🎯 Missão", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        missionInfo.forEach { (k, v) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Text(k, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(v.toString(), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    LiveModalType.EXIT -> {
                        Text("🚪 Sair da live?", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Text("Você pode voltar quando quiser.", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                Text("Ficar", color = TextSecondary)
                            }
                            Button(onClick = { onExit(); onClose() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = DangerRed)) {
                                Text("Sair", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegacySettingRow(emoji: String, label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BgCard)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, color = TextSecondary, fontSize = 12.sp)
    }
}
