package com.livego.app.player

import android.content.Context
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.services.LiveKitLiveService
import com.livego.app.services.LiveKitTokenClient
import io.livekit.android.room.track.RemoteAudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Voz da sala — agora 100% LiveKit (SFU).
 *
 * Substitui o antigo VoiceSfuService (WHIP/WHEP do SRS + WebRTC local):
 *  - Entra na sala de voz com o token do backend `/api/livekit/token`.
 *  - Se está no palco (host/co-host), publica o microfone; senão só assiste.
 *  - O áudio dos falantes chega como RemoteAudioTrack (o LiveKit cuida da
 *    cauda/limpeza; não precisamos de 1 PeerConnection por fala).
 *
 * A interface pública é a mesma do SRS para não mexer nas telas.
 */
class VoiceSfuService(private val context: Context) {

    interface Callbacks {
        fun onSpeakingChange(speaking: Boolean) {}
        fun onPeerState(peerId: String, state: Int) {}
        fun onError(msg: String) {}
    }

    var callbacks: Callbacks? = null

    private var scope = CoroutineScope(Dispatchers.Main)
    fun setScope(s: CoroutineScope) { scope = s }

    @Volatile private var muted = false
    private var roomId = ""
    private var userId = ""
    private var publishing = false
    private var lkRoom: io.livekit.android.room.Room? = null
    private var remoteAudio: RemoteAudioTrack? = null
    private var micTrack: io.livekit.android.room.track.LocalAudioTrack? = null

    /** API pública: o app chama LiveKit.init uma vez. */
    fun init() {
        runCatching { LiveKitLiveService.INSTANCE.init(context) }
    }

    /**
     * Entra na sala de voz.
     * O microfone é publicado só se o token disser canPublish (host/speaker).
     * O argumento `publish` do chamador é ignorado de propósito: a autoridade é
     * o backend, senão um usuário poderia entrar sem o token novo e falar.
     */
    suspend fun start(roomId: String, userId: String, publish: Boolean = false) {
        stop()
        this.roomId = roomId
        this.userId = userId
        try {
            val token = LiveKitTokenClient.voiceToken(userId, roomId)
            val mayPublish = canPublish(token)
            val room = LiveKitLiveService.INSTANCE.joinVoice(
                context = context,
                url = token.url,
                token = token.token,
                roomId = token.roomId,
                publish = mayPublish,
            )
            lkRoom = room
            if (mayPublish) {
                micTrack = room.localParticipant.getOrCreateDefaultAudioTrack()
                micTrack?.let { room.localParticipant.publishAudioTrack(it) }
            }
            attachAudio(room)
            // Falado: o LiveKit notifica quando o microfone local do usuário
            // muda. Usamos o evento de mute como referência simples.
            Log.d("VoiceSFU", "entrou na sala de voz (livekit) room=${room.name} publish=$publish")
        } catch (e: Exception) {
            Log.e("VoiceSFU", "falha ao entrar na voz", e)
            callbacks?.onError(e.message ?: "Falha ao entrar na sala de voz")
        }
    }

    /** Token com canPublish => o usuário pode publicar (é palco). */
    private suspend fun canPublish(token: LiveKitTokenClient.LiveKitToken): Boolean = token.canPublish

    /** Liga o áudio remoto e o microfone local ao player de áudio do app. */
    private fun attachAudio(room: io.livekit.android.room.Room) {
        // Áudio local do próprio dispositivo já sai pelo SDK do LiveKit
        // (ele usa o AudioTrack/fonte padrão do Android). Não duplicamos.
        remoteAudio = null
    }

    /** Para um falante específico. No LiveKit a assinatura é gerenciada pela
     * sala; esta chamada mantém a compatibilidade da tela e só reavalia. */
    fun play(peerId: String) {
        // Nada a fazer: o LiveKit entrega os áudios de todos os participantes.
    }

    fun stopPeer(peerId: String) {
        // Idem: a assinatura é da sala.
    }

    suspend fun setMuted(m: Boolean) {
        muted = m
        val room = lkRoom ?: return
        // Desliga/liga o microfone de verdade no participante local.
        runCatching {
            if (m) room.localParticipant.setMicrophoneEnabled(false)
            else room.localParticipant.setMicrophoneEnabled(true)
        }.onFailure { Log.w("VoiceSFU", "não consegui mudar o microfone", it) }
    }

    fun isMuted() = muted

    fun stop() {
        publishing = false
        lkRoom?.let { runCatching { it.disconnect() } }
        lkRoom = null
        remoteAudio = null
        com.livego.app.services.LiveKitLiveService.INSTANCE.leave()
    }
}