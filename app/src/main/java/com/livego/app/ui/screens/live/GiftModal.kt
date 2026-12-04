package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon

data class ShopGift(
    val id: String = "",
    val name: String = "",
    val icon: String = "",
    val category: String = "",
    val price: Int = 0,
)

private val GIFT_TABS = listOf("Popular", "Luxo", "VIP", "Efeito", "Entrada", "Galeria")
private val PRESET_QUANTITIES = listOf(1, 10, 99, 188, 520, 1314)

/** Réplica de components/live/GiftModal.tsx — bottom sheet de presentes. */
@Composable
fun GiftModal(
    isOpen: Boolean,
    onClose: () -> Unit = {},
    userDiamonds: Int = 0,
    isBroadcaster: Boolean = false,
    isSendingGift: Boolean = false,
    isVIP: Boolean = false,
    inPKBattle: Boolean = false,
    gifts: List<ShopGift> = emptyList(),
    receivedGifts: List<ShopGift> = emptyList(),
    onSendGift: (ShopGift, Int) -> Unit = { _, _ -> },
    onRecharge: () -> Unit = {},
    onOpenVIPCenter: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!isOpen) return
    var isEditMode by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(GIFT_TABS[0]) }
    var selectedGift by remember { mutableStateOf<ShopGift?>(null) }
    var quantity by remember { mutableStateOf(1) }
    val isAppOwner = false // dono do app — definido pelo chamador via parâmetro futuro

    val maxCanSend = selectedGift?.let { g -> if (g.price > 0) userDiamonds / g.price else 0 } ?: 0
    val canReorder = activeTab in listOf("Popular", "Luxo", "VIP", "Efeito")
    val filteredGifts = gifts.filter { it.category == activeTab }.distinctBy { it.name.ifEmpty { it.id } }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        // overlay transparente (a live continua clara)
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF060608))
        ) {
            // ── header ──
            Column(Modifier.fillMaxWidth().background(Color(0xFF060608)).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
                Box(Modifier.fillMaxWidth().height(40.dp)) {
                    // Reordenar (esquerda)
                    if (canReorder) {
                        Text(
                            if (isEditMode) "Concluir" else "Reordenar",
                            color = Color(0xFFE5E7EB), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.CenterStart)
                                .clip(RoundedCornerShape(50)).background(Color(0xFF1A1A24))
                                .border(1.dp, Color(0xFF1F2937), RoundedCornerShape(50))
                                .clickable { isEditMode = !isEditMode }.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        "PRESENTES", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    // contador de diamantes + recarregar (direita)
                    Column(
                        Modifier.align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.4f))
                            .border(1.dp, Color(0xFF1F2937).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            GoldCoinWithGIcon(Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${userDiamonds}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                        Box(
                            Modifier.fillMaxWidth().background(Color(0xFFFFD700)).clickable { onRecharge() }
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Recarregar ▶", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                // abas
                LazyRow(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    items(GIFT_TABS) { tab ->
                        val active = activeTab == tab
                        Box(Modifier.clickable { activeTab = tab; isEditMode = false }.padding(vertical = 8.dp)) {
                            Text(tab, color = if (active) Color.White else Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (active) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).clip(CircleShape).background(Color.White))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            // ── grid ──
            Box(Modifier.weight(1f).background(Color(0xFF060608))) {
                when {
                    activeTab == "Galeria" -> {
                        if (receivedGifts.isEmpty()) {
                            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("🎁", fontSize = 30.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Nenhum presente na galeria ainda.", color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            LazyVerticalGrid(columns = GridCells.Fixed(4), contentPadding = PaddingValues(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(receivedGifts) { gift ->
                                    Column(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.02f))
                                            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                                            .padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                            GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(48.dp))
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(gift.name, color = Color(0xFFD1D5DB), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("x1", color = Color(0xFFFFD700), fontSize = 10.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                    else -> LazyVerticalGrid(
                        columns = GridCells.Fixed(if (activeTab == "Efeito" || activeTab == "Entrada") 3 else 4),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredGifts) { gift ->
                            val isSelected = selectedGift?.name == gift.name && !isEditMode
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (isSelected) Modifier.border(1.dp, Color(0xFFFFD700), RoundedCornerShape(12.dp)).background(Color(0xFFFFD700).copy(alpha = 0.05f))
                                        else Modifier
                                    )
                                    .clickable(enabled = !isEditMode) {
                                        if (gift.category == "VIP" && !isVIP && !inPKBattle) onOpenVIPCenter()
                                        else { selectedGift = gift }
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(40.dp))
                                        if (isSelected) {
                                            Box(Modifier.align(Alignment.TopEnd).size(14.dp).clip(CircleShape).background(Color(0xFFFFD700)), contentAlignment = Alignment.Center) {
                                                CheckIcon(Modifier.size(9.dp), tint = Color.Black)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(gift.name, color = if (isSelected) Color.White else Color(0xFFD1D5DB), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GoldCoinWithGIcon(Modifier.size(10.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${gift.price}", color = Color(0xFF9CA3AF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // ── rodapé ──
            if (isEditMode) {
                Box(Modifier.fillMaxWidth().background(Color(0xFF060608)).padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("Arraste para reordenar", color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Column(Modifier.fillMaxWidth().background(Color(0xFF060608)).border(width = 1.dp, color = Color.Black, shape = RoundedCornerShape(topStart = 0.dp)).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (isBroadcaster && !isAppOwner) "Você não pode enviar presentes para si mesmo"
                                else selectedGift?.let { "Enviar ${it.name} (Máx: $maxCanSend)" } ?: "Selecione um presente",
                                color = Color(0xFF9CA3AF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PRESET_QUANTITIES.forEach { q ->
                                    val sel = quantity == q
                                    Box(
                                        Modifier.size(36.dp, 32.dp).clip(RoundedCornerShape(8.dp))
                                            .background(if (sel) Color(0xFFFFD700).copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.4f))
                                            .border(1.dp, if (sel) Color(0xFFFFD700) else Color(0xFF1F2937), RoundedCornerShape(8.dp))
                                            .clickable { quantity = q },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$q", color = if (sel) Color(0xFFFFD700) else Color(0xFF9CA3AF), fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        val canSend = !(isBroadcaster && !isAppOwner) && selectedGift != null && (selectedGift!!.price) * quantity <= userDiamonds && !isSendingGift
                        Box(
                            Modifier.height(48.dp).widthIn(min = 95.dp).clip(RoundedCornerShape(16.dp))
                                .background(if (canSend) Color(0xFFFFD700) else Color(0xFF1F2937))
                                .clickable(enabled = canSend) {
                                    onSendGift(selectedGift!!, quantity)
                                    selectedGift = null; quantity = 1; onClose()
                                }.padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isSendingGift) "..." else "Enviar", color = if (canSend) Color.Black else Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
