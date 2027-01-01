package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.models.*

@Composable
fun BeautyPanelFromModels(
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var state by remember { mutableStateOf(BeautyState()) }
    var intensity by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A))
            .padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(trRaw("Painel de Embelezamento"), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onClose) { Text(trRaw("Fechar"), color = Color.White) }
        }

        LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            items(MainPanelTabId.values().toList()) { tab ->
                val selected = state.activeTab == tab
                Text(
                    text = tab.name,
                    color = if (selected) Color(0xFFFFD700) else Color.White,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .clickable { state = state.copy(activeTab = tab) },
                    fontSize = 12.sp,
                )
            }
        }

        when (state.activeTab) {
            MainPanelTabId.BELEZA -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(BelezaToolId.values().toList()) { tool ->
                        val selected = state.subPanel == SubPanelId.SUAVIZAR_PELE && tool == BelezaToolId.SUAVIZAR_PELE
                        Text(
                            text = tool.name,
                            color = if (selected) Color(0xFFFFD700) else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp).clickable {
                                state = state.copy(subPanel = if (tool == BelezaToolId.SUAVIZAR_PELE) SubPanelId.SUAVIZAR_PELE else SubPanelId.NONE)
                            },
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MainPanelTabId.FILTRO -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(FilterPresetId.values().toList()) { f ->
                        Text(
                            text = f.name,
                            color = if (state.filterId == f) Color(0xFFFFD700) else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp).clickable { state = state.copy(filterId = f) },
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MainPanelTabId.MODELOS -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(ModeloPresetId.values().toList()) { m ->
                        Text(
                            text = m.name,
                            color = if (state.modeloId == m) Color(0xFFFFD700) else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp).clickable { state = state.copy(modeloId = m) },
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MainPanelTabId.EFEITOS -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(EfeitoPresetId.values().toList()) { e ->
                        Text(
                            text = e.name,
                            color = if (state.efeitoId == e) Color(0xFFFFD700) else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp).clickable { state = state.copy(efeitoId = e) },
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MainPanelTabId.CORPO -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(CorpoToolId.values().toList()) { c ->
                        Text(
                            text = c.name,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp).clickable { },
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MainPanelTabId.MAQUIAGEM -> {
                LazyRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    items(MakeupSubCategoryId.values().toList()) { m ->
                        Text(
                            text = m.name,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp),
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(trRaw("Intensidade: $intensity"), color = Color.White, fontSize = 12.sp)
        Slider(
            value = intensity.toFloat(),
            onValueChange = { intensity = it.toInt() },
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}