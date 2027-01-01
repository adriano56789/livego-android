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
class ReplyToMapDeserializer : JsonDeserializer<Map<String, Any?>> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): Map<String, Any?> {
        if (json == null || json.isJsonNull || !json.isJsonObject) return emptyMap()
        return runCatching {
            context?.deserialize(json, Map::class.java) as? Map<String, Any?>
        }.getOrNull() ?: emptyMap()
    }
}

// ── Usuário ──────────────────────────────────────────────────────────
data class User(
    val id: String = "",
    val identification: String = "",
    val name: String = "",
    val displayName: String = "",
    val username: String = "",
    val email: String = "",
    val language: String = "pt",
    @JsonAdapter(ReplyToMapDeserializer::class)
    val cadastral: Map<String, Any?> = emptyMap(),
    val avatarUrl: String = "",
    val avatar: String = "",
    val coverUrl: String = "",
    val streamKey: String = "",
    val playbackUrl: String = "",
    val roomId: String = "",
    val livekitUrl: String = "",
    val livekitToken: String = "",
    val livekitRoom: String = "",
    val photos: List<Any?> = emptyList(),
    val avatarImages: List<Any?> = emptyList(),
    val level: Int = 1,
    val xp: Int = 0,
    val rank: Int = 0,
    val fans: Int = 0,
    val following: Int = 0,
    val receptores: Int = 0,
    val enviados: Int = 0,
    val diamonds: Int = 0,
    val earnings: Double = 0.0,
    @SerializedName("earnings_withdrawn")
    val earningsWithdrawn: Double = 0.0,
    @SerializedName("diamonds_purchased")
    val diamondsPurchased: Int = 0,
    val gender: String = "not_specified",
    val age: Int = 25,
    val bio: String = "",
    val isOnline: Boolean = false,
    val activeBubbleId: String = "",
    val activeFrameId: String = "",
    val country: String = "br",
    val city: String = "",
    val state: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distance: String = "",
    val isBroadcaster: Boolean = false,
    val isVIP: Boolean = false,
    @SerializedName(value = "isFollowed", alternate = ["is_followed"])
    val isFollowed: Boolean = false,
    @SerializedName(value = "isFriend", alternate = ["is_friend"])
    val isFriend: Boolean = false,
    @SerializedName("followersList")
    val followersList: List<Any?> = emptyList(),
    @SerializedName("followingList")
    val followingList: List<Any?> = emptyList(),
    val blockedUsers: List<Any?> = emptyList(),
    val friendsList: List<Any?> = emptyList(),
    val topFansAvatars: List<Any?> = emptyList(),
    val accountStatus: String = "active",
    val vipSubscriptionDate: String = "",
    val vipExpirationDate: String = "",
    val isAvatarProtected: Boolean = false,
    val streamPreviewEnabled: Boolean = false,
    @SerializedName(value = "isAdmin", alternate = ["is_admin", "isadmin"])
    val isAdmin: Boolean = false,
    val role: String = "user",
    @SerializedName(value = "userRole", alternate = ["user_role"])
    val userRole: String = "user",
    val screenSecurityEnabled: Boolean = false,
    val showActivityStatus: Boolean = true,
    val showLocation: Boolean = true,
    val locationPermission: String = "prompt",
    val pipEnabled: Boolean = true,
    val chatPermission: String = "all",
    @JsonAdapter(ReplyToMapDeserializer::class)
    val privateStreamSettings: Map<String, Boolean> = emptyMap(),
    @JsonAdapter(ReplyToMapDeserializer::class)
    val beautySettings: Map<String, Any?> = emptyMap(),
    val isLive: Boolean = false,
    val streamStatus: String = "",
    val currentStreamId: String = "",
    val permanentStreamId: String = "",
    val visitTimestamp: String = "",
    val lastSeen: String = "",
    @JsonAdapter(LocationStringDeserializer::class)
    val location: String = "",
    val obras: List<Any?> = emptyList(),
    val curtidas: List<Any?> = emptyList(),
    val ownedFrames: List<Any?> = emptyList(),
    val birthday: String = "",
    val residence: String = "",
    @SerializedName("emotional_status")
    val emotionalStatus: String = "",
    val tags: List<Any?> = emptyList(),
    val profession: String = "",
    val platformEarnings: Double = 0.0,
    val ageVerified: Boolean = false,
    val ageVerificationStatus: String = "none",
    val isVerified: Boolean = false,
    @SerializedName("withdrawal_method")
    @JsonAdapter(ReplyToMapDeserializer::class)
    val withdrawalMethod: Map<String, Any?> = emptyMap(),
    @SerializedName("adminWithdrawalMethod")
    val adminWithdrawalMethod: Any? = null,
    @SerializedName("withdrawal_requests")
    val withdrawalRequests: List<Any?> = emptyList(),
    val frameExpiration: Any? = null,
    val password: String = "",
    val token: String = "",
    val ageVerifiedAt: String = "",
    val microphonePermissionStatus: String = "prompt",
    @JsonAdapter(ReplyToMapDeserializer::class)
    val pushNotificationSettings: Map<String, Boolean> = emptyMap(),
    @JsonAdapter(ReplyToMapDeserializer::class)
    val notificationSettings: Map<String, Boolean> = emptyMap(),
    val audioRecordingEnabled: Boolean = false,
    val audioRecordingPermanent: Boolean = false,
    val audioRecordingGrantedAt: String = "",
    val audioRecordingDeniedAt: String = "",
    val cameraPermissionStatus: String = "prompt",
    val cameraAccessEnabled: Boolean = false,
    val cameraAccessPermanent: Boolean = false,
    val cameraAccessGrantedAt: String = "",
    val cameraAccessDeniedAt: String = "",
    val loginCount: Int = 0,
    val lastLogin: String = "",
    val profileViews: Int = 0,
    val totalLives: Int = 0,
    val livesJoined: Int = 0,
    val messagesSent: Int = 0,
    val searchesPerformed: Int = 0,
    val recentActivities: List<Any?> = emptyList(),
    val rouletteSpinCost: Int = 0,
    @SerializedName("earnings_locked")
    val earningsLocked: Double = 0.0,
    @SerializedName("earnings_debt")
    val earningsDebt: Double = 0.0,
    @SerializedName("risk_diamonds")
    val riskDiamonds: Double = 0.0,
    val purchaseBlocked: Boolean = false,
    val purchaseBlockReason: String = "",
    val purchaseBlockedAt: String = "",
    val pandablueSubmerchantId: Long = 0L,
    val pandablueSubmerchantStatus: String = "",
    val pandablueSubmerchantEmail: String = "",
    val isNewUser: Boolean = true,
    val newUserNotified: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = "",
)

