package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.BlockIcon

// Réplica de components/BlockListScreen.tsx — lista de bloqueados.
data class BlockedUser(val id: String, val name: String, val avatarUrl: String = "")

@Composable
fun BlockListScreen(
    users: List<BlockedUser> = emptyList(),
    isLoading: Boolean = false,
    onClose: () -> Unit = {},
    onUnblockUser: (BlockedUser) -> Unit = {},
    onViewProfile: (BlockedUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // header
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            BackIcon(modifier = Modifier.align(Alignment.CenterStart).size(24.dp).clickable { onClose() })
            Text(trRaw("Lista de Bloqueio"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center))
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF111111))) {
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingSpinner() }
                users.isEmpty() -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        BlockIcon(modifier = Modifier.size(48.dp), tint = Color(0xFF6B7280))
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(trRaw("Nenhum usuário bloqueado"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Você pode bloquear usuários no perfil deles ou em uma live."), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                }
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(users, key = { it.id }) { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onViewProfile(user) }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = user.avatarUrl, contentDescription = user.name,
                                modifier = Modifier.size(56.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(trRaw("ID: ${user.id}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFF374151))
                                    .clickable { onUnblockUser(user) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(trRaw("Desbloquear"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
