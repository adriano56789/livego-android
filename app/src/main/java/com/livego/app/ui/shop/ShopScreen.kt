package com.livego.app.ui.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ShopItem
import com.livego.app.data.ShopResponse
import com.livego.app.ui.components.CategoryChip
import com.livego.app.ui.components.ConfirmDialog
import com.livego.app.ui.components.EmptyState
import com.livego.app.ui.components.LoadingBox
import com.livego.app.ui.components.TopBar
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/** Loja — equivalente ao ShopScreen web: abas mochilas/quadros/carros/
 * bolhas/aneis/avatars com grid de itens e compra com diamantes. */
@Composable
fun ShopScreen(onBack: () -> Unit) {
    val tabs = listOf(
        "mochilas" to "🎒 Mochilas", "quadros" to "🖼️ Quadros",
        "carros" to "🚗 Carros", "bolhas" to "💬 Bolhas",
        "aneis" to "💍 Anéis", "avatars" to "👤 Avatares",
    )
    var tab by remember { mutableStateOf("mochilas") }
    var items by remember { mutableStateOf<List<ShopItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var buyTarget by remember { mutableStateOf<ShopItem?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    fun load(category: String) {
        scope.launch {
            loading = true
            try {
                val res: ShopResponse = when (category) {
                    "mochilas" -> ApiClient.api.getBackpacks()
                    "quadros" -> ApiClient.api.getFrames()
                    "carros" -> ApiClient.api.getCars()
                    "bolhas" -> ApiClient.api.getBubbles()
                    "aneis" -> ApiClient.api.getRings()
                    "avatars" -> ApiClient.api.getAvatars()
                    else -> ApiClient.api.getBackpacks()
                }
                items = res.items.ifEmpty {
                    res.data ?: when (category) {
                        "mochilas" -> res.backpacks
                        "quadros" -> res.frames
                        "carros" -> res.cars
                        "bolhas" -> res.bubbles
                        "aneis" -> res.rings
                        "avatars" -> res.avatars
                        else -> null
                    } ?: emptyList()
                }
            } catch (_: Exception) {
                items = emptyList()
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(tab) { load(tab) }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Loja", onBack) {
            Text("💎 ${me?.diamonds ?: 0}", color = Color(0xFFFBBF24),
                fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tabs) { (code, label) ->
                CategoryChip(label, tab == code) { tab = code }
            }
        }
        Spacer(Modifier.height(8.dp))
        msg?.let {
            Text(it, color = AccentCyan, fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp))
        }

        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) {
            EmptyState(Icons.Default.CardGiftcard, "Nenhum item nesta categoria.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    ShopItemCard(item) { buyTarget = item }
                }
            }
        }
    }

    buyTarget?.let { item ->
        ConfirmDialog(
            title = "Comprar ${item.name}?",
            message = "Custa 💎 ${item.price} diamantes.",
            confirmText = "Comprar",
            onConfirm = {
                scope.launch {
                    try {
                        ApiClient.api.purchaseShopItem(tab, item.id)
                        msg = "${item.name} comprado!"
                        load(tab)
                    } catch (_: Exception) {
                        msg = "Diamantes insuficientes"
                    }
                }
            },
            onDismiss = { buyTarget = null },
        )
    }
}

@Composable
private fun ShopItemCard(item: ShopItem, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (item.equipped || item.active) Color(0x263B82F6) else BgCard)
            .clickable(onClick = onClick).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(item.icon ?: "🎁", fontSize = 30.sp)
        Spacer(Modifier.height(6.dp))
        Text(item.name, color = TextPrimary, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        if (item.equipped || item.active) {
            Text("Equipado", color = AccentCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        } else {
            Text("💎 ${item.price}", color = Color(0xFFFBBF24), fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}
