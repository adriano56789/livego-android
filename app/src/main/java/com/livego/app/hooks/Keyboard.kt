package com.livego.app.hooks

import android.content.Context
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

// Réplica de hooks/useKeyboardInset.ts + useKeyboardRise.ts.
// Web: visualViewport + sonda fixed bottom. Android: WindowInsets.ime (ground truth do SO).

private const val LS_KEY = "lastKnownKeyboardHeight"

/** Última altura real do teclado persistida — equivalente ao localStorage do web. */
object KeyboardMemory {
    fun getLastKnown(context: Context): Int =
        context.getSharedPreferences("livego_kb", Context.MODE_PRIVATE).getInt(LS_KEY, 0)

    fun remember(context: Context, heightPx: Int) {
        if (heightPx <= 0) return
        val prefs = context.getSharedPreferences("livego_kb", Context.MODE_PRIVATE)
        val last = prefs.getInt(LS_KEY, 0)
        if (kotlin.math.abs(heightPx - last) < 2) return
        prefs.edit().putInt(LS_KEY, heightPx).apply()
    }
}

/**
 * useKeyboardInset — retorna a altura REAL do teclado em px (0 quando fechado).
 * No Android o WindowInsets.ime já é o ground truth (não precisa de sonda).
 */
@Composable
fun rememberKeyboardInset(): State<Int> {
    val density = LocalDensity.current
    val insets = WindowInsets.ime
    val bottomPx = with(density) { insets.getBottom(this).toInt() }
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(bottomPx) {
        if (bottomPx > 0) KeyboardMemory.remember(context, bottomPx)
    }
    return rememberUpdatedState(bottomPx)
}

/** useKeyboardRise — abre/fecha o composer colado no teclado real. */
class KeyboardRise(private val focusRequester: FocusRequester, private val focusManager: androidx.compose.ui.focus.FocusManager) {
    suspend fun open() {
        // Equivalente ao rAF duplo do web: dois frames antes do foco.
        delay(32)
        delay(32)
        focusRequester.requestFocus()
    }
    fun close() = focusManager.clearFocus()
}

@Composable
fun rememberKeyboardRise(): KeyboardRise {
    val fr = remember { FocusRequester() }
    val fm = LocalFocusManager.current
    return remember { KeyboardRise(fr, fm) }
}

/** Modifier que expõe o FocusRequester para o input do composer. */
fun Modifier.chatInputFocus(fr: FocusRequester): Modifier = this.focusRequester(fr)
