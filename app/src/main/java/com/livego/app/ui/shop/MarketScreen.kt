package com.livego.app.ui.shop

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.google.gson.JsonParser
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.components.outsideTapToDismissKeyboard
import com.livego.app.ui.modals.bodyToMap
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.Instant
import kotlin.math.ceil

// ══════════════════════════════════════════════════════════════════
// Loja (MarketScreen web — livego.lat/profile/market)
// Header "Loja" + Mochila, preview do avatar com quadro, abas
// Quadro de avatar / Carro / Bolha / Anel, grid 3×3 de quadros,
// cards de bolhas (ShopCard), footer com saldo + ação, modais
// Experimentar / Comprar / Presentear. 100% nativo Compose.
// ══════════════════════════════════════════════════════════════════

private val MarketBg = Color(0xFF000000)
private val MarketCard = Color(0xFF161618)
private val MarketCardSel = Color(0xFF222226)
private val MarketTabOff = Color(0xFF1C1C1E)
private val MarketGray400 = Color(0xFF9CA3AF)
private val MarketGray300 = Color(0xFFD1D5DB)
private val MarketGreen = Color(0xFF2EBC5B)
private val MarketAmber = Color(0xFFFBBF24)

private val MARKET_TABS = listOf("Quadro de avatar", "Carro", "Bolha", "Anel")

// ── FALLBACK_FRAMES do web (shopAPI.ts) — nome → id/componente ──────
private data class FrameVisual(val emoji: String, val c1: Color, val c2: Color)

private data class MarketFrame(
    val id: String,
    val name: String,
    val price: Int,
    val duration: Int,
    val visual: FrameVisual,
)

private val FALLBACK_FRAME_VISUALS = mapOf(
    "FrameBlueCrystal" to FrameVisual("💎", Color(0xFF3B82F6), Color(0xFF93C5FD)),
    "FrameRoseGarden" to FrameVisual("🌹", Color(0xFFEC4899), Color(0xFFF9A8D4)),
    "FrameCopperPearls" to FrameVisual("🦪", Color(0xFFB45309), Color(0xFFFCD34D)),
    "FrameOrnateMagenta" to FrameVisual("🔮", Color(0xFFA855F7), Color(0xFFC4B5FD)),
    "FrameNeonFeathers" to FrameVisual("🔥", Color(0xFFEA580C), Color(0xFFFDE68A)),
    "FrameBaroqueElegance" to FrameVisual("❄️", Color(0xFF06B6D4), Color(0xFFA5F3FC)),
    "FrameMysticalWings" to FrameVisual("⚙️", Color(0xFF8B5CF6), Color(0xFFD8B4FE)),
    "FrameCosmicFire" to FrameVisual("🌸", Color(0xFFEC4899), Color(0xFFFBCFE8)),
    "FrameCelestialCrown" to FrameVisual("👑", Color(0xFFEAB308), Color(0xFFFEF08A)),
    "Frame20275" to FrameVisual("🌷", Color(0xFF22C55E), Color(0xFFBBF7D0)),
)

private data class FrameFallback(val id: String, val name: String, val price: Int, val duration: Int)

private val FALLBACK_FRAMES get() = listOf(
    FrameFallback("FrameBlueCrystal", trRaw("Royal Gold"), 500, 3),
    FrameFallback("FrameRoseGarden", trRaw("Cyber Neon"), 300, 3),
    FrameFallback("FrameCopperPearls", trRaw("Emerald Elegance"), 450, 3),
    FrameFallback("FrameOrnateMagenta", trRaw("Galaxy Spark"), 350, 3),
    FrameFallback("FrameNeonFeathers", trRaw("Fire Dragon"), 300, 3),
    FrameFallback("FrameBaroqueElegance", trRaw("Ice Crystal"), 300, 3),
    FrameFallback("FrameMysticalWings", trRaw("Steampunk Gear"), 450, 3),
    FrameFallback("FrameCosmicFire", trRaw("Sakura Bloom"), 450, 3),
    FrameFallback("FrameCelestialCrown", trRaw("Cosmic Ring"), 350, 3),
    FrameFallback("Frame20275", trRaw("Primavera"), 500, 3),
)

private fun fallbackVisual(id: String) =
    FALLBACK_FRAME_VISUALS[id] ?: FrameVisual("🖼️", AccentPink, AccentPurple)

// ── Temas de bolha — port de src/data/bubblesData.ts ────────────────
private data class BubbleTheme(
    val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val rarity: String,
    val price7: Int,
    val price30: Int,
    val pricePerm: Int,
    val priceDisplay: String,
    val themeKey: String,
    val accent: Color,
    val textColor: Color,
    val bgColors: List<Color>,
    val borderColor: Color,
)

private val RARITY_COLORS = mapOf(
    "Lendário" to Color(0xFFF59E0B),
    "Mítico" to Color(0xFFA855F7),
    "Épico" to Color(0xFF3B82F6),
    "Raro" to Color(0xFF2DD4BF),
)

private val RARITY_LABELS get() = mapOf(
    "Lendário" to trRaw("LENDÁRIO"),
    "Mítico" to trRaw("MÍTICO"),
    "Épico" to trRaw("ÉPICO"),
    "Raro" to "RARO",
)

private val EFFECT_SUBTITLES get() = mapOf(
    "fenix-de-fogo" to trRaw("✦ EFEITO CHAMA"),
    "festa-morada" to trRaw("✦ VIBE NEON"),
    "dragao" to trRaw("✦ ANCESTRAL"),
    "feliz-2027" to trRaw("✦ NEON 2027"),
    "carnaval-aquarela" to trRaw("✦ AQUARELA NEON"),
    "coroa-de-joias" to trRaw("✦ COROA REAL"),
)

