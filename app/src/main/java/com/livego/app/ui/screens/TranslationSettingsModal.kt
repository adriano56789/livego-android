package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.ChevronRightIcon
import com.livego.app.ui.screens.icons.CloseIcon

data class TranslationPrefs(val subtitles: Boolean = true, val chat: Boolean = true, val lang: String = "pt", val sourceLang: String = "pt")

private val LANGUAGES = listOf(
    "pt" to "Português", "en" to "English", "es" to "Español", "fr" to "Français",
    "de" to "Deutsch", "it" to "Italiano", "ja" to "日本語", "ko" to "한국어",
    "zh" to "中文", "ru" to "", "ar" to "العربية", "hi" to "हिन्दी"
)

// Réplica de components/TranslationSettingsModal.tsx — sheet #131124, 2 passos.
@Composable
fun TranslationSettingsModal(
    isOpen: Boolean,
    prefs: TranslationPrefs = TranslationPrefs(),
    onClose: () -> Unit = {},
    onPrefsChange: (TranslationPrefs) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    var step by remember { mutableStateOf("settings") } // settings|language|source

    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            if (step == "settings") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(trRaw("Tradução"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        CloseIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFD1D5DB))
                    }
                }
                Spacer(Modifier.height(24.dp))
                // Traduzir legendas
                SettingsCard {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Traduzir legendas"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        WebToggle(prefs.subtitles) { onPrefsChange(prefs.copy(subtitles = !prefs.subtitles)) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                // Selecionar idioma
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { step = "language" }.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trRaw("Selecionar idioma"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(LANGUAGES.firstOrNull { it.first == prefs.lang }?.second ?: prefs.lang, color = Color(0xFFD1D5DB), fontSize = 13.sp)
                            Spacer(Modifier.width(8.dp))
                            ChevronRightIcon(modifier = Modifier.size(16.dp), tint = Color(0xFF6B7280))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                // Idioma falado pela host
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { step = "source" }.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trRaw("Idioma falado pela host"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(LANGUAGES.firstOrNull { it.first == prefs.sourceLang }?.second ?: prefs.sourceLang, color = Color(0xFFD1D5DB), fontSize = 13.sp)
                            Spacer(Modifier.width(8.dp))
                            ChevronRightIcon(modifier = Modifier.size(16.dp), tint = Color(0xFF6B7280))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                // Traduzir bate-papo
                SettingsCard {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Traduzir bate-papo"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        WebToggle(prefs.chat) { onPrefsChange(prefs.copy(chat = !prefs.chat)) }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).clickable { step = "settings" }, contentAlignment = Alignment.Center) {
                            BackIcon(modifier = Modifier.size(16.dp), tint = Color(0xFFD1D5DB))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(if (step == "source") trRaw("Idioma falado pela host") else trRaw("Selecionar idioma"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    }
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        CloseIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFD1D5DB))
                    }
                }
                Spacer(Modifier.height(24.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.02f))
                ) {
                    LANGUAGES.forEachIndexed { i, (code, name) ->
                        val selected = if (step == "source") prefs.sourceLang == code else prefs.lang == code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPrefsChange(if (step == "source") prefs.copy(sourceLang = code) else prefs.copy(lang = code)); step = "settings" }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, color = if (selected) Color.White else Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                            if (selected) Text("●", color = Color(0xFF911EFF), fontSize = 14.sp)
                        }
                        if (i < LANGUAGES.lastIndex) Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Color.White.copy(alpha = 0.04f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.02f)),
        content = content
    )
}

@Composable
fun WebToggle(active: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFF911EFF) else Color(0xFF3F3F46))
            .clickable { onToggle() }
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
                .align(if (active) Alignment.CenterEnd else Alignment.CenterStart)
        )
    }
}
