package com.livego.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.*

/** Réplica de components/settings/SettingsScreen.tsx — container com troca de página igual ao web. */
@Composable
fun WebSettingsScreen(
    streamPreviewEnabled: Boolean = false,
    screenSecurityEnabled: Boolean = false,
    currentVersion: String = "1.0.0",
    latestVersion: String = "1.0.0",
    hasUpdate: Boolean = false,
    isVip: Boolean = false,
    connectedAccounts: List<ConnectedGoogleAccount> = emptyList(),
    avatarUrl: String = "",
    giftNotifications: List<GiftNotificationItem> = emptyList(),
    enabledGiftNotifications: Map<String, Boolean> = emptyMap(),
    pushEnabledIds: Set<String> = emptySet(),
    pushStreamers: List<PushFollowedStreamer> = emptyList(),
    whoCanMessage: String = "everyone",
    avatarProtectionEnabled: Boolean = false,
    showLocation: Boolean = false,
    showActiveStatus: Boolean = true,
    pipAutoEnabled: Boolean = false,
    privateLiveEnabled: Boolean = false,
    pricePerMinute: Int = 100,
    minimumDuration: Int = 5,
    allowGiftsInPrivate: Boolean = true,
    pushNotificationsEnabled: Boolean = false,
    emailNotificationsEnabled: Boolean = false,
    soundEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    liveStartNotifications: Boolean = false,
    giftNotifsEnabled: Boolean = false,
    chatNotifications: Boolean = false,
    hasNotificationPermission: Boolean = false,
    zoomValue: Int = 100,
    pkBattleMinutes: Int = 7,
    onClose: () -> Unit = {},
    onLogout: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onOpenLanguageModal: () -> Unit = {},
    onOpenPipModal: () -> Unit = {},
    onToggleStreamPreview: () -> Unit = {},
    onToggleScreenSecurity: () -> Unit = {},
    onTogglePush: (Boolean) -> Unit = {},
    onToggleEmail: (Boolean) -> Unit = {},
    onToggleSound: (Boolean) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onToggleLiveStart: (Boolean) -> Unit = {},
    onToggleGiftNotifs: (Boolean) -> Unit = {},
    onToggleChatNotifs: (Boolean) -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onDisconnectAccount: (String) -> Unit = {},
    onLogoutAccount: () -> Unit = {},
    onToggleGiftNotification: (String) -> Unit = {},
    onSubscribeVip: () -> Unit = {},
    onPushToggle: (String, Boolean) -> Unit = { _, _ -> },
    onSaveWhoCanMessage: (String) -> Unit = {},
    onToggleAvatarProtection: (Boolean) -> Unit = {},
    onToggleShowLocation: () -> Unit = {},
    onToggleActiveStatus: (Boolean) -> Unit = {},
    onTogglePipAuto: (Boolean) -> Unit = {},
    onPipOnlyDuringCall: (Boolean) -> Unit = {},
    onTogglePrivateLive: (Boolean) -> Unit = {},
    onToggleGiftsInPrivate: (Boolean) -> Unit = {},
    onSavePkBattleMinutes: (Int) -> Unit = {},
    onSaveZoom: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableStateOf("main") }
    var showLanguageModal by remember { mutableStateOf(false) }
    var showPipModal by remember { mutableStateOf(false) }
    var showPkTimerModal by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        when (page) {
            "connected_accounts" -> ConnectedAccountsScreen(
                accounts = connectedAccounts, avatarUrl = avatarUrl,
                onBack = { page = "main" }, onDisconnect = onDisconnectAccount, onLogout = onLogoutAccount
            )
            "notifications" -> NotificationSettingsScreen(
                pushNotificationsEnabled, emailNotificationsEnabled, soundEnabled, vibrationEnabled,
                liveStartNotifications, giftNotifsEnabled, chatNotifications,
                hasNotificationPermission,
                onBack = { page = "main" },
                onTogglePush = onTogglePush, onToggleEmail = onToggleEmail, onToggleSound = onToggleSound,
                onToggleVibration = onToggleVibration, onToggleLiveStart = onToggleLiveStart,
                onToggleGifts = onToggleGiftNotifs, onToggleChat = onToggleChatNotifs,
                onRequestPermission = onRequestNotificationPermission
            )
            "gift_notifications" -> GiftNotificationSettingsScreen(
                isVip = isVip, gifts = giftNotifications,
                enabledGifts = enabledGiftNotifications,
                enabledCount = enabledGiftNotifications.count { it.value },
                onBack = { page = "main" }, onToggleGift = onToggleGiftNotification, onSubscribeVip = onSubscribeVip
            )
            "private_live" -> PrivateLiveSettingsScreen(
                privateLiveEnabled, pricePerMinute, minimumDuration, allowGiftsInPrivate,
                onBack = { page = "main" }, onToggleEnabled = onTogglePrivateLive,
                onToggleGifts = onToggleGiftsInPrivate,
                onPriceChange = {}, onDurationChange = {}
            )
            "privacy" -> PrivacySettingsScreen(
                whoCanMessage, avatarProtectionEnabled, showLocation, showActiveStatus, pipAutoEnabled,
                onBack = { page = "main" },
                onWhoCanMessage = { page = "who_can_message" },
                onAvatarProtection = { page = "avatar_protection" },
                onShowLocation = onToggleShowLocation,
                onActiveStatus = onToggleActiveStatus,
                onPipSettings = { showPipModal = true }
            )
            "who_can_message" -> WhoCanMessageScreen(
                currentValue = whoCanMessage,
                onBack = { page = "privacy" }, onSave = { onSaveWhoCanMessage(it); page = "privacy" }
            )
            "avatar_protection" -> AvatarProtectionSettingsScreen(
                enabled = avatarProtectionEnabled,
                onBack = { page = "privacy" }, onToggle = onToggleAvatarProtection
            )
            "earnings_info" -> EarningsInfoScreen(onBack = { page = "main" })
            "zoom" -> ZoomSettingsScreen(zoomValue, onBack = { page = "main" }, onSave = { onSaveZoom(it); page = "main" })
            "app_version" -> AppVersionScreen(currentVersion, latestVersion, hasUpdate, onBack = { page = "main" })
            "copyright" -> CopyrightScreen(onBack = { page = "main" })
            "delete_account" -> DeleteAccountScreen(onBack = { page = "main" }, onDelete = onDeleteAccount)
            else -> {
                // header só na página principal (igual web)
                Box(Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
                    Box(Modifier.align(Alignment.CenterStart).padding(start = 16.dp).size(40.dp).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        BackIcon(Modifier.size(24.dp), tint = Color(0xFFD4D4D8))
                    }
                    Text("Configurações", color = Color(0xFFF4F4F5), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
                }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    // toggle: mostrar prévia das transmissões
                    ToggleSettingRow(
                        icon = { PlayIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) },
                        label = "Mostrar prévia das transmissões",
                        description = "Ative para ver a transmissão passando direto nos cards, sem precisar entrar na live.",
                        checked = streamPreviewEnabled, onToggle = onToggleStreamPreview
                    )
                    SettingsMenuDivider()
                    // itens de menu
                    val items = listOf(
                        SettingsMenuItem({ LinkIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Contas Conectadas") { page = "connected_accounts" },
                        SettingsMenuItem({ BellIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Notificações") { page = "notifications" },
                        SettingsMenuItem({ GiftIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Notificações de presentes") { page = "gift_notifications" },
                        SettingsMenuItem({ EnvelopeIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Convites de live privada") { page = "private_live" },
                        SettingsMenuItem({ LockIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Privacidade") { page = "privacy" },
                        SettingsMenuItem({ DollarCircleIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Informações de Ganhos") { page = "earnings_info" },
                        SettingsMenuItem({ GlobeIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Idioma") { showLanguageModal = true; onOpenLanguageModal() },
                        SettingsMenuItem({ DocumentTextIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Direitos autorais") { page = "copyright" },
                        SettingsMenuItem({ SmartphoneIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Versão do app") { page = "app_version" },
                        SettingsMenuItem({ ZoomInIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) }, "Ajuste de zoom") { page = "zoom" },
                        SettingsMenuItem({ TrashIcon(Modifier.size(20.dp), tint = Color(0xFFEF4444)) }, "Excluir conta", destructive = true) { page = "delete_account" },
                    )
                    items.forEach { item ->
                        SettingsMenuRow(icon = item.icon, label = item.label, destructive = item.destructive, onClick = item.action)
                        SettingsMenuDivider()
                    }
                    // toggle: proteção de tela
                    ToggleSettingRow(
                        icon = { LockIcon(Modifier.size(20.dp), tint = Color(0xFFD4D4D8)) },
                        label = "Bloquear prints e gravação de tela",
                        description = "Ao marcar, quem tentar tirar print ou gravar a tela verá tudo preto (no app Android). Também bloqueia salvar, copiar, baixar ou compartilhar sua foto e seus vídeos.",
                        checked = screenSecurityEnabled, onToggle = onToggleScreenSecurity
                    )
                    Spacer(Modifier.height(8.dp))
                    // botão sair
                    Box(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)
                            .background(Color(0xFFEA334D), androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                            .clickable { onLogout() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sair", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // modais de settings
        LanguageSelectionModal(isOpen = showLanguageModal, onClose = { showLanguageModal = false }, onSave = { showLanguageModal = false; onOpenLanguageModal() })
        PipSettingsModal(
            isOpen = showPipModal,
            autoPipEnabled = pipAutoEnabled,
            onlyDuringCall = false,
            onClose = { showPipModal = false },
            onToggleAutoPip = onTogglePipAuto,
            onToggleOnlyDuringCall = onPipOnlyDuringCall
        )
        PKBattleTimerSettingsScreen(
            isOpen = showPkTimerModal,
            selectedMinutes = pkBattleMinutes,
            onBack = { showPkTimerModal = false },
            onSave = { onSavePkBattleMinutes(it); showPkTimerModal = false }
        )
    }
}

private class SettingsMenuItem(
    val icon: @Composable () -> Unit,
    val label: String,
    val destructive: Boolean = false,
    val action: () -> Unit,
)

@Composable
private fun ToggleSettingRow(
    icon: @Composable () -> Unit,
    label: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 2.dp)) { icon() }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Color.White, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(description, color = Color(0xFF71717A), fontSize = 13.sp)
        }
        Spacer(Modifier.width(12.dp))
        WebSwitch(checked, { onToggle() }, Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun SettingsMenuRow(icon: @Composable () -> Unit, label: String, destructive: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(20.dp)) { icon() }
        Spacer(Modifier.width(16.dp))
        Text(label, color = if (destructive) Color(0xFFEF4444) else Color.White, fontSize = 15.sp, fontWeight = if (destructive) FontWeight.Medium else FontWeight.Normal, modifier = Modifier.weight(1f))
        if (!destructive) ChevronRightIcon(Modifier.size(20.dp), tint = Color(0xFF52525B))
    }
}

@Composable
private fun SettingsMenuDivider() {
    Box(Modifier.fillMaxWidth().padding(start = 56.dp).height(1.dp).background(Color.White.copy(alpha = 0.03f)))
}
