package com.livego.app.ui.messages

import com.livego.app.ui.screens.i18n.trRaw

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.gson.Gson
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ChatMessage
import com.livego.app.data.SocketManager
import com.livego.app.data.TokenStore
import com.livego.app.data.User
import com.livego.app.ui.components.outsideTapToDismissKeyboard
import com.livego.app.ui.screens.BlockReportModal
import com.livego.app.ui.screens.ChatPartner
import com.livego.app.ui.screens.PrivateMessage
import com.livego.app.ui.screens.ChatScreen as ChatScreenUi
import com.livego.app.ui.screens.live.MAX_CHAT_TEXT_CHARS
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import io.socket.emitter.Emitter
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun ChatScreen(
    partnerId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onOpenLive: (String) -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var partner by remember(partnerId) { mutableStateOf<User?>(null) }
    var messages by remember(partnerId) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var input by remember(partnerId) { mutableStateOf("") }
    var selectedImage by remember(partnerId) { mutableStateOf<Uri?>(null) }
    var replyTo by remember(partnerId) { mutableStateOf<ChatMessage?>(null) }
    var loading by remember(partnerId) { mutableStateOf(true) }
    var historyLoaded by remember(partnerId) { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var partnerTyping by remember(partnerId) { mutableStateOf(false) }
    var partnerLastSeen by remember(partnerId) { mutableStateOf<String?>(null) }
    var showActions by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var actionInProgress by remember { mutableStateOf(false) }
    var viewingImage by remember { mutableStateOf<String?>(null) }
    var typingStopJob by remember { mutableStateOf<Job?>(null) }
    var partnerTypingTimeoutJob by remember { mutableStateOf<Job?>(null) }
    var lastTypingSentAt by remember { mutableStateOf(0L) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        selectedImage = it
    }

    suspend fun load(scrollToEnd: Boolean = false) {
        val currentUserId = me?.id?.takeIf { it.isNotBlank() }
        if (currentUserId == null || partnerId.isBlank()) {
            error = trRaw("Não foi possível identificar os participantes desta conversa.")
            loading = false
            return
        }

        try {
            val response = ApiClient.api.getDirectMessages(partnerId, currentUserId)
            val fetched = if (response.messages.isEmpty()) (response.data ?: emptyList()) else response.messages
            if (!response.success && fetched.isEmpty() && response.data == null) {
                throw IllegalStateException("O servidor não retornou o histórico da conversa.")
            }
            val localPending = messages.filter { it.id.startsWith("temp_") && it.status in setOf("sending", "failed") }
            messages = (fetched + localPending.filter { pending ->
                fetched.none { it.id == pending.id }
            }).sortedBy { parseMessageDate(it.timestamp)?.time ?: 0L }
            historyLoaded = true
            error = null

            val unreadIds = fetched
                .filter { it.from == partnerId && it.status != "read" }
                .mapNotNull { it.id.takeIf(String::isNotBlank) }
            if (unreadIds.isNotEmpty()) {
                try {
                    ApiClient.api.markMessagesRead(
                        mapOf("messageIds" to unreadIds, "userId" to currentUserId),
                    )
                } catch (e: Exception) {
                    error = e.message ?: trRaw("As mensagens carregaram, mas não foi possível marcá-las como lidas.")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Não foi possível carregar o histórico da conversa."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(partnerId, me?.id) {
        while (true) {
            load()
            delay(4_000)
        }
    }

    LaunchedEffect(partnerId) {
        try {
            val response = ApiClient.api.getUser(partnerId)
            val rawUser = response["user"] ?: response["data"] ?: response
            val gson = Gson()
            var loadedPartner = gson.fromJson(gson.toJson(rawUser), User::class.java)
                ?.takeIf { it.id.isNotBlank() }
                ?: return@LaunchedEffect
            // O frame equipado pode não vir no perfil; /api/users/{id}/frames
            // é a fonte confiável. Sem isto o chat mostra o avatar sem moldura.
            runCatching {
                val uf = ApiClient.api.getUserFrames(loadedPartner.id)
                val frameId = (uf["activeFrameId"] ?: uf["currentFrameId"])?.toString()
                if (!frameId.isNullOrBlank()) {
                    loadedPartner = loadedPartner.copy(activeFrameId = frameId)
                }
            }
            partner = loadedPartner
            try {
                val responseStatus = ApiClient.api.getUserStatus(partnerId)
                val status = responseStatus["status"] as? Map<*, *>
                    ?: responseStatus["data"] as? Map<*, *>
                    ?: responseStatus
                val online = (status["isOnline"] as? Boolean)
                    ?: (status["is_online"] as? Boolean)
                    ?: (status["online"] as? Boolean)
                    ?: status["status"]?.toString()?.equals("online", ignoreCase = true)
                partnerLastSeen = (status["lastSeen"] ?: status["last_seen"])?.toString()
                if (online != null) partner = loadedPartner.copy(isOnline = online)
            } catch (_: Exception) {
                // Keep the profile's online state if live status is unavailable.
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Não foi possível carregar o perfil do usuário."
        }
    }

    DisposableEffect(partnerId, me?.id) {
        val currentUserId = me?.id?.takeIf { it.isNotBlank() }
        if (currentUserId == null || partnerId.isBlank()) {
            onDispose { }
        } else {
            val socket = SocketManager.socket()?.takeIf { it.connected() }
                ?: SocketManager.connect(TokenStore.token, currentUserId)
            val messageListener = Emitter.Listener { args ->
                val payload = args.firstOrNull()?.let(::socketPayload) ?: return@Listener
                val message = runCatching {
                    Gson().fromJson(payload.toString(), ChatMessage::class.java)
                }.getOrNull() ?: return@Listener
                val from = message.from.orEmpty()
                val to = message.to.orEmpty()
                if (!((from == partnerId && to == currentUserId) ||
                        (from == currentUserId && to == partnerId))
                ) return@Listener
                val tempId = payload.optString("tempId").takeIf { it.isNotBlank() }
                scope.launch(Dispatchers.Main.immediate) {
                    messages = if (tempId != null && messages.any { it.id == tempId }) {
                        messages.map { existing ->
                            if (existing.id == tempId) message.copy(id = message.id.ifBlank { tempId }) else existing
                        }
                    } else if (messages.none { it.id == message.id && message.id.isNotBlank() }) {
                        messages + message
                    } else {
                        messages
                    }
                }
            }
            val typingListener = Emitter.Listener { args ->
                val payload = args.firstOrNull()?.let(::socketPayload) ?: return@Listener
                if (payload.optString("from") != partnerId || payload.optString("to") != currentUserId) {
                    return@Listener
                }
                scope.launch(Dispatchers.Main.immediate) {
                    partnerTyping = payload.optBoolean("typing")
                    partnerTypingTimeoutJob?.cancel()
                    if (partnerTyping) {
                        partnerTypingTimeoutJob = scope.launch {
                            delay(4_000)
                            partnerTyping = false
                        }
                    }
                }
            }
            val readListener = Emitter.Listener { args ->
                val payload = args.firstOrNull()?.let(::socketPayload) ?: return@Listener
                if (payload.optString("userId") != partnerId) return@Listener
                val readIds = payload.optJSONArray("messageIds") ?: return@Listener
                val ids = (0 until readIds.length()).mapNotNull { readIds.optString(it).takeIf(String::isNotBlank) }.toSet()
                scope.launch(Dispatchers.Main.immediate) {
                    messages = messages.map { message ->
                        if (message.from == me?.id && message.id in ids) message.copy(status = "read") else message
                    }
                }
            }
            SocketManager.on("newChatMessage", messageListener)
            SocketManager.on("chat_typing", typingListener)
            SocketManager.on("messages_read", readListener)
            onDispose {
                SocketManager.off("newChatMessage", messageListener)
                SocketManager.off("chat_typing", typingListener)
                SocketManager.off("messages_read", readListener)
                typingStopJob?.cancel()
                partnerTypingTimeoutJob?.cancel()
                SocketManager.emit(
                    "chat_typing",
                    JSONObject().put("to", partnerId).put("from", currentUserId).put("typing", false),
                )
            }
        }
    }

    fun emitTyping(typing: Boolean) {
        val currentUserId = me?.id?.takeIf { it.isNotBlank() } ?: return
        SocketManager.emit(
            "chat_typing",
            JSONObject().put("to", partnerId).put("from", currentUserId).put("typing", typing),
        )
    }

    fun onInputChanged(value: String) {
        input = value.take(MAX_CHAT_TEXT_CHARS)
        error = null
        val now = System.currentTimeMillis()
        if (now - lastTypingSentAt > 900) {
            lastTypingSentAt = now
            emitTyping(true)
        }
        typingStopJob?.cancel()
        typingStopJob = scope.launch {
            delay(2_000)
            emitTyping(false)
        }
    }

    fun send(greeting: String? = null) {
        val senderId = me?.id?.takeIf { it.isNotBlank() }
        if (senderId == null) {
            error = trRaw("Faça login para enviar mensagens.")
            return
        }
        val text = (greeting ?: input).trim().take(MAX_CHAT_TEXT_CHARS)
        val imageUri = selectedImage
        if (text.isEmpty() && imageUri == null) return

        val tempId = "temp_${System.currentTimeMillis()}_${UUID.randomUUID()}"
        val reply = replyTo
        val replyContext = reply?.let {
            mapOf(
                "text" to if (it.imageUrl.isNullOrBlank() && it.text.isNullOrBlank()) null else it.text,
                "imageUrl" to it.imageUrl,
                "from" to it.from,
                "senderName" to (it.senderName ?: it.user ?: if (it.from == senderId) me?.name else partner?.name),
            )
        }
        val optimistic = ChatMessage(
            id = tempId,
            from = senderId,
            to = partnerId,
            text = text,
            imageUrl = imageUri?.toString() ?: "",
            senderName = me?.name ?: "",
            senderAvatar = me?.avatarUrl ?: me?.avatar ?: "",
            status = "sending",
            timestamp = System.currentTimeMillis(),
            replyTo = replyContext ?: emptyMap(),
        )
        messages = messages + optimistic
        input = ""
        selectedImage = null
        replyTo = null
        error = null
        emitTyping(false)
        scope.launch {
            try {
                var uploadedImageUrl: String? = null
                if (imageUri != null) {
                    val contentType = context.contentResolver.getType(imageUri) ?: "image/jpeg"
                    val bytes = context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Não foi possível ler a imagem selecionada.")
                    val imagePart = MultipartBody.Part.createFormData(
                        "image",
                        "chat-$tempId.jpg",
                        bytes.toRequestBody(contentType.toMediaTypeOrNull()),
                    )
                    val upload = ApiClient.api.uploadChatImage(imagePart)
                    check(upload["success"] == true) {
                        upload["error"]?.toString() ?: trRaw("Não foi possível enviar a imagem.")
                    }
                    uploadedImageUrl = (upload["imageUrl"] ?: upload["url"])?.toString()
                        ?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("O servidor não retornou o endereço da imagem.")
                }

                val response = ApiClient.api.sendChatMessage(
                    mapOf(
                        "from" to senderId,
                        "to" to partnerId,
                        "text" to text,
                        "imageUrl" to uploadedImageUrl,
                        "tempId" to tempId,
                        "replyTo" to replyContext,
                    ),
                )
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível enviar a mensagem.")
                }
                val rawMessage = response["message"] as? Map<*, *>
                if (rawMessage != null) {
                    val sent = Gson().fromJson(Gson().toJson(rawMessage), ChatMessage::class.java)
                    messages = messages.map {
                        if (it.id == tempId) sent.copy(
                            id = sent.id.ifBlank { tempId },
                            status = sent.status ?: "sent",
                            imageUrl = sent.imageUrl.ifBlank { uploadedImageUrl ?: "" },
                        ) else it
                    }
                } else {
                    messages = messages.map {
                        if (it.id == tempId) it.copy(
                            status = "sent",
                            imageUrl = uploadedImageUrl ?: it.imageUrl,
                        ) else it
                    }
                    load()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messages = messages.map { if (it.id == tempId) it.copy(status = "failed") else it }
                error = e.message ?: "Não foi possível enviar a mensagem."
            }
        }
    }

    fun toggleFollow() {
        if (actionInProgress) return
        actionInProgress = true
        scope.launch {
            try {
                val response = ApiClient.api.toggleFollow(partnerId)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível atualizar o seguimento.")
                }
                val followed = response["isFollowing"] as? Boolean
                partner = partner?.copy(isFollowed = followed ?: (partner?.isFollowed != true))
                showActions = false
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível atualizar o seguimento.")
            } finally {
                actionInProgress = false
            }
        }
    }

    fun blockPartner() {
        if (actionInProgress) return
        actionInProgress = true
        scope.launch {
            try {
                val response = ApiClient.api.blockUserById(partnerId)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível bloquear este usuário.")
                }
                showActions = false
                onBack()
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível bloquear este usuário.")
            } finally {
                actionInProgress = false
            }
        }
    }

    fun deleteOwnMessages() {
        if (actionInProgress) return
        val senderId = me?.id?.takeIf { it.isNotBlank() } ?: return
        val ownedMessages = messages.filter {
            it.from == senderId && it.id.isNotBlank() && !it.id.startsWith("temp_")
        }
        actionInProgress = true
        scope.launch {
            try {
                ownedMessages.forEach { message ->
                    val response = ApiClient.api.deleteMessage(message.id, senderId)
                    check(response["success"] == true) {
                        response["error"]?.toString() ?: trRaw("Não foi possível apagar uma mensagem.")
                    }
                }
                val deletedIds = ownedMessages.mapTo(mutableSetOf()) { it.id }
                messages = messages.map { message ->
                    if (message.id in deletedIds) {
                        message.copy(text = trRaw("Mensagem apagada"), imageUrl = "", status = "sent")
                    } else message
                }
                showActions = false
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível apagar as mensagens.")
            } finally {
                actionInProgress = false
            }
        }
    }

    val currentUser = me ?: User()
    val otherUser = partner ?: User(id = partnerId, name = trRaw("Usuário"))
    val displayMessages = remember(messages, currentUser.id, currentUser.name, otherUser, Locale.getDefault()) {
        messages.sortedBy { parseMessageDate(it.timestamp)?.time ?: 0L }.map { message ->
            val mine = message.from == currentUser.id || message.userId == currentUser.id
            val sender = if (mine) currentUser else otherUser
            val reply = message.replyTo
            PrivateMessage(
                id = message.id,
                senderId = message.from ?: message.userId.orEmpty(),
                text = message.text ?: message.message.orEmpty(),
                imageUrl = message.imageUrl.orEmpty(),
                isMe = mine,
                timestamp = formatMessageTime(message.timestamp),
                status = message.status ?: "sent",
                replyToText = reply?.get("text")?.toString().orEmpty(),
                replyToImageUrl = reply?.get("imageUrl")?.toString().orEmpty(),
                replyToSenderName = reply?.get("senderName")?.toString().orEmpty(),
                senderName = message.senderName ?: message.user ?: sender.name,
                senderAvatar = message.senderAvatar
                    .ifBlank { message.avatarUrl }
                    .ifBlank { message.avatar }
                    .ifBlank { sender.avatarUrl }
                    .ifBlank { sender.avatar },
                senderLevel = message.level ?: sender.level,
                senderFrameId = message.senderFrameId
                    .ifBlank { message.activeFrameId }
                    .ifBlank { sender.activeFrameId ?: "" },
                dayKey = formatMessageDay(message.timestamp),
            )
        }
    }

    ChatScreenUi(
        partner = ChatPartner(
            id = otherUser.id,
            name = otherUser.name,
            avatarUrl = otherUser.avatarUrl.ifBlank { otherUser.avatar },
            isOnline = otherUser.isOnline == true,
            lastSeen = partnerLastSeen,
            isLive = otherUser.isLive == true,
            level = otherUser.level,
            verified = otherUser.isVerified == true,
            // Quadro do parceiro: veio do perfil ou da lista de seguidores.
            frameId = otherUser.activeFrameId?.takeIf { it.isNotBlank() },
        ),
        messages = displayMessages,
        isLoading = loading && messages.isEmpty(),
        isTyping = partnerTyping,
        replyTo = replyTo?.let { original ->
            displayMessages.firstOrNull { it.id == original.id }
        },
        inputText = input,
        selectedImageUri = selectedImage?.toString(),
        onInputChange = ::onInputChanged,
        onBack = onBack,
        onOpenProfile = onOpenProfile,
        onOpenActions = { showActions = true },
        onOpenLive = { onOpenLive(partnerId) },
        onSend = { send() },
        onReply = { original ->
            replyTo = messages.firstOrNull { it.id == original.id }
            if (replyTo == null) replyTo = ChatMessage(
                id = original.id,
                from = original.senderId,
                text = original.text,
                imageUrl = original.imageUrl,
                senderName = original.senderName,
            )
        },
        onCancelReply = { replyTo = null },
        onPickImage = { imagePicker.launch("image/*") },
        onClearImage = { selectedImage = null },
        onSendGreeting = { send(trRaw("👋 Oi!")) },
        onImageClick = { viewingImage = it },
        error = error,
        onRetryLoad = {
            loading = true
            scope.launch { load() }
        },
    )

    if (showActions) {
        BlockReportModal(
            isOpen = true,
            onClose = { showActions = false },
            onDeleteMessages = ::deleteOwnMessages,
            onUnfriend = if (partner?.isFollowed == true) ::toggleFollow else null,
            onBlock = ::blockPartner,
            onReport = {
                showActions = false
                showReport = true
            },
        )
    }

    if (showReport) {
        AlertDialog(
            onDismissRequest = { showReport = false },
            modifier = Modifier.outsideTapToDismissKeyboard(),
            title = { Text(trRaw("Denunciar usuário")) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text(trRaw("Motivo")) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reportReason.isNotBlank() && !actionInProgress,
                    onClick = {
                        actionInProgress = true
                        scope.launch {
                            try {
                                val response = ApiClient.api.reportUser(
                                    partnerId,
                                    mapOf("reason" to reportReason.trim()),
                                )
                                check(response["success"] == true) {
                                    response["error"]?.toString() ?: trRaw("Não foi possível enviar a denúncia.")
                                }
                                showReport = false
                                reportReason = ""
                            } catch (e: Exception) {
                                error = e.message ?: trRaw("Não foi possível enviar a denúncia.")
                            } finally {
                                actionInProgress = false
                            }
                        }
                    },
                ) { Text(if (actionInProgress) trRaw("Enviando...") else trRaw("Enviar")) }
            },
            dismissButton = {
                TextButton(onClick = { showReport = false }) { Text(trRaw("Cancelar")) }
            },
        )
    }

    viewingImage?.let { imageUrl ->
        Dialog(
            onDismissRequest = { viewingImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier.fillMaxSize().background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = trRaw("Imagem da mensagem"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
                IconButton(
                    onClick = { viewingImage = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                ) {
                    Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color.White)
                }
            }
        }
    }
}

private fun socketPayload(value: Any?): JSONObject? = when (value) {
    is JSONObject -> value
    is Map<*, *> -> runCatching { JSONObject(value) }.getOrNull()
    is String -> runCatching { JSONObject(value) }.getOrNull()
    else -> null
}

private fun parseMessageDate(timestamp: Any?): Date? {
    if (timestamp is Number) return Date(timestamp.toLong())
    val raw = timestamp?.toString()?.trim().orEmpty()
    if (raw.isEmpty()) return null
    raw.toLongOrNull()?.let { return Date(it) }
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        trRaw("yyyy-MM-dd HH:mm:ss"),
    )
    return patterns.firstNotNullOfOrNull { pattern ->
        runCatching { SimpleDateFormat(pattern, Locale.getDefault()).parse(raw) }.getOrNull()
    }
}

private fun formatMessageTime(timestamp: Any?): String =
    parseMessageDate(timestamp)?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(it) }.orEmpty()

private fun formatMessageDay(timestamp: Any?): String {
    val date = parseMessageDate(timestamp) ?: return ""
    val today = Calendar.getInstance()
    val messageDay = Calendar.getInstance().apply { time = date }
    val startToday = today.get(Calendar.YEAR) * 400 + today.get(Calendar.DAY_OF_YEAR)
    val startMessage = messageDay.get(Calendar.YEAR) * 400 + messageDay.get(Calendar.DAY_OF_YEAR)
    return when (startToday - startMessage) {
        0 -> trRaw("Hoje")
        1 -> trRaw("Ontem")
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(date)
    }
}
