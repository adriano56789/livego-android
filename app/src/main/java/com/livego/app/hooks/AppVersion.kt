package com.livego.app.hooks

import android.content.Context
import com.livego.app.data.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Réplica de hooks/useAppVersion.ts — checagem de versão a cada 60s + flags.
// localStorage → SharedPreferences; sessionStorage → prefs separadas (mesmo ciclo de vida).

private const val VERSION_KEY = "livego_version"
private const val RELOAD_FLAG = "livego_reload_flag"
private const val CHECK_INTERVAL_MS = 60_000L

class AppVersionChecker(private val context: Context) {
    private val prefs = context.getSharedPreferences("livego_version", Context.MODE_PRIVATE)
    private val sessionPrefs = context.getSharedPreferences("livego_version_session", Context.MODE_PRIVATE)

    private val _updateAvailable = MutableStateFlow(false)
    val updateAvailable: StateFlow<Boolean> = _updateAvailable
    private val _latestVersion = MutableStateFlow("")
    val latestVersion: StateFlow<String> = _latestVersion

    private var job: Job? = null

    /** Inicia o loop de 60s — chamar no start/foreground da Activity. */
    fun start(scope: CoroutineScope, onForeground: () -> Boolean = { true }) {
        stop()
        job = scope.launch(Dispatchers.IO) {
            check(onForeground)
            while (true) {
                delay(CHECK_INTERVAL_MS)
                check(onForeground)
            }
        }
    }

    fun stop() { job?.cancel(); job = null }

    private suspend fun check(onForeground: () -> Boolean) {
        if (!onForeground()) return
        val info = fetchVersion() ?: return
        val version = info["version"]?.toString() ?: return

        // Recarregou após "Atualizar agora": registra e não mostra modal.
        if (sessionPrefs.getString(RELOAD_FLAG, null) != null) {
            sessionPrefs.edit().remove(RELOAD_FLAG).apply()
            prefs.edit().putString(VERSION_KEY, version).apply()
            _updateAvailable.value = false
            return
        }

        val stored = prefs.getString(VERSION_KEY, null)
        if (stored == null) {
            prefs.edit().putString(VERSION_KEY, version).apply()
            _updateAvailable.value = false
            return
        }
        // ⚠️ NÃO grava aqui — só marca. A gravação acontece só após reload intencional.
        _latestVersion.value = version
        _updateAvailable.value = stored != version
    }

    private suspend fun fetchVersion(): Map<String, Any?>? = try {
        ApiClient.api.getAppVersion()
    } catch (_: Exception) { null }

    /** markVersionReloadFlag — chamar antes do reload após o usuário clicar em atualizar. */
    fun markReloadFlag() {
        sessionPrefs.edit().putString(RELOAD_FLAG, "1").apply()
    }
}
