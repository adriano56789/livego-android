package com.livego.app.ui.settings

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import com.livego.app.ui.modals.bodyToMap
import kotlinx.coroutines.launch
import org.json.JSONObject

// ════════════════════════════════════════════════════════════════════
// SettingsScreens.kt — todas as sub-telas de Configurações do web
// (components/settings/*.tsx)
// ════════════════════════════════════════════════════════════════════

@Composable
private fun settingsColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
)

@Composable
private fun SettingsScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(title, onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp), content = content)
    }
}

@Composable
private fun ToggleRow(label: String, sub: String? = null, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = TextPrimary, fontSize = 14.sp)
            if (sub != null) Text(sub, color = TextSecondary, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = AccentPink))
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) =
    ToggleRow(label, null, checked, onChange)

@Composable
private fun SettingsNavRow(icon: ImageVector, label: String, onClick: () -> Unit, value: String? = null) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        if (value != null) Text(value, color = TextSecondary, fontSize = 12.sp)
        Icon(Icons.Filled.ChevronRight, null, tint = TextFaint, modifier = Modifier.size(18.dp))
    }
}

// ── AppVersionScreen ─────────────────────────────────────────────────
@Composable
fun AppVersionScreen(onBack: () -> Unit) {
    var version by remember { mutableStateOf("1.0.0") }
    var buildTime by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        try {
            // version.json estático do backend
            val resp = okhttp3.OkHttpClient().newCall(
                okhttp3.Request.Builder().url("${com.livego.app.core.Env.API_BASE_URL}/version.json").build()
            ).execute()
            if (resp.isSuccessful) {
                val json = org.json.JSONObject(resp.body?.string() ?: "")
                version = json.optString("version", version)
                buildTime = json.optString("buildTime", "")
            }
        } catch (_: Exception) { }
    }
    SettingsScaffold("Versão do app", onBack) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("LiveGO", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Text("Versão $version", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (buildTime.isNotEmpty()) Text("Build: $buildTime", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(24.dp))
            Text("© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} LiveGO. Todos os direitos reservados.", color = TextFaint, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

// ── ConnectedAccountsScreen ──────────────────────────────────────────
@Composable
fun ConnectedAccountsScreen(onBack: () -> Unit) {
    var accounts by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getGoogleConnected()
            accounts = (r["accounts"] ?: r["data"] ?: emptyList<Any>()) as? List<Map<String, Any?>> ?: emptyList()
        } catch (_: Exception) { }
        loading = false
    }
    SettingsScaffold("Contas conectadas", onBack) {
        if (loading) LoadingBox(Modifier.fillMaxWidth().height(120.dp))
        else if (accounts.isEmpty()) {
            Text("Nenhuma conta conectada", color = TextSecondary, modifier = Modifier.padding(20.dp))
        } else {
            accounts.forEach { acc ->
                val email = (acc["email"] ?: acc["name"] ?: "").toString()
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🔵", fontSize = 22.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(email, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Google", color = TextSecondary, fontSize = 11.sp)
                    }
                    TextButton(onClick = {
                        scope.launch {
                            try {
                                ApiClient.api.disconnectGoogle(bodyToMap(JSONObject().put("email", email)))
                                accounts = accounts.filter { (it["email"] ?: it["name"])?.toString() != email }
                            } catch (_: Exception) { }
                        }
                    }) { Text("Desconectar", color = DangerRed, fontSize = 12.sp) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { /* fluxo de conexão Google */ },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BgCard2),
        ) { Text("+ Conectar conta Google", color = TextPrimary, fontWeight = FontWeight.Bold) }
    }
}

// ── CopyrightScreen ──────────────────────────────────────────────────
@Composable
fun CopyrightScreen(onBack: () -> Unit) {
    SettingsScaffold("Direitos autorais", onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("LiveGO", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text("Todos os direitos reservados.", color = TextPrimary, fontSize = 14.sp)
            CopyrightSection("1. Propriedade intelectual", "O aplicativo LiveGO, incluindo sua interface, marca, código e conteúdo, é protegido por leis de direitos autorais e propriedade intelectual.")
            CopyrightSection("2. Uso permitido", "O usuário pode utilizar o aplicativo para fins pessoais e não comerciais, respeitando os termos de uso.")
            CopyrightSection("3. Conteúdo do usuário", "O usuário é responsável pelo conteúdo que publica. Ao publicar, concede à LiveGO licença para exibição dentro da plataforma.")
            CopyrightSection("4. Contato", "Para questões de direitos autorais, entre em contato pelo suporte oficial.")
        }
    }
}

