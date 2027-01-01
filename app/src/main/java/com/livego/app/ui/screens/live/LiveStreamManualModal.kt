package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.livego.app.ui.screens.icons.CloseIcon

data class ManualSection(val title: String = "", val content: List<String> = emptyList())

/** Réplica de components/live/LiveStreamManualModal.tsx — modal do manual de transmissão. */
@Composable
fun LiveStreamManualModal(
    sections: List<ManualSection> = emptyList(),
    isLoading: Boolean = false,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp).fillMaxHeight(0.8f)
                .clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C1E))
                .clickable(enabled = false) {}
        ) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(trRaw("Manual de Transmissão"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseIcon(Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF374151)))
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (isLoading) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(trRaw("Carregando..."), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }
                } else if (sections.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(trRaw("Manual indisponível."), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }
                } else {
                    sections.forEach { section ->
                        Column {
                            Text(section.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            section.content.forEach { p ->
                                Text(p, color = Color(0xFFD1D5DB), fontSize = 14.sp)
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
