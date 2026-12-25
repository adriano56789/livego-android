package com.livego.app.ui.golive

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import coil.compose.AsyncImage
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.Streamer
import com.livego.app.ui.screens.live.BeautyEffectsPanel
import com.livego.app.ui.screens.live.BeautyPanelFromModels
import com.livego.app.ui.theme.*
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Cores fiéis ao web (CategorySelector / StreamToolsPanel / CategoryModal)
private val PillBg = Color(0xCC2A2A2E)      // #2a2a2e/80
private val PillText = Color(0xFFE2E2E2)
private val ToolsPurple = Color(0xFF9747FF)
private val CyanBright = Color(0xFF00E5FF)
private val GlassStrongLocal = Color(0xFF16191F) // opaco para não vazar texto atrás dos modais
private val RowDivider = Color(0x10FFFFFF) // border-[#ffffff10]
private val ResSelectedBg = Color(0x40BD00FF)
private val ResSelectedBorder = Color(0x80BD00FF)

private data class GoLiveCategory(val key: String, val label: String)
private val CATEGORIES = listOf(
    GoLiveCategory("popular", "Popular"),
    GoLiveCategory("followed", "Seguindo"),
    GoLiveCategory("nearby", "Perto"),
    GoLiveCategory("pk", "PK"),
    GoLiveCategory("new", "Novo"),
    GoLiveCategory("voice_chat", "Chat de Voz"),
    GoLiveCategory("dance", "Dança"),
    GoLiveCategory("private", "Privada"),
)

private data class GoLiveRegion(val code: String, val name: String)
private val REGIONS = listOf(
    GoLiveRegion("global", "Global"),
    GoLiveRegion("br", "Brasil"),
    GoLiveRegion("us", "Estados Unidos"),
    GoLiveRegion("pt", "Portugal"),
    GoLiveRegion("es", "Espanha"),
    GoLiveRegion("mx", "México"),
    GoLiveRegion("it", "Itália"),
    GoLiveRegion("fr", "França"),
    GoLiveRegion("de", "Alemanha"),
    GoLiveRegion("gb", "Reino Unido"),
    GoLiveRegion("ca", "Canadá"),
)

private val RESOLUTIONS = listOf("1080p", "720p", "480p", "360p", "auto")

/**
 * "Iniciar Transmissão" — port fiel do GoLiveScreen web:
 * câmera em tela cheia, header com 3 botões glass (câmera / ocultar UI / fechar),
 * StreamConfigForm (capa + título + descrição + Salvar), CategorySelector
 * (categoria + região), StreamToolsPanel (manual, beleza, resolução, PK,
 * sala privada + taxa, sala de voz) e botão verde/ciano no rodapé.
 */
