package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.BankIcon
import com.livego.app.ui.screens.icons.PixIcon

// Réplica de components/ConfigureWithdrawalMethodScreen.tsx — método de saque (Pix BR / banco EC/PH).
data class WithdrawalCountry(val code: String, val label: String, val description: String, val method: String)

private val WITHDRAWAL_COUNTRIES get() = listOf(
    WithdrawalCountry("br", trRaw("Brasil"), trRaw("Pix — recebimento instantâneo"), "pix"),
    WithdrawalCountry("ec", trRaw("Equador"), trRaw("Conta bancária em USD"), "bank_ec"),
    WithdrawalCountry("ph", trRaw("Filipinas"), trRaw("Conta bancária em USD"), "bank_ph")
)

private val EC_BANKS_FALLBACK get() = listOf(
    "010" to trRaw("Banco Pichincha"), "017" to trRaw("Banco de Guayaquil"), "024" to trRaw("Banco City Bank"),
    "025" to trRaw("Banco Machala"), "029" to trRaw("Banco de Loja"), "030" to trRaw("Banco del Pacífico"),
    "032" to trRaw("Banco Internacional"), "034" to trRaw("Banco Amazonas"), "035" to trRaw("Banco del Austro"),
    "036" to trRaw("Produbanco / Promerica"), "037" to trRaw("Banco Bolivariano"), "039" to trRaw("Comercial de Manabí"),
    "042" to trRaw("Banco General Rumiñahui"), "043" to trRaw("Banco del Litoral"), "059" to trRaw("Banco Solidario"),
    "060" to trRaw("Banco Procredit"), "061" to trRaw("Banco Capital"), "065" to trRaw("Banco Desarrollo de Los Pueblos"),
    "066" to trRaw("Banecuador"), "201" to trRaw("Banco Delbank")
)

