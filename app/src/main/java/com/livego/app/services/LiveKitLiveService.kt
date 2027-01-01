package com.livego.app.services

import com.livego.app.ui.screens.i18n.trRaw

import android.content.Context
import android.util.Log
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.room.Room
import io.livekit.android.room.track.LocalVideoTrack
import io.livekit.android.room.track.RemoteVideoTrack
import io.livekit.android.room.track.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * LiveKitLiveService — publica e assiste transmissões ao vivo no LiveKit.
 *
 * O backend devolve o token JWT e a URL de sinalização. Quem publica e quem
 * assiste entram na mesma sala.
 */
class LiveKitLiveService internal constructor() {

    companion object {
        /** Instância padrão para salas de transmissão/só-assistir/voz. */
        val INSTANCE = LiveKitLiveService()
    }

    private val TAG = "LiveKitLive"

    private var initialized = false
    private var room: Room? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var listenerJob: Job? = null

    /** Chame quando a sala desconectar. */
    var onDisconnected: (() -> Unit)? = null

    /** Falha de conexão/entrada — a UI mostra o motivo em vez de tela preta. */
    var onError: ((String) -> Unit)? = null

    /** Chame quando um vídeo remoto é recebido (para o player). */
    var onRemoteVideo: ((RemoteVideoTrack) -> Unit)? = null

    /** Chame com o vídeo local ao publicar (preview do host). */
    var onLocalVideo: ((LocalVideoTrack) -> Unit)? = null

    /** Inicializa o SDK uma única vez usando applicationContext. */
    fun init(context: Context) {
        if (!initialized) {
            runCatching { LiveKit.init(context.applicationContext) }
            initialized = true
        }
    }