private val BUBBLE_THEMES get() = listOf(
    BubbleTheme(
        "fenix-de-fogo", trRaw("Fênix de Fogo"), "HOT",
        trRaw("Sombreamento místico de fênix renascida com brasas incandescentes, asas flamejantes esculpidas e brilho dourado."),
        trRaw("Lendário"), 77, 249, 899, trRaw("77 / 7 dias"), "fenix",
        Color(0xFFF97316), Color(0xFFFFEDD5),
        listOf(Color(0xF51C0A0E), Color(0xF0370C12), Color(0xF123080C)),
        Color(0xD9F59E0B),
    ),
    BubbleTheme(
        "festa-morada", trRaw("Festa Morada"), "HOT",
        trRaw("Sombreamento cósmico em ametista real com reluzente brasão de cristal alado, bordas diamantadas e poeira estelar."),
        trRaw("Mítico"), 77, 249, 899, trRaw("77 / 7 dias"), "festa-morada",
        Color(0xFFA855F7), Color(0xFFF5F3FF),
        listOf(Color(0xF5140A2A), Color(0xF52A0E4C), Color(0xF1120826)),
        Color(0xD9C084FC),
    ),
    BubbleTheme(
        "dragao", trRaw("Dragão"), "HOT",
        trRaw("Sombreamento imperial de jade sagrado com moldura de ouro antigo, dragão oriental serpenteante e baú de relíquias."),
        trRaw("Lendário"), 77, 249, 899, trRaw("77 / 7 dias"), "dragao",
        Color(0xFF10B981), Color(0xFFECFDF5),
        listOf(Color(0xF5082018), Color(0xF50E3426), Color(0xF5061A12)),
        Color(0xD9EAB308),
    ),
    BubbleTheme(
        "feliz-2026", trRaw("Feliz 2027"), "NEW",
        trRaw("Edição especial de ano novo com azul elétrico estelar, chapéu de festa cintilante, confetes e tipografia comemorativa."),
        trRaw("Épico"), 91, 280, 950, trRaw("91 / 7 dias"), "feliz-2026",
        Color(0xFF3B82F6), Color(0xFFEFF6FF),
        listOf(Color(0xF50A193C), Color(0xF512306E), Color(0xF5081432)),
        Color(0xE660A5FA),
    ),
    BubbleTheme(
        "carnaval-aquarela", trRaw("Carnaval de Aquarela"), "NEW",
        trRaw("Explosão festiva de cores carnavalescas com confetes em neon, máscara veneziana e sombras vibrantes sobre ébano."),
        trRaw("Épico"), 91, 280, 950, trRaw("91 / 7 dias"), "carnaval",
        Color(0xFFEC4899), Color(0xFFFFF1F2),
        listOf(Color(0xF5201018), Color(0xF53A1828), Color(0xF51C0C14)),
        Color(0xD9F472B6),
    ),
    BubbleTheme(
        "coroa-de-joias", trRaw("Coroa de Joias"), "HOT",
        trRaw("Sombreamento aristocrático com coroa de ouro maciço com diamantes incrustados e orbe de ametista luminosa."),
        trRaw("Mítico"), 77, 249, 899, trRaw("77 / 7 dias"), "coroa-joias",
        Color(0xFFEAB308), Color(0xFFFEFCE8),
        listOf(Color(0xF5160A26), Color(0xF52D0F44), Color(0xF512061F)),
        Color(0xD9FACD15),
    ),
)

// ── Utilidades de data (getRemainingDays do web) ────────────────────
private fun remainingDays(expirationDate: String?): Int {
    if (expirationDate.isNullOrBlank()) return 0
    val exp = try {
        Instant.parse(expirationDate).toEpochMilli()
    } catch (_: Exception) {
        try {
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                .parse(expirationDate.substringBefore('.'))?.time ?: 0L
        } catch (_: Exception) { 0L }
    }
    if (exp <= 0) return 0
    val ms = exp - System.currentTimeMillis()
    if (ms <= 0) return 0
    return ceil(ms / 86400000.0).toInt()
}

private fun remainingLabel(expirationDate: String?): String {
    val d = remainingDays(expirationDate)
    return when {
        d <= 0 -> ""
        d > 365 -> trRaw("Permanente")
        d == 1 -> trRaw("1 dia")
        else -> trRaw("$d dias")
    }
}

// isPlatformAdmin do web (utils/platformAdmin.ts) — checa flags do backend
// via JSON bruto + IDs conhecidos do dono.
private val OWNER_IDS = setOf("adriano", "98501723", "65384127", ":98501723", "6771613")
private fun isPlatformAdmin(u: User?): Boolean {
    if (u == null) return false
    if (OWNER_IDS.contains(u.id)) return true
    // Flags isAdmin/is_admin/role não existem no model User — serializa e checa
    val json = com.google.gson.Gson().toJson(u).lowercase()
    return "\"isadmin\":true" in json || "\"is_admin\":true" in json ||
        "\"role\":\"admin\"" in json || "\"role\":\"owner\"" in json ||
        "\"userrole\":\"admin\"" in json || "\"userrole\":\"owner\"" in json
}

