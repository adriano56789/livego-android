package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/PushSettingsScreen.tsx — só design. */
data class PushFollowedStreamer(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val isLive: Boolean = false,
)

@Composable
fun PushSettingsScreen(
    streamers: List<PushFollowedStreamer> = emptyList(),
    enabledIds: Set<String> = emptySet(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onToggle: (String, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Notificações de Lives"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(trRaw("Receba alertas quando os streamers que você segue entrarem ao vivo."), color = SettingsTextSecondary, fontSize = 14.sp)

            if (isLoading) {
                repeat(3) {
                    Box(Modifier.fillMaxWidth().height(72.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(SettingsCardBg))
                }
            } else if (streamers.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("Você ainda não segue nenhum streamer."), color = SettingsTextMuted, fontSize = 14.sp)
                }
            } else {
                streamers.forEach { streamer ->
                    val enabled = streamer.id in enabledIds
                    Row(
                        Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(SettingsCardBg).clickable { onToggle(streamer.id, !enabled) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(48.dp).clip(CircleShape)) {
                            AsyncImage(model = streamer.avatarUrl.ifEmpty { null }, contentDescription = streamer.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(streamer.name, color = SettingsTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                if (streamer.isLive) {
                                    Box(Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp)).background(Color(0xFFEF4444)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        WebSwitch(enabled, { onToggle(streamer.id, !enabled) })
                    }
                }
            }
        }
    }
}
