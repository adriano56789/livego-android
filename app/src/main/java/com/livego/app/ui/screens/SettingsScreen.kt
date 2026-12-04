package com.livego.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

// Réplica de components/SettingsScreen.tsx — menu de configurações em seções.
@Composable
fun SettingsScreen(
    userName: String = "",
    userAvatar: String = "",
    onBack: () -> Unit = {},
    onItem: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text("Configurações", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // conta
            SettingsSection("Conta") {
                SettingsItem("Editar perfil", "✏️") { onItem("editProfile") }
                SettingsItem("Dados cadastrais", "📋") { onItem("cadastral") }
                SettingsItem("Segurança", "🔒") { onItem("security") }
            }
            SettingsSection("Privacidade") {
                SettingsItem("Lista de bloqueio", "🚫") { onItem("blockList") }
                SettingsItem("Proteção de avatar", "🛡️") { onItem("avatarProtection") }
            }
            SettingsSection("Pagamentos") {
                SettingsItem("Carteira", "👛") { onItem("wallet") }
                SettingsItem("Histórico de compras", "🧾") { onItem("purchaseHistory") }
                SettingsItem("Método de saque", "🏦") { onItem("withdrawal") }
            }
            SettingsSection("Aparência") {
                SettingsItem("Molduras", "🖼️") { onItem("frames") }
                SettingsItem("Tema", "🌙") { onItem("theme") }
            }
            SettingsSection("Suporte") {
                SettingsItem("FAQ", "❓") { onItem("faq") }
                SettingsItem("Sobre", "ℹ️") { onItem("about") }
                SettingsItem("Sair", "🚪", tint = Color(0xFFEF4444)) { onItem("logout") }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title.uppercase(), color = Color(0xFF6B7280), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C1E)),
            content = content
        )
    }
}

@Composable
private fun SettingsItem(label: String, icon: String, tint: Color = Color.White, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 18.sp)
        Spacer(Modifier.width(14.dp))
        Text(label, color = tint, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text("›", color = Color(0xFF6B7280), fontSize = 18.sp)
    }
}
