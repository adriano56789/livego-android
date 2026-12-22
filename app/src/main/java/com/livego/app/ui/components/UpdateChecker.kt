package com.livego.app.ui.components

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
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

/**
 * Verificação de atualização do APK — equivalente ao update check do
 * app WebView antigo: busca app-version.json na VPS e, se o
 * versionCode remoto for maior, mostra modal "Atualizar agora".
 *
 * O download acontece DENTRO do app (DownloadManager) com barra de
 * progresso; ao terminar, o instalador do Android abre direto —
 * sem passar pelo navegador.
 */
@Composable
fun UpdateChecker() {
    var remote by remember { mutableStateOf<RemoteVersion?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0) }
    var downloadId by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current

    // Verifica ao abrir e a cada 30 min enquanto o app está aberto.
    // Também roda em builds debug (antes era ignorado por BuildConfig.DEBUG,
    // então o modal nunca aparecia em builds instalados via Android Studio).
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
                    installApk(context)
                } else if (p.second == DownloadManager.STATUS_FAILED) {
                    downloading = false
                    downloadId = null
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
                            installApk(ctx)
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

    // O aviso de atualização permanece visível dentro da sala até o
    // usuário agir (atualizar ou clicar em "Depois"), para que a pessoa
    // possa atualizar direto ali sem precisar procurar o APK.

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
                        downloadId = startDownload(context, url)
                        if (downloadId == null) {
                            // Fallback: abre no navegador se o DownloadManager falhar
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

private fun installApk(context: Context) {
    val file = apkFile(context)
    if (!file.exists() || file.length() == 0L) return
    try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Não abre o arquivo por caminho direto: isso concederia leitura
        // sem FileProvider e dependeria de permissão de armazenamento.
        Log.w(TAG, "Falha ao obter URI do FileProvider; instalação cancelada")
    }
}

// ── Versão remota ──────────────────────────────────────────────────

private data class RemoteVersion(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String?,
)

private fun fetchVersion(): RemoteVersion? {
    return try {
        val conn = URL("https://livego.lat/download/app-version.json")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.useCaches = false
        val body = conn.inputStream.bufferedReader().readText()
        conn.disconnect()
        val json = JSONObject(body)
        RemoteVersion(
            versionCode = json.optInt("versionCode", 0),
            versionName = json.optString("versionName", ""),
            apkUrl = json.optString("apkUrl", ""),
            releaseNotes = json.optString("releaseNotes", "").ifBlank { null },
        )
    } catch (_: Exception) {
        null
    }
}