@Composable
fun GoLiveScreen(
    onClose: () -> Unit,
    onOpenStream: (Streamer) -> Unit = {},
    onOpenVoiceRoom: (String) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    val gson = remember { Gson() }

    // ── Estado do formulário (useStreamManager web) ──────────────
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var coverUrl by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf("popular") }
    var selectedRegion by remember { mutableStateOf(user?.country?.lowercase() ?: "global") }
    var isPrivate by remember { mutableStateOf(false) }
    var entryFee by remember { mutableStateOf(0) }
    var isVoiceRoom by remember { mutableStateOf(false) }
    var pkEnabled by remember { mutableStateOf(true) }

    // ── Estado de UI ─────────────────────────────────────────────
    var isUiVisible by remember { mutableStateOf(true) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showRegionSheet by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    var showBeautyPanel by remember { mutableStateOf(false) }
    var resOpen by remember { mutableStateOf(false) }
    var currentRes by remember { mutableStateOf("720p") }
    var savingFee by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    // Draft da live (pré-criado no backend, como o web faz 1,5s após abrir)
    var draftStreamId by remember { mutableStateOf<String?>(null) }
    var draftStreamer by remember { mutableStateOf<Streamer?>(null) }
    var draftPrefetchDone by remember { mutableStateOf(false) }

    // ── Câmera / beleza ──────────────────────────────────────────
    val context = androidx.compose.ui.platform.LocalContext.current
    var cameraPerm by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    var microphonePerm by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        cameraPerm = grants[android.Manifest.permission.CAMERA] == true
        microphonePerm = grants[android.Manifest.permission.RECORD_AUDIO] == true
        cameraError = if (cameraPerm && microphonePerm) null
            else "Permita o acesso à câmera e ao microfone para transmitir."
    }
    LaunchedEffect(Unit) {
        if (!cameraPerm || !microphonePerm) {
            permissionLauncher.launch(
                arrayOf(android.Manifest.permission.CAMERA, android.Manifest.permission.RECORD_AUDIO)
            )
        }
    }
    // Câmera crua via CameraX — mesmo fluxo do web (getUserMedia → <video>).
    // O painel de beleza próprio do LiveGo entra aqui depois (sem SDK pago).
    val lifecycleOwner = LocalLifecycleOwner.current
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_FRONT) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var previewViewReady by remember { mutableStateOf(false) }
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    DisposableEffect(Unit) {
        onDispose { cameraProvider?.unbindAll() }
    }
    LaunchedEffect(cameraPerm, lensFacing, previewViewReady) {
        if (!cameraPerm || !previewViewReady) return@LaunchedEffect
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                provider.unbindAll()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.Builder().requireLensFacing(lensFacing).build(),
                    preview,
                )
            } catch (e: Exception) {
                cameraError = "Não foi possível iniciar a câmera: ${e.message ?: "erro desconhecido"}"
                android.util.Log.e("GoLive", "Falha ao iniciar a prévia da câmera", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Resolução preferida da câmera — lida do banco como o web (beauty settings)
    LaunchedEffect(user?.id) {
        user?.id?.let { uid ->
            try {
                val saved = ApiClient.api.getBeautySettings(uid)
                val res = (saved["cameraResolution"] ?: saved["data"]
                    ?.let { d -> (d as? Map<*, *>)?.get("cameraResolution") })?.toString()
                if (res in RESOLUTIONS) currentRes = res!!
            } catch (_: Exception) {}
        }
    }

    fun showToast(msg: String) {
        toast = msg
        scope.launch { delay(3000); if (toast == msg) toast = null }
    }

    /** Cria o draft no backend (POST /api/streams) se ainda não existir. */
    suspend fun ensureDraft(): String? {
        draftStreamId?.let { return it }
        val uid = user?.id?.takeIf { it.isNotBlank() } ?: return null
        val realHostName = user?.name?.takeIf { it.isNotBlank() } ?: user?.username?.takeIf { it.isNotBlank() } ?: uid
        return try {
            val res = ApiClient.api.createStream(mapOf(
                // web (useStreamManager): envia userId + tags — o backend usa o
                // userId para vincular o draft ao host e gerar a streamKey/URLs.
                "userId" to uid,
                "name" to title.ifBlank { "Live de $realHostName" },
                "message" to description,
                "category" to selectedCategory,
                "tags" to listOf(selectedCategory),
                "hostId" to uid,
                "hostName" to realHostName,
                "hostAvatar" to (user?.avatarUrl ?: ""),
                "isPrivate" to isPrivate,
                "entryFee" to entryFee,
            ))
            check(res["success"] == true) {
                res["error"]?.toString() ?: "O servidor não conseguiu preparar a transmissão."
            }
            val stream = res["stream"] as? Map<*, *> ?: res
            val id = stream["id"]?.toString()?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("O servidor não retornou o ID da transmissão.")
            val data = stream
            draftStreamId = id
            draftStreamer = gson.fromJson(gson.toJson(data), Streamer::class.java)
                .copy(id = id, hostId = data["hostId"]?.toString() ?: uid)
            error = null
            id
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            error = e.message ?: "Não foi possível preparar a transmissão."
            android.util.Log.e("GoLive", "Falha ao criar o draft da transmissão", e)
            null
        }
    }

    /** Persiste título, descrição, categoria, privacidade e taxa — POST /api/streams/{id}/save */
    suspend fun persistPrivacy(): Boolean {
        val id = ensureDraft() ?: return false
        return try {
            val body = mutableMapOf<String, Any?>(
                "isPrivate" to isPrivate,
                "entryFee" to entryFee,
                "message" to description,
                "description" to description,
                "category" to selectedCategory,
                "country" to selectedRegion,
            )
            if (title.isNotBlank()) {
                body["name"] = title
                body["title"] = title
            }
            val res = ApiClient.api.saveStream(id, body)
            val updated = res["stream"] as? Map<*, *>
            if (res["success"] == true && updated != null) {
                draftStreamer = (draftStreamer ?: Streamer()).copy(
                    name = updated["name"]?.toString() ?: draftStreamer?.name ?: "",
                    title = updated["title"]?.toString() ?: draftStreamer?.title,
                    message = updated["message"]?.toString() ?: draftStreamer?.message,
                )
            }
            res["success"] == true || res.containsKey("stream")
        } catch (_: Exception) { false }
    }

    // Seleção de capa — equivalente ao <input type="file"> do web
    val coverPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val sid = ensureDraft()
                    if (sid == null) {
                        error = "Falha ao preparar transmissão. Tente novamente."; return@launch
                    }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes == null || bytes.isEmpty()) {
                        error = "Não foi possível ler a imagem."; return@launch
                    }
                    val mime = (context.contentResolver.getType(uri) ?: "image/jpeg")
                        .toMediaTypeOrNull() ?: "image/jpeg".toMediaType()
                    val part = okhttp3.MultipartBody.Part.createFormData(
                        "cover", "cover.jpg", bytes.toRequestBody(mime)
                    )
                    val res = ApiClient.api.uploadStreamCoverFile(sid, part)
                    if (res["success"] == true) {
                        val stream = res["stream"] as? Map<*, *>
                        coverUrl = (res["coverUrl"] ?: stream?.get("coverUrl")
                            ?: stream?.get("cover"))?.toString()
                        showToast("Capa da live atualizada!")
                    } else {
                        error = "Falha ao enviar a capa."
                    }
                } catch (e: Exception) {
                    error = "Falha ao enviar a capa: ${e.message}"
                }
            }
        }
    }

    // Pré-criação do draft (web: 1,5s após abrir, se não for sala de voz)
    LaunchedEffect(Unit) {
        delay(1500)
        if (!draftPrefetchDone && !isVoiceRoom) {
            draftPrefetchDone = true
            ensureDraft()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // ===== Preview da câmera em tela cheia =====
        if (cameraPerm) {
            AndroidView(
                factory = {
                    previewViewReady = true
                    previewView
                },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFF111111)), contentAlignment = Alignment.Center) {
                Text("Permita o acesso à câmera para ver a prévia", color = Color(0xFFA0A6A4), fontSize = 13.sp)
            }
        }
        cameraError?.let {
            Text(
                it,
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(16.dp),
            )
        }
        error?.let {
            Text(
                it,
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xE67F1D1D))
                    .padding(16.dp),
            )
        }

        // Toque em qualquer lugar (exceto rodapé) restaura a UI (web: cameraPreview.showUi no backdrop)
        if (!isUiVisible) {
            Box(Modifier.fillMaxSize().padding(bottom = 90.dp).clickable { isUiVisible = true })
        }

        // ===== Conteúdo (visível quando isUiVisible) =====
        if (isUiVisible) {
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // ── StreamConfigForm: capa + título + descrição + Salvar ──
                Row(verticalAlignment = Alignment.Top) {
                    // Botão de capa 64×64 — abre seletor de imagem e faz upload (web: file input)
                    Box(
                        Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC1F1F1F))
                            .clickable { coverPicker.launch("image/*") },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (coverUrl != null) {
                            AsyncImage(
                                model = coverUrl, contentDescription = "Capa da live",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("+", color = Color(0xFFB0B0B0), fontSize = 24.sp,
                                    fontWeight = FontWeight.Light)
                                Text("Adicionar Capa", color = Color(0xFFB0B0B0),
                                    fontSize = 10.sp, maxLines = 2,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        // Título — bold, borda inferior
                        androidx.compose.foundation.text.BasicTextField(
                            value = title,
                            onValueChange = { title = it.take(80) },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White, fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
                                .border(0.dp, Color.Transparent)
                                .padding(vertical = 4.dp),
                            decorationBox = { inner ->
                                Box {
                                    if (title.isEmpty()) {
                                        Text("Adicione um título", color = Color(0xFF8A8894),
                                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                    inner()
                                }
                            },
                        )
                        Spacer(Modifier.height(8.dp))
                        // Descrição — borda inferior
                        androidx.compose.foundation.text.BasicTextField(
                            value = description,
                            onValueChange = { description = it.take(200) },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White, fontSize = 14.sp,
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            decorationBox = { inner ->
                                Box {
                                    if (description.isEmpty()) {
                                        Text("Adicione uma descrição", color = Color(0xFF8A8894),
                                            fontSize = 14.sp)
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // Botão Salvar (cinza, pill)
                    Box(
                        Modifier.align(Alignment.Bottom).clip(RoundedCornerShape(999.dp))
                            .background(Color(0xCC4B5563))
                            .clickable {
                                scope.launch {
                                    if (ensureDraft() != null) {
                                        persistPrivacy()
                                        showToast("Configuração salva")
                                    }
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                    ) {
                        Text("Salvar", color = Color.Black, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium)
                    }
                }

                // ── CategorySelector: pílulas categoria + região ──
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(PillBg)
                            .clickable { showCategorySheet = true }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(
                            CATEGORIES.firstOrNull { it.key == selectedCategory }?.label ?: "Popular",
                            color = PillText, fontSize = 13.sp,
                        )
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(PillBg)
                            .clickable { showRegionSheet = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RegionFlag(selectedRegion, 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                REGIONS.firstOrNull { it.code == selectedRegion }?.name ?: "Global",
                                color = PillText, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            Icon(Icons.Default.ExpandMore, null, tint = PillText,
                                modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // ── StreamToolsPanel: card glass-strong ──
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassStrongLocal)
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        "Configurações da Live", color = Color.White,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))

                    // Manual de Transmissão
                    ToolRow(icon = "📖", label = "Manual de Transmissão ao Vivo") {
                        showManual = true
                    }
                    // Efeitos de Beleza → mesmo painel de retouch do web
                    // (components/GoLiveScreen.tsx: onOpenBeautyPanel).
                    ToolRow(icon = "✨", label = "Efeitos de Beleza") {
                        showBeautyPanel = true
                    }
                    // Resolução da Câmera (expansível)
                    ToolRow(
                        icon = "📷", label = "Resolução da Câmera",
                        trailing = {
                            Text(currentRes, color = CyanBright, fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold)
                        },
                    ) {
                        resOpen = !resOpen
                    }
                    if (resOpen) {
                        RESOLUTIONS.forEach { res ->
                            val sel = currentRes == res
                            Box(
                                Modifier.fillMaxWidth()
                                    .padding(start = 32.dp, top = 2.dp, bottom = 2.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) ResSelectedBg else Color.Transparent)
                                    .border(
                                        if (sel) 1.dp else 0.dp,
                                        if (sel) ResSelectedBorder else Color.Transparent,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        currentRes = res
                                        resOpen = false
                                        scope.launch {
                                            try {
                                                user?.id?.let {
                                                    ApiClient.api.setVideoQualityResolution(
                                                        it, mapOf("resolution" to res)
                                                    )
                                                }
                                                showToast("Resolução da câmera alterada para $res")
                                            } catch (_: Exception) {}
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    res.uppercase(),
                                    color = if (sel) Color.White else Color(0xFFD1D5DB),
                                    fontSize = 13.sp,
                                    fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    // Batalha PK (toggle visual — igual web)
                    ToolToggleRow(
                        badge = "PK", label = "Batalha PK",
                        checked = pkEnabled,
                        onCheckedChange = { pkEnabled = it },
                        checkedColor = ToolsPurple,
                    )
                    // Sala Privada
                    ToolToggleRow(
                        icon = "🔒", label = "Sala Privada",
                        checked = isPrivate,
                        onCheckedChange = { v ->
                            isPrivate = v
                            if (!v) entryFee = 0
                            scope.launch { persistPrivacy() }
                        },
                        checkedColor = ToolsPurple,
                    )
                    // Taxa de entrada (só quando privada)
                    if (isPrivate) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("💎", fontSize = 18.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Taxa de Entrada", color = PillText,
                                    fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("Cobrar diamantes para entrar", color = Color(0xFF6B7280),
                                    fontSize = 11.sp)
                            }
                            OutlinedTextField(
                                value = if (entryFee > 0) entryFee.toString() else "",
                                onValueChange = { entryFee = it.filter(Char::isDigit).toIntOrNull() ?: 0 },
                                placeholder = { Text("0", color = Color(0xFF6B7280), fontSize = 14.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(72.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = PillText, fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ToolsPurple,
                                    unfocusedBorderColor = Color(0x15FFFFFF),
                                    focusedContainerColor = Color(0xFF2A2A2E),
                                    unfocusedContainerColor = Color(0xFF2A2A2E),
                                    cursorColor = ToolsPurple,
                                ),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("💎", fontSize = 12.sp)
                            Spacer(Modifier.width(6.dp))
                            // Botão salvar 💾
                            Box(
                                Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (savingFee) ToolsPurple.copy(alpha = 0.3f) else ToolsPurple.copy(alpha = 0.2f))
                                    .clickable(enabled = !savingFee) {
                                        savingFee = true
                                        scope.launch {
                                            val ok = persistPrivacy()
                                            showToast(
                                                if (ok) {
                                                    if (entryFee > 0)
                                                        "💾 Taxa salva: ${entryFee}💎 para entrar na sala privada!"
                                                    else "💾 Taxa removida — entrada gratuita."
                                                } else "Erro ao salvar a taxa. Tente novamente."
                                            )
                                            savingFee = false
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (savingFee) "⏳" else "💾", fontSize = 14.sp)
                            }
                        }
                    }
                    // Sala de Voz
                    ToolToggleRow(
                        icon = "🎙️", label = "Sala de Voz",
                        checked = isVoiceRoom,
                        onCheckedChange = {
                            isVoiceRoom = it
                            if (it) draftPrefetchDone = true // web: voz não pré-cria draft
                        },
                        checkedColor = CyanBright,
                        subtitle = "Converse por voz com avatar",
                    )
                }

                toast?.let {
                    Text(it, color = CyanBright, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)).background(Color(0x261A1D1F))
                            .padding(10.dp))
                }
            }
        }

        // ===== Rodapé: botão Iniciar (sempre visível) =====
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(16.dp),
        ) {
                Button(
                    onClick = {
                        val uid = user?.id
                        if (uid.isNullOrEmpty()) {
                            showToast("Faça login para transmitir"); return@Button
                        }
                        loading = true
                        scope.launch {
                            try {
                                if (!cameraPerm || !microphonePerm) {
                                    cameraError = "Permita o acesso à câmera e ao microfone para transmitir."
                                    permissionLauncher.launch(
                                        arrayOf(android.Manifest.permission.CAMERA, android.Manifest.permission.RECORD_AUDIO)
                                    )
                                    return@launch
                                }
                                if (isVoiceRoom) {
                                    val res = ApiClient.api.createVoiceRoom(mapOf(
                                        "hostId" to uid,
                                        "name" to title.ifBlank { "Sala de ${user?.name ?: "host"}" },
                                        "category" to "voice_chat",
                                        "minLevelToSpeak" to 1,
                                        "isPrivate" to isPrivate,
                                        "entryFee" to entryFee,
                                    ))
                                    val room = res["room"] as? Map<*, *>
                                    val roomId = (room?.get("roomId") ?: room?.get("id")
                                        ?: res["roomId"])?.toString()
                                    if (res["success"] == true && roomId != null) {
                                        cameraProvider?.unbindAll()
                                        onOpenVoiceRoom(roomId)
                                    } else {
                                        showToast("Falha ao criar sala de voz.")
                                    }
                                } else {
                                    val sid = ensureDraft()
                                    if (sid == null) {
                                        showToast("Falha ao preparar transmissão. Tente novamente.")
                                    } else {
                                        // Grava título/descrição/categoria atuais antes de ativar a live
                                        persistPrivacy()
                                        val publishResponse = ApiClient.api.publishStream(sid)
                                        if (publishResponse.containsKey("success") &&
                                            publishResponse["success"] != true) {
                                            throw IllegalStateException(
                                                publishResponse["error"]?.toString()
                                                    ?: "O servidor não ativou a transmissão."
                                            )
                                        }
                                        // O /publish devolve o stream atualizado; a
                                        // streamKey vem daí (monta a URL WHIP/WHEP).
                                        (publishResponse["stream"] as? Map<*, *>)?.let { published ->
                                            val upd = gson.fromJson(gson.toJson(published), Streamer::class.java)
                                            val cur = draftStreamer ?: Streamer()
                                            draftStreamer = cur.copy(
                                                streamId = upd.streamId?.takeIf { it.isNotBlank() } ?: cur.streamId,
                                                streamKey = upd.streamKey?.takeIf { it.isNotBlank() } ?: cur.streamKey,
                                            )
                                        }
                                        val draft = draftStreamer ?: Streamer()
                                        val realHostName = user?.name?.takeIf { it.isNotBlank() } ?: user?.username?.takeIf { it.isNotBlank() } ?: uid
                                        cameraProvider?.unbindAll()
                                        onOpenStream(draft.copy(
                                            id = sid,
                                            streamId = draft.streamId?.takeIf { it.isNotBlank() } ?: sid,
                                            streamKey = draft.streamKey?.takeIf { it.isNotBlank() }
                                                ?: draft.streamId?.takeIf { it.isNotBlank() }
                                                ?: "stream_$uid",
                                            name = title.ifBlank {
                                                draft.name.ifBlank { "Live de $realHostName" }
                                            },
                                            avatar = user?.avatarUrl ?: draft.avatar,
                                            coverUrl = coverUrl ?: draft.coverUrl,
                                            title = title.ifBlank { draft.title },
                                            message = description.ifBlank { draft.message },
                                            category = selectedCategory,
                                            hostId = draft.hostId?.takeIf { it.isNotBlank() } ?: uid,
                                            country = selectedRegion,
                                            isLive = true,
                                            isPrivate = isPrivate,
                                            entryFee = entryFee,
                                            streamStatus = "active",
                                        ))
                                    }
                                }
                            } catch (e: Exception) {
                                showToast("Erro ao iniciar: ${e.message}")
                            } finally {
                                loading = false
                            }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVoiceRoom) Color(0xFF0891B2) else Color(0xFF22C55E),
                    ),
                ) {
                    Text(
                        when {
                            loading -> "Criando..."
                            isVoiceRoom -> "Entrar na Sala"
                            else -> "Iniciar Transmissão"
                        },
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    )
                }
            }

        // ===== Header: 3 botões glass no topo direito (web: switch cam / hide UI / close) =====
        // Fica DEPOIS do conteúdo na composição = z-20 do web (senão o scroll
        // da coluna cobre os botões e os cliques não chegam).
        // Web: com UI oculta, só o botão fechar permanece visível.
        Row(
            Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isUiVisible) {
                GlassIconButton(onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT)
                        CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT
                }) {
                    Icon(Icons.Default.Cameraswitch, "Alternar Câmera", tint = Color.White,
                        modifier = Modifier.size(18.dp))
                }
                GlassIconButton(onClick = { isUiVisible = false }) {
                    ExpandCornersIcon(Modifier.size(18.dp))
                }
            }
            GlassIconButton(onClick = onClose) {
                Icon(Icons.Default.Close, "Fechar", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        // ===== Modais =====
        if (showCategorySheet) {
            CategorySheet(
                selected = selectedCategory,
                onSelect = {
                    selectedCategory = it
                    showCategorySheet = false
                },
                onClose = { showCategorySheet = false },
            )
        }
        if (showRegionSheet) {
            RegionSheet(
                selected = selectedRegion,
                onSelect = { code ->
                    selectedRegion = code
                    showRegionSheet = false
                    // Persistir região no perfil (web: PATCH /api/users/{id} {country})
                    user?.id?.let { uid ->
                        scope.launch {
                            try {
                                ApiClient.api.updateUser(uid, mapOf("country" to code.lowercase()))
                            } catch (_: Exception) {}
                        }
                    }
                },
                onClose = { showRegionSheet = false },
            )
        }
        if (showManual) {
            ManualDialog(onClose = { showManual = false })
        }
        if (showBeautyPanel) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showBeautyPanel = false }
                )
                com.livego.app.ui.screens.live.BeautyEffectsPanel(
                    onClose = { showBeautyPanel = false },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

// ── Componentes auxiliares ──────────────────────────────────────────

/** Ícone "expandir" do web (ExpandIcon.tsx): 4 cantos com traço diagonal. */
@Composable
private fun ExpandCornersIcon(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val u = size.minDimension / 24f
        val w = 1.5f * u
        // Cada canto: linha vertical + horizontal + diagonal (viewBox 24)
        val v = 4.5f * u   // comprimento do braço
        val d = 5.25f * u  // ponta do traço diagonal
        val i = 3.75f * u  // inset do canto
        val c = size.width / 2f
        val y = size.height / 2f
        // TL
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, i),
            androidx.compose.ui.geometry.Offset(i, i + v), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, i),
            androidx.compose.ui.geometry.Offset(i + v, i), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, i),
            androidx.compose.ui.geometry.Offset(i + d, i + d), w)
        // TR
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, i),
            androidx.compose.ui.geometry.Offset(2 * c - i, i + v), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, i),
            androidx.compose.ui.geometry.Offset(2 * c - i - v, i), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, i),
            androidx.compose.ui.geometry.Offset(2 * c - i - d, i + d), w)
        // BL
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(i, 2 * y - i - v), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(i + v, 2 * y - i), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(i + d, 2 * y - i - d), w)
        // BR
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(2 * c - i, 2 * y - i - v), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(2 * c - i - v, 2 * y - i), w)
        drawLine(Color.White, androidx.compose.ui.geometry.Offset(2 * c - i, 2 * y - i),
            androidx.compose.ui.geometry.Offset(2 * c - i - d, 2 * y - i - d), w)
    }
}

