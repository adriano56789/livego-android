package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw
import com.livego.app.ui.screens.i18n.trf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon
import kotlinx.coroutines.delay

// ════════════════════════════════════════════════════════════════════
// GiftModal — réplica fiel de components/live/GiftModal.tsx
// ════════════════════════════════════════════════════════════════════

private val GIFT_TABS = listOf("Popular", "Luxo", "VIP", "Efeito", "Entrada", "Galeria")
private val PRESET_QUANTITIES = listOf(1, 10, 99, 188, 520, 1314)
private val GOLD = Color(0xFFFFD700)
private val SHEET_BG = Color(0xFF060608)
private val APP_OWNER_IDS = setOf("adriano", "98501723", "65384127", ":98501723")

/** Modelo interno do presente (equivalente ao Gift web). */
private data class GiftUi(
    val raw: Map<String, Any?>,
    val id: String,
    val name: String,
    val icon: String,
    val category: String,
    val price: Int,
    val count: Int,
)

private fun Any?.asInt(): Int = when (this) {
    is Number -> toInt()
    is String -> toDoubleOrNull()?.toInt() ?: 0
    else -> 0
}

private fun Map<String, Any?>.toGiftUi(defaultCategory: String? = null): GiftUi? {
    val name = (this["name"] ?: this["title"] ?: "").toString().trim()
    if (name.isEmpty()) return null
    val id = (this["_id"] ?: this["id"] ?: name).toString()
    val icon = (this["icon"] ?: this["emoji"] ?: this["image"] ?: "").toString()
    val category = (this["category"] ?: defaultCategory ?: "").toString()
    val price = (this["price"] ?: this["diamonds"] ?: this["cost"] ?: 0).asInt()
    val count = (this["count"] as? Number)?.toInt() ?: 1
    return GiftUi(this, id, name, icon, category, price, count)
}

private fun List<Map<String, Any?>>.toGiftUis(defaultCategory: String? = null): List<GiftUi> =
    mapNotNull { it.toGiftUi(defaultCategory) }
        .distinctBy { it.name.ifBlank { it.id } }

/** Visual do presente: SVG local por nome, URL remota ou emoji (igual renderGiftVisual web). */
@Composable
private fun GiftVisual(gift: GiftUi, size: Dp) {
    val icon = gift.icon
    when {
        GiftSvgHelper.hasSvg(gift.name) ->
            GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(size))
        icon.startsWith("http") ->
            AsyncImage(
                model = icon,
                contentDescription = gift.name,
                modifier = Modifier.size(size).clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop,
            )
        icon.startsWith("/") ->
            // caminho relativo do web (/gifts/...) não resolve no app
            GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(size))
        icon.isNotBlank() -> Text(icon, fontSize = (size.value * 0.7f).sp)
        else -> GiftSvgHelper.GiftIconFor(gift.name, Modifier.size(size))
    }
}

private fun Modifier.dashedBorder(color: Color, width: Dp = 1.dp, radius: Dp = 12.dp): Modifier =
    drawBehind {
        val stroke = Stroke(
            width = width.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(7.dp.toPx(), 5.dp.toPx()),
            ),
        )
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(radius.toPx()),
            style = stroke,
        )
    }

