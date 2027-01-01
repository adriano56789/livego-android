package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon

/** Réplica de components/settings/CopyrightScreen.tsx — só design. */
@Composable
fun CopyrightScreen(
    sections: List<Pair<String, String>> = emptyList(),
    contactEmail: String = "copyright@livego.com",
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(16.dp).height(1.dp).background(Color(0xFF1F2937)))
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
            Box(Modifier.size(40.dp).clickable(onClick = onBack), contentAlignment = androidx.compose.ui.Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color.White)
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            sections.forEach { (title, body) ->
                Column {
                    Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(body, color = Color(0xFFD1D5DB), fontSize = 14.sp)
                }
            }
            Column {
                Text(trRaw("Contato"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(trRaw("Para questões de direitos autorais, entre em contato:"), color = Color(0xFFD1D5DB), fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text(contactEmail, color = Color(0xFFC084FC), fontSize = 14.sp)
            }
        }
    }
}