@Composable
private fun GlassIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    // Área de toque 48dp (recomendação Android) com visual de 32dp — igual ao web
    Box(
        Modifier.size(48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape)
                .background(Color(0x661A1D1F))
                .border(1.dp, Color(0x14FFFFFF), CircleShape),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/** Linha do StreamToolsPanel: [top border] icon + label + trailing/chevron */
@Composable
private fun ToolRow(
    icon: String? = null,
    badge: String? = null,
    label: String,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .border(width = 1.dp, color = RowDivider)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (badge != null) {
            Box(
                Modifier.background(
                    Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))),
                    RoundedCornerShape(4.dp),
                ).padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        } else if (icon != null) {
            Text(icon, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Text(label, color = PillText, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
        else Icon(Icons.Default.ExpandMore, null, tint = Color(0xFF6B7280),
            modifier = Modifier.size(16.dp))
    }
}

/** Linha com toggle (Switch) — PK / Sala Privada / Sala de Voz */
@Composable
private fun ToolToggleRow(
    icon: String? = null,
    badge: String? = null,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedColor: Color,
    subtitle: String? = null,
) {
    Row(
        Modifier.fillMaxWidth()
            .border(width = 1.dp, color = RowDivider)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (badge != null) {
            Box(
                Modifier.background(
                    Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))),
                    RoundedCornerShape(4.dp),
                ).padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        } else if (icon != null) {
            Text(icon, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = PillText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, color = Color(0xFF6B7280), fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = checkedColor,
                uncheckedTrackColor = Color(0xFF2A2A2E),
                checkedThumbColor = Color.White,
                uncheckedThumbColor = Color(0xFF9CA3AF),
            ),
        )
    }
}