// ══════════════════════════════════════════════════════════════════
// Tela principal
// ══════════════════════════════════════════════════════════════════
@Composable
fun MarketScreen(
    onBack: () -> Unit,
    onOpenWallet: () -> Unit = {},
) {
    val user by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(MARKET_TABS[0]) }
    var frames by remember { mutableStateOf<List<MarketFrame>>(emptyList()) }
    var isLoadingFrames by remember { mutableStateOf(true) }

    // Quadros possuídos: frameId → expirationDate
    var ownedFrames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var activeFrameId by remember { mutableStateOf<String?>(null) }

    // Bolhas possuídas
    var ownedBubbles by remember { mutableStateOf<Set<String>>(emptySet()) }

    var selectedFrame by remember { mutableStateOf<MarketFrame?>(null) }
    var isActionLoading by remember { mutableStateOf(false) }
    var diamonds by remember { mutableIntStateOf(user?.diamonds ?: 0) }
    var toast by remember { mutableStateOf<String?>(null) }

    // Modais de bolha
    var previewTheme by remember { mutableStateOf<BubbleTheme?>(null) }
    var buyTheme by remember { mutableStateOf<BubbleTheme?>(null) }
    var giftTheme by remember { mutableStateOf<BubbleTheme?>(null) }
    var giftUsers by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var giftNote by remember { mutableStateOf(trRaw("Presente para você brilhar no chat público! ✨")) }
    var selectedGiftUserId by remember { mutableStateOf<String?>(null) }
    var buyDuration by remember { mutableStateOf(7) }
    var autoEquip by remember { mutableStateOf(true) }

    // ── Carga: frames + inventário ─────────────────────────────────
    LaunchedEffect(user?.id) {
        val uid = user?.id ?: ""
        isLoadingFrames = true
        try {
            val raw = ApiClient.api.getAvatarFramesRaw()
            val arr = raw.takeIf { it.isJsonArray }?.asJsonArray
                ?: JsonParser.parseString("[]").asJsonArray
            val parsed = arr.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val o = el.asJsonObject
                fun s(vararg keys: String) = keys.firstNotNullOfOrNull { k ->
                    o.get(k)?.takeIf { !it.isJsonNull }?.asString
                }
                fun n(vararg keys: String) = keys.firstNotNullOfOrNull { k ->
                    o.get(k)?.takeIf { !it.isJsonNull }?.asString?.toIntOrNull()
                }
                val name = s("name", "title") ?: return@mapNotNull null
                val fb = FALLBACK_FRAMES.firstOrNull { it.name == name }
                MarketFrame(
                    id = fb?.id ?: (s("id", "_id") ?: name),
                    name = name,
                    price = n("price", "diamonds", "cost") ?: fb?.price ?: 0,
                    duration = n("duration", "durationDays") ?: fb?.duration ?: 3,
                    visual = fallbackVisual(fb?.id ?: s("id", "_id") ?: name),
                )
            }
            frames = if (parsed.isEmpty()) FALLBACK_FRAMES.map {
                MarketFrame(it.id, it.name, it.price, it.duration, fallbackVisual(it.id))
            } else parsed
        } catch (_: Exception) {
            frames = FALLBACK_FRAMES.map {
                MarketFrame(it.id, it.name, it.price, it.duration, fallbackVisual(it.id))
            }
        }
        isLoadingFrames = false

        // Seleção inicial = frame equipado (se válido) ou o primeiro
        try {
            val uf = ApiClient.api.getUserFrames(uid)
            val owned = (uf["ownedFrames"] ?: uf["frames"] ?: uf["userFrames"])
                as? List<*> ?: emptyList<Any>()
            val map = mutableMapOf<String, String>()
            for (o in owned) {
                val m = o as? Map<*, *> ?: continue
                val fid = (m["frameId"] ?: m["id"] ?: m["_id"])?.toString() ?: continue
                val exp = (m["expirationDate"] ?: m["expiresAt"])?.toString()
                if (!exp.isNullOrBlank()) map[fid] = exp
            }
            ownedFrames = map
            activeFrameId = (uf["activeFrameId"] ?: uf["currentFrameId"])?.toString()
        } catch (_: Exception) {}

        // Inventário de bolhas (só vale o que não expirou — igual web)
        try {
            val raw = ApiClient.api.getUserBolhasRaw(uid)
            val rows = when {
                raw.isJsonArray -> raw.asJsonArray.map { it.asJsonObject }
                raw.isJsonObject -> {
                    val o = raw.asJsonObject
                    (o.get("data") ?: o.get("bolhas") ?: o.get("items"))
                        ?.takeIf { it.isJsonArray }?.asJsonArray?.map { it.asJsonObject }
                        ?: emptyList()
                }
                else -> emptyList()
            }
            val now = System.currentTimeMillis()
            ownedBubbles = rows.filter { row ->
                val exp = row.get("expirationDate")?.takeIf { !it.isJsonNull }?.asString
                exp == null || runCatching {
                    Instant.parse(exp).toEpochMilli() > now
                }.getOrDefault(true)
            }.mapNotNull { row ->
                val itemId = row.get("itemId")
                when {
                    itemId == null || itemId.isJsonNull -> null
                    itemId.isJsonObject -> itemId.asJsonObject.get("itemId")?.asString
                    else -> itemId.asString
                }
            }.toSet()
        } catch (_: Exception) {}

        diamonds = user?.diamonds ?: diamonds
        if (selectedFrame == null && frames.isNotEmpty()) {
            selectedFrame = frames.firstOrNull { f ->
                val exp = ownedFrames[f.id]
                exp != null && remainingDays(exp) > 0 && activeFrameId == f.id
            } ?: frames.first()
        }
    }

    val equippedBubbleId = user?.activeBubbleId
    fun isBubbleOwned(t: BubbleTheme) = ownedBubbles.contains(t.id) || equippedBubbleId == t.id
    fun isFrameOwned(f: MarketFrame): Boolean {
        val exp = ownedFrames[f.id] ?: return false
        return remainingDays(exp) > 0
    }

    // ── Ações ──────────────────────────────────────────────────────
    fun showToast(msg: String) { toast = msg }

    fun handleEquipFrame(frameId: String?) {
        val uid = user?.id ?: return
        if (isActionLoading) return
        isActionLoading = true
        scope.launch {
            try {
                if (frameId != null) {
                    ApiClient.api.equipFrameBackend(frameId ?: "", bodyToMap(JSONObject().put("userId", uid)))
                } else {
                    ApiClient.api.unequipFrameBackend(bodyToMap(JSONObject().put("userId", uid)))
                }
                activeFrameId = frameId
                showToast(if (frameId != null) trRaw("Moldura equipada!") else trRaw("Moldura desequipada."))
            } catch (_: Exception) {
                showToast(trRaw("Erro ao equipar moldura"))
            } finally { isActionLoading = false }
        }
    }

    fun handlePurchaseFrame(f: MarketFrame) {
        val uid = user?.id ?: return
        if (isActionLoading) return
        if (isFrameOwned(f)) { showToast(trRaw("Você já possui este quadro")); return }
        if (diamonds < f.price) { onOpenWallet(); return }
        isActionLoading = true
        scope.launch {
            try {
                val res = ApiClient.api.buyFrame(
                    uid,
                    bodyToMap(JSONObject().apply {
                        put("frameId", f.id); put("price", f.price); put("duration", f.duration)
                    }),
                )
                if (res["success"] == true) {
                    val u = res["user"] as? Map<*, *>
                    val nd = (u?.get("diamonds") as? Number)?.toInt()
                    if (nd != null) {
                        diamonds = nd
                        user?.let { AuthStore.updateUser(it.copy(diamonds = nd)) }
                    }
                    showToast(trRaw("Quadro comprado com sucesso!"))
                    // Recarrega inventário de quadros
                    try {
                        val uf = ApiClient.api.getUserFrames(uid)
                        val owned = (uf["ownedFrames"] ?: uf["frames"] ?: uf["userFrames"]) as? List<*> ?: emptyList<Any>()
                        val map = mutableMapOf<String, String>()
                        for (o in owned) {
                            val m = o as? Map<*, *> ?: continue
                            val fid = (m["frameId"] ?: m["id"] ?: m["_id"])?.toString() ?: continue
                            val exp = (m["expirationDate"] ?: m["expiresAt"])?.toString()
                            if (!exp.isNullOrBlank()) map[fid] = exp
                        }
                        ownedFrames = map
                        activeFrameId = (uf["activeFrameId"] ?: uf["currentFrameId"])?.toString()
                    } catch (_: Exception) {}
                } else {
                    showToast((res["error"] ?: res["message"] ?: trRaw("Erro ao comprar quadro")).toString())
                }
            } catch (_: Exception) { showToast(trRaw("Erro ao comprar quadro")) }
            finally { isActionLoading = false }
        }
    }

    fun handleEquipBubble(theme: BubbleTheme) {
        val uid = user?.id ?: return
        if (isActionLoading) return
        isActionLoading = true
        scope.launch {
            try {
                val res = ApiClient.api.equipShopItem("bolhas", theme.id,
                    bodyToMap(JSONObject().put("userId", uid)))
                if (res["success"] == true) {
                    val ab = (res["activeBubbleId"] ?: theme.id)?.toString() ?: theme.id
                    user?.let { AuthStore.updateUser(it.copy(activeBubbleId = ab)) }
                    showToast(trRaw("Balão equipado!"))
                } else showToast(trRaw("Erro ao equipar balão"))
            } catch (_: Exception) { showToast(trRaw("Erro ao equipar balão")) }
            finally { isActionLoading = false }
        }
    }

    fun handleConfirmBuy(theme: BubbleTheme, durationDays: Int, cost: Int, doAutoEquip: Boolean) {
        val uid = user?.id ?: return
        if (isActionLoading) return
        if (diamonds < cost) { onOpenWallet(); return }
        isActionLoading = true
        scope.launch {
            try {
                val res = ApiClient.api.purchaseShopItem("bolhas", theme.id,
                    bodyToMap(JSONObject().apply {
                        put("userId", uid); put("durationDays", durationDays)
                    }))
                if (res["success"] == true) {
                    val nd = (res["userDiamonds"] as? Number)?.toInt()
                    var equippedId: String? = null
                    if (doAutoEquip) {
                        try {
                            val eq = ApiClient.api.equipShopItem("bolhas", theme.id,
                                bodyToMap(JSONObject().put("userId", uid)))
                            if (eq["success"] == true) equippedId = (eq["activeBubbleId"] ?: theme.id)?.toString()
                        } catch (_: Exception) {}
                    }
                    ownedBubbles = ownedBubbles + theme.id
                    nd?.let { diamonds = it }
                    user?.let {
                        AuthStore.updateUser(it.copy(
                            diamonds = nd ?: it.diamonds,
                            activeBubbleId = equippedId ?: it.activeBubbleId,
                        ))
                    }
                    buyTheme = null
                    showToast(if (equippedId != null) trRaw("Balão comprado e equipado!") else trRaw("Balão comprado com sucesso!"))
                } else showToast((res["error"] ?: trRaw("Erro ao comprar balão")).toString())
            } catch (_: Exception) { showToast(trRaw("Erro ao comprar balão")) }
            finally { isActionLoading = false }
        }
    }

    fun handleSendGift(theme: BubbleTheme, targetUserId: String) {
        val uid = user?.id ?: return
        val target = giftUsers.firstOrNull { (it["id"] ?: it["user_id"] ?: it["_id"])?.toString() == targetUserId }
        if (target == null) { showToast(trRaw("Participante offline")); return }
        if (diamonds < theme.price7) { onOpenWallet(); return }
        isActionLoading = true
        scope.launch {
            try {
                val res = ApiClient.api.giftBubble(theme.id,
                    bodyToMap(JSONObject().apply {
                        put("senderId", uid); put("receiverId", targetUserId)
                    }))
                if (res["success"] == true) {
                    val nd = (res["userDiamonds"] as? Number)?.toInt()
                    nd?.let { diamonds = it }
                    user?.let { u -> AuthStore.updateUser(u.copy(diamonds = nd ?: u.diamonds)) }
                    val tname = (target["name"] ?: target["displayName"] ?: target["nickname"] ?: trRaw("Participante")).toString()
                    showToast(trRaw("Balão ${theme.name} enviado para $tname!"))
                } else showToast(trRaw("Erro ao enviar balão"))
            } catch (_: Exception) { showToast(trRaw("Erro ao enviar balão")) }
            finally { isActionLoading = false; giftTheme = null }
        }
    }

    fun loadGiftUsers() {
        scope.launch {
            try {
                val res = ApiClient.api.getOnlineUsers()
                val rows = (res["users"] ?: res["data"] ?: res["items"]) as? List<*> ?: emptyList<Any>()
                giftUsers = rows.mapNotNull { it as? Map<*, *> }.map { m ->
                    m.mapKeys { it.key.toString() }
                }.filter { m ->
                    val id = (m["id"] ?: m["user_id"] ?: m["_id"])?.toString()
                    !id.isNullOrEmpty() && id != user?.id
                }
            } catch (_: Exception) { giftUsers = emptyList() }
        }
    }

    // Estado derivado do frame selecionado (igual web)
    val sel = selectedFrame
    val selOwnedExp = sel?.let { ownedFrames[it.id] }
    val selIsOwned = sel != null && selOwnedExp != null && remainingDays(selOwnedExp) > 0
    val selIsEquipped = selIsOwned && sel?.id == activeFrameId
    // O quadro escolhido pode ser o equipado mesmo quando o inventário ainda
    // não retornou: o endpoint /api/frames/{id}/equip muda o frame ativo.
    val selRemainingLabel = if (selIsOwned) remainingLabel(selOwnedExp) else ""

    // Botão do footer — mesma lógica do web
    var btnText = ""
    var btnAction: (() -> Unit)? = null
    var btnEnabled = !isActionLoading
    var btnColor = Color(0xFF3FB862)
    var btnTextColor = Color.White
    if (activeTab == MARKET_TABS[0] && sel != null) {
        when {
            selIsEquipped -> { btnText = trRaw("Desequipar"); btnAction = { handleEquipFrame(null) }; btnColor = Color(0xFF4B5563) }
            selIsOwned -> { btnText = trRaw("Equipar"); btnAction = { handleEquipFrame(sel.id) }; btnColor = Color(0xFF3B82F6) }
            diamonds < sel.price -> { btnText = trRaw("Recarregar"); btnAction = { onOpenWallet() }; btnColor = Color(0xFFEAB308); btnEnabled = true }
            else -> { btnText = trRaw("Comprar (${sel.price})"); btnAction = { handlePurchaseFrame(sel) } }
        }
    }

    Box(Modifier.fillMaxSize().background(MarketBg)) {
        Column(Modifier.fillMaxSize()) {
            // ===== Header: voltar + "Loja" + Mochila =====
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = MarketGray300,
                        modifier = Modifier.size(22.dp))
                }
                Text(
                    trRaw("Loja"), color = Color.White, fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                // Mochila — indicador decorativo (web não tem ação)
                Row(
                    Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Headphones, null, tint = MarketGray400,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(trRaw("Mochila"), color = MarketGray400, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // ===== Preview do avatar com quadro =====
            Box(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(98.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(70.dp).clip(CircleShape)
                            .background(Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val avatar = user?.avatarUrl ?: user?.avatar
                        if (!avatar.isNullOrBlank()) {
                            AsyncImage(
                                model = avatar, contentDescription = trRaw("Avatar"),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Text(
                                (user?.name?.firstOrNull() ?: '?').toString(),
                                color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    // Quadro selecionado — SVG real do frame (igual web:
                    // <SelectedFrameComponent> 98px centralizado sobre o avatar)
                    if (activeTab == MARKET_TABS[0] && sel != null) {
                        AvatarFrameArt(sel.id, Modifier.size(98.dp), size = null)
                    }
                }
            }

            // ===== Abas pill =====
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(MARKET_TABS) { tab ->
                    val selected = activeTab == tab
                    Box(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color.White else MarketTabOff)
                            .clickable { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                    ) {
                        Text(
                            trRaw(tab), fontSize = 13.sp,
                            color = if (selected) Color.Black else MarketGray400,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }

            // ===== Conteúdo =====
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    MARKET_TABS[0] -> {
                        if (isLoadingFrames) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(trRaw("Carregando..."), color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                        } else if (frames.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(trRaw("Nenhum frame."), color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                        } else {
                            // Grid 3×3 fixo (web: grid-cols-3 grid-rows-3, primeiros 9)
                            val shown = frames.take(9)
                            Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                                shown.chunked(3).forEach { row ->
                                    Row(
                                        Modifier.weight(1f).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        row.forEach { f ->
                                            MarketFrameCell(
                                                frame = f,
                                                selected = sel?.id == f.id,
                                                isOwned = isFrameOwned(f),
                                                isEquipped = isFrameOwned(f) && activeFrameId == f.id,
                                                remainingLabel = if (isFrameOwned(f)) remainingLabel(ownedFrames[f.id]) else "",
                                                onClick = { selectedFrame = f },
                                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                            )
                                        }
                                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                    MARKET_TABS[2] -> {
                        // Bolhas — grid 2 colunas de ShopCard
                        LazyVerticalGridCompat(
                            themes = BUBBLE_THEMES,
                            equippedBubbleId = equippedBubbleId,
                            isOwned = ::isBubbleOwned,
                            onBuy = { buyDuration = 7; autoEquip = true; buyTheme = it },
                            onEquip = { handleEquipBubble(it) },
                            onPreview = { previewTheme = it },
                            onSend = {
                                giftUsers = emptyList(); giftTheme = it; selectedGiftUserId = null
                                loadGiftUsers()
                            },
                        )
                    }
                    else -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(trRaw("Em breve..."), color = Color(0xFF6B7280), fontSize = 14.sp)
                        }
                    }
                }
            }

            // ===== Footer (só na aba Quadro de avatar) =====
            if (activeTab == MARKET_TABS[0]) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black, Color.Black)))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (selIsOwned && selRemainingLabel.isNotEmpty()) {
                        Box(Modifier.fillMaxWidth().padding(bottom = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                if (selRemainingLabel == "Permanente") trRaw("♾️ Uso permanente (dono)") else trRaw("⏳ Expira em $selRemainingLabel"),
                                color = if (selRemainingLabel == "Permanente") MarketGreen else MarketAmber,
                                fontSize = 11.sp, fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (selRemainingLabel == "Permanente") MarketGreen.copy(alpha = 0.15f)
                                        else Color(0x26F59E0B)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Saldo de diamantes
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CoinIcon(20.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (diamonds > 0) "%,d".format(diamonds) else "0",
                                color = Color.White, fontSize = 17.sp,
                                fontWeight = FontWeight.Bold, modifier = Modifier.alpha(0.9f),
                            )
                            Box(
                                Modifier.size(24.dp).clip(CircleShape)
                                    .background(Color(0xFFEAB308))
                                    .clickable { onOpenWallet() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Add, trRaw("Recarregar"), tint = Color.Black,
                                    modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        // Botão de ação
                        if (btnAction != null) {
                            Box(
                                Modifier.clip(RoundedCornerShape(999.dp))
                                    .background(btnColor)
                                    .alpha(if (btnEnabled) 1f else 0.5f)
                                    .clickable(enabled = btnEnabled) { btnAction?.invoke() }
                                    .padding(horizontal = 32.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    if (isActionLoading) trRaw("Processando...") else btnText,
                                    color = btnTextColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // ===== Toast =====
        toast?.let { msg ->
            LaunchedEffect(msg) {
                kotlinx.coroutines.delay(2500)
                if (toast == msg) toast = null
            }
            Box(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp, start = 24.dp, end = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xF022C55E))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(msg, color = Color.White, fontSize = 13.sp)
            }
        }

        // ===== Modais =====
        previewTheme?.let { theme ->
            PreviewBubbleDialog(
                theme = theme,
                isEquipped = equippedBubbleId == theme.id,
                isOwned = isBubbleOwned(theme),
                user = user,
                onClose = { previewTheme = null },
                onEquip = { handleEquipBubble(theme); previewTheme = null },
                onBuy = { buyDuration = 7; autoEquip = true; buyTheme = theme; previewTheme = null },
                onSend = { giftTheme = theme; selectedGiftUserId = null; loadGiftUsers(); previewTheme = null },
            )
        }
        buyTheme?.let { theme ->
            BuyBubbleDialog(
                theme = theme,
                userDiamonds = diamonds,
                showPermanent = isPlatformAdmin(user),
                selectedDuration = buyDuration,
                autoEquip = autoEquip,
                onDuration = { buyDuration = it },
                onAutoEquip = { autoEquip = it },
                onClose = { buyTheme = null },
                onConfirm = { d, c, ae -> handleConfirmBuy(theme, d, c, ae) },
            )
        }
        giftTheme?.let { theme ->
            GiftBubbleDialog(
                theme = theme,
                users = giftUsers,
                selectedId = selectedGiftUserId,
                note = giftNote,
                userDiamonds = diamonds,
                onSelect = { selectedGiftUserId = it },
                onNote = { giftNote = it },
                onClose = { giftTheme = null },
                onSend = { handleSendGift(theme, it) },
            )
        }
    }
}

// ── Célula do grid 3×3 de quadros ────────────────────────────────────
@Composable
private fun MarketFrameCell(
    frame: MarketFrame,
    selected: Boolean,
    isOwned: Boolean,
    isEquipped: Boolean,
    remainingLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.clip(RoundedCornerShape(18.dp))
            .background(if (selected) MarketCardSel else MarketCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Arte real do quadro (SVG do front-end — igual web <frame.component/>)
            Box(
                Modifier.fillMaxWidth(0.55f).aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                AvatarFrameArt(frame.id, Modifier.fillMaxSize(), size = null)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                frame.name, color = Color(0xFFD4D4D8), fontSize = 10.sp,
                fontWeight = FontWeight.Medium, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoinIcon(11.dp)
                Spacer(Modifier.width(4.dp))
                Text(
                    "${frame.price}", color = Color(0xFFA1A1AA), fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        if (isEquipped) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(6.dp)
                    .clip(CircleShape).background(MarketGreen),
            )
        }
        if (isOwned && remainingLabel.isNotEmpty()) {
            Text(
                remainingLabel,
                color = if (remainingLabel == "Permanente") MarketGreen else MarketAmber,
                fontSize = 8.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (remainingLabel == "Permanente") MarketGreen.copy(alpha = 0.2f)
                        else Color(0x33F59E0B)
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
    }
}

// ── Moeda de diamante (GoldCoinWithGIcon) ────────────────────────────
@Composable
private fun CoinIcon(size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFFF3C4), Color(0xFFEAB308), Color(0xFFB8860B)))),
        contentAlignment = Alignment.Center,
    ) {
        Text("G", color = Color(0xFF7A5B00), fontSize = (size.value * 0.55f).sp, fontWeight = FontWeight.Black)
    }
}

// ── Grid de bolhas (ShopCard do web) ─────────────────────────────────
@Composable
private fun LazyVerticalGridCompat(
    themes: List<BubbleTheme>,
    equippedBubbleId: String?,
    isOwned: (BubbleTheme) -> Boolean,
    onBuy: (BubbleTheme) -> Unit,
    onEquip: (BubbleTheme) -> Unit,
    onPreview: (BubbleTheme) -> Unit,
    onSend: (BubbleTheme) -> Unit,
) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
    ) {
        items(themes, key = { it.id }) { theme ->
            BubbleShopCard(
                theme = theme,
                isEquipped = equippedBubbleId == theme.id,
                isOwned = isOwned(theme),
                onBuy = { onBuy(theme) },
                onEquip = { onEquip(theme) },
                onPreview = { onPreview(theme) },
                onSend = { onSend(theme) },
            )
        }
    }
}

@Composable
private fun BubbleShopCard(
    theme: BubbleTheme,
    isEquipped: Boolean,
    isOwned: Boolean,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
    onPreview: () -> Unit,
    onSend: () -> Unit,
) {
    val accent = theme.accent
    val rarityColor = RARITY_COLORS[theme.rarity] ?: accent
    val rarityLabel = RARITY_LABELS[theme.rarity] ?: theme.rarity.uppercase()
    val effect = EFFECT_SUBTITLES[theme.id] ?: trRaw("✦ NEON")
    val priceParts = theme.priceDisplay.split("/")
    val priceValue = priceParts.getOrNull(0)?.trim() ?: ""
    val pricePeriod = priceParts.getOrNull(1)?.trim() ?: trRaw("7 dias")

    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF17171F), Color(0xFF0F0F16))))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        // Cabeçalho: raridade + badges
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "✦ $rarityLabel", color = rarityColor, fontSize = 9.sp,
                fontWeight = FontWeight.Black, letterSpacing = 0.5.sp,
            )
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (theme.tag == "HOT") HotBadge()
                if (theme.tag == "NEW") NewBadge()
                if (theme.id == "feliz-2026") {
                    Text(
                        "2027", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color(0xDD1D4ED8))
                            .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(999.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))

        // Preview da bolha
        Box(
            Modifier.fillMaxWidth().height(72.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(theme.bgColors))
                .border(2.dp, theme.borderColor, RoundedCornerShape(8.dp))
                .clickable(onClick = onPreview)
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            BubbleCornerTicks(accent)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    theme.name.uppercase(), color = theme.textColor, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    effect, color = accent, fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        // Nome + Ver
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                theme.name, color = Color.White, fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            Text(
                trRaw("👁 Ver"), color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .border(1.dp, accent.copy(alpha = 0.33f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onPreview)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.height(4.dp))

        // Preço
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("◆", color = accent, fontSize = 11.sp)
            Spacer(Modifier.width(4.dp))
            Text(priceValue, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(4.dp))
            Text("/ $pricePeriod", color = Color(0xFF9CA3AF), fontSize = 10.sp)
        }
        Spacer(Modifier.height(6.dp))

        // Ações
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                isEquipped -> Box(
                    Modifier.weight(1f).height(30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))))
                        .clickable(onClick = onEquip),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(trRaw("Equipado"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                isOwned -> Box(
                    Modifier.weight(1f).height(30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.6f))))
                        .clickable(onClick = onEquip),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(trRaw("Equipar"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                else -> Box(
                    Modifier.weight(1f).height(30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.66f), accent.copy(alpha = 0.33f))))
                        .clickable(onClick = onBuy),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(trRaw("Comprar"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            // Presentear
            Box(
                Modifier.size(width = 32.dp, height = 30.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, accent.copy(alpha = 0.27f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                Text("🎁", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun HotBadge() {
    Text(
        trRaw("🔥 HOT"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
        modifier = Modifier.clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFF7ED), Color(0xFFB45309), Color(0xFF7C2D12))))
            .border(1.5.dp, Color(0xFFFED7AA), RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
private fun NewBadge() {
    Text(
        trRaw("✨ NEW"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
        modifier = Modifier.clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFF5F3FF), Color(0xFFC084FC), Color(0xFF6B21A8))))
            .border(1.5.dp, Color(0xFFD8B4FE), RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/** Cantos decorados L da moldura da bolha (Canvas — border só em 2 lados). */
@Composable
private fun BubbleCornerTicks(accent: Color) {
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val w = 10.dp.toPx(); val t = 1.5.dp.toPx()
        val c = accent
        // top-left
        drawLine(c, Offset(0f, 0f), Offset(w, 0f), strokeWidth = t)
        drawLine(c, Offset(0f, 0f), Offset(0f, w), strokeWidth = t)
        // top-right
        drawLine(c, Offset(size.width, 0f), Offset(size.width - w, 0f), strokeWidth = t)
        drawLine(c, Offset(size.width, 0f), Offset(size.width, w), strokeWidth = t)
        // bottom-left
        drawLine(c, Offset(0f, size.height), Offset(w, size.height), strokeWidth = t)
        drawLine(c, Offset(0f, size.height), Offset(0f, size.height - w), strokeWidth = t)
        // bottom-right
        drawLine(c, Offset(size.width, size.height), Offset(size.width - w, size.height), strokeWidth = t)
        drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - w), strokeWidth = t)
    }
}

// ══════════════════════════════════════════════════════════════════
// PreviewBubbleModal — "Experimentador Oficial de Balão"
// ══════════════════════════════════════════════════════════════════
@Composable
private fun PreviewBubbleDialog(
    theme: BubbleTheme,
    isEquipped: Boolean,
    isOwned: Boolean,
    user: User?,
    onClose: () -> Unit,
    onEquip: () -> Unit,
    onBuy: () -> Unit,
    onSend: () -> Unit,
) {
    var testText by remember { mutableStateOf(trRaw("Experimentando esse balão de chat público com sombreamento incrível!")) }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F172A))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .outsideTapToDismissKeyboard(),
        ) {
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                }
            }
            // Badge + título
            Box(Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0x991C0A00)).border(1.dp, Color(0xFF92400E), RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(trRaw("Experimentador Oficial de Balão"), color = Color(0xFFFBBF24), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(theme.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(theme.description, color = Color(0xFF94A3B8), fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
            Spacer(Modifier.height(16.dp))

            // Visualização na sala
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE6170203)).border(1.dp, Color(0x331E293B), RoundedCornerShape(16.dp))
                    .padding(12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(trRaw("Visualização na Sala Pública"), color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text(theme.tag, color = Color(0xFFFBBF24), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                // Bolha de chat simulada
                Row(verticalAlignment = Alignment.Top) {
                    UserAvatarUrl(user?.avatarUrl ?: user?.avatar, user?.name, size = 32.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(user?.name ?: trRaw("Você"), color = theme.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(3.dp))
                        Box(
                            Modifier.clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(theme.bgColors))
                                .border(1.5.dp, theme.borderColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text(testText.ifBlank { "…" }, color = theme.textColor, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Input de teste
            OutlinedTextField(
                value = testText, onValueChange = { testText = it.take(120) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(trRaw("Digite algo para ver no balão..."), color = Color(0xFF64748B), fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color(0xFF334155),
                    focusedContainerColor = Color(0xFF020617), unfocusedContainerColor = Color(0xFF020617),
                    focusedTextColor = Color(0xFFE2E8F0), unfocusedTextColor = Color(0xFFE2E8F0),
                ),
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.height(12.dp))

            // Specs
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Color(0x66334155))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                SpecRow(trRaw("Preço Inicial:"), theme.priceDisplay, Color(0xFFFCD34D))
                SpecRow(trRaw("Efeito de Sombreamento:"), trRaw("Neon Glow Multi-camadas"), Color(0xFFE2E8F0), mono = true)
                SpecRow("Ornatos:", trRaw("${theme.themeKey} exclusivo"), Color(0xFFE2E8F0), mono = true)
            }
            Spacer(Modifier.height(16.dp))

            // Ações
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    isEquipped -> DialogAction(
                        text = trRaw("✓ Já Equipado"), bg = Color(0xFF059669),
                        modifier = Modifier.weight(1f), onClick = { onEquip(); onClose() },
                    )
                    isOwned -> DialogAction(
                        text = trRaw("Equipar Balão"), bg = Color(0xFF4F46E5),
                        modifier = Modifier.weight(1f), onClick = { onEquip(); onClose() },
                    )
                    else -> DialogAction(
                        text = trRaw("Comprar (${theme.price7} 💎)"), bg = Color(0xFF4F46E5),
                        modifier = Modifier.weight(1f), onClick = { onClose(); onBuy() },
                    )
                }
                DialogAction(
                    text = trRaw("➤ Presentear"),
                    bg = Color(0x332E1065), borderColor = Color(0x669366F7), textColor = Color(0xFFD8B4FE),
                    modifier = Modifier.weight(1f), onClick = { onClose(); onSend() },
                )
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String, valueColor: Color, mono: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = if (mono) 10.sp else 12.sp,
            fontWeight = if (mono) FontWeight.Normal else FontWeight.Bold,
            fontFamily = if (mono) androidx.compose.ui.text.font.FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default)
    }
}

@Composable
private fun DialogAction(
    text: String,
    bg: Color,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    borderColor: Color? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier.height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

// ══════════════════════════════════════════════════════════════════
// BuyModal — comprar bolha (duração 7/30 + equipar automático)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun BuyBubbleDialog(
    theme: BubbleTheme,
    userDiamonds: Int,
    showPermanent: Boolean,
    selectedDuration: Int,
    autoEquip: Boolean,
    onDuration: (Int) -> Unit,
    onAutoEquip: (Boolean) -> Unit,
    onClose: () -> Unit,
    onConfirm: (Int, Int, Boolean) -> Unit,
) {
    // Permanente (999) exclusivo do dono — igual web
    val effective = if (!showPermanent && selectedDuration == 999) 7 else selectedDuration
    val cost = when (effective) { 30 -> theme.price30; 999 -> theme.pricePerm; else -> theme.price7 }
    val canAfford = userDiamonds >= cost

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color(0xFF000000), modifier = Modifier.size(20.dp))
                }
            }
            Box(Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFEEF2FF))
                .padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(trRaw("Loja Oficial · Balão de Chat"), color = Color(0xFF4338CA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Comprar ${theme.name}"), color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(theme.description, color = Color(0xFF64748B), fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
            Spacer(Modifier.height(12.dp))

            // Preview da bolha (card)
            Box(
                Modifier.fillMaxWidth().height(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(theme.bgColors))
                    .border(2.dp, theme.borderColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(theme.name.uppercase(), color = theme.textColor, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(14.dp))

            Text(trRaw("Selecione a Duração:"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DurationOption(trRaw("7 Dias"), theme.price7, effective == 7, { onDuration(7) }, Modifier.weight(1f))
                DurationOption(trRaw("30 Dias"), theme.price30, effective == 30, { onDuration(30) }, Modifier.weight(1f))
                if (showPermanent) {
                    DurationOption(trRaw("Permanente"), theme.pricePerm, effective == 999, { onDuration(999) }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(14.dp))

            // Saldo / custo
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8FAFC)).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(12.dp),
            ) {
                Column {
                    Text(trRaw("Seu saldo atual:"), color = Color(0xFF64748B), fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(trRaw("$userDiamonds diamantes"), color = Color(0xFF1E293B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(trRaw("Valor a pagar:"), color = Color(0xFF64748B), fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text("$cost", color = Color(0xFF4F46E5), fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Auto equip
            Row(
                Modifier.fillMaxWidth().clickable { onAutoEquip(!autoEquip) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(16.dp).clip(RoundedCornerShape(4.dp))
                        .background(if (autoEquip) Color(0xFF4F46E5) else Color.White)
                        .border(1.dp, if (autoEquip) Color(0xFF4F46E5) else Color(0xFFCBD5E1), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (autoEquip) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(trRaw("Equipar automaticamente no chat público após comprar"), color = Color(0xFF334155), fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))

            if (canAfford) {
                Box(
                    Modifier.fillMaxWidth().height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF9333EA))))
                        .clickable { onConfirm(effective, cost, autoEquip) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(trRaw("✓ Confirmar Compra ($cost 💎)"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(trRaw("Saldo insuficiente ($userDiamonds / $cost 💎)"), color = Color(0xFF94A3B8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    trRaw("Dica: Você pode recarregar diamantes no botão de recarga da loja!"),
                    color = Color(0xFFDB2777), fontSize = 11.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun DurationOption(label: String, price: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFFEEF2FF) else Color.White)
            .border(1.dp, if (selected) Color(0xFF4F46E5) else Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = Color(0xFF475569), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CoinIcon(12.dp)
            Spacer(Modifier.width(4.dp))
            Text("$price", color = Color(0xFF4F46E5), fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// GiftModal — presentear participante online
// ══════════════════════════════════════════════════════════════════
@Composable
private fun GiftBubbleDialog(
    theme: BubbleTheme,
    users: List<Map<String, Any?>>,
    selectedId: String?,
    note: String,
    userDiamonds: Int,
    onSelect: (String) -> Unit,
    onNote: (String) -> Unit,
    onClose: () -> Unit,
    onSend: (String) -> Unit,
) {
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .outsideTapToDismissKeyboard(),
        ) {
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, trRaw("Fechar"), tint = Color(0xFF000000), modifier = Modifier.size(20.dp))
                }
            }
            Box(Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFFAF5FF))
                .padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(trRaw("❤ Enviar Presente"), color = Color(0xFF7E22CE), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(trRaw("Presentear com ${theme.name}"), color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(trRaw("O amigo receberá este balão decorativo instantaneamente no inventário."),
                color = Color(0xFF64748B), fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            // Preview
            Box(
                Modifier.fillMaxWidth().height(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(theme.bgColors))
                    .border(2.dp, theme.borderColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(theme.name.uppercase(), color = theme.textColor, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(14.dp))

            Text(trRaw("Escolha o destinatário na sala:"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            if (users.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(trRaw("Nenhum participante online agora."), color = Color(0xFF64748B), fontSize = 12.sp)
                }
            } else {
                users.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { u ->
                            val id = (u["id"] ?: u["user_id"] ?: u["_id"])?.toString() ?: ""
                            val name = (u["name"] ?: u["displayName"] ?: u["nickname"] ?: trRaw("Participante")).toString()
                            val avatar = (u["avatarUrl"] ?: u["avatar"] ?: "").toString()
                            val lvl = (u["level"] as? Number)?.toInt()
                            val selected = selectedId == id
                            Row(
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) Color(0xFFFAF5FF) else Color.White)
                                    .border(1.dp, if (selected) Color(0xFF9333EA) else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .clickable { onSelect(id) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (avatar.isNotBlank()) {
                                    AsyncImage(avatar, name, Modifier.size(32.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                } else {
                                    Box(
                                        Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE2E8F0)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(name.firstOrNull()?.toString() ?: "?", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(name, color = Color(0xFF1E293B), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    lvl?.let { Text(trRaw("Nível $it"), color = Color(0xFF94A3B8), fontSize = 10.sp) }
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(8.dp))

            Text(trRaw("Mensagem carinhosa (aparecerá no chat da sala):"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = note, onValueChange = { onNote(it.take(60)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(trRaw("Escreva uma mensagem..."), color = Color(0xFF94A3B8), fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF9333EA), unfocusedBorderColor = Color(0xFFCBD5E1),
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFF1E293B), unfocusedTextColor = Color(0xFF1E293B),
                ),
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.height(14.dp))

            val canSend = selectedId != null && userDiamonds >= theme.price7
            Box(
                Modifier.fillMaxWidth().height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .alpha(if (canSend) 1f else 0.5f)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF9333EA), Color(0xFF4F46E5))))
                    .clickable(enabled = canSend) { selectedId?.let(onSend) },
                contentAlignment = Alignment.Center,
            ) {
                val targetName = users.firstOrNull {
                    (it["id"] ?: it["user_id"] ?: it["_id"])?.toString() == selectedId
                }?.let { (it["name"] ?: it["displayName"] ?: it["nickname"])?.toString() }
                Text(
                    if (targetName != null) trRaw("➤ Enviar Balão para $targetName") else trRaw("Escolha um participante"),
                    color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                )
            }
        }
    }
}
