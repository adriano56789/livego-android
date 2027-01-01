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
import com.livego.app.ui.screens.icons.LiveGoLogo
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/AppVersionScreen.tsx — só design. */
@Composable
fun AppVersionScreen(
    currentVersion: String = "1.0.0",
    latestVersion: String = "1.0.0",
    hasUpdate: Boolean = false,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(16.dp)) {
            Box(Modifier.size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(48.dp))
            LiveGoLogo(Modifier.width(192.dp))
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Versão atual do aplicativo"), color = SettingsTextSecondary, fontSize = 14.sp)

            Spacer(Modifier.height(48.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1C1C1E)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VersionRow(trRaw("Versão atual"), trRaw("v$currentVersion"))
                VersionRow(trRaw("Versão mais recente"), trRaw("v$latestVersion"))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(trRaw("Status"), color = Color(0xFF8E8E93), fontSize = 16.sp)
                    Text(
                        if (hasUpdate) trRaw("Atualização disponível") else trRaw("Em dia"),
                        color = if (hasUpdate) Color(0xFFFBBF24) else Color(0xFF4ADE80),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF8E8E93), fontSize = 16.sp)
        Text(value, color = Color.White, fontSize = 16.sp)
    }
}