/** Bandeira do país (flagcdn PNG — Coil não decodifica SVG sem coil-svg) ou globo para "global". */
@Composable
private fun RegionFlag(code: String, size: androidx.compose.ui.unit.Dp) {
    if (code == "global") {
        Text("🌍", fontSize = (size.value * 0.8f).sp)
    } else {
        AsyncImage(
            model = "https://flagcdn.com/w80/${code.lowercase()}.png",
            contentDescription = code,
            modifier = Modifier.size(size).clip(RoundedCornerShape(3.dp)),
            contentScale = ContentScale.Crop,
        )
    }
}

/** CategoryModal web — bottom sheet glass-strong, item selecionado roxo.
 *  Usa Dialog (janela própria) para garantir que fique acima de todos os elementos. */
@Composable
private fun CategorySheet(
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)).clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(GlassStrongLocal)
                .clickable(enabled = false) {}
                .padding(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Selecionar Categoria", color = Color.White,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Fechar", tint = Color(0xFF9CA3AF))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.forEach { cat ->
                    val sel = selected == cat.key
                    Box(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) Color(0xFF9333EA) else Color.Transparent)
                            .clickable { onSelect(cat.key) }
                            .padding(12.dp),
                    ) {
                        Text(
                            cat.label,
                            color = if (sel) Color.White else Color(0xFFD1D5DB),
                            fontSize = 15.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    }
}

