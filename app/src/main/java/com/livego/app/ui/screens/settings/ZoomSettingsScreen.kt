package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/ZoomSettingsScreen.tsx — só design. */
@Composable
fun ZoomSettingsScreen(
    currentValue: Int = 100,
    onBack: () -> Unit = {},
    onSave: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var value by remember(currentValue) { mutableIntStateOf(currentValue) }

    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Zoom da Interface"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Spacer(Modifier.height(24.dp))
            Text(trRaw("Ajuste o tamanho dos elementos da interface."), color = SettingsTextSecondary, fontSize = 14.sp)

            // valor grande
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                Text("$value", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
                Text("%", color = SettingsCyan, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            }

            // slider
            androidx.compose.material3.Slider(
                value = value.toFloat(),
                onValueChange = { value = it.toInt().coerceIn(80, 150) },
                valueRange = 80f..150f,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = SettingsCyan, activeTrackColor = SettingsCyan, inactiveTrackColor = Color(0xFF3E4146)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("80%", color = SettingsTextMuted, fontSize = 12.sp)
                Text("100%", color = SettingsTextMuted, fontSize = 12.sp)
                Text("150%", color = SettingsTextMuted, fontSize = 12.sp)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SettingsCardBg).clickable { value = (value - 10).coerceAtLeast(80) }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text("−10%", color = SettingsTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SettingsCardBg).clickable { value = (value + 10).coerceAtMost(150) }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text("+10%", color = SettingsTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SettingsCardBg).clickable { value = 100 }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text(trRaw("Redefinir"), color = SettingsCyan, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(SettingsPurple).clickable { onSave(value) }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                Text(trRaw("Salvar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
