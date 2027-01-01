package com.livego.app.ui.login

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthResponse
import com.livego.app.data.AuthStore
import com.livego.app.data.LoginRequest
import com.livego.app.ui.theme.*
import com.livego.app.hooks.rememberKeyboardInset
import kotlinx.coroutines.launch

/**
 * Tela de login — mesmo visual do LoginScreen web: logo LiveGo,
 * "Top Streamers, Boas Vibrações!", botão entrar.
 * Auth: POST /api/auth/login {email,password} → JWT Bearer (igual PWA).
 */
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val imePx by rememberKeyboardInset()
    val imeDp = with(LocalDensity.current) { imePx.toDp() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0B2E), BgDark, Color(0xFF0B0B10))
                )
            )
            .padding(32.dp)
            .padding(bottom = imeDp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Logo
        Text(
            trRaw("LiveGo"),
            fontSize = 42.sp,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
        )
        Text(
            trRaw("Top Streamers, Boas Vibrações!"),
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 8.dp, bottom = 48.dp),
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(trRaw("E-mail")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentPink,
                unfocusedBorderColor = GlassWhite,
                focusedLabelColor = AccentPink,
            ),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(trRaw("Senha")) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentPink,
                unfocusedBorderColor = GlassWhite,
                focusedLabelColor = AccentPink,
            ),
        )

        error?.let {
            Text(it, color = Color(0xFFEF4444), fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = trRaw("Preencha e-mail e senha")
                    return@Button
                }
                loading = true
                error = null
                scope.launch {
                    try {
                        val res = ApiClient.api.login(LoginRequest(email.trim(), password))
                        if (res.success && res.token != null && res.user != null) {
                            AuthStore.login(res.user, res.token)
                            onLoginSuccess()
                        } else {
                            error = res.error ?: trRaw("Email ou senha inválidos")
                        }
                    } catch (e: retrofit2.HttpException) {
                        // Backend responde 401 com {"error":"Email ou senha inválidos"}
                        // — exibe a mensagem real em vez de erro genérico de rede.
                        val body = e.response()?.errorBody()?.string()
                        val msg = try {
                            com.google.gson.Gson().fromJson(body, AuthResponse::class.java)?.error
                        } catch (_: Exception) { null }
                        error = msg ?: trRaw("Email ou senha inválidos")
                    } catch (e: Exception) {
                        error = trRaw("Falha de conexão. Verifique sua internet.")
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(trRaw("Entrar"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            trRaw("Login/registro significa que você leu e concorda com o Contrato do Usuário e a Política de Privacidade"),
            fontSize = 10.sp,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}
