package com.livego.app.ui.profile.subs

import androidx.compose.foundation.background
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
    onOpenPurchase: (PurchasePackage) -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenWithdrawConfig: () -> Unit = {},
) {
    var tab by remember { mutableStateOf(if (initialTab == "Ganhos") 1 else 0) }
    var packages by remember { mutableStateOf<List<PurchasePackage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getPackages()
                packages = res.packages.ifEmpty { res.data ?: emptyList() }
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Carteira", onBack) {
            TextButton(onClick = onOpenHistory) {
                Text("Histórico", color = AccentPink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Abas
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            WalletTab("💎 Diamantes", tab == 0) { tab = 0 }
            Spacer(Modifier.width(20.dp))
            WalletTab("🪙 Ganhos", tab == 1) { tab = 1 }
        }
        Spacer(Modifier.height(8.dp))

        if (tab == 0) {
            // Saldo de diamantes
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp)).background(BgCard).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Saldo:", color = TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text("💎 ${me?.diamonds ?: 0}", color = Color(0xFFFBBF24),
                    fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(16.dp))

            Text("Comprar diamantes", color = TextPrimary, fontSize = 15.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(10.dp))

            if (loading) LoadingBox(Modifier.fillMaxSize())
            else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(packages) { pkg ->
                        PackageCard(pkg) { onOpenPurchase(pkg) }
                    }
                }
            }
        } else {
            GanhosTab(
                onConfigure = onOpenWithdrawConfig,
            )
        }
    }
}

@Composable
private fun WalletTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 8.dp),
    ) {
        Text(label, fontSize = 14.sp,
            color = if (selected) TextPrimary else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(40.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
            .background(if (selected) AccentPink else Color.Transparent))
    }
}

@Composable
private fun PackageCard(pkg: PurchasePackage, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (pkg.popular) Color(0xFF2A1A4A) else BgCard)
            .clickable(onClick = onClick).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("💎", fontSize = 28.sp)
        Spacer(Modifier.height(6.dp))
        Text("${pkg.diamonds}", color = Color(0xFFFBBF24), fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text("diamantes", color = TextSecondary, fontSize = 11.sp)
        if (pkg.bonus > 0) {
            Text("+${pkg.bonus} bônus", color = AccentCyan, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "R$ ${String.format("%.2f", pkg.price).replace('.', ',')}",
            color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        )
    }
}

// ══════════════════════════════════════════════════════════════════
// Aba Ganhos — saldo, saque, histórico (GanhosTab web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun GanhosTab(onConfigure: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var earnings by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var amount by remember { mutableStateOf("") }
    var withdrawing by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getEarnings(me?.id ?: "")
                @Suppress("UNCHECKED_CAST")
                earnings = res["data"] as? Map<String, Any?> ?: res
            } catch (_: Exception) {}
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        // Saldo disponível
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Brush_gold()).padding(20.dp),
        ) {
            Text("Saldo disponível", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "R$ ${String.format("%.2f", me?.earnings ?: 0.0).replace('.', ',')}",
                color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black,
            )
        }
        Spacer(Modifier.height(20.dp))

        Text("Valor do saque", color = TextMuted, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = amount, onValueChange = { amount = it.filter(Char::isDigit) },
                placeholder = { Text("0,00", color = TextFaint) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
            )
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = { amount = ((me?.earnings ?: 0.0) * 100).toInt().toString() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF241A38)),
            ) { Text("TOTAL", color = AccentPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(20.dp))

        Text("Método de recebimento", color = TextMuted, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BgCard)
                .clickable(onClick = onConfigure).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Configurar método", color = TextPrimary, fontSize = 14.sp,
                modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint)
        }
        Spacer(Modifier.height(24.dp))

        msg?.let {
            Text(it, color = AccentCyan, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp))
        }

        Button(
            onClick = {
                val cents = amount.toIntOrNull() ?: 0
                if (cents <= 0) { msg = "Informe um valor válido"; return@Button }
                withdrawing = true
                scope.launch {
                    try {
                        val res = ApiClient.api.requestWithdrawal(
                            mapOf("amount" to cents / 100.0, "method" to "pix"),
                        )
                        msg = (res["message"] as? String) ?: "Saque solicitado!"
                        amount = ""
                    } catch (_: Exception) {
                        msg = "Erro ao solicitar saque"
                    }
                    withdrawing = false
                }
            },
            enabled = !withdrawing,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
        ) {
            Text(if (withdrawing) "Processando..." else "Confirmar saque",
                color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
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
