package com.livego.app.ui.shop

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ShopItem
import com.livego.app.data.ShopResponse
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Loja — equivalente ao ShopScreen web:
 * header glass-strong "Loja" + saldo de diamantes, abas com pills
 * (Mochilas/Quadros/Carros/Bolhas/Anéis/Avatares), grid de cards com
 * imagem, badges Possuído/Equipado, preço em ouro e botões
 * Comprar/Equipar/Ativo. Compra debita diamantes via API.
 */
@Composable
fun ShopScreen(
    onBack: () -> Unit,
    onOpenWallet: () -> Unit = {},
) {
    val tabs = listOf(
        "mochilas" to "🎒 Mochilas", "quadros" to "🖼️ Quadros",
        "carros" to "🏎️ Carros", "bolhas" to "💬 Bolhas",
        "aneis" to "💍 Anéis", "avatars" to "👤 Avatares",
    )
    var tab by remember { mutableStateOf("mochilas") }
    var items by remember { mutableStateOf<List<ShopItem>>(emptyList()) }
    var inventory by remember { mutableStateOf<com.livego.app.data.ShopInventoryResponse?>(null) }
    var loading by remember { mutableStateOf(true) }
    var buyTarget by remember { mutableStateOf<ShopItem?>(null) }
    var ownedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var msg by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    fun load(category: String) {
        scope.launch {
            loading = true
            try {
                // Mesmas rotas do web (shopAPI.*): GET /api/shop/{cat} → array puro
                items = when (category) {
                    "quadros" -> ApiClient.api.getFrames()
                    "carros" -> ApiClient.api.getCars()
                    "bolhas" -> ApiClient.api.getBubbles()
                    "aneis" -> ApiClient.api.getRings()
                    "avatars" -> ApiClient.api.getAvatars()
                    else -> ApiClient.api.getBackpacks()
                }
                // Inventário real do usuário — GET /api/shop/user/{id}/inventory
                inventory = try {
                    ApiClient.api.getShopInventory(me?.id ?: "")
                } catch (_: Exception) { null }
                ownedIds = inventory?.idsFor(category) ?: emptySet()
            } catch (_: Exception) {
                items = emptyList()
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(tab) { load(tab) }

    Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0C))) {
        // Header glass-strong: voltar | Loja | diamantes
        Row(
            Modifier.fillMaxWidth()
                .background(GlassBg)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(20.dp))
            }
            Text(trRaw("Loja"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🪙", fontSize = 14.sp)
                Spacer(Modifier.width(4.dp))
                Text(
                    "%,d".format(me?.diamonds ?: 0),
                    color = Color(0xFFFBBF24), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(28.dp))
        }

        // Abas — pills roláveis (azul ativo / cinza inativo)
        androidx.compose.foundation.lazy.LazyRow(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tabs.size) { i ->
                val (code, label) = tabs[i]
                val selected = tab == code
                Box(
                    Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Color(0xFF3B82F6) else Color(0xFF374151))
                        .clickable { tab = code }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        trRaw(label), color = if (selected) Color.White else Color(0xFFD1D5DB),
                        fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                    )
                }
            }
        }

        msg?.let {
            Text(it, color = AccentCyan, fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        // Grid de itens
        if (loading) {
            LoadingBox(Modifier.fillMaxSize())
        } else if (items.isEmpty()) {
            EmptyState(Icons.Default.Info, trRaw("Nenhum item nesta categoria."))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    ShopItemCard(
                        item = item,
                        owned = item.id in ownedIds || item.owned || item.equipped || item.active,
                        equipped = item.equipped || item.active || item.id == inventory?.equippedIdFor(tab)
                            || (tab == "bolhas" && me?.activeBubbleId == item.id),
                        canAfford = (me?.diamonds ?: 0) >= item.price,
                        canEquip = tab == "bolhas" || tab == "avatars",
                        onBuy = { buyTarget = item },
                        onEquip = {
                            scope.launch {
                                busy = true
                                try {
                                    val res = ApiClient.api.equipShopItem(tab, item.id, mapOf("userId" to (me?.id ?: "")))
                                    if (res["success"] == true) {
                                        msg = trRaw("${item.name} equipado!")
                                        if (tab == "avatars") {
                                            val avatar = res["currentAvatar"] as? Map<*, *>
                                            val url = avatar?.get("imageUrl") as? String
                                            me?.let { u -> AuthStore.updateUser(u.copy(avatarUrl = url ?: u.avatarUrl, avatar = url ?: u.avatar)) }
                                        }
                                        if (tab == "bolhas") {
                                            me?.let { u -> AuthStore.updateUser(u.copy(activeBubbleId = item.id)) }
                                        }
                                        load(tab)
                                    } else {
                                        msg = res["message"] as? String ?: trRaw("Erro ao equipar")
                                    }
                                } catch (_: Exception) {
                                    msg = trRaw("Erro ao equipar")
                                }
                                busy = false
                            }
                        },
                    )
                }
            }
        }
    }

    buyTarget?.let { item ->
        ConfirmDialog(
            title = trRaw("Comprar ${item.name}?"),
            message = trRaw("Custa 🪙 ${item.price} diamantes."),
            confirmText = trRaw("Comprar"),
            onConfirm = {
                scope.launch {
                    busy = true
                    try {
                        if ((me?.diamonds ?: 0) < item.price) {
                            onOpenWallet()
                        } else {
                            val res = ApiClient.api.purchaseShopItem(tab, item.id, mapOf("userId" to (me?.id ?: "")))
                            if (res["success"] == true) {
                                val remaining = (res["userDiamonds"] as? Number)?.toInt()
                                    ?: (res["diamonds"] as? Number)?.toInt()
                                me?.let { u -> AuthStore.updateUser(u.copy(diamonds = remaining ?: (u.diamonds - item.price))) }
                                // bolhas: comprar já equipa (igual ao web)
                                if (tab == "bolhas") {
                                    try {
                                        ApiClient.api.equipShopItem("bolhas", item.id, mapOf("userId" to (me?.id ?: "")))
                                        AuthStore.currentUser?.let { u ->
                                            AuthStore.updateUser(u.copy(activeBubbleId = item.id))
                                        }
                                    } catch (_: Exception) {}
                                }
                                msg = trRaw("${item.name} comprado!")
                                load(tab)
                            } else {
                                msg = res["message"] as? String ?: trRaw("Diamantes insuficientes")
                            }
                        }
                    } catch (_: Exception) {
                        msg = trRaw("Erro ao comprar")
                    }
                    busy = false
                    buyTarget = null
                }
            },
            onDismiss = { buyTarget = null },
        )
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    canEquip: Boolean,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1F2937))
            .border(1.dp, Color(0xFF374151), RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        // Imagem do item
        Box(
            Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF111827)),
            contentAlignment = Alignment.Center,
        ) {
            val img = item.image ?: item.imageUrl ?: item.icon
            if (!img.isNullOrBlank() && (img.startsWith("http") || img.startsWith("/"))) {
                Image(
                    painter = rememberAsyncImagePainter(img),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(item.icon ?: item.image ?: "🎁", fontSize = 36.sp)
            }
            // badges
            when {
                equipped -> ShopBadge(trRaw("Equipado"), Color(0xFF22C55E), Alignment.TopEnd)
                owned -> ShopBadge(trRaw("Possuído"), Color(0xFF3B82F6), Alignment.TopEnd)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(item.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!item.description.isNullOrBlank()) {
            Text(item.description, color = Color(0xFF9CA3AF), fontSize = 12.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        val durDays = item.durationDays ?: item.duration
        if (durDays != null && durDays > 0) {
            Text(trRaw("Duração: $durDays dias"), color = Color(0xFFA78BFA), fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🪙", fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                "%,d".format(item.price),
                color = Color(0xFFFBBF24), fontSize = 14.sp, fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            when {
                !owned -> {
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp))
                            .background(if (canAfford) Color(0xFF3B82F6) else Color(0xFF4B5563))
                            .clickable(enabled = canAfford, onClick = onBuy)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(trRaw("Comprar"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                canEquip && !equipped -> {
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFA855F7))
                            .clickable(onClick = onEquip)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(trRaw("Equipar"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                equipped -> {
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF22C55E))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(trRaw("Ativo"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.ShopBadge(text: String, color: Color, alignment: Alignment) {
    Box(
        Modifier.align(alignment).padding(6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
