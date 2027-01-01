package com.livego.app.ui.screens.settings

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
import com.livego.app.ui.screens.i18n.trRaw
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.CheckIcon

/** Réplica de components/settings/LanguageSelectionModal.tsx — só design. */
@Composable
fun LanguageSelectionModal(
    isOpen: Boolean,
    currentLanguage: String = "pt",
    title: String = "",
    saveText: String = "",
    onClose: () -> Unit = {},
    onSave: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!isOpen) return
    var selected by remember(currentLanguage, isOpen) { mutableStateOf(currentLanguage) }

    Box(modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C1E)).padding(16.dp).clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title.ifBlank { trRaw("Idioma") }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseIcon(Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            listOf("pt" to "Português (Brasil)", "en" to "English", "es" to "Español", "fr" to "Français").forEach { (code, label) ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF2C2C2E)).clickable { selected = code }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    if (selected == code) CheckIcon(Modifier.size(24.dp), tint = Color(0xFFC084FC))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA)).clickable { onSave(selected) }.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text(saveText.ifBlank { trRaw("Salvar") }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
