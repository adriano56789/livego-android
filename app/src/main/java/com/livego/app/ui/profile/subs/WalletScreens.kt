package com.livego.app.ui.profile.subs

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
    initialTab: String = "Diamante",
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
    fun symbol(): String = when (currency) { "EUR" -> "€"; "USD" -> "US$"; else -> "R$" }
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
                WalletTab("Diamante", tab == 0) { tab = 0 }
                Spacer(Modifier.width(28.dp))
                WalletTab("Ganhos", tab == 1) { tab = 1 }
            }
            IconButton(onClick = onOpenHistory) {
                Text("☰", color = Color.White, fontSize = 18.sp)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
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
                    Text("MEUS DIAMANTES", color = Color(0xFF8E9196), fontSize = 11.sp,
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
                            Text("diamantes", color = Color(0xFF6B7280), fontSize = 12.sp,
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
                                                    if (d != null && me != null) {
                                                        AuthStore.updateUser(me!!.copy(diamonds = d))
                                                    }
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "100.000 diamantes adicionados com sucesso! 💎🚀",
                                                        android.widget.Toast.LENGTH_SHORT,
                                                    ).show()
                                                } else {
                                                    android.widget.Toast.makeText(
                                                        context, "Erro ao recarregar diamantes de teste.",
                                                        android.widget.Toast.LENGTH_SHORT,
                                                    ).show()
                                                }
                                            } catch (_: Exception) {
                                                android.widget.Toast.makeText(
                                                    context, "Erro de rede ao adicionar diamantes.",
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
                    "Transações seguras e criptografadas",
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
                if (pkg.isFreeDev) "GRÁTIS (DEV)"
                else "$sym ${String.format("%.2f", convertedPrice).replace('.', ',')}",
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Aba Ganhos — saldo, saque, histórico (GanhosTab web)
// ══════════════════════════════════════════════════════════════════
private data class GanhosCurrency(
    val code: String,   // BRL | USD | EUR
    val label: String,  // "Pix (BRL)" etc — título do card de cálculo
    val short: String,  // "Pix" | "USD" | "EUR"
    val symbol: String, // R$ | US$ | €
    val payMethod: String, // BRL | Dólar | Euro
)

private val GANHOS_CURRENCIES = listOf(
    GanhosCurrency("BRL", "Pix (BRL)", "Pix", "R$", "BRL"),
    GanhosCurrency("USD", "Dólar (USD)", "USD", "US$", "Dólar"),
    GanhosCurrency("EUR", "Euro (EUR)", "EUR", "€", "Euro"),
)

@Composable
fun GanhosTab(onConfigure: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val me by AuthStore.user.collectAsState()
    var earnings by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var withdrawAmount by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var connectStatus by remember { mutableStateOf<Map<String, Any?>?>(null) }
    // Moeda inicial por país — igual ao web
    val countryCode = (me?.country ?: "").trim().lowercase()
    var selectedCurrency by remember {
        mutableStateOf(
            when {
                countryCode == "pt" || countryCode == "ph" -> "EUR"
                countryCode == "us" || countryCode == "ec" -> "USD"
                else -> "BRL"
            }
        )
    }
    var isWithdrawing by remember { mutableStateOf(false) }
    var isLoadingConnect by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun num(v: Any?): Double = (v as? Number)?.toDouble() ?: 0.0
    fun str(v: Any?): String = v?.toString() ?: ""

    val availableDiamonds = num(earnings?.get("available_diamonds"))
    val lockedDiamonds = num(earnings?.get("locked_diamonds"))
    val debt = num(earnings?.get("debt"))
    @Suppress("UNCHECKED_CAST")
    val withdrawalMethod = (earnings?.get("withdrawal_method") as? Map<*, *>)
        ?: me?.withdrawalMethod

    // Método de saque ativo — Equador/Filipinas paga só em USD via banco (igual web)
    val wmMethod = (withdrawalMethod?.get("method") ?: "").toString()
    val isBankTransfer = wmMethod == "bank_ec" || wmMethod == "bank_ph"
    val bankCountryLabel = if (wmMethod == "bank_ph") "Filipinas" else "Equador"
    val visibleCurrencies = if (isBankTransfer)
        GANHOS_CURRENCIES.filter { it.code == "USD" } else GANHOS_CURRENCIES
    val activeCurrency = visibleCurrencies.firstOrNull { it.code == selectedCurrency }
        ?: GANHOS_CURRENCIES[0]

    // Força USD quando o método é transferência bancária
    LaunchedEffect(isBankTransfer) {
        if (isBankTransfer && selectedCurrency != "USD") {
            selectedCurrency = "USD"; quote = null
        }
    }

    // ── Carga inicial: ganhos + status PandaBlue ─────────────────
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getEarnings(me?.id ?: "")
                @Suppress("UNCHECKED_CAST")
                earnings = res["data"] as? Map<String, Any?> ?: res
                // Auto-preenche com o total disponível (igual web)
                val avail = num(earnings?.get("available_diamonds"))
                if (avail > 0) withdrawAmount = avail.toInt().toString()
            } catch (_: Exception) {}
            isLoading = false
        }
        isLoadingConnect = true
        try {
            val st = ApiClient.api.pandaConnectStatus()
            connectStatus = st
        } catch (_: Exception) {}
        isLoadingConnect = false
    }

    // ── Cotação em tempo real (debounce 500ms — igual web) ────────
    LaunchedEffect(withdrawAmount, selectedCurrency) {
        val amount = withdrawAmount.toIntOrNull() ?: 0
        if (amount <= 0) { quote = null; return@LaunchedEffect }
        kotlinx.coroutines.delay(500)
        try {
            quote = ApiClient.api.pandaQuote(amount, selectedCurrency)
        } catch (_: Exception) {}
    }

    fun fmtMoney(v: Double, sym: String) = "$sym ${String.format("%.2f", v).replace('.', ',')}"

    val displayAmount = withdrawAmount.toIntOrNull() ?: 0
    val qDiamonds = num(quote?.get("diamonds")).toInt()
    val hasQuote = qDiamonds == displayAmount && quote?.get("local_net") is Number
    val needsConnect = selectedCurrency != "BRL"
    val connectReady = connectStatus?.get("connected") == true &&
        connectStatus?.get("payouts_enabled") == true
    val hasSubmerchant = connectStatus?.get("submerchant") != null
    // Igual web: Pix salvo no perfil também conta; transferência bancária dispensa PandaBlue
    val wmDetails = withdrawalMethod?.get("details") as? Map<*, *>
    val hasPixKey = connectStatus?.get("hasPixKey") == true ||
        wmDetails?.get("pixKey") != null || isBankTransfer

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF8A3FFC), modifier = Modifier.size(32.dp))
        }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        // ══ GanhosDisplay — card "Saldo disponível" ═══════════════
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF141316)).padding(20.dp),
        ) {
            Text(
                "Disponível para saque", color = Color(0xFF8A8894),
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(50.dp).clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A0A0D))
                        .border(1.dp, Color(0x59D97706), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text("🪙", fontSize = 28.sp) }
                Spacer(Modifier.width(12.dp))
                Text(
                    "%,d".format(availableDiamonds.toInt()),
                    color = Color.White, fontSize = 46.sp,
                    fontWeight = FontWeight.Black, lineHeight = 44.sp,
                )
            }
            Text(
                "GANHOS", color = Color(0xFF3B3A40), fontSize = 11.sp,
                fontWeight = FontWeight.Black, letterSpacing = 2.sp,
                modifier = Modifier.align(Alignment.End).padding(end = 8.dp, top = 4.dp),
            )
        }

        // ══ Valor por moeda ════════════════════════════════════════
        if (availableDiamonds > 0 || num(earnings?.get("brl_value")) > 0 ||
            num(earnings?.get("usd_value")) > 0 || num(earnings?.get("eur_value")) > 0) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF141316)).padding(16.dp),
            ) {
                Text(
                    "VALOR EM CADA MOEDA", color = Color(0xFF5C5966), fontSize = 10.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                )
                GanhosValueRow("🇧🇷 Real (BRL)", fmtMoney(num(earnings?.get("brl_value")), "R$"))
                GanhosValueRow("🇪🇨 Dólar (USD)", fmtMoney(num(earnings?.get("usd_value")), "US$"))
                GanhosValueRow("🇵🇭 Euro (EUR)", fmtMoney(num(earnings?.get("eur_value")), "€"))
                earnings?.get("conversion_rate")?.let {
                    Text(
                        "Taxa: ${str(it)} · ${str(earnings?.get("rate_source"))}",
                        color = Color(0xFF5C5966), fontSize = 10.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                    )
                }
            }
        }

        // ══ Diamantes retidos / dívida ═════════════════════════════
        if (lockedDiamonds > 0) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF241A38))
                    .border(1.dp, Color(0x4D7A3BE9), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    "🔒 ${"%,d".format(lockedDiamonds.toInt())} diamantes sob análise",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    "Parte dos seus ganhos está retida preventivamente (estorno/anti-fraude) por até 7 dias. Sem chargeback comprovado, o valor é liberado automaticamente.",
                    color = Color(0xFFA1A1AA), fontSize = 11.sp,
                )
            }
        }
        if (debt > 0) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0x4030192B))
                    .border(1.dp, Color(0x40F43F5E), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    "⚠️ Débito de chargeback: ${"%,d".format(debt.toInt())} diamantes",
                    color = Color(0xFFFDA4AF), fontSize = 12.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    "Existe um estorno por fraude em aberto. O valor será descontado dos seus futuros ganhos até quitar.",
                    color = Color(0xFFA1A1AA), fontSize = 11.sp,
                )
            }
        }

        // ══ Seletor de moeda do saque ══════════════════════════════
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "MOEDA DO SAQUE", color = Color(0xFF8A8894), fontSize = 11.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleCurrencies.forEach { c ->
                    val active = selectedCurrency == c.code
                    Column(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color(0xFF241A38) else Color(0xFF131215))
                            .border(
                                1.dp,
                                if (active) Color(0x807A3BE9) else Color(0xFF27262A),
                                RoundedCornerShape(14.dp),
                            )
                            .clickable { if (!active) { selectedCurrency = c.code; quote = null } }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            c.short, fontSize = 12.sp, fontWeight = FontWeight.Black,
                            color = if (active) Color(0xFF8A3FFC) else Color(0xFF8A8894),
                        )
                        Text(
                            c.payMethod, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                            color = Color(0xFF5C5966),
                        )
                    }
                }
            }
            Text(
                "Escolha a moeda do saque. O valor será convertido automaticamente e pago via PandaBlue (Pix no Brasil, conta bancária no Equador).",
                color = Color(0xFF5C5966), fontSize = 10.sp,
            )
        }

        // ══ Valor do saque ═════════════════════════════════════════
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "VALOR DO SAQUE", color = Color(0xFF8A8894), fontSize = 11.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = withdrawAmount,
                    onValueChange = { withdrawAmount = it.filter(Char::isDigit) },
                    placeholder = { Text("Digite a quantidade de diamantes", color = Color(0xFF4B5563), fontSize = 16.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0x807A3BE9),
                        unfocusedBorderColor = Color(0xFF27262A),
                        focusedContainerColor = Color(0xFF131215),
                        unfocusedContainerColor = Color(0xFF131215),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = {
                        if (availableDiamonds > 0)
                            withdrawAmount = availableDiamonds.toInt().toString()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF241A38)),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    Text(
                        "TOTAL", color = Color(0xFF7A3BE9), fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                    )
                }
            }
            Text(
                "💰 O saque limpa TODO o seu saldo de diamantes de uma vez — nada fica sobrando.",
                color = Color(0xFF5C5966), fontSize = 10.sp,
            )
        }

        // ══ Cálculo do saque (quote PandaBlue) ═════════════════════
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF141316))
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Text(
                activeCurrency.label,
                color = Color(0xFF8A3FFC), fontSize = 12.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp),
            )
            if (!hasQuote) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF8A3FFC), modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        "Calculando...", color = Color(0xFF5C5966),
                        fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp),
                    )
                }
            } else {
                val sym = activeCurrency.symbol
                val localGross = num(quote?.get("local_gross")).let { if (it == 0.0) num(quote?.get("gross_brl")) else it }
                val localPlat = num(quote?.get("local_platform_fee")).let { if (it == 0.0) num(quote?.get("platform_fee_brl")) else it }
                val localProv = num(quote?.get("local_provider_fee"))
                    .let { if (it == 0.0) num(quote?.get("local_stripe_fee")) else it }
                    .let { if (it == 0.0) num(quote?.get("provider_fee_brl")) else it }
                    .let { if (it == 0.0) num(quote?.get("stripe_fee_brl")) else it }
                val localNet = num(quote?.get("local_net")).let { if (it == 0.0) num(quote?.get("net_brl")) else it }
                QuoteRow("Valor Bruto (${activeCurrency.short})", fmtMoney(localGross, sym))
                Spacer(Modifier.height(16.dp))
                QuoteRow("Taxa da Plataforma (20%)", "- ${fmtMoney(localPlat, sym)}", Color(0xFFD97745))
                Spacer(Modifier.height(16.dp))
                QuoteRow("Taxa do provedor (paga por você)", "- ${fmtMoney(localProv, sym)}", Color(0xFFD97745))
                quote?.get("note")?.let {
                    Text(
                        str(it), color = Color(0xFF5C5966), fontSize = 10.sp,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Você Recebe (${activeCurrency.short})", color = Color.White,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        fmtMoney(localNet, sym), color = Color(0xFF10B981),
                        fontSize = 20.sp, fontWeight = FontWeight.Black,
                    )
                }
            }
        }

        // ══ Método de saque ════════════════════════════════════════
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "MÉTODO DE SAQUE", color = Color(0xFF8A8894), fontSize = 11.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp),
            )
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141316))
                    .clickable(onClick = onConfigure)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    maskedWithdrawalLabel(withdrawalMethod),
                    color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                    tint = Color(0xFF4B4A52),
                )
            }
            Text(
                "Recebimento via PandaBlue: saques pagos na chave Pix (Brasil) ou na conta bancária do Equador (USD), conforme o método configurado.",
                color = Color(0xFF5C5966), fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        // ══ Status PandaBlue (recebimento) ═════════════════════════
        when {
            !connectReady -> {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF241A38))
                        .border(1.dp, Color(0x667A3BE9), RoundedCornerShape(14.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        if (hasSubmerchant) "Conta PandaBlue em análise"
                        else "Receba seus saques na sua conta PandaBlue",
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
                    )
                    Text(
                        if (hasSubmerchant)
                            "Sua conta PandaBlue foi criada e está em análise. Assim que for ativada, os saques serão pagos automaticamente na conta que você cadastrou lá — sem precisar informar dados bancários aqui."
                        else if (hasPixKey)
                            "Você já tem chave Pix salva. Recomendado: crie sua conta PandaBlue — os saques passam a ser pagos direto na conta bancária que você cadastrar lá, com a comissão de 20% repassada automaticamente à plataforma."
                        else
                            "Crie sua conta PandaBlue pelo botão abaixo — é lá que você cadastra seus dados de recebimento uma única vez. Depois, todo saque é pago automaticamente na sua conta, sem aprovação manual. O app continua mostrando apenas o saldo em diamantes.",
                        color = Color(0xFFA1A1AA), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Button(
                        onClick = {
                            isLoadingConnect = true
                            scope.launch {
                                try {
                                    // Mesmo payload do web: document (só dígitos), email, country
                                    val doc = ((me?.cadastral?.get("document")
                                        ?: me?.cadastral?.get("cpf") ?: "") as? String)
                                        ?.replace(Regex("\\D"), "") ?: ""
                                    val res = ApiClient.api.pandaOnboarding(
                                        mapOf(
                                            "document" to doc,
                                            "email" to (me?.email ?: ""),
                                            "country" to (me?.country ?: "br"),
                                        )
                                    )
                                    val url = res["url"] as? String
                                    if (res["alreadyConnected"] == true) {
                                        msg = "Sua conta PandaBlue já está ativa!"
                                        try {
                                            connectStatus = ApiClient.api.pandaConnectStatus()
                                        } catch (_: Exception) {}
                                    } else if (!url.isNullOrBlank()) {
                                        context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(url),
                                            )
                                        )
                                        msg = "Complete o cadastro na PandaBlue em nova aba. Assim que for aprovado, seus saques serão pagos na sua conta."
                                    } else {
                                        msg = (res["details"] as? String) ?: (res["error"] as? String)
                                            ?: "Onboarding PandaBlue indisponível no momento."
                                    }
                                } catch (_: Exception) {
                                    msg = "Não foi possível abrir o cadastro PandaBlue."
                                }
                                isLoadingConnect = false
                            }
                        },
                        enabled = !isLoadingConnect,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A3FFC)),
                    ) {
                        Text(
                            "🏦 " + (if (hasSubmerchant) "Reabrir cadastro PandaBlue" else "Cadastrar conta PandaBlue"),
                            color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black,
                        )
                    }
                    if (!hasSubmerchant) {
                        TextButton(
                            onClick = onConfigure,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("ou use apenas chave Pix (sem conta PandaBlue)", color = Color(0xFF8A8894), fontSize = 12.sp)
                        }
                    }
                    if (connectStatus?.get("connected") == true &&
                        connectStatus?.get("payouts_enabled") != true && !hasSubmerchant) {
                        Text(
                            "Finalize o cadastro na PandaBlue para liberar os saques.",
                            color = Color(0xFFD97745), fontSize = 11.sp,
                        )
                    }
                }
            }
            connectReady -> {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(Color(0x20341962))
                        .border(1.dp, Color(0x4034D399), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("✅", fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            if (hasSubmerchant) "Conta PandaBlue ativa — saques automáticos"
                            else "Recebimento liberado — saques automáticos",
                            color = Color(0xFF6EE7B7), fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            if (hasSubmerchant)
                                "Quando você confirmar o saque, a PandaBlue paga direto na conta bancária que você cadastrou lá. A comissão da plataforma (20%) é repassada separadamente."
                            else
                                "Quando você confirmar o saque, o valor é pago via PandaBlue direto na sua chave Pix (BRL, ou USD/EUR convertido). A comissão da plataforma (20%) fica retida separadamente na conta do LiveGo.",
                            color = Color(0xFFA1A1AA), fontSize = 11.sp,
                        )
                    }
                }
            }
            isLoadingConnect -> {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF141316)).padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF5C5966), modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        " Consultando recebimento...", color = Color(0xFF5C5966),
                        fontSize = 11.sp,
                    )
                }
            }
        }

        msg?.let {
            Text(it, color = AccentCyan, fontSize = 13.sp)
        }

        // ══ Botão confirmar saque ══════════════════════════════════
        val withdrawDisabled = isWithdrawing || displayAmount <= 0 ||
            displayAmount > availableDiamonds.toInt() || (needsConnect && !connectReady)
        Button(
            onClick = {
                if (displayAmount <= 0 || displayAmount > availableDiamonds.toInt()) {
                    msg = "Valor de saque inválido."; return@Button
                }
                if (needsConnect && !connectReady) {
                    msg = if (isBankTransfer)
                        "Configure sua conta bancária de $bankCountryLabel para sacar em ${activeCurrency.short}."
                    else
                        "Cadastre sua chave Pix e CPF para sacar em ${activeCurrency.short}."
                    return@Button
                }
                if (!needsConnect && !connectReady && withdrawalMethod == null) {
                    msg = if (isBankTransfer)
                        "Configure sua conta bancária de $bankCountryLabel primeiro."
                    else
                        "Cadastre sua chave Pix e CPF nos dados cadastrais primeiro."
                    onConfigure()
                    return@Button
                }
                isWithdrawing = true
                scope.launch {
                    try {
                        // POST /api/pandablue/withdraw — zera o saldo total disponível
                        // (web envia calculation?.diamonds || totalAvailable)
                        val total = availableDiamonds.toInt()
                        val res = ApiClient.api.requestWithdrawal(
                            mapOf(
                                "userId" to (me?.id ?: ""),
                                "amount" to (if (qDiamonds > 0) qDiamonds else total),
                                "currency" to selectedCurrency,
                            )
                        )
                        if (res["success"] == true) {
                            val net = num((res["quote"] as? Map<*, *>)?.get("local_net"))
                            msg = "Saque de ${fmtMoney(net, activeCurrency.symbol)} confirmado! Saldo zerado." +
                                (res["statusNote"]?.let { " $it" }
                                    ?: if (isBankTransfer)
                                        " O valor será pago na sua conta bancária de $bankCountryLabel."
                                    else " O valor será pago direto na sua chave Pix.") +
                                " ID: ${res["withdrawalId"] ?: ""}"
                            withdrawAmount = ""
                            quote = null
                            // Recarrega saldo
                            try {
                                val e = ApiClient.api.getEarnings(me?.id ?: "")
                                @Suppress("UNCHECKED_CAST")
                                earnings = e["data"] as? Map<String, Any?> ?: e
                            } catch (_: Exception) {}
                        } else {
                            msg = (res["error"] as? String) ?: "Falha na solicitação de saque."
                        }
                    } catch (_: Exception) {
                        msg = "Falha na solicitação de saque."
                    }
                    isWithdrawing = false
                }
            },
            enabled = !withdrawDisabled,
            modifier = Modifier.fillMaxWidth().height(54.dp)
                .padding(top = 8.dp, bottom = 32.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A3BE9)),
        ) {
            Text(
                if (isWithdrawing) "Processando..."
                else "Confirmar Saque (${activeCurrency.short})",
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
private fun GanhosValueRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFF8A8894), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun QuoteRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFF8A8894), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

