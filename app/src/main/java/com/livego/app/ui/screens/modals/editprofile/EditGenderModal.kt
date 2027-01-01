package com.livego.app.ui.screens.modals.editprofile

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CheckIcon

/** Réplica de components/modals/edit-profile/EditGenderModal.tsx — só design. */
@Composable
fun EditGenderModal(
    isOpen: Boolean,
    initialValue: String = "not_specified",
    onClose: () -> Unit = {},
    onSave: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var value by remember { mutableStateOf(initialValue.ifEmpty { "not_specified" }) }
    LaunchedEffect(isOpen, initialValue) { if (isOpen) value = initialValue.ifEmpty { "not_specified" } }
    if (!isOpen) return

    val options = listOf(
        "male" to trRaw("Masculino"),
        "female" to trRaw("Feminino"),
        "not_specified" to trRaw("Não especificado"),
    )

    EditProfileModalShell(title = trRaw("Gênero"), onClose = onClose, modifier = modifier) {
        options.forEach { (code, label) ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF2C2C2E))
                    .clickable { value = code }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                if (value == code) CheckIcon(Modifier.size(24.dp), tint = Color(0xFFC084FC))
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA))
                    .clickable { onSave(value) }.padding(horizontal = 24.dp, vertical = 8.dp)
            ) { Text(trRaw("Salvar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}
