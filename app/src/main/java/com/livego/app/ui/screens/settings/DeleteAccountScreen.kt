package com.livego.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/DeleteAccountScreen.tsx — só design. */
@Composable
fun DeleteAccountScreen(
    warning: String = "Esta ação é permanente e não pode ser desfeita.",
    onBack: () -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var confirmText by remember { mutableStateOf("") }
    val isConfirmed = confirmText.equals("delete", ignoreCase = true)

    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(16.dp)) {
            Box(Modifier.size(40.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
        }
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Tem certeza?", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Text(warning, color = Color(0xFF9CA3AF), fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Text("Para confirmar, digite ", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                Text("DELETE", color = Color(0xFFF87171), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(" no campo abaixo.", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                TextField(
                    value = confirmText, onValueChange = { confirmText = it },
                    placeholder = { Text("DELETE", color = Color(0xFF6B7280)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF2C2C2E), unfocusedContainerColor = Color(0xFF2C2C2E),
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFFEF4444), focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                    .background(if (isConfirmed) Color(0xFFDC2626) else Color(0xFF374151))
                    .clickable(enabled = isConfirmed) { onDelete() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Excluir minha conta permanentemente",
                    color = if (isConfirmed) Color.White else Color(0xFF6B7280),
                    fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
