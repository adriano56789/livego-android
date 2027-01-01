package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.MessageIcon
import androidx.compose.foundation.border

data class WebMessageConversation(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val lastMessage: String = "",
    val timestamp: String = "",
    val unreadCount: Int = 0,
    val isOnline: Boolean = false
)

// Réplica de components/MessagesScreen.tsx — lista de conversas de chat.
@Composable
fun MessagesScreen(
    conversations: List<WebMessageConversation> = emptyList(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onSelect: (WebMessageConversation) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Mensagens"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        when {
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            conversations.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MessageIcon(modifier = Modifier.size(48.dp), tint = Color(0xFF6B7280))
                    Text(trRaw("Nenhuma mensagem ainda."), color = Color(0xFF6B7280), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(conversations) { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(c) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            AsyncImage(model = c.avatarUrl, contentDescription = c.name,
                                modifier = Modifier.size(52.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            if (c.isOnline) {
                                Box(Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color.Black, CircleShape))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(c.lastMessage, color = Color(0xFF9CA3AF), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(c.timestamp, color = Color(0xFF6B7280), fontSize = 11.sp)
                            if (c.unreadCount > 0) {
                                Box(Modifier.padding(top = 4.dp).height(18.dp).widthIn(min = 18.dp).clip(CircleShape).background(Color(0xFFDC2626)).padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
                                    Text("${c.unreadCount}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
