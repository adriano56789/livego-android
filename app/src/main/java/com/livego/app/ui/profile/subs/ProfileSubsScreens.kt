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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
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
// Configurações (SettingsScreen web — lista plana igual ao site)
// ══════════════════════════════════════════════════════════════════
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onOpenRoute: (String) -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()

    fun togglePref(key: String, newVal: Boolean, apply: (User) -> User) {
        val original = me ?: return
        AuthStore.updateUser(apply(original))
        scope.launch {
            try {
                val res = ApiClient.api.updateUser(original.id, mapOf(key to newVal))
                val fresh = res["user"] ?: res["data"]
                if (fresh != null) {
                    AuthStore.updateUser(
                        com.google.gson.Gson().fromJson(
                            com.google.gson.Gson().toJson(fresh), User::class.java,
                        ),
                    )
                }
            } catch (_: Exception) {
                AuthStore.updateUser(original)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Configurações", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // ── Toggle: prévia das transmissões (igual ao topo do web) ──
            SettingsToggleRow(
                icon = Icons.Default.PlayCircle,
                title = "Mostrar prévia das transmissões",
                desc = "Ative para ver a transmissão passando direto nos cards, sem precisar entrar na live.",
                checked = me?.streamPreviewEnabled == true,
                onToggle = { v ->
                    togglePref("streamPreviewEnabled", v) { u -> u.copy(streamPreviewEnabled = v) }
                },
            )

            // ── Itens de menu (mesma ordem do web) ──
            SettingsNavRow(Icons.Default.Link, "Contas Conectadas") { onOpenRoute("connected-accounts") }
            SettingsNavRow(Icons.Default.Notifications, "Configurações de notificação") { onOpenRoute("notification-settings") }
            SettingsNavRow(Icons.Default.CardGiftcard, "Notificações de Presente") { onOpenRoute("gift-notifications") }
            SettingsNavRow(Icons.Default.Email, "Convite privado ao vivo") { onOpenRoute("private-live-settings") }
            SettingsNavRow(Icons.Default.Lock, "Configurações de privacidade") { onOpenRoute("privacy-settings") }
            SettingsNavRow(Icons.Default.CreditCard, "Informações de Ganhos") { onOpenRoute("earnings-info") }
            SettingsNavRow(Icons.Default.Language, "Idioma") { onOpenRoute("language") }
            SettingsNavRow(Icons.Default.Copyright, "Direitos Autorais") { onOpenRoute("copyright") }
            SettingsNavRow(Icons.Default.Smartphone, "Versão do aplicativo") { onOpenRoute("app-version") }
            SettingsNavRow(Icons.Default.Search, "Ajuste de Zoom") { onOpenRoute("zoom-settings") }
            SettingsNavRow(Icons.Default.Delete, "Excluir Conta", destructive = true) { onOpenRoute("delete-account") }

            // ── Toggle: proteção de tela (igual ao fim da lista do web) ──
            SettingsToggleRow(
                icon = Icons.Default.Lock,
                title = "Bloquear prints e gravação de tela",
                desc = "Ao marcar, quem tentar tirar print ou gravar a tela verá tudo preto (no app Android). Também bloqueia salvar, copiar, baixar ou compartilhar sua foto e seus vídeos — inclusive por bot do Telegram. A live continua podendo ser compartilhada.",
                checked = me?.screenSecurityEnabled == true,
                onToggle = { v ->
                    togglePref("screenSecurityEnabled", v) { u -> u.copy(screenSecurityEnabled = v) }
                },
            )
        }

        // ── Footer: botão Sair (vermelho #EA334D, rounded-full) ──
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp)) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA334D)),
            ) {
                Text("Sair", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private val SettingsIconGray = Color(0xFFD1D5DB)
private val SettingsChevronGray = Color(0xFF52525B)
private val SettingsDescGray = Color(0xFF71717A)
private val SettingsRed = Color(0xFFEF4444)

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, null,
            tint = if (destructive) SettingsRed else SettingsIconGray,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            label,
            color = if (destructive) SettingsRed else Color.White,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        if (!destructive) {
            Icon(Icons.Default.ChevronRight, null, tint = SettingsChevronGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Row(Modifier.weight(1f)) {
            Icon(icon, null, tint = SettingsIconGray, modifier = Modifier.size(20.dp).padding(top = 1.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(desc, color = SettingsDescGray, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.width(16.dp))
        LiveSwitch(checked = checked, onCheckedChange = onToggle)
    }
}

// Switch custom igual ao CustomSwitch do web: 46x26, trilho teal #00DADE,
// bolinha branca 18dp.
@Composable
private fun LiveSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Box(
        Modifier.size(width = 46.dp, height = 26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (checked) Color(0xFF00DADE) else Color(0xFF3E4146))
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .align(
                    androidx.compose.ui.BiasAlignment(
                        horizontalBias = if (checked) 1f else -1f,
                        verticalBias = 0f,
                    ),
                )
                .padding(horizontal = 4.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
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
                users = ApiClient.api.getBlockList()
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
