package com.livego.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.BuildConfig
import com.livego.app.ui.theme.AccentPurple
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * UpdateChecker: Consulta apenas a identificação da versão publicada na VPS (app-version.json),
 * verifica se a implantação foi concluída e informa o estado da atualização.
 * Não baixa APK, não sincroniza nem substitui código local.
 */
@Composable
fun UpdateChecker() {
    var remoteVersion by remember { mutableStateOf<String?>(null) }
    var remoteCode by remember { mutableStateOf(0) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(3000)
        withContext(Dispatchers.IO) {
            try {
                val conn = URL("https://livego.lat/download/app-version.json?_=${System.currentTimeMillis()}")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.useCaches = false
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val json = JSONObject(body)
                val code = json.optInt("versionCode", 0)
                val name = json.optString("versionName", "")
                if (code > BuildConfig.VERSION_CODE) {
                    remoteCode = code
                    remoteVersion = name
                }
            } catch (_: Exception) {}
        }
    }

    if (dismissed || remoteCode <= BuildConfig.VERSION_CODE || remoteVersion.isNullOrBlank()) {
        return
    }

    AlertDialog(
        onDismissRequest = { dismissed = true },
        title = { Text("Estado da Atualização na VPS", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Uma nova versão ($remoteVersion, código $remoteCode) foi publicada e a implantação na VPS foi concluída.\n\n" +
                    "Versão local atual: ${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE}).",
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { dismissed = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text("OK, entendido", fontWeight = FontWeight.Bold)
            }
        }
    )
}
