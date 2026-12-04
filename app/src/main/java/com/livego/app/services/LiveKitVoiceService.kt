package com.livego.app.services

// Réplica de services/LiveKitVoiceService.ts — SFU alternativo (LiveKit).
// No Android o SFU usado é o SRS via VoiceSfuService (WHIP/WHEP) — este
// serviço fica como adaptador com a MESMA interface pública caso o backend
// um dia migre a sala de voz pro LiveKit (flag VITE_LIVEKIT_VOICE do web).

class LiveKitVoiceService {
    // Mesma interface do VoiceSfuCallbacks do web
    interface Callbacks {
        fun onSpeakingChange(speaking: Boolean) {}
        fun onRemoteAudio(peerId: String, tracks: List<org.webrtc.MediaStreamTrack>) {}
        fun onRemoteAudioRemoved(peerId: String) {}
    }

    private var callbacks: Callbacks = object : Callbacks {}
    private var roomId = ""
    private var userId = ""
    private var isMuted = false

    fun setCallbacks(cb: Callbacks) { callbacks = cb }
    val isMutedNow get() = isMuted
    val hasLocalStream get() = false

    /** start — no Android delega pro VoiceSfuService (SRS SFU). */
    suspend fun start(roomId: String, userId: String, publish: Boolean) {
        this.roomId = roomId
        this.userId = userId
        // LiveKit no Android seria via livekit-android SDK — por ora o app
        // usa VoiceSfuService (SRS). Esta classe é o ponto de troca.
        throw UnsupportedOperationException(
            "Use VoiceSfuService — LiveKit voice não implementado no Android ainda"
        )
    }

    fun stop() { isMuted = false }
}
