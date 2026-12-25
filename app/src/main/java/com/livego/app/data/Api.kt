package com.livego.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.livego.app.core.Env
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.livego.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// ── Retrofit service ────────────────────────────────────────────────
interface LiveGoApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refreshSession(): AuthResponse

    @GET("api/streams")
    suspend fun getLiveStreamers(
        @Query("category") category: String,
        @Query("isLive") isLive: Boolean = true,
        @Query("userId") userId: String? = null,
        @Query("country") country: String? = null,
    ): StreamsResponse

    // GET /api/lives/:id → { success, stream: <Streamer doc> } — MESMA rota do
    // web (api.getLiveDetails). O doc Streamer tem id=hostId, streamKey, viewers,
    // isPrivate, entryFee, diamonds etc.
    @GET("api/lives/{id}")
    suspend fun getLiveDetails(@Path("id") id: String): Map<String, Any?>

    // Histórico de chat da live — web usa /api/streams/:id/live-messages?limit=50
    // → { messages: [...] } (LiveMessage TTL 24h). NÃO confundir com /messages
    // (chat privado por chatId).
    @GET("api/streams/{id}/live-messages")
    suspend fun getLiveMessages(
        @Path("id") id: String,
        @Query("limit") limit: Int = 50,
    ): Map<String, Any?>

    // online-users devolve ARRAY puro de User & { value } (web getStreamOnlineUsers)
    @GET("api/streams/{id}/online-users")
    suspend fun getStreamOnlineUsers(@Path("id") id: String): List<Map<String, Any?>>

    @GET("api/streams/{id}/messages")
    suspend fun getStreamMessages(@Path("id") id: String): List<ChatMessage>

    @GET("api/live/check-access/{liveId}")
    suspend fun checkAccess(
        @Path("liveId") liveId: String,
        @Query("userId") userId: String,
    ): Map<String, Any?>

    @POST("api/streams")
    suspend fun createStream(@Body body: Any): Map<String, Any?>

    @POST("api/streams/{id}/publish")
    suspend fun publishStream(@Path("id") id: String): Map<String, Any?>

    @POST("api/streams/{id}/publish-token")
    suspend fun publishToken(@Path("id") id: String): Map<String, Any?>

    @POST("api/streams/prepare")
    suspend fun prepareStream(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/end-all")
    suspend fun endAllStreams(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/start")
    suspend fun startStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/heartbeat")
    suspend fun streamHeartbeat(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/live-message")
    suspend fun sendLiveMessage(@Body body: Any): Map<String, Any?>

    // ── Auth / conta ────────────────────────────────────────────────
    @POST("api/auth/register")
    suspend fun register(@Body body: Any): Map<String, Any?>

    @POST("api/auth/logout")
    suspend fun logout(): Map<String, Any?>

    @GET("api/users/me")
    suspend fun getMe(): Map<String, Any?>

    @PUT("api/users/me")
    suspend fun updateMe(@Body body: Any): Map<String, Any?>

    @POST("api/upload/avatar")
    suspend fun uploadAvatar(@Body body: Any): Map<String, Any?>

    @GET("api/age-verification/status")
    suspend fun ageVerificationStatus(): Map<String, Any?>

    // ── Streams / live ─────────────────────────────────────────────
    @GET("api/streams/check-active")
    suspend fun checkActiveStream(@Query("userId") userId: String): Map<String, Any?>

    @GET("api/streams/{id}/online-users")
    suspend fun getOnlineUsers(@Path("id") id: String): Map<String, Any?>

    @POST("api/live/pay-fee")
    suspend fun payEntryFee(@Body body: Any): Map<String, Any?>

    @POST("api/live/set-private-fee")
    suspend fun setPrivateFee(@Body body: Any): Map<String, Any?>

    @POST("api/live/grant-access")
    suspend fun grantAccess(@Body body: Any): Map<String, Any?>

    @POST("api/live/end")
    suspend fun endLive(@Body body: Any): Map<String, Any?>

    // SRS/live lifecycle (web parity) — backend já implementado em LiveRoutes.kt / router Application.kt
    @POST("api/live/start")
    suspend fun startLive(@Body body: Any): Map<String, Any?>

    @POST("api/live/beat")
    suspend fun liveBeat(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/live/clear")
    suspend fun clearLive(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/live/monitoring/success")
    suspend fun liveMonitoringSuccess(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/live/info")
    suspend fun getLiveInfo(
        @Query("liveId") liveId: String? = null,
        @Query("streamId") streamId: String? = null,
        @Query("likeNum") likeNum: String? = null,
    ): Map<String, Any?>

    // ── LiveKit (SFU) — transmissão ao vivo + salas de voz ─────────────
    // Mesmo contrato do backend (LivekitRoutes / LiveKitLiveController):
    //   POST /api/livekit/live/start  { userId, title, category, isPrivate }
    //     -> { roomId, streamId, token, url, canPublish:true }
    //   POST /api/livekit/live/join  { roomId, userId }
    //     -> { token, url, canPublish:false }
    //   POST /api/livekit/live/stop  { roomId, userId }
    //   GET  /api/livekit/live/rooms
    //   POST /api/livekit/token      { type: "voice", id: roomId }
    //     -> { token, url, room, canPublish }
    @POST("api/livekit/live/start")
    suspend fun livekitStart(@Body body: Any): Map<String, Any?>

    @POST("api/livekit/live/join")
    suspend fun livekitJoin(@Body body: Any): Map<String, Any?>

    @POST("api/livekit/live/stop")
    suspend fun livekitStop(@Body body: Any): Map<String, Any?>

    @GET("api/livekit/live/rooms")
    suspend fun livekitRooms(): Map<String, Any?>

    @POST("api/livekit/token")
    suspend fun livekitVoiceToken(@Body body: Any): Map<String, Any?>

    @GET("api/history/streams")
    suspend fun getLiveHistory(@Query("userId") userId: String): Map<String, Any?>

    // ── Mensagens / chats ──────────────────────────────────────────
    // Conversas: mesma rota do web — GET /api/users/{userId}/messages
    // (array puro de {id, friend, lastMessage, timestamp, unreadCount})
    // implementada em getUserMessages abaixo.

    // Histórico de mensagens do chat 1:1:
    // GET /api/messages/chats/{partnerId}/messages?currentUserId={me}
    @GET("api/messages/chats/{userId}/messages")
    suspend fun getDirectMessages(
        @Path("userId") userId: String,
        @Query("currentUserId") currentUserId: String,
    ): MessagesResponse

    // Envio de mensagem privada — POST /api/chats/send {from,to,text}
    // (sendChatMessage já existe abaixo)

    // Marcar como lidas — PUT /api/messages/read {messageIds, userId}
    @PUT("api/messages/read")
    suspend fun markMessagesRead(@Body body: Any): Map<String, Any?>

    @DELETE("api/messages/chats/{conversationId}")
    suspend fun deleteConversation(@Path("conversationId") conversationId: String): Map<String, Any?>

    // ── Amigos / follows ───────────────────────────────────────────
    @GET("api/users")
    suspend fun searchUsers(@Query("q") q: String, @Query("limit") limit: Int = 20): UsersResponse

    @GET("api/search/users")
    suspend fun searchUsersByName(
        @Query("q") q: String,
        @Query("limit") limit: Int = 20,
    ): UsersResponse

    // GET /api/users — lista de usuários (avatarGuard compara hashes de avatar)
    @GET("api/users")
    suspend fun getAllUsers(): List<User>

    // Fans/seguindo/amigos — MESMAS rotas do web (api.getFansUsers etc.):
    // GET /api/users/{id}/fans|following|friends → array puro de usuários
    @GET("api/users/{id}/fans")
    suspend fun getFollowers(@Path("id") id: String): List<User>

    @GET("api/users/{id}/following")
    suspend fun getFollowing(@Path("id") id: String): List<User>

    @GET("api/users/{id}/friends")
    suspend fun getFriends(@Path("id") id: String): List<User>

    @GET("api/users/{id}/visitors")
    suspend fun getVisitors(@Path("id") id: String): List<User>

    // Follow — MESMA rota do web (api.followUser):
    // POST /api/users/{followedId}/toggle-follow
    @POST("api/users/{id}/toggle-follow")
    suspend fun toggleFollow(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    // Blocklist — MESMA rota do web (api.getBlockedUsers):
    // GET /api/users/me/blocklist → array puro de usuários
    @GET("api/users/me/blocklist")
    suspend fun getBlockList(): List<User>

    @POST("api/users/me/blocklist")
    suspend fun blockUser(@Body body: Any): Map<String, Any?>

    // Desbloquear — MESMA rota do web (api.unblockUser):
    // DELETE /api/users/{userId}/unblock
    @DELETE("api/users/{id}/unblock")
    suspend fun unblockUser(@Path("id") id: String): Map<String, Any?>

    @GET("api/invitations/received")
    suspend fun getFriendRequests(): FriendsResponse

    @POST("api/invitations/send")
    suspend fun sendFriendRequest(@Body body: Any): Map<String, Any?>

    @POST("api/invitations/{id}/respond")
    suspend fun respondFriendRequest(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    // ── Ranking / top fans ─────────────────────────────────────────
    @GET("api/ranking/{userId}")
    suspend fun getRanking(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/ranking/{period}")
    suspend fun getRankingForPeriod(
        @Path("period") period: String,
        @Query("userId") userId: String? = null,
        @Query("scope") scope: String? = null,
        @Query("_t") cacheBuster: Long = System.currentTimeMillis(),
    ): List<Map<String, Any?>>

    @GET("api/level/{userId}")
    suspend fun getLevel(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/level/leaderboard")
    suspend fun getLevelLeaderboard(): Map<String, Any?>

    // ── Loja / shop — MESMAS rotas do web (shopAPI.*):
    // GET /api/shop/{cat} → array puro de itens
    @GET("api/shop/mochilas")
    suspend fun getBackpacks(): List<ShopItem>

    @GET("api/shop/quadros")
    suspend fun getFrames(): List<ShopItem>

    @GET("api/shop/carros")
    suspend fun getCars(): List<ShopItem>

    @GET("api/shop/bolhas")
    suspend fun getBubbles(): List<ShopItem>

    @GET("api/shop/aneis")
    suspend fun getRings(): List<ShopItem>

    @GET("api/shop/avatars")
    suspend fun getAvatars(): List<ShopItem>

    // Compra/equip — body {userId} obrigatório (igual web)
    @POST("api/shop/{category}/{itemId}/purchase")
    suspend fun purchaseShopItem(
        @Path("category") category: String,
        @Path("itemId") itemId: String,
        @Body body: Any,
    ): Map<String, Any?>

    @POST("api/shop/{category}/{itemId}/equip")
    suspend fun equipShopItem(
        @Path("category") category: String,
        @Path("itemId") itemId: String,
        @Body body: Any,
    ): Map<String, Any?>

    // Inventário do usuário — GET /api/shop/user/{userId}/inventory
    @GET("api/shop/user/{userId}/inventory")
    suspend fun getShopInventory(@Path("userId") userId: String): ShopInventoryResponse

    // ── Diamantes / pacotes / checkout ─────────────────────────────
    // Pacotes de diamantes — MESMA rota do web (api.getDiamondPackages):
    // GET /api/checkout/pack → array puro [{id,diamonds,price,bonus,isFreeDev,icon}]
    @GET("api/checkout/pack")
    suspend fun getDiamondPackages(): List<PurchasePackage>

    @GET("api/packages")
    suspend fun getPackages(): PackagesResponse

    @POST("api/checkout/pack")
    suspend fun checkoutPack(@Body body: Any): Map<String, Any?>

    @POST("api/checkout/pix")
    suspend fun checkoutPix(@Body body: Any): Map<String, Any?>

    @POST("api/checkout/credit-card")
    suspend fun checkoutCard(@Body body: Any): Map<String, Any?>

    // Retorna array puro de PurchaseRecord (igual api.getPurchaseHistory do web)
    @GET("api/wallet/purchases/history/{userId}")
    suspend fun getPurchaseHistory(@Path("userId") userId: String): List<Map<String, Any?>>

    @GET("api/wallet/earnings/get/{userId}")
    suspend fun getEarnings(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/wallet/earnings/calculate")
    suspend fun calculateEarnings(@Query("amount") amount: Double): Map<String, Any?>

    // ── Saques (PandaBlue) ─────────────────────────────────────────
    @POST("api/pandablue/withdraw")
    suspend fun requestWithdrawal(@Body body: Any): Map<String, Any?>

    @GET("api/pandablue/connect/status")
    suspend fun pandaConnectStatus(): Map<String, Any?>

    // Cotação de saque — MESMA rota do web (api.getPandaQuote):
    // GET /api/pandablue/quote?amount={diamantes}&currency={BRL|USD|EUR}
    @GET("api/pandablue/quote")
    suspend fun pandaQuote(
        @Query("amount") amount: Int,
        @Query("currency") currency: String,
    ): Map<String, Any?>

    @POST("api/pandablue/connect/onboarding")
    suspend fun pandaOnboarding(@Body body: Any): Map<String, Any?>

    @POST("api/withdrawals/pix")
    suspend fun withdrawPix(@Body body: Any): Map<String, Any?>

    @POST("api/withdrawals/bank")
    suspend fun withdrawBank(@Body body: Any): Map<String, Any?>

    @GET("api/withdrawals/history/{userId}")
    suspend fun getWithdrawalHistory(@Path("userId") userId: String): Map<String, Any?>

    // ── VIP ────────────────────────────────────────────────────────
    @GET("api/vip/plans")
    suspend fun getVipPlans(): Map<String, Any?>

    @POST("api/interactions/vip/subscribe/{planId}")
    suspend fun subscribeVip(@Path("planId") planId: String): Map<String, Any?>

    // ── PK ─────────────────────────────────────────────────────────
    @GET("api/pk/config")
    suspend fun getPkConfig(): Map<String, Any?>

    @GET("api/pk/active-for-stream/{streamId}")
    suspend fun getActivePk(@Path("streamId") streamId: String): Map<String, Any?>

    @POST("api/pk/start")
    suspend fun startPk(@Body body: Any): Map<String, Any?>

    @POST("api/pk/end")
    suspend fun endPk(@Body body: Any): Map<String, Any?>

    @POST("api/pk/score")
    suspend fun updatePkScore(@Body body: Any): Map<String, Any?>

    // ── Salas de voz ───────────────────────────────────────────────
    @GET("api/voice-rooms")
    suspend fun getVoiceRooms(): Map<String, Any?>

    @GET("api/voice-rooms/{id}")
    suspend fun getVoiceRoom(@Path("id") id: String): Map<String, Any?>

    @POST("api/voice-rooms/{id}/join")
    suspend fun joinVoiceRoom(@Path("id") id: String): Map<String, Any?>

    // ── Interações / feed ──────────────────────────────────────────
    @GET("api/interactions/feed/photos")
    suspend fun getFeedPhotos(@Query("userId") userId: String?): List<Map<String, Any?>>

    // Visitantes — MESMA rota do web (api.getVisitors):
    // GET /api/interactions/visitors/list/{userId} → array de usuários
    @GET("api/interactions/visitors/list/{userId}")
    suspend fun getVisitorsList(@Path("userId") userId: String): List<User>

    @DELETE("api/interactions/visitors/clear/{userId}")
    suspend fun clearVisitors(@Path("userId") userId: String): Map<String, Any?>

    // Galeria de presentes — MESMA rota do web (api.getGifts):
    // GET /api/gifts → array puro de presentes
    @GET("api/gifts")
    suspend fun getGifts(): List<Map<String, Any?>>

    @GET("api/categories")
    suspend fun getCategories(): Map<String, Any?>

    @GET("api/notifications")
    suspend fun getNotifications(): Map<String, Any?>

    @GET("api/regions")
    suspend fun getRegions(): List<Map<String, Any?>>

    @GET("api/location/nearby")
    suspend fun getNearbyStreamers(): Map<String, Any?>

    @GET("api/online")
    suspend fun getOnlineUsers(): Map<String, Any?>

    // ── Roulette (roleta da live) ──────────────────────────────────
    @GET("api/roulette/items")
    suspend fun rouletteGetItems(@Query("ownerId") ownerId: String): List<Map<String, Any?>>

    @POST("api/roulette/items")
    suspend fun rouletteCreateItem(@Body body: Any): Map<String, Any?>

    @PUT("api/roulette/items/{id}")
    suspend fun rouletteUpdateItem(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @DELETE("api/roulette/items/{id}")
    suspend fun rouletteDeleteItem(@Path("id") id: String): Map<String, Any?>

    @POST("api/roulette/spin")
    suspend fun rouletteSpin(@Body body: Any): Map<String, Any?>

    @GET("api/roulette/cost/{ownerId}")
    suspend fun rouletteGetCost(@Path("ownerId") ownerId: String): Map<String, Any?>

    @PUT("api/roulette/cost")
    suspend fun rouletteSetCost(@Body body: Any): Map<String, Any?>

    @GET("api/roulette/spins/user/{userId}")
    suspend fun rouletteUserSpins(@Path("userId") userId: String, @Query("limit") limit: Int? = null): List<Map<String, Any?>>

    @GET("api/roulette/spins/stream/{streamId}")
    suspend fun rouletteStreamSpins(@Path("streamId") streamId: String, @Query("limit") limit: Int? = null): List<Map<String, Any?>>

    // ── Co-host ───────────────────────────────────────────────────
    @POST("api/cohost/create")
    suspend fun cohostCreate(@Body body: Any): Map<String, Any?>

    @PUT("api/cohost/request")
    suspend fun cohostRequest(@Body body: Any): Map<String, Any?>

    @PUT("api/cohost/accept")
    suspend fun cohostAccept(@Body body: Any): Map<String, Any?>

    @PUT("api/cohost/reject")
    suspend fun cohostReject(@Body body: Any): Map<String, Any?>

    @PUT("api/cohost/exit")
    suspend fun cohostExit(@Body body: Any): Map<String, Any?>

    @PUT("api/cohost/mute")
    suspend fun cohostMute(@Body body: Any): Map<String, Any?>

    @DELETE("api/cohost/{id}")
    suspend fun cohostRemove(@Path("id") id: String): Map<String, Any?>

    @GET("api/cohost/sessions/{streamId}")
    suspend fun cohostSessions(@Path("streamId") streamId: String): Map<String, Any?>

    // ── PK extra ──────────────────────────────────────────────────
    @GET("api/pk/{id}")
    suspend fun getPkBattle(@Path("id") id: String): Map<String, Any?>

    @POST("api/pk/heart")
    suspend fun pkHeart(@Body body: Any): Map<String, Any?>

    @POST("api/pk/finish")
    suspend fun pkFinish(@Body body: Any): Map<String, Any?>

    @GET("api/pk/invites/pending/{streamId}")
    suspend fun pkPendingInvites(@Path("streamId") streamId: String): Map<String, Any?>

    @POST("api/pk/invites/{id}/respond")
    suspend fun pkRespondInvite(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/pk/{id}/contributions")
    suspend fun pkContributions(@Path("id") id: String): Map<String, Any?>

    @POST("api/pk/config")
    suspend fun pkUpdateConfig(@Body body: Any): Map<String, Any?>

    // ── Call invitation (chamada 1:1 / multi) ─────────────────────
    @POST("api/call-invitation/invite")
    suspend fun callInvite(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/request")
    suspend fun callRequest(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/respond")
    suspend fun callRespond(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/host-respond")
    suspend fun callHostRespond(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/connected")
    suspend fun callConnected(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/connecting")
    suspend fun callConnecting(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/end")
    suspend fun callEnd(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/leave")
    suspend fun callLeave(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/reconnect")
    suspend fun callReconnect(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/remove")
    suspend fun callRemove(@Body body: Any): Map<String, Any?>

    @POST("api/call-invitation/sfu/join")
    suspend fun callSfuJoin(@Body body: Any): Map<String, Any?>

    @GET("api/call-invitation/state/{id}")
    suspend fun callState(@Path("id") id: String): Map<String, Any?>

    // ── Live extra ────────────────────────────────────────────────
    @POST("api/live/invite")
    suspend fun liveInvite(@Body body: Any): Map<String, Any?>

    @POST("api/live/invite/respond")
    suspend fun liveInviteRespond(@Body body: Any): Map<String, Any?>

    @POST("api/live/add-guest")
    suspend fun liveAddGuest(@Body body: Any): Map<String, Any?>

    @GET("api/live/online-users")
    suspend fun liveOnlineUsers(
        @Query("streamId") streamId: String? = null,
        @Query("mode") mode: String? = null,
    ): Map<String, Any?>

    @GET("api/live/source-data")
    suspend fun liveSourceData(): Map<String, Any?>

    @GET("api/lives/{id}")
    suspend fun getLive(@Path("id") id: String): Map<String, Any?>

    @GET("api/lives/{id}/stream")
    suspend fun getLiveStream(@Path("id") id: String): Map<String, Any?>

    @POST("api/streams/{id}/join")
    suspend fun joinStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/streams/{id}/balance")
    suspend fun getStreamBalance(@Path("id") id: String): Map<String, Any?>

    @GET("api/live/nearby")
    suspend fun getLiveNearby(): Map<String, Any?>

    @GET("api/live/following")
    suspend fun getLiveFollowing(): Map<String, Any?>

    @GET("api/live/new")
    suspend fun getLiveNew(): Map<String, Any?>

    @GET("api/streams/live")
    suspend fun getStreamsLive(): Map<String, Any?>

    @GET("api/v1/streams")
    suspend fun getV1Streams(
        @Query("status") status: String? = null,
        @Query("limit") limit: Int? = null,
    ): Map<String, Any?>

    @POST("api/lives/{id}/end")
    suspend fun endLiveById(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    // ── Streams extra ─────────────────────────────────────────────
    @PATCH("api/streams/{id}")
    suspend fun updateStream(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/streams/validate-access")
    suspend fun validateStreamAccess(@Body body: Any): Map<String, Any?>

    @POST("api/streams/{id}/end")
    suspend fun endStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/end-session")
    suspend fun endStreamSession(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/gift")
    suspend fun sendStreamGift(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/streams/{id}/like")
    suspend fun likeStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @DELETE("api/streams/{id}/like")
    suspend fun unlikeStream(@Path("id") id: String): Map<String, Any?>

    @GET("api/streams/{id}/likes")
    suspend fun getStreamLikes(@Path("id") id: String): Map<String, Any?>

    @POST("api/streams/{id}/leave")
    suspend fun leaveStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/save")
    suspend fun saveStream(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/cover")
    suspend fun uploadStreamCover(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @Multipart
    @POST("api/upload/cover/{id}")
    suspend fun uploadStreamCoverFile(
        @Path("id") id: String,
        @Part cover: okhttp3.MultipartBody.Part,
    ): Map<String, Any?>

    @GET("api/streams/{id}/status")
    suspend fun getStreamStatus(@Path("id") id: String): Map<String, Any?>

    @GET("api/streams/{id}/host-notice")
    suspend fun getHostNotice(@Path("id") id: String): Map<String, Any?>

    @POST("api/streams/{id}/host-notice")
    suspend fun postHostNotice(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/streams/{id}/interactions")
    suspend fun streamInteraction(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/streams/{id}/urls")
    suspend fun getStreamUrls(@Path("id") id: String): Map<String, Any?>

    // saveStreamUrls — web: POST /api/streams/:id/urls {rtmpIngestUrl, srtIngestUrl, playbackUrl, streamKey}
    @POST("api/streams/{id}/urls")
    suspend fun saveStreamUrls(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/streams/manual")
    suspend fun getManualStreams(): Map<String, Any?>

    @POST("api/streams/{id}/toggle-mic")
    suspend fun toggleStreamMic(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/toggle-sound")
    suspend fun toggleStreamSound(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/toggle-auto-follow")
    suspend fun toggleAutoFollow(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/streams/{id}/toggle-auto-invite")
    suspend fun toggleAutoInvite(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @PUT("api/streams/{id}/quality")
    suspend fun setStreamQuality(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    // ── Interactions / moderação ──────────────────────────────────
    @POST("api/interactions/streams/{id}/kick")
    suspend fun kickUser(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/interactions/streams/{id}/mute")
    suspend fun muteUser(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/interactions/streams/{id}/moderator")
    suspend fun setModerator(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/interactions/streams/{id}/moderators")
    suspend fun getModerators(@Path("id") id: String): Map<String, Any?>

    @GET("api/interactions/streams/{id}/muted")
    suspend fun getMutedUsers(@Path("id") id: String): Map<String, Any?>

    @POST("api/interactions/streams/{id}/private-invite")
    suspend fun privateInvite(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/interactions/streams/invited-streams")
    suspend fun getInvitedStreams(): Map<String, Any?>

    @GET("api/interactions/presents/live/{streamId}")
    suspend fun getLivePresents(@Path("streamId") streamId: String): Map<String, Any?>

    @POST("api/interactions/photos/upload/{userId}")
    suspend fun uploadInteractionPhoto(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/interactions/effects/purchase-frame/{frameId}")
    suspend fun purchaseFrameEffect(@Path("frameId") frameId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/interactions/effects/frames")
    suspend fun getFrameEffects(): Map<String, Any?>

    // Versões "raw" — o backend pode devolver array puro ou objeto;
    // JsonElement cobre os dois casos (usado pela tela Market/Loja).
    @GET("api/interactions/effects/frames")
    suspend fun getAvatarFramesRaw(): JsonElement

    @GET("api/shop/bolhas/user/{userId}")
    suspend fun getUserBolhasRaw(@Path("userId") userId: String): JsonElement

    @GET("api/interactions/effects/beauty")
    suspend fun getBeautyEffects(): Map<String, Any?>

    @GET("api/interactions/feed/photos")
    suspend fun getInteractionsFeedPhotos(@Query("userId") userId: String? = null): List<Map<String, Any?>>

    // ── Gifts extra ───────────────────────────────────────────────
    @GET("api/gifts/category/{category}")
    suspend fun getGiftsByCategory(@Path("category") category: String): List<Map<String, Any?>>

    @GET("api/gifts/received/{userId}")
    suspend fun getReceivedGifts(@Path("userId") userId: String): List<Map<String, Any?>>

    @GET("api/gifts/{id}")
    suspend fun getGift(@Path("id") id: String): Map<String, Any?>

    @PUT("api/gifts/{id}")
    suspend fun updateGift(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    // ── Usuários extra ────────────────────────────────────────────
    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: String): Map<String, Any?>

    @PATCH("api/users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/visit")
    suspend fun visitUser(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/blocks/check/{blockerId}/{blockedId}")
    suspend fun checkUserBlocked(
        @Path("blockerId") blockerId: String,
        @Path("blockedId") blockedId: String,
    ): Map<String, Any?>

    @POST("api/users/{id}/online")
    suspend fun setUserOnline(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/users/{id}/offline")
    suspend fun setUserOffline(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/users/{id}/status")
    suspend fun getUserStatus(@Path("id") id: String): Map<String, Any?>

    @PUT("api/users/{id}/status")
    suspend fun setUserStatus(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    // getBatchUserStatus — web: POST /api/batch-status { user_ids: [...] }
    @POST("api/batch-status")
    suspend fun getBatchUserStatus(@Body body: Any): Map<String, Any?>

    // getAppVersion — web: GET /version.json (arquivo estático na raiz, sem /api)
    @GET("version.json")
    suspend fun getAppVersion(): Map<String, Any?>

    @POST("api/users/{id}/block")
    suspend fun blockUserById(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/users/{id}/unblock")
    suspend fun unblockUserById(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @DELETE("api/users/{id}/unblock")
    suspend fun unblockUserByIdDelete(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/report")
    suspend fun reportUser(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/users/{id}/friends")
    suspend fun getUserFriends(@Path("id") id: String): List<User>

    @GET("api/users/{id}/fans")
    suspend fun getUserFans(@Path("id") id: String): Map<String, Any?>

    @GET("api/users/{id}/level-info")
    suspend fun getUserLevelInfo(@Path("id") id: String): Map<String, Any?>

    @GET("api/users/{id}/liked-photos")
    suspend fun getLikedPhotos(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/toggle-follow")
    suspend fun toggleFollowById(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/users/{id}/avatar-protection")
    suspend fun getAvatarProtection(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/avatar-protection")
    suspend fun setAvatarProtection(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/users/{id}/location-permission")
    suspend fun setLocationPermission(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/users/{id}/location-permission")
    suspend fun getLocationPermission(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/privacy/activity")
    suspend fun setActivityPrivacy(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/users/{id}/privacy/location")
    suspend fun setLocationPrivacy(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/users/add-diamonds")
    suspend fun addDiamonds(@Body body: Any): Map<String, Any?>

    @GET("api/users/me/photos")
    suspend fun getMyPhotos(): Map<String, Any?>

    @GET("api/users/{id}/photos")
    suspend fun getUserPhotos(@Path("id") id: String): Map<String, Any?>

    @GET("api/users/{id}/photos/gallery")
    suspend fun getUserPhotoGallery(@Path("id") id: String): Map<String, Any?>

    @GET("api/users/{id}/photos/avatar")
    suspend fun getUserAvatarPhoto(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/photos/{photoId}/set-main")
    suspend fun setMainPhoto(@Path("id") id: String, @Path("photoId") photoId: String): Map<String, Any?>

    @PUT("api/users/{id}/photos/reorder")
    suspend fun reorderPhotos(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @DELETE("api/users/{id}/photos/{photoId}")
    suspend fun deletePhoto(@Path("id") id: String, @Path("photoId") photoId: String): Map<String, Any?>

    @POST("api/photos/{id}/like")
    suspend fun likePhoto(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/users/{id}/frames")
    suspend fun getUserFrames(@Path("id") id: String): Map<String, Any?>

    @POST("api/users/{id}/frames/buy")
    suspend fun buyFrame(@Path("id") id: String, @Body body: Any): Map<String, Any?>
    @POST("api/frames/{frameId}/purchase")
    suspend fun purchaseFrameBackend(@Path("frameId") frameId: String, @Body body: Any): Map<String, Any?>
    @POST("api/frames/{frameId}/equip")
    suspend fun equipFrameBackend(@Path("frameId") frameId: String, @Body body: Any): Map<String, Any?>
    @POST("api/frames/unequip")
    suspend fun unequipFrameBackend(@Body body: Any): Map<String, Any?>

    @POST("api/users/{id}/frames/equip")
    suspend fun equipFrame(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/users/{id}/frames/unequip")
    suspend fun unequipFrame(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/users/{id}/set-active-frame")
    suspend fun setActiveFrame(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    // Lista de conversas — MESMA rota do web (api.getConversations):
    // GET /api/users/{userId}/messages → array [{id, friend, lastMessage, timestamp, unreadCount}]
    @GET("api/users/{id}/messages")
    suspend fun getUserMessages(@Path("id") id: String): List<Conversation>

    // Apagar histórico do chat — MESMA rota do web (api.deleteChatHistory):
    // DELETE /api/users/{userId}/messages/{partnerId}?requesterId={userId}
    @DELETE("api/users/{id}/messages/{partnerId}")
    suspend fun deleteUserMessage(
        @Path("id") id: String,
        @Path("partnerId") partnerId: String,
        @Query("requesterId") requesterId: String,
    ): Map<String, Any?>

    // ── Perfil extra (campos customizados) ────────────────────────
    @GET("api/perfil/apelido") suspend fun perfilApelido(): Map<String, Any?>
    @PUT("api/perfil/apelido") suspend fun putPerfilApelido(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/apresentacao") suspend fun perfilApresentacao(): Map<String, Any?>
    @PUT("api/perfil/apresentacao") suspend fun putPerfilApresentacao(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/estado-emocional") suspend fun perfilEstadoEmocional(): Map<String, Any?>
    @PUT("api/perfil/estado-emocional") suspend fun putPerfilEstadoEmocional(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/genero") suspend fun perfilGenero(): Map<String, Any?>
    @PUT("api/perfil/genero") suspend fun putPerfilGenero(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/residencia") suspend fun perfilResidencia(): Map<String, Any?>
    @PUT("api/perfil/residencia") suspend fun putPerfilResidencia(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/aniversario") suspend fun perfilAniversario(): Map<String, Any?>
    @PUT("api/perfil/aniversario") suspend fun putPerfilAniversario(@Body body: Any): Map<String, Any?>
    @GET("api/perfil/tags") suspend fun perfilTags(): Map<String, Any?>
    @PUT("api/perfil/tags") suspend fun putPerfilTags(@Body body: Any): Map<String, Any?>

    // ── Mensagens extra ───────────────────────────────────────────
    @GET("api/messages/chats/{userId}/messages")
    suspend fun getChatMessages(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/chats/send")
    suspend fun sendChatMessage(@Body body: Any): Map<String, Any?>

    @PUT("api/messages/read")
    suspend fun markAllMessagesRead(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @DELETE("api/messages/{id}")
    suspend fun deleteMessage(
        @Path("id") id: String,
        @Query("userId") userId: String,
    ): Map<String, Any?>

    @GET("api/can-send-message/{senderId}/{receiverId}")
    suspend fun canSendMessage(@Path("senderId") senderId: String, @Path("receiverId") receiverId: String): Map<String, Any?>

    // ── Level extra ───────────────────────────────────────────────
    @GET("api/level/calculate/{userId}")
    suspend fun calculateLevel(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/level/{userId}/add-exp")
    suspend fun addExp(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/level/{userId}/multi-add")
    suspend fun multiAddLevel(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    // ── Wallet extra ──────────────────────────────────────────────
    @POST("api/wallet/earnings/calculate")
    suspend fun calculateEarningsPost(@Body body: Any): Map<String, Any?>

    @POST("api/wallet/withdraw/{userId}")
    suspend fun walletWithdraw(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/wallet/gifts/sync-all")
    suspend fun syncAllGifts(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/wallet/gifts/sync/{userId}")
    suspend fun syncUserGifts(@Path("userId") userId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/wallet/gifts/validate/{userId}")
    suspend fun validateUserGifts(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/pandablue/balance")
    suspend fun pandaBalance(): Map<String, Any?>

    @GET("api/pandablue/status")
    suspend fun pandaStatus(): Map<String, Any?>

    @GET("api/pandablue/quote")
    suspend fun pandaQuote(@Query("amount") amount: Double? = null): Map<String, Any?>

    @GET("api/pandablue/banks")
    suspend fun pandaBanks(@Query("country") country: String): Map<String, Any?>

    @POST("api/pandablue/method")
    suspend fun pandaSetMethod(@Body body: Any): Map<String, Any?>

    @POST("api/pandablue/payment-intent")
    suspend fun pandaPaymentIntent(@Body body: Any): Map<String, Any?>

    @POST("api/pandablue/checkout/session")
    suspend fun pandaCheckoutSession(@Body body: Any): Map<String, Any?>

    @GET("api/pandablue/checkout/status/{id}")
    suspend fun pandaCheckoutStatus(@Path("id") id: String): Map<String, Any?>

    @GET("api/pandablue/withdraw/{id}")
    suspend fun pandaWithdrawStatus(@Path("id") id: String): Map<String, Any?>

    @GET("api/withdrawals/status/{id}")
    suspend fun withdrawalStatus(@Path("id") id: String): Map<String, Any?>

    @POST("api/purchase/confirm")
    suspend fun confirmPurchase(@Body body: Any): Map<String, Any?>

    @GET("api/checkout/order")
    suspend fun getCheckoutOrder(@Query("id") id: String? = null): Map<String, Any?>

    @POST("api/checkout/order")
    suspend fun createCheckoutOrder(@Body body: Any): Map<String, Any?>

    @GET("api/payments/pix/status/{id}")
    suspend fun pixStatus(@Path("id") id: String): Map<String, Any?>

    // ── VIP extra ─────────────────────────────────────────────────
    @GET("api/vip/plans/{id}")
    suspend fun getVipPlan(@Path("id") id: String): Map<String, Any?>

    // ── Voice rooms extra ─────────────────────────────────────────
    @POST("api/voice-rooms")
    suspend fun createVoiceRoom(@Body body: Any): Map<String, Any?>

    @POST("api/voice-rooms/{id}/end")
    suspend fun endVoiceRoom(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/voice-rooms/{id}/heartbeat")
    suspend fun voiceRoomHeartbeat(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/voice-rooms/{id}/invite-cohost")
    suspend fun voiceInviteCohost(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/voice-rooms/{id}/invite-cohost/respond")
    suspend fun voiceCohostRespond(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/voice-rooms/{id}/leave")
    suspend fun leaveVoiceRoom(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/voice-rooms/{id}/mute")
    suspend fun voiceRoomMute(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/voice-rooms/{id}/pay-entry")
    suspend fun voiceRoomPayEntry(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @POST("api/voice-rooms/{id}/slot")
    suspend fun voiceRoomSlot(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @DELETE("api/voice-rooms/{id}/slot")
    suspend fun voiceRoomSlotDelete(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/voice-rooms/{id}/speaking")
    suspend fun voiceRoomSpeaking(@Path("id") id: String, @Body body: Any): Map<String, Any?>

    @GET("api/voice-rooms/{id}/ranking")
    suspend fun voiceRoomRanking(@Path("id") id: String): Map<String, Any?>

    @GET("api/voice-rooms/{id}/access-check")
    suspend fun voiceRoomAccessCheck(@Path("id") id: String, @Query("userId") userId: String? = null): Map<String, Any?>

    // ── Notificações / lembretes / tradução ───────────────────────
    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Map<String, Any?>

    @POST("api/notifications/settings/{userId}")
    suspend fun updateNotificationSettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @GET("api/notifications/settings/{userId}")
    suspend fun getNotificationSettings(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/reminders")
    suspend fun getReminders(): List<Streamer>

    @GET("api/translation-settings/{userId}")
    suspend fun getTranslationSettings(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/translation-settings/{userId}")
    suspend fun updateTranslationSettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>
    @PUT("api/translation-settings/{userId}")
    suspend fun putTranslationSettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    // ── Idade / verificação ───────────────────────────────────────
    @GET("api/age-verification/challenge")
    suspend fun ageVerificationChallenge(): Map<String, Any?>

    @POST("api/age-verification/verify")
    suspend fun ageVerificationVerify(@Body body: Any): Map<String, Any?>

    @POST("api/age-verification/estimate-age")
    suspend fun ageVerificationEstimate(@Body body: Any): Map<String, Any?>

    @POST("api/age-verification/document")
    suspend fun ageVerificationDocument(@Body body: Any): Map<String, Any?>

    // ── Google account link ───────────────────────────────────────
    @GET("api/accounts/google")
    suspend fun getGoogleAccount(): Map<String, Any?>

    @GET("api/accounts/google/connected")
    suspend fun getGoogleConnected(): List<Map<String, Any?>>

    @POST("api/accounts/google/disconnect")
    suspend fun disconnectGoogle(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    // ── Uploads ───────────────────────────────────────────────────
    @POST("api/upload/chat")
    suspend fun uploadChatFile(@Body body: Any): Map<String, Any?>

    @Multipart
    @POST("api/upload/chat")
    suspend fun uploadChatImage(@Part image: okhttp3.MultipartBody.Part): Map<String, Any?>

    @POST("api/upload/avatar/{userId}")
    suspend fun uploadUserAvatar(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @Multipart
    @POST("api/upload/avatar/{userId}")
    suspend fun uploadProfileAvatar(
        @Path("userId") userId: String,
        @Part avatar: okhttp3.MultipartBody.Part,
    ): Map<String, Any?>

    // ── Rooms / video quality / zoom / misc ───────────────────────
    @GET("api/rooms")
    suspend fun getRooms(): Map<String, Any?>

    @GET("api/rooms/{id}")
    suspend fun getRoom(@Path("id") id: String): Map<String, Any?>

    @GET("api/video-quality/{userId}")
    suspend fun getVideoQuality(@Path("userId") userId: String): Map<String, Any?>

    @PUT("api/video-quality/{userId}/resolution")
    suspend fun setVideoQualityResolution(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/video-quality/{userId}/reset")
    suspend fun resetVideoQuality(@Path("userId") userId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/video-quality/{userId}/denoise")
    suspend fun setVideoQualityDenoise(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @GET("api/zoom/user/{userId}")
    suspend fun getZoom(@Path("userId") userId: String): Map<String, Any?>

    @PUT("api/zoom/user/{userId}")
    suspend fun setZoom(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/zoom/user/{userId}/reset")
    suspend fun resetZoom(@Path("userId") userId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/rtc/ice-servers")
    suspend fun getIceServers(): Map<String, Any?>

    // STUN + TURN com credencial temporária HMAC emitida pelo backend.
    @GET("api/api/ice-servers")
    suspend fun getIceServersForStream(
        @Query("userId") userId: String,
        @Query("streamId") streamId: String,
    ): Map<String, Any?>

    @POST("api/rtc/v1/play")
    suspend fun rtcPlay(@Body body: Any): Map<String, Any?>

    @POST("api/rtc/v1/publish")
    suspend fun rtcPublish(@Body body: Any): Map<String, Any?>

    @POST("api/rtc/v1/stop/{id}")
    suspend fun rtcStop(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @GET("api/location/ip")
    suspend fun getIpLocation(): Map<String, Any?>

    @POST("api/location/update")
    suspend fun updateLocation(@Body body: Any): Map<String, Any?>

    @GET("api/location/user")
    suspend fun getUserLocation(): Map<String, Any?>

    @GET("api/settings/beauty/{userId}")
    suspend fun getBeautySettings(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/settings/beauty/{userId}")
    suspend fun updateBeautySettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @GET("api/settings/private-stream/{userId}")
    suspend fun getPrivateStreamSettings(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/settings/private-stream/{userId}")
    suspend fun updatePrivateStreamSettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/settings/gift-notifications/{userId}")
    suspend fun updateGiftNotifications(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @GET("api/settings/gift-notifications/{userId}")
    suspend fun getGiftNotificationSettings(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/settings/push/{userId}")
    suspend fun getPushSettings(@Path("userId") userId: String): Map<String, Any?>

    @POST("api/settings/push/{userId}")
    suspend fun updatePushSettings(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    @POST("api/settings/pip/toggle/{userId}")
    suspend fun togglePip(@Path("userId") userId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    @POST("api/chat-permission/update/{streamId}")
    suspend fun updateChatPermission(@Path("streamId") streamId: String, @Body body: Any): Map<String, Any?>

    @GET("api/chat-permission/status/{streamId}")
    suspend fun getChatPermissionStatus(@Path("streamId") streamId: String): Map<String, Any?>

    @POST("api/protection/ban")
    suspend fun protectionBan(@Body body: Any): Map<String, Any?>

    @POST("api/protection/unban")
    suspend fun protectionUnban(@Body body: Any): Map<String, Any?>

    @POST("api/protection/violation")
    suspend fun protectionViolation(@Body body: Any): Map<String, Any?>

    @GET("api/protection/violations")
    suspend fun getViolations(): Map<String, Any?>

    @GET("api/protection/bans/{userId}")
    suspend fun getProtectionBans(@Path("userId") userId: String): Map<String, Any?>

    // Web: checkStreamBan → GET /api/protection/ban/check?hostId=&userId=
    @GET("api/protection/ban/check")
    suspend fun checkProtectionBan(
        @Query("hostId") hostId: String? = null,
        @Query("userId") userId: String? = null,
    ): Map<String, Any?>

    @GET("api/protection/kick/check")
    suspend fun checkProtectionKick(@Query("userId") userId: String? = null, @Query("streamId") streamId: String? = null): Map<String, Any?>

    @GET("api/shop/mochilas/user/{userId}") suspend fun shopBackpacksUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/quadros/user/{userId}") suspend fun shopFramesUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/carros/user/{userId}") suspend fun shopCarsUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/bolhas/user/{userId}") suspend fun shopBubblesUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/aneis/user/{userId}") suspend fun shopRingsUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/avatars/user/{userId}") suspend fun shopAvatarsUser(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/shop/avatars/current/{userId}") suspend fun shopAvatarCurrent(@Path("userId") userId: String): Map<String, Any?>
    @POST("api/shop/bolhas/{id}/gift") suspend fun giftBubble(@Path("id") id: String, @Body body: Any): Map<String, Any?>
    @POST("api/shop/mochilas/{id}/purchase") suspend fun purchaseBackpack(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @POST("api/shop/quadros/{id}/purchase") suspend fun purchaseQuadro(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @POST("api/shop/carros/{id}/purchase") suspend fun purchaseCarro(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @POST("api/shop/aneis/{id}/purchase") suspend fun purchaseAneis(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @POST("api/shop/avatars/{id}/purchase") suspend fun purchaseAvatar(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    // ── Beauty store ──────────────────────────────────────────────
    @GET("api/beauty-store/{userId}") suspend fun beautyStoreGet(@Path("userId") userId: String): Map<String, Any?>
    @GET("api/beauty-store/{userId}/all") suspend fun beautyStoreAll(@Path("userId") userId: String): Map<String, Any?>
    @POST("api/beauty-store/{userId}/reset") suspend fun beautyStoreReset(@Path("userId") userId: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @PUT("api/beauty-store/{userId}/te-panel") suspend fun beautyStoreTePanel(@Path("userId") userId: String, @Body body: Any): Map<String, Any?>

    // ── Estorno / proteções ───────────────────────────────────────
    @GET("api/estorno/reasons") suspend fun estornoReasons(): Map<String, Any?>
    @POST("api/estorno/request") suspend fun estornoRequest(@Body body: Any): Map<String, Any?>
    @POST("api/estorno/review") suspend fun estornoReview(@Body body: Any): Map<String, Any?>
    @GET("api/estorno/status/{id}") suspend fun estornoStatus(@Path("id") id: String): Map<String, Any?>

    @GET("api/fraud/chargeback/withdrawable/{userId}") suspend fun chargebackWithdrawable(@Path("userId") userId: String): Map<String, Any?>

    @GET("api/transaction-protection/check-block-status/{userId}/{targetId}") suspend fun checkBlockStatus(@Path("userId") userId: String, @Path("targetId") targetId: String): Map<String, Any?>
    @POST("api/transaction-protection/register-block-attempt") suspend fun registerBlockAttempt(@Body body: Any): Map<String, Any?>
    @GET("api/blocks/check/{userId}/{targetId}") suspend fun checkBlocked(@Path("userId") userId: String, @Path("targetId") targetId: String): Map<String, Any?>

    // ── Admin / debug / histórico ─────────────────────────────────
    @GET("api/admin/history") suspend fun adminHistory(): Map<String, Any?>
    @POST("api/admin/withdraw") suspend fun adminWithdraw(@Body body: Any): Map<String, Any?>
    @POST("api/admin/withdrawal-method") suspend fun adminWithdrawalMethod(@Body body: Any): Map<String, Any?>
    @POST("api/history/streams") suspend fun postHistoryStream(@Body body: Any): Map<String, Any?>
    @GET("api/batch-status") suspend fun batchStatus(): Map<String, Any?>
    @POST("api/debug/reconcile") suspend fun debugReconcile(@Body body: Any = emptyMap<String, Any>()): Map<String, Any?>

    // ── Effects purchase / cards ──────────────────────────────────
    @POST("api/effects/purchase/{id}") suspend fun purchaseEffect(@Path("id") id: String, @Body body: Any = emptyMap<String, Any>()): Map<String, Any?>
    @GET("api/cards/{id}") suspend fun getCard(@Path("id") id: String): Map<String, Any?>
    @DELETE("api/cards/{id}") suspend fun deleteCard(@Path("id") id: String): Map<String, Any?>

    // ── Beauty panel ──────────────────────────────────────────────
    @GET("api/tabs") suspend fun beautyTabs(): List<Map<String, Any?>>
    @GET("api/skin-presets") suspend fun beautySkinPresets(): List<Map<String, Any?>>
    @GET("api/beleza-tools") suspend fun beautyBelezaTools(): List<Map<String, Any?>>
    @GET("api/corpo-tools") suspend fun beautyCorpoTools(): List<Map<String, Any?>>
    @GET("api/filters") suspend fun beautyFilters(): List<Map<String, Any?>>
    @GET("api/modelos") suspend fun beautyModelos(): List<Map<String, Any?>>
    @GET("api/makeup/subcategories") suspend fun beautyMakeupSubs(): List<Map<String, Any?>>
    @GET("api/makeup/options/{sub}") suspend fun beautyMakeupOptions(@Path("sub") sub: String): List<Map<String, Any?>>
    @GET("api/efeitos") suspend fun beautyEfeitos(): List<Map<String, Any?>>
    @GET("api/state") suspend fun beautyGetState(): Map<String, Any?>
    @POST("api/state") suspend fun beautySaveState(@Body body: Any): Map<String, Any?>
    @POST("api/compute") suspend fun beautyCompute(@Body body: Any): Map<String, Any?>
    @POST("api/revert") suspend fun beautyRevert(@Body body: Any): Map<String, Any?>
    @GET("api/default-state") suspend fun beautyDefaultState(): Map<String, Any?>
}

// ── Token store (encrypted storage, equivalent to localStorage) ──
// Token and expiry are kept in a file that AndroidKeyStore protects.
// A plain SharedPreferences value would be readable with root or a backup.
object TokenStore {
    private const val PREFS = "livego_session"
    private const val KEY_TOKEN = "livego_auth_token"
    private const val KEY_EXPIRY = "livego_token_expiry"
    private const val KEY_USER = "livego_cached_user"

    private lateinit var prefs: SharedPreferences

    /** Milliseconds since epoch when the access token stops working. 0 = unknown. */
    var tokenExpiresAt: Long = 0L
        private set

    /**
     * Opens the encrypted session file. If the key is missing (new device, key
     * rotated, data restored without the key) the old file cannot be read, so
     * the session is dropped instead of crashing the app on startup.
     */
    fun init(context: Context) {
        prefs = try {
            securePrefs(context)
        } catch (_: Exception) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
            throw IllegalStateException("Session file cannot be decrypted. Please log in again.")
        }
        tokenExpiresAt = prefs.getLong(KEY_EXPIRY, 0L)
    }

    /** Reads the session from an encrypted file. */
    private fun securePrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    /** Stores the token and the moment it expires (ms since epoch). */
    fun saveSession(token: String, expiresAt: Long) {
        tokenExpiresAt = expiresAt
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_EXPIRY, expiresAt)
            .apply()
    }

    /** True when there is no token or it has expired. */
    fun isExpired(): Boolean {
        val expiresAt = tokenExpiresAt.takeIf { it > 0L } ?: return false
        return System.currentTimeMillis() >= expiresAt
    }

    var cachedUserJson: String?
        get() = prefs.getString(KEY_USER, null)
        set(value) = prefs.edit().putString(KEY_USER, value).apply()

    fun clear() {
        tokenExpiresAt = 0L
        prefs.edit().clear().apply()
    }
}

// ── Auth state ──────────────────────────────────────────────────────
object AuthStore {
    private val gson = Gson()
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user
    val currentUser: User? get() = _user.value

    val isLoggedIn: Boolean get() = _user.value?.id?.isNotEmpty() == true

    /**
     * Signed-in user without an expiry for older builds. The token is kept but
     * every request will return 401 and the session ends, so it cannot be used
     * indefinitely.
     */
    fun restore(context: Context) {
        TokenStore.init(context)
        // Sem token válido não restaura usuário em cache: evita chamadas 401
        // com sessão órfã de versões antigas (força novo login).
        if (TokenStore.token.isNullOrBlank() || TokenStore.isExpired()) {
            TokenStore.clear()
            _user.value = null
            return
        }
        TokenStore.cachedUserJson?.let {
            try {
                val u = gson.fromJson(it, User::class.java)
                if (u?.id?.isNotEmpty() == true) _user.value = u
            } catch (_: Exception) {}
        }
    }

    fun login(user: User, token: String, expiresAt: Long = 0L) {
        _user.value = user
        TokenStore.saveSession(token, expiresAt)
        TokenStore.cachedUserJson = gson.toJson(user)
    }

    fun logout() {
        _user.value = null
        TokenStore.clear()
    }

    fun updateUser(u: User) {
        _user.value = u
        TokenStore.cachedUserJson = gson.toJson(u)
    }
}

// ── HTTP client com Bearer token ────────────────────────────────────
object ApiClient {
    private val authInterceptor = Interceptor { chain ->
        val req = chain.request().newBuilder().apply {
            TokenStore.token?.let { header("Authorization", "Bearer $it") }
        }.build()
        val resp = chain.proceed(req)
        // Sessão inválida/expirada: limpa o estado para forçar novo login.
        if (resp.code == 401) {
            AuthStore.logout()
        }
        resp
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(
            // Log request bodies and headers only for debug builds.
            // Release logs would leak the Authorization header and user data.
            if (BuildConfig.DEBUG) HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            } else HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    /** OkHttpClient compartilhado — para chamadas fora do Retrofit (convert, uploads). */
    val httpClient: okhttp3.OkHttpClient = client

    val api: LiveGoApi = Retrofit.Builder()
        .baseUrl(Env.API_BASE_URL + "/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(LiveGoApi::class.java)
}
