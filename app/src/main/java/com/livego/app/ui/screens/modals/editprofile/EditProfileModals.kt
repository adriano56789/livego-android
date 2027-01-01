package com.livego.app.ui.screens.modals.editprofile

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon

/** Base compartilhada dos modais de edição de perfil (bg #1c1c1e, rounded-2xl). */
@Composable
internal fun EditProfileModalShell(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E)).padding(16.dp)
                .clickable(enabled = false) {}
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CloseIcon(Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFF9CA3AF))
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
internal fun ModalCancelSaveButtons(onCancel: () -> Unit, onSave: () -> Unit, showCancel: Boolean = true) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        if (showCancel) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF4B5563))
                    .clickable { onCancel() }.padding(horizontal = 24.dp, vertical = 8.dp)
            ) { Text(trRaw("Cancelar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.width(12.dp))
        }
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA))
                .clickable { onSave() }.padding(horizontal = 24.dp, vertical = 8.dp)
        ) { Text(trRaw("Salvar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
    }
}

/** Select estilo web: bg #2c2c2e, borda gray-600, rounded-md, p-3. */
@Composable
internal fun EditProfileDropdown(
    value: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF2C2C2E)).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(6.dp))
                .clickable { expanded = true }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(value, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text("▾", color = Color(0xFF9CA3AF), fontSize = 12.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (v, label) ->
                DropdownMenuItem(
                    text = { Text(label, color = if (v == value) Color(0xFFC084FC) else Color.White, fontSize = 14.sp) },
                    onClick = { onSelect(v); expanded = false }
                )
            }
        }
    }
}