/** Rótulo mascarado do método de saque — igual ao web (Pix: ***@dominio / Banco ****1234). */
private fun maskedWithdrawalLabel(wm: Map<*, *>?): String {
    if (wm == null) return "Configurar Método"
    val method = (wm["method"] ?: "").toString()
    val details = wm["details"] as? Map<*, *>
    var masked = "***"
    if ((method == "bank_ec" || method == "bank_ph") && details?.get("bankAccount") != null) {
        val acc = details["bankAccount"].toString()
        masked = if (acc.length > 4)
            acc.take(2) + "*".repeat(minOf(acc.length - 4, 8)) + acc.takeLast(2)
        else "***"
    } else if (method == "pix" && details?.get("pixKey") != null) {
        val pix = details["pixKey"].toString()
        masked = when {
            pix.contains("@") -> {
                val domain = pix.substringAfter('@')
                "*********@$domain"
            }
            pix.length > 4 -> pix.take(2) + "*".repeat(pix.length - 4) + pix.takeLast(2)
            else -> "***"
        }
    }
    return when (method) {
        "bank_ec" -> "Banco EC: $masked"
        "bank_ph" -> "Banco PH: $masked"
        else -> "Pix: $masked"
    }
}

@Composable
private fun Brush_gold() = androidx.compose.ui.graphics.Brush.linearGradient(
    listOf(AccentGold, Color(0xFFB8860B)),
)

