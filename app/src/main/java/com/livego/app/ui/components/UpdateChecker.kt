package com.livego.app.ui.components

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.livego.app.BuildConfig
import com.livego.app.ui.theme.AccentPurple
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Verificação de atualização do APK — busca app-version.json na VPS e, se o
 * versionCode remoto for maior que o instalado, mostra o modal "Atualizar agora".
 *
 * O download acontece DENTRO do app (DownloadManager) com barra de progresso.
 * Antes de instalar, o APK é conferido (tamanho, md5 e sha256) contra o JSON.
 * No Android 8+ o app pede a permissão "Instalar apps desconhecidos" e só
 * abre o instalador quando ela está liberada — sem isso o modal voltava
 * para sempre, porque o APK nunca era instalado.
 */
@Composable
fun UpdateChecker() {
    var remote by remember { mutableStateOf<RemoteVersion?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0) }
    var downloadId by remember { mutableStateOf<Long?>(null) }
    var finishedDownloadId by remember { mutableStateOf<Long?>(null) }
    var pendingInstall by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Verifica ao abrir e a cada 30 min enquanto o app está aberto.
    LaunchedEffect(Unit) {
        delay(2500) // espera a rede estabilizar após o boot
        var waitMs = 30 * 60 * 1000L
        while (true) {
            if (!dismissed) {
                val fetched = withContext(Dispatchers.IO) { fetchVersion() }
                remote = fetched
                // Se falhar (rede instável no boot), tenta de novo em 30s.
                waitMs = if (fetched == null) 30_000L else 30 * 60 * 1000L
            } else {
                waitMs = 30 * 60 * 1000L
            }
            delay(waitMs)
        }
    }

    fun tryInstallUpdate() {
        if (!canInstallPackages(context)) {
            pendingInstall = true
            updateError = "Libere \"Instalar apps desconhecidos\" para o LiveGo e volte ao app."
            runCatching {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }.onFailure {
                updateError = "Não foi possível abrir a tela de permissão de instalação."
            }
            return
        }
        updateError = null
        val err = installApk(context)
        if (err != null) updateError = err
    }

    // Progresso do download (poll a cada 500ms enquanto baixa)
    LaunchedEffect(downloadId) {
        val id = downloadId ?: return@LaunchedEffect
        downloading = true
        while (downloading) {
            val p = queryProgress(context, id)
            if (p != null) {
                progress = p.first
                if (p.second == DownloadManager.STATUS_SUCCESSFUL) {
                    downloading = false
                    finishedDownloadId = id
                } else if (p.second == DownloadManager.STATUS_FAILED) {
                    downloading = false
                    downloadId = null
                    finishedDownloadId = null
                    updateError = "O download falhou. Verifique a conexão e tente novamente."
                }
            }
            delay(500)
        }
    }

    // Receiver de conclusão do DownloadManager (fallback caso o poll perca)
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action == DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
                    val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                    if (id == downloadId) {
                        val p = queryProgress(ctx, id)
                        if (p?.second == DownloadManager.STATUS_SUCCESSFUL) {
                            downloading = false
                            finishedDownloadId = id
                        }
                    }
                }
            }
        }
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        androidx.core.content.ContextCompat.registerReceiver(
            context, receiver, filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    // Confere tamanho + md5/sha256 do APK baixado antes de instalar.
    // Um download truncado (ex.: 46MB em vez de 104MB) nunca instala e
    // fazia o modal voltar para sempre.
    LaunchedEffect(finishedDownloadId) {
        val info = remote ?: return@LaunchedEffect
        if (finishedDownloadId == null) return@LaunchedEffect
        val problem = withContext(Dispatchers.IO) { verifyDownloadedApk(context, info) }
        if (problem != null) {
            apkFile(context).delete()
            updateError = problem
            finishedDownloadId = null
            downloadId = null
            return@LaunchedEffect
        }
        tryInstallUpdate()
    }

    // Android 8+: depois que o usuário libera "Instalar apps desconhecidos",
    // a tela volta para o app (ON_RESUME) e o instalador é aberto de novo.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && pendingInstall) {
                if (canInstallPackages(context)) {
                    pendingInstall = false
                    if (verifyDownloadedApk(context, remote) == null) {
                        val err = installApk(context)
                        if (err != null) updateError = err
                    } else {
                        updateError = "O APK baixado não é válido. Baixe novamente."
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val info = remote ?: return
    if (dismissed || info.versionCode <= BuildConfig.VERSION_CODE) return
    // Só aceita atualizações via HTTPS. Um APK em http:// seria baixado sem
    // proteção de transporte e a assinatura seria a única barreira.
    if (!info.apkUrl.isBlank() && !info.apkUrl.startsWith("https://")) {
        updateError = "A URL de download não usa HTTPS. Atualização cancelada."
        return
    }

    AlertDialog(
        onDismissRequest = { if (!downloading) dismissed = true },
        title = { Text("Nova versão disponível", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    buildString {
                        append("LiveGo ${info.versionName} está disponível.\n\n")
                        info.releaseNotes?.let { append(it).append("\n\n") }
                        append("Versão instalada: ${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE}).\n\n")
                        append("O download começa aqui mesmo — ao terminar, é só confirmar a instalação.")
                    },
                    fontSize = 14.sp,
                )
                if (downloading) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = AccentPurple,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Baixando atualização... $progress%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            if (downloading) {
                TextButton(onClick = {}) {
                    Text("Baixando...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                updateError?.let { msg ->
                    Text(msg, color = Color(0xFFEF4444), fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp))
                }
                Button(
                    onClick = {
                        val url = info.apkUrl.ifBlank {
                            "https://livego.lat/download/app.apk"
                        }
                        check(url.startsWith("https://")) { "URL de download deve ser HTTPS" }
                        updateError = null
                        progress = 0
                        finishedDownloadId = null
                        downloadId = startDownload(context, url)
                        if (downloadId == null) {
                            // Fallback: abre no navegador se o DownloadManager falhar
                            updateError = "Não foi possível iniciar o download interno."
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                ) { Text("Atualizar agora", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (!downloading) {
                TextButton(onClick = {
                    dismissed = true
                    updateError = null
                }) { Text("Depois") }
            }
        },
    )
}

// ── Download / instalação ──────────────────────────────────────────

private const val TAG = "UpdateChecker"

private val updatesDirName = "updates"

private fun apkFile(context: Context): File {
    // O FileProvider só libera este subdiretório. O APK fica isolado nele.
    val dir = File(context.getExternalFilesDir(null), updatesDirName).apply { mkdirs() }
    return File(dir, "livego-update.apk")
}

private fun canInstallPackages(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
        context.packageManager.canRequestPackageInstalls()

private fun startDownload(context: Context, url: String): Long? {
    return try {
        val file = apkFile(context)
        file.delete()
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle("LiveGo — atualização")
            .setDescription("Baixando nova versão do app")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationUri(Uri.fromFile(file))
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    } catch (_: Exception) {
        null
    }
}

/** Retorna (progresso 0-100, status). Null se o download sumiu. */
private fun queryProgress(context: Context, id: Long): Pair<Int, Int>? {
    return try {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = dm.query(DownloadManager.Query().setFilterById(id))
        cursor.use {
            if (it.moveToFirst()) {
                val status = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val total = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                val done = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                val pct = if (total > 0) ((done * 100) / total).toInt() else 0
                pct to status
            } else null
        }
    } catch (_: Exception) {
        null
    }
}

/** Confere o APK baixado contra o JSON publicado. Retorna a mensagem de erro ou null se OK. */
private fun verifyDownloadedApk(context: Context, info: RemoteVersion?): String? {
    val file = apkFile(context)
    if (!file.exists() || file.length() == 0L) return "O APK não foi baixado. Tente novamente."
    if (info == null) return null
    if (info.size > 0L && file.length() != info.size) {
        return "Download incompleto (${file.length()} de ${info.size} bytes). Tente novamente."
    }
    if (info.md5.isNotBlank() && !digestOf(file, "MD5").equals(info.md5, ignoreCase = true)) {
        return "O APK baixado está corrompido (md5 diferente). Tente novamente."
    }
    if (info.sha256.isNotBlank() && !digestOf(file, "SHA-256").equals(info.sha256, ignoreCase = true)) {
        return "O APK baixado está corrompido (sha256 diferente). Tente novamente."
    }
    return null
}

private fun digestOf(file: File, algorithm: String): String {
    val md = MessageDigest.getInstance(algorithm)
    file.inputStream().use { input ->
        val buf = ByteArray(1 shl 20)
        while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
}

private fun installApk(context: Context): String? {
    val file = apkFile(context)
    if (!file.exists() || file.length() == 0L) return "O APK não foi baixado. Tente novamente."
    return try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        null
    } catch (e: Exception) {
        Log.w(TAG, "Falha ao abrir instalador: ${e.message}")
        "Não foi possível abrir o instalador do Android."
    }
}

// ── Versão remota ──────────────────────────────────────────────────

private data class RemoteVersion(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val md5: String,
    val sha256: String,
    val size: Long,
    val releaseNotes: String?,
)

private fun fetchVersion(): RemoteVersion? {
    return try {
        val conn = URL("https://livego.lat/download/app-version.json?_=${System.currentTimeMillis()}")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.useCaches = false
        conn.setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
        conn.setRequestProperty("Pragma", "no-cache")
        val body = conn.inputStream.bufferedReader().readText()
        conn.disconnect()
        val json = JSONObject(body)
        RemoteVersion(
            versionCode = json.optInt("versionCode", 0),
            versionName = json.optString("versionName", ""),
            apkUrl = json.optString("apkUrl", ""),
            md5 = json.optString("md5", ""),
            sha256 = json.optString("sha256", ""),
            size = json.optLong("size", 0L),
            releaseNotes = json.optString("releaseNotes", "").ifBlank { null },
        )
    } catch (_: Exception) {
        null
    }
}
