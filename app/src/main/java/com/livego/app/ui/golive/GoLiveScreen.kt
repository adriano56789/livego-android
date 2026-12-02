package com.livego.app.ui.golive

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.livego.app.beauty.BeautySession
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Tela "Iniciar Transmissão" — equivalente ao GoLiveScreen.tsx do web.
 * Configura título/categoria/sala privada → POST /api/streams → publish.
 * (Preview de câmera + efeitos de beleza: módulo beauty/ — próxima etapa.)
 */
@Composable
fun GoLiveScreen(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("popular") }
    var isPrivate by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var createdStreamId by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "popular" to "Popular", "music" to "Música", "dance" to "Dança",
        "chat" to "Chat", "game" to "Games", "other" to "Outro",
    )

    val context = LocalContext.current
    var beautySession by remember { mutableStateOf<BeautySession?>(null) }
    var cameraGranted by remember { mutableStateOf(false) }
    var beautyError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        cameraGranted = grants[android.Manifest.permission.CAMERA] == true
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(android.Manifest.permission.CAMERA, android.Manifest.permission.RECORD_AUDIO)
        )
    }

    DisposableEffect(Unit) {
        onDispose { beautySession?.release() }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        // Topo
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary)
            }
            Text("Iniciar Transmissão", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        // Prévia ao vivo com efeitos de beleza (câmera GL + XMagic + painel)
        if (cameraGranted) {
            AndroidView(
                factory = { ctx ->
                    BeautySession(ctx).also { session ->
                        beautySession = session
                    }.root
                },
                modifier = Modifier.fillMaxWidth().height(300.dp),
            )
            LaunchedEffect(beautySession?.ready) {
                if (beautySession?.ready == true) beautySession?.start()
                beautyError = beautySession?.error
            }
            beautyError?.let {
                Text(it, color = Color(0xFFEF4444), fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp))
            }
        } else {
            Box(
                Modifier.fillMaxWidth().height(160.dp)
                    .background(BgCard, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("Permita o acesso à câmera para ver a prévia", color = TextSecondary, fontSize = 12.sp)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(60) },
                label = { Text("Adicione um título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Text("Categoria", color = TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.take(3).forEach { (code, label) ->
                    FilterChip(
                        selected = category == code,
                        onClick = { category = code },
                        label = { Text(label, fontSize = 11.sp) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.drop(3).forEach { (code, label) ->
                    FilterChip(
                        selected = category == code,
                        onClick = { category = code },
                        label = { Text(label, fontSize = 11.sp) },
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sala Privada 🔒", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Só entra quem tem permissão", color = TextSecondary, fontSize = 11.sp)
                }
                Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
            }

            if (isPrivate) {
                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                    label = { Text("Taxa de entrada (diamantes)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            error?.let { Text(it, color = Color(0xFFEF4444), fontSize = 12.sp) }

            if (createdStreamId != null) {
                Text(
                    "Live criada! ID: $createdStreamId",
                    color = AccentCyan, fontSize = 13.sp,
                    modifier = Modifier.background(BgCard, RoundedCornerShape(10.dp)).padding(10.dp),
                )
            }
        }

        // Botão iniciar
        Button(
            onClick = {
                val uid = user?.id
                if (uid.isNullOrEmpty()) { error = "Faça login para transmitir"; return@Button }
                loading = true
                error = null
                scope.launch {
                    try {
                        val streamKey = "stream_${System.currentTimeMillis()}"
                        val res = ApiClient.api.createStream(mapOf(
                            "name" to (title.ifBlank { "Live de ${user?.name ?: "host"}" }),
                            "message" to "",
                            "category" to category,
                            "hostId" to uid,
                            "streamId" to streamKey,
                            "isPrivate" to isPrivate,
                            "entryFee" to (entryFee.toIntOrNull() ?: 0),
                        ))
                        val stream = res["stream"] as? Map<*, *>
                        val sid = (stream?.get("id") ?: stream?.get("streamId") ?: res["streamId"])?.toString()
                        createdStreamId = sid
                        if (sid != null) {
                            runCatching { ApiClient.api.publishStream(sid) }
                        }
                    } catch (e: Exception) {
                        error = "Falha ao criar live: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) {
            Text(if (loading) "Criando..." else "Iniciar Transmissão", fontWeight = FontWeight.Bold)
        }
    }
}
