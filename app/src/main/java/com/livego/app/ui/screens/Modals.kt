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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon

enum class WebModalType { Profile, Gift, Settings, Private, LiveInfo, Mission, Exit }

data class WebModalGift(val id: String = "", val name: String = "", val icon: String = "", val price: Int = 0)

// Réplica de components/Modals.tsx — bottom-sheet glass-strong com 7 tipos de modal.
@Composable
fun WebModals(
    activeModal: WebModalType?,
    streamerName: String = "",
    streamerImage: String = "",
    followers: Int = 0,
    status: String = "",
    likes: Int = 0,
    gifts: List<WebModalGift> = emptyList(),
    isMuted: Boolean = false,
    isAmbiancePlaying: Boolean = false,
    duration: String = "",
    viewers: Int = 0,
    latency: String = "",
    category: String = "",
    missionTitle: String = "",
    missionProgress: Int = 0,
    missionGoal: Int = 0,
    onClose: () -> Unit = {},
    onSelectGift: (WebModalGift) -> Unit = {},
    onToggleMute: () -> Unit = {},
    onToggleAmbiance: () -> Unit = {},
    onFollow: () -> Unit = {},
    onShare: () -> Unit = {},
    onCopyLink: () -> Unit = {},
    onReport: () -> Unit = {},
    onExit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (activeModal == null) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { onClose() }
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 384.dp)
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF18181B).copy(alpha = 0.85f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .shadow(24.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .clickable(enabled = false) {}
        ) {
            when (activeModal) {
                WebModalType.Profile -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(80.dp)) {
                            AsyncImage(model = streamerImage, contentDescription = streamerName,
                                modifier = Modifier.fillMaxSize().clip(CircleShape).border(3.dp, Color(0xFFFF3B56), CircleShape),
                                contentScale = ContentScale.Crop)
                            Box(Modifier.align(Alignment.BottomEnd).size(20.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color(0xFF171717), CircleShape), contentAlignment = Alignment.Center) {
                                Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(streamerName.ifEmpty { "adriano" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Box(Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF10B981)), contentAlignment = Alignment.Center) {
                                Text("✓", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(trRaw("Live streamer"), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.05f)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatCol(trRaw("Seguidores"), "$followers")
                            Box(Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))
                            StatCol("Status", status.ifEmpty { trRaw("Online") })
                            Box(Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))
                            StatCol(trRaw("Curtidas"), "$likes")
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(trRaw("Toque para seguir e não perca as próximas lives!"), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f).clip(CircleShape).background(Color(0xFFFF3B56)).clickable { onFollow() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Seguir"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).clickable { onClose() }.padding(horizontal = 20.dp, vertical = 10.dp)) {
                                Text(trRaw("Fechar"), color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }
                WebModalType.Gift -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFF59E0B).copy(alpha = 0.2f)), contentAlignment = Alignment.Center) { Text("🎁", fontSize = 16.sp) }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(trRaw("Enviar Presente"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(trRaw("Escolha um presente"), color = Color(0xFFF59E0B), fontSize = 11.sp)
                            }
                        }
                        Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                            CloseIcon(modifier = Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.6f))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    gifts.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { gift ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                        .clickable { onSelectGift(gift) }
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(gift.icon.ifEmpty { "🎁" }, fontSize = 28.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(gift.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${gift.price} 💎", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    Text(trRaw("Toque em um presente para enviar"), color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                WebModalType.Settings -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Opções da Transmissão"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                            CloseIcon(modifier = Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.6f))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SettingsRow(if (isMuted) trRaw("Ativar som") else trRaw("Silenciar"), if (isMuted) "🔇" else "🔊", if (isMuted) Color(0xFFFB7185) else Color(0xFF34D399)) { onToggleMute() }
                    SettingsRow(if (isAmbiancePlaying) trRaw("Pausar música ambiente") else trRaw("Tocar música ambiente"), "🎵", Color(0xFFF59E0B)) { onToggleAmbiance() }
                    SettingsRow(trRaw("Copiar link da live"), "🔗", Color(0xFF60A5FA)) { onCopyLink() }
                    SettingsRow(trRaw("Compartilhar"), "↗️", Color(0xFF34D399)) { onShare() }
                    SettingsRow(trRaw("Reportar problema"), "⚠️", Color(0xFFA78BFA)) { onReport() }
                }
                WebModalType.Private -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFF59E0B).copy(alpha = 0.2f)).border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) { Text("🔒", fontSize = 24.sp) }
                        Spacer(Modifier.height(12.dp))
                        Text(trRaw("Sala Privada"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("Esta transmissão é privada. Entre em contato com o host para solicitar acesso."), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).clickable { onClose() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Entendi"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                WebModalType.LiveInfo -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.2f)).border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) { Text("🔴", fontSize = 24.sp) }
                        Spacer(Modifier.height(12.dp))
                        Text(trRaw("Transmissão Ao Vivo"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("Estatísticas em tempo real da transmissão."), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoGridCell(trRaw("Duração"), duration.ifEmpty { "--:--" })
                            InfoGridCell(trRaw("Espectadores"), "$viewers")
                            InfoGridCell(trRaw("Latência"), latency.ifEmpty { trRaw("Baixa") })
                            InfoGridCell(trRaw("Categoria"), category.ifEmpty { trRaw("Geral") })
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFFFF3B56)).clickable { onClose() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Fechar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                WebModalType.Mission -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFF59E0B).copy(alpha = 0.2f)).border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) { Text("🎯", fontSize = 24.sp) }
                        Spacer(Modifier.height(12.dp))
                        Text(trRaw("Meta da Live"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(missionTitle.ifEmpty { trRaw("Meta da transmissão") }, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.05f)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(12.dp)) {
                            Column {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(trRaw("Progresso"), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                    Text("$missionProgress / $missionGoal", color = Color(0xFFF59E0B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.1f))) {
                                    Box(Modifier.fillMaxWidth(if (missionGoal > 0) (missionProgress.toFloat() / missionGoal).coerceIn(0f, 1f) else 0f).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Color(0xFFF59E0B)))
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFFF59E0B)).clickable { onClose() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Fechar"), color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                WebModalType.Exit -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(trRaw("Sair da live?"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("Você perderá o chat ao vivo e os presentes fixados."), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).clickable { onClose() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Cancelar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(Modifier.weight(1f).clip(CircleShape).background(Color(0xFFEF4444)).clickable { onExit() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Sair"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

@Composable
private fun SettingsRow(label: String, icon: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable { onClick() }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 16.sp)
            Spacer(Modifier.width(12.dp))
            Text(label, color = Color.White, fontSize = 14.sp)
        }
        Text("›", color = Color.White.copy(alpha = 0.3f), fontSize = 18.sp)
    }
}

@Composable
private fun InfoGridCell(label: String, value: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.05f)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
