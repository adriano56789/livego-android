package com.livego.app.ui.modals

import com.livego.app.ui.screens.i18n.trRaw
import com.livego.app.ui.screens.i18n.trf

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.livego.app.data.ApiClient
import com.livego.app.data.SocketManager
import com.livego.app.hooks.KeyboardMemory
import com.livego.app.hooks.rememberKeyboardInset
import com.livego.app.services.RouletteSound
import com.livego.app.ui.components.ToastType
import com.livego.app.ui.components.outsideTapToDismissKeyboard
import io.socket.emitter.Emitter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// ════════════════════════════════════════════════════════════════════
// RouletteModal — réplica NATIVA do RouletteModal.tsx (web)
//
// Widget FLUTUANTE (não é janela modal): aparece no centro da live, sem
// fundo escuro, e o resto da tela continua visível. Só o widget é clicável
// (Popup com a janela do tamanho do conteúdo).
//
// Funcionalidades (todas as do web):
//   • Pré-carrega itens + custo assim que a sala abre (RouletteCache)
//   • Setores neutros (⏳) até o 1º carregamento; nunca prêmios falsos
//   • Host: cadastrar item, renomear setor tocando nele, editar custo
//     tocando no "X💎 DIAMANTES PRA RODAR"
//   • Espectador só vê e gira (edição só com canEdit)
//   • Custo FIXO por rodada definido pela host (REST + polling 8s)
//   • Giro no backend (fonte da verdade): débito otimista, reconciliação
//     com o saldo do banco, reversão em falha e carteira se faltar saldo
//   • Socket: roulette_updated, request_roulette_state, roulette_spin
//   • AUTO-OPEN: se outra pessoa gira e a roleta está fechada, o widget
//     abre só com a roda girando e fecha sozinho depois do resultado
//   • Sons da roleta (spin/win)
// ════════════════════════════════════════════════════════════════════

data class RouletteItem(
    val id: String,
    val label: String,
    val icon: String = "🎁",
    val color: String = "#8b5cf6",
    val textColor: String = "#ffffff",
    val type: String = "action",
    val amount: Int = 0,
    val isActive: Boolean = true,
) {
    companion object {
        val AUTO_COLORS = listOf(
            "#8b5cf6", "#f59e0b", "#7c3aed", "#06b6d4", "#ef4444", "#10b981",
            "#3b82f6", "#ec4899", "#f97316", "#14b8a6", "#a855f7", "#eab308",
        )

        /** Mapa do backend (REST ou socket) → modelo do app. */
        fun fromMap(m: Map<*, *>): RouletteItem = RouletteItem(
            id = (m["_id"] ?: m["id"] ?: "").toString(),
            label = (m["label"] ?: m["name"] ?: "").toString(),
            icon = (m["icon"] ?: "🎁").toString(),
            color = (m["color"] ?: "#8b5cf6").toString(),
            textColor = (m["textColor"] ?: "#ffffff").toString(),
            type = (m["type"] ?: "action").toString(),
            amount = (m["amount"] as? Number)?.toInt() ?: 0,
            isActive = m["isActive"] as? Boolean ?: true,
        )
    }
}

private fun rouletteColor(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}

// 🎡 Setores de exemplo quando a roleta ainda não tem itens cadastrados.
private val RouletteExampleItems = listOf(
    RouletteItem(id = "placeholder", label = trRaw("Cadastrar"), icon = "🎁", color = "#8b5cf6", textColor = "#ffffff"),
    RouletteItem(id = "placeholder2", label = trRaw("Dançar"), icon = "💃", color = "#f59e0b", textColor = "#1f2937"),
    RouletteItem(id = "placeholder3", label = trRaw("Música"), icon = "🎵", color = "#7c3aed", textColor = "#ffffff"),
    RouletteItem(id = "placeholder4", label = trRaw("Cantar"), icon = "🎤", color = "#06b6d4", textColor = "#ffffff"),
    RouletteItem(id = "placeholder5", label = trRaw("Conversar"), icon = "🗣️", color = "#ef4444", textColor = "#ffffff"),
    RouletteItem(id = "placeholder6", label = trRaw("Surpresa"), icon = "✨", color = "#10b981", textColor = "#ffffff"),
)

