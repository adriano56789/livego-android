package com.livego.app.ui.screens.settings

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon

/** Réplica de components/settings/PipSettingsModal.tsx — só design. */
@Composable
fun PipSettingsModal(
    isOpen: Boolean,
    autoPipEnabled: Boolean = false,
    onlyDuringCall: Boolean = false,
    onClose: () -> Unit = {},
    onToggleAutoPip: (Boolean) -> Unit = {},
    onToggleOnlyDuringCall: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C1E)).padding(24.dp).clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(trRaw("Configurações de PiP"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseIcon(Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            Text(trRaw("O Picture-in-Picture mantém a transmissão visível enquanto você usa outros apps."), color = SettingsTextSecondary, fontSize = 14.sp)

            PipToggleRow(trRaw("Ativar PiP automaticamente"), trRaw("Ativa o modo PiP quando você sair do app durante uma live"), autoPipEnabled, onToggleAutoPip)
            PipToggleRow(trRaw("Somente durante chamadas"), trRaw("Restringe o PiP a momentos de chamada ativa"), onlyDuringCall, onToggleOnlyDuringCall)

            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(SettingsCyan).clickable { onClose() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Text(trRaw("Concluir"), color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PipToggleRow(title: String, subtitle: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF2C2C2E).copy(alpha = 0.5f)).clickable { onToggle(!checked) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = SettingsTextMuted, fontSize = 12.sp)
        }
        WebSwitch(checked, onToggle)
    }
}
