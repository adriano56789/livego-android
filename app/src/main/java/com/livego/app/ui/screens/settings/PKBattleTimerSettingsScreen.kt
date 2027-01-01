package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.ChevronRightIcon
import androidx.compose.foundation.shape.RoundedCornerShape

/** Réplica de components/settings/PKBattleTimerSettingsScreen.tsx — só design. */
@Composable
fun PKBattleTimerSettingsScreen(
    isOpen: Boolean,
    selectedMinutes: Int = 7,
    onBack: () -> Unit = {},
    onSave: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selected by remember(isOpen) { mutableIntStateOf(selectedMinutes) }
    val options = listOf(7, 5, 12, 20)

    Box(modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = if (isOpen) 0.5f else 0f)).clickable { onBack() }, contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(Color(0xFF1C1C1E)).padding(24.dp).clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(trRaw("Configurações"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(trRaw("Tempo da batalha"), color = Color(0xFFD1D5DB), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)) {
                options.forEach { m ->
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(if (selected == m) Color(0xFF9333EA) else Color(0xFF2C2C2E))
                            .clickable { selected = m }
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                    ) {
                        Text(trRaw("$m min"), color = if (selected == m) Color.White else Color(0xFFE5E7EB), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                    .background(BrushLinearPurple)
                    .clickable { onSave(selected) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Salvar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private val BrushLinearPurple = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)))
