package com.livego.app.ui.profile

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.modals.bodyToMap
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONObject

// ════════════════════════════════════════════════════════════════════
// FrameScreen — loja de molduras de avatar (web FrameScreen.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun FrameScreen(
    onBack: () -> Unit,
    onOpenWallet: () -> Unit = {},
    onToast: ((String, ToastType) -> Unit)? = null,
) {
    val userId = AuthStore.currentUser?.id ?: ""
    val scope = rememberCoroutineScope()
    // Catálogo real da API: GET /api/interactions/effects/frames → array
    // [{id,name,price,duration}] (mesma fonte do web shopAPI.frames.getAll)
    var frames by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var userFrames by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var equippedId by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var diamonds by remember { mutableIntStateOf(AuthStore.currentUser?.diamonds ?: 0) }

    fun load() {
        scope.launch {
            loading = true
            try {
                val raw = ApiClient.api.getAvatarFramesRaw()
                val arr = raw.takeIf { it.isJsonArray }?.asJsonArray
                    ?: com.google.gson.JsonParser.parseString("[]").asJsonArray
                frames = arr.mapNotNull { el ->
                    if (!el.isJsonObject) return@mapNotNull null
                    el.asJsonObject.entrySet().associate { it.key to it.value.asString }
                }
            } catch (_: Exception) { frames = emptyList() }
            try {
                // GET /api/users/{id}/frames → {ownedFrames:[{frameId,expirationDate}], activeFrameId}
                val uf = ApiClient.api.getUserFrames(userId)
                userFrames = (uf["ownedFrames"] ?: uf["frames"] ?: uf["userFrames"]
                    ?: uf["data"] ?: emptyList<Any>()) as? List<Map<String, Any?>> ?: emptyList()
                equippedId = (uf["activeFrameId"] ?: uf["currentFrameId"]).toString()
            } catch (_: Exception) { }
            loading = false
        }
    }
    LaunchedEffect(userId) { load() }

    fun owned(frameId: String) = userFrames.any { (it["frameId"] ?: it["id"] ?: it["_id"])?.toString() == frameId }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Molduras"), onBack, actions = {
            DiamanteDisplay(diamonds, showPlus = false)
        })
        if (loading) LoadingBox(Modifier.fillMaxWidth().height(200.dp))
        else if (frames.isEmpty()) EmptyState(Icons.Filled.AutoAwesome, trRaw("Nenhuma moldura disponível"))
        else LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(frames, key = { it["_id"]?.toString() ?: it["id"]?.toString() ?: it.toString() }) { frame ->
                val fid = (frame["_id"] ?: frame["id"] ?: "").toString()
                val name = (frame["name"] ?: frame["title"] ?: trRaw("Moldura")).toString()
                val price = (frame["price"] ?: frame["diamonds"] ?: 0)
                val priceInt = (price as? Number)?.toInt() ?: price.toString().toIntOrNull() ?: 0
                val image = (frame["image"] ?: frame["icon"] ?: frame["url"] ?: "").toString()
                val isEquipped = equippedId == fid
                val isOwned = owned(fid)
                Column(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(BgCard)
                        .border(if (isEquipped) 2.dp else 0.dp, Gold, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                        if (image.isNotEmpty()) {
                            AsyncImage(image, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        } else {
                            // Sem imagem na API → arte SVG real do quadro (como no market)
                            AvatarFrameArt(fid, Modifier.size(80.dp), size = null)
                        }
                        if (isEquipped) {
                            Box(
                                Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape).background(Gold),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Filled.Check, null, tint = Color.Black, modifier = Modifier.size(14.dp)) }
                        }
                    }
                    Text(name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    when {
                        isEquipped -> Text(trRaw("Equipada"), color = OnlineGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        isOwned -> TextButton(onClick = {
                            scope.launch {
                                try {
                                    ApiClient.api.equipFrameBackend(fid, bodyToMap(JSONObject().put("userId", userId)))
                                    equippedId = fid
                                } catch (_: Exception) { }
                            }
                        }) { Text(trRaw("Equipar"), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        else -> Button(
                            onClick = {
                                if (diamonds < priceInt) {
                                    onToast?.invoke(trRaw("Diamantes insuficientes"), ToastType.WARNING)
                                    onOpenWallet(); return@Button
                                }
                                scope.launch {
                                    try {
                                        // Web envia {frameId, price:100, duration:3} — backend ignora duration
                                        ApiClient.api.purchaseFrameBackend(fid, bodyToMap(JSONObject().apply {
                                            put("userId", userId)
                                        }))
                                        diamonds -= priceInt
                                        load()
                                        onToast?.invoke(trRaw("Moldura comprada!"), ToastType.SUCCESS)
                                    } catch (_: Exception) { onToast?.invoke(trRaw("Erro na compra"), ToastType.ERROR) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) { Text("${priceInt}💎", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// VideoScreen — feed de fotos/vídeos (web VideoScreen.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun VideoScreen(
    onOpenPhotoViewer: (List<String>, Int) -> Unit = { _, _ -> },
) {
    var photos by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val userId = AuthStore.currentUser?.id
        try {
            if (userId != null) {
                val response = ApiClient.api.getUserPhotoGallery(userId)
                @Suppress("UNCHECKED_CAST")
                photos = (response["photos"] ?: response["data"] ?: response["items"] ?: emptyList<Any>())
                    as? List<Map<String, Any?>> ?: emptyList()
            } else {
                photos = ApiClient.api.getInteractionsFeedPhotos()
            }
        } catch (e: Exception) {
            android.util.Log.e("VideoScreen", "Falha ao carregar o feed de mídia", e)
            photos = emptyList()
        }
        loading = false
    }
    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Explorar mídia"), onBack = {})
        if (loading) LoadingBox(Modifier.fillMaxWidth().height(300.dp))
        else if (photos.isEmpty()) EmptyState(Icons.Filled.Photo, trRaw("Nenhuma mídia ainda"))
        else LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            items(photos) { p ->
                val url = (p["mediaUrl"] ?: p["url"] ?: p["image"] ?: "").toString()
                val isVideo = url.contains(".mp4") || url.contains("video") || (p["type"] as? String) == "video"
                Box(
                    Modifier.aspectRatio(1f).background(BgCard).clickable {
                        val urls = photos.map { (it["mediaUrl"] ?: it["url"] ?: it["image"] ?: "").toString() }
                        onOpenPhotoViewer(urls, photos.indexOf(p))
                    },
                ) {
                    AsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    if (isVideo) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=0.3f)), contentAlignment = Alignment.Center) {
                            Text("▶", color = Color.White, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// CadastralDataScreen — dados cadastrais CPF/CNPJ (web CadastralDataScreen.tsx)
// ════════════════════════════════════════════════════════════════════
private fun maskCpf(v: String): String {
    val d = v.filter(Char::isDigit).take(11)
    return when {
        d.length <= 3 -> d
        d.length <= 6 -> "${d.take(3)}.${d.drop(3)}"
        d.length <= 9 -> "${d.take(3)}.${d.substring(3, 6)}.${d.drop(6)}"
        else -> "${d.take(3)}.${d.substring(3, 6)}.${d.substring(6, 9)}-${d.drop(9)}"
    }
}
private fun maskCnpj(v: String): String {
    val d = v.filter(Char::isDigit).take(14)
    return when {
        d.length <= 2 -> d
        d.length <= 5 -> "${d.take(2)}.${d.drop(2)}"
        d.length <= 8 -> "${d.take(2)}.${d.substring(2, 5)}.${d.drop(5)}"
        d.length <= 12 -> "${d.take(2)}.${d.substring(2, 5)}.${d.substring(5, 8)}/${d.drop(8)}"
        else -> "${d.take(2)}.${d.substring(2, 5)}.${d.substring(5, 8)}/${d.substring(8, 12)}-${d.drop(12)}"
    }
}
private fun isValidCpfLocal(cpf: String): Boolean {
    val c = cpf.filter(Char::isDigit)
    if (c.length != 11 || c.all { it == c[0] }) return false
    fun dv(nums: String, weights: IntProgression): Int {
        val sum = nums.mapIndexed { i, ch -> ch.digitToInt() * weights.elementAt(i) }.sum()
        val r = (sum * 10) % 11
        return if (r == 10) 0 else r
    }
    return dv(c.take(9), 10 downTo 2) == c[9].digitToInt() && dv(c.take(10), 11 downTo 2) == c[10].digitToInt()
}
private fun isValidCnpjLocal(cnpj: String): Boolean {
    val c = cnpj.filter(Char::isDigit)
    if (c.length != 14 || c.all { it == c[0] }) return false
    fun dv(nums: String, weights: List<Int>): Int {
        val sum = nums.mapIndexed { i, ch -> ch.digitToInt() * weights[i] }.sum()
        val r = sum % 11
        return if (r < 2) 0 else 11 - r
    }
    val w1 = listOf(5,4,3,2,9,8,7,6,5,4,3,2)
    val w2 = listOf(6,5,4,3,2,9,8,7,6,5,4,3,2)
    return dv(c.take(12), w1) == c[12].digitToInt() && dv(c.take(13), w2) == c[13].digitToInt()
}

@Composable
fun CadastralDataScreen(onBack: () -> Unit, onSaved: () -> Unit, onToast: ((String, ToastType) -> Unit)? = null) {
    val userId = AuthStore.currentUser?.id ?: ""
    var docType by remember { mutableStateOf("cpf") }
    var docValue by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val masked = if (docType == "cpf") maskCpf(docValue) else maskCnpj(docValue)
    val docValid = if (docType == "cpf") isValidCpfLocal(docValue) else isValidCnpjLocal(docValue)
    val canSave = docValid && fullName.isNotBlank() && birthDate.length == 10

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Dados cadastrais"), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(trRaw("🇧🇷 Brasil"), color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            // Tipo de documento
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("cpf" to "CPF", "cnpj" to "CNPJ").forEach { (k, l) ->
                    FilterChip(
                        selected = docType == k, onClick = { docType = k; docValue = "" },
                        label = { Text(l, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPink, selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
            OutlinedTextField(
                value = masked, onValueChange = { docValue = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (docType == "cpf") "000.000.000-00" else "00.000.000/0000-00", color = TextFaint) },
                singleLine = true,
                isError = docValue.isNotEmpty() && !docValid,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
            )
            if (docValue.isNotEmpty()) {
                Text(
                    if (docValid) trRaw("✓ Documento válido") else trRaw("Documento inválido"),
                    color = if (docValid) OnlineGreen else DangerRed, fontSize = 11.sp,
                )
            }
            OutlinedTextField(
                value = fullName, onValueChange = { fullName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(trRaw("Nome completo"), color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
            )
            OutlinedTextField(
                value = birthDate, onValueChange = { birthDate = it.filter(Char::isDigit).take(8).let { d ->
                    if (d.length > 4) "${d.take(2)}/${d.substring(2, 4)}/${d.drop(4)}"
                    else if (d.length > 2) "${d.take(2)}/${d.drop(2)}"
                    else d
                } },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(trRaw("Data de nascimento (DD/MM/AAAA)"), color = TextFaint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    saving = true
                    scope.launch {
                        try {
                            ApiClient.api.updateUser(userId, bodyToMap(JSONObject().apply {
                                put("document", docValue.filter(Char::isDigit))
                                put("documentType", docType.uppercase())
                                put("fullName", fullName)
                                put("birthDate", birthDate)
                            }))
                            onToast?.invoke(trRaw("Dados salvos"), ToastType.SUCCESS)
                            onSaved()
                        } catch (_: Exception) { onToast?.invoke(trRaw("Erro ao salvar"), ToastType.ERROR) }
                        saving = false
                    }
                },
                enabled = canSave && !saving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink, disabledContainerColor = BgCard2),
            ) {
                if (saving) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(trRaw("Salvar"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════
// BasicInfoScreen — informações básicas (web BasicInfoScreen.tsx)
// ════════════════════════════════════════════════════════════════════
@Composable
fun BasicInfoScreen(onBack: () -> Unit, onNext: (Map<String, Any?>) -> Unit) {
    var gender by remember { mutableStateOf("not_specified") }
    var birthMonth by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf("") }
    var showGenderSheet by remember { mutableStateOf(false) }
    var showMonthSheet by remember { mutableStateOf(false) }

    val genders = listOf("female" to trRaw("Feminino"), "male" to trRaw("Masculino"), "not_specified" to trRaw("Prefiro não dizer"), "custom" to trRaw("Personalizado"))
    val months = listOf(trRaw("Janeiro"),trRaw("Fevereiro"),trRaw("Março"),trRaw("Abril"),trRaw("Maio"),trRaw("Junho"),trRaw("Julho"),trRaw("Agosto"),trRaw("Setembro"),trRaw("Outubro"),trRaw("Novembro"),trRaw("Dezembro"))

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Informações básicas"), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(trRaw("Gênero"), color = TextSecondary, fontSize = 13.sp)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard)
                    .clickable { showGenderSheet = true }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(genders.firstOrNull { it.first == gender }?.second ?: trRaw("Selecionar"), color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("▾", color = TextFaint)
            }
            Text(trRaw("Data de nascimento"), color = TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(BgCard)
                    .clickable { showMonthSheet = true }.padding(14.dp)) {
                    Text(birthMonth.ifEmpty { trRaw("Mês") }, color = if (birthMonth.isEmpty()) TextFaint else TextPrimary, fontSize = 14.sp)
                }
                OutlinedTextField(
                    value = birthYear, onValueChange = { birthYear = it.filter(Char::isDigit).take(4) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(trRaw("Ano"), color = TextFaint) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = TextFaint,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(12.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    onNext(mapOf("gender" to gender, "birthMonth" to birthMonth, "birthYear" to birthYear))
                },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
            ) { Text(trRaw("Continuar"), fontWeight = FontWeight.Bold) }
        }
    }

    if (showGenderSheet) {
        AppBottomSheet(onDismiss = { showGenderSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Text(trRaw("Gênero"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                genders.forEach { (k, l) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { gender = k; showGenderSheet = false }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(l, color = if (gender == k) Gold else TextPrimary, fontSize = 14.sp,
                            fontWeight = if (gender == k) FontWeight.Bold else FontWeight.Normal)
                        Spacer(Modifier.weight(1f))
                        if (gender == k) Text("✓", color = Gold)
                    }
                }
            }
        }
    }
    if (showMonthSheet) {
        AppBottomSheet(onDismiss = { showMonthSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Text(trRaw("Mês"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                LazyRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(months) { m ->
                        CategoryChip(m, birthMonth == m) { birthMonth = m; showMonthSheet = false }
                    }
                }
            }
        }
    }
}