    /**
     * Entra numa sala como host (publica câmera e microfone).
     */
    suspend fun publishAsHost(
        context: Context,
        url: String,
        token: String,
        roomId: String,
        enableCamera: Boolean = true,
        enableMicrophone: Boolean = true,
    ): Room {
        // Libera qualquer sala antiga ANTES de abrir a câmera de novo
        leave()

        init(context)
        val newRoom = LiveKit.create(
            context.applicationContext,
            RoomOptions(
                adaptiveStream = true,
                dynacast = true,
            ),
        )
        room = newRoom
        attachEvents(newRoom)

        try {
            newRoom.connect(url, token)
        } catch (e: Exception) {
            Log.e(TAG, "Erro em connect() sala=$roomId", e)
            leave()
            onError?.invoke(e.message ?: "Falha ao conectar ao LiveKit.")
            throw IllegalStateException("Não foi possível conectar ao LiveKit (sala=$roomId).", e)
        }

        val connected = awaitConnected(newRoom)
        if (!connected) {
            leave()
            val msg = "Não foi possível conectar ao LiveKit (sala=$roomId)."
            onError?.invoke(msg)
            throw IllegalStateException(msg)
        }

        val lp = newRoom.localParticipant
        var cameraTrack: LocalVideoTrack? = null
        var cameraEnabled = false
        var micEnabled = false

        if (enableCamera) {
            try {
                cameraEnabled = lp.setCameraEnabled(true)
                if (!cameraEnabled) {
                    Log.e(TAG, "setCameraEnabled(true) retornou false (permissão ou câmera ocupada).")
                } else {
                    cameraTrack = lp.getTrackPublication(Track.Source.CAMERA)?.track as? LocalVideoTrack
                    if (cameraTrack == null) {
                        Log.e(TAG, "Câmera ligada, mas Track.Source.CAMERA ainda veio null (aguardando TrackPublished).")
                    } else {
                        Log.d(TAG, "Câmera publicada via LiveKit: ${cameraTrack.name}")
                        onLocalVideo?.invoke(cameraTrack)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "setCameraEnabled(true) lançou exceção (permissão/sensor?)", e)
                leave()
                val msg = trRaw("Falha ao abrir a câmera: ${e.message ?: trRaw("verifique a permissão")}")
                onError?.invoke(msg)
                throw IllegalStateException(msg, e)
            }
            if (!cameraEnabled) {
                leave()
                val msg = "Não foi possível ativar a câmera. Verifique as permissões e feche outros apps usando a câmera."
                onError?.invoke(msg)
                throw IllegalStateException(msg)
            }
        }

        if (enableMicrophone) {
            try {
                micEnabled = lp.setMicrophoneEnabled(true)
                Log.d(TAG, "Microfone ativado via LiveKit: $micEnabled")
            } catch (e: Exception) {
                Log.e(TAG, "setMicrophoneEnabled(true) falhou (permissão de microfone?)", e)
            }
        }

        Log.d(
            TAG,
            "publishAsHost room=$roomId state=${newRoom.state} camera=$cameraEnabled mic=$micEnabled " +
                "cameraTrack=${cameraTrack?.name ?: "NULL"}",
        )
        return newRoom
    }

    /**
     * Espera o evento RoomEvent.Connected (caso o connect() retorne antes do evento).
     */
    private suspend fun awaitConnected(newRoom: Room): Boolean {
        if (newRoom.state == Room.State.CONNECTED) return true
        return try {
            withTimeoutOrNull(10_000L) {
                newRoom.events.events.first { it is RoomEvent.Connected }
                true
            } ?: (newRoom.state == Room.State.CONNECTED)
        } catch (_: Exception) {
            newRoom.state == Room.State.CONNECTED
        }
    }

    /**
     * Entra numa sala como espectador (só assiste).
     */
    suspend fun subscribeAsViewer(
        context: Context,
        url: String,
        token: String,
        roomId: String,
    ): Room {
        leave()

        init(context)
        val newRoom = LiveKit.create(
            context.applicationContext,
            RoomOptions(
                adaptiveStream = true,
                dynacast = true,
            ),
        )
        room = newRoom
        attachEvents(newRoom)

        try {
            newRoom.connect(url, token)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao conectar como espectador sala=$roomId", e)
            leave()
            onError?.invoke(e.message ?: "Falha ao entrar na live.")
            throw e
        }

        if (!awaitConnected(newRoom)) {
            leave()
            val msg = "Não foi possível conectar à transmissão (sala=$roomId)."
            onError?.invoke(msg)
            throw IllegalStateException(msg)
        }

        // Caso o host já esteja transmitindo antes de o espectador entrar
        for (participant in newRoom.remoteParticipants.values) {
            val remoteVideo = participant.getTrackPublication(Track.Source.CAMERA)?.track as? RemoteVideoTrack
            if (remoteVideo != null) onRemoteVideo?.invoke(remoteVideo)
        }

        return newRoom
    }

    /** Escuta os eventos da sala (conexão, track local, vídeos remotos). */
    private fun attachEvents(newRoom: Room) {
        listenerJob?.cancel()
        listenerJob = scope.launch {
            newRoom.events.collect { event: RoomEvent ->
                when (event) {
                    is RoomEvent.Connected -> {
                        Log.d(TAG, "conectado sala=${newRoom.name}")
                    }
                    is RoomEvent.Reconnecting -> {
                        Log.d(TAG, "reconectando sala=${newRoom.name}")
                    }
                    is RoomEvent.Reconnected -> {
                        Log.d(TAG, "reconectado sala=${newRoom.name}")
                    }
                    is RoomEvent.Disconnected -> {
                        Log.d(TAG, "desconectado sala=${newRoom.name}")
                        onDisconnected?.invoke()
                    }
                    is RoomEvent.TrackPublished -> {
                        if (event.participant == newRoom.localParticipant &&
                            event.publication.source == Track.Source.CAMERA
                        ) {
                            val localVideo = event.publication.track as? LocalVideoTrack
                            if (localVideo != null) {
                                Log.d(TAG, "TrackPublished local camera: ${localVideo.name}")
                                onLocalVideo?.invoke(localVideo)
                            }
                        }
                    }
                    is RoomEvent.TrackSubscribed -> {
                        val track = event.track
                        if (track is RemoteVideoTrack) {
                            Log.d(TAG, "TrackSubscribed remote video: ${track.name}")
                            onRemoteVideo?.invoke(track)
                        }
                    }
                    is RoomEvent.FailedToConnect -> {
                        val msg = event.error.message?.takeIf { it.isNotBlank() }
                            ?: trRaw("Falha ao conectar ao LiveKit")
                        Log.e(TAG, "connect_failed: $msg")
                        onError?.invoke(msg)
                    }
                    else -> Unit
                }
            }
        }
    }

    /** Sai da sala e libera totalmente os recursos WebRTC/câmera/áudio. */
    fun leave() {
        listenerJob?.cancel()
        listenerJob = null
        val current = room
        room = null
        if (current != null) {
            scope.launch {
                runCatching { current.localParticipant.setCameraEnabled(false) }
                runCatching { current.localParticipant.setMicrophoneEnabled(false) }
                runCatching { current.disconnect() }
                runCatching { current.release() }
            }
        }
    }

    /**
     * Entra numa sala de voz como participante (publica microfone se for palco).
     */
    suspend fun joinVoice(
        context: Context,
        url: String,
        token: String,
        roomId: String,
        publish: Boolean,
    ): Room {
        leave()

        init(context)
        val newRoom = LiveKit.create(
            context.applicationContext,
            RoomOptions(adaptiveStream = true, dynacast = true),
        )
        room = newRoom
        attachEvents(newRoom)

        try {
            newRoom.connect(url, token)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao conectar na sala de voz room=$roomId", e)
            leave()
            onError?.invoke(e.message ?: "Falha ao entrar na sala de voz.")
            throw e
        }

        // Sem Connected o microfone/publicação pode se perder — mesma regra
        // do publish/subscribe de live.
        if (!awaitConnected(newRoom)) {
            leave()
            val msg = "Não foi possível conectar à sala de voz (room=$roomId)."
            onError?.invoke(msg)
            throw IllegalStateException(msg)
        }

        if (publish) {
            runCatching { newRoom.localParticipant.setMicrophoneEnabled(true) }
                .onFailure { Log.e(TAG, "joinVoice: erro ao ativar microfone", it) }
        }

        return newRoom
    }
}
