package com.livego.app.hooks

import android.content.Context
import android.graphics.Rect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val LS_KEY = "lastKnownKeyboardHeight"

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

@Composable
fun rememberKeyboardInset(): State<Int> {
    val density = LocalDensity.current
    val context = LocalContext.current
    val view = LocalView.current
    val state = remember { mutableIntStateOf(0) }

    // Altura REAL do teclado via WindowInsets.ime: sobe E desce (volta a 0
    // quando o teclado fecha). O valor NÃO pode ficar travado no último
    // conhecido — era isso que deixava as barras presas no alto para sempre.
    val insets = WindowInsets.ime
    val imePx = with(density) { insets.getBottom(this).toInt() }
    val currentImePx by rememberUpdatedState(imePx)

    // Fallback por global layout (cobre aparelhos que reportam ime = 0 com
    // adjustNothing). Também devolve 0 quando o teclado fecha.
    DisposableEffect(view) {
        val root = view.rootView
        val maxVisible = intArrayOf(0)
        val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
            val rect = Rect()
            root.getWindowVisibleDisplayFrame(rect)
            val visible = rect.height()
            if (visible > maxVisible[0]) maxVisible[0] = visible
            val globalKb = (maxVisible[0] - visible).coerceAtLeast(0)
            val kb = maxOf(currentImePx, globalKb)
            if (kb != state.intValue) state.intValue = kb
            if (kb > 0) KeyboardMemory.remember(context, kb)
        }
        root.viewTreeObserver.addOnGlobalLayoutListener(listener)
        // dispara uma vez
        listener.onGlobalLayout()
        onDispose { root.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }

    // WindowInsets.ime é o ground truth: aplica tanto a abertura quanto o
    // fechamento (0) imediatamente, sem esperar o próximo layout global.
    androidx.compose.runtime.LaunchedEffect(imePx) {
        if (imePx > 0) KeyboardMemory.remember(context, imePx)
        if (imePx != state.intValue) state.intValue = imePx
    }

    return rememberUpdatedState(state.intValue)
}

class KeyboardRise(private val focusRequester: androidx.compose.ui.focus.FocusRequester, private val focusManager: androidx.compose.ui.focus.FocusManager) {
    suspend fun open() {
        delay(32)
        delay(32)
        focusRequester.requestFocus()
    }
    fun close() = focusManager.clearFocus()
}

@Composable
fun rememberKeyboardRise(): KeyboardRise {
    val fr = remember { androidx.compose.ui.focus.FocusRequester() }
    val fm = LocalFocusManager.current
    return remember { KeyboardRise(fr, fm) }
}

fun Modifier.chatInputFocus(fr: androidx.compose.ui.focus.FocusRequester): Modifier = this.focusRequester(fr)