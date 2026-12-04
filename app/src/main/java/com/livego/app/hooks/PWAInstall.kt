package com.livego.app.hooks

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de hooks/usePWAInstall.ts — web-only (beforeinstallprompt).
// No Android o equivalente é a Play Store / app já instalado — mantido como
// stub com a mesma interface para as telas que o consomem não quebrarem.

enum class PwaInstallState { Hidden, CanPrompt, Installed }

class PwaInstall {
    private val _state = MutableStateFlow(PwaInstallState.Hidden)
    val state: StateFlow<PwaInstallState> = _state

    val canPrompt get() = _state.value == PwaInstallState.CanPrompt

    /** Web: dispara o prompt nativo. Android: no-op (app já instalado). */
    suspend fun prompt(): Boolean = false

    fun dismiss() { _state.value = PwaInstallState.Hidden }
    fun markInstalled() { _state.value = PwaInstallState.Installed }
}
