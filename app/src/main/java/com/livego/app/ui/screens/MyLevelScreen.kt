package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

// Réplica de components/MyLevelScreen.tsx — privilégios do nível atual e próximas recompensas.
@Composable
fun MyLevelScreen(
    level: Int = 1,
    privileges: List<String> = emptyList(),
    nextRewards: List<String> = emptyList(),
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Meu Nível"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // badge do nível
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                PremiumLevelBadge(level = level)
            }
            Text(trRaw("Privilégios atuais (Nível $level)"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            privileges.forEach { p -> PrivilegeRow(p) }
            Text(trRaw("Próximas recompensas"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            nextRewards.forEach { r -> PrivilegeRow(r, locked = true) }
        }
    }
}

@Composable
private fun PrivilegeRow(text: String, locked: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (locked) "🔒" else "✓", fontSize = 14.sp)
        Spacer(Modifier.width(10.dp))
        Text(text, color = if (locked) Color(0xFF6B7280) else Color.White, fontSize = 13.sp)
    }
}
