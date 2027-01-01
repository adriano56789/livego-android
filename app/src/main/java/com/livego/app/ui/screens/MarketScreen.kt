package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.MarketIcon

data class WebMarketItem(val id: String = "", val name: String = "", val description: String = "", val price: String = "", val imageUrl: String = "", val sellerName: String = "")

// Réplica de components/MarketScreen.tsx — marketplace de itens entre usuários.
@Composable
fun MarketScreen(
    items: List<WebMarketItem> = emptyList(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onSelect: (WebMarketItem) -> Unit = {},
    onSell: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Mercado"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF911EFF)).clickable { onSell() }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(trRaw("Vender"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        when {
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            items.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MarketIcon(modifier = Modifier.size(48.dp), tint = Color(0xFF6B7280))
                    Text(trRaw("Nenhum item à venda."), color = Color(0xFF6B7280), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(items) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF1C1C1E)).clickable { onSelect(item) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF27272A))) {
                            coil.compose.AsyncImage(model = item.imageUrl, contentDescription = item.name, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.description, color = Color(0xFF9CA3AF), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.sellerName, color = Color(0xFF6B7280), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        Text(item.price, color = Color(0xFFF59E0B), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