// ── Card de live (GET /api/streams?isLive=true) ─────────────────────
data class Streamer(
    val id: String = "",
    val streamId: String = "",
    val streamKey: String = "",
    val name: String = "",
    val avatar: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val cover: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "popular",
    val categoryList: List<String> = emptyList(),
    val hostId: String = "",
    val viewerCount: Int = 0,
    val viewers: Int = 0,
    val likeCount: Int = 0,
    val diamonds: Int = 0,
    val isLive: Boolean = false,
    val isHot: Boolean = false,
    val streamStatus: String = "preparing",
    val country: String = "br",
    val countryName: String = "",
    val flagUrl: String = "",
    val tags: List<String> = emptyList(),
    val giftRank: Int = 0,
    val level: Int = 1,
    val isPrivate: Boolean = false,
    val entryFee: Int = 0,
    val isVoiceRoom: Boolean = false,
    val onlineTotal: Int = 0,
    val notice: String = "",
    @JsonAdapter(ReplyToMapDeserializer::class)
    val metaData: Map<String, Any?> = emptyMap(),
    val invitedUsers: List<Any?> = emptyList(),
    val startTime: String = "",
    val roomId: String = "",
    val livekitUrl: String = "",
    val livekitToken: String = "",
    val livekitRoom: String = "",
    val playbackUrl: String = "",
    val hlsUrl: String = "",
    val webrtcUrl: String = "",
    val flvUrl: String = "",
    val description: String = "",
    val roomType: String = "",
    val quality: String = "HD",
    val maxViewers: Int = 1000,
    val chatEnabled: Boolean = true,
    val giftsEnabled: Boolean = true,
    val microphoneEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val autoFollowEnabled: Boolean = false,
    val autoInviteEnabled: Boolean = false,
    val moderators: List<String> = emptyList(),
    val kickedUsers: List<String> = emptyList(),
    val mutedUsers: List<String> = emptyList(),
    val paidEntryUsers: List<String> = emptyList(),
    @JsonAdapter(ReplyToMapDeserializer::class)
    val host: Map<String, Any?> = emptyMap(),
)

