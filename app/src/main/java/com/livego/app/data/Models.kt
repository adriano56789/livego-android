package com.livego.app.data

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

/**
 * `location` no backend é polimórfico: às vezes string ("Petrolina, PE",
 * "desconhecido"), às vezes GeoJSON ({type:"Point",coordinates:[...]}) ou
 * objeto de endereço. Gson não converte objeto → String (quebra o parse de
 * TODA a lista de conversas/amigos com JsonSyntaxException). Este adapter
 * aceita os três formatos e devolve String? sempre.
 */
class LocationStringDeserializer : JsonDeserializer<String?> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): String? {
        if (json == null || json.isJsonNull) return null
        if (json.isJsonPrimitive) return json.asString
        if (json.isJsonObject) {
            val obj = json.asJsonObject
            obj.get("address")?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }?.let { return it }
            val city = obj.get("city")?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()
            val state = obj.get("state")?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()
            return when {
                city.isNotBlank() && state.isNotBlank() -> "$city, $state"
                city.isNotBlank() -> city
                state.isNotBlank() -> state
                else -> null
            }
        }
        return null
    }
}

/**
 * `replyTo` no backend vem como objeto OU string vazia ("") quando não há
 * reply — Gson não converte STRING → Map. Devolve null para não-objetos.
 */
class ReplyToMapDeserializer : JsonDeserializer<Map<String, Any?>?> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): Map<String, Any?>? {
        if (json == null || json.isJsonNull || !json.isJsonObject) return null
        return runCatching {
            context?.deserialize(json, Map::class.java) as? Map<String, Any?>
        }.getOrNull()
    }
}

// ── Usuário ──────────────────────────────────────────────────────────
data class User(
    val id: String = "",
    val identification: String = "",
    val name: String = "",
    val username: String = "",
    val email: String? = null,
    @JsonAdapter(ReplyToMapDeserializer::class)
    val cadastral: Map<String, Any?>? = null,
    val avatarUrl: String? = null,
    val avatar: String? = null,
    val level: Int = 1,
    val fans: Int = 0,
    val following: Int = 0,
    val diamonds: Int = 0,
    val earnings: Double = 0.0,
    val gender: String? = null,
    val age: Int? = null,
    val bio: String? = null,
    val isOnline: Boolean? = null,
    val activeBubbleId: String? = null,
    val activeFrameId: String? = null,
    val country: String? = null,
    val city: String? = null,
    val state: String? = null,
    val isBroadcaster: Boolean? = null,
    val isVIP: Boolean? = null,
    @SerializedName(value = "isFollowed", alternate = ["is_followed"])
    val isFollowed: Boolean? = null,
    @SerializedName(value = "isFriend", alternate = ["is_friend"])
    val isFriend: Boolean? = null,
    val vipSubscriptionDate: String? = null,
    val vipExpirationDate: String? = null,
    val isAvatarProtected: Boolean? = null,
    val streamPreviewEnabled: Boolean? = null,
    @SerializedName(value = "isAdmin", alternate = ["is_admin", "isadmin"])
    val isAdmin: Boolean? = null,
    val role: String? = null,
    @SerializedName(value = "userRole", alternate = ["user_role"])
    val userRole: String? = null,
    val screenSecurityEnabled: Boolean? = null,
    val showActivityStatus: Boolean? = null,
    val showLocation: Boolean? = null,
    val pipEnabled: Boolean? = null,
    val chatPermission: String? = null,
    @JsonAdapter(ReplyToMapDeserializer::class)
    val privateStreamSettings: Map<String, Boolean>? = null,
    val isLive: Boolean? = null,
    val streamStatus: String? = null,
    val currentStreamId: String? = null,
    val visitTimestamp: String? = null,
    @JsonAdapter(LocationStringDeserializer::class)
    val location: String? = null,
    val platformEarnings: Double? = null,
    val ageVerified: Boolean? = null,
    val ageVerificationStatus: String? = null,
    val isVerified: Boolean? = null,
    @SerializedName("withdrawal_method")
    @JsonAdapter(ReplyToMapDeserializer::class)
    val withdrawalMethod: Map<String, Any?>? = null,
)

