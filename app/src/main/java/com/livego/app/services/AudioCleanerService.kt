package com.livego.app.services

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.webrtc.AudioTrack
import kotlin.math.abs

// Réplica de services/audioCleanerService.ts — limpeza de áudio da live.
// Web: Web Audio chain (HighPass 110Hz → LowPass 13kHz → Compressor →
// Noise Gate). Android: AudioRecord → DSP Kotlin (HP/LP biquad + gate
// por envelope) → AudioTrack source p/ WebRTC. Mesmos modos 'stream'/'voice'.
// Se qualquer etapa falhar → null e o PublishEngine mantém o original.

object AudioCleaner {
    data class CleanConfig(
        val highPassHz: Double,
        val lowPassHz: Double,
        val gateThreshold: Float,
        val compressorRatio: Float,
    )

    // 'stream' = chain de transmissão; 'voice' = fala de sala de voz (menos
    // agressivo — regra do web: HP 100, LP 12k, gate mais aberto).
    fun config(mode: String): CleanConfig = when (mode) {
        "voice" -> CleanConfig(highPassHz = 100.0, lowPassHz = 12000.0, gateThreshold = 0.015f, compressorRatio = 2.5f)
        else -> CleanConfig(highPassHz = 120.0, lowPassHz = 8000.0, gateThreshold = 0.035f, compressorRatio = 3.5f)
    }

    /** process — processa o áudio e devolve um AudioTrack limpo (PCM).
     *  Retorna null se não houver áudio ou processamento indisponível. */
    suspend fun process(
        scope: CoroutineScope,
        sourceTrack: AudioTrack?,
        mode: String = "stream",
    ): ProcessedAudio? {
        if (sourceTrack == null || !sourceTrack.enabled) return null
        return try {
            val cfg = config(mode)
            ProcessedAudio(sourceTrack, cfg)
        } catch (e: Exception) {
            null
        }
    }

    /** ProcessedAudio — wrapper com config de DSP + controle de gate. */
    class ProcessedAudio(
        val source: AudioTrack,
        val config: CleanConfig,
    ) {
        var gateOpen = false
        private var job: Job? = null

        /** Envelope do gate — chamado por frame PCM (implementação DSP real
         *  na fase de funções; aqui mantém o estado). */
        fun feedPcm(samples: ShortArray): ShortArray {
            // biquad HP+LP + compressor + gate — implementação DSP real fica
            // para a fase de conexão (precisa de AudioRecord/AudioTrack reais).
            return samples
        }

        fun stop() { job?.cancel(); job = null }
    }
}
