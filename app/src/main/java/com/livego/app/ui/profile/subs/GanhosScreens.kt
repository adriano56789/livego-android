package com.livego.app.ui.profile.subs

import com.livego.app.ui.screens.i18n.trRaw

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
// Tela de Ganhos — espelho do GanhosTab web (arquivo próprio)
// ══════════════════════════════════════════════════════════════════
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

private val GANHOS_CURRENCIES get() = listOf(
    GanhosCurrency("BRL", trRaw("Pix (BRL)"), trRaw("Pix"), trRaw("R$"), "BRL"),
    GanhosCurrency("USD", trRaw("Dólar (USD)"), "USD", "US$", trRaw("Dólar")),
    GanhosCurrency("EUR", trRaw("Euro (EUR)"), "EUR", "€", trRaw("Euro")),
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
    val bankCountryLabel = if (wmMethod == "bank_ph") trRaw("Filipinas") else trRaw("Equador")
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
        Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF8A3FFC), modifier = Modifier.size(32.dp))
        }
        return
    }

    Column(
        Modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        // ══ Saldo + valores por moeda + retenções ══════════════════
        GanhosBalanceSection(earnings, availableDiamonds, lockedDiamonds, debt)

        // ══ Seletor de moeda do saque ══════════════════════════════
        GanhosCurrencySection(visibleCurrencies, selectedCurrency) {
            selectedCurrency = it; quote = null
        }

        // ══ Valor do saque ═════════════════════════════════════════
        GanhosAmountSection(
            withdrawAmount = withdrawAmount,
            onAmountChange = { withdrawAmount = it.filter(Char::isDigit) },
            onMax = { if (availableDiamonds > 0) withdrawAmount = availableDiamonds.toInt().toString() },
        )

        // ══ Cálculo do saque (quote PandaBlue) ═════════════════════
        GanhosQuoteSection(
            label = activeCurrency.label,
            short = activeCurrency.short,
            symbol = activeCurrency.symbol,
            hasQuote = hasQuote,
            quote = quote,
        )

        // ══ Método de saque ════════════════════════════════════════
        GanhosMethodSection(withdrawalMethod, onConfigure)

        // ══ Status PandaBlue (recebimento) ═════════════════════════
        GanhosPandaSection(
            connectStatus = connectStatus,
            connectReady = connectReady,
            hasSubmerchant = hasSubmerchant,
            hasPixKey = hasPixKey,
            isLoadingConnect = isLoadingConnect,
            onConfigure = onConfigure,
            onOnboard = {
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
                            msg = trRaw("Sua conta PandaBlue já está ativa!")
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
                            msg = trRaw("Complete o cadastro na PandaBlue em nova aba. Assim que for aprovado, seus saques serão pagos na sua conta.")
                        } else {
                            msg = (res["details"] as? String) ?: (res["error"] as? String)
                                ?: trRaw("Onboarding PandaBlue indisponível no momento.")
                        }
                    } catch (_: Exception) {
                        msg = trRaw("Não foi possível abrir o cadastro PandaBlue.")
                    }
                    isLoadingConnect = false
                }
            },
        )

        msg?.let {
            Text(it, color = AccentCyan, fontSize = 13.sp)
        }

        // ══ Botão confirmar saque ══════════════════════════════════
        val withdrawDisabled = isWithdrawing || displayAmount <= 0 ||
            displayAmount > availableDiamonds.toInt() || (needsConnect && !connectReady)
        Button(
            onClick = {
                if (displayAmount <= 0 || displayAmount > availableDiamonds.toInt()) {
                    msg = trRaw("Valor de saque inválido."); return@Button
                }
                if (needsConnect && !connectReady) {
                    msg = if (isBankTransfer)
                        trRaw("Configure sua conta bancária de $bankCountryLabel para sacar em ${activeCurrency.short}.")
                    else
                        trRaw("Cadastre sua chave Pix e CPF para sacar em ${activeCurrency.short}.")
                    return@Button
                }
                if (!needsConnect && !connectReady && withdrawalMethod == null) {
                    msg = if (isBankTransfer)
                        trRaw("Configure sua conta bancária de $bankCountryLabel primeiro.")
                    else
                        trRaw("Cadastre sua chave Pix e CPF nos dados cadastrais primeiro.")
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
                            msg = trRaw("Saque de ${fmtMoney(net, activeCurrency.symbol)} confirmado! Saldo zerado.") +
                                (res["statusNote"]?.let { " $it" }
                                    ?: if (isBankTransfer)
                                        trRaw(" O valor será pago na sua conta bancária de $bankCountryLabel.")
                                    else trRaw(" O valor será pago direto na sua chave Pix.")) +
                                trRaw(" ID: ${res["withdrawalId"] ?: ""}")
                            withdrawAmount = ""
                            quote = null
                            // Recarrega saldo
                            try {
                                val e = ApiClient.api.getEarnings(me?.id ?: "")
                                @Suppress("UNCHECKED_CAST")
                                earnings = e["data"] as? Map<String, Any?> ?: e
                            } catch (_: Exception) {}
                        } else {
                            msg = (res["error"] as? String) ?: trRaw("Falha na solicitação de saque.")
                        }
                    } catch (_: Exception) {
                        msg = trRaw("Falha na solicitação de saque.")
                    }
                    isWithdrawing = false
                }
            },
            enabled = !withdrawDisabled,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A3BE9)),
        ) {
            Text(
                if (isWithdrawing) trRaw("Processando...")
                else trRaw("Confirmar Saque (${activeCurrency.short})"),
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black,
            )
        }
        Spacer(Modifier.height(96.dp))
    }
}

