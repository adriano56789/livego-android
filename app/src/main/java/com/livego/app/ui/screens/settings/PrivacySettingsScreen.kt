package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

/** Réplica de components/settings/PrivacySettingsScreen.tsx — só design. */
@Composable
fun PrivacySettingsScreen(
    whoCanMessage: String = "everyone",
    avatarProtectionEnabled: Boolean = false,
    showLocation: Boolean = false,
    showActiveStatus: Boolean = true,
    pipAutoEnabled: Boolean = false,
    onBack: () -> Unit = {},
    onWhoCanMessage: () -> Unit = {},
    onAvatarProtection: () -> Unit = {},
    onShowLocation: () -> Unit = {},
    onActiveStatus: (Boolean) -> Unit = {},
    onPipSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = androidx.compose.ui.Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color(0xFFD1D5DB))
            }
            Text(trRaw("Privacidade"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsCard {
                SettingsNavRow(label = trRaw("Quem pode me enviar mensagens"), value = whoCanMessageLabel(whoCanMessage), onClick = onWhoCanMessage)
                RowDivider()
                SettingsNavRow(label = trRaw("Proteção de avatar"), value = if (avatarProtectionEnabled) trRaw("Ativada") else trRaw("Desativada"), onClick = onAvatarProtection)
            }
            SettingsCard {
                ToggleNavRow(label = trRaw("Mostrar minha localização"), value = showLocation, onClick = onShowLocation)
                RowDivider()
                ToggleNavRow(label = trRaw("Status de atividade"), value = showActiveStatus, onClick = { onActiveStatus(!showActiveStatus) })
            }
            SettingsCard {
                SettingsNavRow(label = trRaw("Configurações de PiP"), value = if (pipAutoEnabled) trRaw("Ativado") else trRaw("Desativado"), onClick = onPipSettings)
            }
        }
    }
}

internal fun whoCanMessageLabel(code: String): String = when (code) {
    "everyone" -> trRaw("Todos")
    "followers" -> trRaw("Seguidores")
    "mutual" -> trRaw("Seguidores mútuos")
    "vip" -> trRaw("Somente VIP")
    "nobody" -> trRaw("Ninguém")
    else -> code
}

@Composable
private fun ToggleNavRow(label: String, value: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, color = SettingsTextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        WebSwitch(value, { })
    }
}
