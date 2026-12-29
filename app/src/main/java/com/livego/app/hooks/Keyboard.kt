package com.livego.app.hooks

import android.content.Context
import android.graphics.Rect
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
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

/**
 * Altura do teclado em px.
 *
 * Regra importante com android:windowSoftInputMode="adjustResize":
 * - quando o sistema redimensiona a janela, as barras ancoradas no bottom já
 *   ficam acima do teclado. O offset manual DEVE ser 0, senão ajusta duas vezes.
 * - em aparelhos que ignoram adjustResize (janela não encolhe), usamos
 *   WindowInsets.ime + medição por global layout para subir a barra.
 *
 * Assim serve tanto para sala ao vivo, sala de voz, PK, chat privado quanto
 * para o modal de chat privado dentro da live.
 */
@Composable
fun rememberKeyboardInset(): State<Int> {
    val context = LocalContext.current
    val view = LocalView.current
    val state = remember { mutableIntStateOf(0) }

    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            if (!view.isAttachedToWindow) return@OnGlobalLayoutListener
            val rect = Rect()
            view.getWindowVisibleDisplayFrame(rect)
            val loc = IntArray(2)
            view.getLocationOnScreen(loc)
            val viewBottom = loc[1] + view.height
            // Quantidade da janela do app realmente coberta pelo teclado.
            // Se adjustResize redimensionou a janela, o conteúdo já termina
            // acima do teclado e o overlap é 0 — não podemos somar offset de
            // novo (era isso que fazia a barra "Diga oi..." flutuar no chat).
            val overlap = (viewBottom - rect.bottom).coerceAtLeast(0)
            if (overlap != state.intValue) state.intValue = overlap
            if (overlap > 0) KeyboardMemory.remember(context, overlap)
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        listener.onGlobalLayout()
        onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }

    return rememberUpdatedState(state.intValue)
}

/**
 * Visibilidade real do IME (true quando o teclado está aberto),
 * independente de a janela redimensionar ou não.
 */
@Composable
fun rememberImeVisible(): State<Boolean> {
    val density = LocalDensity.current
    val view = LocalView.current
    val imePx = with(density) { WindowInsets.ime.getBottom(this) }
    val visibleByInsets by rememberUpdatedState(imePx > 0)
    val visible = remember { mutableStateOf(false) }
    val maxVisible = remember { intArrayOf(0) }

    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            if (!view.isAttachedToWindow) return@OnGlobalLayoutListener
            val rect = Rect()
            view.getWindowVisibleDisplayFrame(rect)
            val current = rect.height()
            if (current > maxVisible[0]) maxVisible[0] = current
            val threshold = (maxVisible[0] * 0.15f).toInt().coerceAtLeast(120)
            val byFrame = maxVisible[0] > 0 && current < maxVisible[0] - threshold
            val open = visibleByInsets || byFrame
            if (visible.value != open) visible.value = open
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        listener.onGlobalLayout()
        onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    LaunchedEffect(visibleByInsets) {
        if (visibleByInsets && !visible.value) visible.value = true
    }
    return visible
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
