package com.livego.app.ui.profile.subs

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.PurchasePackage
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════════
// Carteira — abas "Diamantes" / "Ganhos" (WalletScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun WalletScreen(
    onBack: () -> Unit,
    initialTab: String = trRaw("Diamante"),
    onOpenPurchase: (PurchasePackage, String) -> Unit = { _, _ -> },
    onOpenHistory: () -> Unit = {},
    onOpenWithdrawConfig: () -> Unit = {},
) {
    var tab by remember { mutableStateOf(if (initialTab == "Ganhos") 1 else 0) }
    var packages by remember { mutableStateOf<List<PurchasePackage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val me by AuthStore.user.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    // Moeda inicial por país — igual ao web (pt/ph→EUR, us/ar/co→USD, resto BRL)
    val countryCode = (me?.country ?: "").trim().lowercase()
    var currency by remember {
        mutableStateOf(
            when {
                countryCode == "pt" || countryCode == "ph" -> "EUR"
                countryCode == "us" || countryCode == "ar" || countryCode == "co" -> "USD"
                else -> "BRL"
            }
        )
    }
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // Mesma rota do web: GET /api/checkout/pack → array de pacotes
                val list = ApiClient.api.getDiamondPackages()
                packages = list.ifEmpty {
                    listOf(
                        PurchasePackage(diamonds = 800, price = 7.00),
                        PurchasePackage(diamonds = 3000, price = 25.00),
                        PurchasePackage(diamonds = 6000, price = 60.00),
                        PurchasePackage(diamonds = 20000, price = 180.00),
                        PurchasePackage(diamonds = 36000, price = 350.00),
                        PurchasePackage(diamonds = 65000, price = 600.00),
                        PurchasePackage(diamonds = 100000, price = 0.0, isFreeDev = true),
                    )
                }
            } catch (_: Exception) {
                packages = listOf(
                    PurchasePackage(diamonds = 800, price = 7.00),
                    PurchasePackage(diamonds = 3000, price = 25.00),
                    PurchasePackage(diamonds = 6000, price = 60.00),
                    PurchasePackage(diamonds = 20000, price = 180.00),
                    PurchasePackage(diamonds = 36000, price = 350.00),
                    PurchasePackage(diamonds = 65000, price = 600.00),
                    PurchasePackage(diamonds = 100000, price = 0.0, isFreeDev = true),
                )
            }
            loading = false
        }
    }

    // Pacote free-dev só aparece para o dono do app (APP_OWNER_ID do web)
    val APP_OWNER_ID = "6771613"
    val visiblePackages = remember(packages, me?.id) {
        if (me?.id == APP_OWNER_ID) packages else packages.filter { !it.isFreeDev }
    }

    // Conversão BRL → moeda exibida (mesmas taxas do front-end web)
    fun convert(price: Double): Double = when (currency) {
        "EUR" -> kotlin.math.round(price * 0.1613 * 100) / 100
        "USD" -> kotlin.math.round(price * 0.1786 * 100) / 100
        else -> price
    }
    fun symbol(): String = when (currency) { "EUR" -> "€"; "USD" -> "US$"; else -> trRaw("R$") }
    fun label(): String = when (currency) { "EUR" -> "EUR"; "USD" -> "USD"; else -> "BRL" }

    Column(Modifier.fillMaxSize().background(Color(0xFF09080B))) {
        // Header glass-strong: voltar | abas centradas | histórico
        Row(
            Modifier.fillMaxWidth()
                .background(GlassBg)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                WalletTab(trRaw("Diamante"), tab == 0) { tab = 0 }
                Spacer(Modifier.width(28.dp))
                WalletTab(trRaw("Ganhos"), tab == 1) { tab = 1 }
            }
            IconButton(onClick = onOpenHistory) {
                Text("☰", color = Color.White, fontSize = 18.sp)
            }
        }

        Column(
            Modifier.weight(1f).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
        ) {
            if (tab == 0) {
                // DiamanteDisplay — card de saldo
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Color(0xFF17161B), Color(0xFF0C0D10))
                            )
                        )
                        .border(1.dp, Color(0x26F59E0B), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                ) {
                    Text(trRaw("MEUS DIAMANTES"), color = Color(0xFF8E9196), fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0A0A0D))
                                .border(1.dp, Color(0x59D97706), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🪙", fontSize = 30.sp)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                "%,d".format(me?.diamonds ?: 0),
                                color = Color.White, fontSize = 42.sp,
                                fontWeight = FontWeight.Black, lineHeight = 40.sp,
                            )
                            Text(trRaw("diamantes"), color = Color(0xFF6B7280), fontSize = 12.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Seletor de moeda — flags do web: BRL=🇧🇷, EUR=🇵🇭, USD=🇪🇨
                Row(
                    Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    listOf(
                        Triple("BRL", "🇧🇷", "BRL"),
                        Triple("EUR", "🇵🇭", "EUR"),
                        Triple("USD", "🇪🇨", "USD"),
                    ).forEach { (code, flag, label) ->
                        val selected = currency == code
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp)
                                .clickable { currency = code },
                        ) {
                            Box(
                                Modifier.size(36.dp).clip(CircleShape)
                                    .background(Color(0x14FFFFFF))
                                    .border(1.dp, Color(0x1AFFFFFF), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(flag, fontSize = 22.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                label, fontSize = 11.sp, fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                color = if (selected) Color.White else Color(0xFF8A8894),
                                modifier = Modifier.alpha(if (selected) 1f else 0.4f),
                            )
                        }
                    }
                }

                if (loading) {
                    LoadingBox(Modifier.fillMaxWidth().height(200.dp))
                } else {
                    // Grid 2 colunas de pacotes glass — igual ao web
                    visiblePackages.chunked(2).forEach { row ->
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            row.forEach { pkg ->
                                PackageCard(pkg, currency, symbol(), convert(pkg.price), Modifier.weight(1f)) {
                                    if (pkg.isFreeDev) {
                                        // Recarga dev — api.addDiamonds(userId, 100000)
                                        scope.launch {
                                            try {
                                                val res = ApiClient.api.addDiamonds(
                                                    mapOf("userId" to (me?.id ?: ""), "amount" to 100000)
                                                )
                                                if (res["success"] == true) {
                                                    val d = (res["diamonds"] as? Number)?.toInt()
                                                        ?: ((res["data"] as? Map<*, *>)?.get("diamonds") as? Number)?.toInt()
                                                    val current = me
                                                    if (d != null && current != null) {
                                                        AuthStore.updateUser(current.copy(diamonds = d))
                                                    }
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        trRaw("100.000 diamantes adicionados com sucesso! 💎🚀"),
                                                        android.widget.Toast.LENGTH_SHORT,
                                                    ).show()
                                                } else {
                                                    android.widget.Toast.makeText(
                                                        context, trRaw("Erro ao recarregar diamantes de teste."),
                                                        android.widget.Toast.LENGTH_SHORT,
                                                    ).show()
                                                }
                                            } catch (_: Exception) {
                                                android.widget.Toast.makeText(
                                                    context, trRaw("Erro de rede ao adicionar diamantes."),
                                                    android.widget.Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        }
                                    } else {
                                        onOpenPurchase(pkg, currency)
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text(
                    trRaw("Transações seguras e criptografadas"),
                    color = Color(0xFF4B5563), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                GanhosTab(onConfigure = onOpenWithdrawConfig)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun WalletTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clickable(onClick = onClick).padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label, fontSize = 15.sp,
                color = if (selected) Color.White else Color(0xFF8A8894),
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.width(28.dp).height(2.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) Color(0xFF823FE6) else Color.Transparent),
            )
        }
    }
}

@Composable
private fun PackageCard(
    pkg: PurchasePackage,
    currency: String,
    sym: String,
    convertedPrice: Double,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(GlassBg)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🪙", fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                "%,d".format(pkg.diamonds),
                color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .background(
                    if (pkg.isFreeDev)
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(Color(0xFFDC2626), Color(0xFF9333EA), Color(0xFF4F46E5))
                        )
                    else
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(Color(0xFF2C1D17), Color(0xFF251510))
                        )
                )
                .border(1.dp, if (pkg.isFreeDev) Color(0x33FFFFFF) else Color(0x33D97706), RoundedCornerShape(8.dp))
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (pkg.isFreeDev) trRaw("GRÁTIS (DEV)")
                else "$sym ${String.format("%.2f", convertedPrice).replace('.', ',')}",
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}


// ══════════════════════════════════════════════════════════════════
// Histórico de compras (PurchaseHistoryScreen web)
// ══════════════════════════════════════════════════════════════════
private fun histStr(m: Map<String, Any?>, vararg keys: String): String {
    for (k in keys) when (val v = m[k]) {
        is String -> if (v.isNotBlank()) return v
        is Number -> return v.toString()
        else -> {}
    }
    return ""
}

private fun histNum(m: Map<String, Any?>, vararg keys: String): Double {
    for (k in keys) (m[k] as? Number)?.let { return it.toDouble() }
    return 0.0
}

private fun histTsMs(m: Map<String, Any?>): Long {
    fun parse(v: Any?): Long = when (v) {
        is Number -> v.toLong()
        is String -> {
            val s = v.trim()
            runCatching { java.time.Instant.parse(s).toEpochMilli() }.getOrElse {
                runCatching {
                    java.time.OffsetDateTime.parse(s).toInstant().toEpochMilli()
                }.getOrElse {
                    runCatching {
                        java.time.LocalDateTime.parse(s.replace(' ', 'T'))
                            .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    }.getOrDefault(0L)
                }
            }
        }
        is Map<*, *> -> parse(v["\$date"] ?: v["date"] ?: v["\$numberLong"])
        else -> 0L
    }
    return parse(m["timestamp"] ?: m["createdAt"] ?: m["updatedAt"])
}

private fun histDateBR(ms: Long): String {
    if (ms <= 0L) return ""
    val d = java.util.Date(ms)
    val cal = java.util.Calendar.getInstance().apply { time = d }
    val months = listOf(
        trRaw("Janeiro"), trRaw("Fevereiro"), trRaw("Março"), trRaw("Abril"), trRaw("Maio"), trRaw("Junho"),
        trRaw("Julho"), trRaw("Agosto"), trRaw("Setembro"), trRaw("Outubro"), trRaw("Novembro"), trRaw("Dezembro"),
    )
    val hh = String.format("%02d", cal.get(java.util.Calendar.HOUR_OF_DAY))
    val mm = String.format("%02d", cal.get(java.util.Calendar.MINUTE))
    return trRaw("${cal.get(java.util.Calendar.DAY_OF_MONTH)} de ${months[cal.get(java.util.Calendar.MONTH)]}, $hh:$mm")
}

@Composable
fun PurchaseHistoryScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf("all") }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    // ─── Estado do estorno (igual ao web) ───
    var estornoItem by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var reasons by remember { mutableStateOf<Map<String, String>?>(null) }
    var reasonCode by remember { mutableStateOf("") }
    var reasonDetail by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var resultMsg by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun openEstorno(item: Map<String, Any?>) {
        estornoItem = item
        reasonCode = ""
        reasonDetail = ""
        resultMsg = null
        errorMsg = null
        scope.launch {
            try {
                val res = ApiClient.api.estornoReasons()
                @Suppress("UNCHECKED_CAST")
                reasons = (res["reasons"] as? Map<String, Any?>)?.mapValues { it.value.toString() }
                    ?: emptyMap()
            } catch (e: Exception) {
                errorMsg = e.message ?: trRaw("Não foi possível carregar os motivos.")
            }
        }
    }

    fun submitEstorno() {
        val item = estornoItem ?: return
        if (reasonCode.isBlank()) { errorMsg = trRaw("Selecione um motivo."); return }
        submitting = true
        errorMsg = null
        resultMsg = null
        scope.launch {
            try {
                val orderId = histStr(item, "id", "_id", "orderId")
                ApiClient.api.estornoRequest(
                    mapOf(
                        "orderId" to orderId,
                        "reasonCode" to reasonCode,
                        "reasonDetail" to reasonDetail,
                    )
                )
                resultMsg = trRaw("Estorno solicitado. O valor correspondente ficou bloqueado na carteira da host por até 7 dias enquanto o banco confirma.")
                reasonCode = ""
                reasonDetail = ""
            } catch (e: Exception) {
                errorMsg = e.message ?: trRaw("Falha ao solicitar estorno.")
            } finally {
                submitting = false
            }
        }
    }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // Mesma regra do web: compras primeiro; se vazio, cai pro histórico de saques
                var list = ApiClient.api.getPurchaseHistory(me?.id ?: "")
                if (list.isEmpty()) {
                    try {
                        val res = ApiClient.api.getWithdrawalHistory(me?.id ?: "")
                        @Suppress("UNCHECKED_CAST")
                        list = (res["withdrawals"] as? List<Map<String, Any?>>) ?: emptyList()
                    } catch (_: Exception) {}
                }
                items = list.sortedByDescending { histTsMs(it) }
            } catch (_: Exception) {}
            loading = false
        }
    }

    val filtered = remember(items, filter) {
        if (filter == "all") items else items.filter { histStr(it, "status") == filter }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Histórico de Compras"), onBack)
        Row(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "all" to trRaw("Todos"),
                "Concluído" to trRaw("Concluído"),
                "Pendente" to trRaw("Pendente"),
                "Cancelado" to trRaw("Cancelado"),
            ).forEach { (code, label) ->
                CategoryChip(label, filter == code) { filter = code }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (filtered.isEmpty()) {
            EmptyState(Icons.Default.CheckCircle, trRaw("Nenhuma compra encontrada."))
        } else {
            LazyColumn(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                items(filtered) { p ->
                    val type = histStr(p, "type")
                    val desc = histStr(p, "description", "name", "packageName").ifBlank { trRaw("Compra") }
                    val status = histStr(p, "status")
                    val isFrame = type == "purchase_frame" || desc.lowercase().contains("quadro")
                    val isPurchase = type == "purchase_diamonds"
                    val amountBRL = histNum(p, "amountBRL", "amount", "price")
                    val amountCoins = histNum(p, "amountCoins", "coins", "diamonds").toLong()
                    val dateStr = histDateBR(histTsMs(p))
                    val canEstorno = isPurchase && status == "Concluído"

                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF111216))
                            .border(1.dp, Color(0xFF202128), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Thumbnail — diamond azul pra quadros, recibo pros demais
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0A0A0D)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (isFrame) "💎" else "🧾", fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                desc, color = TextPrimary, fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (dateStr.isNotBlank()) {
                                Text(dateStr, color = TextMuted, fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            // Badge de status — igual ao web
                            val (badgeText, badgeBg, badgeFg) = when (status) {
                                "Concluído", "Processando", "Aprovado", "success" ->
                                    Triple(trRaw("Sucesso"), Color(0xFF10B981).copy(alpha = 0.12f), Color(0xFF10B981))
                                "Pendente", "pending", "Processando" ->
                                    Triple(
                                        if (isPurchase) trRaw("Aguardando Pagamento") else trRaw("Pendente"),
                                        Color(0xFFFACC15), Color(0xFF111216),
                                    )
                                else -> Triple(trRaw("Cancelado"), Color(0xFF881337).copy(alpha = 0.4f), Color(0xFFFB7185))
                            }
                            Box(
                                Modifier.clip(RoundedCornerShape(999.dp))
                                    .background(badgeBg)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(badgeText, color = badgeFg, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            if (isFrame) {
                                Text(
                                    "%,d".format(amountCoins),
                                    color = Color(0xFF818CF8), fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(trRaw("Diamantes"), color = Color(0xFF818CF8).copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    trRaw("R$ ${String.format("%.2f", amountBRL).replace('.', ',')}"),
                                    color = Color(0xFFA1A1AA), fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            if (canEstorno) {
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    Modifier.clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFF241A38))
                                        .clickable { openEstorno(p) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        trRaw("Solicitar Estorno"), color = Color(0xFF7A3BE9),
                                        fontSize = 10.sp, fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ─── Modal de Estorno (igual ao web) ───
    estornoItem?.let { item ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { if (!submitting) estornoItem = null },
        ) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF141316))
                    .border(1.dp, Color(0xFF27262A), RoundedCornerShape(16.dp))
                    .padding(20.dp)
                    .outsideTapToDismissKeyboard(),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(trRaw("Solicitar Estorno"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(
                        "×", color = Color(0xFF8A8894), fontSize = 22.sp,
                        modifier = Modifier.clickable(enabled = !submitting) { estornoItem = null },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    trRaw("Ao solicitar, o valor correspondente fica bloqueado na carteira da host por até 7 dias enquanto o banco confirma com a plataforma. Só há devolução se a fraude for comprovada."),
                    color = Color(0xFFA1A1AA), fontSize = 12.sp, lineHeight = 16.sp,
                )
                Spacer(Modifier.height(12.dp))
                errorMsg?.takeIf { resultMsg == null }?.let {
                    Text(it, color = Color(0xFFFB7185), fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFB7185).copy(alpha = 0.1f))
                            .padding(10.dp))
                    Spacer(Modifier.height(8.dp))
                }
                resultMsg?.let {
                    Text(it, color = Color(0xFF10B981), fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.1f))
                            .padding(10.dp))
                    Spacer(Modifier.height(8.dp))
                }

                if (resultMsg == null) {
                    Text(trRaw("MOTIVO (CAUSA)"), color = Color(0xFF8A8894), fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(8.dp))
                    Column(
                        Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        reasons?.forEach { (code, label) ->
                            val sel = reasonCode == code
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) Color(0xFF7A3BE9).copy(alpha = 0.15f) else Color(0xFF18191D))
                                    .border(
                                        1.dp,
                                        if (sel) Color(0xFF7A3BE9).copy(alpha = 0.5f) else Color(0xFF27262A),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { reasonCode = code; errorMsg = null }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    label, color = if (sel) Color.White else Color(0xFFA1A1AA),
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    if (reasonCode == "other") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = reasonDetail,
                            onValueChange = { reasonDetail = it },
                            placeholder = { Text(trRaw("Descreva o motivo...")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF8A3FFC).copy(alpha = 0.5f),
                                unfocusedBorderColor = Color(0xFF27262A),
                            ),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (submitting || reasonCode.isBlank()) Color(0xFF7A3BE9).copy(alpha = 0.4f) else Color(0xFF7A3BE9))
                            .clickable(enabled = !submitting && reasonCode.isNotBlank()) { submitEstorno() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (submitting) trRaw("Enviando...") else trRaw("Confirmar Estorno"),
                            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black,
                        )
                    }
                } else {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF27262A))
                            .clickable { estornoItem = null }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(trRaw("Fechar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Confirmar compra (ConfirmPurchaseScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun ConfirmPurchaseScreen(
    pkg: PurchasePackage,
    onBack: () -> Unit,
    onSuccess: (PurchasePackage, String) -> Unit,
) {
    var method by remember { mutableStateOf("pix_card") }
    var processing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Confirmar compra"), onBack)
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Resumo
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(trRaw("Pacote"), color = TextMuted, fontSize = 11.sp)
                    Text(trRaw("${pkg.diamonds} diamantes"), color = Color(0xFFFBBF24),
                        fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(trRaw("Total"), color = TextMuted, fontSize = 11.sp)
                    Text(trRaw("R$ ${String.format("%.2f", pkg.price).replace('.', ',')}"),
                        color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }

            Text(trRaw("Como pagar"), color = TextSecondary, fontSize = 13.sp,
                fontWeight = FontWeight.Bold)
            PayMethodRow("⚡", trRaw("Pix + Cartão"), trRaw("Pagamento rápido e seguro"),
                method == "pix_card") { method = "pix_card" }
            PayMethodRow("⚡", trRaw("Pix"), trRaw("Aprovação instantânea"),
                method == "pix") { method = "pix" }
            PayMethodRow("💳", trRaw("Cartão"), trRaw("Crédito ou débito"),
                method == "card") { method = "card" }

            // Avisos
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0x14FFFFFF)).padding(14.dp),
            ) {
                Text(trRaw("🔒 Pagamento seguro"), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("Você será redirecionado ao checkout seguro para concluir o pagamento."),
                    color = TextSecondary, fontSize = 11.sp)
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0x22F59E0B)).padding(14.dp),
            ) {
                Text(trRaw("⚠️ Reembolso"), color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("Compras de diamantes são finais. Em caso de fraude, contate o suporte."),
                    color = Color(0xFFD6D3D1), fontSize = 11.sp)
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    processing = true
                    scope.launch {
                        try {
                            val res = when (method) {
                                "pix" -> ApiClient.api.checkoutPix(mapOf("packageId" to pkg.id))
                                "card" -> ApiClient.api.checkoutCard(mapOf("packageId" to pkg.id))
                                else -> ApiClient.api.checkoutPack(mapOf("packageId" to pkg.id))
                            }
                            onSuccess(pkg, method)
                        } catch (_: Exception) {
                            processing = false
                        }
                    }
                },
                enabled = !processing,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
            ) {
                Text(
                    if (processing) trRaw("Abrindo checkout...")
                    else trRaw("Pagar 💎 ${pkg.diamonds} por R$ ${String.format("%.2f", pkg.price).replace('.', ',')}"),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                )
            }
            Text(
                trRaw("Seguro e criptografado • Powered by PandaBlue"),
                color = TextFaint, fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PayMethodRow(icon: String, title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0x267A3BE9) else BgCard)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF241A38)),
            contentAlignment = Alignment.Center,
        ) { Text(icon, fontSize = 20.sp) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = TextMuted, fontSize = 12.sp)
        }
        Box(
            Modifier.size(20.dp).clip(CircleShape)
                .background(if (selected) AccentPurple else Color.Transparent)
                .let {
                    if (selected) it else it
                },
            contentAlignment = Alignment.Center,
        ) {
            // radio
        }
        RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(
            selectedColor = AccentPurple, unselectedColor = TextFaint))
    }
}