// ── Chat ────────────────────────────────────────────────────────────
data class ChatMessage(
    val id: String = "",
    val type: String = "chat",
    val user: String = "",
    val userId: String = "",
    val message: String = "",
    val text: String = "",
    val avatar: String = "",
    val avatarUrl: String = "",
    val level: Int = 1,
    val timestamp: Any? = null,
    val isCaption: Boolean = false,
    val captionLang: String = "pt",
    val isInterim: Boolean = false,
    val isRoulette: Boolean = false,
    val isGift: Boolean = false,
    val gender: String = "",
    val age: Int = 0,
    val isModerator: Boolean = false,
    val username: String = "",
    val activeBubbleId: String = "",
    val activeFrameId: String = "",
    val giftName: String = "",
    val giftIcon: String = "",
    val quantity: Int = 0,
    val violationUserId: String = "",
    val violationUserName: String = "",
    val violationType: String = "",
    val chatId: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
    val messageType: String = "text",
    val isRead: Boolean = false,
    val sentAt: String = "",
    val from: String = "",
    val to: String = "",
    val imageUrl: String = "",
    @JsonAdapter(ReplyToMapDeserializer::class)
    val replyTo: Map<String, Any?> = emptyMap(),
    val senderName: String = "",
    val senderAvatar: String = "",
    val senderFrameId: String = "",
    val senderAge: Int = 0,
    val senderLevel: Int = 1,
    val senderIdentification: String = "",
    val senderBirthday: String = "",
    val status: String = "sent",
)

// ── Presente ────────────────────────────────────────────────────────
data class Gift(
    val id: String = "",
    val name: String = "",
    val icon: String = "🎁",
    val price: Int = 0,
    val imageUrl: String = "",
    val animationUrl: String = "",
    val videoUrl: String = "",
    val category: String = "Popular",
    val duration: Int = 0,
    val triggersAutoFollow: Boolean = false,
    val isActive: Boolean = true,
)

// ── Auth ────────────────────────────────────────────────────────────
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(
    val success: Boolean = false,
    val token: String = "",
    val user: User = User(),
    val error: String = "",
)

data class StreamsResponse(
    val code: Int = 0,
    val msg: String = "",
    val data: StreamsData = StreamsData(),
)
data class StreamsData(
    val streams: List<Streamer> = emptyList(),
    val nextCursor: String = "",
    val hasMore: Boolean = false,
)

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
    val userId: String = "",
    val otherUserId: String = "",
    val otherUser: User = User(),
    val participant: User = User(),
    val participantId: String = "",
    val lastMessage: String = "",
    val lastMessageText: String = "",
    val lastMessageAt: Any? = null,
    val updatedAt: Any? = null,
    val unreadCount: Int = 0,
    val unread: Int = 0,
    val isLive: Boolean = false,
    val partnerIsLive: Boolean = false,
    val partner: User = User(),
    // Campos reais retornados por GET /api/users/{id}/messages (web)
    val friend: User = User(),
    val timestamp: Any? = null,
)

// ── Respostas genéricas da API (dados heterogêneos) ─────────────────
data class UsersResponse(
    val success: Boolean = false,
    val query: String = "",
    val count: Int = 0,
    val users: List<User> = emptyList(),
    val data: List<User> = emptyList(),
    val items: List<User> = emptyList(),
    val error: String = "",
)

data class ConversationsResponse(
    val success: Boolean = false,
    val conversations: List<Conversation> = emptyList(),
    val data: List<Conversation> = emptyList(),
    val items: List<Conversation> = emptyList(),
)

data class MessagesResponse(
    val success: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val total: Int = 0,
    val data: List<ChatMessage> = emptyList(),
    val error: String = "",
)

data class FriendsResponse(
    val success: Boolean = false,
    val friends: List<User> = emptyList(),
    val requests: List<User> = emptyList(),
    val data: List<User> = emptyList(),
    val users: List<User> = emptyList(),
)

