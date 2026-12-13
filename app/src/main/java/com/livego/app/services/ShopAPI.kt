package com.livego.app.services

import com.google.gson.JsonElement
import com.livego.app.data.ApiClient
import com.livego.app.data.ShopItem
import org.json.JSONArray
import org.json.JSONObject

// Réplica de services/shopAPI.ts — mesmas rotas do web via ApiClient.

interface ShopItemLike {
    val id: String
    val name: String
    val description: String
    val price: Double
    val image: String
}

data class ShopEntry(
    override val id: String,
    override val name: String,
    override val description: String,
    override val price: Double,
    override val image: String,
) : ShopItemLike

data class UserAvatar(val avatarId: String, val isCurrent: Boolean)
data class UserInventory(
    val mochilas: List<Map<String, Any?>> = emptyList(),
    val quadros: List<Map<String, Any?>> = emptyList(),
    val carros: List<Map<String, Any?>> = emptyList(),
    val bolhas: List<Map<String, Any?>> = emptyList(),
    val aneis: List<Map<String, Any?>> = emptyList(),
    val avatars: List<UserAvatar> = emptyList(),
)
data class Frame(
    val id: String,
    val name: String,
    val price: Double,
    val duration: Int,
    val image: String,
    val description: String,
)
data class UserFrame(
    val frameId: String,
    val expirationDate: String,
    val isEquipped: Boolean,
)

val FALLBACK_FRAMES: List<Frame> = listOf(
    Frame("FrameBlueCrystal", "Royal Gold", 500.0, 3, "", ""),
    Frame("FrameRoseGarden", "Cyber Neon", 300.0, 3, "", ""),
    Frame("FrameCopperPearls", "Emerald Elegance", 450.0, 3, "", ""),
    Frame("FrameOrnateMagenta", "Galaxy Spark", 350.0, 3, "", ""),
    Frame("FrameNeonFeathers", "Fire Dragon", 300.0, 3, "", ""),
    Frame("FrameBaroqueElegance", "Ice Crystal", 300.0, 3, "", ""),
    Frame("FrameMysticalWings", "Steampunk Gear", 450.0, 3, "", ""),
    Frame("FrameCosmicFire", "Sakura Bloom", 450.0, 3, "", ""),
    Frame("FrameCelestialCrown", "Cosmic Ring", 350.0, 3, "", ""),
    Frame("Frame20275", "Primavera", 500.0, 3, "", ""),
)

private fun ShopItem.toEntry() = ShopEntry(
    id = id,
    name = name,
    description = description ?: "",
    price = if (priceBRL != null) priceBRL!! else price.toDouble(),
    image = imageUrl ?: image ?: "",
)

