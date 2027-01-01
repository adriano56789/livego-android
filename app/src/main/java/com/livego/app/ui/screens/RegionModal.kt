package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.GlobeIcon

data class WebCountry(val code: String, val name: String)

// Réplica de components/RegionModal.tsx — sheet de seleção de região (grade 4 colunas de bandeiras).
@Composable
fun RegionModal(
    isOpen: Boolean,
    countries: List<WebCountry> = emptyList(),
    selectedCountryCode: String = "",
    onClose: () -> Unit = {},
    onSelectRegion: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    val list = buildList {
        add(WebCountry("ICON_GLOBE", trRaw("Global")))
        addAll(countries.filter { it.code != "ICON_GLOBE" })
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.03f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF1E1E22).copy(alpha = 0.95f))
                .padding(16.dp)
                .heightIn(max = 560.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trRaw("Selecione uma região"), color = Color(0xFFE5E7EB), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                CloseIcon(modifier = Modifier.size(20.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                items(list, key = { it.code }) { country ->
                    val isSelected = selectedCountryCode == country.code
                    val isGlobe = country.code == "ICON_GLOBE"
                    val code = country.code.uppercase()
                    // limpa prefixo "BR " do nome como o web
                    val name = country.name.replace(Regex("^$code\\s*[-–]?\\s*", RegexOption.IGNORE_CASE), "")
                        .ifEmpty { country.name }
                        .replaceFirstChar { it.uppercase() }
                    Column(
                        modifier = Modifier.clickable { onSelectRegion(country.code) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF2C2C2E) else Color(0xFF2C2C2E))
                                .then(
                                    if (isSelected) Modifier.border(2.dp, Color(0xFF00B4FF), RoundedCornerShape(12.dp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGlobe) {
                                GlobeIcon(modifier = Modifier.size(24.dp), tint = Color(0xFFD1D5DB))
                            } else {
                                AsyncImage(
                                    model = "https://flagcdn.com/w80/${country.code.lowercase()}.png",
                                    contentDescription = name,
                                    modifier = Modifier.size(width = 32.dp, height = 22.dp).clip(RoundedCornerShape(3.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        if (isGlobe) {
                            Text(trRaw("Global"), color = if (isSelected) Color.White else Color(0xFF8E8E93), fontSize = 10.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        } else {
                            Text(code, color = if (isSelected) Color.White else Color(0xFF8E8E93).copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(name, color = if (isSelected) Color.White else Color(0xFF8E8E93), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