@Composable
private fun CopyrightSection(title: String, body: String) {
    Column {
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(body, color = TextSecondary, fontSize = 13.sp)
    }
}

// ── DeleteAccountScreen ──────────────────────────────────────────────
@Composable
fun DeleteAccountScreen(onBack: () -> Unit, onDeleted: () -> Unit) {
    var confirmText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val userId = AuthStore.currentUser?.id ?: ""

    SettingsScaffold("Excluir conta", onBack) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("⚠️", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text("Tem certeza?", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Esta ação é irreversível. Todos os seus dados, lives, mensagens e ganhos serão permanentemente excluídos.",
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = confirmText, onValueChange = { confirmText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Digite DELETE para confirmar", color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DangerRed, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    loading = true
                    scope.launch {
                        try { ApiClient.api.deleteUser(userId) } catch (_: Exception) { }
                        loading = false; onDeleted()
                    }
                },
                enabled = confirmText == "DELETE" && !loading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed, disabledContainerColor = BgCard2),
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Excluir minha conta", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── EarningsInfoScreen — réplica fiel do web (página estática,
// sem chamada de API: só texto da política de ganhos) ────────────────
@Composable
fun EarningsInfoScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        // Header: voltar + título à esquerda (igual EarningsInfoScreen.tsx)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Voltar",
                    tint = Color.White, modifier = Modifier.size(24.dp),
                )
            }
            Text(
                "Informações de Ganhos",
                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 10.dp),
            )
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 80.dp),
        ) {
            // Título grande
            Text(
                "Nossa Política de 'Ganhos'",
                color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            )

            // Seção 1 — Conversão
            Text(
                "Conversão de Ganhos para Dinheiro",
                color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "A conversão dos seus 'Ganhos' acumulados na plataforma para Reais (BRL) é totalmente gratuita. Não há nenhuma taxa oculta neste processo. Seu saldo de Ganhos é convertido usando a taxa de câmbio atual da plataforma.",
                color = Color(0xFFA1A1AA), fontSize = 14.sp, lineHeight = 22.sp,
            )
            Spacer(Modifier.height(24.dp))

            // Seção 2 — Taxa de saque
            Text(
                "Taxa de Saque",
                color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Quando você solicita um saque, uma taxa de serviço é aplicada para cobrir os custos operacionais e de processamento de pagamento. A divisão é transparente:",
                color = Color(0xFFA1A1AA), fontSize = 14.sp, lineHeight = 22.sp,
            )
            Spacer(Modifier.height(16.dp))

            // Card dourado — 80% streamer
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x991C1F26))
                    .border(1.dp, Color(0x4DC5A880), RoundedCornerShape(16.dp))
                    .padding(20.dp),
            ) {
                Text(
                    "80% para Você (Streamer)",
                    color = Color(0xFFE7C594), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x26C5A880)))
                Spacer(Modifier.height(12.dp))
                Text(
                    "A maior parte do valor é sua! Acreditamos em recompensar nossos criadores de conteúdo.",
                    color = Color(0xFFD4D4D8), fontSize = 14.sp, lineHeight = 22.sp,
                )
            }
            Spacer(Modifier.height(16.dp))

            // Card escuro — 20% plataforma
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x661C1F26))
                    .border(1.dp, Color(0x0AFFFFFF), RoundedCornerShape(16.dp))
                    .padding(20.dp),
            ) {
                Text(
                    "20% para a Plataforma",
                    color = Color(0xFFF4F4F5), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Text(
                    "Esta taxa nos ajuda a manter a plataforma segura, desenvolver novos recursos e oferecer suporte à comunidade.",
                    color = Color(0xFFA1A1AA), fontSize = 14.sp, lineHeight = 22.sp,
                )
            }
        }
    }
}

