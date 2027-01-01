package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/PrivateLiveSettingsScreen.tsx — só design. */
@Composable
fun PrivateLiveSettingsScreen(
    privateLiveEnabled: Boolean = false,
    pricePerMinute: Int = 100,
    minimumDuration: Int = 5,
    allowGiftsInPrivate: Boolean = true,
    onBack: () -> Unit = {},
    onToggleEnabled: (Boolean) -> Unit = {},
    onToggleGifts: (Boolean) -> Unit = {},
    onPriceChange: (Int) -> Unit = {},
    onDurationChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Lives Privadas"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(trRaw("Configure como funcionam as lives privadas com pagamento por minuto."), color = SettingsTextSecondary, fontSize = 14.sp)

            SettingsCard {
                PrivateLiveToggleRow(trRaw("Lives privadas"), privateLiveEnabled, onToggleEnabled)
            }
            if (privateLiveEnabled) {
                SettingsCard {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(trRaw("Preço por minuto (diamantes)"), color = SettingsTextSecondary, fontSize = 13.sp)
                        Text("$pricePerMinute 💎", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                SettingsCard {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(trRaw("Duração mínima (minutos)"), color = SettingsTextSecondary, fontSize = 13.sp)
                        Text(trRaw("$minimumDuration min"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                SettingsCard {
                    PrivateLiveToggleRow(trRaw("Permitir presentes na live privada"), allowGiftsInPrivate, onToggleGifts)
                }
            }
        }
    }
}

@Composable
private fun PrivateLiveToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = SettingsTextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        WebSwitch(checked, onToggle)
    }
}
