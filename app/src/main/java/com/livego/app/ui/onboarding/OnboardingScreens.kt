package com.livego.app.ui.onboarding

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*

// ════════════════════════════════════════════════════════════════════
// Fluxo de criação de conta estilo Google (web CreateAccount →
// ChooseGmail → CreatePassword → AddAccount)
// ════════════════════════════════════════════════════════════════════

@Composable
private fun GoogleHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("G", color = Color(0xFF4285F4), fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(trRaw("oogle"), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FloatingField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    Box(modifier) {
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = visualTransformation,
            trailingIcon = trailing,
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF8AB4F8),
                unfocusedBorderColor = Color(0xFF5F6368),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
        )
        if (value.isNotEmpty()) {
            Text(
                label, color = Color(0xFF8AB4F8), fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(y = (-6).dp)
                    .background(BgDark)
                    .padding(horizontal = 4.dp),
            )
        } else {
            Text(
                label, color = TextSecondary, fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun NextButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF8AB4F8),
            disabledContainerColor = Color(0xFF3C4043),
        ),
        shape = RoundedCornerShape(4.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
    ) {
        Text(text, color = if (enabled) Color.Black else Color(0xFF9AA0A6), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

// ── CreateAccountScreen — "Criar uma Conta do Google" (nome) ─────────
@Composable
fun CreateAccountScreen(onBack: () -> Unit, onNext: (String, String) -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = TextSecondary)
        }
        Spacer(Modifier.height(24.dp))
        Text(trRaw("Criar uma Conta"), color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(8.dp))
        Text(trRaw("Insira seu nome"), color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(40.dp))
        FloatingField(firstName, { firstName = it }, trRaw("Nome"))
        Spacer(Modifier.height(20.dp))
        FloatingField(lastName, { lastName = it }, trRaw("Sobrenome (opcional)"))
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            NextButton(trRaw("Avançar"), firstName.isNotBlank()) {
                onNext(firstName.trim(), lastName.trim())
            }
        }
    }
}

// ── ChooseGmailScreen — escolher e-mail Google ──────────────────────
@Composable
fun ChooseGmailScreen(
    onBack: () -> Unit,
    onNext: (String) -> Unit,
    suggestions: List<String> = listOf("", ""),
) {
    var selected by remember { mutableStateOf(suggestions.firstOrNull { it.isNotBlank() } ?: "create_own") }
    var customEmail by remember { mutableStateOf("") }
    val isNextDisabled = selected == "create_own" && customEmail.trim().isEmpty()

    Column(
        Modifier.fillMaxSize().background(BgDark).padding(horizontal = 32.dp).padding(top = 56.dp, bottom = 24.dp),
    ) {
        GoogleHeader()
        Spacer(Modifier.height(32.dp))
        Text(trRaw("Escolha um endereço de e-mail"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(8.dp))
        Text(trRaw("Selecione uma conta existente ou crie um novo Gmail"), color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        Column(Modifier.fillMaxWidth().border(0.5.dp, Color(0xFF3C4043))) {
            suggestions.filter { it.isNotBlank() }.forEach { email ->
                GmailRadioOption(email, selected == email) { selected = email }
                HorizontalDivider(color = Color(0xFF3C4043), thickness = 0.5.dp)
            }
            GmailRadioOption(trRaw("Criar meu próprio Gmail"), selected == "create_own") { selected = "create_own" }
        }
        if (selected == "create_own") {
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customEmail, onValueChange = { customEmail = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(trRaw("Criar Gmail"), color = TextFaint, fontSize = 14.sp) },
                    shape = RoundedCornerShape(4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8AB4F8), unfocusedBorderColor = Color(0xFF5F6368),
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    ),
                )
                Text(trRaw("@gmail.com"), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            NextButton(trRaw("Avançar"), !isNextDisabled) {
                onNext(if (selected == "create_own") trRaw("${customEmail.trim()}@gmail.com") else selected)
            }
        }
    }
}

@Composable
private fun GmailRadioOption(label: String, checked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(20.dp).border(2.dp, if (checked) Color(0xFF8AB4F8) else Color(0xFF5F6368), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF8AB4F8)))
        }
        Spacer(Modifier.width(16.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp)
    }
}

// ── CreatePasswordScreen — criar senha ───────────────────────────────
@Composable
fun CreatePasswordScreen(onBack: () -> Unit, onNext: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val mismatch = confirm.isNotEmpty() && password != confirm
    val disabled = password.length < 8 || password != confirm

    Column(
        Modifier.fillMaxSize().background(BgDark).padding(horizontal = 32.dp).padding(top = 56.dp, bottom = 24.dp),
    ) {
        GoogleHeader()
        Spacer(Modifier.height(32.dp))
        Text(trRaw("Crie uma senha"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(8.dp))
        Text(trRaw("Use pelo menos 8 caracteres"), color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        FloatingField(
            password, { password = it }, trRaw("Senha"),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(16.dp))
        FloatingField(
            confirm, { confirm = it }, trRaw("Confirmar senha"),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        )
        if (mismatch) {
            Spacer(Modifier.height(8.dp))
            Text(trRaw("As senhas não coincidem"), color = DangerRed, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showPassword = !showPassword }) {
            Box(
                Modifier.size(18.dp).border(2.dp, if (showPassword) Color(0xFF8AB4F8) else Color(0xFF5F6368), RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (showPassword) Text("✓", color = Color(0xFF8AB4F8), fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
            Text(trRaw("Mostrar senha"), color = TextSecondary, fontSize = 14.sp)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            NextButton(trRaw("Avançar"), !disabled) { onNext(password) }
        }
    }
}

// ── AddAccountScreen — "Fazer login" com e-mail ou telefone ─────────
@Composable
fun AddAccountScreen(
    onBack: () -> Unit,
    onLogin: (String) -> Unit,
    onCreateAccount: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Text(trRaw("Fazer login"), color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(12.dp))
        Text(
            trRaw("Use sua Conta Google. Ela será adicionada a este dispositivo e ficará disponível para outros apps."),
            color = TextSecondary, fontSize = 14.sp,
        )
        Spacer(Modifier.height(32.dp))
        Box {
            FloatingField(email, { email = it }, trRaw("E-mail ou telefone"))
            if (menuOpen) {
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .offset(y = 60.dp)
                        .width(280.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF3C3C3E))
                        .clickable { menuOpen = false },
                ) {
                    Text(
                        trRaw("Criar conta"), color = TextPrimary, fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().clickable {
                            menuOpen = false; onCreateAccount()
                        }.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Text(
                        trRaw("Usar outro dispositivo"), color = TextPrimary, fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            trRaw("Esqueceu seu e-mail?"), color = Color(0xFF8AB4F8), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable {},
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().clickable { menuOpen = !menuOpen },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(trRaw("Mais opções"), color = Color(0xFF8AB4F8), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = Color(0xFF8AB4F8), modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            NextButton(trRaw("Avançar"), email.isNotBlank()) { onLogin(email.trim()) }
        }
    }
}
