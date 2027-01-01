package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import com.livego.app.ui.screens.icons.BellIcon
import com.livego.app.ui.screens.icons.BellOffIcon
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CloseIcon

data class WebNotification(
    val id: String = "",
    val type: String = "system", // live|gift|message|follow|system|pk|...
    val title: String = "",
    val body: String = "",
    val image: String = "",
    val read: Boolean = false,
    val timestamp: String = ""
)

private val NOTIF_CATEGORIES get() = listOf(
    "all" to trRaw("Todas"), "live" to trRaw("Lives"), "social" to trRaw("Sociais"), "system" to trRaw("Sistema")
)
private val CATEGORY_MAP = mapOf(
    "live" to setOf("live", "stream", "pk"),
    "social" to setOf("follow", "friend", "message", "gift"),
    "system" to setOf("system", "payment", "security")
)

// Réplica de components/NotificationCenter.tsx — tela cheia #0e0e0e, acentos dourado #d0ae69.
@Composable
fun NotificationCenter(
    notifications: List<WebNotification> = emptyList(),
    isLoading: Boolean = false,
    showPermissionBanner: Boolean = false,
    permissionDenied: Boolean = false,
    onClose: () -> Unit = {},
    onNotificationClick: (WebNotification) -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onEnableNotifications: () -> Unit = {},
    onDismissPermission: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeCategory by remember { mutableStateOf("all") }
    val unreadCount = notifications.count { !it.read }
    val filtered = notifications.filter {
        activeCategory == "all" || CATEGORY_MAP[activeCategory]?.contains(it.type) == true
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0E0E0E))) {
        // header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp).padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clickable { onClose() }.padding(4.dp)) {
                    BackIcon(modifier = Modifier.size(24.dp), tint = Color.White.copy(alpha = 0.7f))
                }
                Spacer(Modifier.width(12.dp))
                Text(trRaw("Notificações"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFE1593C)).padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("$unreadCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (unreadCount > 0) {
                Text(trRaw("Marcar como lidas"), color = Color(0xFFD0AE69), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onMarkAllRead() })
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.05f)))

        // banner de permissão
        if (showPermissionBanner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF18181B).copy(alpha = 0.8f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFD0AE69).copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    BellIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFD0AE69))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(trRaw("Ative as notificações"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(trRaw("Receba alertas de lives, presentes e mensagens"), color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFD0AE69)).clickable { onEnableNotifications() }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(trRaw("Ativar"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.clickable { onDismissPermission() }.padding(4.dp)) {
                    CloseIcon(modifier = Modifier.size(16.dp), tint = Color.White.copy(alpha = 0.4f))
                }
            }
        }
        if (permissionDenied) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF7F1D1D).copy(alpha = 0.2f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BellOffIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFF87171))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(trRaw("Notificações bloqueadas"), color = Color(0xFFFCA5A5), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(trRaw("Ative nas configurações do dispositivo"), color = Color(0xFFFCA5A5).copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }

        // tabs de categoria
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NOTIF_CATEGORIES.forEach { (key, label) ->
                val isActive = activeCategory == key
                val count = if (key == "all") unreadCount
                else notifications.count { !it.read && CATEGORY_MAP[key]?.contains(it.type) == true }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isActive) Color(0xFFD0AE69) else Color.White.copy(alpha = 0.05f))
                        .clickable { activeCategory = key }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, color = if (isActive) Color.Black else Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    if (count > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text("$count", color = if (isActive) Color.Black.copy(alpha = 0.2f) else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(CircleShape).background(if (isActive) Color.Black.copy(alpha = 0.2f) else Color(0xFFE1593C)).padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
            }
        }

        // lista
        when {
            isLoading -> Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                androidx.compose.material3.CircularProgressIndicator(color = Color(0xFFD0AE69), modifier = Modifier.size(32.dp), strokeWidth = 2.dp)
                Text(trRaw("Carregando..."), color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
            }
            filtered.isEmpty() -> Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                    BellIcon(modifier = Modifier.size(32.dp), tint = Color.White.copy(alpha = 0.2f))
                }
                Text(trRaw("Nenhuma notificação ainda"), color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(filtered) { n ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotificationClick(n) }
                            .background(if (!n.read) Color.White.copy(alpha = 0.02f) else Color.Transparent)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box {
                            if (n.image.isNotEmpty()) {
                                AsyncImage(model = n.image, contentDescription = null,
                                    modifier = Modifier.size(44.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            } else {
                                Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1F2937)), contentAlignment = Alignment.Center) {
                                    Text("🔔", fontSize = 18.sp)
                                }
                            }
                            if (!n.read) {
                                Box(Modifier.align(Alignment.TopEnd).size(10.dp).clip(CircleShape).background(Color(0xFFE1593C)).border(2.dp, Color(0xFF0E0E0E), CircleShape))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title, color = if (!n.read) Color.White else Color.White.copy(alpha = 0.7f), fontSize = 14.sp,
                                fontWeight = if (!n.read) FontWeight.Medium else FontWeight.Normal, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (n.body.isNotEmpty()) {
                                Text(n.body, color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                            }
                            if (n.timestamp.isNotEmpty()) {
                                Text(n.timestamp, color = Color.White.copy(alpha = 0.25f), fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Color.White.copy(alpha = 0.05f)))
                }
            }
        }
    }
}
