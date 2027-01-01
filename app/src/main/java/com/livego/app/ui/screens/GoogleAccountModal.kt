package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.LiveGoLogo
import com.livego.app.ui.screens.icons.UserPlusIcon

data class WebGoogleAccount(val id: String = "", val name: String = "", val email: String = "")

// Réplica de components/GoogleAccountModal.tsx
@Composable
fun GoogleAccountModal(
    isOpen: Boolean,
    accounts: List<WebGoogleAccount> = emptyList(),
    isLoading: Boolean = false,
    onAccountSelect: (WebGoogleAccount) -> Unit = {},
    onAddAccount: () -> Unit = {},
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 96.dp)
                .widthIn(max = 384.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiveGoLogo(modifier = Modifier.size(96.dp, 48.dp))
            Spacer(Modifier.height(24.dp))
            Text(trRaw("Escolha uma conta"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Normal)
            Spacer(Modifier.height(8.dp))
            Text(trRaw("para continuar no app LiveGo"), color = Color(0xFFD1D5DB), fontSize = 16.sp)
            Spacer(Modifier.height(24.dp))
            if (isLoading) {
                Box(Modifier.fillMaxWidth().height(192.dp), contentAlignment = Alignment.Center) {
                    LoadingSpinner()
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    accounts.forEach { account ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAccountSelect(account) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val letter = account.name.trim().firstOrNull()?.uppercaseChar() ?: '?'
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(avatarColor(letter)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(letter.toString(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(account.name, color = Color.White, fontSize = 16.sp)
                                Text(account.email, color = Color(0xFFD1D5DB), fontSize = 14.sp)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddAccount() }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            UserPlusIcon(modifier = Modifier.size(24.dp), tint = Color(0xFFD1D5DB))
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(trRaw("Adicionar outra conta"), color = Color.White, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

private fun avatarColor(letter: Char) = when {
    letter == 'A' -> Color(0xFF3B82F6)
    letter == 'R' -> Color(0xFF64748B)
    letter == 'V' -> Color(0xFF881337)
    letter in "BCD" -> Color(0xFFA855F7)
    letter in "EFG" -> Color(0xFF22C55E)
    else -> Color(0xFF6366F1)
}
