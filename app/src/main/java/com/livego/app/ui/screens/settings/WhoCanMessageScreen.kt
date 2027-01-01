package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

/** Réplica de components/settings/WhoCanMessageScreen.tsx — só design. */
@Composable
fun WhoCanMessageScreen(
    currentValue: String = "everyone",
    onBack: () -> Unit = {},
    onSave: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selected by remember(currentValue) { mutableStateOf(currentValue) }
    val options = listOf(
        "everyone" to trRaw("Todos"),
        "followers" to trRaw("Apenas seguidores"),
        "mutual" to trRaw("Seguidores mútuos"),
        "vip" to trRaw("Somente VIP"),
        "nobody" to trRaw("Ninguém"),
    )

    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Quem pode me enviar mensagens"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(trRaw("Escolha quem pode iniciar conversas com você."), color = SettingsTextSecondary, fontSize = 14.sp)

            SettingsCard {
                options.forEachIndexed { index, (code, label) ->
                    if (index > 0) RowDivider()
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = code }.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = SettingsTextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        WebSwitch(selected == code, { selected = code })
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(SettingsPurple).clickable { onSave(selected) }.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Salvar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
