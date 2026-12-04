package com.livego.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.ChevronRightIcon

// Paleta fiel das telas de settings do web (iOS-style dark)
internal val SettingsBg = Color.Black
internal val SettingsCardBg = Color(0xFF1C1F26).copy(alpha = 0.6f)
internal val SettingsCardBorder = Color.White.copy(alpha = 0.04f)
internal val SettingsRowDivider = Color.White.copy(alpha = 0.03f)
internal val SettingsTextPrimary = Color(0xFFE4E4E7)
internal val SettingsTextSecondary = Color(0xFF71717A)
internal val SettingsTextMuted = Color(0xFF52525B)
internal val SettingsCyan = Color(0xFF00DADE)
internal val SettingsSwitchOff = Color(0xFF3E4146)
internal val SettingsPurple = Color(0xFF9654FF)

/** Switch idêntico ao CustomSwitch do web: 46x26, on = ciano #00DADE c/ glow. */
@Composable
fun WebSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(46.dp).height(26.dp)
            .clip(CircleShape)
            .background(if (checked) SettingsCyan else SettingsSwitchOff)
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = if (checked) 24.dp else 4.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** Header padrão das sub-telas: chevron `<` à esquerda + título. */
@Composable
fun SettingsSubHeader(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp)) {
        Box(Modifier.align(Alignment.CenterStart).size(40.dp).clip(CircleShape).clickable { onBack() }, contentAlignment = Alignment.Center) {
            BackIcon(Modifier.size(24.dp), tint = Color.White)
        }
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
    }
}

/** Card container das listas de settings (rounded-2xl, borda sutil). */
@Composable
fun SettingsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SettingsCardBg)
            .border(1.dp, SettingsCardBorder, RoundedCornerShape(16.dp)),
        content = content
    )
}

/** Linha de navegação com label + valor opcional + chevron. */
@Composable
fun SettingsNavRow(label: String, value: String = "", onClick: () -> Unit, modifier: Modifier = Modifier, showChevron: Boolean = true) {
    Row(
        modifier = modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SettingsTextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, color = SettingsTextMuted, fontSize = 15.sp)
            Spacer(Modifier.width(4.dp))
        }
        if (showChevron) ChevronRightIcon(Modifier.size(18.dp), tint = SettingsTextMuted)
    }
}
