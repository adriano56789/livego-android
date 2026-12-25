package com.livego.app.services

import android.content.Context
import android.util.Log
import com.livego.app.core.Env
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.room.Room
import io.livekit.android.room.track.RemoteAudioTrack
import io.livekit.android.room.track.RemoteVideoTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * LiveKitLiveService — publica e assiste transmissões ao vivo no LiveKit.
 *
 * O backend devolve o token JWT e a URL de sinalização (wss://sfu.livego.lat).
 * Quem publica e quem assiste entram na mesma sala.
 *
 * A captura de câmera/microfone é feita pelo próprio SDK do LiveKit. Não
 * depende do coturn: o LiveKit fornece o TURN internamente.
 */
class LiveKitLiveService internal constructor() {

    companion object {
        /** Instância padrão para salas de transmissão/só-assistir/voz. */
        val INSTANCE = LiveKitLiveService()

        /** Atalho para quem quer a instância padrão. */
        val shared: LiveKitLiveService get() = INSTANCE
    }


    private val TAG = "LiveKitLive"

    private var room: Room? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var listenerJob: Job? = null

    /** Estado publicado para a UI: a sala está conectada? */
    var isConnected: Boolean = false
        private set

    /** Chame quando a sala conectar. */
    var onConnected: (() -> Unit)? = null

    /** Chame quando a sala desconectar. */
    var onDisconnected: (() -> Unit)? = null

    /** Falha de conexão/entrada — a UI mostra o motivo em vez de tela preta. */
    var onError: ((String) -> Unit)? = null

    /** Chame quando um vídeo remoto é recebido (para o player). */
    var onRemoteVideo: ((RemoteVideoTrack) -> Unit)? = null

    /** Chame com o vídeo local ao publicar (preview do host). */
    var onLocalVideo: ((io.livekit.android.room.track.LocalVideoTrack) -> Unit)? = null

    /** Chame quando um áudio remoto é recebido (salas de voz). */
    var onRemoteAudio: ((RemoteAudioTrack) -> Unit)? = null

    /**
     * Inicializa o SDK (chame uma vez no app, por exemplo no Application).
     * @param context Context do app.
     */
    fun init(context: Context) {
        LiveKit.init(context)
    }

    /**
     * Entra numa sala como host (publica câmera e microfone).
     *
     * @param url URL de sinalização devolvida pelo backend.
     * @param token Token JWT da sala (canPublish = true).
     * @param roomId Nome da sala no LiveKit.
     */
    suspend fun publishAsHost(
        context: Context,
        url: String,
        token: String,
        roomId: String,
    ): Room {
        val newRoom = LiveKit.create(context, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        // Publica câmera e microfone pela API direta do SDK (v2).
        val lp = newRoom.localParticipant
        // camera/mic primeiro; o preview local usa a mesma trilha padrão.
        val cameraEnabled = runCatching { lp.setCameraEnabled(true) }.getOrDefault(false)
        val micEnabled = runCatching { lp.setMicrophoneEnabled(true) }.getOrDefault(false)
        val video = lp.getOrCreateDefaultVideoTrack()
        val audio = lp.getOrCreateDefaultAudioTrack()

        room = newRoom
        if (cameraEnabled) runCatching { onLocalVideo?.invoke(video) }
        Log.d(TAG, "publishAsHost camera=$cameraEnabled mic=$micEnabled")
        return newRoom
    }

    /**
     * Entra numa sala como espectador (só assiste).
     *
     * @param url URL de sinalização devolvida pelo backend.
     * @param token Token JWT da sala (canPublish = false).
     * @param roomId Nome da sala no LiveKit.
     */
    suspend fun subscribeAsViewer(
        context: Context,
        url: String,
        token: String,
        roomId: String,
    ): Room {
        val newRoom = LiveKit.create(context, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        room = newRoom
        return newRoom
    }

    /**
     * Entra numa sala de voz como participante (publica microfone se for palco).
     * Usa o token do endpoint /api/livekit/token (type=voice).
     */
    suspend fun joinVoice(
        context: Context,
        url: String,
        token: String,
        roomId: String,
        publish: Boolean,
    ): Room {
        val newRoom = LiveKit.create(context, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        if (publish) {
            // API direta: publica só o microfone quando está no palco.
            runCatching { newRoom.localParticipant.setMicrophoneEnabled(true) }
        }

        room = newRoom
        return newRoom
    }

    /** Escuta os eventos da sala (conexão, vídeos e áudios remotos). */
    private fun attachEvents(newRoom: Room) {
        listenerJob?.cancel()
        listenerJob = scope.launch {
            newRoom.events.collect { event ->
                when (event) {
                    is RoomEvent.Connected -> {
                        isConnected = true
                        Log.d(TAG, "conectado sala=${newRoom.name}")
                        onConnected?.invoke()
                    }
                    is RoomEvent.Disconnected -> {
                        isConnected = false
                        Log.d(TAG, "desconectado sala=${newRoom.name}")
                        onDisconnected?.invoke()
                    }
                    is RoomEvent.TrackSubscribed -> {
                        when (val track = event.track) {
                            is RemoteVideoTrack -> onRemoteVideo?.invoke(track)
                            is RemoteAudioTrack -> onRemoteAudio?.invoke(track)
                            else -> Unit
                        }
                    }
                    is RoomEvent.TrackUnsubscribed -> Unit
                    is RoomEvent.FailedToConnect -> {
                        isConnected = false
                        val msg = event.error.message?.takeIf { it.isNotBlank() }
                            ?: "Falha ao conectar ao LiveKit"
                        Log.e(TAG, "connect_failed: $msg")
                        onError?.invoke(msg)
                    }
                    else -> Unit
                }
            }
        }
    }

    /** Sai da sala e libera a conexão. */
    fun leave() {
        listenerJob?.cancel()
        listenerJob = null
        runCatching { room?.disconnect() }
        room = null
        isConnected = false
    }

    /** URL de sinalização configurada no backend. */
    fun signalingUrl(): String = Env.LIVEKIT_URL
}