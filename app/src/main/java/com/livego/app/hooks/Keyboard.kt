package com.livego.app.hooks

import android.content.Context
import android.graphics.Rect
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
    val density = LocalDensity.current
    val context = LocalContext.current
    val view = LocalView.current
    val state = remember { mutableIntStateOf(0) }
    val resizedBySystem = remember { mutableStateOf(false) }

    val insets = WindowInsets.ime
    val imePx = with(density) { insets.getBottom(this).toInt() }
    val currentImePx by rememberUpdatedState(imePx)

    DisposableEffect(view) {
        val root = view.rootView
        val maxVisible = intArrayOf(0)
        val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
            val rect = Rect()
            root.getWindowVisibleDisplayFrame(rect)
            val visible = rect.height()
            val rootH = root.height
            if (visible > maxVisible[0]) maxVisible[0] = visible

            // Nesta app a Activity não redimensiona a janela quando o teclado
            // abre/recolhe (adjustResize com keyboardHidden em configChanges):
            // o View mantém a altura cheia e a área visível encolhe. Então a
            // altura do teclado é sempre a diferença entre a altura visível
            // máxima e a atual. A checagem de "janela redimensionada" fica
            // só para os aparelhos que realmente encolhem a janela.
            val keyboardOpen = rootH > 0 && visible < rootH - 1
            val resized = (rootH > 0 && kotlin.math.abs(rootH - visible) < (rootH * 0.12f)) &&
                !keyboardOpen
            resizedBySystem.value = resized

            // Altura do teclado = altura visivel maxima menos a visivel atual.
            // No passado isso era 0 quando a janela encolhia pela janela
            // inteira, que e o caso normal com keyboardHidden em configChanges.
            val globalKb = if (resized) 0 else (maxVisible[0] - visible).coerceAtLeast(0)
            val kb = if (resized) 0 else maxOf(currentImePx, globalKb)
            // O IME fecha sozinho no fim do KeyEvent de "send".
            if (kb != state.intValue) state.intValue = kb
            if (kb > 0) KeyboardMemory.remember(context, kb)
        }
        root.viewTreeObserver.addOnGlobalLayoutListener(listener)
        listener.onGlobalLayout()
        onDispose { root.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }

    // WindowInsets.ime é a fonte imediata (abre E fecha), mas só é aplicada
    // quando o sistema NÃO redimensionou a janela.
    LaunchedEffect(imePx, resizedBySystem.value) {
        if (imePx > 0) KeyboardMemory.remember(context, imePx)
        val kb = if (resizedBySystem.value) 0 else imePx
        if (kb != state.intValue) state.intValue = kb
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
    val imePx = with(density) { WindowInsets.ime.getBottom(this) }
    return rememberUpdatedState(imePx > 0)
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
