package com.livego.app.hooks

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.pm.PackageManager
import android.os.Build
import android.util.Rational
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de hooks/useNativePiP.ts — no Android o equivalente nativo é o
// Picture-in-Picture do Activity (API 26+ / 31+ autoEnter). Mesma máquina de
// estados: isSupported, isActive, enter/exit, aspect ratio, autoEnter on home.

class NativePiP(private val activityProvider: () -> Activity?) {
    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    fun isSupported(): Boolean {
        val a = activityProvider() ?: return false
        return a.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
    }

    /** requestPiP — entra em PiP (precisa de janela em foreground). */
    fun enterPiP(aspectWidth: Int = 9, aspectHeight: Int = 16): Boolean {
        val a = activityProvider() ?: return false
        if (!isSupported()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            a.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        ) {
            // autoEnter cobre o caso de fundo sem gesto — API 31+
        }
        return try {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(aspectWidth, aspectHeight))
                .build()
            a.enterPictureInPictureMode(params)
            _isActive.value = true
            true
        } catch (e: Exception) {
            false
        }
    }

    /** autoEnter — chamado no onUserLeaveHint/onStop para PiP automático ao ir p/ home. */
    fun autoEnterOnBackground(aspectWidth: Int = 9, aspectHeight: Int = 16) {
        if (!isSupported()) return
        enterPiP(aspectWidth, aspectHeight)
    }

    fun onEnter() { _isActive.value = true }
    fun onExit() { _isActive.value = false }
}
