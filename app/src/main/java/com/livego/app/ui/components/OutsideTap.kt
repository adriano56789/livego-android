package com.livego.app.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Closes the soft keyboard when the user taps outside a text field.
 *
 * Read the focus manager inside a @Composable (e.g. `LocalFocusManager`)
 * and pass it here:
 *
 *   val focusManager = LocalFocusManager.current
 *   Box(modifier = Modifier.fillMaxSize().outsideTapToDismissKeyboard(focusManager)) { ... }
 *
 * The gesture only reacts to a tap that no other consumer handled, so
 * buttons, list rows (LazyColumn) and scrolling keep working normally.
 */
fun Modifier.outsideTapToDismissKeyboard(focusManager: androidx.compose.ui.focus.FocusManager): Modifier =
    outsideTapOnFocusClear(focusManager)

/**
 * Composable version: clears focus AND hides the IME explicitly via
 * LocalSoftwareKeyboardController, so the keyboard always retracts even
 * if focus was held by a non-text node. Use at the root of screens,
 * dialogs and bottom sheets (each window needs its own instance).
 */
@Composable
fun Modifier.outsideTapToDismissKeyboard(): Modifier {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val currentKeyboard by rememberUpdatedState(keyboardController)
    return this.pointerInput(focusManager) {
        detectTapGestures(onTap = {
            focusManager.clearFocus()
            currentKeyboard?.hide()
        })
    }
}

/**
 * Clears focus on a tap that no other consumer handled. The gesture never
 * consumes the tap, so a button or list row still receives its click.
 */
fun Modifier.outsideTapOnFocusClear(focusManager: androidx.compose.ui.focus.FocusManager): Modifier =
    this.pointerInput(focusManager) {
        detectTapGestures(onTap = { focusManager.clearFocus() })
    }
