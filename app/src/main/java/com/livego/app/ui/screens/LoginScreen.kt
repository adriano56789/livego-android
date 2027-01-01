package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.LiveGoLogo
import androidx.compose.ui.draw.clip

// Réplica de components/LoginScreen.tsx
@Composable
fun LoginScreen(
    isRegistering: Boolean = false,
    reason: String = "",
    isLoading: Boolean = false,
    error: String = "",
    onLogin: (email: String, password: String, name: String) -> Unit = { _, _, _ -> },
    onToggleRegister: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF110F13))
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .padding(horizontal = 24.dp)
                .padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            onBack?.let {
                Row(
                    modifier = Modifier.align(Alignment.Start).clickable { it() }.padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackIcon(modifier = Modifier.size(16.dp), tint = Color.White.copy(alpha = 0.6f))
                    Spacer(Modifier.width(8.dp))
                    Text(trRaw("Continuar explorando"), color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            LiveGoLogo(modifier = Modifier.width(160.dp).height(64.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                trRaw("EXPERIÊNCIA VIP"),
                color = Color.Transparent,
                fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Color(0xFFA855F7), Color(0xFFEC4899))))
                    .let { m -> m } // gradiente de texto aproximado via brush no bg
            )
            Spacer(Modifier.height(40.dp))

            if (reason.isNotEmpty()) {
                Text(
                    reason, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (isRegistering) {
                    WebInput(name, { name = it }, trRaw("Nome"), KeyboardType.Text)
                }
                WebInput(email, { email = it }, trRaw("E-mail"), KeyboardType.Email)
                WebInput(password, { password = it }, if (isRegistering) trRaw("Criar senha") else trRaw("Senha"), KeyboardType.Password)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFD900FF), Color(0xFFF60172))))
                        .clickable(enabled = !isLoading) { onLogin(email, password, name) }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when {
                            isLoading -> if (isRegistering) trRaw("Criando...") else trRaw("Entrando...")
                            isRegistering -> trRaw("CRIAR CONTA")
                            else -> "ENTRAR"
                        },
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
            Text(
                if (isRegistering) trRaw("Já tem acesso?") else trRaw("Ainda não tem acesso?"),
                color = Color(0xFF646168), fontSize = 13.sp
            )
            if (error.isNotEmpty()) {
                Text(error, color = Color(0xFFFF275A), fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onToggleRegister() }) {
                Text(if (isRegistering) trRaw("FAZER LOGIN") else trRaw("CRIAR CONTA AGORA"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.1f)))
            }
        }

        Text(
            trRaw("LIVENZA © 2024 - PRIVATE ACCESS"),
            color = Color(0xFF2A272E), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
        )
    }
}

@Composable
private fun WebInput(value: String, onChange: (String) -> Unit, placeholder: String, keyboardType: KeyboardType) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = Color(0xFF716E75), fontSize = 14.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (keyboardType == KeyboardType.Password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF1B191E),
            unfocusedContainerColor = Color(0xFF1B191E),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color(0xFFD900FF)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    )
}