// ── Card de live (GET /api/streams?isLive=true) ─────────────────────
data class Streamer(
    val id: String = "",
    val streamId: String? = null,
    val streamKey: String? = null,
    val name: String = "",
    val avatar: String? = null,
    val avatarUrl: String? = null,
    val coverUrl: String? = null,
    val cover: String? = null,
    val title: String? = null,
    val message: String? = null,
    val category: String? = null,
    val hostId: String? = null,
    val viewerCount: Int? = null,
    val viewers: Int? = null,
    val likeCount: Int? = null,
    val isLive: Boolean? = null,
    val isHot: Boolean? = null,
    val streamStatus: String? = null,
    val country: String? = null,
    val tags: List<String>? = null,
    val giftRank: Int? = null,
    val level: Int? = null,
    val isPrivate: Boolean? = null,
    val entryFee: Int? = null,
    val isVoiceRoom: Boolean? = null,
    val onlineTotal: Int? = null,
)

// ── Chat ────────────────────────────────────────────────────────────
data class ChatMessage(
    val id: String = "",
    val type: String = "chat",
    val user: String? = null,
    val userId: String? = null,
    val message: String? = null,
    val text: String? = null,
    val avatar: String? = null,
    val avatarUrl: String? = null,
    val level: Int? = null,
    val timestamp: Any? = null,
    val isCaption: Boolean? = null,
    val captionLang: String? = null,
    val isInterim: Boolean? = null,
    val isRoulette: Boolean? = null,
    val isGift: Boolean? = null,
    val gender: String? = null,
    val age: Int? = null,
    val isModerator: Boolean? = null,
    val username: String? = null,
    val activeBubbleId: String? = null,
    val activeFrameId: String? = null,
    val giftName: String? = null,
    val giftIcon: String? = null,
    val quantity: Int? = null,
    // Violação de live (captura de tela/gravação) — bolha vermelha p/ host
    val violationUserId: String? = null,
    val violationUserName: String? = null,
    val violationType: String? = null,
    // Campos reais de GET /api/messages/chats/{id}/messages (web)
    val chatId: String? = null,
    val from: String? = null,
    val to: String? = null,
    val imageUrl: String? = null,
    @JsonAdapter(ReplyToMapDeserializer::class)
    val replyTo: Map<String, Any?>? = null,
    val senderName: String? = null,
    val senderAvatar: String? = null,
    val status: String? = null,
)

// ── Presente ────────────────────────────────────────────────────────
data class Gift(
    val id: String = "",
    val name: String = "",
    val icon: String = "🎁",
    val price: Int = 0,
    val imageUrl: String? = null,
    val animationUrl: String? = null,
    val category: String? = null,
)

// ── Auth ────────────────────────────────────────────────────────────
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(
    val success: Boolean = false,
    val token: String? = null,
    val user: User? = null,
    val error: String? = null,
)

data class StreamsResponse(
    val code: Int = 0,
    val msg: String? = null,
    val data: StreamsData? = null,
)
data class StreamsData(val streams: List<Streamer> = emptyList())

// ── Legendas ao vivo ────────────────────────────────────────────────
data class TranslationPrefs(
    val subtitles: Boolean = false,
    val chat: Boolean = false,
    val lang: String = "pt",
    val sourceLang: String = "pt",
)

// ── Conversa (mensagens privadas) ───────────────────────────────────
data class Conversation(
    val id: String = "",
    val userId: String? = null,
    val otherUserId: String? = null,
    val otherUser: User? = null,
    val participant: User? = null,
    val participantId: String? = null,
    val lastMessage: String? = null,
    val lastMessageText: String? = null,
    val lastMessageAt: Any? = null,
    val updatedAt: Any? = null,
    val unreadCount: Int = 0,
    val unread: Int = 0,
    val isLive: Boolean = false,
    val partnerIsLive: Boolean = false,
    val partner: User? = null,
    // Campos reais retornados por GET /api/users/{id}/messages (web)
    val friend: User? = null,
    val timestamp: Any? = null,
)

