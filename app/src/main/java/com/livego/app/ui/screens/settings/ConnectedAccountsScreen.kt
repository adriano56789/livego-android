package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon

/** Réplica de components/settings/ConnectedAccountsScreen.tsx — só design. */
data class ConnectedGoogleAccount(
    val id: String = "",
    val email: String = "",
)

@Composable
fun ConnectedAccountsScreen(
    accounts: List<ConnectedGoogleAccount> = emptyList(),
    avatarUrl: String = "",
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onDisconnect: (String) -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        // header
        Box(Modifier.fillMaxWidth().padding(start = 8.dp, top = 32.dp, bottom = 8.dp, end = 24.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clip(CircleShape).clickable { onBack() }, contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
            Text(trRaw("Contas Conectadas"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 44.dp))
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Spacer(Modifier.height(16.dp))
            Text(
                trRaw("Esta é uma conta do Google que você usou para acessar o LiveGo. Você pode desconectar para entrar com outra conta."),
                color = Color(0xFF8E8E93), fontSize = 15.sp, modifier = Modifier.widthIn(max = 315.dp)
            )

            if (isLoading) {
                Spacer(Modifier.height(48.dp))
                Box(Modifier.size(32.dp).clip(CircleShape).border(3.dp, Color(0xFF9333EA), CircleShape))
            } else {
                // cards de conta (o web renderiza um card por conta; fallback = 1 card)
                val list = if (accounts.isEmpty()) listOf(ConnectedGoogleAccount()) else accounts
                list.forEach { account ->
                    Column(
                        Modifier.fillMaxWidth().widthIn(max = 340.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1F1F21), Color(0xFF141416))))
                            .border(1.dp, Color(0xFF2D2D30), RoundedCornerShape(28.dp))
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            // anel cromado duplo
                            Box(
                                Modifier.size(74.dp).clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFA8A8AD), Color(0xFF555559))))
                                    .padding(2.dp)
                            ) {
                                Box(Modifier.fillMaxSize().clip(CircleShape).background(Color.Black).padding(1.5.dp)) {
                                    AsyncImage(model = avatarUrl.ifEmpty { null }, contentDescription = trRaw("Você"), modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                                }
                            }
                            Text(trRaw("Você"), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFB91C1C), Color(0xFF941C1C), Color(0xFF711616))))
                                .clickable { if (account.email.isNotEmpty()) onDisconnect(account.email) else onLogout() }
                                .padding(vertical = 15.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(trRaw("Desconectar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
