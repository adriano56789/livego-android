package com.livego.app.ui.settings

import com.livego.app.ui.screens.i18n.trRaw

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.services.NotificationService
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import com.livego.app.ui.modals.bodyToMap
import kotlinx.coroutines.launch
import org.json.JSONObject

// ════════════════════════════════════════════════════════════════════
// SettingsScreens.kt — todas as sub-telas de Configurações do web
// (components/settings/*.tsx)
// ════════════════════════════════════════════════════════════════════

private fun booleanSettings(value: Any?): Map<String, Boolean> =
    (value as? Map<*, *>)?.mapNotNull { (key, enabled) ->
        key?.toString()?.let { it to (enabled as? Boolean ?: false) }
    }?.toMap().orEmpty()

private fun updateAuthUser(response: Map<String, Any?>): User? {
    val rawUser = response["user"] ?: response["data"] ?: return null
    val user = Gson().fromJson(Gson().toJson(rawUser), User::class.java)
    AuthStore.updateUser(user)
    return user
}

@Composable
private fun SettingsError(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            message,
            color = DangerRed,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        )
    }
}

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
    SettingsScaffold(trRaw("Versão do app"), onBack) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(trRaw("LiveGO"), color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Versão $version"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (buildTime.isNotEmpty()) Text(trRaw("Build: $buildTime"), color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(24.dp))
            Text(trRaw("© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} LiveGO. Todos os direitos reservados."), color = TextFaint, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

// ── CopyrightScreen ──────────────────────────────────────────────────
@Composable
fun CopyrightScreen(onBack: () -> Unit) {
    SettingsScaffold(trRaw("Direitos autorais"), onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(trRaw("LiveGO"), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(trRaw("Todos os direitos reservados."), color = TextPrimary, fontSize = 14.sp)
            CopyrightSection(trRaw("1. Propriedade intelectual"), trRaw("O aplicativo LiveGO, incluindo sua interface, marca, código e conteúdo, é protegido por leis de direitos autorais e propriedade intelectual."))
            CopyrightSection(trRaw("2. Uso permitido"), trRaw("O usuário pode utilizar o aplicativo para fins pessoais e não comerciais, respeitando os termos de uso."))
            CopyrightSection(trRaw("3. Conteúdo do usuário"), trRaw("O usuário é responsável pelo conteúdo que publica. Ao publicar, concede à LiveGO licença para exibição dentro da plataforma."))
            CopyrightSection(trRaw("4. Contato"), trRaw("Para questões de direitos autorais, entre em contato pelo suporte oficial."))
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

    SettingsScaffold(trRaw("Excluir conta"), onBack) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("⚠️", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text(trRaw("Tem certeza?"), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("Esta ação é irreversível. Todos os seus dados, lives, mensagens e ganhos serão permanentemente excluídos."),
                color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = confirmText, onValueChange = { confirmText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(trRaw("Digite DELETE para confirmar"), color = TextFaint) },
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
                enabled = confirmText == trRaw("DELETE") && !loading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed, disabledContainerColor = BgCard2),
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(trRaw("Excluir minha conta"), fontWeight = FontWeight.Bold)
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
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft, trRaw("Voltar"),
                    tint = Color.White, modifier = Modifier.size(24.dp),
                )
            }
            Text(
                trRaw("Informações de Ganhos"),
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
                trRaw("Nossa Política de 'Ganhos'"),
                color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            )

            // Seção 1 — Conversão
            Text(
                trRaw("Conversão de Ganhos para Dinheiro"),
                color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("A conversão dos seus 'Ganhos' acumulados na plataforma para Reais (BRL) é totalmente gratuita. Não há nenhuma taxa oculta neste processo. Seu saldo de Ganhos é convertido usando a taxa de câmbio atual da plataforma."),
                color = Color(0xFFA1A1AA), fontSize = 14.sp, lineHeight = 22.sp,
            )
            Spacer(Modifier.height(24.dp))

            // Seção 2 — Taxa de saque
            Text(
                trRaw("Taxa de Saque"),
                color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("Quando você solicita um saque, uma taxa de serviço é aplicada para cobrir os custos operacionais e de processamento de pagamento. A divisão é transparente:"),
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
                    trRaw("80% para Você (Streamer)"),
                    color = Color(0xFFE7C594), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x26C5A880)))
                Spacer(Modifier.height(12.dp))
                Text(
                    trRaw("A maior parte do valor é sua! Acreditamos em recompensar nossos criadores de conteúdo."),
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
                    trRaw("20% para a Plataforma"),
                    color = Color(0xFFF4F4F5), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Text(
                    trRaw("Esta taxa nos ajuda a manter a plataforma segura, desenvolver novos recursos e oferecer suporte à comunidade."),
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
    var enabled by remember(userId) { mutableStateOf(true) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId) {
        try {
            check(userId.isNotBlank()) { "Usuário não autenticado." }
            val response = ApiClient.api.getGiftNotificationSettings(userId)
            enabled = booleanSettings(response["settings"])["enabled"] ?: true
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as notificações de presentes.")
        } finally {
            loading = false
        }
    }
    SettingsScaffold(trRaw("Notificações de presentes"), onBack) {
        SettingsError(error)
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        } else {
            ToggleRow(trRaw("Notificações de presentes"), trRaw("Receber alertas de presentes"), enabled) { value ->
                val previous = enabled
                enabled = value
                error = null
                scope.launch {
                    try {
                        val response = ApiClient.api.updateGiftNotifications(
                            userId,
                            bodyToMap(JSONObject().put("settings", JSONObject().put("enabled", value))),
                        )
                        check(response["success"] == true) {
                            response["error"]?.toString() ?: trRaw("Não foi possível salvar a configuração.")
                        }
                    } catch (e: Exception) {
                        enabled = previous
                        error = e.message ?: trRaw("Não foi possível salvar as notificações de presentes.")
                    }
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
            Text(trRaw("Idioma"), color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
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
fun NotificationSettingsScreen(
    onBack: () -> Unit,
    onOpenPushSettings: () -> Unit = {},
) {
    val userId = AuthStore.currentUser?.id ?: ""
    val context = LocalContext.current
    var settings by remember(userId) {
        mutableStateOf(
            mapOf(
                "newMessages" to false,
                "streamerLive" to false,
                "followedPosts" to false,
                "pedido" to false,
                "interactive" to false,
            ),
        )
    }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var permissionStatus by remember(context, userId) {
        mutableStateOf(NotificationService.permissionStatus(context))
    }
    val scope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        scope.launch {
            permissionStatus = NotificationService.onPermissionResult(context, granted, userId)
            if (permissionStatus == "error") {
                error = trRaw("Não foi possível registrar as notificações neste dispositivo.")
            }
        }
    }

    LaunchedEffect(userId) {
        try {
            check(userId.isNotBlank()) { "Usuário não autenticado." }
            val response = ApiClient.api.getNotificationSettings(userId)
            settings = settings.keys.associateWith { key -> response[key] as? Boolean ?: false }
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as configurações de notificação.")
        } finally {
            loading = false
        }
    }
    fun update(key: String, v: Boolean) {
        val previous = settings
        settings = settings + (key to v)
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.updateNotificationSettings(
                    userId,
                    bodyToMap(JSONObject().put(key, v)),
                )
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível salvar a configuração.")
                }
            } catch (e: Exception) {
                settings = previous
                error = e.message ?: trRaw("Não foi possível salvar as configurações de notificação.")
            }
        }
    }
    SettingsScaffold(trRaw("Notificações"), onBack) {
        SettingsError(error)
        if (permissionStatus != "granted") {
            Text(
                trRaw("Ative as notificações para receber alertas de lives, presentes e mensagens."),
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
            Button(
                onClick = {
                    scope.launch {
                        val status = NotificationService.requestNotificationPermission(context, userId)
                        if (status == "default" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            permissionStatus = status
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) {
                Text(if (permissionStatus == "denied") trRaw("Notificações bloqueadas") else trRaw("Ativar notificações"))
            }
        } else {
            Text(trRaw("✅ Notificações ativadas neste dispositivo"), color = Color(0xFF86EFAC), fontSize = 13.sp, modifier = Modifier.padding(20.dp))
        }

        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        } else {
            Text(trRaw("Receber notificações"), color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
            ToggleRow(trRaw("Novas mensagens"), checked = settings["newMessages"] == true) { update("newMessages", it) }
            ToggleRow(trRaw("Início ao vivo do streamer seguido"), checked = settings["streamerLive"] == true) { update("streamerLive", it) }
            SettingsNavRow(Icons.Filled.Notifications, trRaw("Configurações de push"), onClick = onOpenPushSettings)
            ToggleRow(trRaw("Publicações de quem eu sigo"), checked = settings["followedPosts"] == true) { update("followedPosts", it) }

            Text(trRaw("Notificações interativas"), color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
            ToggleRow(trRaw("Pedido"), checked = settings["pedido"] == true) { update("pedido", it) }
            ToggleRow(trRaw("Notificações interativas"), checked = settings["interactive"] == true) { update("interactive", it) }
        }
    }
}

// ── PKBattleTimerSettingsScreen ──────────────────────────────────────
@Composable
fun PKBattleTimerSettingsScreen(onBack: () -> Unit) {
    var duration by remember { mutableStateOf(300) } // segundos
    var scoreTarget by remember { mutableIntStateOf(1000) }
    SettingsScaffold(trRaw("Timer da Batalha PK"), onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(trRaw("Tempo da batalha"), color = TextSecondary, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${duration/60}:${"%02d".format(duration%60)}", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                TextButton(onClick = { duration = (duration - 60).coerceAtLeast(60) }) { Text(trRaw("-1min"), color = TextSecondary) }
                TextButton(onClick = { duration += 60 }) { Text(trRaw("+1min"), color = Gold) }
            }
            Slider(
                value = duration.toFloat(), onValueChange = { duration = it.toInt() },
                valueRange = 60f..1800f, steps = 28,
                colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = AccentPink),
            )
            Text(trRaw("Meta de pontos"), color = TextSecondary, fontSize = 13.sp)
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
            Text(trRaw("🖼️ Picture-in-Picture"), color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            Text(trRaw("Continuar vendo a live em miniatura quando sair do app."), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            ToggleRow(trRaw("Ativar PiP"), trRaw("Mini-player flutuante"), enabled) { enabled = it; onToggle(it) }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                Text(trRaw("Salvar"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── PrivacySettingsScreen ────────────────────────────────────────────
@Composable
fun PrivacySettingsScreen(
    onBack: () -> Unit,
    onOpenWhoCanMessage: () -> Unit = {},
    onOpenAvatarProtection: () -> Unit = {},
) {
    val userId = AuthStore.currentUser?.id ?: ""
    val user by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var showPipSettings by remember { mutableStateOf(false) }

    fun updateVisibility(show: Boolean, isActivity: Boolean) {
        val current = user ?: return
        val optimistic = if (isActivity) current.copy(showActivityStatus = show) else current.copy(showLocation = show)
        AuthStore.updateUser(optimistic)
        error = null
        scope.launch {
            try {
                val response = if (isActivity) {
                    ApiClient.api.setActivityPrivacy(userId, mapOf("show" to show))
                } else {
                    ApiClient.api.setLocationPrivacy(userId, mapOf("show" to show))
                }
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível salvar a configuração de privacidade.")
                }
                check(updateAuthUser(response) != null) { "A API não retornou o usuário atualizado." }
            } catch (e: Exception) {
                AuthStore.updateUser(current)
                error = e.message ?: "Não foi possível salvar a configuração de privacidade."
            }
        }
    }

    fun updatePip(enabled: Boolean) {
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.togglePip(userId, mapOf("enabled" to enabled))
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível salvar a configuração de PiP.")
                }
                check(updateAuthUser(response) != null) { "A API não retornou o usuário atualizado." }
            } catch (e: Exception) {
                error = e.message ?: "Não foi possível salvar a configuração de PiP."
            }
        }
    }

    SettingsScaffold(trRaw("Privacidade"), onBack) {
        SettingsError(error)
        SettingsNavRow(
            Icons.Filled.Email,
            trRaw("Quem pode me enviar mensagens"),
            onClick = onOpenWhoCanMessage,
            value = when (user?.chatPermission ?: "all") {
                "followers" -> trRaw("Apenas seguidores")
                "following" -> trRaw("Apenas quem sigo")
                "friends" -> trRaw("Apenas amigos")
                "none" -> trRaw("Ninguém")
                else -> trRaw("Todos")
            },
        )
        SettingsNavRow(
            Icons.Filled.Shield,
            trRaw("Proteção de avatar"),
            onClick = onOpenAvatarProtection,
            value = if (user?.isAvatarProtected == true) trRaw("Ativada") else trRaw("Desativada"),
        )
        ToggleRow(
            trRaw("Mostrar local"),
            trRaw("Desligar irá ocultar sua localização de outros."),
            user?.showLocation ?: true,
        ) { updateVisibility(it, isActivity = false) }
        ToggleRow(
            trRaw("Mostrar estado ativo"),
            trRaw("Desligar oculta seu estado de atividade de outras pessoas."),
            user?.showActivityStatus ?: true,
        ) { updateVisibility(it, isActivity = true) }
        SettingsNavRow(
            Icons.Filled.Visibility,
            "Picture-in-Picture",
            onClick = { showPipSettings = true },
            value = if (user?.pipEnabled == true) trRaw("Ativado") else trRaw("Desativado"),
        )
    }

    PipSettingsModal(
        visible = showPipSettings,
        currentEnabled = user?.pipEnabled == true,
        onToggle = ::updatePip,
        onClose = { showPipSettings = false },
    )
}

// ── PrivateLiveSettingsScreen ────────────────────────────────────────
@Composable
fun PrivateLiveSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    val defaults = mapOf(
        "privateInvite" to true,
        "followersOnly" to true,
        "fansOnly" to false,
        "friendsOnly" to false,
    )
    var settings by remember(userId) { mutableStateOf(defaults) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId) {
        try {
            check(userId.isNotBlank()) { "Usuário não autenticado." }
            val response = ApiClient.api.getPrivateStreamSettings(userId)
            settings = defaults + booleanSettings(response["settings"])
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as configurações de live privada.")
        } finally {
            loading = false
        }
    }

    fun update(key: String, value: Boolean) {
        val previous = settings
        val updated = settings + (key to value)
        settings = updated
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.updatePrivateStreamSettings(
                    userId,
                    bodyToMap(JSONObject().put("settings", JSONObject(updated))),
                )
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível salvar as configurações de live privada.")
                }
                check(updateAuthUser(response) != null) { "A API não retornou o usuário atualizado." }
            } catch (e: Exception) {
                settings = previous
                error = e.message ?: "Não foi possível salvar as configurações de live privada."
            }
        }
    }

    SettingsScaffold(trRaw("Convite privado ao vivo"), onBack) {
        SettingsError(error)
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        } else {
            ToggleRow(
                trRaw("Convite privado ao vivo"),
                trRaw("Você recebe um convite privado ao vivo quando o liga."),
                settings["privateInvite"] == true,
            ) { update("privateInvite", it) }
            ToggleRow(
                trRaw("Após a abertura, só aceito usuários que sigo."),
                checked = settings["followersOnly"] == true,
            ) { update("followersOnly", it) }
            ToggleRow(
                trRaw("Após a abertura, apenas meus fãs são aceitos."),
                checked = settings["fansOnly"] == true,
            ) { update("fansOnly", it) }
            ToggleRow(
                trRaw("Após a abertura, só aceito meus amigos."),
                checked = settings["friendsOnly"] == true,
            ) { update("friendsOnly", it) }
        }
    }
}

// ── PushSettingsScreen ───────────────────────────────────────────────
@Composable
fun PushSettingsScreen(onBack: () -> Unit, onOpenFollowing: () -> Unit = {}) {
    val userId = AuthStore.currentUser?.id ?: ""
    var settings by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var followingUsers by remember { mutableStateOf<List<com.livego.app.data.User>>(emptyList()) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId) {
        try {
            check(userId.isNotBlank()) { "Usuário não autenticado." }
            followingUsers = ApiClient.api.getFollowing(userId)
            val response = ApiClient.api.getPushSettings(userId)
            settings = booleanSettings(response["settings"]).mapKeys { (key, _) ->
                key.removePrefix("user_")
            }
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as configurações de push.")
        } finally {
            loading = false
        }
    }
    fun update(key: String, v: Boolean) {
        val previous = settings
        val updated = settings + (key to v)
        settings = updated
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.updatePushSettings(
                    userId,
                    bodyToMap(JSONObject().put("settings", JSONObject(updated))),
                )
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível salvar as configurações de push.")
                }
            } catch (e: Exception) {
                settings = previous
                error = e.message ?: trRaw("Não foi possível salvar as configurações de push.")
            }
        }
    }
    SettingsScaffold(trRaw("Notificações push"), onBack) {
        SettingsError(error)
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        } else {
            Text(
                trRaw("Receba alertas quando os streamers que você segue entrarem ao vivo."),
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
            if (followingUsers.isEmpty()) {
                Text(trRaw("Nenhum streamer seguido"), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(20.dp))
            } else {
                followingUsers.forEach { followedUser ->
                    val id = followedUser.id
                    val name = followedUser.name.ifBlank { trRaw("Usuário") }
                    val avatar = followedUser.avatarUrl ?: followedUser.avatar ?: ""
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatarUrl(avatar.ifEmpty { null }, name, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(name, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = settings[id] ?: true,
                            onCheckedChange = { update(id, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = AccentPink),
                        )
                    }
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
    var selectedPermission by remember { mutableStateOf("all") }
    var loading by remember(userId) { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId) {
        try {
            check(userId.isNotBlank()) { "Usuário não autenticado." }
            val response = ApiClient.api.getChatPermissionStatus(userId)
            permission = (response["permission"] ?: "all").toString()
            selectedPermission = permission
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as permissões de mensagem.")
        } finally {
            loading = false
        }
    }
    val options = listOf(
        "all" to trRaw("Todos"),
        "followers" to trRaw("Apenas seguidores"),
        "following" to trRaw("Apenas quem eu sigo"),
        "friends" to trRaw("Apenas meus amigos"),
        "none" to trRaw("Ninguém"),
    )
    SettingsScaffold(trRaw("Quem pode me enviar mensagens"), onBack) {
        SettingsError(error)
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        } else {
            options.forEach { (key, label) ->
                Row(
                    Modifier.fillMaxWidth().clickable { selectedPermission = key }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        color = if (selectedPermission == key) Gold else TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = if (selectedPermission == key) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.weight(1f),
                    )
                    RadioButton(
                        selected = selectedPermission == key,
                        onClick = { selectedPermission = key },
                        colors = RadioButtonDefaults.colors(selectedColor = AccentPink),
                    )
                }
            }

            Button(
                onClick = {
                    if (saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            val response = ApiClient.api.updateChatPermission(
                                userId,
                                bodyToMap(JSONObject().put("permission", selectedPermission)),
                            )
                            check(response["success"] == true) {
                                response["error"]?.toString() ?: trRaw("Não foi possível salvar a configuração.")
                            }
                            check(updateAuthUser(response) != null) { "A API não retornou o usuário atualizado." }
                            onBack()
                        } catch (e: Exception) {
                            error = e.message ?: "Não foi possível salvar as permissões de mensagem."
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) {
                Text(if (saving) trRaw("Salvando...") else trRaw("Salvar"))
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
    SettingsScaffold(trRaw("Zoom da câmera"), onBack) {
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
            ) { Text(trRaw("Aplicar zoom"), fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        try { ApiClient.api.resetZoom(userId); zoom = 100f } catch (_: Exception) { }
                    }
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
            ) { Text(trRaw("Resetar para 100%")) }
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
            denoise = ((r["denoiseLevel"] as? Number)?.toInt() ?: 0) > 0
        } catch (_: Exception) { }
    }
    SettingsScaffold(trRaw("Qualidade de vídeo"), onBack) {
        Text(trRaw("Resolução"), color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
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
        ToggleRow(trRaw("Redução de ruído"), trRaw("Filtrar ruído do microfone"), denoise) { v ->
            denoise = v
            scope.launch { try { ApiClient.api.setVideoQualityDenoise(userId, mapOf("level" to if (v) 70 else 0)) } catch (_: Exception) { } }
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = {
            scope.launch { try { ApiClient.api.resetVideoQuality(userId) } catch (_: Exception) { } }
        }, modifier = Modifier.padding(horizontal = 20.dp)) { Text(trRaw("Resetar qualidade"), color = DangerRed, fontSize = 13.sp) }
    }
}

// ── TranslationSettingsScreen (tela cheia, não modal) ───────────────
@Composable
fun TranslationSettingsScreen(onBack: () -> Unit) {
    val userId = AuthStore.currentUser?.id ?: ""
    var targetLang by remember { mutableStateOf("pt") }
    var autoTranslate by remember { mutableStateOf(true) }
    var sourceLang by remember { mutableStateOf("pt") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.api.getTranslationSettings(userId)
            val s = r["settings"] as? Map<*, *>
            targetLang = (s?.get("lang") ?: s?.get("targetLang") ?: "pt").toString()
            sourceLang = (s?.get("sourceLang") ?: "pt").toString()
            autoTranslate = s?.get("chat") as? Boolean ?: s?.get("autoTranslate") as? Boolean ?: true
        } catch (_: Exception) { }
    }
    val langs = listOf("pt" to "Português", "en" to "English", "es" to "Español", "fr" to "Français", "de" to "Deutsch", "it" to "Italiano")
    SettingsScaffold(trRaw("Tradução"), onBack) {
        Text(trRaw("Traduzir de"), color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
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
        Text(trRaw("Traduzir para"), color = TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        langs.forEach { (code, name) ->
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
        ToggleRow(trRaw("Tradução automática"), trRaw("Traduzir todas as mensagens"), autoTranslate) { autoTranslate = it }
        Button(
            onClick = {
                scope.launch {
                    try {
                        ApiClient.api.updateTranslationSettings(userId, mapOf(
                            "settings" to mapOf(
                                "lang" to targetLang,
                                "sourceLang" to sourceLang,
                                "chat" to autoTranslate,
                            )
                        ))
                    } catch (_: Exception) { }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) { Text(trRaw("Salvar"), fontWeight = FontWeight.Bold) }
    }
}

// ── LanguageScreen — seleção de idioma (tela cheia) ─────────────────
@Composable
fun LanguageScreen(onBack: () -> Unit, onSelect: (String) -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeLanguage = com.livego.app.ui.screens.i18n.WebI18n.language
    var current by remember(activeLanguage) { mutableStateOf(activeLanguage) }
    val t = com.livego.app.ui.screens.i18n.rememberWebT(activeLanguage)
    SettingsScaffold(t("settings.title", null), onBack) {
        listOf("pt" to "Português (Brasil)", "en" to "English", "es" to "Español", "fr" to "Français").forEach { (code, name) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    current = code
                    scope.launch {
                        com.livego.app.ui.screens.i18n.WebI18n.setLanguage(context, code)
                        onSelect(code)
                    }
                }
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
    SettingsScaffold(trRaw("Verificação etária"), onBack) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔞", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text(trRaw("Status: ${status.replace('_', ' ')}"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                ) { Text(trRaw("Verificar agora"), fontWeight = FontWeight.Bold) }
            } else {
                Text(trRaw("✓ Sua idade foi verificada"), color = OnlineGreen, fontSize = 14.sp)
            }
        }
    }
}