// ── Respostas genéricas da API (dados heterogêneos) ─────────────────
data class UsersResponse(
    val success: Boolean = false,
    val users: List<User> = emptyList(),
    val data: List<User>? = null,
    val items: List<User>? = null,
)

data class ConversationsResponse(
    val success: Boolean = false,
    val conversations: List<Conversation> = emptyList(),
    val data: List<Conversation>? = null,
    val items: List<Conversation>? = null,
)

data class MessagesResponse(
    val success: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val data: List<ChatMessage>? = null,
)

data class FriendsResponse(
    val success: Boolean = false,
    val friends: List<User> = emptyList(),
    val requests: List<User> = emptyList(),
    val data: List<User>? = null,
    val users: List<User>? = null,
)

data class ShopItem(
    val id: String = "",
    val name: String = "",
    val description: String? = null,
    val price: Int = 0,
    val priceBRL: Double? = null,
    val imageUrl: String? = null,
    val icon: String? = null,
    val category: String? = null,
    val owned: Boolean = false,
    val equipped: Boolean = false,
    val active: Boolean = false,
    val type: String? = null,
    val rarity: String? = null,
    val image: String? = null,
    val duration: Int? = null,
    val durationDays: Int? = null,
    val isActive: Boolean? = null,
)

// Inventário da loja — GET /api/shop/user/{userId}/inventory
data class ShopInventoryEntry(
    val itemId: String = "",
    val avatarId: String? = null,
    val isCurrent: Boolean? = null,
)
data class ShopInventoryResponse(
    val mochilas: List<ShopInventoryEntry> = emptyList(),
    val quadros: List<ShopInventoryEntry> = emptyList(),
    val carros: List<ShopInventoryEntry> = emptyList(),
    val bolhas: List<ShopInventoryEntry> = emptyList(),
    val aneis: List<ShopInventoryEntry> = emptyList(),
    val avatars: List<ShopInventoryEntry> = emptyList(),
) {
    fun idsFor(category: String): Set<String> = when (category) {
        "mochilas" -> mochilas.map { it.itemId }.toSet()
        "quadros" -> quadros.map { it.itemId }.toSet()
        "carros" -> carros.map { it.itemId }.toSet()
        "bolhas" -> bolhas.map { it.itemId }.toSet()
        "aneis" -> aneis.map { it.itemId }.toSet()
        "avatars" -> avatars.map { it.avatarId ?: it.itemId }.toSet()
        else -> emptySet()
    }
    fun equippedIdFor(category: String): String? = when (category) {
        "avatars" -> avatars.firstOrNull { it.isCurrent == true }?.let { it.avatarId ?: it.itemId }
        else -> null
    }
}

data class ShopResponse(
    val success: Boolean = false,
    val items: List<ShopItem> = emptyList(),
    val data: List<ShopItem>? = null,
    val backpacks: List<ShopItem>? = null,
    val frames: List<ShopItem>? = null,
    val cars: List<ShopItem>? = null,
    val bubbles: List<ShopItem>? = null,
    val rings: List<ShopItem>? = null,
    val avatars: List<ShopItem>? = null,
)

data class PurchasePackage(
    val id: String = "",
    val name: String = "",
    val diamonds: Int = 0,
    val price: Double = 0.0,
    val bonus: Int = 0,
    val popular: Boolean = false,
    val isFreeDev: Boolean = false,
    val currency: String? = null,
    val imageUrl: String? = null,
)

data class PackagesResponse(
    val success: Boolean = false,
    val packages: List<PurchasePackage> = emptyList(),
    val data: List<PurchasePackage>? = null,
)

data class WalletInfo(
    val diamonds: Int = 0,
    val earnings: Double = 0.0,
    val balance: Double = 0.0,
    val withdrawals: List<Map<String, Any?>>? = null,
    val transactions: List<Map<String, Any?>>? = null,
    val currency: String? = null,
)

data class VipPlan(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val durationDays: Int = 30,
    val badge: String? = null,
    val color: String? = null,
    val features: List<String> = emptyList(),
)

data class GenericResponse(
    val success: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val data: Any? = null,
    val code: Int = 0,
    val msg: String? = null,
)
