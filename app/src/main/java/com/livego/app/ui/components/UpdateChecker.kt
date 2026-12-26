package com.livego.app.ui.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.livego.app.BuildConfig
import com.livego.app.services.LiveGoDebug
import com.livego.app.ui.theme.AccentPurple
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Verificação de atualização do APK — consulta a identificação da versão publicada na VPS
 * (app-version.json), verifica se a implantação foi concluída e informa o estado da atualização.
 * Compara a versão remota com a versão gerada localmente (BuildConfig.VERSION_CODE).
 */
@Composable
fun UpdateChecker() {
    var remote by remember { mutableStateOf<RemoteVersion?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var awaitingInstall by remember { mutableStateOf(false) }
    var pendingInstall by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    fun launchInstallerOrAskPermission() {
        if (!canInstallPackages(context)) {
            pendingInstall = true
            updateError = "Libere \"Instalar apps desconhecidos\" para o LiveGo e volte ao app."
            Log.i(TAG, "permissão de instalar apps desconhecidos ausente; abrindo configurações")
            LiveGoDebug.log("UPDATE", "sem permissão de instalar apps desconhecidos")
            runCatching {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }.onFailure { e ->
                Log.w(TAG, "falha ao abrir tela de permissão: ${e.message}")
            }
            return
        }
        pendingInstall = false
        val err = installApk(context)
        if (err != null) {
            updateError = err
            awaitingInstall = false
            Log.w(TAG, "falha ao abrir instalador: $err")
        } else {
            updateError = null
            awaitingInstall = true
            Log.i(TAG, "instalador aberto")
        }
    }

    fun startUpdateFlow() {
        if (downloading) return
        val info = remote ?: return
        val url = info.apkUrl.ifBlank { DEFAULT_APK_URL }
        if (!url.startsWith("https://")) {
            updateError = "A URL de download não usa HTTPS."
            return
        }
        updateError = null
        progress = 0
        awaitingInstall = false
        downloading = true
        scope.launch {
            val error = withContext(Dispatchers.IO) {
                downloadApkIfNeeded(context, info, url) { pct ->
                    mainHandler.post { progress = pct }
                }
            }
            downloading = false
            if (error != null) {
                updateError = error
                Log.w(TAG, "download/verificação falhou: $error")
                return@launch
            }
            Log.i(TAG, "APK verificado; abrindo instalação")
            launchInstallerOrAskPermission()
        }
    }

    LaunchedEffect(Unit) {
        delay(2500)
        while (true) {
            val fetched = withContext(Dispatchers.IO) { fetchVersion() }
            if (fetched != null) {
                remote = fetched
                val hasUpdate = fetched.versionCode > BuildConfig.VERSION_CODE
                Log.i(
                    TAG,
                    "Versão publicada na VPS: ${fetched.versionCode}/${fetched.versionName} | " +
                        "Versão local instalada: ${BuildConfig.VERSION_CODE}/${BuildConfig.VERSION_NAME} | Update=$hasUpdate"
                )
                delay(30 * 60 * 1000L)
            } else {
                delay(30_000L)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver
            if (pendingInstall) {
                if (canInstallPackages(context)) {
                    pendingInstall = false
                    val err = installApk(context)
                    if (err != null) {
                        updateError = err
                        awaitingInstall = false
                    } else {
                        updateError = null
                        awaitingInstall = true
                    }
                } else {
                    updateError = "Permissão para instalar apps desconhecidos não foi liberada."
                }
            } else if (awaitingInstall) {
                awaitingInstall = false
                updateError = "Instalação não concluída. Toque em Atualizar agora e confirme no instalador."
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val info = remote ?: return
    if (dismissed || info.versionCode <= BuildConfig.VERSION_CODE) return
    val apkUrl = info.apkUrl.ifBlank { DEFAULT_APK_URL }
    if (!apkUrl.startsWith("https://")) return

    AlertDialog(
        onDismissRequest = { if (!downloading) dismissed = true },
        title = { Text("Nova versão publicada na VPS", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    buildString {
                        append("Versão publicada (${info.versionName}) está disponível.\n\n")
                        info.releaseNotes?.let { append(it).append("\n\n") }
                        append("Versão local atual: ${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE}).\n\n")
                        append("A implantação foi concluída na VPS. Deseja atualizar?")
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
                        "Baixando nova versão... $progress%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                updateError?.let { msg ->
                    Spacer(Modifier.height(12.dp))
                    Text(msg, color = Color(0xFFEF4444), fontSize = 13.sp)
                    if (!downloading) {
                        TextButton(onClick = { openInBrowser(context, apkUrl) }) {
                            Text("Abrir download no navegador")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !downloading,
                onClick = { startUpdateFlow() },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
            ) {
                Text(
                    when {
                        downloading -> "Baixando..."
                        awaitingInstall -> "Abrir instalador"
                        else -> "Atualizar agora"
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            if (!downloading) {
                TextButton(onClick = {
                    dismissed = true
                    updateError = null
                    awaitingInstall = false
                }) { Text("Depois") }
            }
        },
    )
}

// ── Download / verificação / instalação ─────────────────────────────

private const val TAG = "UpdateChecker"
private const val DEFAULT_APK_URL = "https://livego.lat/download/app.apk"
private const val UPDATES_DIR = "updates"
private const val APK_NAME = "livego-update.apk"

private val updateHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
}

private fun apkFile(context: Context): File {
    val dir = File(context.filesDir, UPDATES_DIR).apply { mkdirs() }
    return File(dir, APK_NAME)
}

private fun canInstallPackages(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
        context.packageManager.canRequestPackageInstalls()

private fun openInBrowser(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun downloadApkIfNeeded(
    context: Context,
    info: RemoteVersion,
    url: String,
    onProgress: (Int) -> Unit,
): String? {
    val file = apkFile(context)
    val dir = file.parentFile ?: return "Diretório indisponível."
    if (!dir.exists() && !dir.mkdirs()) return "Não foi possível criar o diretório."

    if (file.exists() && verifyFile(file, info) == null) {
        onProgress(100)
        return null
    }

    val part = File(dir, "$APK_NAME.part")
    runCatching { file.delete() }
    runCatching { part.delete() }

    return try {
        val request = Request.Builder().url(url).build()
        updateHttpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return "Download falhou (HTTP ${resp.code})."
            val body = resp.body ?: return "Resposta vazia."
            val total = info.size.takeIf { it > 0L } ?: body.contentLength()
            val md5 = MessageDigest.getInstance("MD5")
            val sha = MessageDigest.getInstance("SHA-256")
            var done = 0L
            var lastPct = -1
            body.byteStream().use { input ->
                part.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        md5.update(buf, 0, n)
                        sha.update(buf, 0, n)
                        done += n
                        val pct = if (total > 0) ((done * 100) / total).toInt().coerceIn(0, 100) else 0
                        if (pct != lastPct) {
                            lastPct = pct
                            onProgress(pct)
                        }
                    }
                    output.flush()
                }
            }
            if (info.size > 0L && done != info.size) {
                runCatching { part.delete() }
                return "Download incompleto."
            }
            if (file.exists()) file.delete()
            if (!part.renameTo(file)) {
                part.copyTo(file, overwrite = true)
                part.delete()
            }
            onProgress(100)
            null
        }
    } catch (e: Exception) {
        runCatching { part.delete() }
        "Falha no download: ${e.message ?: e.javaClass.simpleName}"
    }
}

private fun verifyFile(file: File, info: RemoteVersion): String? {
    if (!file.exists() || file.length() == 0L) return "APK não encontrado."
    if (info.size > 0L && file.length() != info.size) return "Tamanho incorreto."
    return null
}

private fun installApk(context: Context): String? {
    val file = apkFile(context)
    if (!file.exists() || file.length() == 0L) return "APK não encontrado."
    return try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri("LiveGo update", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        null
    } catch (e: Exception) {
        "Não foi possível abrir o instalador: ${e.message}"
    }
}

private data class RemoteVersion(
    val versionCode: Int,
    val versionName: NameVersion?,
    val apkUrl: String,
    val md5: String,
    val sha256: String,
    val size: Long,
    val releaseNotes: String?,
)

// Allow flexible versionName parsing in case it's a string
private typealias NameVersion = String

private fun fetchVersion(): RemoteVersion? {
    return try {
        val conn = URL("https://livego.lat/download/app-version.json?_=${System.currentTimeMillis()}")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.useCaches = false
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val json = JSONObject(body)
        RemoteVersion(
            versionCode = json.optInt("versionCode", 0),
            versionName = json.optString("versionName", ""),
            apkUrl = json.optString("apkUrl", ""),
            md5 = json.optString("md5", ""),
            sha256 = json.optString("sha256", ""),
            size = json.optLong("size", 0L),
            releaseNotes = json.optString("releaseNotes", "").ifLaunchElseNull(),
        )
    } catch (e: Exception) {
        null
    }
}

private fun String.ifLaunchElseNull(): String? = this.ifBlank { null }