/** RegionModal web — bottom sheet com grid 4 colunas de bandeiras.
 *  Usa Dialog (janela própria) para garantir que fique acima de todos os elementos. */
@Composable
private fun RegionSheet(
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)).clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.fillMaxWidth()
                .heightIn(max = 480.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(GlassStrongLocal)
                .clickable(enabled = false) {}
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Selecione uma região", color = Color(0xFFE5E7EB),
                    fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Fechar", tint = Color(0xFF9CA3AF))
                }
            }
            // Grid 4 colunas
            REGIONS.chunked(4).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    row.forEach { region ->
                        val sel = selected == region.code
                        Column(
                            Modifier.width(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(region.code) }
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2C2C2E))
                                    .then(
                                        if (sel) Modifier.border(
                                            2.dp, Color(0xFF00B4FF), RoundedCornerShape(12.dp),
                                        ) else Modifier
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (region.code == "global") {
                                    Text("🌍", fontSize = 24.sp)
                                } else {
                                    AsyncImage(
                                        model = "https://flagcdn.com/w80/${region.code.lowercase()}.png",
                                        contentDescription = region.name,
                                        modifier = Modifier.size(width = 32.dp, height = 22.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                region.name,
                                color = if (sel) Color(0xFF00B4FF) else Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.width(72.dp)) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    }
}

/** LiveStreamManualModal web — conteúdo do manual em dialog rolável. */
@Composable
private fun ManualDialog(onClose: () -> Unit) {
    val sections = listOf(
        "1. Preparando sua Transmissão" to listOf(
            "Capa e Título: escolha uma imagem de capa clara e um título que chame a atenção.",
            "Categoria: selecione a categoria correta para seu público encontrar sua live.",
            "Qualidade: boa iluminação e áudio claro mantêm os espectadores engajados.",
        ),
        "2. Durante a Transmissão" to listOf(
            "Interaja com o Chat: converse com seus espectadores e agradeça pelos presentes.",
            "Ferramentas de Co-host e PK: convide amigos ou inicie uma Batalha PK.",
            "Efeitos de Beleza: use os filtros e efeitos para melhorar sua imagem.",
        ),
        "3. Tipo de Transmissão" to listOf(
            "WebRTC (Padrão): a forma mais simples de transmitir, direto do app.",
            "RTMP/SRT: para streamers avançados que usam softwares como OBS Studio.",
        ),
        "4. Dicas Importantes" to listOf(
            "Seja Consistente: transmita em horários regulares.",
            "Divulgue: avise seus seguidores que você vai entrar ao vivo.",
            "Regras da Comunidade: respeite as diretrizes para manter sua conta ativa.",
        ),
    )
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color(0xFF1F2624),
        title = { Text("Manual de Transmissão ao Vivo", color = Color.White) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                sections.forEach { (title, items) ->
                    Text(title, color = Color(0xFFFBBF24), fontSize = 14.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    items.forEach { item ->
                        Text("• $item", color = Color(0xFFD1D5DB), fontSize = 13.sp)
                        Spacer(Modifier.height(2.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Fechar", color = AccentCyan) }
        },
    )
}