@Composable
fun ConfigureWithdrawalMethodScreen(
    currentCountry: String = "br",
    currentMethod: String = "pix",
    currentDetails: Map<String, Any?> = emptyMap(),
    banks: List<Pair<String, String>> = EC_BANKS_FALLBACK,
    isLoadingBanks: Boolean = false,
    isSaving: Boolean = false,
    onClose: () -> Unit = {},
    onSave: (country: String, method: String, fields: Map<String, String>) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedCountry by remember(currentCountry, currentMethod) {
        mutableStateOf(if (currentMethod == "bank_ph") "ph" else if (currentMethod == "bank_ec") "ec" else currentCountry)
    }
    var showCountryPicker by remember { mutableStateOf(false) }
    // pix
    var pixKey by remember(currentDetails) { mutableStateOf(currentDetails["pixKey"]?.toString() ?: "") }
    var accountHolder by remember(currentDetails) { mutableStateOf(currentDetails["accountHolder"]?.toString() ?: "") }
    // bank
    var bankCode by remember(currentDetails) { mutableStateOf(currentDetails["bankCode"]?.toString() ?: "") }
    var bankAccount by remember(currentDetails) { mutableStateOf(currentDetails["bankAccount"]?.toString() ?: currentDetails["account"]?.toString() ?: "") }
    var accountType by remember(currentDetails) { mutableStateOf(currentDetails["accountType"]?.toString() ?: "C") }
    var documentId by remember(currentDetails) { mutableStateOf(currentDetails["documentId"]?.toString() ?: currentDetails["document"]?.toString() ?: "") }
    var bankOptions by remember { mutableStateOf(banks) }
    var loadingBanks by remember { mutableStateOf(isLoadingBanks) }

    LaunchedEffect(selectedCountry) {
        if (selectedCountry == "ec" || selectedCountry == "ph") {
            loadingBanks = true
            try {
                val countryCode = if (selectedCountry == "ph") "PH" else "EC"
                val response = ApiClient.api.pandaBanks(countryCode)
                val loaded = (response["banks"] as? List<*>)?.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val code = map["code"]?.toString() ?: return@mapNotNull null
                    val name = map["name"]?.toString() ?: return@mapNotNull null
                    code to name
                }.orEmpty()
                bankOptions = loaded.ifEmpty { if (selectedCountry == "ec") banks else emptyList() }
            } catch (_: Exception) {
                bankOptions = if (selectedCountry == "ec") banks else emptyList()
            } finally {
                loadingBanks = false
            }
        }
    }

    val country = WITHDRAWAL_COUNTRIES.firstOrNull { it.code == selectedCountry } ?: WITHDRAWAL_COUNTRIES[0]
    val isBank = country.method != "pix"
    val isPh = country.code == "ph"
    val docLabel = if (isPh) trRaw("TIN / Tax ID") else trRaw("Cédula / RUC")
    val docHint = if (isPh) trRaw("9 a 13 dígitos") else trRaw("10 dígitos")

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0F1015))) {
        // header
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.clickable { onClose() }.padding(4.dp)) {
                BackIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFD1D5DB))
            }
            Text(trRaw("Método de saque"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // país
            Column {
                WLabel(trRaw("País de recebimento"))
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).clickable { showCountryPicker = !showCountryPicker }.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FlagImage(country.code, Modifier.height(24.dp).width(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(country.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(country.description, color = Color(0xFF8E9196), fontSize = 11.sp)
                        }
                    }
                    Text(if (showCountryPicker) "▲" else "▼", color = Color(0xFF5A5C63), fontSize = 14.sp)
                }
                if (showCountryPicker) {
                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))) {
                        WITHDRAWAL_COUNTRIES.forEach { c ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { selectedCountry = c.code; showCountryPicker = false }.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FlagImage(c.code, Modifier.height(24.dp).width(36.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(c.description, color = Color(0xFF8E9196), fontSize = 11.sp)
                                }
                                if (selectedCountry == c.code) {
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(Color(0xFF1CB15F)), contentAlignment = Alignment.Center) {
                                        Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isBank) {
                // campos bancários (EC/PH)
                Text(trRaw("Os saques são processados em USD para sua conta bancária local."), color = Color(0xFF8E9196), fontSize = 13.sp)
                MethodCard {
                    FlagImage(country.code, Modifier.height(28.dp).width(40.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(trRaw("Conta bancária — ${country.label}"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("Transferência em USD"), color = Color(0xFF8E9196), fontSize = 12.sp)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column {
                        WLabel(trRaw("Banco"))
                        Spacer(Modifier.height(8.dp))
                        WSelect(bankCode, { bankCode = it }, loadingBanks, trRaw("Selecione o banco")) {
                            bankOptions.map { (code, name) -> Triple(code, name, null) }
                        }
                        if (!loadingBanks && bankOptions.isEmpty()) {
                            Text(trRaw("Não foi possível carregar os bancos."), color = Color(0xFF5A5C63), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            WLabel(trRaw("Número da conta"))
                            Spacer(Modifier.height(8.dp))
                            WInput(bankAccount.filter { it.isDigit() }, { bankAccount = it.filter { c -> c.isDigit() } }, trRaw("Somente números"))
                        }
                        Column(Modifier.weight(1f)) {
                            WLabel(trRaw("Tipo de conta"))
                            Spacer(Modifier.height(8.dp))
                            WSelect(accountType, { accountType = it }, false, trRaw("Tipo")) {
                                listOf(Triple("C", trRaw("Corrente"), null), Triple("S", trRaw("Poupança"), null))
                            }
                        }
                    }
                    Column {
                        WLabel(docLabel)
                        Spacer(Modifier.height(8.dp))
                        WInput(documentId.filter { it.isDigit() }, { documentId = it.filter { c -> c.isDigit() } }, docHint)
                        Text(trRaw("O documento deve ser do titular da conta."), color = Color(0xFF5A5C63), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column {
                        WLabel(trRaw("Nome do titular (opcional)"))
                        Spacer(Modifier.height(8.dp))
                        WInput(accountHolder, { accountHolder = it }, trRaw("Nome como está no banco"))
                    }
                }
            } else {
                // campos Pix
                Text(trRaw("Os saques são processados instantaneamente via Pix."), color = Color(0xFF8E9196), fontSize = 13.sp)
                MethodCard {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF241A38)), contentAlignment = Alignment.Center) {
                        PixIcon(modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(trRaw("Pix — Brasil"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("Recebimento instantâneo"), color = Color(0xFF8E9196), fontSize = 12.sp)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column {
                        WLabel(trRaw("Chave Pix"))
                        Spacer(Modifier.height(8.dp))
                        WInput(pixKey, { pixKey = it }, trRaw("CPF, e-mail, telefone ou chave aleatória"))
                        Text(trRaw("Use a chave vinculada à sua conta bancária."), color = Color(0xFF5A5C63), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column {
                        WLabel(trRaw("Nome do titular (opcional)"))
                        Spacer(Modifier.height(8.dp))
                        WInput(accountHolder, { accountHolder = it }, trRaw("Nome como está no banco"))
                    }
                }
            }

            // como funciona
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.03f)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(16.dp)
            ) {
                Text(trRaw("Como funciona"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                listOf(trRaw("O saque é solicitado na carteira com valor mínimo definido."), trRaw("O processamento pode levar até 2 dias úteis."), trRaw("Você recebe uma notificação quando o valor cair na conta.")).forEach {
                    Text("• $it", color = Color(0xFF8E9196), fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        // footer
        Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            val accountDigits = bankAccount.filter(Char::isDigit)
            val documentDigits = documentId.filter(Char::isDigit)
            val accountOk = if (isPh) accountDigits.length in 4..20 else accountDigits.length in 5..20
            val documentOk = documentDigits.length in 9..13
            val canSave = !isSaving && (if (isBank) bankCode.isNotEmpty() && accountOk && documentOk else pixKey.isNotBlank())
            Box(
                modifier = Modifier.fillMaxWidth().height(52.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (canSave) Color(0xFF1CB15F) else Color(0xFF4B5563))
                    .clickable(enabled = canSave) {
                        val fields = if (isBank) {
                            mapOf(
                                "bankCode" to bankCode,
                                "bankAccount" to accountDigits,
                                "accountType" to accountType,
                                "documentId" to documentDigits,
                                "documentType" to if (isPh) "PSN" else if (documentDigits.length == 13) "RUC" else "CC",
                                "accountHolder" to accountHolder.trim(),
                            )
                        } else {
                            mapOf("pixKey" to pixKey.trim(), "pixKeyType" to "chave", "accountHolder" to accountHolder.trim())
                        }
                        onSave(selectedCountry, country.method, fields)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isSaving) trRaw("Salvando...") else trRaw("Salvar"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WLabel(text: String) {
    Text(text, color = Color(0xFF8E9196), fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun MethodCard(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF18191E)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = {
            content()
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(20.dp).clip(CircleShape).background(Color(0xFF1CB15F)), contentAlignment = Alignment.Center) {
                Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FlagImage(code: String, modifier: Modifier) {
    AsyncImage(
        model = "https://flagcdn.com/${code}.svg",
        contentDescription = code,
        modifier = modifier.clip(RoundedCornerShape(4.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun WInput(value: String, onChange: (String) -> Unit, placeholder: String) {
    androidx.compose.foundation.text.BasicTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).padding(18.dp),
        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, color = Color(0xFF5A5C63), fontSize = 14.sp)
                inner()
            }
        }
    )
}

@Composable
private fun <T> WSelect(value: String, onChange: (String) -> Unit, loading: Boolean, placeholder: String, options: () -> List<Triple<String, String, T?>>) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).clickable(enabled = !loading) { expanded = !expanded }.padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (loading) trRaw("Carregando...") else options().firstOrNull { it.first == value }?.second ?: if (value.isEmpty()) placeholder else value, color = if (value.isEmpty() && !loading) Color(0xFF5A5C63) else Color.White, fontSize = 14.sp)
            Text("▼", color = Color(0xFF5A5C63), fontSize = 12.sp)
        }
        if (expanded) {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).padding(vertical = 4.dp)) {
                options().forEach { (code, name, _) ->
                    Text(name, color = Color.White, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().clickable { onChange(code); expanded = false }.padding(horizontal = 18.dp, vertical = 12.dp))
                }
            }
        }
    }
}