@Composable
fun GiftModal(
    visible: Boolean,
    onClose: () -> Unit,
    gifts: List<Map<String, Any?>>,
    userDiamonds: Int,
    onSendGift: (Map<String, Any?>, Int) -> Unit,
    isBroadcaster: Boolean = false,
    isSendingGift: Boolean = false,
    isVIP: Boolean = false,
    inPKBattle: Boolean = false,
    currentUserId: String = "",
    currentUserName: String = "",
    onRecharge: () -> Unit = {},
    onOpenVIPCenter: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val isAppOwner = currentUserId in APP_OWNER_IDS ||
        currentUserName.equals("adriano", ignoreCase = true)
    // Web: glass-strong w-full max-h-[88vh] h-auto → cresce com o conteúdo,
    // limitado a 88% da altura da tela.
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.88f
    // Sobra para o grid: desconta cabeçalho (~120dp) e rodapé (~90dp)
    val maxGridHeight = (maxSheetHeight - 210.dp).coerceAtLeast(120.dp)

    var isEditMode by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(GIFT_TABS[0]) }
    var giftsByTab by remember { mutableStateOf<Map<String, List<GiftUi>>>(emptyMap()) }
    var loadingTabs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var receivedGiftsData by remember { mutableStateOf<List<GiftUi>>(emptyList()) }
    var selectedGift by remember { mutableStateOf<GiftUi?>(null) }
    var quantity by remember { mutableStateOf(1) }
    var draggingName by remember { mutableStateOf<String?>(null) }

    // Agrupa o catálogo recebido do pai por categoria (useEffect(gifts) no web).
    LaunchedEffect(gifts) {
        giftsByTab = gifts.toGiftUis().groupBy { it.category }
    }

    // Aba ativa muda: sai do modo de reordenação e limpa a seleção.
    LaunchedEffect(activeTab) {
        isEditMode = false
        selectedGift = null
    }
    LaunchedEffect(isEditMode) {
        if (isEditMode) selectedGift = null
    }

    // Busca por categoria / galeria na API (web: fetchGiftsByCategory).
    LaunchedEffect(visible, activeTab) {
        if (!visible) return@LaunchedEffect
        if (activeTab == "Galeria") {
            while (true) {
                if (currentUserId.isNotBlank()) {
                    loadingTabs = loadingTabs + "Galeria"
                    try {
                        receivedGiftsData = ApiClient.api.getReceivedGifts(currentUserId).toGiftUis()
                    } catch (_: Exception) {
                        // mantém o que já havia
                    }
                    loadingTabs = loadingTabs - "Galeria"
                }
                delay(8000)
            }
        } else {
            loadingTabs = loadingTabs + activeTab
            try {
                val fetched = ApiClient.api.getGiftsByCategory(activeTab).toGiftUis(activeTab)
                if (fetched.isNotEmpty()) {
                    giftsByTab = giftsByTab.toMutableMap().apply { this[activeTab] = fetched }
                }
            } catch (_: Exception) {
                // fallback: catálogo local já agrupado
            } finally {
                loadingTabs = loadingTabs - activeTab
            }
        }
    }

    val canReorder = activeTab in listOf("Popular", "Luxo", "VIP", "Efeito")
    val filteredGifts = remember(activeTab, giftsByTab, isBroadcaster, isAppOwner) {
        if (activeTab == "Galeria") emptyList()
        else if (isBroadcaster && !isAppOwner) emptyList()
        else giftsByTab[activeTab].orEmpty()
    }

    val maxCanSend = selectedGift?.let { g -> if (g.price > 0) userDiamonds / g.price else 0 } ?: 0

    fun selectGift(gift: GiftUi) {
        if (isEditMode) return
        if (gift.category == "VIP" && !isVIP) {
            if (inPKBattle) {
                selectedGift = gift
                return
            }
            onOpenVIPCenter()
            return
        }
        selectedGift = gift
    }

    fun sendGift() {
        val gift = selectedGift ?: return
        if (isEditMode || isSendingGift) return
        if (isBroadcaster && !isAppOwner) return
        if (quantity > 0 && quantity * gift.price <= userDiamonds) {
            onSendGift(gift.raw, quantity)
            selectedGift = null
            quantity = 1
            onClose()
        } else {
            onRecharge()
        }
    }

    // ── Reordenação por arrastar (web: drag & drop) ──────────────────
    val gridState = rememberLazyGridState()
    val currentGifts by rememberUpdatedState(filteredGifts)
    fun moveItem(from: Int, to: Int) {
        val list = currentGifts.toMutableList()
        if (from !in list.indices || to !in list.indices || from == to) return
        val moved = list.removeAt(from)
        list.add(to, moved)
        giftsByTab = giftsByTab.toMutableMap().apply { this[activeTab] = list }
    }

    val columns = if (activeTab == "Efeito" || activeTab == "Entrada") 3 else 4
    val dismissSource = remember { MutableInteractionSource() }
    val sheetSource = remember { MutableInteractionSource() }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        // overlay transparente (a live continua clara) — toque fecha
        Box(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = dismissSource,
                    indication = null,
                    onClick = onClose,
                )
        )

        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(SHEET_BG)
                .clickable(interactionSource = sheetSource, indication = null) {}
        ) {
            // ── HEADER ─────────────────────────────────────────────
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(SHEET_BG)
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
            ) {
                Box(Modifier.fillMaxWidth().height(40.dp)) {
                    if (canReorder) {
                        Text(
                            if (isEditMode) trRaw("Concluir") else trRaw("Reordenar"),
                            color = Color(0xFFE5E7EB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1A1A24))
                                .border(1.dp, Color(0xFF1F2937), RoundedCornerShape(50))
                                .clickable { isEditMode = !isEditMode }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        trRaw("PRESENTES"),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    // Contador de diamantes + recarregar (direita)
                    // Web: min-w-[100px] h-10 justify-between — a linha da
                    // moeda fica em cima e o botão pequeno embaixo.
                    Column(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .widthIn(min = 100.dp)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.4f))
                            .border(
                                1.dp,
                                Color(0xFF1F2937).copy(alpha = 0.65f),
                                RoundedCornerShape(12.dp),
                            )
                    ) {
                        // Tocar na moedinha/contador também abre a recarga
                        // (web: mesmo destino do botão Recarregar).
                        Row(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable { onRecharge() }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GoldCoinWithGIcon(Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "%,d".format(userDiamonds),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(GOLD)
                                .clickable { onRecharge() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                trRaw("Recarregar ▶"),
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.2.sp,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                LazyRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    items(GIFT_TABS) { tab ->
                        val active = activeTab == tab
                        val loading = tab in loadingTabs
                        Box(
                            Modifier
                                .clickable { activeTab = tab }
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                if (loading) "..." else trRaw(tab),
                                color = if (active) Color.White else Color(0xFF6B7280),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (active) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF0B0B10)))
            }

            // ── CONTEÚDO ───────────────────────────────────────────
            Box(Modifier.fillMaxWidth().background(SHEET_BG)) {
                if (activeTab == "Galeria") {
                    if (receivedGiftsData.isEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().height(170.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text("🎁", fontSize = 30.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                trRaw("Nenhum presente na galeria ainda."),
                                color = Color(0xFF6B7280),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.fillMaxWidth().heightIn(max = maxGridHeight),
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(
                                receivedGiftsData,
                                key = { _, g -> g.name.ifBlank { g.id } },
                            ) { _, gift ->
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.02f))
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.04f),
                                            RoundedCornerShape(12.dp),
                                        )
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        GiftVisual(gift, 40.dp)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        gift.name,
                                        color = Color(0xFFD1D5DB),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        trRaw("x${gift.count}"),
                                        color = GOLD,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        state = gridState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxGridHeight)
                            .then(
                                if (isEditMode) {
                                    Modifier.pointerInput(isEditMode, activeTab) {
                                        var startName: String? = null
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { pos ->
                                                val item = gridState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { info ->
                                                        pos.x >= info.offset.x &&
                                                            pos.x <= info.offset.x + info.size.width &&
                                                            pos.y >= info.offset.y &&
                                                            pos.y <= info.offset.y + info.size.height
                                                    }
                                                startName = item?.let { currentGifts.getOrNull(it.index)?.name }
                                                draggingName = startName
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val from = currentGifts.indexOfFirst { it.name == startName }
                                                val target = gridState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { info ->
                                                        change.position.x >= info.offset.x &&
                                                            change.position.x <= info.offset.x + info.size.width &&
                                                            change.position.y >= info.offset.y &&
                                                            change.position.y <= info.offset.y + info.size.height
                                                    }?.index
                                                if (from >= 0 && target != null && target != from) {
                                                    moveItem(from, target)
                                                }
                                            },
                                            onDragEnd = {
                                                draggingName = null
                                                startName = null
                                            },
                                            onDragCancel = {
                                                draggingName = null
                                                startName = null
                                            },
                                        )
                                    }
                                } else Modifier
                            ),
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(
                            filteredGifts,
                            key = { _, g -> g.name.ifBlank { g.id } },
                        ) { _, gift ->
                            val isSelected = selectedGift?.name == gift.name && !isEditMode
                            val shape = RoundedCornerShape(12.dp)
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .then(
                                        when {
                                            isEditMode -> Modifier
                                                .background(Color(0xFFA855F7).copy(alpha = 0.05f))
                                                .dashedBorder(Color(0xFFA855F7).copy(alpha = 0.4f), 1.dp, 12.dp)
                                            isSelected -> Modifier
                                                .background(GOLD.copy(alpha = 0.05f))
                                                .border(1.dp, GOLD, shape)
                                            else -> Modifier
                                        }
                                    )
                                    .then(
                                        if (draggingName == gift.name) {
                                            Modifier.background(Color.White.copy(alpha = 0.06f))
                                        } else Modifier
                                    )
                                    .clickable(enabled = !isEditMode) { selectGift(gift) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                    GiftVisual(gift, 40.dp)
                                    if (isSelected) {
                                        Box(
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(GOLD),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CheckIcon(Modifier.size(9.dp), tint = Color.Black)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    gift.name,
                                    color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GoldCoinWithGIcon(Modifier.size(10.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        "${gift.price}",
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── RODAPÉ ─────────────────────────────────────────────
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF0B0B10)))
            if (isEditMode) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(SHEET_BG)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        trRaw("Arraste para reordenar"),
                        color = Color(0xFF6B7280),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                    )
                }
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(SHEET_BG)
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    isBroadcaster && !isAppOwner ->
                                        trRaw("Você não pode enviar presentes para si mesmo")
                                    selectedGift != null ->
                                        trf("Enviar {0} (Max: {1})", selectedGift?.name ?: "", maxCanSend)
                                    else -> trRaw("Selecione um presente")
                                },
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PRESET_QUANTITIES.forEach { q ->
                                    val sel = quantity == q
                                    Box(
                                        Modifier
                                            .size(36.dp, 32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (sel) GOLD.copy(alpha = 0.15f)
                                                else Color.Black.copy(alpha = 0.4f)
                                            )
                                            .border(
                                                1.dp,
                                                if (sel) GOLD else Color(0xFF1F2937),
                                                RoundedCornerShape(8.dp),
                                            )
                                            .clickable { quantity = q },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "$q",
                                            color = if (sel) GOLD else Color(0xFF9CA3AF),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        val canSend = !(isBroadcaster && !isAppOwner) &&
                            selectedGift != null &&
                            (selectedGift?.price ?: 0) * quantity <= userDiamonds &&
                            !isSendingGift
                        Box(
                            Modifier
                                .height(48.dp)
                                .widthIn(min = 95.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (canSend) GOLD else Color(0xFF1F2937))
                                .clickable(enabled = canSend) { sendGift() }
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (isSendingGift) "..." else trRaw("Enviar"),
                                color = if (canSend) Color.Black else Color(0xFF6B7280),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
