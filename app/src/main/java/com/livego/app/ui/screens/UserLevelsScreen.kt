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

data class WebLevelInfo(val level: Int, val name: String = "", val minPoints: Int = 0, val maxPoints: Int = 0, val rewards: List<String> = emptyList(), val isCurrent: Boolean = false)

// Réplica de components/UserLevelsScreen.tsx — lista de todos os níveis com recompensas.
@Composable
fun UserLevelsScreen(
    currentLevel: Int = 1,
    levels: List<WebLevelInfo> = emptyList(),
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Níveis"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            levels.forEach { lvl ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (lvl.isCurrent || lvl.level == currentLevel) Color(0xFF911EFF).copy(alpha = 0.15f) else Color(0xFF1C1C1E))
                        .border(if (lvl.isCurrent || lvl.level == currentLevel) 1.dp else 0.dp, Color(0xFF911EFF).copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF27272A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${lvl.level}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(trRaw("Nível ${lvl.level}"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            if (lvl.isCurrent || lvl.level == currentLevel) {
                                Spacer(Modifier.width(8.dp))
                                Text(trRaw("ATUAL"), color = Color(0xFF911EFF), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF911EFF).copy(alpha = 0.2f)).padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }
                        if (lvl.name.isNotEmpty()) Text(lvl.name, color = Color(0xFF9CA3AF), fontSize = 12.sp)
                        if (lvl.rewards.isNotEmpty()) {
                            Text(lvl.rewards.joinToString(" · "), color = Color(0xFFF59E0B), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }
}
