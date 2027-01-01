package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.services.tebeauty.TeUIProperty
import com.livego.app.services.tebeauty.displayName
import com.livego.app.services.tebeauty.UIState
import com.livego.app.services.tebeauty.iconUrl

/** Réplica de components/live/TeBeautyPanel.tsx — painel de embelezamento estilo TEBeautyDemo. */
@Composable
fun TeBeautyPanel(
    tabs: List<String> = emptyList(),
    activeTab: Int = 0,
    subGroups: List<String> = emptyList(),
    items: List<TeUIProperty> = emptyList(),
    drilled: Boolean = false,
    title: String = "",
    showSeek: Boolean = false,
    seekValue: Float = 0f,
    seekRangeMin: Float = 0f,
    seekRangeMax: Float = 100f,
    hasMakeupSwitch: Boolean = false,
    makeupMode: String = "makeup",
    comparing: Boolean = false,
    onClose: () -> Unit = {},
    onSelectTab: (Int) -> Unit = {},
    onSelectSubGroup: (String) -> Unit = {},
    onClickItem: (TeUIProperty) -> Unit = {},
    onSeekTo: (Float) -> Unit = {},
    onToggleMakeupMode: () -> Unit = {},
    onRevert: () -> Unit = {},
    onBack: () -> Unit = {},
    onCompare: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        // overlay "Original" durante compare
        if (comparing) {
            Box(Modifier.fillMaxWidth().height(200.dp).background(Color.Black.copy(alpha = 0.35f)), contentAlignment = Alignment.Center) {
                Text(trRaw("Original"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
        // seekbar 35dp acima do painel
        if (showSeek) {
            Row(Modifier.fillMaxWidth().height(35.dp).padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hasMakeupSwitch) {
                    Row(
                        Modifier.width(95.dp).height(30.dp).clip(RoundedCornerShape(50))
                            .background(Color.White).border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50))
                    ) {
                        listOf("makeup" to "Maquiagem", "filter" to "Filtro").forEach { (mode, label) ->
                            Box(
                                Modifier.weight(1f).fillMaxHeight()
                                    .background(if (makeupMode == mode) Color.Black.copy(alpha = 0.75f) else Color.Transparent)
                                    .clickable { if (makeupMode != mode) onToggleMakeupMode() },
                                contentAlignment = Alignment.Center
                            ) { Text(label, color = if (makeupMode == mode) Color.White else Color.Black.copy(alpha = 0.6f), fontSize = 11.sp) }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Slider(
                    value = seekValue, onValueChange = onSeekTo,
                    valueRange = seekRangeMin..seekRangeMax,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f).height(30.dp)
                )
                // compare btn 25dp
                Box(Modifier.size(25.dp).clip(RoundedCornerShape(4.dp)).clickable { }, contentAlignment = Alignment.Center) {
                    Text("◉", color = Color.White.copy(alpha = if (comparing) 1f else 0.85f), fontSize = 16.sp)
                }
            }
        }
        // painel bg 0x66000000
        Column(Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.4f))) {
            // title 40dp
            Box(Modifier.fillMaxWidth().height(40.dp)) {
                if (!drilled) {
                    Row(Modifier.fillMaxHeight()) {
                        Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                            tabs.forEachIndexed { i, tab ->
                                val sel = i == activeTab
                                Text(
                                    tab, color = if (sel) Color.White else Color.White.copy(alpha = 0.6f),
                                    fontSize = 14.sp, fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp).clickable { onSelectTab(i) }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 10.dp)) {
                            Box(Modifier.width(1.dp).height(24.dp).background(Color(0xFFCCCCCC)))
                            Text("↺", color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp, modifier = Modifier.padding(horizontal = 4.dp).clickable { onRevert() })
                            Text(trRaw("Reverter"), color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                            Text("×", color = Color.White.copy(alpha = 0.6f), fontSize = 18.sp, modifier = Modifier.padding(start = 6.dp).clickable { onClose() })
                        }
                    }
                } else {
                    Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                        Text("‹", color = Color.White, fontSize = 20.sp, modifier = Modifier.padding(start = 15.dp).clickable { onBack() })
                        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(horizontal = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Text("×", color = Color.White.copy(alpha = 0.6f), fontSize = 18.sp, modifier = Modifier.padding(end = 12.dp).clickable { onClose() })
                    }
                }
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.1f)))
            }
            // sub-abas 32dp
            if (subGroups.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    subGroups.forEach { g ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).height(24.dp).background(Color.White.copy(alpha = 0.12f))
                                .clickable { onSelectSubGroup(g) }.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(g, color = Color.White, fontSize = 11.sp) }
                    }
                }
            }
            // itens 125dp
            Row(Modifier.fillMaxWidth().height(125.dp).padding(horizontal = 4.dp, vertical = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (items.isEmpty()) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(trRaw("Selecione um grupo acima"), color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
                    }
                }
                items.forEach { p ->
                    Column(
                        Modifier.width(72.dp).height(90.dp).padding(top = 4.dp).clickable { onClickItem(p) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                                .border(1.dp, if (p.uiState != UIState.INIT) Color.White.copy(alpha = 0.9f) else Color.Transparent, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconUrl(p.icon).isNotEmpty()) {
                                coil.compose.AsyncImage(model = iconUrl(p.icon), contentDescription = displayName(p), modifier = Modifier.size(48.dp), alpha = if (p.sdkParam == null && p.uiState == UIState.INIT) 0.5f else 1f)
                            } else {
                                Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)))
                            }
                        }
                        Text(displayName(p), color = if (p.uiState != UIState.INIT) Color.White else Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp).widthIn(max = 56.dp))
                        Box(Modifier.padding(top = 2.dp).size(3.dp).clip(CircleShape).background(if (p.uiState != UIState.INIT) Color.White else Color.Transparent))
                    }
                }
            }
        }
    }
}