object ShopAPI {
    // ── mochilas ────────────────────────────────────────────────────
    suspend fun mochilasGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getBackpacks().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun mochilasPurchase(itemId: String, userId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.purchaseBackpack(itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)

    // ── quadros ─────────────────────────────────────────────────────
    suspend fun quadrosGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getFrames().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun quadrosPurchase(itemId: String, userId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.purchaseQuadro(itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)

    // ── carros ──────────────────────────────────────────────────────
    suspend fun carrosGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getCars().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun carrosPurchase(itemId: String, userId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.purchaseCarro(itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)

    // ── bolhas ──────────────────────────────────────────────────────
    suspend fun bolhasGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getBubbles().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun bolhasPurchase(itemId: String, userId: String, durationDays: Int? = null): Pair<Boolean, Int> =
        runCatching {
            val body = mutableMapOf<String, Any?>("userId" to userId)
            durationDays?.let { body["durationDays"] = it }
            val r = ApiClient.api.purchaseShopItem("bolhas", itemId, body)
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)
    suspend fun bolhasEquip(itemId: String, userId: String): Pair<Boolean, String?> =
        runCatching {
            val r = ApiClient.api.equipShopItem("bolhas", itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to (r["activeBubbleId"]?.toString())
        }.getOrDefault(false to null)
    suspend fun bolhasGetUser(userId: String): JsonElement? =
        runCatching { ApiClient.api.getUserBolhasRaw(userId) }.getOrNull()
    suspend fun bolhasGift(itemId: String, senderId: String, receiverId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.giftBubble(itemId, mapOf("senderId" to senderId, "receiverId" to receiverId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)

    // ── aneis ───────────────────────────────────────────────────────
    suspend fun aneisGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getRings().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun aneisPurchase(itemId: String, userId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.purchaseShopItem("aneis", itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)

    // ── avatars ─────────────────────────────────────────────────────
    suspend fun avatarsGetAll(): List<ShopEntry> =
        runCatching { ApiClient.api.getAvatars().map { it.toEntry() } }.getOrDefault(emptyList())
    suspend fun avatarsPurchase(itemId: String, userId: String): Pair<Boolean, Int> =
        runCatching {
            val r = ApiClient.api.purchaseShopItem("avatars", itemId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to ((r["userDiamonds"] as? Number)?.toInt() ?: 0)
        }.getOrDefault(false to 0)
    suspend fun avatarsEquip(avatarId: String, userId: String): Pair<Boolean, Any?> =
        runCatching {
            val r = ApiClient.api.equipShopItem("avatars", avatarId, mapOf("userId" to userId))
            (r["success"] as? Boolean ?: false) to r["currentAvatar"]
        }.getOrDefault(false to null)

    // ── frames (quadros de avatar) ──────────────────────────────────
    suspend fun framesGetAll(): List<Frame> {
        return try {
            val raw = ApiClient.api.getAvatarFramesRaw()
            val arr = when (raw) {
                is JSONArray -> raw
                is JSONObject -> raw.optJSONArray("frames") ?: raw.optJSONArray("data") ?: JSONArray()
                else -> JSONArray()
            }
            if (arr.length() == 0) return FALLBACK_FRAMES
            (0 until arr.length()).map { i ->
                val f = arr.optJSONObject(i) ?: JSONObject()
                val name = f.optString("name")
                val match = FALLBACK_FRAMES.find { it.name == name }
                Frame(
                    id = match?.id ?: f.optString("id"),
                    name = name,
                    price = f.optDouble("price", 0.0),
                    duration = f.optInt("duration", 3),
                    image = "",
                    description = if (name.isNotEmpty()) "Moldura exclusiva $name" else "Moldura decorativa premium.",
                )
            }
        } catch (_: Exception) { FALLBACK_FRAMES }
    }

    suspend fun framesGetUserFrames(userId: String): List<UserFrame> {
        return try {
            val res = ApiClient.api.getUserFrames(userId)
            val owned = res["ownedFrames"] as? List<*> ?: emptyList<Any?>()
            val activeId = res["activeFrameId"]?.toString()
            owned.mapNotNull { e ->
                @Suppress("UNCHECKED_CAST")
                val m = e as? Map<String, Any?> ?: return@mapNotNull null
                UserFrame(
                    frameId = m["frameId"]?.toString() ?: "",
                    expirationDate = m["expirationDate"]?.toString() ?: "",
                    isEquipped = activeId != null && m["frameId"]?.toString() == activeId,
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun framesGetCurrent(userId: String): UserFrame? {
        val res = ApiClient.api.getUserFrames(userId)
        val activeId = res["activeFrameId"]?.toString() ?: return null
        val owned = res["ownedFrames"] as? List<*> ?: return null
        val active = owned.mapNotNull { it as? Map<*, *> }
            .firstOrNull { it["frameId"]?.toString() == activeId } ?: return null
        return UserFrame(
            frameId = active["frameId"].toString(),
            expirationDate = active["expirationDate"].toString(),
            isEquipped = true,
        )
    }

    /** purchase — ⏳ quadro vale EXATAMENTE 3 dias (backend ignora duração). */
    suspend fun framesPurchase(frameId: String, userId: String): Pair<Boolean, Int> {
        return try {
            val res = ApiClient.api.purchaseFrameBackend(frameId, mapOf(
                "userId" to userId,
            ))
            val ok = res["success"] as? Boolean ?: false
            val diamonds = (res["userDiamonds"] as? Number)?.toInt() ?: ((res["user"] as? Map<*, *>)?.get("diamonds") as? Number)?.toInt() ?: 0
            Pair(ok, diamonds)
        } catch (_: Exception) { Pair(false, 0) }
    }

    suspend fun framesEquip(frameId: String?, userId: String): Boolean {
        return try {
            val res = ApiClient.api.equipFrameBackend(frameId ?: "", mapOf("userId" to userId))
            res["success"] as? Boolean ?: false
        } catch (_: Exception) { false }
    }

    // ── inventário ──────────────────────────────────────────────────
    suspend fun getUserInventory(userId: String): UserInventory {
        return try {
            val inv = ApiClient.api.getShopInventory(userId)
            UserInventory(
                mochilas = inv.mochilas.map { mapOf("itemId" to it.itemId) },
                quadros = inv.quadros.map { mapOf("itemId" to it.itemId) },
                carros = inv.carros.map { mapOf("itemId" to it.itemId) },
                bolhas = inv.bolhas.map { mapOf("itemId" to it.itemId) },
                aneis = inv.aneis.map { mapOf("itemId" to it.itemId) },
                avatars = inv.avatars.map { UserAvatar(it.avatarId ?: it.itemId, it.isCurrent == true) },
            )
        } catch (_: Exception) {
            UserInventory()
        }
    }
}