data class ShopItem(
    val id: String = "",
    @SerializedName("_id")
    val mongoId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val priceBRL: Double = 0.0,
    val imageUrl: String = "",
    val icon: String = "",
    val category: String = "mochila",
    val owned: Boolean = false,
    val equipped: Boolean = false,
    val active: Boolean = true,
    val type: String = "",
    val rarity: String = "common",
    val image: String = "",
    val duration: Int = 0,
    val durationDays: Int = 0,
    val isActive: Boolean = true,
    val createdAt: String = "",
    val updatedAt: String = "",
)

// Inventário da loja — GET /api/shop/user/{userId}/inventory
data class ShopInventoryEntry(
    val itemId: String = "",
    val avatarId: String = "",
    val isCurrent: Boolean = false,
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
        "avatars" -> avatars.map { it.avatarId.ifEmpty { it.itemId } }.toSet()
        else -> emptySet()
    }
    fun equippedIdFor(category: String): String? = when (category) {
        "avatars" -> avatars.firstOrNull { it.isCurrent }?.let { it.avatarId.ifEmpty { it.itemId } }
        else -> null
    }
}

data class ShopResponse(
    val success: Boolean = false,
    val items: List<ShopItem> = emptyList(),
    val data: List<ShopItem> = emptyList(),
    val backpacks: List<ShopItem> = emptyList(),
    val frames: List<ShopItem> = emptyList(),
    val cars: List<ShopItem> = emptyList(),
    val bubbles: List<ShopItem> = emptyList(),
    val rings: List<ShopItem> = emptyList(),
    val avatars: List<ShopItem> = emptyList(),
)

data class PurchasePackage(
    val id: String = "",
    val name: String = "",
    val diamonds: Int = 0,
    val price: Double = 0.0,
    val bonus: Int = 0,
    val popular: Boolean = false,
    val isFreeDev: Boolean = false,
    val currency: String = "BRL",
    val icon: String = "",
    val imageUrl: String = "",
)

data class PackagesResponse(
    val success: Boolean = false,
    val packages: List<PurchasePackage> = emptyList(),
    val data: List<PurchasePackage> = emptyList(),
)

data class WalletInfo(
    val diamonds: Int = 0,
    val earnings: Double = 0.0,
    val balance: Double = 0.0,
    val withdrawals: List<Map<String, Any?>> = emptyList(),
    val transactions: List<Map<String, Any?>> = emptyList(),
    val currency: String = "BRL",
)

data class VipPlan(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val durationDays: Int = 30,
    val diamondsPrice: Int = 0,
    val badge: String = "",
    val color: String = "",
    val features: List<String> = emptyList(),
    val active: Boolean = true,
    val createdAt: String = "",
    val updatedAt: String = "",
)

data class GenericResponse(
    val success: Boolean = false,
    val message: String = "",
    val error: String = "",
    val data: Any = Any(),
    val code: Int = 0,
    val msg: String = "",
)

// ── Pedidos / Pagamentos (PandaBlue / PIX) ───────────────────────────
data class Order(
    val id: String = "",
    val userId: String = "",
    val packageId: String = "",
    val amount: Double = 0.0,
    val diamonds: Int = 0,
    val status: String = "pending",
    val paymentStatus: String = "",
    val paymentMethod: String = "pix",
    val pixCode: String = "",
    val pixQrCode: String = "",
    val pixExpiration: String = "",
    val externalReference: String = "",
    val paymentSessionId: String = "",
    val redirectUrl: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
)

// ── Saques / Retiradas ──────────────────────────────────────────────
data class Withdrawal(
    val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val netAmount: Double = 0.0,
    val feeAmount: Double = 0.0,
    val description: String = "",
    val status: String = "pending",
    val externalReference: String = "",
    val payerEmail: String = "",
    val failureReason: String = "",
    val processedAt: String = "",
    val completedAt: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
)

// ── Transações de Presentes ──────────────────────────────────────────
data class GiftTransaction(
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val giftId: String = "",
    val giftName: String = "",
    val amount: Int = 1,
    val giftValue: Int = 0,
    val totalDiamonds: Int = 0,
    val streamId: String = "",
    val createdAt: String = "",
)