// ── GiftNotificationSettingsScreen ───────────────────────────────────
@Composable
fun GiftNotificationSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var settings by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getGiftNotificationSettings(userId)
            settings = (r["settings"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value as? Boolean ?: false } ?: emptyMap()
        } catch (_: Exception) { }
    }
    SettingsScaffold("Notificações de presentes", onBack) {
        val options = listOf(
            "gift_received" to "Presente recebido",
            "gift_milestone" to "Marcos de presentes",
            "top_gifter" to "Top doador da live",
            "daily_summary" to "Resumo diário",
        )
        options.forEach { (key, label) ->
            ToggleRow(label, checked = settings[key] ?: true) { v ->
                settings = settings + (key to v)
                scope.launch {
                    try {
                        ApiClient.api.updateGiftNotifications(userId, bodyToMap(JSONObject().put("settings", org.json.JSONObject(settings))))
                    } catch (_: Exception) { }
                }
            }
        }
    }
}

// ── LanguageSelectionModal ───────────────────────────────────────────
@Composable
fun LanguageSelectionModal(visible: Boolean, currentLang: String, onSelect: (String) -> Unit, onClose: () -> Unit) {
    if (!visible) return
    val langs = listOf("pt" to "Português", "en" to "English", "es" to "Español", "fr" to "Français")
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("Idioma", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            langs.forEach { (code, name) ->
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(code); onClose() }
                        .padding(horizontal = 20.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(name, color = if (code == currentLang) Gold else TextPrimary, fontSize = 15.sp,
                        fontWeight = if (code == currentLang) FontWeight.Bold else FontWeight.Normal)
                    Spacer(Modifier.weight(1f))
                    if (code == currentLang) Text("✓", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── NotificationSettingsScreen ───────────────────────────────────────
@Composable
fun NotificationSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var settings by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getNotificationSettings(userId)
            settings = (r["settings"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value as? Boolean ?: false } ?: emptyMap()
        } catch (_: Exception) { }
    }
    fun update(key: String, v: Boolean) {
        settings = settings + (key to v)
        scope.launch {
            try { ApiClient.api.updateNotificationSettings(userId, bodyToMap(JSONObject().put(key, v))) }
            catch (_: Exception) { }
        }
    }
    SettingsScaffold("Notificações", onBack) {
        Text("Push", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        ToggleRow("Notificações push", "Receber alertas no dispositivo", settings["push"] ?: true) { update("push", it) }
        ToggleRow("Som", "Tocar som nas notificações", settings["sound"] ?: true) { update("sound", it) }
        ToggleRow("Vibração", settings["vibration"] ?: true) { update("vibration", it) }
        Text("Conteúdo", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        ToggleRow("Lives favoritas", "Avisar quando entrar ao vivo", settings["favoriteLives"] ?: true) { update("favoriteLives", it) }
        ToggleRow("Mensagens", settings["messages"] ?: true) { update("messages", it) }
        ToggleRow("Seguidores novos", settings["newFollowers"] ?: true) { update("newFollowers", it) }
        ToggleRow("Presentes", settings["gifts"] ?: true) { update("gifts", it) }
        ToggleRow("Batalhas PK", settings["pkBattles"] ?: true) { update("pkBattles", it) }
    }
}

// ── PKBattleTimerSettingsScreen ──────────────────────────────────────
@Composable
fun PKBattleTimerSettingsScreen(onBack: () -> Unit) {
    var duration by remember { mutableStateOf(300) } // segundos
    var scoreTarget by remember { mutableIntStateOf(1000) }
    SettingsScaffold("Timer da Batalha PK", onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Tempo da batalha", color = TextSecondary, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${duration/60}:${"%02d".format(duration%60)}", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                TextButton(onClick = { duration = (duration - 60).coerceAtLeast(60) }) { Text("-1min", color = TextSecondary) }
                TextButton(onClick = { duration += 60 }) { Text("+1min", color = Gold) }
            }
            Slider(
                value = duration.toFloat(), onValueChange = { duration = it.toInt() },
                valueRange = 60f..1800f, steps = 28,
                colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = AccentPink),
            )
            Text("Meta de pontos", color = TextSecondary, fontSize = 13.sp)
            OutlinedTextField(
                value = "$scoreTarget", onValueChange = { scoreTarget = it.filter(Char::isDigit).toIntOrNull() ?: scoreTarget },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = settingsColors(), shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

// ── PipSettingsModal ─────────────────────────────────────────────────
@Composable
fun PipSettingsModal(visible: Boolean, currentEnabled: Boolean, onToggle: (Boolean) -> Unit, onClose: () -> Unit) {
    if (!visible) return
    var enabled by remember { mutableStateOf(currentEnabled) }
    AppBottomSheet(onDismiss = onClose) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text("🖼️ Picture-in-Picture", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            Text("Continuar vendo a live em miniatura quando sair do app.", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            ToggleRow("Ativar PiP", "Mini-player flutuante", enabled) { enabled = it; onToggle(it) }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                Text("Salvar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── PrivacySettingsScreen ────────────────────────────────────────────
@Composable
fun PrivacySettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var activityVisibility by remember { mutableStateOf("friends") }
    var locationVisibility by remember { mutableStateOf("friends") }
    val scope = rememberCoroutineScope()

    SettingsScaffold("Privacidade", onBack) {
        Text("Quem pode ver sua atividade", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        listOf("all" to "Todos", "friends" to "Amigos", "none" to "Ninguém").forEach { (key, label) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    activityVisibility = key
                    scope.launch { try { ApiClient.api.setActivityPrivacy(userId, bodyToMap(JSONObject().put("show", key != "none"))) } catch (_: Exception) { } }
                }.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, color = if (activityVisibility == key) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (activityVisibility == key) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (activityVisibility == key) Text("✓", color = Gold)
            }
        }
        Text("Quem pode ver sua localização", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        listOf("all" to "Todos", "friends" to "Amigos", "none" to "Ninguém").forEach { (key, label) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    locationVisibility = key
                    scope.launch { try { ApiClient.api.setLocationPrivacy(userId, bodyToMap(JSONObject().put("show", key != "none"))) } catch (_: Exception) { } }
                }.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, color = if (locationVisibility == key) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (locationVisibility == key) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (locationVisibility == key) Text("✓", color = Gold)
            }
        }
        Text("Outras opções", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp))
        SettingsNavRow(Icons.Filled.Block, "Lista de bloqueados", onClick = { }, value = "")
        SettingsNavRow(Icons.Filled.Shield, "Proteção de avatar", onClick = { }, value = "")
    }
}

// ── PrivateLiveSettingsScreen ────────────────────────────────────────
@Composable
fun PrivateLiveSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var settings by remember { mutableStateOf<Map<String, Any?>>(emptyMap()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try { settings = ApiClient.api.getPrivateStreamSettings(userId) } catch (_: Exception) { }
    }
    fun update(key: String, v: Any) {
        settings = settings + (key to v)
        scope.launch {
            try { ApiClient.api.updatePrivateStreamSettings(userId, bodyToMap(JSONObject().put(key, v))) }
            catch (_: Exception) { }
        }
    }
    SettingsScaffold("Lives privadas", onBack) {
        ToggleRow("Live privada por padrão", "Novas lives começam privadas", settings["defaultPrivate"] as? Boolean ?: false) { update("defaultPrivate", it) }
        ToggleRow("Permitir convidados", settings["allowInvites"] as? Boolean ?: true) { update("allowInvites", it) }
        ToggleRow("Câmera obrigatória", "Espectadores precisam de câmera", settings["requireCamera"] as? Boolean ?: false) { update("requireCamera", it) }
        Spacer(Modifier.height(16.dp))
        Text("Taxa de entrada", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp))
        var fee by remember { mutableStateOf((settings["entryFee"] ?: "0").toString()) }
        OutlinedTextField(
            value = fee, onValueChange = { fee = it.filter(Char::isDigit); update("entryFee", it.filter(Char::isDigit).toIntOrNull() ?: 0) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), singleLine = true,
            placeholder = { Text("Diamantes", color = TextFaint) },
            colors = settingsColors(), shape = RoundedCornerShape(12.dp),
        )
    }
}

// ── PushSettingsScreen ───────────────────────────────────────────────
@Composable
fun PushSettingsScreen(onBack: () -> Unit, onOpenFollowing: () -> Unit = {}) {
    val userId = AuthStore.currentUser?.id ?: ""
    var settings by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var followingUsers by remember { mutableStateOf<List<com.livego.app.data.User>>(emptyList()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getPushSettings(userId)
            settings = (r["settings"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value as? Boolean ?: false } ?: emptyMap()
            followingUsers = ApiClient.api.getFollowing(userId)
        } catch (_: Exception) { }
    }
    fun update(key: String, v: Boolean) {
        settings = settings + (key to v)
        scope.launch {
            try { ApiClient.api.updatePushSettings(userId, bodyToMap(JSONObject().put("settings", org.json.JSONObject(settings)))) }
            catch (_: Exception) { }
        }
    }
    SettingsScaffold("Notificações push", onBack) {
        Text("Geral", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        ToggleRow("Notificações push", "Receber no dispositivo", settings["enabled"] ?: true) { update("enabled", it) }
        ToggleRow("Som", settings["sound"] ?: true) { update("sound", it) }
        ToggleRow("Vibração", settings["vibration"] ?: true) { update("vibration", it) }
        Text("Por usuário seguido", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        if (followingUsers.isEmpty()) {
            Text("Você ainda não segue ninguém", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(20.dp))
        } else {
            followingUsers.take(20).forEach { u ->
                val uid = u.id
                val name = u.name.ifBlank { "Usuário" }
                val avatar = u.avatarUrl ?: u.avatar ?: ""
                val key = "user_$uid"
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatarUrl(avatar.ifEmpty { null }, name, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(name, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings[key] ?: true,
                        onCheckedChange = { update(key, it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = AccentPink),
                    )
                }
            }
        }
    }
}

// ── WhoCanMessageScreen ──────────────────────────────────────────────
@Composable
fun WhoCanMessageScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var permission by remember { mutableStateOf("all") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getChatPermissionStatus(userId)
            permission = (r["permission"] ?: "all").toString()
        } catch (_: Exception) { }
    }
    val options = listOf(
        "all" to "Todos podem me enviar mensagens",
        "followers" to "Apenas seguidores",
        "friends" to "Apenas amigos",
        "none" to "Ninguém",
    )
    SettingsScaffold("Quem pode me enviar mensagens", onBack) {
        options.forEach { (key, label) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    permission = key
                    scope.launch {
                        try { ApiClient.api.updateChatPermission(userId, bodyToMap(JSONObject().put("permission", key))) }
                        catch (_: Exception) { }
                    }
                }.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, color = if (permission == key) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (permission == key) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (permission == key) Text("✓", color = Gold)
            }
        }
    }
}

// ── ZoomSettingsScreen ───────────────────────────────────────────────
@Composable
fun ZoomSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var zoom by remember { mutableFloatStateOf(100f) }
    var isDefault by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getZoom(userId)
            zoom = (r["zoomLevel"] as? Number)?.toFloat() ?: 100f
            isDefault = r["isDefault"] as? Boolean ?: true
        } catch (_: Exception) { }
    }
    SettingsScaffold("Zoom da câmera", onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("${zoom.toInt()}%", color = Gold, fontSize = 48.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.CenterHorizontally))
            Slider(
                value = zoom, onValueChange = { zoom = it },
                valueRange = 50f..200f,
                colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = AccentPink),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("50%", color = TextFaint, fontSize = 12.sp)
                Text("200%", color = TextFaint, fontSize = 12.sp)
            }
            Button(
                onClick = {
                    scope.launch {
                        try { ApiClient.api.setZoom(userId, bodyToMap(JSONObject().put("zoomLevel", zoom.toInt()))) } catch (_: Exception) { }
                    }
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) { Text("Aplicar zoom", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        try { ApiClient.api.resetZoom(userId); zoom = 100f } catch (_: Exception) { }
                    }
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
            ) { Text("Resetar para 100%") }
        }
    }
}

