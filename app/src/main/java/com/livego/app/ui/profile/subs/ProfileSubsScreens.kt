package com.livego.app.ui.profile.subs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════════
// Perfil público de outro usuário (BroadcasterProfileScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun BroadcasterProfileScreen(
    userId: String,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit = {},
    onOpenStream: (String) -> Unit = {},
) {
    var user by remember { mutableStateOf<User?>(null) }
    var loading by remember { mutableStateOf(true) }
    var isFollowing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    LaunchedEffect(userId) {
        scope.launch {
            try {
                val res = ApiClient.api.getMe()
                @Suppress("UNCHECKED_CAST")
                val data = res["user"] as? Map<String, Any?> ?: res["data"] as? Map<String, Any?>
                // busca usuário por id via streams/users
                user = User(
                    id = userId,
                    name = (data?.get("name") as? String) ?: userId,
                    avatarUrl = data?.get("avatarUrl") as? String ?: data?.get("avatar") as? String,
                    level = (data?.get("level") as? Number)?.toInt() ?: 1,
                    fans = (data?.get("fans") as? Number)?.toInt() ?: 0,
                    following = (data?.get("following") as? Number)?.toInt() ?: 0,
                    isOnline = data?.get("isOnline") as? Boolean,
                )
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Perfil", onBack)
        if (loading) {
            LoadingBox(Modifier.fillMaxSize())
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                user?.let { u ->
                    UserAvatar(u, size = 100.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(u.name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        StatCol("${u.following}", "Seguindo")
                        StatCol("${u.fans}", "Fans")
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val r = ApiClient.api.toggleFollow(u.id)
                                        isFollowing = r["following"] as? Boolean ?: !isFollowing
                                    } catch (_: Exception) {}
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) BgCard else AccentPink,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (isFollowing) "Seguindo" else "Seguir",
                                color = if (isFollowing) TextPrimary else Color.White,
                                fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onOpenChat(u.id) },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            modifier = Modifier.weight(1f),
                        ) { Text("Mensagem", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCol(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

// ══════════════════════════════════════════════════════════════════
// Editar perfil (EditProfileScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var name by remember { mutableStateOf(me?.name ?: "") }
    var bio by remember { mutableStateOf(me?.bio ?: "") }
    var saving by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Editar Perfil", onBack) {
            TextButton(onClick = {
                saving = true
                scope.launch {
                    try {
                        ApiClient.api.updateMe(mapOf("name" to name, "bio" to bio))
                        msg = "Perfil atualizado!"
                    } catch (_: Exception) {
                        msg = "Erro ao salvar"
                    }
                    saving = false
                }
            }, enabled = !saving) {
                Text(if (saving) "..." else "Salvar", color = AccentPink, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(),
            )
            OutlinedTextField(
                value = bio, onValueChange = { bio = it },
                label = { Text("Bio") }, modifier = Modifier.fillMaxWidth().height(100.dp),
                colors = fieldColors(),
            )
            msg?.let { Text(it, color = AccentCyan, fontSize = 13.sp) }
        }
    }
}

@Composable
internal fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentPink,
    unfocusedBorderColor = Color(0x1AFFFFFF),
    focusedLabelColor = AccentPink,
    unfocusedLabelColor = TextMuted,
    cursorColor = AccentPink,
)

// ══════════════════════════════════════════════════════════════════
// Configurações (SettingsScreen web — lista de opções)
// ══════════════════════════════════════════════════════════════════
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onOpenRoute: (String) -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    var showLogout by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState())) {
        TopBar("Configurações", onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsGroup("Conta") {
                SettingsRow("Editar Perfil", onClick = { onOpenRoute("edit-profile") })
                SettingsRow("Dados cadastrais", onClick = { onOpenRoute("cadastral-data") })
                SettingsRow("Informações básicas", onClick = { onOpenRoute("basic-info") })
                SettingsRow("Molduras", onClick = { onOpenRoute("frames") })
                SettingsRow("Contas conectadas", onClick = { onOpenRoute("connected-accounts") })
                SettingsRow("Excluir conta", onClick = { onOpenRoute("delete-account") })
            }
            SettingsGroup("Privacidade") {
                SettingsRow("Privacidade", onClick = { onOpenRoute("privacy-settings") })
                SettingsRow("Lives privadas", onClick = { onOpenRoute("private-live-settings") })
                SettingsRow("Proteção de avatar", onClick = { onOpenRoute("avatar-protection") })
                SettingsRow("Lista de bloqueados", onClick = { onOpenRoute("block-list") })
            }
            SettingsGroup("Notificações") {
                SettingsRow("Notificações", onClick = { onOpenRoute("notification-settings") })
                SettingsRow("Notificações push", onClick = { onOpenRoute("push-settings") })
                SettingsRow("Notificações de presentes", onClick = { onOpenRoute("gift-notifications") })
                SettingsRow("Quem pode me enviar mensagens", onClick = { onOpenRoute("who-can-message") })
            }
            SettingsGroup("Transmissão") {
                SettingsRow("Timer da Batalha PK", onClick = { onOpenRoute("pk-timer-settings") })
                SettingsRow("Qualidade de vídeo", onClick = { onOpenRoute("video-quality") })
                SettingsRow("Zoom da câmera", onClick = { onOpenRoute("zoom-settings") })
                SettingsRow("Tradução", onClick = { onOpenRoute("translation-settings") })
                SettingsRow("Verificação etária", onClick = { onOpenRoute("age-verification-settings") })
                SettingsRow("Ganhos", onClick = { onOpenRoute("earnings-info") })
            }
            SettingsGroup("App") {
                SettingsRow("Idioma", onClick = { onOpenRoute("language") }, trailing = { Text("Português", color = TextSecondary, fontSize = 13.sp) })
                SettingsRow("Versão do app", onClick = { onOpenRoute("app-version") })
                SettingsRow("Direitos autorais", onClick = { onOpenRoute("copyright") })
                SettingsRow("Central de ajuda", onClick = { onOpenRoute("faq") })
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { showLogout = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33EF4444)),
            ) { Text("Sair da conta", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showLogout) {
        ConfirmDialog(
            title = "Sair",
            message = "Deseja sair da sua conta?",
            confirmText = "Sair",
            destructive = true,
            onConfirm = { AuthStore.logout(); onLogout() },
            onDismiss = { showLogout = false },
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard),
            content = content,
        )
    }
}

@Composable
private fun ColumnScope.SettingsRow(label: String, onClick: () -> Unit = {}, trailing: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        trailing?.invoke()
        if (trailing == null) {
            Text("›", color = TextFaint, fontSize = 18.sp)
        }
    }
    Hairline(Modifier.padding(start = 14.dp))
}

// ══════════════════════════════════════════════════════════════════
// Lista de bloqueados (BlockListScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun BlockListScreen(onBack: () -> Unit) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getBlockList()
                users = res.users.ifEmpty { res.data ?: res.items ?: emptyList() }
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Lista de Bloqueio", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) {
            EmptyState(Icons.Default.Block, "Você não bloqueou ninguém.")
        } else {
            LazyColumn {
                items(users) { u ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(u, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Nível ${u.level}", color = TextSecondary, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            scope.launch {
                                try { ApiClient.api.unblockUser(u.id) } catch (_: Exception) {}
                                users = users.filter { it.id != u.id }
                            }
                        }) { Text("Desbloquear", color = AccentPink, fontSize = 13.sp) }
                    }
                    Hairline(Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Proteção de avatar (AvatarProtectionScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun AvatarProtectionScreen(onBack: () -> Unit) {
    var enabled by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Proteção de Avatar", onBack)
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Shield, null, tint = AccentBlue, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                "Proteja seu avatar contra capturas de tela e downloads.",
                color = TextSecondary, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Proteção ativa", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Bloqueia print e gravação do seu avatar", color = TextSecondary, fontSize = 12.sp)
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it
                        scope.launch {
                            try {
                                ApiClient.api.updateMe(mapOf("isAvatarProtected" to it))
                            } catch (_: Exception) {}
                        }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AccentPink),
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// FAQ (FAQScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun FAQScreen(onBack: () -> Unit) {
    val faqs = listOf(
        "Como ganho diamantes?" to "Você ganha diamantes quando viewers enviam presentes durante suas lives.",
        "Como funciona o saque?" to "Acesse Carteira → Ganhos e solicite o saque via Pix ou transferência bancária.",
        "O que é o nível VIP?" to "O VIP dá benefícios como badge exclusivo, mais visibilidade e gifts especiais.",
        "Como funcionam os presentes?" to "Durante uma live, viewers podem enviar presentes que viram diamantes para o streamer.",
        "Posso transmitir pelo celular?" to "Sim! Use o app nativo ou o site para iniciar sua live com câmera e efeitos.",
    )
    var openIdx by remember { mutableStateOf<Int?>(null) }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Perguntas Frequentes", onBack)
        LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(faqs.size) { i ->
                val (q, a) = faqs[i]
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BgCard)
                        .clickable { openIdx = if (openIdx == i) null else i }
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, color = TextPrimary, fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(
                            if (openIdx == i) Icons.Default.Check else Icons.Default.Person,
                            null, tint = TextFaint, modifier = Modifier.size(16.dp),
                        )
                    }
                    if (openIdx == i) {
                        Spacer(Modifier.height(8.dp))
                        Text(a, color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
