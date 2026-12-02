package com.livego.app.ui.pk

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.ui.components.LoadingBox
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Batalha PK — equivalente ao PKBattleScreen.tsx web: placar VS,
 * cronômetro, gifts dos dois lados, botão de "bomba" de presentes.
 */
@Composable
fun PKBattleScreen(pkId: String, onBack: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var nameA by remember { mutableStateOf("Streamer A") }
    var nameB by remember { mutableStateOf("Streamer B") }
    var avatarA by remember { mutableStateOf<String?>(null) }
    var avatarB by remember { mutableStateOf<String?>(null) }
    var scoreA by remember { mutableStateOf(0) }
    var scoreB by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(300) }
    var ended by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pkId) {
        // Carrega estado inicial
        try {
            val res = ApiClient.api.getActivePk(pkId)
            @Suppress("UNCHECKED_CAST")
            val data = res["data"] as? Map<String, Any?> ?: res
            nameA = (data["nameA"] ?: data["streamerA"] ?: "A") as String
            nameB = (data["nameB"] ?: data["streamerB"] ?: "B") as String
            avatarA = data["avatarA"] as? String
            avatarB = data["avatarB"] as? String
            scoreA = (data["scoreA"] as? Number)?.toInt() ?: 0
            scoreB = (data["scoreB"] as? Number)?.toInt() ?: 0
            timeLeft = (data["timeLeft"] as? Number)?.toInt() ?: 300
        } catch (_: Exception) {}
        loading = false

        // Polling do placar
        while (!ended) {
            delay(3000)
            try {
                val res = ApiClient.api.getActivePk(pkId)
                @Suppress("UNCHECKED_CAST")
                val data = res["data"] as? Map<String, Any?> ?: res
                scoreA = (data["scoreA"] as? Number)?.toInt() ?: scoreA
                scoreB = (data["scoreB"] as? Number)?.toInt() ?: scoreB
                timeLeft = (data["timeLeft"] as? Number)?.toInt() ?: timeLeft
                if (data["active"] as? Boolean == false || data["ended"] as? Boolean == true) {
                    ended = true
                    winner = if (scoreA > scoreB) nameA else if (scoreB > scoreA) nameB else "Empate"
                }
            } catch (_: Exception) {}
            if (timeLeft <= 0) {
                ended = true
                winner = if (scoreA > scoreB) nameA else if (scoreB > scoreA) nameB else "Empate"
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
                }
                Text("Batalha PK", color = Color.White, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center)
                Spacer(Modifier.size(48.dp))
            }

            if (loading) {
                LoadingBox(Modifier.weight(1f))
            } else {
                // VS central
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Lado A
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(avatarA, nameA, size = 80.dp,
                            modifier = Modifier.then(
                                if (scoreA > scoreB) Modifier.clip(CircleShape)
                                    .background(Color(0x40FF2D85)).padding(4.dp)
                                else Modifier))
                        Text(nameA, color = Color.White, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("$scoreA", color = Color(0xFFFF2D85), fontSize = 36.sp,
                            fontWeight = FontWeight.Black)
                    }

                    Spacer(Modifier.height(24.dp))

                    // VS + timer
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(56.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFFF2D85), Color(0xFF38BDF8)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("VS", color = Color.White, fontSize = 20.sp,
                                fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${timeLeft / 60}:${String.format("%02d", timeLeft % 60)}",
                            color = if (timeLeft <= 30) Color(0xFFEF4444) else Color.White,
                            fontSize = 22.sp, fontWeight = FontWeight.Black,
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Lado B
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UserAvatarUrl(avatarB, nameB, size = 80.dp,
                            modifier = Modifier.then(
                                if (scoreB > scoreA) Modifier.clip(CircleShape)
                                    .background(Color(0x4038BDF8)).padding(4.dp)
                                else Modifier))
                        Text(nameB, color = Color.White, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("$scoreB", color = Color(0xFF38BDF8), fontSize = 36.sp,
                            fontWeight = FontWeight.Black)
                    }
                }

                // Barra de progresso do placar
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
                        .height(8.dp).clip(RoundedCornerShape(4.dp)),
                ) {
                    val total = (scoreA + scoreB).coerceAtLeast(1)
                    Box(Modifier.weight(scoreA.toFloat() / total).fillMaxHeight()
                        .background(Color(0xFFFF2D85)))
                    Box(Modifier.weight(scoreB.toFloat() / total).fillMaxHeight()
                        .background(Color(0xFF38BDF8)))
                }
            }
        }

        // Resultado final
        if (ended && winner != null) {
            Column(
                Modifier.fillMaxSize().background(Color(0xDD000000))
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("🏆", fontSize = 56.sp)
                Spacer(Modifier.height(16.dp))
                Text("Batalha encerrada!", color = Color.White, fontSize = 22.sp,
                    fontWeight = FontWeight.Black)
                Text("Vencedor: $winner", color = Color(0xFFFBBF24), fontSize = 18.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                ) { Text("Fechar", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