// ── VideoQualitySettings (web VideoScreen/settings) ──────────────────
@Composable
fun VideoQualitySettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var resolution by remember { mutableStateOf("auto") }
    var denoise by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getVideoQuality(userId)
            resolution = (r["resolution"] ?: "auto").toString()
            denoise = r["denoise"] as? Boolean ?: false
        } catch (_: Exception) { }
    }
    SettingsScaffold("Qualidade de vídeo", onBack) {
        Text("Resolução", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        listOf("auto" to "Automática", "1080p" to "1080p", "720p" to "720p", "480p" to "480p", "360p" to "360p").forEach { (key, label) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    resolution = key
                    scope.launch { try { ApiClient.api.setVideoQualityResolution(userId, bodyToMap(JSONObject().put("resolution", key))) } catch (_: Exception) { } }
                }.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, color = if (resolution == key) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (resolution == key) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (resolution == key) Text("✓", color = Gold)
            }
        }
        ToggleRow("Redução de ruído", "Filtrar ruído do microfone", denoise) { v ->
            denoise = v
            scope.launch { try { ApiClient.api.setVideoQualityDenoise(userId, bodyToMap(JSONObject().put("denoise", v))) } catch (_: Exception) { } }
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = {
            scope.launch { try { ApiClient.api.resetVideoQuality(userId) } catch (_: Exception) { } }
        }, modifier = Modifier.padding(horizontal = 20.dp)) { Text("Resetar qualidade", color = DangerRed, fontSize = 13.sp) }
    }
}