// ══════════════════════════════════════════════════════════════════
// Pagamento realizado (PaymentSuccessScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun PaymentSuccessScreen(
    pkg: PurchasePackage,
    method: String,
    onClose: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Pagamento"), onClose)
        Column(
            Modifier.weight(1f).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(96.dp).clip(CircleShape)
                    .background(Color(0x1A22C55E)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = OnlineGreen,
                    modifier = Modifier.size(56.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(trRaw("Pagamento realizado!"), color = TextPrimary, fontSize = 22.sp,
                fontWeight = FontWeight.Black)
            Text(trRaw("Seus diamantes já estão disponíveis"), color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(32.dp))

            // Recibo
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(BgCard).padding(20.dp),
            ) {
                Text(trRaw("TOTAL"), color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                Text(
                    trRaw("R$ ${String.format("%.2f", pkg.price).replace('.', ',')}"),
                    color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                ReceiptRow(trRaw("Beneficiário"), trRaw("LiveGo Inc."))
                ReceiptRow(trRaw("Método"), if (method == "card") trRaw("Cartão de crédito") else trRaw("Pix"))
                ReceiptRow(trRaw("Produto"), trRaw("${pkg.diamonds} diamantes"))
                ReceiptRow(trRaw("Data"), java.text.SimpleDateFormat(trRaw("dd/MM/yyyy HH:mm"), java.util.Locale("pt", "BR"))
                    .format(java.util.Date()))
            }
        }

        Column(Modifier.padding(20.dp)) {
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A56DB)),
            ) {
                Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(trRaw("Baixar comprovante"), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            ) { Text(trRaw("Voltar ao início"), fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ══════════════════════════════════════════════════════════════════
// Configurar saque (ConfigureWithdrawalMethodScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun ConfigureWithdrawalScreen(onBack: () -> Unit) {
    var method by remember { mutableStateOf("pix") }
    var pixKey by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var bankAgency by remember { mutableStateOf("") }
    var bankAccount by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Método de Saque"), onBack) {
            TextButton(onClick = {
                saving = true
                scope.launch {
                    try {
                        val details = if (method == "pix") mapOf("pixKey" to pixKey)
                        else mapOf("bankName" to bankName, "agency" to bankAgency, "account" to bankAccount)
                        ApiClient.api.updateUser(AuthStore.currentUser?.id ?: "", mapOf("withdrawalMethod" to mapOf("method" to method, "details" to details)))
                        msg = trRaw("Método salvo!")
                    } catch (_: Exception) {
                        msg = trRaw("Erro ao salvar")
                    }
                    saving = false
                }
            }, enabled = !saving) {
                Text(if (saving) "..." else trRaw("Salvar"), color = AccentPink, fontWeight = FontWeight.Bold)
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(trRaw("Escolha como receber seus ganhos"), color = TextSecondary, fontSize = 13.sp)

            PayMethodRow2(trRaw("⚡ Pix"), trRaw("Chave Pix (CPF, e-mail, telefone)"), method == "pix") { method = "pix" }
            PayMethodRow2(trRaw("🏦 Transferência"), trRaw("Conta bancária (Brasil/Peru)"), method == "bank") { method = "bank" }

            if (method == "pix") {
                OutlinedTextField(
                    value = pixKey, onValueChange = { pixKey = it },
                    label = { Text(trRaw("Chave Pix")) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors(),
                )
            } else {
                OutlinedTextField(value = bankName, onValueChange = { bankName = it },
                    label = { Text(trRaw("Banco")) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = bankAgency, onValueChange = { bankAgency = it },
                        label = { Text(trRaw("Agência")) }, singleLine = true,
                        modifier = Modifier.weight(1f), colors = fieldColors())
                    OutlinedTextField(value = bankAccount, onValueChange = { bankAccount = it },
                        label = { Text(trRaw("Conta")) }, singleLine = true,
                        modifier = Modifier.weight(1f), colors = fieldColors())
                }
            }
            OutlinedTextField(value = cpf, onValueChange = { cpf = it.filter(Char::isDigit) },
                label = { Text(trRaw("CPF")) }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = fieldColors())
            msg?.let { Text(it, color = AccentCyan, fontSize = 13.sp) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PayMethodRow2(title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0x267A3BE9) else BgCard)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = TextMuted, fontSize = 11.sp)
        }
        RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(
            selectedColor = AccentPurple, unselectedColor = TextFaint))
    }
}