// 🔄 Setores NEUTROS do carregamento (mesma cor, sem prêmio nenhum).
private val RouletteLoadingItems = List(6) { i ->
    RouletteItem(id = "loading$i", label = "", icon = "🎲", color = "#374151", textColor = "#9ca3af")
}

/**
 * Cache compartilhado da roleta: assim que a sala abre, os itens e o custo
 * já são buscados. Abrir a roleta depois cai em cima dos dados em memória
 * (abre na hora, sem "Carregando") e um refresh silencioso roda por trás.
 */
private object RouletteCache {
    var ownerId by mutableStateOf("")
    var items by mutableStateOf<List<RouletteItem>>(emptyList())
    var itemsLoaded by mutableStateOf(false)
    var spinCost by mutableStateOf(0)
    var costLoaded by mutableStateOf(false)

    fun reset(newOwnerId: String) {
        ownerId = newOwnerId
        items = emptyList()
        itemsLoaded = false
        spinCost = 0
        costLoaded = false
    }
}

@Composable
fun RouletteModal(
    visible: Boolean,
    onClose: () -> Unit,
    ownerId: String,
    streamId: String? = null,
    canEdit: Boolean = false,
    currentUserId: String = "",
    currentUserDiamonds: Int = 0,
    onDiamondsChanged: ((Int) -> Unit)? = null,
    onToast: ((String, ToastType) -> Unit)? = null,
    onOpenWallet: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val api = ApiClient.api
    val context = LocalContext.current
    val density = LocalDensity.current

    // Referência estável (o listener de socket não precisa se re-registrar).
    val visibleState = rememberUpdatedState(visible)

    // ── Estado da roleta ───────────────────────────────────────────
    var items by remember(ownerId) {
        mutableStateOf(if (RouletteCache.ownerId == ownerId) RouletteCache.items else emptyList())
    }
    var itemsLoaded by remember(ownerId) {
        mutableStateOf(RouletteCache.ownerId == ownerId && RouletteCache.itemsLoaded)
    }
    var spinCost by remember(ownerId) {
        mutableIntStateOf(if (RouletteCache.ownerId == ownerId) RouletteCache.spinCost else 0)
    }
    var stateLoaded by remember(ownerId) {
        mutableStateOf(RouletteCache.ownerId == ownerId && RouletteCache.costLoaded)
    }
    var costInput by remember(ownerId) { mutableStateOf(spinCost.toString()) }
    var editingCostInline by remember { mutableStateOf(false) }

    var editing by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }
    var editingItemId by remember { mutableStateOf<String?>(null) }
    var editLabel by remember { mutableStateOf("") }
    var savingEdit by remember { mutableStateOf(false) }

    var isSpinning by remember { mutableStateOf(false) }
    var spinInFlight by remember { mutableStateOf(false) }
    var winningPrize by remember { mutableStateOf<RouletteItem?>(null) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var autoOpenSpin by remember { mutableStateOf(false) }

    // 🎹 Teclado: sobe o widget para o input ficar visível acima do teclado.
    val imePx by rememberKeyboardInset()
    var focusLiftPx by remember { mutableIntStateOf(0) }
    val liftPx = max(
        focusLiftPx,
        if (imePx > 0) with(density) { (imePx * 0.55f).toInt() } else 0,
    )
    val onFieldFocus: (Boolean) -> Unit = { focused ->
        focusLiftPx = if (focused) (KeyboardMemory.getLastKnown(context) * 0.62f).toInt() else 0
    }

    val editInputRef = remember { FocusRequester() }
    val costInputRef = remember { FocusRequester() }

    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(3500, easing = CubicBezierEasing(0.15f, 0.85f, 0.20f, 1.00f)),
        label = "rouletteWheel",
    )

    fun toast(message: String, type: ToastType) = onToast?.invoke(message, type)

    /** Mensagem do backend (inclui o corpo do erro HTTP) — mesmo padrão do Login. */
    fun errorText(e: Exception): String {
        var text = e.message ?: ""
        if (e is retrofit2.HttpException) {
            try {
                text += " " + (e.response()?.errorBody()?.string() ?: "")
            } catch (_: Exception) { }
        }
        return text
    }

    /** Saldo de diamantes vindo do banco (o usuário pode vir embrulhado). */
    fun diamondsOf(resp: Map<String, Any?>): Int? {
        val body = (resp["user"] as? Map<*, *>) ?: (resp["data"] as? Map<*, *>) ?: resp
        return (body["diamonds"] as? Number)?.toInt()
    }

    // ── Carga (REST) ───────────────────────────────────────────────
    suspend fun refreshItems(notifyFail: Boolean) {
        if (ownerId.isBlank()) return
        try {
            val parsed = api.rouletteGetItems(ownerId).map { RouletteItem.fromMap(it) }
            items = parsed
            itemsLoaded = true
            RouletteCache.ownerId = ownerId
            RouletteCache.items = parsed
            RouletteCache.itemsLoaded = true
        } catch (_: Exception) {
            itemsLoaded = true
            RouletteCache.itemsLoaded = true
            if (notifyFail) toast(trRaw("Falha ao carregar a roleta."), ToastType.ERROR)
        }
    }

    suspend fun refreshCost(keepInput: Boolean = false): Boolean {
        if (ownerId.isBlank()) return false
        return try {
            val r = api.rouletteGetCost(ownerId)
            val c = (r["spinCost"] as? Number)?.toInt() ?: return false
            val fresh = c.coerceAtLeast(0)
            spinCost = fresh
            if (!keepInput) costInput = fresh.toString()
            stateLoaded = true
            RouletteCache.ownerId = ownerId
            RouletteCache.spinCost = fresh
            RouletteCache.costLoaded = true
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun resolveSpinItems(): List<RouletteItem> {
        if (items.isNotEmpty()) return items
        if (RouletteCache.ownerId == ownerId && RouletteCache.items.isNotEmpty()) {
            items = RouletteCache.items
            itemsLoaded = true
            return items
        }
        return try {
            val d = api.rouletteGetItems(ownerId).map { RouletteItem.fromMap(it) }
            if (d.isNotEmpty()) {
                items = d
                itemsLoaded = true
                RouletteCache.items = d
                RouletteCache.itemsLoaded = true
                d
            } else {
                items = RouletteExampleItems
                RouletteExampleItems
            }
        } catch (_: Exception) {
            if (items.isNotEmpty()) items else RouletteExampleItems
        }
    }

    /** Gira a roda até [target] e mostra o resultado depois de 3,6s. */
    fun animateSpin(target: RouletteItem?, list: List<RouletteItem>, autoClose: Boolean) {
        if (list.isEmpty()) return
        isSpinning = true
        winningPrize = null
        editingItemId = null
        editLabel = ""
        RouletteSound.playRouletteSpinSound()

        val found = target?.let { t -> list.indexOfFirst { it.id == t.id } } ?: -1
        val index = if (found >= 0) found else (list.indices).random()
        val slice = 360f / list.size
        val center = index * slice + slice / 2f
        val currentMod = ((rotation % 360f) + 360f) % 360f
        val finalRotation = rotation + 360f * 5f + (360f - currentMod) + ((360f - center) % 360f)
        rotation = finalRotation

        scope.launch {
            delay(3600)
            isSpinning = false
            winningPrize = target ?: list.getOrNull(index)
            RouletteSound.playRouletteWinSound()
            if (autoClose) {
                delay(4000)
                autoOpenSpin = false
            }
        }
    }

    // 🎡 PRÉ-CARREGA itens + custo assim que a sala abre (antes do clique).
    LaunchedEffect(ownerId) {
        if (ownerId.isBlank()) return@LaunchedEffect
        if (RouletteCache.ownerId != ownerId) RouletteCache.reset(ownerId)
        if (!RouletteCache.itemsLoaded) {
            if (RouletteCache.items.isEmpty()) refreshItems(notifyFail = false)
        }
        if (!RouletteCache.costLoaded) {
            for (attempt in 0 until 3) {
                if (refreshCost()) break
                delay(2000)
            }
        }
    }

    // ⚡ Ao ABRIR: refresh silencioso (o dado já veio no prefetch) + pede o
    // estado atual por socket para não ficar com valor velho.
    LaunchedEffect(visible, ownerId) {
        if (!visible || ownerId.isBlank()) return@LaunchedEffect
        if (items.isEmpty()) refreshItems(notifyFail = true)
        SocketManager.emit("request_roulette_state", JSONObject().put("ownerId", ownerId))
        if (!stateLoaded) {
            for (attempt in 0 until 3) {
                if (refreshCost(keepInput = editingCostInline)) break
                delay(2000)
            }
            stateLoaded = true
        }
        focusLiftPx = 0
    }

    // 🔁 Custo sempre igual ao salvo pela host (polling de 8s).
    LaunchedEffect(visible, ownerId, editingCostInline) {
        if (!visible || ownerId.isBlank()) return@LaunchedEffect
        while (true) {
            delay(8000)
            refreshCost(keepInput = editingCostInline)
        }
    }

    // 📡 SOCKET — roulette_updated (itens/custo em tempo real), estado sob
    // demanda e roulette_spin (roda girando para a sala inteira).
    DisposableEffect(ownerId, currentUserId) {
        if (ownerId.isBlank()) return@DisposableEffect onDispose { }

        val updateListener = Emitter.Listener { args ->
            if (!visibleState.value) return@Listener
            val data = args.firstOrNull() as? JSONObject ?: return@Listener
            val dataOwner = data.optString("ownerId")
            if (dataOwner.isNotEmpty() && dataOwner != ownerId) return@Listener
            val arr: JSONArray? = data.optJSONArray("items")
            if (arr != null) {
                val parsed = (0 until arr.length()).mapNotNull { i ->
                    arr.optJSONObject(i)?.let { RouletteItem.fromMap(itToMap(it)) }
                }
                items = parsed
                itemsLoaded = true
                RouletteCache.items = parsed
                RouletteCache.itemsLoaded = true
            } else {
                scope.launch { refreshItems(notifyFail = false) }
            }
            if (data.has("spinCost")) {
                val fresh = data.optInt("spinCost", 0).coerceAtLeast(0)
                spinCost = fresh
                if (!editingCostInline) costInput = fresh.toString()
                RouletteCache.spinCost = fresh
            } else {
                scope.launch { refreshCost(keepInput = editingCostInline) }
            }
            stateLoaded = true
        }

        val spinListener = Emitter.Listener { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@Listener
            val dataOwner = data.optString("ownerId")
            if (dataOwner.isNotEmpty() && dataOwner != ownerId) return@Listener
            // Ignora o próprio giro (já animou localmente).
            if (data.optString("spinnerUserId") == currentUserId) return@Listener
            val spinItem = data.optJSONObject("item")?.let { RouletteItem.fromMap(itToMap(it)) }
                ?: return@Listener
            if (isSpinning || spinInFlight) return@Listener
            scope.launch {
                val list = resolveSpinItems()
                animateSpin(spinItem, list, autoClose = !visibleState.value)
            }
        }

        SocketManager.on("roulette_updated", updateListener)
        SocketManager.on("roulette_spin", spinListener)
        onDispose {
            SocketManager.off("roulette_updated", updateListener)
            SocketManager.off("roulette_spin", spinListener)
        }
    }

    // 🏆 Resultado some sozinho depois de ~3s.
    LaunchedEffect(winningPrize) {
        if (winningPrize == null) return@LaunchedEffect
        delay(3000)
        winningPrize = null
    }

    // Foca o input de edição do setor.
    LaunchedEffect(editingItemId) {
        if (editingItemId != null) {
            delay(60)
            runCatching { editInputRef.requestFocus() }
        }
    }

    // Foca o input do custo quando o host toca no valor.
    LaunchedEffect(editingCostInline) {
        if (editingCostInline) {
            delay(60)
            runCatching { costInputRef.requestFocus() }
        }
    }

    // ✏️ Host cadastra um item novo (nome livre).
    fun handleSaveItem() {
        if (!canEdit || ownerId.isBlank()) return
        val label = newLabel.trim()
        if (label.isEmpty()) return
        scope.launch {
            try {
                val created = api.rouletteCreateItem(
                    bodyToMap(
                        JSONObject().apply {
                            put("ownerId", ownerId)
                            put("label", label)
                            put("icon", "🎁")
                            put("color", RouletteItem.AUTO_COLORS[items.size % RouletteItem.AUTO_COLORS.size])
                            put("textColor", "#ffffff")
                            put("type", "action")
                            put("amount", 0)
                        }
                    )
                )
                val createdItem = RouletteItem.fromMap(created)
                if (createdItem.id.isNotEmpty()) {
                    val updated = items + createdItem
                    items = updated
                    itemsLoaded = true
                    RouletteCache.items = updated
                    newLabel = ""
                    toast(trRaw("\"$label\" salvo na roleta!"), ToastType.SUCCESS)
                } else {
                    toast(trRaw("Falha ao salvar o item."), ToastType.ERROR)
                }
            } catch (_: Exception) {
                toast(trRaw("Falha ao salvar o item."), ToastType.ERROR)
            }
        }
    }

    // ✏️ Host renomeia o setor tocado.
    fun handleSaveEdit() {
        if (!canEdit) return
        val id = editingItemId ?: return
        val label = editLabel.trim()
        if (label.isEmpty()) return
        savingEdit = true
        scope.launch {
            try {
                val updated = api.rouletteUpdateItem(id, bodyToMap(JSONObject().put("label", label)))
                val item = RouletteItem.fromMap(updated)
                if (item.id.isNotEmpty()) {
                    val list = items.map { if (it.id == id) it.copy(label = item.label) else it }
                    items = list
                    RouletteCache.items = list
                    editingItemId = null
                    editLabel = ""
                    toast(trRaw("Setor atualizado: \"$label\"!"), ToastType.SUCCESS)
                } else {
                    toast(trRaw("Falha ao atualizar o setor."), ToastType.ERROR)
                }
            } catch (_: Exception) {
                toast(trRaw("Falha ao atualizar o setor."), ToastType.ERROR)
            } finally {
                savingEdit = false
            }
        }
    }

    // 💎 Host salva o custo FIXO da rodada.
    fun handleSaveSpinCost() {
        if (!canEdit || ownerId.isBlank()) return
        val cost = (costInput.toIntOrNull() ?: 0).coerceAtLeast(0)
        if (cost == spinCost) {
            costInput = cost.toString()
            return
        }
        scope.launch {
            try {
                val r = api.rouletteSetCost(
                    bodyToMap(JSONObject().apply { put("ownerId", ownerId); put("cost", cost) })
                )
                val saved = (r["spinCost"] as? Number)?.toInt()
                if (saved != null) {
                    spinCost = saved.coerceAtLeast(0)
                    costInput = spinCost.toString()
                    RouletteCache.spinCost = spinCost
                    stateLoaded = true
                    toast(trRaw("$spinCost 💎 definidos para girar!"), ToastType.SUCCESS)
                } else {
                    toast(trRaw("Falha ao salvar o custo do giro."), ToastType.ERROR)
                }
            } catch (_: Exception) {
                toast(trRaw("Falha ao salvar o custo do giro."), ToastType.ERROR)
            }
        }
    }

    /**
     * 🎯 GIRAR — o backend sorteia entre os itens cadastrados e cobra o custo
     * fixo da host. O saldo local é debitado na hora (otimista) e reconciliado
     * com o banco depois; se a API falhar, o saldo é revertido.
     */
    fun handleSpin() {
        if (isSpinning || spinInFlight) return
        if (!stateLoaded) {
            toast(trRaw("Carregando dados da roleta..."), ToastType.INFO)
            return
        }
        val costToSpin = spinCost.coerceAtLeast(0)
        if (costToSpin > 0 && currentUserDiamonds < costToSpin) {
            toast(trRaw("Você precisa de $costToSpin 💎 para girar! Recarregue na carteira."), ToastType.ERROR)
            onOpenWallet?.invoke()
            return
        }
        if (ownerId.isBlank()) {
            toast(trRaw("Roleta indisponível nesta transmissão."), ToastType.ERROR)
            return
        }
        if (items.isEmpty()) {
            toast(trRaw("A roleta ainda não tem itens. Cadastre antes de girar."), ToastType.ERROR)
            if (canEdit) editing = true
            return
        }

        spinInFlight = true
        val originalDiamonds = currentUserDiamonds
        if (costToSpin > 0) {
            onDiamondsChanged?.invoke((originalDiamonds - costToSpin).coerceAtLeast(0))
        }
        editingItemId = null
        editLabel = ""

        scope.launch {
            try {
                val resp = api.rouletteSpin(
                    bodyToMap(
                        JSONObject().apply {
                            put("userId", currentUserId)
                            put("streamId", streamId ?: "")
                            put("ownerId", ownerId)
                            put("cost", costToSpin)
                        }
                    )
                )
                val success = resp["success"] as? Boolean ?: true
                val itemMap = (resp["item"] ?: resp["prize"]) as? Map<*, *>
                if (!success || itemMap == null) {
                    onDiamondsChanged?.invoke(originalDiamonds)
                    spinInFlight = false
                    toast(trRaw("Falha ao girar a roleta. Tente novamente."), ToastType.ERROR)
                    return@launch
                }
                val prize = RouletteItem.fromMap(itemMap)

                // 🔧 Reconcilia com o saldo REAL do banco.
                val after = ((resp["diamondsAfter"] ?: resp["remainingDiamonds"]) as? Number)?.toInt()
                if (after != null && after >= 0) onDiamondsChanged?.invoke(after)

                // 💎 Sincroniza o custo com o valor EXATAMENTE debitado.
                (resp["cost"] as? Number)?.toInt()?.let { charged ->
                    spinCost = charged.coerceAtLeast(0)
                    costInput = spinCost.toString()
                    RouletteCache.spinCost = spinCost
                }

                spinInFlight = false
                animateSpin(prize, items, autoClose = false)
            } catch (e: Exception) {
                spinInFlight = false
                // ⏪ Reverte com o saldo fresco do banco.
                try {
                    diamondsOf(api.getUser(currentUserId))?.let { onDiamondsChanged?.invoke(it) }
                } catch (_: Exception) {
                    onDiamondsChanged?.invoke(originalDiamonds)
                }
                val msg = errorText(e)
                if (Regex("insuficiente|diamantes", RegexOption.IGNORE_CASE).containsMatchIn(msg)) {
                    toast(trRaw("Diamantes insuficientes! Recarregue na carteira para girar."), ToastType.ERROR)
                    onOpenWallet?.invoke()
                    return@launch
                }
                toast(trRaw("Falha ao girar a roleta. Tente novamente."), ToastType.ERROR)
            }
        }
    }

    // ✏️ Tocar num setor: host edita o nome; roleta vazia abre o cadastro.
    fun handleSectorClick(item: RouletteItem) {
        if (!canEdit) return
        if (isSpinning || spinInFlight) return
        if (item.id.startsWith("placeholder") || item.id.startsWith("loading")) {
            editing = true
            return
        }
        editingItemId = item.id
        editLabel = item.label
    }

    if (!visible && !autoOpenSpin) return

    val displayItems = when {
        items.isNotEmpty() -> items
        itemsLoaded -> RouletteExampleItems
        else -> RouletteLoadingItems
    }
    val sliceAngle = 360f / displayItems.size.coerceAtLeast(1)
    val costToShow = if (editing && costInput.isNotEmpty()) {
        (costInput.toIntOrNull() ?: 0).coerceAtLeast(0)
    } else {
        spinCost.coerceAtLeast(0)
    }
    val needsFocus = editing || editingItemId != null || editingCostInline

    Popup(
        alignment = Alignment.Center,
        offset = IntOffset(0, -liftPx),
        properties = PopupProperties(
            focusable = needsFocus,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
        onDismissRequest = onClose,
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
                .outsideTapToDismissKeyboard(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ── Cabeçalho (escondido durante o giro) ─────────────────
            if (!isSpinning) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(Color(0x99581C87))
                            .border(1.dp, Color(0x669333EA), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            trRaw("ROLETA"), color = Color(0xFFFBBF24), fontSize = 12.sp,
                            fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                        )
                    }
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(Color(0x1AFFFFFF))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                            .clickable {
                                autoOpenSpin = false
                                onClose()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(Color(0x80000000))
                            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            trRaw("${items.size} itens"), color = Color(0xFFD1D5DB),
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    if (canEdit) {
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Color(0x1AFFFFFF))
                                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(50))
                                .clickable { editing = !editing }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                if (editing) trRaw("Concluir") else trRaw("✏️ Editar"),
                                color = Color.White, fontSize = 11.sp,
                                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                            )
                        }
                    }
                }

                // ✏️ Cadastrar nome novo direto na roleta.
                if (editing && canEdit) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = newLabel,
                            onValueChange = { newLabel = it.take(60) },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(Color(0xFFFBBF24)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { handleSaveItem() }),
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x1AFFFFFF))
                                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(50))
                                .onFocusChanged { onFieldFocus(it.isFocused) },
                            decorationBox = { inner ->
                                Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    if (newLabel.isEmpty()) {
                                        Text(
                                            trRaw("Novo nome (dança, música...)"),
                                            color = Color(0xFF9CA3AF), fontSize = 13.sp,
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                                    )
                                )
                                .clickable(enabled = newLabel.isNotBlank()) { handleSaveItem() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(trRaw("OK"), color = Color(0xFF4C1D95), fontSize = 13.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                // Dica: tocar num setor edita o nome (só host).
                if (canEdit && editingItemId == null && items.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        trRaw("💡 Toque num setor da roleta para editar o nome"),
                        color = Color(0xFF9CA3AF), fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // ── Roda ─────────────────────────────────────────────────
            Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                // Aro dourado + 12 lâmpadas
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f - 6f
                    drawCircle(Color(0xFFF59E0B), radius = r, center = c)
                    drawCircle(Color(0xFF78350F).copy(alpha = 0.4f), radius = r, center = c, style = Stroke(2f))
                    val bulbR = r - 12f
                    for (i in 0 until 12) {
                        val a = Math.toRadians((i * 30).toDouble())
                        drawCircle(
                            Color(0xFFFDE68A),
                            radius = 4.5f,
                            center = Offset(
                                c.x + bulbR * cos(a).toFloat(),
                                c.y + bulbR * sin(a).toFloat(),
                            ),
                        )
                    }
                }

                // Ponteiro no topo
                Canvas(
                    Modifier.align(Alignment.TopCenter).offset(y = (-10).dp)
                        .size(width = 24.dp, height = 29.dp)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, size.height)
                        lineTo(size.width, 0f)
                        lineTo(0f, 0f)
                        close()
                    }
                    drawPath(path, Color(0xFFFBBF24))
                    val inner = Path().apply {
                        moveTo(size.width / 2f, size.height * 0.84f)
                        lineTo(size.width * 0.8f, size.height * 0.11f)
                        lineTo(size.width * 0.2f, size.height * 0.11f)
                        close()
                    }
                    drawPath(inner, Color(0xFFFEE140))
                }

                // Roda girando
                Box(
                    Modifier.size(217.dp).clip(CircleShape)
                        .border(4.dp, Color(0xFFFCD34D), CircleShape)
                        .rotate(animatedRotation)
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val n = displayItems.size
                        if (n == 1) {
                            drawCircle(
                                rouletteColor(displayItems[0].color, Color(0xFF8B5CF6)),
                                radius = size.minDimension / 2f,
                            )
                        } else {
                            for (i in displayItems.indices) {
                                drawArc(
                                    color = rouletteColor(displayItems[i].color, Color(0xFF8B5CF6)),
                                    startAngle = i * sliceAngle - 90f,
                                    sweepAngle = sliceAngle,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height),
                                )
                                drawArc(
                                    color = Color(0xFFFDE047),
                                    startAngle = i * sliceAngle - 90f,
                                    sweepAngle = sliceAngle,
                                    useCenter = false,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height),
                                    style = Stroke(1.5.dp.toPx()),
                                )
                            }
                        }
                    }
                    displayItems.forEachIndexed { index, item ->
                        val rad = Math.toRadians((index * sliceAngle + sliceAngle / 2).toDouble())
                        val radiusPx = with(density) { 72.dp.toPx() }
                        val labelLimit = max(3, (300 / (displayItems.size * 1.6f)).toInt())
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .offset {
                                    IntOffset(
                                        (radiusPx * cos(rad)).toInt(),
                                        (radiusPx * sin(rad)).toInt(),
                                    )
                                }
                                .then(
                                    if (canEdit) {
                                        Modifier.clickable { handleSectorClick(item) }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item.icon, fontSize = 15.sp)
                                if (item.label.isNotEmpty()) {
                                    Text(
                                        if (item.label.length > 12) item.label.take(12) + "…" else item.label,
                                        color = rouletteColor(item.textColor, Color.White),
                                        fontSize = minOf(11, labelLimit).sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        style = TextStyle(
                                            shadow = androidx.compose.ui.graphics.Shadow(
                                                color = Color(0xCC000000), blurRadius = 4f,
                                            )
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Botão GO central (escondido durante o giro)
                if (!isSpinning) {
                    Box(
                        Modifier.size(64.dp).clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFCD34D), Color(0xFFF59E0B), Color(0xFFB45309))
                                )
                            )
                            .border(2.dp, Color(0xFFFDE68A), CircleShape)
                            .clickable { handleSpin() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                trRaw("GO"), color = Color(0xFF4C1D95), fontSize = 18.sp,
                                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                            )
                            if (costToShow > 0) {
                                Box(
                                    Modifier.clip(RoundedCornerShape(50))
                                        .background(Color(0x99000000))
                                        .border(1.dp, Color(0x80FBBF24), RoundedCornerShape(50))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        "$costToShow💎", color = Color(0xFFFBBF24),
                                        fontSize = 7.sp, fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Painel de edição do setor tocado ─────────────────────
            if (!isSpinning && editingItemId != null) {
                Spacer(Modifier.height(6.dp))
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x99000000))
                        .border(1.dp, Color(0x66FBBF24), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        trRaw("✏️ EDITANDO O NOME DESTE SETOR"),
                        color = Color(0xFFFBBF24), fontSize = 10.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = editLabel,
                            onValueChange = { editLabel = it.take(60) },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(Color(0xFFFBBF24)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { handleSaveEdit() }),
                            modifier = Modifier.weight(1f)
                                .focusRequester(editInputRef)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x1AFFFFFF))
                                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(50))
                                .onFocusChanged { onFieldFocus(it.isFocused) },
                            decorationBox = { inner ->
                                Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    if (editLabel.isEmpty()) {
                                        Text(trRaw("Nome do setor"), color = Color(0xFF9CA3AF), fontSize = 13.sp)
                                    }
                                    inner()
                                }
                            },
                        )
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                                    )
                                )
                                .clickable(enabled = !savingEdit && editLabel.isNotBlank()) { handleSaveEdit() }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                if (savingEdit) "..." else trRaw("Salvar"),
                                color = Color(0xFF4C1D95), fontSize = 12.sp, fontWeight = FontWeight.Black,
                            )
                        }
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Color(0x1AFFFFFF))
                                .clickable {
                                    editingItemId = null
                                    editLabel = ""
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("✕", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Barra inferior (custo, aviso e girar) ────────────────
            if (!isSpinning) {
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE64C1D95), Color(0xE64C1D95))
                            )
                        )
                        .border(1.dp, Color(0x66FBBF24), RoundedCornerShape(50))
                        .then(
                            if (canEdit) {
                                Modifier.clickable {
                                    costInput = spinCost.toString()
                                    editingCostInline = true
                                }
                            } else Modifier
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    if (canEdit && editingCostInline) {
                        BasicTextField(
                            value = costInput,
                            onValueChange = { costInput = it.filter { c -> c.isDigit() }.take(7) },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color(0xFFFBBF24), fontSize = 13.sp,
                                fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                            ),
                            cursorBrush = SolidColor(Color(0xFFFBBF24)),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = {
                                handleSaveSpinCost()
                                editingCostInline = false
                            }),
                            modifier = Modifier.width(72.dp)
                                .focusRequester(costInputRef)
                                .onFocusChanged { state ->
                                    onFieldFocus(state.isFocused)
                                    // Saiu do campo → salva, igual ao web (onBlur).
                                    if (!state.isFocused && editingCostInline) {
                                        handleSaveSpinCost()
                                        editingCostInline = false
                                    }
                                },
                        )
                    } else {
                        Text(
                            trRaw("$costToShow💎 DIAMANTES PRA RODAR"),
                            color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x66B45309))
                        .border(1.dp, Color(0x4DEA580C), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        if (canEdit) {
                            trf("Cada rodada custa {0} 💎 (definido por você). Você pode girar pra testar.", costToShow)
                        } else {
                            trf("Cada rodada custa {0} 💎 (definido pela host). Ao girar, esses diamantes vão direto para a host da live.", costToShow)
                        },
                        color = Color(0xFFFDE68A), fontSize = 11.sp,
                        fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFFD97706))
                            )
                        )
                        .clickable(enabled = !isSpinning, onClick = { handleSpin() })
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (isSpinning) trRaw("GIRANDO...") else trRaw("GIRAR ROLETA"),
                        color = Color(0xFF4C1D95), fontSize = 15.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 2.sp,
                    )
                }
            }

            // ── Resultado ────────────────────────────────────────────
            winningPrize?.let { prize ->
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(Color(0xCC4C1D95))
                        .border(1.dp, Color(0x99FBBF24), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        "🎉 ${prize.icon} ${prize.label}",
                        color = Color(0xFFFBBF24), fontSize = 14.sp,
                        fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