// ── TranslationSettingsScreen (tela cheia, não modal) ───────────────
@Composable
fun TranslationSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var targetLang by remember { mutableStateOf("pt") }
    var autoTranslate by remember { mutableStateOf(true) }
    var sourceLang by remember { mutableStateOf("auto") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getTranslationSettings(userId)
            targetLang = (r["targetLang"] ?: r["language"] ?: "pt").toString()
            sourceLang = (r["sourceLang"] ?: "auto").toString()
            autoTranslate = r["autoTranslate"] as? Boolean ?: true
        } catch (_: Exception) { }
    }
    val langs = listOf("auto" to "Automático", "pt" to "Português", "en" to "English", "es" to "Español", "fr" to "Français", "de" to "Deutsch", "it" to "Italiano")
    SettingsScaffold("Tradução", onBack) {
        Text("Traduzir de", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        langs.forEach { (code, name) ->
            Row(
                Modifier.fillMaxWidth().clickable { sourceLang = code }.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, color = if (sourceLang == code) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (sourceLang == code) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (sourceLang == code) Text("✓", color = Gold)
            }
        }
        Text("Traduzir para", color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        langs.filter { it.first != "auto" }.forEach { (code, name) ->
            Row(
                Modifier.fillMaxWidth().clickable { targetLang = code }.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, color = if (targetLang == code) Gold else TextPrimary, fontSize = 14.sp,
                    fontWeight = if (targetLang == code) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (targetLang == code) Text("✓", color = Gold)
            }
        }
        ToggleRow("Tradução automática", "Traduzir todas as mensagens", autoTranslate) { autoTranslate = it }
        Button(
            onClick = {
                scope.launch {
                    try {
                        ApiClient.api.updateTranslationSettings(userId, bodyToMap(JSONObject().apply {
                            put("targetLang", targetLang); put("sourceLang", sourceLang); put("autoTranslate", autoTranslate)
                        }))
                    } catch (_: Exception) { }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) { Text("Salvar", fontWeight = FontWeight.Bold) }
    }
}

// ── LanguageScreen — seleção de idioma (tela cheia) ─────────────────
@Composable
fun LanguageScreen(onBack: () -> Unit, onSelect: (String) -> Unit = {}) {
    var current by remember { mutableStateOf("pt") }
    SettingsScaffold("Idioma", onBack) {
        listOf("pt" to "Português", "en" to "English", "es" to "Español", "fr" to "Français").forEach { (code, name) ->
            Row(
                Modifier.fillMaxWidth().clickable { current = code; onSelect(code) }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, color = if (code == current) Gold else TextPrimary, fontSize = 15.sp,
                    fontWeight = if (code == current) FontWeight.Bold else FontWeight.Normal)
                Spacer(Modifier.weight(1f))
                if (code == current) Text("✓", color = Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── PKInviteSettings / PKBattleTimer já coberto ──────────────────────
// ── Settings hub extra: AgeVerification settings ─────────────────────
@Composable
fun AgeVerificationSettingsScreen(onBack: () -> Unit) {
    var status by remember { mutableStateOf("not_verified") }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.ageVerificationStatus()
            status = (r["status"] ?: "not_verified").toString()
        } catch (_: Exception) { }
        loading = false
    }
    SettingsScaffold("Verificação etária", onBack) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔞", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text("Status: ${status.replace('_', ' ')}", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            if (status != "verified") {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val challenge = ApiClient.api.ageVerificationChallenge()
                                // Fluxo de verificação por desafio/documento
                                ApiClient.api.ageVerificationVerify(bodyToMap(JSONObject().put("challengeId", challenge["challengeId"] ?: "")))
                            } catch (_: Exception) { }
                        }
                    },
                    shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Verificar agora", fontWeight = FontWeight.Bold) }
            } else {
                Text("✓ Sua idade foi verificada", color = OnlineGreen, fontSize = 14.sp)
            }
        }
    }
}
