package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.livego.app.ui.screens.icons.ShieldIcon

/** Réplica de components/settings/AvatarProtectionScreen.tsx — só design. */
@Composable
fun AvatarProtectionSettingsScreen(
    enabled: Boolean = false,
    description: String = trRaw("Quando ativado, seu avatar ficará protegido: apenas você poderá alterá-lo."),
    onBack: () -> Unit = {},
    onToggle: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Proteção de Avatar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(SettingsCardBg).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF9333EA).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    ShieldIcon(Modifier.size(24.dp), tint = Color(0xFF9333EA))
                }
                Spacer(Modifier.width(12.dp))
                Text(description, color = SettingsTextSecondary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            }

            SettingsCard {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(trRaw("Proteger meu avatar"), color = SettingsTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(2.dp))
                        Text(trRaw("Impede alterações de avatar por terceiros"), color = SettingsTextMuted, fontSize = 12.sp)
                    }
                    WebSwitch(enabled, onToggle)
                }
            }
        }
    }
}
