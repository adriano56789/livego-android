@Composable
fun GanhosTab(onConfigure: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val me by AuthStore.user.collectAsState()
    var earnings by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var withdrawAmount by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var connectStatus by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var selectedCurrency by remember { mutableStateOf("BRL") }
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

    // Moedas do saque (igual web): Pix BRL / USD / EUR
    val currencies = listOf(
        Triple("BRL", "Pix", "Pix (BRL)"),
        Triple("USD", "USD", "Dólar (USD)"),
        Triple("EUR", "EUR", "Euro (EUR)"),
    )
    val activeCurrency = currencies.firstOrNull { it.first == selectedCurrency } ?: currencies[0]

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
    val hasPixKey = connectStatus?.get("hasPixKey") == true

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
                "Saldo disponível", color = Color(0xFF8A8894),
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
                    "VALOR POR MOEDA", color = Color(0xFF5C5966), fontSize = 10.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                )
                GanhosValueRow("Real (BRL)", fmtMoney(num(earnings?.get("brl_value")), "R$"))
                GanhosValueRow("Dólar (USD)", fmtMoney(num(earnings?.get("usd_value")), "US$"))
                GanhosValueRow("Euro (EUR)", fmtMoney(num(earnings?.get("eur_value")), "€"))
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
                    "🔒 ${"%,d".format(lockedDiamonds.toInt())} diamantes em análise",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    "Ganhos em análise antifraude. Serão liberados após a validação.",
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
                    "⚠️ Dívida por chargeback: ${"%,d".format(debt.toInt())} diamantes",
                    color = Color(0xFFFDA4AF), fontSize = 12.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    "O valor será deduzido dos próximos ganhos até quitar.",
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
                currencies.forEach { (code, short, full) ->
                    val active = selectedCurrency == code
                    Column(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color(0xFF241A38) else Color(0xFF131215))
                            .border(
                                1.dp,
                                if (active) Color(0x807A3BE9) else Color(0xFF27262A),
                                RoundedCornerShape(14.dp),
                            )
                            .clickable { if (!active) { selectedCurrency = code; quote = null } }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            short, fontSize = 12.sp, fontWeight = FontWeight.Black,
                            color = if (active) Color(0xFF8A3FFC) else Color(0xFF8A8894),
                        )
                        Text(
                            full, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                            color = Color(0xFF5C5966),
                        )
                    }
                }
            }
            Text(
                "O saque é pago na sua chave Pix. USD/EUR são convertidos na cotação do dia.",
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
                    placeholder = { Text("0", color = Color(0xFF4B5563), fontSize = 16.sp) },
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
                "O saque sempre zera o saldo disponível total.",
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
                when (selectedCurrency) {
                    "USD" -> "Dólar (USD)"; "EUR" -> "Euro (EUR)"; else -> "Pix (BRL)"
                },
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
                val sym = when (selectedCurrency) { "USD" -> "US$"; "EUR" -> "€"; else -> "R$" }
                val localGross = num(quote?.get("local_gross")).let { if (it == 0.0) num(quote?.get("gross_brl")) else it }
                val localPlat = num(quote?.get("local_platform_fee")).let { if (it == 0.0) num(quote?.get("platform_fee_brl")) else it }
                val localProv = num(quote?.get("local_provider_fee")).let { if (it == 0.0) num(quote?.get("provider_fee_brl")) else it }
                val localNet = num(quote?.get("local_net")).let { if (it == 0.0) num(quote?.get("net_brl")) else it }
                QuoteRow("Valor bruto (${activeCurrency.second})", fmtMoney(localGross, sym))
                Spacer(Modifier.height(16.dp))
                QuoteRow("Taxa da plataforma", "- ${fmtMoney(localPlat, sym)}", Color(0xFFD97745))
                Spacer(Modifier.height(16.dp))
                QuoteRow("Taxa do provedor", "- ${fmtMoney(localProv, sym)}", Color(0xFFD97745))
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
                        "Você recebe (${activeCurrency.second})", color = Color.White,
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
                "Pagamentos processados com segurança pela PandaBlue.",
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
                        else "Ative o recebimento PandaBlue",
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black,
                    )
                    Text(
                        if (hasSubmerchant)
                            "Sua conta está em análise. Assim que for aprovada, os saques são liberados automaticamente."
                        else if (hasPixKey)
                            "Você já tem chave Pix, mas precisa ativar a conta PandaBlue para receber saques."
                        else
                            "Crie sua conta PandaBlue para receber os saques direto na sua chave Pix.",
                        color = Color(0xFFA1A1AA), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Button(
                        onClick = {
                            isLoadingConnect = true
                            scope.launch {
                                try {
                                    val res = ApiClient.api.pandaOnboarding(
                                        mapOf(
                                            "document" to "",
                                            "email" to (me?.let { "" } ?: ""),
                                            "country" to (me?.country ?: "br"),
                                        )
                                    )
                                    val url = res["url"] as? String
                                    if (!url.isNullOrBlank()) {
                                        context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(url),
                                            )
                                        )
                                    } else {
                                        msg = (res["error"] as? String) ?: (res["details"] as? String)
                                            ?: "Onboarding indisponível no momento."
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
                            if (hasSubmerchant) "Reabrir cadastro PandaBlue" else "Cadastrar na PandaBlue",
                            color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black,
                        )
                    }
                    TextButton(
                        onClick = onConfigure,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Configurar só a chave Pix", color = Color(0xFF8A8894), fontSize = 12.sp)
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
                            if (hasSubmerchant) "Recebimento PandaBlue ativo"
                            else "Recebimento habilitado",
                            color = Color(0xFF6EE7B7), fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            if (hasSubmerchant)
                                "Sua conta PandaBlue está ativa — os saques caem direto na sua chave Pix."
                            else
                                "Seus saques serão pagos na chave Pix cadastrada.",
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
                        " Verificando recebimento...", color = Color(0xFF5C5966),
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
                    msg = "Informe um valor válido"; return@Button
                }
                isWithdrawing = true
                scope.launch {
                    try {
                        // POST /api/pandablue/withdraw — zera o saldo total disponível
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
                            val sym = when (selectedCurrency) { "USD" -> "US$"; "EUR" -> "€"; else -> "R$" }
                            msg = "Saque confirmado: ${fmtMoney(net, sym)}" +
                                (res["statusNote"]?.let { " — $it" } ?: " — pago na sua chave Pix") +
                                " • ID ${res["withdrawalId"] ?: ""}"
                            withdrawAmount = ""
                            quote = null
                            // Recarrega saldo
                            try {
                                val e = ApiClient.api.getEarnings(me?.id ?: "")
                                @Suppress("UNCHECKED_CAST")
                                earnings = e["data"] as? Map<String, Any?> ?: e
                            } catch (_: Exception) {}
                        } else {
                            msg = (res["error"] as? String) ?: "Falha ao solicitar saque"
                        }
                    } catch (_: Exception) {
                        msg = "Erro ao solicitar saque"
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
                else "Confirmar saque (${activeCurrency.second})",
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
    if (wm == null) return "Configurar método"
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
        "bank_ec" -> "Banco Equador: $masked"
        "bank_ph" -> "Banco Filipinas: $masked"
        else -> "Pix: $masked"
    }
}