private fun gNum(v: Any?): Double = (v as? Number)?.toDouble() ?: 0.0
private fun gStr(v: Any?): String = v?.toString() ?: ""
private fun gFmt(v: Double, sym: String) = "$sym ${String.format("%.2f", v).replace('.', ',')}"

@Composable
private fun GanhosBalanceSection(
    earnings: Map<String, Any?>?,
    availableDiamonds: Double,
    lockedDiamonds: Double,
    debt: Double,
) {
    // ══ GanhosDisplay — card "Saldo disponível" ═══════════════
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF141316)).padding(20.dp),
    ) {
        Text(
            trRaw("Disponível para saque"), color = Color(0xFF8A8894),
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
            trRaw("GANHOS"), color = Color(0xFF3B3A40), fontSize = 11.sp,
            fontWeight = FontWeight.Black, letterSpacing = 2.sp,
            modifier = Modifier.align(Alignment.End).padding(end = 8.dp, top = 4.dp),
        )
    }

    // ══ Valor por moeda ════════════════════════════════════════
    if (availableDiamonds > 0 || gNum(earnings?.get("brl_value")) > 0 ||
        gNum(earnings?.get("usd_value")) > 0 || gNum(earnings?.get("eur_value")) > 0) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF141316)).padding(16.dp),
        ) {
            Text(
                trRaw("VALOR EM CADA MOEDA"), color = Color(0xFF5C5966), fontSize = 10.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
            )
            GanhosValueRow("🇧🇷 Real (BRL)", gFmt(gNum(earnings?.get("brl_value")), trRaw("R$")))
            GanhosValueRow("🇪🇨 Dólar (USD)", gFmt(gNum(earnings?.get("usd_value")), "US$"))
            GanhosValueRow("🇵🇭 Euro (EUR)", gFmt(gNum(earnings?.get("eur_value")), "€"))
            earnings?.get("conversion_rate")?.let {
                Text(
                    trRaw("Taxa: ${gStr(it)} · ${gStr(earnings?.get("rate_source"))}"),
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
                trRaw("🔒 ${"%,d".format(lockedDiamonds.toInt())} diamantes sob análise"),
                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
            )
            Text(
                trRaw("Parte dos seus ganhos está retida preventivamente (estorno/anti-fraude) por até 7 dias. Sem chargeback comprovado, o valor é liberado automaticamente."),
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
                trRaw("⚠️ Débito de chargeback: ${"%,d".format(debt.toInt())} diamantes"),
                color = Color(0xFFFDA4AF), fontSize = 12.sp, fontWeight = FontWeight.Black,
            )
            Text(
                trRaw("Existe um estorno por fraude em aberto. O valor será descontado dos seus futuros ganhos até quitar."),
                color = Color(0xFFA1A1AA), fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun GanhosCurrencySection(
    visibleCurrencies: List<GanhosCurrency>,
    selectedCurrency: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            trRaw("MOEDA DO SAQUE"), color = Color(0xFF8A8894), fontSize = 11.sp,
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
                        .clickable { if (!active) onSelect(c.code) }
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
            trRaw("Escolha a moeda do saque. O valor será convertido automaticamente e pago via PandaBlue (Pix no Brasil, conta bancária no Equador)."),
            color = Color(0xFF5C5966), fontSize = 10.sp,
        )
    }
}

@Composable
private fun GanhosAmountSection(
    withdrawAmount: String,
    onAmountChange: (String) -> Unit,
    onMax: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            trRaw("VALOR DO SAQUE"), color = Color(0xFF8A8894), fontSize = 11.sp,
            fontWeight = FontWeight.Black, letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = withdrawAmount,
                onValueChange = onAmountChange,
                placeholder = { Text(trRaw("Digite a quantidade de diamantes"), color = Color(0xFF4B5563), fontSize = 16.sp) },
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
                onClick = onMax,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF241A38)),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Text(
                    trRaw("TOTAL"), color = Color(0xFF7A3BE9), fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                )
            }
        }
        Text(
            trRaw("💰 O saque limpa TODO o seu saldo de diamantes de uma vez — nada fica sobrando."),
            color = Color(0xFF5C5966), fontSize = 10.sp,
        )
    }
}