// ══════════════════════════════════════════════════════════════════
// Histórico de compras (PurchaseHistoryScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun PurchaseHistoryScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf("all") }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getPurchaseHistory(me?.id ?: "")
                @Suppress("UNCHECKED_CAST")
                items = (res["purchases"] as? List<Map<String, Any?>>)
                    ?: (res["data"] as? List<Map<String, Any?>>)
                    ?: (res["transactions"] as? List<Map<String, Any?>>)
                    ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Histórico de Compras", onBack)
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "Todos", "diamonds" to "Diamantes", "vip" to "VIP").forEach { (code, label) ->
                CategoryChip(label, filter == code) { filter = code }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) {
            EmptyState(Icons.Default.CheckCircle, "Nenhuma compra encontrada.")
        } else {
            LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                items(items) { p ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(BgCard).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                (p["description"] ?: p["name"] ?: p["packageName"] ?: "Compra") as String,
                                color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                (p["date"] ?: p["createdAt"] ?: p["timestamp"] ?: "") as String,
                                color = TextMuted, fontSize = 11.sp,
                            )
                        }
                        Text(
                            "R$ ${((p["price"] ?: p["amount"] ?: 0) as? Number)?.let { String.format("%.2f", it.toDouble()) } ?: "0,00"}",
                            color = AccentGold, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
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
        TopBar("Confirmar compra", onBack)
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Resumo
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Pacote", color = TextMuted, fontSize = 11.sp)
                    Text("${pkg.diamonds} diamantes", color = Color(0xFFFBBF24),
                        fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total", color = TextMuted, fontSize = 11.sp)
                    Text("R$ ${String.format("%.2f", pkg.price).replace('.', ',')}",
                        color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }

            Text("Como pagar", color = TextSecondary, fontSize = 13.sp,
                fontWeight = FontWeight.Bold)
            PayMethodRow("⚡", "Pix + Cartão", "Pagamento rápido e seguro",
                method == "pix_card") { method = "pix_card" }
            PayMethodRow("⚡", "Pix", "Aprovação instantânea",
                method == "pix") { method = "pix" }
            PayMethodRow("💳", "Cartão", "Crédito ou débito",
                method == "card") { method = "card" }

            // Avisos
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0x14FFFFFF)).padding(14.dp),
            ) {
                Text("🔒 Pagamento seguro", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Você será redirecionado ao checkout seguro para concluir o pagamento.",
                    color = TextSecondary, fontSize = 11.sp)
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0x22F59E0B)).padding(14.dp),
            ) {
                Text("⚠️ Reembolso", color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Compras de diamantes são finais. Em caso de fraude, contate o suporte.",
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
                    if (processing) "Abrindo checkout..."
                    else "Pagar 💎 ${pkg.diamonds} por R$ ${String.format("%.2f", pkg.price).replace('.', ',')}",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                )
            }
            Text(
                "Seguro e criptografado • Powered by PandaBlue",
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
        TopBar("Pagamento", onClose)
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
            Text("Pagamento realizado!", color = TextPrimary, fontSize = 22.sp,
                fontWeight = FontWeight.Black)
            Text("Seus diamantes já estão disponíveis", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(32.dp))

            // Recibo
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(BgCard).padding(20.dp),
            ) {
                Text("TOTAL", color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                Text(
                    "R$ ${String.format("%.2f", pkg.price).replace('.', ',')}",
                    color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                ReceiptRow("Beneficiário", "LiveGo Inc.")
                ReceiptRow("Método", if (method == "card") "Cartão de crédito" else "Pix")
                ReceiptRow("Produto", "${pkg.diamonds} diamantes")
                ReceiptRow("Data", java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale("pt", "BR"))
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
                Text("Baixar comprovante", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            ) { Text("Voltar ao início", fontWeight = FontWeight.Bold) }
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
        TopBar("Método de Saque", onBack) {
            TextButton(onClick = {
                saving = true
                scope.launch {
                    try {
                        val details = if (method == "pix") mapOf("pixKey" to pixKey)
                        else mapOf("bankName" to bankName, "agency" to bankAgency, "account" to bankAccount)
                        ApiClient.api.updateMe(mapOf("withdrawalMethod" to mapOf("method" to method, "details" to details)))
                        msg = "Método salvo!"
                    } catch (_: Exception) {
                        msg = "Erro ao salvar"
                    }
                    saving = false
                }
            }, enabled = !saving) {
                Text(if (saving) "..." else "Salvar", color = AccentPink, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Escolha como receber seus ganhos", color = TextSecondary, fontSize = 13.sp)

            PayMethodRow2("⚡ Pix", "Chave Pix (CPF, e-mail, telefone)", method == "pix") { method = "pix" }
            PayMethodRow2("🏦 Transferência", "Conta bancária (Brasil/Peru)", method == "bank") { method = "bank" }

            if (method == "pix") {
                OutlinedTextField(
                    value = pixKey, onValueChange = { pixKey = it },
                    label = { Text("Chave Pix") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors(),
                )
            } else {
                OutlinedTextField(value = bankName, onValueChange = { bankName = it },
                    label = { Text("Banco") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = bankAgency, onValueChange = { bankAgency = it },
                        label = { Text("Agência") }, singleLine = true,
                        modifier = Modifier.weight(1f), colors = fieldColors())
                    OutlinedTextField(value = bankAccount, onValueChange = { bankAccount = it },
                        label = { Text("Conta") }, singleLine = true,
                        modifier = Modifier.weight(1f), colors = fieldColors())
                }
            }
            OutlinedTextField(value = cpf, onValueChange = { cpf = it.filter(Char::isDigit) },
                label = { Text("CPF") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = fieldColors())
            msg?.let { Text(it, color = AccentCyan, fontSize = 13.sp) }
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
