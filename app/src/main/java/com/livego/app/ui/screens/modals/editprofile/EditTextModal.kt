package com.livego.app.ui.screens.modals.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

/** Réplica de components/modals/edit-profile/EditTextModal.tsx — só design. */
@Composable
fun EditTextModal(
    isOpen: Boolean,
    title: String = "",
    initialValue: String = "",
    onClose: () -> Unit = {},
    onSave: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var value by remember { mutableStateOf(initialValue) }
    LaunchedEffect(isOpen, initialValue) { if (isOpen) value = initialValue }
    if (!isOpen) return

    EditProfileModalShell(title = title, onClose = onClose, modifier = modifier) {
        TextField(
            value = value, onValueChange = { value = it },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF2C2C2E), unfocusedContainerColor = Color(0xFF2C2C2E),
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color(0xFF9333EA), focusedTextColor = Color.White, unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
        ModalCancelSaveButtons(onCancel = onClose, onSave = { onSave(value) })
    }
}
