package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.ui.screens.icons.BackIcon
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ProfileVisitor(
    val id: String,
    val name: String,
    val identification: String = "",
    val avatarUrl: String = "",
    val visitTimestamp: Any? = null,
)

@Composable
fun VisitorsScreen(
    initialVisitors: List<ProfileVisitor>? = null,
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onViewProfile: ((ProfileVisitor) -> Unit)? = null,
    onClear: () -> Unit = {},
    modifier: Modifier = Modifier,
    userId: String = "",
    onOpenUser: (String) -> Unit = {},
) {
    val currentUser by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()
    val requestedUserId = userId.takeIf { it.isNotBlank() } ?: currentUser?.id.orEmpty()
    var visitors by remember { mutableStateOf(initialVisitors.orEmpty()) }
    var loading by remember { mutableStateOf(initialVisitors == null) }
    var clearing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(requestedUserId, initialVisitors) {
        if (initialVisitors != null) {
            visitors = initialVisitors
            loading = false
            return@LaunchedEffect
        }
        if (requestedUserId.isBlank()) {
            error = trRaw("Faça login para carregar os visitantes.")
            loading = false
            return@LaunchedEffect
        }

        loading = true
        error = null
        try {
            visitors = ApiClient.api.getVisitorsList(requestedUserId)
                .asSequence()
                .filter(::isValidVisitor)
                .map(::toProfileVisitor)
                .toList()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Não foi possível carregar os visitantes."
        } finally {
            loading = false
        }
    }

    fun clearVisitors() {
        if (requestedUserId.isBlank() || clearing) return
        clearing = true
        error = null
        statusMessage = null
        scope.launch {
            try {
                val response = ApiClient.api.clearVisitors(requestedUserId)
                check(response["success"] != false) {
                    response["error"]?.toString() ?: trRaw("Não foi possível limpar os visitantes.")
                }
                visitors = emptyList()
                statusMessage = "Visitantes limpos."
                onClear()
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível limpar os visitantes.")
            } finally {
                clearing = false
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Color.Black).statusBarsPadding()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart).size(44.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                BackIcon(modifier = Modifier.size(20.dp))
            }
            Text(
                trRaw("Visitantes"),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                modifier = Modifier.align(Alignment.Center),
            )
            Box(
                modifier = Modifier.align(Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.3f), Color.White.copy(alpha = 0.15f)),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable(enabled = !clearing) { clearVisitors() }
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Text(
                    if (clearing) trRaw("Limpando...") else trRaw("Limpar"),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        error?.let {
            Text(
                it,
                color = Color(0xFFFFB4AB),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        statusMessage?.let {
            Text(
                it,
                color = Color(0xFF86EFAC),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            when {
                isLoading || loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { LoadingSpinner() }
                visitors.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        trRaw("Nenhum visitante recente"),
                        color = Color(0xFF6B7280),
                        fontSize = 14.sp,
                    )
                }
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().padding(top = 8.dp, bottom = 32.dp),
                ) {
                    items(
                        items = visitors,
                        key = { "${it.id}-${it.visitTimestamp}" },
                    ) { visitor ->
                        VisitorItem(visitor) {
                            onViewProfile?.invoke(visitor) ?: onOpenUser(visitor.id)
                        }
                    }
                }
            }
        }
    }
}

private fun isValidVisitor(user: User): Boolean =
    user.id.isNotBlank() &&
        user.name.isNotBlank() &&
        user.identification.isNotBlank() &&
        !user.visitTimestamp.isNullOrBlank()

private fun toProfileVisitor(user: User) = ProfileVisitor(
    id = user.id,
    name = user.name,
    identification = user.identification,
    avatarUrl = user.avatarUrl?.takeIf { it.isNotBlank() } ?: user.avatar.orEmpty(),
    visitTimestamp = user.visitTimestamp,
)

@Composable
private fun VisitorItem(visitor: ProfileVisitor, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(78.dp).clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.1f)),
                        ),
                    )
                    .shadow(20.dp, CircleShape, ambientColor = Color.White.copy(alpha = 0.22f))
                    .padding(1.5.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                        .background(Color.Black)
                        .border(2.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .padding(2.5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (visitor.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = visitor.avatarUrl,
                            contentDescription = visitor.name,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Box(
                            Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF4B5563)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("?", color = Color.White, fontSize = 24.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    visitor.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    trRaw("Identificação: ${visitor.id.ifBlank { visitor.name }}"),
                    color = Color(0xFF8E8E93),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
        }
        Text(
            formatVisitorTime(visitor.visitTimestamp),
            color = Color(0xFF8E8E93),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp),
        )
    }
}

private fun formatVisitorTime(timestamp: Any?): String {
    val date = parseVisitorDate(timestamp) ?: return ""
    val now = Date()
    val dayFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    if (dayFormat.format(date) == dayFormat.format(now)) return trRaw("Hoje, $time")

    val yesterday = Date(now.time - 86_400_000L)
    if (dayFormat.format(date) == dayFormat.format(yesterday)) return trRaw("Ontem, $time")
    return "${SimpleDateFormat(trRaw("d MMM"), Locale.getDefault()).format(date)}, $time"
}

private fun parseVisitorDate(timestamp: Any?): Date? {
    if (timestamp is Number) return Date(timestamp.toLong())
    val value = timestamp?.toString()?.trim().orEmpty()
    if (value.isEmpty()) return null
    value.toLongOrNull()?.let { return Date(it) }
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        trRaw("yyyy-MM-dd HH:mm:ss"),
    )
    return patterns.firstNotNullOfOrNull { pattern ->
        runCatching { SimpleDateFormat(pattern, Locale.getDefault()).parse(value) }.getOrNull()
    }
}
