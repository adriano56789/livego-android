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
import io.livekit.android.room.track.LocalAudioTrack
import io.livekit.android.room.track.LocalVideoTrack
import io.livekit.android.room.track.RemoteVideoTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first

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
     * @param context Context do app.
     * @param url URL de sinalização devolvida pelo backend.
     * @param token Token JWT da sala (canPublish = true).
     * @param roomId Nome da sala no LiveKit.
     * @param enableCamera Publica a câmera (false = só microfone).
     * @param enableMicrophone Publica o microfone.
     * @return a sala conectada.
     * @throws IllegalStateException se a sala não conectar ou a câmera não abrir.
     */
    suspend fun publishAsHost(
        context: Context,
        url: String,
        token: String,
        roomId: String,
        enableCamera: Boolean = true,
        enableMicrophone: Boolean = true,
    ): Room {
        init(context)
        val newRoom = LiveKit.create(context.applicationContext, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        // A captura do SDK começa junto com a conexão. Ligar a câmera só depois
        // do Connected evita que a captura seja descartada num re-start interno.
        val connected = awaitConnected(newRoom)
        if (!connected) {
            leave()
            throw IllegalStateException("Não foi possível conectar ao LiveKit (sala=$roomId).")
        }

        val lp = newRoom.localParticipant
        var cameraTrack: LocalVideoTrack? = null
        var cameraEnabled = false
        var micEnabled = false

        if (enableCamera) {
            try {
                val cameraOn = lp.setCameraEnabled(true)
                if (!cameraOn) {
                    Log.e(TAG, "setCameraEnabled(true) falhou (permissão de câmera?)")
                }
                // A track local criada pelo SDK é a mesma publicação usada na sala.
                cameraTrack = lp.videoTrackPublications
                    .firstOrNull()?.second as? LocalVideoTrack
                    ?: runCatching { lp.getOrCreateDefaultVideoTrack() }.getOrNull()
                cameraEnabled = cameraOn
                Log.d(TAG, "Câmera ativada via LiveKit: ${cameraTrack?.name}")
            } catch (e: Exception) {
                Log.e(TAG, "setCameraEnabled(true) falhou (permissão de câmera?)", e)
            }
        }

        if (enableMicrophone) {
            try {
                lp.setMicrophoneEnabled(true)
                micEnabled = true
                Log.d(TAG, "Microfone ativado via LiveKit")
            } catch (e: Exception) {
                Log.e(TAG, "setMicrophoneEnabled(true) falhou (permissão de microfone?)", e)
            }
        }

        if (cameraTrack != null) {
            onLocalVideo?.invoke(cameraTrack)
        }

        room = newRoom

        Log.d(
            TAG,
            "publishAsHost room=$roomId connected=$connected camera=$cameraEnabled mic=$micEnabled " +
                "video=${cameraTrack?.name ?: "-"}",
        )
        return newRoom
    }

    /**
     * Teste simples para verificar a captura isolada da câmera via LiveKit.
     * Ativa o sensor da câmera e acende o LED indicador do dispositivo.
     */
    suspend fun testCameraCapture(context: Context): LocalVideoTrack? {
        init(context)
        val dummyRoom = LiveKit.create(context.applicationContext, RoomOptions())
        val lp = dummyRoom.localParticipant
        return try {
            val cameraOn = lp.setCameraEnabled(true)
            if (!cameraOn) {
                Log.e(TAG, "Teste de captura: setCameraEnabled(true) falhou")
                null
            } else {
                lp.videoTrackPublications
                    .firstOrNull()?.second as? LocalVideoTrack
                    ?: runCatching { lp.getOrCreateDefaultVideoTrack() }.getOrNull()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Teste de captura isolada da câmera falhou", e)
            null
        }
    }

    /**
     * Espera o evento RoomEvent.Connected (ou falha/timeout).
     */
    private suspend fun awaitConnected(newRoom: Room): Boolean {
        if (newRoom.state == Room.State.CONNECTED) return true
        return try {
            withTimeoutOrNull(10_000L) {
                newRoom.events.events.first { it is RoomEvent.Connected }
                true
            } ?: (newRoom.state == Room.State.CONNECTED)
        } catch (e: Exception) {
            newRoom.state == Room.State.CONNECTED
        }
    }
    /**
     * Testa a captura local ANTES de entrar na sala.
     *
     * Usa o mesmo caminho do publicador (getOrCreateDefaultVideoTrack +
     * setCameraEnabled(true)) e devolve a track para a UI desenhar na
     * SurfaceView. Se a câmera não abre, a live não entra com tela preta.
     */
    suspend fun previewAsHost(
        context: Context,
        enableCamera: Boolean = true,
        enableMicrophone: Boolean = true,
    ): LocalPreviewState {
        init(context)
        // Sala própria, sem rede: só para testar a captura do dispositivo.
        val newRoom = LiveKit.create(context.applicationContext, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        val lp = newRoom.localParticipant
        var cameraTrack: LocalVideoTrack? = null
        var micTrack: LocalAudioTrack? = null
        var cameraEnabled = false
        var micEnabled = false

        if (enableCamera) {
            cameraTrack = try {
                lp.getOrCreateDefaultVideoTrack()
            } catch (e: Exception) {
                Log.e(TAG, "preview: getOrCreateDefaultVideoTrack falhou (camera/sensor)", e)
                null
            }
            cameraEnabled = cameraTrack != null && runCatching { lp.setCameraEnabled(true) }
                .onFailure { Log.e(TAG, "preview: setCameraEnabled(true) falhou (permissão de câmera?)", it) }
                .getOrDefault(false)
            if (!cameraEnabled && cameraTrack != null) {
                runCatching { lp.setCameraEnabled(false) }
                cameraTrack = null
            }
        }

        if (enableMicrophone) {
            micTrack = try {
                lp.getOrCreateDefaultAudioTrack()
            } catch (e: Exception) {
                Log.e(TAG, "preview: getOrCreateDefaultAudioTrack falhou (mic)", e)
                null
            }
            micEnabled = micTrack != null && runCatching { lp.setMicrophoneEnabled(true) }
                .onFailure { Log.e(TAG, "preview: setMicrophoneEnabled(true) falhou (permissão de microfone?)", it) }
                .getOrDefault(false)
            if (!micEnabled && micTrack != null) {
                runCatching { lp.setMicrophoneEnabled(false) }
                micTrack = null
            }
        }

        previewTrack = cameraTrack
        previewAudioTrack = micTrack
        previewState = LocalPreviewState(
            videoEnabled = cameraEnabled,
            micEnabled = micEnabled,
            track = cameraTrack,
        )
        Log.d(TAG, "previewAsHost camera=$cameraEnabled mic=$micEnabled")
        return previewState
    }

    /** Estado da captura local do preview. */
    data class LocalPreviewState(
        val videoEnabled: Boolean,
        val micEnabled: Boolean,
        /** Track de vídeo local, para a UI desenhar a prévia. */
        val track: LocalVideoTrack? = null,
    )

    /** Track do preview atual (para a UI desenhar), se houver. */
    var previewTrack: LocalVideoTrack? = null
        private set

    /** Track de áudio do preview atual, se houver. */
    var previewAudioTrack: LocalAudioTrack? = null
        private set

    private var previewState: LocalPreviewState = LocalPreviewState(false, false)

    /** Estado da última prévia local (consulta sem suspend). */
    fun localPreviewState(): LocalPreviewState = previewState

    /** Libera a captura do preview (não encerra a sala publicada). */
    fun releaseLocalPreview() {
        runCatching { previewTrack?.stop() }
        runCatching { previewTrack?.dispose() }
        runCatching { previewAudioTrack?.stop() }
        runCatching { previewAudioTrack?.dispose() }
        previewTrack = null
        previewAudioTrack = null
        previewState = LocalPreviewState(false, false)
        Log.d(TAG, "releaseLocalPreview")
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
        init(context)
        val newRoom = LiveKit.create(context.applicationContext, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        room = newRoom
        return newRoom
    }

    /** Escuta os eventos da sala (conexão, vídeos e áudios remotos). */
    private fun attachEvents(newRoom: Room) {
        listenerJob?.cancel()
        listenerJob = scope.launch {
            newRoom.events.collect { event: RoomEvent ->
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
        init(context)
        val newRoom = LiveKit.create(context.applicationContext, RoomOptions(adaptiveStream = true))
        attachEvents(newRoom)

        newRoom.connect(url, token)

        if (publish) {
            // API direta: publica só o microfone quando está no palco.
            runCatching { newRoom.localParticipant.setMicrophoneEnabled(true) }
        }

        room = newRoom
        return newRoom
    }

    /** URL de sinalização configurada no backend. */
    fun signalingUrl(): String = Env.LIVEKIT_URL
}
