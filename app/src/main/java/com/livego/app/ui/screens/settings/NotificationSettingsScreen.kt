package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.livego.app.ui.screens.icons.BackIcon
import androidx.compose.foundation.shape.RoundedCornerShape

/** Réplica de components/settings/NotificationSettingsScreen.tsx — só design. */
@Composable
fun NotificationSettingsScreen(
    pushNotificationsEnabled: Boolean = false,
    emailNotificationsEnabled: Boolean = false,
    soundEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    liveStartNotifications: Boolean = false,
    giftNotifications: Boolean = false,
    chatNotifications: Boolean = false,
    hasPermission: Boolean = false,
    onBack: () -> Unit = {},
    onTogglePush: (Boolean) -> Unit = {},
    onToggleEmail: (Boolean) -> Unit = {},
    onToggleSound: (Boolean) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onToggleLiveStart: (Boolean) -> Unit = {},
    onToggleGifts: (Boolean) -> Unit = {},
    onToggleChat: (Boolean) -> Unit = {},
    onRequestPermission: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Notificações"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (!hasPermission) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1F26).copy(alpha = 0.6f))
                        .border(1.dp, Color(0xFF00DADE).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(trRaw("Permissões de notificação"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(trRaw("Ative as notificações para receber alertas de lives, presentes e mensagens."), color = SettingsTextSecondary, fontSize = 13.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(SettingsCyan).clickable { onRequestPermission() }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(trRaw("Ativar"), color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            SettingsCard {
                SettingsNavRow(label = trRaw("Notificações push"), value = if (pushNotificationsEnabled) trRaw("Ativadas") else trRaw("Desativadas"), onClick = { onTogglePush(!pushNotificationsEnabled) }, showChevron = false)
                RowDivider()
                SettingsNavRow(label = trRaw("Notificações por e-mail"), value = if (emailNotificationsEnabled) trRaw("Ativadas") else trRaw("Desativadas"), onClick = { onToggleEmail(!emailNotificationsEnabled) }, showChevron = false)
            }

            SettingsCard {
                ToggleRow(trRaw("Som das notificações"), soundEnabled, onToggleSound)
                RowDivider()
                ToggleRow(trRaw("Vibração"), vibrationEnabled, onToggleVibration)
            }

            SettingsCard {
                ToggleRow(trRaw("Início de transmissões"), liveStartNotifications, onToggleLiveStart)
                RowDivider()
                ToggleRow(trRaw("Recebimento de presentes"), giftNotifications, onToggleGifts)
                RowDivider()
                ToggleRow(trRaw("Mensagens de chat"), chatNotifications, onToggleChat)
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = SettingsTextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        WebSwitch(checked, onToggle)
    }
}

@Composable
internal fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(SettingsRowDivider))
}
