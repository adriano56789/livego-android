package com.livego.app.ui.modals

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.SocketManager
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import io.socket.emitter.Emitter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

// ════════════════════════════════════════════════════════════════════
// RouletteModal — roleta da live (web RouletteModal.tsx)
//   • Itens CRUD pelo host (canEdit), espectadores só veem/giram
//   • Custo fixo em diamantes por giro (host define)
//   • Socket: roulette_updated / roulette_spin / request_roulette_state
// ════════════════════════════════════════════════════════════════════
data class RouletteItem(
    val id: String,
    val label: String,
    val icon: String,
    val color: String,
    val textColor: String,
    val type: String = "action",
    val amount: Int = 0,
    val isActive: Boolean = true,
) {
    companion object {
        val AUTO_COLORS = listOf(
            "#8b5cf6", "#f59e0b", "#7c3aed", "#06b6d4", "#ef4444", "#10b981",
            "#3b82f6", "#ec4899", "#f97316", "#14b8a6", "#a855f7", "#eab308",
        )
        fun fromMap(m: Map<String, Any?>) = RouletteItem(
            id = (m["_id"] ?: m["id"] ?: "").toString(),
            label = (m["label"] ?: "").toString(),
            icon = (m["icon"] ?: "🎁").toString(),
            color = (m["color"] ?: "#8b5cf6").toString(),
            textColor = (m["textColor"] ?: "#ffffff").toString(),
            type = (m["type"] ?: "action").toString(),
            amount = (m["amount"] as? Number)?.toInt() ?: 0,
            isActive = m["isActive"] as? Boolean ?: true,
        )
    }
}

private fun hexToColor(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) { fallback }

