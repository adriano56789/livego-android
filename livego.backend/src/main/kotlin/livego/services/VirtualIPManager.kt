package livego.services

import io.github.oshai.kotlinlogging.KotlinLogging
import java.security.SecureRandom
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

private val logger = KotlinLogging.logger {}

data class VirtualUser(
    val userId: String,
    var virtualIP: String,
    var realIP: String,
    val socketIds: MutableSet<String> = mutableSetOf(),
    val joinedAt: Date = Date(),
    var lastSeen: Date = Date(),
    var currentRoom: String? = null,
)

data class VirtualRoom(
    val roomId: String,
    val streamId: String,
    val hostId: String,
    var roomCode: String,
    val participants: MutableMap<String, VirtualUser> = mutableMapOf(), // virtualIP -> user
    val createdAt: Date = Date(),
    var isActive: Boolean = true,
)

class VirtualIPManager {
    private val virtualUsers = ConcurrentHashMap<String, VirtualUser>() // userId -> user
    private val virtualRooms = ConcurrentHashMap<String, VirtualRoom>() // roomId -> room
    private val ipToUser = ConcurrentHashMap<String, String>() // virtualIP -> userId

    private fun generateId(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }.substring(0, 8)
    }

    fun generateVirtualIP(): String {
        val subnet = 100
        val host = (Math.random() * 254).toInt() + 1
        return "192.168.$subnet.$host"
    }

    fun generateRoomCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val sb = StringBuilder()
        for (i in 0 until 6) {
            if (i == 3) sb.append('-')
            sb.append(chars[(Math.random() * chars.length).toInt()])
        }
        return sb.toString()
    }

    fun registerUser(userId: String, realIP: String, socketId: String): VirtualUser {
        var virtualUser = virtualUsers[userId]
        if (virtualUser == null) {
            var virtualIP = generateVirtualIP()
            while (ipToUser.containsKey(virtualIP)) {
                virtualIP = generateVirtualIP()
            }
            virtualUser = VirtualUser(
                userId = userId,
                virtualIP = virtualIP,
                realIP = realIP,
                socketIds = mutableSetOf(socketId),
            )
            virtualUsers[userId] = virtualUser
            ipToUser[virtualIP] = userId
        } else {
            virtualUser.socketIds.add(socketId)
            virtualUser.lastSeen = Date()
            virtualUser.realIP = realIP
        }
        return virtualUser
    }

    fun removeSocket(userId: String, socketId: String): Boolean {
        val user = virtualUsers[userId] ?: return false
        user.socketIds.remove(socketId)
        user.lastSeen = Date()
        if (user.socketIds.isEmpty()) {
            removeUser(userId)
            return true
        }
        return false
    }

    fun removeUser(userId: String) {
        val user = virtualUsers[userId] ?: return
        user.currentRoom?.let { leaveRoom(userId, it) }
        ipToUser.remove(user.virtualIP)
        virtualUsers.remove(userId)
    }

    fun createRoom(streamId: String, hostId: String): VirtualRoom {
        var roomId = generateId()
        var roomCode = generateRoomCode()
        var existing = virtualRooms.values.find { it.roomCode == roomCode }
        var finalCode = roomCode
        while (existing != null) {
            val newCode = generateRoomCode()
            existing = virtualRooms.values.find { it.roomCode == newCode }
            if (existing == null) {
                finalCode = newCode
                break
            }
        }
        val room = VirtualRoom(
            roomId = roomId,
            streamId = streamId,
            hostId = hostId,
            roomCode = finalCode,
        )
        virtualRooms[roomId] = room
        return room
    }

    fun joinRoom(userId: String, roomId: String): Boolean {
        val user = virtualUsers[userId] ?: return false
        val room = virtualRooms[roomId] ?: return false
        if (!room.isActive) return false
        if (user.currentRoom != null && user.currentRoom != roomId) {
            leaveRoom(userId, user.currentRoom!!)
        }
        user.currentRoom = roomId
        room.participants[user.virtualIP] = user
        return true
    }

    fun leaveRoom(userId: String, roomId: String): Boolean {
        val user = virtualUsers[userId] ?: return false
        val room = virtualRooms[roomId] ?: return false
        room.participants.remove(user.virtualIP)
        user.currentRoom = null
        if (room.participants.isEmpty()) {
            room.isActive = false
        }
        return true
    }

    fun endRoom(roomId: String) {
        val room = virtualRooms[roomId] ?: return
        room.participants.values.forEach { it.currentRoom = null }
        room.isActive = false
        virtualRooms.remove(roomId)
    }

    fun getUser(userId: String): VirtualUser? = virtualUsers[userId]

    fun getUserByVirtualIP(virtualIP: String): VirtualUser? {
        val userId = ipToUser[virtualIP] ?: return null
        return virtualUsers[userId]
    }

    fun getRoom(roomId: String): VirtualRoom? = virtualRooms[roomId]

    fun getRoomByCode(roomCode: String): VirtualRoom? =
        virtualRooms.values.find { it.roomCode == roomCode && it.isActive }

    fun getRoomByStreamId(streamId: String): VirtualRoom? =
        virtualRooms.values.find { it.streamId == streamId && it.isActive }

    fun getRoomParticipants(roomId: String): List<Map<String, Any?>> {
        val room = virtualRooms[roomId] ?: return emptyList()
        return room.participants.values.map { mapOf("userId" to it.userId, "virtualIP" to it.virtualIP, "joinedAt" to it.joinedAt) }
    }

    fun isUserInRoom(userId: String, roomId: String): Boolean {
        val user = virtualUsers[userId] ?: return false
        return user.currentRoom == roomId
    }

    fun getStats(): Map<String, Any> {
        val totalConnections = virtualUsers.values.sumOf { it.socketIds.size }
        return mapOf(
            "totalUsers" to virtualUsers.size,
            "activeRooms" to virtualRooms.values.count { it.isActive },
            "totalConnections" to totalConnections,
        )
    }

    fun cleanupInactiveUsers() {
        val thirtyMinAgo = Date(System.currentTimeMillis() - 30 * 60 * 1000)
        virtualUsers.forEach { (userId, user) ->
            if (user.lastSeen.before(thirtyMinAgo) && user.socketIds.isEmpty()) {
                removeUser(userId)
            }
        }
    }
}

val virtualIPManager = VirtualIPManager()