@Composable
private fun GanhosQuoteSection(
    label: String,
    short: String,
    symbol: String,
    hasQuote: Boolean,
    quote: Map<String, Any?>?,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF141316))
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        Text(
            label,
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
                    trRaw("Calculando..."), color = Color(0xFF5C5966),
                    fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            val sym = symbol
            val localGross = gNum(quote?.get("local_gross")).let { if (it == 0.0) gNum(quote?.get("gross_brl")) else it }
            val localPlat = gNum(quote?.get("local_platform_fee")).let { if (it == 0.0) gNum(quote?.get("platform_fee_brl")) else it }
            val localProv = gNum(quote?.get("local_provider_fee"))
                .let { if (it == 0.0) gNum(quote?.get("local_stripe_fee")) else it }
                .let { if (it == 0.0) gNum(quote?.get("provider_fee_brl")) else it }
                .let { if (it == 0.0) gNum(quote?.get("stripe_fee_brl")) else it }
            val localNet = gNum(quote?.get("local_net")).let { if (it == 0.0) gNum(quote?.get("net_brl")) else it }
            QuoteRow(trRaw("Valor Bruto ($short)"), gFmt(localGross, sym))
            Spacer(Modifier.height(16.dp))
            QuoteRow(trRaw("Taxa da Plataforma (20%)"), "- ${gFmt(localPlat, sym)}", Color(0xFFD97745))
            Spacer(Modifier.height(16.dp))
            QuoteRow(trRaw("Taxa do provedor (paga por você)"), "- ${gFmt(localProv, sym)}", Color(0xFFD97745))
            quote?.get("note")?.let {
                Text(
                    gStr(it), color = Color(0xFF5C5966), fontSize = 10.sp,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    trRaw("Você Recebe ($short)"), color = Color.White,
                    fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    gFmt(localNet, sym), color = Color(0xFF10B981),
                    fontSize = 20.sp, fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
private fun GanhosMethodSection(
    withdrawalMethod: Map<*, *>?,
    onConfigure: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            trRaw("MÉTODO DE SAQUE"), color = Color(0xFF8A8894), fontSize = 11.sp,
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
            trRaw("Recebimento via PandaBlue: saques pagos na chave Pix (Brasil) ou na conta bancária do Equador (USD), conforme o método configurado."),
            color = Color(0xFF5C5966), fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun GanhosPandaSection(
    connectStatus: Map<String, Any?>?,
    connectReady: Boolean,
    hasSubmerchant: Boolean,
    hasPixKey: Boolean,
    isLoadingConnect: Boolean,
    onConfigure: () -> Unit,
    onOnboard: () -> Unit,
) {
    when {
        !connectReady -> {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF241A38))
                    .border(1.dp, Color(0x667A3BE9), RoundedCornerShape(14.dp))
                    .padding(16.dp),
            ) {
                Text(
                    if (hasSubmerchant) trRaw("Conta PandaBlue em análise")
                    else trRaw("Receba seus saques na sua conta PandaBlue"),
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    if (hasSubmerchant)
                        trRaw("Sua conta PandaBlue foi criada e está em análise. Assim que for ativada, os saques serão pagos automaticamente na conta que você cadastrou lá — sem precisar informar dados bancários aqui.")
                    else if (hasPixKey)
                        trRaw("Você já tem chave Pix salva. Recomendado: crie sua conta PandaBlue — os saques passam a ser pagos direto na conta bancária que você cadastrar lá, com a comissão de 20% repassada automaticamente à plataforma.")
                    else
                        trRaw("Crie sua conta PandaBlue pelo botão abaixo — é lá que você cadastra seus dados de recebimento uma única vez. Depois, todo saque é pago automaticamente na sua conta, sem aprovação manual. O app continua mostrando apenas o saldo em diamantes."),
                    color = Color(0xFFA1A1AA), fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Button(
                    onClick = onOnboard,
                    enabled = !isLoadingConnect,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A3FFC)),
                ) {
                    Text(
                        "🏦 " + (if (hasSubmerchant) trRaw("Reabrir cadastro PandaBlue") else trRaw("Cadastrar conta PandaBlue")),
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black,
                    )
                }
                if (!hasSubmerchant) {
                    TextButton(
                        onClick = onConfigure,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(trRaw("ou use apenas chave Pix (sem conta PandaBlue)"), color = Color(0xFF8A8894), fontSize = 12.sp)
                    }
                }
                if (connectStatus?.get("connected") == true &&
                    connectStatus?.get("payouts_enabled") != true && !hasSubmerchant) {
                    Text(
                        trRaw("Finalize o cadastro na PandaBlue para liberar os saques."),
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
                        if (hasSubmerchant) trRaw("Conta PandaBlue ativa — saques automáticos")
                        else trRaw("Recebimento liberado — saques automáticos"),
                        color = Color(0xFF6EE7B7), fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        if (hasSubmerchant)
                            trRaw("Quando você confirmar o saque, a PandaBlue paga direto na conta bancária que você cadastrou lá. A comissão da plataforma (20%) é repassada separadamente.")
                        else
                            trRaw("Quando você confirmar o saque, o valor é pago via PandaBlue direto na sua chave Pix (BRL, ou USD/EUR convertido). A comissão da plataforma (20%) fica retida separadamente na conta do LiveGo."),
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
                    trRaw(" Consultando recebimento..."), color = Color(0xFF5C5966),
                    fontSize = 11.sp,
                )
            }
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
    if (wm == null) return trRaw("Configurar Método")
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
        "bank_ec" -> trRaw("Banco EC: $masked")
        "bank_ph" -> trRaw("Banco PH: $masked")
        else -> trRaw("Pix: $masked")
    }
}
