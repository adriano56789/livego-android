package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/CreatePasswordScreen.tsx — criar senha (fluxo Google).
@Composable
fun CreatePasswordScreen(onBack: () -> Unit = {}, onNext: () -> Unit = {}, modifier: Modifier = Modifier) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(true) }

    val mismatch = confirm.isNotEmpty() && password != confirm
    val isNextDisabled = password.length < 8 || password != confirm

    Column(
        modifier = modifier.fillMaxSize().background(Color.Black).padding(horizontal = 32.dp).padding(top = 64.dp, bottom = 32.dp)
    ) {
        Column(modifier = Modifier.weight(1f).widthIn(max = 448.dp)) {
            Text(trRaw("Google"), color = Color.White, fontSize = 24.sp)
            Spacer(Modifier.height(32.dp))
            Text(trRaw("Crie uma senha forte"), color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Crie uma senha forte com uma combinação de letras, números e símbolos"), color = Color(0xFF9CA3AF), fontSize = 16.sp)
            Spacer(Modifier.height(40.dp))

            PasswordField(trRaw("Senha"), password, showPassword, { password = it }, mismatch)
            Spacer(Modifier.height(16.dp))
            PasswordField(trRaw("Confirmar"), confirm, showPassword, { confirm = it }, mismatch)

            if (mismatch) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⚠", color = Color(0xFFEF4444), fontSize = 14.sp)
                    Text(trRaw("As senhas não são iguais. Tente novamente."), color = Color(0xFFEF4444), fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
            // checkbox "Mostrar senha"
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(2.dp, if (showPassword) Color(0xFF3B82F6) else Color(0xFF9CA3AF), RoundedCornerShape(4.dp))
                        .background(if (showPassword) Color(0xFF3B82F6) else Color.Transparent)
                        .clickable { showPassword = !showPassword },
                    contentAlignment = Alignment.Center
                ) {
                    if (showPassword) Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(trRaw("Mostrar senha"), color = Color(0xFFE5E7EB), fontSize = 16.sp)
            }
        }
        Row(Modifier.fillMaxWidth().widthIn(max = 448.dp), horizontalArrangement = Arrangement.End) {
            Button(
                onClick = onNext,
                enabled = !isNextDisabled,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8AB4F8), disabledContainerColor = Color(0xFF3C4043)),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(trRaw("Avançar"), color = if (!isNextDisabled) Color.Black else Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun PasswordField(label: String, value: String, showPlain: Boolean, onChange: (String) -> Unit, error: Boolean) {
    val filled = value.isNotEmpty()
    val borderColor = if (error) Color(0xFFEF4444) else Color(0xFF4B5563)
    Box {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            visualTransformation = if (showPlain) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 14.dp)
                .border(1.dp, borderColor, RoundedCornerShape(4.dp))
                .padding(horizontal = 16.dp)
        )
        Text(
            label,
            color = if (error) Color(0xFFEF4444) else if (filled) Color(0xFF60A5FA) else Color(0xFF9CA3AF),
            fontSize = if (filled) 12.sp else 16.sp,
            modifier = Modifier
                .align(if (filled) Alignment.TopStart else Alignment.CenterStart)
                .offset(x = 16.dp, y = if (filled) (-8).dp else 0.dp)
                .background(Color.Black)
                .padding(horizontal = 4.dp)
        )
    }
}
