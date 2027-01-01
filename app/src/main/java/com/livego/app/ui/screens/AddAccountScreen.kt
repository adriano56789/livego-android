package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.LiveGoLogo

// Réplica de components/AddAccountScreen.tsx — tela "Fazer login" do fluxo de contas
@Composable
fun AddAccountScreen(
    email: String = "",
    onEmailChange: (String) -> Unit = {},
    isMenuOpen: Boolean = false,
    onMenuToggle: () -> Unit = {},
    onLogin: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LiveGoLogo(modifier = Modifier.size(width = 64.dp, height = 38.dp))
            }
            Spacer(Modifier.height(40.dp))
            Text(trRaw("Fazer login"), color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                trRaw("Use sua Conta do Google. Ela será adicionada a este dispositivo e vai estar disponível para outros apps do Google."),
                color = Color(0xFFD1D5DB), fontSize = 16.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Mais informações sobre como usar sua conta"), color = Color(0xFF60A5FA), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(40.dp))

            // input com label flutuante (label sobe quando há texto)
            Box {
                androidx.compose.foundation.text.BasicTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 14.dp)
                        .border(1.dp, Color(0xFF6B7280), RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp)
                )
                Text(
                    trRaw("E-mail ou telefone"),
                    color = if (email.isNotEmpty()) Color(0xFF60A5FA) else Color(0xFF9CA3AF),
                    fontSize = if (email.isNotEmpty()) 12.sp else 16.sp,
                    modifier = Modifier
                        .align(if (email.isNotEmpty()) Alignment.TopStart else Alignment.CenterStart)
                        .offset(x = 12.dp, y = if (email.isNotEmpty()) (-8).dp else 0.dp)
                        .background(Color.Black)
                        .padding(horizontal = 4.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(trRaw("Esqueceu seu e-mail?"), color = Color(0xFF60A5FA), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }

        // Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                if (isMenuOpen) {
                    Column(
                        modifier = Modifier
                            .width(224.dp)
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF3C3C3E))
                    ) {
                        Text(
                            trRaw("Para uso pessoal"),
                            color = Color(0xFFE5E7EB), fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth().clickable { onCreateAccount() }.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                        Text(
                            trRaw("Para trabalho ou empresa"),
                            color = Color(0xFFE5E7EB), fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth().clickable { onCreateAccount() }.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
                Text(
                    trRaw("Criar conta"),
                    color = Color(0xFF60A5FA), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onMenuToggle() }.padding(8.dp)
                )
            }
            Button(
                onClick = onLogin,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(trRaw("Avançar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