@OptIn(ExperimentalMaterial3Api::class)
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
    if (!visible) return
    val scope = rememberCoroutineScope()
    val api = ApiClient.api

    var items by remember { mutableStateOf<List<RouletteItem>>(emptyList()) }
    var itemsLoaded by remember { mutableStateOf(false) }
    var spinCost by remember { mutableStateOf(0) }
    var costInput by remember { mutableStateOf("") }
    var editingCost by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }
    var editingItemId by remember { mutableStateOf<String?>(null) }
    var editLabel by remember { mutableStateOf("") }
    var isSpinning by remember { mutableStateOf(false) }
    var winningItem by remember { mutableStateOf<RouletteItem?>(null) }
    var rotation by remember { mutableFloatStateOf(0f) }

    suspend fun loadItems() {
        try {
            val list = api.rouletteGetItems(ownerId)
            items = list.map { RouletteItem.fromMap(it) }.filter { it.isActive }
            itemsLoaded = true
        } catch (_: Exception) {
            itemsLoaded = true
        }
    }

    suspend fun loadCost() {
        try {
            val r = api.rouletteGetCost(ownerId)
            val c = (r["spinCost"] as? Number)?.toInt() ?: 0
            spinCost = c.coerceAtLeast(0)
            costInput = spinCost.toString()
        } catch (_: Exception) { }
    }

    // Carga inicial + refresh ao abrir
    LaunchedEffect(visible, ownerId) {
        if (!visible) return@LaunchedEffect
        loadItems(); loadCost()
        // Emite pedido de estado (igual ao web)
        SocketManager.emit("request_roulette_state", JSONObject().put("ownerId", ownerId))
    }

    suspend fun animateSpin(target: RouletteItem?) {
        if (isSpinning || items.isEmpty()) return
        isSpinning = true
        winningItem = null
        editingItemId = null
        val idx = if (target != null) items.indexOfFirst { it.id == target.id }.coerceAtLeast(0) else 0
        val slice = 360f / items.size
        val targetAngle = idx * slice + slice / 2
        // 5 voltas + offset até o ponteiro (topo)
        val currentMod = rotation % 360f
        val delta = (360f * 5) + ((360f - currentMod) % 360f) + (270f - targetAngle - currentMod)
        val finalRot = rotation + delta + 360f
        animate(
            initialValue = rotation, targetValue = finalRot,
            animationSpec = tween(3600, easing = FastOutSlowInEasing),
        ) { value, _ -> rotation = value }
        isSpinning = false
        winningItem = target ?: items.getOrNull(idx)
    }

    // Socket: atualizações em tempo real
    DisposableEffect(visible, ownerId) {
        if (!visible) return@DisposableEffect onDispose { }
        val updateListener = Emitter.Listener { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@Listener
            if (data.optString("ownerId").isNotEmpty() && data.optString("ownerId") != ownerId) return@Listener
            scope.launch {
                if (data.has("items")) {
                    try {
                        val arr = data.optJSONArray("items")
                        if (arr != null) {
                            items = (0 until arr.length()).mapNotNull { i ->
                                arr.optJSONObject(i)?.let { RouletteItem.fromMap(itToMap(it)) }
                            }.filter { it.isActive }
                        } else loadItems()
                    } catch (_: Exception) { loadItems() }
                } else loadItems()
                val sc = data.optInt("spinCost", -1)
                if (sc >= 0) { spinCost = sc; costInput = sc.toString() }
            }
        }
        val spinListener = Emitter.Listener { args ->
            val data = args.firstOrNull() as? JSONObject ?: return@Listener
            if (data.optString("ownerId").isNotEmpty() && data.optString("ownerId") != ownerId) return@Listener
            val spinnerId = data.optString("spinnerUserId")
            if (spinnerId.isNotEmpty() && spinnerId == currentUserId) return@Listener
            val itemObj = data.optJSONObject("item") ?: return@Listener
            val spinItem = RouletteItem.fromMap(itToMap(itemObj))
            scope.launch { animateSpin(spinItem) }
        }
        SocketManager.on("roulette_updated", updateListener)
        SocketManager.on("roulette_spin", spinListener)
        onDispose {
            SocketManager.off("roulette_updated", updateListener)
            SocketManager.off("roulette_spin", spinListener)
        }
    }

    fun handleSpin() {
        if (isSpinning) return
        if (spinCost > 0 && currentUserDiamonds < spinCost) {
            onToast?.invoke("Diamantes insuficientes", ToastType.WARNING)
            onOpenWallet?.invoke()
            return
        }
        scope.launch {
            try {
                val body = JSONObject().apply {
                    put("ownerId", ownerId)
                    if (streamId != null) put("streamId", streamId)
                }
                val resp = api.rouletteSpin(bodyToMap(body))
                val itemObj = resp["item"] as? Map<*, *>
                val spinItem = itemObj?.let { RouletteItem.fromMap(it as Map<String, Any?>) }
                (resp["diamondsAfter"] as? Number)?.toInt()?.let { onDiamondsChanged?.invoke(it) }
                animateSpin(spinItem)
            } catch (e: Exception) {
                onToast?.invoke("Erro ao girar a roleta", ToastType.ERROR)
            }
        }
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BgSurface)
                    .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🎡 Roleta", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Custo por giro
                        if (canEdit && editingCost) {
                            OutlinedTextField(
                                value = costInput,
                                onValueChange = { costInput = it.filter(Char::isDigit) },
                                modifier = Modifier.width(90.dp),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                                ),
                            )
                            TextButton(onClick = {
                                val v = costInput.toIntOrNull() ?: 0
                                scope.launch {
                                    try {
                                        api.rouletteSetCost(bodyToMap(JSONObject().put("ownerId", ownerId).put("cost", v)))
                                        spinCost = v; editingCost = false
                                    } catch (_: Exception) { }
                                }
                            }) { Text("OK", color = Gold, fontWeight = FontWeight.Bold) }
                        } else {
                            Text(
                                "$spinCost 💎 pra rodar",
                                color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                modifier = if (canEdit) Modifier.clickable { editingCost = true } else Modifier,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Roda
                Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
                    // Ponteiro
                    Canvas(Modifier.fillMaxSize()) {
                        val cx = size.width / 2; val cy = size.height / 2
                        val r = size.minDimension / 2 - 14f
                        drawCircle(Color(0xFF1C1C1E), radius = r + 8f, center = Offset(cx, cy))
                        drawCircle(Gold, radius = r + 8f, center = Offset(cx, cy), style = Stroke(4f))
                    }
                    Box(Modifier.size(260.dp).rotate(rotation)) {
                        if (items.isEmpty() || !itemsLoaded) {
                            // Setores neutros de carregamento
                            Canvas(Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2
                                drawCircle(Color(0xFF2C2C2E), r, Offset(size.width/2, size.height/2))
                                drawCircle(Gold.copy(alpha=0.4f), r, Offset(size.width/2, size.height/2), style = Stroke(3f))
                            }
                        } else {
                            Canvas(Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2
                                val n = items.size
                                val slice = 360f / n
                                for (i in items.indices) {
                                    val start = Math.toRadians((i * slice - 90).toDouble())
                                    val end = Math.toRadians(((i + 1) * slice - 90).toDouble())
                                    val c = hexToColor(items[i].color, AccentPurple)
                                    drawArc(
                                        color = c,
                                        startAngle = i * slice - 90f,
                                        sweepAngle = slice,
                                        useCenter = true,
                                        topLeft = Offset(size.width/2 - r, size.height/2 - r),
                                        size = Size(r*2, r*2),
                                    )
                                }
                                drawCircle(Color(0xFF1C1C1E), r * 0.18f, Offset(size.width/2, size.height/2))
                            }
                            // Labels
                            items.forEachIndexed { i, item ->
                                val slice = 360f / items.size
                                val angle = Math.toRadians((i * slice + slice / 2 - 90).toDouble())
                                val r = 260.dp / 2
                                // posiciona via fraction
                                Box(
                                    Modifier
                                        .size(260.dp)
                                        .rotate(i * slice + slice / 2)
                                        .then(
                                            Modifier.offset {
                                                val rad = (i * slice + slice / 2 - 90) * Math.PI / 180
                                                val dist = (260.dp.toPx() / 2) * 0.62f
                                                IntOffset(
                                                    (dist * cos(rad)).toInt(),
                                                    (dist * sin(rad)).toInt(),
                                                )
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(item.icon, fontSize = 18.sp)
                                        Text(
                                            item.label.take(10), color = Color.White,
                                            fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    // Ponteiro fixo no topo
                    Box(
                        Modifier.align(Alignment.TopCenter).offset(y = (-6).dp)
                            .size(0.dp, 0.dp),
                    ) {}
                    // Triângulo do ponteiro
                    Canvas(Modifier.align(Alignment.TopCenter).offset(y = 2.dp).size(width = 24.dp, height = 20.dp)) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width/2, size.height); lineTo(0f, 0f); lineTo(size.width, 0f); close()
                        }
                        drawPath(path, Gold)
                    }
                }

                // Resultado
                winningItem?.let { w ->
                    Text(
                        "🎉 ${w.icon} ${w.label}",
                        color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }

                // Botão girar
                Button(
                    onClick = { handleSpin() },
                    enabled = !isSpinning && items.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                        .background(Brush.horizontalGradient(listOf(AccentPurple, AccentPink)), RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = BgCard2,
                    ),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        if (isSpinning) "Girando..." else "GIRAR • $spinCost💎",
                        fontWeight = FontWeight.Black, fontSize = 15.sp,
                    )
                }

                // Host: gestão de itens
                if (canEdit) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Itens da roleta (${items.size})", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { editing = !editing }) {
                            Text(if (editing) "Concluir" else "Editar", color = Gold, fontSize = 13.sp)
                        }
                    }
                    if (editing) {
                        LazyColumn(Modifier.heightIn(max = 180.dp).padding(horizontal = 12.dp)) {
                            items(items, key = { it.id }) { item ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(10.dp)).background(BgCard)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(item.icon, fontSize = 18.sp)
                                    Spacer(Modifier.width(8.dp))
                                    if (editingItemId == item.id) {
                                        OutlinedTextField(
                                            value = editLabel,
                                            onValueChange = { editLabel = it },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                                            ),
                                        )
                                        TextButton(onClick = {
                                            scope.launch {
                                                try {
                                                    api.rouletteUpdateItem(item.id, bodyToMap(JSONObject().put("label", editLabel)))
                                                    loadItems()
                                                } catch (_: Exception) { }
                                                editingItemId = null
                                            }
                                        }) { Text("OK", color = Gold) }
                                    } else {
                                        Text(
                                            item.label, color = TextPrimary, fontSize = 13.sp,
                                            modifier = Modifier.weight(1f).clickable {
                                                editingItemId = item.id; editLabel = item.label
                                            },
                                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            try { api.rouletteDeleteItem(item.id); loadItems() }
                                            catch (_: Exception) { }
                                        }
                                    }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Filled.Delete, "Excluir", tint = DangerRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        // Novo item
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = newLabel,
                                onValueChange = { newLabel = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Nome do prêmio/ação", color = TextFaint, fontSize = 13.sp) },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                                ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val label = newLabel.trim()
                                    if (label.isEmpty()) return@Button
                                    scope.launch {
                                        try {
                                            api.rouletteCreateItem(bodyToMap(JSONObject().apply {
                                                put("ownerId", ownerId); put("label", label)
                                                put("icon", RouletteItem.AUTO_COLORS.getOrNull(items.size % 12)?.let { "🎁" } ?: "🎁")
                                            }))
                                            newLabel = ""; loadItems()
                                        } catch (_: Exception) { }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                            ) { Text("Add", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PKInviteModal — convite PK/co-host (web PKInviteModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PKInviteModal(
    invite: Map<String, Any?>,
    currentUserId: String,
    inviteeName: String = "",
    inviteeAvatar: String? = null,
    isAccepting: Boolean = false,
    isRejecting: Boolean = false,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    val inviterName = (invite["inviterName"] ?: invite["inviter_name"] ?: invite["inviterUsername"] ?: "Usuário").toString()
    val inviterAvatar = (invite["inviterAvatar"] ?: invite["inviter_avatar"] ?: "").toString()
    val inviteType = invite["inviteType"]?.toString() ?: invite["type"]?.toString() ?: ""
    val isCohost = inviteType == "co-host"
    val isPk = inviteType == "pk-battle" || !isCohost

    Dialog(onDismissRequest = onReject) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (isCohost) "Dividir tela com @$inviterName?" else "⚔️ @$inviterName desafiou você para Batalha PK!",
                color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isCohost) "Aceitou o convite — confirme a divisão da tela."
                else "Aceita o desafio? A batalha começa quando os dois aceitarem.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            if (isPk) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(BgSurface).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 64.dp)
                        Text(inviterName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text("VS", color = DangerRed, fontSize = 16.sp, fontWeight = FontWeight.Black, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(inviteeAvatar, inviteeName.ifEmpty { "Você" }, size = 64.dp)
                        Text(inviteeName.ifEmpty { "Você" }, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp))
                        .background(BgSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 80.dp)
                    Box(
                        Modifier.align(Alignment.TopStart).padding(8.dp)
                            .clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha=0.6f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(DangerRed))
                            Spacer(Modifier.width(4.dp))
                            Text(inviterName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = !isRejecting && !isAccepting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DividerColor),
                ) {
                    Text(if (isRejecting) "Recusando..." else "Recusar", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onAccept,
                    enabled = !isAccepting && !isRejecting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                ) {
                    if (isAccepting) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (isAccepting) "Aceitando..." else if (isCohost) "Confirmar" else "Aceitar desafio", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// CoHostModal — convidar co-host / batalha PK / chamada (web CoHostModal.tsx)
// ════════════════════════════════════════════════════════════════════
enum class InviteMode { COHOST, BATTLE, CALL }

@Composable
fun CoHostModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
    mode: InviteMode = InviteMode.COHOST,
    currentUser: User?,
    onInviteSent: (User) -> Unit = {},
    onOpenTimerSettings: () -> Unit = {},
    onToast: ((String, ToastType) -> Unit)? = null,
) {
    if (!visible || currentUser == null) return
    val scope = rememberCoroutineScope()
    val api = ApiClient.api

    var friends by remember { mutableStateOf<List<User>>(emptyList()) }
    var liveUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var searchTerm by remember { mutableStateOf("") }
    var remoteResults by remember { mutableStateOf<List<User>>(emptyList()) }
    var invitingId by remember { mutableStateOf<String?>(null) }

    // Busca remota
    LaunchedEffect(searchTerm, visible) {
        val q = searchTerm.trim()
        if (q.length < 2) { remoteResults = emptyList(); return@LaunchedEffect }
        delay(350)
        try {
            val res = api.searchUsers(q, 10)
            remoteResults = res.users.map { u ->
                User(
                    id = u.id, name = u.name, username = u.username,
                    avatarUrl = u.avatarUrl, level = u.level,
                )
            }.filter { it.id.isNotEmpty() && it.id != currentUser.id }
        } catch (_: Exception) { remoteResults = emptyList() }
    }

    // Carrega amigos + usuários ao vivo
    LaunchedEffect(visible, streamId) {
        if (!visible) return@LaunchedEffect
        loading = true
        try {
            val f = api.getUserFriends(currentUser.id)
            friends = parseUsersList(f)
        } catch (_: Exception) { friends = emptyList() }
        try {
            val r = api.liveOnlineUsers(streamId, "battle")
            liveUsers = (r["users"] as? List<*>)?.mapNotNull { it as? Map<*, *> }?.map { it as Map<String, Any?> } ?: emptyList()
        } catch (_: Exception) { liveUsers = emptyList() }
        loading = false
    }

    // Merge + dedup
    val allUsers = remember(friends, liveUsers, remoteResults, searchTerm) {
        val map = LinkedHashMap<String, User>()
        friends.forEach { map[it.id] = it }
        liveUsers.forEach { lu ->
            val uid = (lu["userId"] ?: "").toString()
            if (uid.isNotEmpty() && !map.containsKey(uid)) {
                map[uid] = User(
                    id = uid,
                    name = (lu["name"] ?: lu["username"] ?: "Usuário").toString(),
                    username = (lu["username"] ?: "").toString(),
                    avatarUrl = (lu["avatarUrl"] ?: "").toString(),
                )
            }
        }
        remoteResults.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        var list = map.values.toList()
        if (searchTerm.isNotBlank()) {
            val t = searchTerm.lowercase()
            list = list.filter { it.name.lowercase().contains(t) || it.id.lowercase().contains(t) }
        }
        // Filtra contas incompletas (sem nome/avatar/id)
        list.filter { it.name.isNotBlank() && it.id.isNotBlank() }
    }

    fun invite(user: User) {
        if (invitingId == user.id) return
        invitingId = user.id
        scope.launch {
            try {
                when (mode) {
                    InviteMode.CALL -> {
                        val r = api.callInvite(bodyToMap(JSONObject().apply {
                            put("guestId", user.id); put("guestName", user.name); put("streamId", streamId)
                        }))
                        if (r["success"] as? Boolean == true) {
                            onToast?.invoke("Chamada enviada para ${user.name}", ToastType.SUCCESS)
                            onInviteSent(user)
                        } else onToast?.invoke((r["error"] ?: "Falha ao enviar").toString(), ToastType.ERROR)
                    }
                    else -> {
                        val inviteType = if (mode == InviteMode.BATTLE) "pk-battle" else "co-host"
                        val r = api.liveInvite(bodyToMap(JSONObject().apply {
                            put("inviteeUsername", user.id)
                            put("inviteeName", user.name)
                            put("streamId", streamId)
                            put("inviteType", inviteType)
                        }))
                        if (r["success"] as? Boolean == true) {
                            onToast?.invoke("Convite enviado para ${user.name}", ToastType.SUCCESS)
                            onInviteSent(user)
                        } else onToast?.invoke((r["error"] ?: "Falha ao enviar").toString(), ToastType.ERROR)
                    }
                }
            } catch (e: Exception) {
                onToast?.invoke("Erro de rede", ToastType.ERROR)
            }
            invitingId = null
        }
    }

    val title = when (mode) {
        InviteMode.BATTLE -> "Batalha PK com criadores"
        InviteMode.CALL -> "Chamada de vídeo com criadores"
        InviteMode.COHOST -> "Co-apresentador com criadores"
    }
    val btnLabel = when (mode) {
        InviteMode.BATTLE -> "Batalha"; InviteMode.CALL -> "Chamar"; InviteMode.COHOST -> "Convidar"
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
                Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                IconButton(onClick = onOpenTimerSettings) { Icon(Icons.Filled.Schedule, "Timer", tint = TextSecondary) }
                Spacer(Modifier.width(8.dp))
            }
            OutlinedTextField(
                value = searchTerm, onValueChange = { searchTerm = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Pesquisar por nome ou usuário", color = TextFaint, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextFaint) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(10.dp))
            if (loading) {
                LoadingBox(Modifier.fillMaxWidth().height(200.dp))
            } else if (allUsers.isEmpty()) {
                EmptyState(Icons.Filled.PersonOff, "Nenhum usuário encontrado")
            } else {
                LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 420.dp)) {
                    items(allUsers, key = { it.id }) { user ->
                        val isLive = liveUsers.any { (it["userId"] ?: "").toString() == user.id && it["status"] == "broadcasting" }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box {
                                UserAvatar(user, size = 44.dp, online = isLive)
                                if (isLive) {
                                    Box(
                                        Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape)
                                            .background(DangerRed).border(2.dp, BgSurface, CircleShape),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(if (isLive) "AO VIVO" else "@${user.username.ifEmpty { user.id }}", color = if (isLive) DangerRed else TextSecondary, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { invite(user) },
                                enabled = invitingId != user.id,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (invitingId == user.id) BgCard2 else DangerRed,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    if (invitingId == user.id) "..." else btnLabel,
                                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PrivateInviteModal — convite para sala privada (web PrivateInviteModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PrivateInviteModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
    hostName: String,
    fee: Int,
    onSendInvite: (String) -> Unit,
) {
    if (!visible) return
    var targetUser by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp),
        ) {
            Text("🔒 Sala Privada", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "$hostName convidou você para a sala privada (taxa: $fee💎)",
                color = TextSecondary, fontSize = 13.sp,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = targetUser, onValueChange = { targetUser = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ID do usuário", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Cancelar", color = TextSecondary)
                }
                Button(
                    onClick = { if (targetUser.isNotBlank()) { onSendInvite(targetUser); onClose() } },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Convidar", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PrivateRoomEntryModal — entrar em sala privada (web PrivateRoomEntryModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PrivateRoomEntryModal(
    visible: Boolean,
    onClose: () -> Unit,
    fee: Int,
    hasAccess: Boolean,
    onPayAndEnter: () -> Unit,
    onRequestAccess: () -> Unit,
) {
    if (!visible) return
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🔒 Sala Privada", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                if (hasAccess) "Você tem acesso a esta sala."
                else "Esta é uma sala privada. Pague $fee💎 para entrar ou peça acesso ao host.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            if (hasAccess) {
                Button(onClick = { onPayAndEnter(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Entrar", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = { onPayAndEnter(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)) {
                    Text("Pagar $fee💎 e entrar", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onRequestAccess(); onClose() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Pedir acesso ao host", color = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onClose) { Text("Cancelar", color = TextFaint) }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PrivateChatModal — chat privado dentro da live (web PrivateChatModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PrivateChatModal(
    visible: Boolean,
    onClose: () -> Unit,
    partnerName: String,
    partnerAvatar: String? = null,
    messages: List<Map<String, Any?>>,
    onSend: (String) -> Unit,
) {
    if (!visible) return
    var input by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().padding(16.dp)
                .clip(RoundedCornerShape(20.dp)).background(BgSurface)
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary) }
                UserAvatarUrl(partnerAvatar, partnerName, size = 36.dp)
                Spacer(Modifier.width(8.dp))
                Text(partnerName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text("🔒", fontSize = 11.sp)
            }
            Hairline(Modifier.padding(vertical = 6.dp))
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(messages) { m ->
                    val mine = m["mine"] as? Boolean ?: false
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Column(
                            Modifier.widthIn(max = 260.dp)
                                .clip(RoundedCornerShape(if (mine) 14.dp else 4.dp))
                                .background(if (mine) AccentPink else BgCard)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text((m["text"] ?: "").toString(), color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }
            ChatKeyboardBar(
                value = input, onValueChange = { input = it },
                onSend = { if (input.isNotBlank()) { onSend(input); input = "" } },
                placeholder = "Mensagem privada...",
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// BlockReportModal — bloquear/reportar (web BlockReportModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun BlockReportModal(
    visible: Boolean,
    onClose: () -> Unit,
    userName: String,
    userId: String,
    onBlock: () -> Unit,
    onReport: (String) -> Unit,
) {
    if (!visible) return
    var reportReason by remember { mutableStateOf("") }
    var showReportForm by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp),
        ) {
            Text("Opções", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("O que deseja fazer com @$userName?", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            if (!showReportForm) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onBlock, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    ) { Text("Bloquear", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = { showReportForm = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentGold),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f)),
                    ) { Text("Reportar", fontWeight = FontWeight.Bold) }
                }
            } else {
                OutlinedTextField(
                    value = reportReason, onValueChange = { reportReason = it },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    placeholder = { Text("Descreva o motivo do reporte", color = TextFaint) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onReport(reportReason); onClose() },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                    enabled = reportReason.isNotBlank(),
                ) { Text("Enviar reporte", fontWeight = FontWeight.Bold, color = Color.Black) }
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancelar", color = TextFaint) }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// UnfriendModal — remover amigo (web UnfriendModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun UnfriendModal(
    visible: Boolean,
    userName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    ConfirmDialog(
        title = "Remover amigo",
        message = "Tem certeza que deseja remover @$userName dos seus amigos?",
        confirmText = "Remover",
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

// ════════════════════════════════════════════════════════════════════
// UserActionModal — ações sobre usuário (web UserActionModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun UserActionModal(
    visible: Boolean,
    onClose: () -> Unit,
    userName: String,
    isFriend: Boolean = false,
    isFollowing: Boolean = false,
    isBlocked: Boolean = false,
    onMessage: () -> Unit = {},
    onFollow: () -> Unit = {},
    onUnfriend: () -> Unit = {},
    onBlock: () -> Unit = {},
    onUnblock: () -> Unit = {},
    onReport: () -> Unit = {},
    onViewProfile: () -> Unit = {},
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("@$userName", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            ModalActionItem("💬 Enviar mensagem", onClick = { onMessage(); onClose() })
            ModalActionItem("👤 Ver perfil", onClick = { onViewProfile(); onClose() })
            ModalActionItem(if (isFollowing) " unfollow" else "➕ Seguir", onClick = { onFollow(); onClose() })
            if (isFriend) ModalActionItem("👋 Remover amigo", onClick = { onUnfriend(); onClose() }, color = AccentGold)
            ModalActionItem(if (isBlocked) "🔓 Desbloquear" else "🚫 Bloquear", onClick = { if (isBlocked) onUnblock() else onBlock(); onClose() }, color = DangerRed)
            ModalActionItem("⚠️ Reportar", onClick = { onReport(); onClose() }, color = DangerRed)
        }
    }
}

@Composable
private fun ModalActionItem(label: String, onClick: () -> Unit, color: Color = TextPrimary) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = color, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

// ════════════════════════════════════════════════════════════════════
// RegionModal — seleção de região/país (web RegionModal.tsx)
// ════════════════════════════════════════════════════════════════════
private val REGIONS = listOf(
    "Brasil", "Argentina", "México", "Colômbia", "Chile", "Peru", "Equador",
    "Portugal", "Espanha", "Estados Unidos", "Filipinas", "Índia", "Outros",
)

@Composable
fun RegionModal(
    visible: Boolean,
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("Região", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            LazyColumn {
                items(REGIONS) { region ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(region); onClose() }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(region, color = if (region == selected) Gold else TextPrimary, fontSize = 15.sp,
                            fontWeight = if (region == selected) FontWeight.Bold else FontWeight.Normal)
                        Spacer(Modifier.weight(1f))
                        if (region == selected) Text("✓", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// CameraPermissionModal / LocationPermissionModal (web equivalents)
// ════════════════════════════════════════════════════════════════════
@Composable
fun CameraPermissionModal(visible: Boolean, onAllow: () -> Unit, onDeny: () -> Unit) {
    if (!visible) return
    Dialog(onDismissRequest = onDeny) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("📷", fontSize = 40.sp)
            Spacer(Modifier.height(10.dp))
            Text("Acesso à câmera", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Precisamos da câmera para transmitir ao vivo e fazer videochamadas.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDeny, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Agora não", color = TextSecondary)
                }
                Button(onClick = onAllow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Permitir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LocationPermissionModal(visible: Boolean, onAllow: () -> Unit, onDeny: () -> Unit) {
    if (!visible) return
    Dialog(onDismissRequest = onDeny) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("📍", fontSize = 40.sp)
            Spacer(Modifier.height(10.dp))
            Text("Acesso à localização", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Usamos sua localização para mostrar lives e usuários próximos.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDeny, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Agora não", color = TextSecondary)
                }
                Button(onClick = onAllow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text("Permitir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ReminderModal — lembretes de live (web ReminderModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ReminderModal(
    visible: Boolean,
    onClose: () -> Unit,
    reminders: List<Map<String, Any?>>,
    onToggleReminder: (String, Boolean) -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🔔 Lembretes", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (reminders.isEmpty()) {
                Text("Nenhum lembrete ativo", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(reminders) { r ->
                        val id = (r["_id"] ?: r["id"] ?: "").toString()
                        val name = (r["name"] ?: r["username"] ?: "Usuário").toString()
                        val avatar = (r["avatarUrl"] ?: r["avatar"] ?: "").toString()
                        val enabled = r["enabled"] as? Boolean ?: r["isActive"] as? Boolean ?: true
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatarUrl(avatar.ifEmpty { null }, name, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Avisar quando entrar ao vivo", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { onToggleReminder(id, it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = AccentPink),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// GoogleAccountModal — contas Google vinculadas (web GoogleAccountModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun GoogleAccountModal(
    visible: Boolean,
    onClose: () -> Unit,
    accounts: List<Map<String, Any?>>,
    onConnect: () -> Unit,
    onDisconnect: (String) -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🔗 Contas Google", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (accounts.isEmpty()) {
                Text("Nenhuma conta vinculada", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            } else {
                accounts.forEach { acc ->
                    val email = (acc["email"] ?: "").toString()
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🇬", fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(email, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Conta Google vinculada", color = TextSecondary, fontSize = 11.sp)
                        }
                        TextButton(onClick = { onDisconnect(email) }) { Text("Desvincular", color = DangerRed, fontSize = 12.sp) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onConnect, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = BgCard2),
            ) { Text("+ Vincular conta Google", color = TextPrimary, fontWeight = FontWeight.Bold) }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ContributionRankingModal — ranking de contribuições (web ContributionRankingModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ContributionRankingModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
) {
    if (!visible) return
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(streamId) {
        try {
            val r = ApiClient.api.pkContributions(streamId)
            entries = (r["contributions"] ?: r["ranking"] ?: r["entries"] ?: emptyList<Any>()) as? List<Map<String, Any?>> ?: emptyList()
        } catch (_: Exception) { entries = emptyList() }
        loading = false
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🏆 Ranking de Contribuições", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (loading) LoadingBox(Modifier.fillMaxWidth().height(120.dp))
            else if (entries.isEmpty()) Text("Sem contribuições ainda", color = TextSecondary, modifier = Modifier.padding(16.dp))
            else LazyColumn {
                items(entries.take(20)) { e ->
                    val rank = (e["rank"] ?: e["position"] ?: 0).toString().toIntOrNull() ?: 0
                    val name = (e["name"] ?: e["username"] ?: "Usuário").toString()
                    val amount = (e["amount"] ?: e["total"] ?: e["diamonds"] ?: 0)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when (rank) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "#$rank" },
                            fontSize = 16.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("$amount💎", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// PandaBlueCardCheckout — checkout cartão (web PandaBlueCardCheckout.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun PandaBlueCheckout(
    visible: Boolean,
    amount: Double,
    onClose: () -> Unit,
    onSuccess: () -> Unit,
    onToast: ((String, ToastType) -> Unit)? = null,
) {
    if (!visible) return
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var processing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("💳 Checkout — PandaBlue", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Valor: R$ %.2f".format(amount), color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            CheckoutField("Número do cartão", cardNumber) { cardNumber = it.filter(Char::isDigit).take(16) }
            Spacer(Modifier.height(10.dp))
            CheckoutField("Nome no cartão", cardName) { cardName = it }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { CheckoutField("MM/AA", expiry) { expiry = it.take(5) } }
                Box(Modifier.weight(1f)) { CheckoutField("CVV", cvv) { cvv = it.filter(Char::isDigit).take(4) } }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (cardNumber.length < 13 || cardName.isBlank() || cvv.length < 3) {
                        onToast?.invoke("Preencha os dados do cartão", ToastType.WARNING); return@Button
                    }
                    processing = true
                    scope.launch {
                        try {
                            val r = ApiClient.api.pandaPaymentIntent(bodyToMap(JSONObject().apply {
                                put("amount", amount); put("cardNumber", cardNumber)
                                put("cardName", cardName); put("expiry", expiry); put("cvv", cvv)
                            }))
                            if (r["success"] as? Boolean == true || r["clientSecret"] != null) {
                                onSuccess()
                            } else onToast?.invoke((r["error"] ?: "Pagamento recusado").toString(), ToastType.ERROR)
                        } catch (e: Exception) {
                            onToast?.invoke("Erro no pagamento", ToastType.ERROR)
                        }
                        processing = false
                    }
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                enabled = !processing,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) {
                if (processing) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Pagar R$ %.2f".format(amount), fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancelar", color = TextFaint) }
        }
    }
}

@Composable
private fun CheckoutField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(label, color = TextFaint, fontSize = 13.sp) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
        ),
        shape = RoundedCornerShape(12.dp),
    )
}

// ════════════════════════════════════════════════════════════════════
// TranslationSettingsModal — tradução de chat (web TranslationSettingsModal.tsx)
// ════════════════════════════════════════════════════════════════════
private val LANGUAGES = listOf(
    "pt" to "Português", "en" to "English", "es" to "Español",
    "fr" to "Français", "de" to "Deutsch", "it" to "Italiano",
    "ja" to "日本語", "ko" to "한국어", "zh" to "中文", "ru" to "",
    "ar" to "العربية", "hi" to "हिन्दी",
)

@Composable
fun TranslationSettingsModal(
    visible: Boolean,
    userId: String,
    onClose: () -> Unit,
    onSave: (String, Boolean) -> Unit,
) {
    if (!visible) return
    var targetLang by remember { mutableStateOf("pt") }
    var autoTranslate by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible, userId) {
        if (!visible) return@LaunchedEffect
        try {
            val r = ApiClient.api.getTranslationSettings(userId)
            targetLang = (r["targetLang"] ?: r["language"] ?: "pt").toString()
            autoTranslate = r["autoTranslate"] as? Boolean ?: r["enabled"] as? Boolean ?: true
        } catch (_: Exception) { }
        loading = false
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🌐 Tradução do chat", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            if (loading) LoadingBox(Modifier.fillMaxWidth().height(100.dp)) else {
                Text("Traduzir mensagens para:", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    items(LANGUAGES) { (code, name) ->
                        Row(
                            Modifier.fillMaxWidth().clickable { targetLang = code }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(name, color = if (code == targetLang) Gold else TextPrimary, fontSize = 14.sp,
                                fontWeight = if (code == targetLang) FontWeight.Bold else FontWeight.Normal)
                            Spacer(Modifier.weight(1f))
                            if (code == targetLang) Text("✓", color = Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tradução automática", color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(checked = autoTranslate, onCheckedChange = { autoTranslate = it }, colors = SwitchDefaults.colors(checkedTrackColor = AccentPink))
                }
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                ApiClient.api.updateTranslationSettings(userId, bodyToMap(JSONObject().apply {
                                    put("targetLang", targetLang); put("autoTranslate", autoTranslate)
                                }))
                            } catch (_: Exception) { }
                        }
                        onSave(targetLang, autoTranslate); onClose()
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Salvar", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// EndStreamConfirmationModal — confirmar fim da live (web EndStreamConfirmationModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun EndStreamConfirmationModal(
    visible: Boolean,
    stats: Map<String, Any?>,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    if (!visible) return
    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp)
                .clip(RoundedCornerShape(24.dp)).background(BgCard).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🔴", fontSize = 44.sp)
            Spacer(Modifier.height(8.dp))
            Text("Encerrar transmissão?", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Sua live será encerrada para todos os espectadores.", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            // Stats resumidas
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text((stats["viewers"] ?: stats["peakViewers"] ?: 0).toString(), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("espectadores", color = TextSecondary, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text((stats["duration"] ?: "").toString(), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("duração", color = TextSecondary, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text((stats["gifts"] ?: 0).toString(), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("presentes", color = TextSecondary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Continuar", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onConfirm, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = DangerRed)) {
                    Text("Encerrar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// CategoryModal / CategorySelector — escolher categoria da live
// ════════════════════════════════════════════════════════════════════
private val LIVE_CATEGORIES = listOf(
    "Just Chatting" to "💬", "Music" to "🎵", "Gaming" to "🎮",
    "IRL" to "🌍", "Cooking" to "🍳", "Fitness" to "💪",
    "Art" to "🎨", "Dance" to "💃", "ASMR" to "🎧", "Talk" to "🗣️",
)

@Composable
fun CategorySelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        LIVE_CATEGORIES.forEach { (cat, emoji) ->
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (cat == selected) AccentPink.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(emoji, fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text(cat, color = if (cat == selected) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (cat == selected) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (cat == selected) Text("✓", color = Gold)
            }
        }
    }
}

@Composable
fun CategoryModal(
    visible: Boolean,
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("Escolha a categoria", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            CategorySelector(selected = selected, onSelect = { onSelect(it); onClose() })
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// OnlineUsersModal — espectadores online (web OnlineUsersModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun OnlineUsersModal(
    visible: Boolean,
    onClose: () -> Unit,
    streamId: String,
    onOpenProfile: (String) -> Unit = {},
    onKick: (String) -> Unit = {},
    isHost: Boolean = false,
) {
    if (!visible) return
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(streamId) {
        try {
            val r = ApiClient.api.liveOnlineUsers(streamId)
            users = (r["users"] ?: emptyList<Any>()) as? List<Map<String, Any?>> ?: emptyList()
        } catch (_: Exception) { users = emptyList() }
        loading = false
    }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("👥 Espectadores (${users.size})", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
            }
            if (loading) LoadingBox(Modifier.fillMaxWidth().height(120.dp))
            else if (users.isEmpty()) Text("Nenhum espectador", color = TextSecondary, modifier = Modifier.padding(16.dp))
            else LazyColumn {
                items(users.take(100)) { u ->
                    val uid = (u["userId"] ?: u["id"] ?: "").toString()
                    val name = (u["name"] ?: u["username"] ?: "Usuário").toString()
                    val avatar = (u["avatarUrl"] ?: u["avatar"] ?: "").toString()
                    val role = (u["role"] ?: "").toString()
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenProfile(uid) }
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatarUrl(avatar.ifEmpty { null }, name, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (role.isNotEmpty()) Text(role, color = Gold, fontSize = 10.sp)
                        }
                        if (isHost && role != "host") {
                            IconButton(onClick = { onKick(uid) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.RemoveCircle, "Remover", tint = DangerRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// HostNoticePlaque — aviso do host sobre a live (web HostNoticePlaque.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun HostNoticePlaque(text: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E3A8A).copy(alpha = 0.95f))
            .border(1.dp, AccentBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("📢", fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Filled.Close, "Fechar", tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ResolutionPanel — qualidade do stream (web ResolutionPanel.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ResolutionPanel(
    visible: Boolean,
    currentQuality: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    val qualities = listOf("Auto", "1080p", "720p", "480p", "360p", "160p")
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("📺 Qualidade", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            qualities.forEach { q ->
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(q); onClose() }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(q, color = if (q == currentQuality) Gold else TextPrimary, fontSize = 15.sp,
                        fontWeight = if (q == currentQuality) FontWeight.Bold else FontWeight.Normal)
                    Spacer(Modifier.weight(1f))
                    if (q == currentQuality) Text("✓", color = Gold)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamTypeSelector — tipo de transmissão (web StreamTypeSelector.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun StreamTypeSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val types = listOf(
        "camera" to ("📹" to "Câmera"),
        "screen" to ("🖥️" to "Tela"),
        "both" to ("📹🖥️" to "Câmera + Tela"),
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { (key, pair) ->
            val (emoji, label) = pair
            val sel = key == selected
            Column(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) AccentPink.copy(alpha = 0.25f) else BgCard)
                    .border(1.dp, if (sel) AccentPink else DividerColor, RoundedCornerShape(12.dp))
                    .clickable { onSelect(key) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(emoji, fontSize = 24.sp)
                Text(label, color = if (sel) Gold else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamConfigForm — formulário de config da live (web StreamConfigForm.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun StreamConfigForm(
    title: String,
    onTitleChange: (String) -> Unit,
    category: String,
    onCategorySelect: () -> Unit,
    streamType: String,
    onTypeSelect: (String) -> Unit,
    isPrivate: Boolean,
    onPrivateToggle: (Boolean) -> Unit,
    entryFee: String,
    onFeeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title, onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Título da live", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(12.dp),
        )
        // Categoria
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard)
                .clickable(onClick = onCategorySelect).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🏷️", fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text("Categoria", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(category, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        // Tipo
        StreamTypeSelector(selected = streamType, onSelect = onTypeSelect)
        // Privada
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("🔒 Live privada", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Só entra quem pagar ou for convidado", color = TextSecondary, fontSize = 11.sp)
            }
            Switch(checked = isPrivate, onCheckedChange = onPrivateToggle, colors = SwitchDefaults.colors(checkedTrackColor = AccentPink))
        }
        if (isPrivate) {
            OutlinedTextField(
                value = entryFee, onValueChange = { onFeeChange(it.filter(Char::isDigit)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Taxa de entrada (diamantes)", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamUrlConfig — config de URLs RTMP/HLS (web StreamUrlConfig.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun StreamUrlConfig(
    rtmpUrl: String,
    streamKey: String,
    onRtmpChange: (String) -> Unit,
    onKeyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🔗 Configuração de stream", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = rtmpUrl, onValueChange = onRtmpChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("URL RTMP", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(10.dp),
        )
        OutlinedTextField(
            value = streamKey, onValueChange = onKeyChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Stream Key", color = TextFaint) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(10.dp),
        )
    }
}

// ════════════════════════════════════════════════════════════════════
// LiveNotificationModal — notificações da live (web LiveNotificationModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun LiveNotificationModal(
    visible: Boolean,
    onClose: () -> Unit,
    notifications: List<Map<String, Any?>>,
    onMarkRead: (String) -> Unit = {},
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🔔 Notificações", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { notifications.forEach { (it["_id"] ?: it["id"])?.let { id -> onMarkRead(id.toString()) } } }) {
                    Text("Marcar todas", color = Gold, fontSize = 12.sp)
                }
            }
            if (notifications.isEmpty()) Text("Nenhuma notificação", color = TextSecondary, modifier = Modifier.padding(16.dp))
            else LazyColumn {
                items(notifications.take(50)) { n ->
                    val id = (n["_id"] ?: n["id"] ?: "").toString()
                    val read = n["read"] as? Boolean ?: false
                    val title = (n["title"] ?: n["message"] ?: "Notificação").toString()
                    val time = (n["createdAt"] ?: "").toString().take(16)
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (read) Color.Transparent else AccentPink.copy(alpha = 0.06f))
                            .clickable { onMarkRead(id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = if (read) FontWeight.Normal else FontWeight.Bold, maxLines = 2)
                            Text(time, color = TextFaint, fontSize = 10.sp)
                        }
                        if (!read) Box(Modifier.size(8.dp).clip(CircleShape).background(AccentPink))
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// LiveStreamManualModal — configurar live manual/externa (web LiveStreamManualModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun LiveStreamManualModal(
    visible: Boolean,
    onClose: () -> Unit,
    onStart: (String, String) -> Unit,
) {
    if (!visible) return
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Just Chatting") }
    var streamUrl by remember { mutableStateOf("") }
    var showCategory by remember { mutableStateOf(false) }

    AppBottomSheet(onDismiss = onClose) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        ) {
            Text("📡 Live manual/externa", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Título da transmissão", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp)).background(BgCard)
                    .clickable { showCategory = true }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🏷️", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text("Categoria", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(category, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = streamUrl, onValueChange = { streamUrl = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("URL do stream (HLS/RTMP)", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onStart(title, streamUrl); onClose() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                enabled = title.isNotBlank() && streamUrl.isNotBlank(),
            ) { Text("Iniciar transmissão", fontWeight = FontWeight.Bold) }
        }
    }

    if (showCategory) {
        CategoryModal(visible = true, selected = category, onSelect = { category = it }, onClose = { showCategory = false })
    }
}

// ════════════════════════════════════════════════════════════════════
// CoHostInvitationScreen — tela de convite co-host recebida (web CoHostInvitationScreen.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun CoHostInvitationScreen(
    invite: Map<String, Any?>,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    val inviterName = (invite["inviterName"] ?: invite["fromName"] ?: "Usuário").toString()
    val inviterAvatar = (invite["inviterAvatar"] ?: invite["fromAvatar"] ?: "").toString()
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🤝", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("Convite de Co-apresentador", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("@$inviterName quer dividir a tela com você ao vivo!", color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        UserAvatarUrl(inviterAvatar.ifEmpty { null }, inviterName, size = 80.dp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDecline, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Text("Recusar", color = TextSecondary, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onAccept, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                Text("Aceitar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// FriendRequestNotification — notificação de pedido de amizade (web FriendRequestNotification.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun FriendRequestNotification(
    requesterName: String,
    requesterAvatar: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(1.dp, AccentPink.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatarUrl(requesterAvatar, requesterName, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("$requesterName", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("enviou um pedido de amizade", color = TextSecondary, fontSize = 11.sp)
        }
        TextButton(onClick = onDecline) { Text("✕", color = DangerRed, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onAccept) { Text("✓", color = OnlineGreen, fontWeight = FontWeight.Bold) }
    }
}

// ════════════════════════════════════════════════════════════════════
// JoinEffectOverlay — efeito de entrada na live (web JoinEffectOverlay.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun JoinEffectOverlay(userName: String, onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2500)
        visible = false
        onFinished()
    }
    if (!visible) return
    Box(
        Modifier.fillMaxWidth().padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(AccentPurple.copy(alpha=0.8f), AccentPink.copy(alpha=0.8f))))
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("🎉 $userName entrou na live!", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// ════════════════════════════════════════════════════════════════════
// GiftModal — seleção/envio de presente (web GiftModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun GiftModal(
    visible: Boolean,
    onClose: () -> Unit,
    gifts: List<Map<String, Any?>>,
    userDiamonds: Int,
    onSendGift: (Map<String, Any?>, Int) -> Unit,
) {
    if (!visible) return
    var selected by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var quantity by remember { mutableIntStateOf(1) }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🎁 Presentes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                DiamanteDisplay(userDiamonds, showPlus = false)
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
            }
            // Grid de presentes
            val cols = 4
            gifts.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { gift ->
                        val gid = (gift["_id"] ?: gift["id"] ?: "").toString()
                        val name = (gift["name"] ?: gift["title"] ?: "Presente").toString()
                        val price = (gift["price"] ?: gift["diamonds"] ?: gift["cost"] ?: 0)
                        val priceInt = (price as? Number)?.toInt() ?: price.toString().toIntOrNull() ?: 0
                        val emoji = (gift["icon"] ?: gift["emoji"] ?: gift["image"] ?: "🎁").toString()
                        val sel = selected?.let { (it["_id"] ?: it["id"])?.toString() == gid } == true
                        Column(
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) AccentPink.copy(alpha = 0.25f) else BgCard)
                                .border(1.dp, if (sel) AccentPink else DividerColor, RoundedCornerShape(12.dp))
                                .clickable { selected = gift }
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(emoji, fontSize = 28.sp)
                            Text(name, color = TextPrimary, fontSize = 10.sp, maxLines = 1)
                            Text("${priceInt}💎", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            // Quantidade + enviar
            selected?.let { g ->
                val price = ((g["price"] ?: g["diamonds"] ?: g["cost"] ?: 0) as? Number)?.toInt()
                    ?: (g["price"] ?: g["diamonds"] ?: g["cost"] ?: "0").toString().toIntOrNull() ?: 0
                val total = price * quantity
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { quantity = (quantity - 1).coerceAtLeast(1) }, enabled = quantity > 1) {
                        Icon(Icons.Filled.RemoveCircle, "-", tint = if (quantity > 1) TextPrimary else TextFaint)
                    }
                    Text("$quantity", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center)
                    IconButton(onClick = { quantity++ }) {
                        Icon(Icons.Filled.AddCircle, "+", tint = TextPrimary)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Total: ${total}💎", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { onSendGift(g, quantity); onClose() },
                        enabled = total <= userDiamonds,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                    ) { Text("Enviar", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// GiftAnimationOverlay / GiftAnimationPanel — animação de presente recebido
// ════════════════════════════════════════════════════════════════════
data class GiftEvent(val senderName: String, val giftName: String, val giftIcon: String, val quantity: Int)

@Composable
fun GiftAnimationOverlay(gift: GiftEvent?, onFinished: () -> Unit) {
    if (gift == null) return
    var visible by remember { mutableStateOf(true) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, animationSpec = tween(500), label = "giftAlpha")
    LaunchedEffect(gift) {
        delay(3000)
        visible = false
        delay(600)
        onFinished()
    }
    Box(
        Modifier.fillMaxWidth().padding(vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.graphicsLayer(alpha = alpha)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(AccentPurple.copy(alpha=0.9f), AccentPink.copy(alpha=0.9f))))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(gift.giftIcon, fontSize = 40.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("${gift.senderName} enviou", color = Color.White.copy(alpha=0.9f), fontSize = 12.sp)
                Text("${gift.giftName} x${gift.quantity}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun GiftAnimationPanel(gifts: List<GiftEvent>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        gifts.takeLast(3).forEach { g ->
            Row(
                Modifier.clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(g.giftIcon, fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text("${g.senderName}: ${g.giftName}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// GiftAdminPanel — painel admin de presentes (web GiftAdminPanel.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun GiftAdminPanel(
    visible: Boolean,
    onClose: () -> Unit,
    gifts: List<Map<String, Any?>>,
    onAddGift: (name: String, price: Int, emoji: String) -> Unit,
    onDeleteGift: (String) -> Unit,
) {
    if (!visible) return
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🎁") }

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🎁 Gerenciar presentes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            // Lista
            LazyColumn(Modifier.heightIn(max = 200.dp)) {
                items(gifts) { g ->
                    val gid = (g["_id"] ?: g["id"] ?: "").toString()
                    val gname = (g["name"] ?: g["title"] ?: "").toString()
                    val gprice = (g["price"] ?: g["diamonds"] ?: 0).toString()
                    val gemoji = (g["icon"] ?: g["emoji"] ?: g["image"] ?: "🎁").toString()
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(gemoji, fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(gname, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("$gprice💎", color = Gold, fontSize = 11.sp)
                        }
                        IconButton(onClick = { onDeleteGift(gid) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, "Excluir", tint = DangerRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            // Form novo
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 24.sp, modifier = Modifier.clickable { emoji = if (emoji == "🎁") "❤️" else "🎁" })
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nome", color = TextFaint, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = price, onValueChange = { price = it.filter(Char::isDigit) },
                    modifier = Modifier.width(80.dp),
                    placeholder = { Text("💎", color = TextFaint, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                IconButton(onClick = {
                    val p = price.toIntOrNull() ?: 0
                    if (name.isNotBlank() && p > 0) { onAddGift(name, p, emoji); name = ""; price = "" }
                }) { Icon(Icons.Filled.AddCircle, "Adicionar", tint = AccentPink) }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// LiveHeader — header da live (web LiveHeader.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun LiveHeader(
    hostName: String,
    hostAvatar: String?,
    viewerCount: Int,
    category: String,
    onBack: () -> Unit,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=0.7f), Color.Transparent)))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
        }
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha=0.4f)).clickable(onClick = onProfileClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatarUrl(hostAvatar, hostName, size = 34.dp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(hostName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("👁 $viewerCount  •  $category", color = Color.White.copy(alpha=0.8f), fontSize = 10.sp)
            }
        }
        Box(
            Modifier.clip(RoundedCornerShape(12.dp))
                .background(DangerRed).padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(4.dp))
                Text("AO VIVO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamLikeButton — botão de like animado (web StreamLikeButton.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun StreamLikeButton(
    liked: Boolean,
    likeCount: Int,
    onLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heartScale = remember { Animatable(1f) }
    val heartScope = rememberCoroutineScope()
    Column(
        modifier.clickable {
            heartScope.launch {
                heartScale.snapTo(1.4f)
                heartScale.animateTo(1f, tween(300))
            }
            onLike()
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "❤️", fontSize = (24 * heartScale.value).sp,
            modifier = Modifier.graphicsLayer(scaleX = heartScale.value, scaleY = heartScale.value),
        )
        Text("$likeCount", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// ════════════════════════════════════════════════════════════════════
// StreamToolsPanel — painel de ferramentas da live (web StreamToolsPanel.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun StreamToolsPanel(
    isHost: Boolean,
    micOn: Boolean,
    cameraOn: Boolean,
    soundOn: Boolean,
    onToggleMic: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRoulette: () -> Unit = {},
    onOpenCoHost: () -> Unit = {},
    onOpenPK: () -> Unit = {},
    onOpenCall: () -> Unit = {},
    onOpenBeauty: () -> Unit = {},
    onOpenTranslation: () -> Unit = {},
    onOpenGiftAdmin: () -> Unit = {},
    onEndStream: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isHost) {
            ToolButton("🎡", "Roleta", onOpenRoulette)
            ToolButton("🤝", "Co-host", onOpenCoHost)
            ToolButton("⚔️", "Batalha PK", onOpenPK)
            ToolButton("📞", "Chamada", onOpenCall)
            ToolButton("💄", "Beleza", onOpenBeauty)
            ToolButton("🌐", "Tradução", onOpenTranslation)
            ToolButton("🎁", "Presentes", onOpenGiftAdmin)
            ToolButton("🔴", "Encerrar", onEndStream, danger = true)
        }
        ToolButton(if (micOn) "🎤" else "🔇", "Mic", onToggleMic)
        ToolButton(if (cameraOn) "📹" else "📷", "Câmera", onToggleCamera)
        ToolButton(if (soundOn) "🔊" else "🔇", "Som", onToggleSound)
    }
}

@Composable
private fun ToolButton(emoji: String, label: String, onClick: () -> Unit, danger: Boolean = false) {
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (danger) DangerRed.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 22.sp)
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

// ════════════════════════════════════════════════════════════════════
// GateTransitionOverlay — transição de verificação etária (web GateTransitionOverlay.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun GateTransitionOverlay(visible: Boolean, message: String = "Verificando...") {
    if (!visible) return
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Gold, strokeWidth = 3.dp, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(16.dp))
            Text(message, color = TextSecondary, fontSize = 14.sp)
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// AgeVerificationGate — portão de verificação etária (web AgeVerificationGate.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun AgeVerificationGate(
    required: Boolean,
    verified: Boolean,
    onVerify: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!required || verified) {
        content()
        return
    }
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🔞", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text("Verificação etária", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Este conteúdo é para maiores de 18 anos. Verifique sua idade para continuar.",
            color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onVerify, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
            Text("Verificar idade", fontWeight = FontWeight.Bold)
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ConnectionQualityIndicator — indicador de qualidade (web ConnectionQualityIndicator.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ConnectionQualityIndicator(quality: String, modifier: Modifier = Modifier) {
    val (color, label) = when (quality.lowercase()) {
        "good", "alta", "excellent" -> OnlineGreen to "Boa"
        "medium", "média", "fair" -> AccentGold to "Média"
        "poor", "baixa", "bad" -> DangerRed to "Ruim"
        else -> TextSecondary to "—"
    }
    Row(modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=0.5f)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

// ════════════════════════════════════════════════════════════════════
// BroadcasterProfileModal — mini perfil do broadcaster (web BroadcasterProfileModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun BroadcasterProfileModal(
    visible: Boolean,
    onClose: () -> Unit,
    userId: String,
    name: String,
    avatarUrl: String?,
    level: Int = 1,
    isFollowing: Boolean = false,
    onFollow: () -> Unit = {},
    onMessage: () -> Unit = {},
) {
    if (!visible) return
    AppBottomSheet(onDismiss = onClose) {
        Column(
            Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UserAvatarUrl(avatarUrl, name, size = 72.dp)
            Spacer(Modifier.height(10.dp))
            Text(name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelBadge(level, size = 22.dp)
                Spacer(Modifier.width(6.dp))
                if (level >= 5) PremiumLevelBadge(level = level)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onMessage, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("💬 Msg", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Button(
                    onClick = onFollow, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFollowing) BgCard2 else AccentPink),
                ) {
                    Text(if (isFollowing) "Seguindo" else "Seguir", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// RankedAvatar — avatar com cor de ranking (web RankedAvatar.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun RankedAvatar(rank: Int, avatarUrl: String?, name: String?, size: Dp = 44.dp) {
    val ringColor = when (rank) {
        1 -> Color(0xFFFFD700); 2 -> Color(0xFFC0C0C0); 3 -> Color(0xFFCD7F32)
        else -> AccentPink
    }
    Box(Modifier.size(size + 6.dp).clip(CircleShape).border(3.dp, ringColor, CircleShape), contentAlignment = Alignment.Center) {
        UserAvatarUrl(avatarUrl, name, size = size)
    }
}

// ════════════════════════════════════════════════════════════════════
// ClubCrestIcon — ícone de clã (web ClubCrestIcon.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun ClubCrestIcon(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(AccentPurple, AccentPink))),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = (size.value * 0.35f).sp)
    }
}

// ════════════════════════════════════════════════════════════════════
// ChatMessage / EntryChatMessage / CaptionChatMessage — bolhas de chat da live
// ════════════════════════════════════════════════════════════════════
data class LiveChatMsg(
    val id: String,
    val userId: String,
    val userName: String,
    val avatarUrl: String?,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystem: Boolean = false,
    val isEntry: Boolean = false,
    val level: Int = 1,
    val badge: String? = null,
)

@Composable
fun LiveChatMessageBubble(msg: LiveChatMsg, isBroadcaster: Boolean = false, modifier: Modifier = Modifier) {
    if (msg.isSystem) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                msg.text, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=0.5f)).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        return
    }
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.Top) {
        UserAvatarUrl(msg.avatarUrl, msg.userName, size = 28.dp)
        Spacer(Modifier.width(6.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(msg.userName, color = if (isBroadcaster) Gold else AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                msg.badge?.let { Text(" $it", fontSize = 10.sp) }
                LevelBadge(msg.level, size = 14.dp)
                Spacer(Modifier.width(4.dp))
                Text(msg.text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun EntryChatMessage(userName: String, avatarUrl: String?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        UserAvatarUrl(avatarUrl, userName, size = 24.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            "$userName entrou na live", color = OnlineGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=0.4f)).padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CaptionChatMessage(text: String, userName: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(
            "$userName: $text", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha=0.6f)).padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

// ════════════════════════════════════════════════════════════════════
// BeautyEffectsPanel / TeBeautyPanel — painel de efeitos de beleza
// ════════════════════════════════════════════════════════════════════
@Composable
fun BeautyEffectsPanel(
    visible: Boolean,
    onClose: () -> Unit,
    onApplyBeauty: (String, Float) -> Unit = { _, _ -> },
    onReset: () -> Unit = {},
) {
    if (!visible) return
    val effects = listOf(
        "Suavizar" to "smooth", "Clarear" to "whiten", "Rosar" to "rosy",
        "Afinar" to "slim", "Realçar olhos" to "eyes", "Realçar nariz" to "nose",
        "Esticar rosto" to "face", "Engrandecer olhos" to "eyeSize",
    )
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("💄 Efeitos de beleza", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onReset) { Text("Resetar", color = DangerRed, fontSize = 12.sp) }
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar", tint = TextSecondary) }
            }
            LazyColumn {
                items(effects) { (label, key) ->
                    var value by remember { mutableFloatStateOf(0.5f) }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("${(value * 100).toInt()}%", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = value, onValueChange = { value = it; onApplyBeauty(key, it) },
                            colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = AccentPink),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeBeautyPanel(
    visible: Boolean,
    onClose: () -> Unit,
    onApplyEffect: (String, Float) -> Unit = { _, _ -> },
    onReset: () -> Unit = {},
) {
    // Painel alternativo — mesma função, categorias diferentes
    BeautyEffectsPanel(visible, onClose, onApplyEffect, onReset)
}

// ════════════════════════════════════════════════════════════════════
// LiveCallInvitation — UI de chamada recebida (web LiveCallInvitation.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun LiveCallInvitation(
    callerName: String,
    callerAvatar: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    isVideo: Boolean = true,
) {
    Column(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(if (isVideo) "📹" else "📞", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text("Chamada ${if (isVideo) "de vídeo" else "de áudio"} recebida", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(callerName, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        UserAvatarUrl(callerAvatar, callerName, size = 90.dp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(DangerRed).clickable(onClick = onDecline),
                    contentAlignment = Alignment.Center,
                ) { Text("✕", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(6.dp))
                Text("Recusar", color = Color.White, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(OnlineGreen).clickable(onClick = onAccept),
                    contentAlignment = Alignment.Center,
                ) { Text("✓", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(6.dp))
                Text("Aceitar", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// ToolsModal — grade de ferramentas da live (web live/ToolsModal.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun LiveToolsModal(
    visible: Boolean,
    onClose: () -> Unit,
    isHost: Boolean,
    onRoulette: () -> Unit = {},
    onCoHost: () -> Unit = {},
    onBattle: () -> Unit = {},
    onCall: () -> Unit = {},
    onCamera: () -> Unit = {},
    onBeauty: () -> Unit = {},
    onMic: () -> Unit = {},
    onTranslation: () -> Unit = {},
    onGiftAdmin: () -> Unit = {},
    onEndStream: () -> Unit = {},
    micOn: Boolean = true,
    cameraOn: Boolean = true,
) {
    if (!visible) return
    val tools = mutableListOf<Triple<String, String, () -> Unit>>()
    if (isHost) {
        tools += Triple("🎡", "Roleta", onRoulette)
        tools += Triple("🤝", "Co-host", onCoHost)
        tools += Triple("⚔️", "Batalha", onBattle)
        tools += Triple("📞", "Chamada", onCall)
        tools += Triple("🎁", "Presentes", onGiftAdmin)
    }
    tools += Triple("📹", "Câmera", onCamera)
    tools += Triple("💄", "Beleza", onBeauty)
    tools += Triple("🎤", "Mic", onMic)
    tools += Triple("🌐", "Tradução", onTranslation)
    if (isHost) tools += Triple("🔴", "Encerrar", onEndStream)

    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🛠️ Ferramentas", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tools.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { (emoji, label, action) ->
                            Column(
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BgCard)
                                    .clickable { action(); onClose() }
                                    .padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(emoji, fontSize = 26.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// Utilitários
// ════════════════════════════════════════════════════════════════════
internal fun itToMap(obj: JSONObject): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val k = keys.next().toString()
        map[k] = when (val v = obj.opt(k)) {
            JSONObject.NULL -> null
            is JSONObject -> itToMap(v)
            is org.json.JSONArray -> (0 until v.length()).map { i -> v.opt(i)?.let { if (it is JSONObject) itToMap(it) else it } }
            else -> v
        }
    }
    return map
}

internal fun bodyToMap(obj: JSONObject): Map<String, Any?> = itToMap(obj)

private fun parseUsersList(resp: Map<String, Any?>): List<User> {
    val list = (resp["friends"] ?: resp["users"] ?: resp["data"] ?: emptyList<Any>()) as? List<*> ?: return emptyList()
    return list.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        User(
            id = (m["id"] ?: m["userId"] ?: m["_id"] ?: "").toString(),
            name = (m["name"] ?: m["displayName"] ?: m["username"] ?: "Usuário").toString(),
            username = (m["username"] ?: "").toString(),
            avatarUrl = (m["avatarUrl"] ?: m["avatar"] ?: "").toString(),
            level = (m["level"] as? Number)?.toInt() ?: 1,
        )
    }.filter { it.id.isNotEmpty() }
}
