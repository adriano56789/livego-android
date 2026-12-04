package com.livego.app.services

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

// Réplica de services/ageVerificationService.ts — verificação 18+.
// Fluxo: GET challenge → liveness (MediaPipe FaceLandmarker no web; no Android
// um detector injetável — MediaPipe Tasks Vision ou ML Kit) → POST verify.
// Backend é a fonte da verdade; client nunca declara idade sozinho.

private const val TAG = "AgeVerify"
private const val GUEST_ID_KEY = "livego_guest_id"

// ─── Tipos (idênticos ao web) ─────────────────────────────────────────────

typealias LivenessDirection = String // 'left' | 'right' | 'forward' | 'back' | 'position'
typealias AgeVerifyStatus = String   // 'approved' | 'inconclusive' | 'denied'

data class AgeVerificationStatus(
    val verified: Boolean = false,
    val status: String = "",
    val verifiedAt: String? = null,
)

data class LivenessCallbacks(
    val onYaw: ((Double) -> Unit)? = null,
    val onFace: ((Boolean) -> Unit)? = null,
    val onProgress: ((Double) -> Unit)? = null,
    val onFlash: ((Boolean) -> Unit)? = null,
    val onCentered: ((Boolean) -> Unit)? = null,
)

data class LivenessResult(
    val success: Boolean,
    val observedDirection: LivenessDirection? = null,
    val confidence: Double = 0.0,
    val faceCrop: Bitmap? = null, // crop 224×224 do rosto no frame do sucesso
    val reason: String? = null,   // 'timeout'|'no_face'|'camera_error'|'model_error'
)

class LivenessHandle(
    val done: CompletableDeferred<LivenessResult>,
    val stop: () -> Unit,
)

// ─── Detector injetável (MediaPipe FaceLandmarker no web ↔ Tasks Vision Android)

/** Um frame de landmarks normalizado (0..1) + blendshapes opcionais. */
data class FaceFrame(
    val landmarks: List<Pair<Float, Float>>, // 478 pontos ou lista de ML Kit
    val eyeBlinkLeft: Float = 0f,
    val eyeBlinkRight: Float = 0f,
    /** luminância média do rosto (para prova de flash/reflexo). */
    val faceLuma: Float = 0f,
)

/** Contrato do detector — implementado por MediaPipeFaceDetector (Tasks Vision). */
interface FaceLandmarkerDetector {
    suspend fun detect(bitmap: Bitmap): FaceFrame?
    fun close()
}

// ─── Constantes de calibração (idênticas ao web) ──────────────────────────
private const val NOSE_TIP = 1
private const val LEFT_EYE_OUTER = 33
private const val RIGHT_EYE_OUTER = 263
private const val CENTER_BAND = 0.16f
private const val TURN_THRESHOLD = 0.30f
private const val SCALE_FWD = 1.15f
private const val SCALE_BACK = 0.87f
private const val TURN_HOLD_FRAMES = 3
private const val DETECT_INTERVAL_MS = 120L
private const val CENTER_TIMEOUT_MS = 3500L
private const val TURN_TIMEOUT_MS = 20000L
private const val NO_FACE_TIMEOUT_MS = 4000L
private const val BLINK_SCORE_MIN = 0.5f
private const val BLINK_HOLD_TICKS = 2
private const val POSITION_HOLD_MS = 270L
private val FLASH_TIMES_MS = longArrayOf(700, 3500, 6500)
private const val FLASH_LEN_MS = 380L
private const val FLASH_LUMA_DELTA = 12f

// ─── Liveness check ───────────────────────────────────────────────────────

/**
 * runLivenessCheck — desafio de vivacidade.
 * No web: video element + MediaPipe. No Android: frameSource fornece bitmaps
 * da câmera frontal e detector faz a inferência.
 */
fun runLivenessCheck(
    scope: CoroutineScope,
    direction: LivenessDirection,
    callbacks: LivenessCallbacks = LivenessCallbacks(),
    frameSource: suspend () -> Bitmap?,           // próximo frame da câmera
    detectorFactory: suspend () -> FaceLandmarkerDetector?,
): LivenessHandle {
    val done = CompletableDeferred<LivenessResult>()
    var stopped = false
    var job: Job? = null
    var detector: FaceLandmarkerDetector? = null

    fun finish(result: LivenessResult) {
        if (stopped) return
        stopped = true
        callbacks.onFlash?.invoke(false)
        detector?.close()
        detector = null
        if (!done.isCompleted) done.complete(result)
        job?.cancel()
    }

    job = scope.launch(Dispatchers.Default) {
        try {
            detector = detectorFactory()
            if (detector == null) {
                finish(LivenessResult(false, reason = "model_error"))
                return@launch
            }
            val needAntiSpoof = direction != "position"
            var centerStart = 0L
            var lastFaceAt = System.currentTimeMillis()
            var turnHold = 0
            var blinkHold = 0
            var blinkSeen = false
            var flashIdx = 0
            var flashStart = 0L
            var positionHoldStart = 0L
            var centeredStable = false
            var baseEyeDist = -1f
            var lastLuma = 0f
            var lumaDelta = 0f
            var maxYaw = 0f

            val startedAt = System.currentTimeMillis()
            while (isActive && !stopped) {
                val now = System.currentTimeMillis()
                if (now - startedAt > TURN_TIMEOUT_MS) {
                    finish(LivenessResult(false, reason = "timeout"))
                    return@launch
                }
                if (now - lastFaceAt > NO_FACE_TIMEOUT_MS) {
                    finish(LivenessResult(false, reason = "no_face"))
                    return@launch
                }

                // pulsos de flash (anti-spoof) — só quando exigido
                if (needAntiSpoof && flashIdx < FLASH_TIMES_MS.size &&
                    now - startedAt >= FLASH_TIMES_MS[flashIdx]
                ) {
                    if (flashStart == 0L) flashStart = now
                    if (now - flashStart < FLASH_LEN_MS) {
                        callbacks.onFlash?.invoke(true)
                    } else {
                        callbacks.onFlash?.invoke(false)
                        flashStart = 0L
                        flashIdx++
                    }
                }

                val bmp = frameSource()
                if (bmp == null) { delay(DETECT_INTERVAL_MS); continue }
                val frame = detector?.detect(bmp)
                if (frame == null || frame.landmarks.size <= RIGHT_EYE_OUTER) {
                    callbacks.onFace?.invoke(false)
                    delay(DETECT_INTERVAL_MS)
                    continue
                }
                callbacks.onFace?.invoke(true)
                lastFaceAt = now

                // métricas (mesma matemática do web)
                val metrics = computeFaceMetrics(frame.landmarks)
                if (metrics == null) { delay(DETECT_INTERVAL_MS); continue }
                val (yawProxy, eyeDist) = metrics
                if (baseEyeDist < 0) baseEyeDist = eyeDist
                callbacks.onYaw?.invoke(yawProxy.toDouble())

                // piscada (anti-spoof)
                if (needAntiSpoof) {
                    val blink = maxOf(frame.eyeBlinkLeft, frame.eyeBlinkRight)
                    if (blink >= BLINK_SCORE_MIN) {
                        if (++blinkHold >= BLINK_HOLD_TICKS) blinkSeen = true
                    } else blinkHold = 0
                }
                // flash de tela → ganho de luminância no rosto
                if (needAntiSpoof && frame.faceLuma > 0) {
                    val delta = abs(frame.faceLuma - lastLuma)
                    if (delta > FLASH_LUMA_DELTA) lumaDelta = maxOf(lumaDelta, delta)
                    lastLuma = frame.faceLuma
                }

                when (direction) {
                    "position" -> {
                        // rosto centrado + tamanho adequado no oval
                        val centered = abs(yawProxy) < CENTER_BAND &&
                            eyeDist / baseEyeDist in 0.9f..1.4f
                        callbacks.onCentered?.invoke(centered)
                        callbacks.onProgress?.invoke(if (centered) 1.0 else 0.4)
                        if (centered) {
                            if (positionHoldStart == 0L) positionHoldStart = now
                            if (now - positionHoldStart >= POSITION_HOLD_MS) {
                                centeredStable = true
                                finish(LivenessResult(true, "position", 1.0, captureFaceCrop(bmp, frame.landmarks)))
                                return@launch
                            }
                        } else positionHoldStart = 0L
                    }
                    else -> {
                        val turnScore = when (direction) {
                            "left" -> -(yawProxy - CENTER_BAND * 0) // proxy negativo = giro esq.
                            "right" -> yawProxy
                            "forward" -> eyeDist / baseEyeDist - 1f
                            "back" -> 1f - eyeDist / baseEyeDist
                            else -> 0f
                        }
                        maxYaw = maxOf(maxYaw, abs(turnScore))
                        val progress = (((turnScore + TURN_THRESHOLD) / (2 * TURN_THRESHOLD))
                            .coerceIn(0f, 1f)).toDouble()
                        callbacks.onProgress?.invoke(progress)

                        val confirmed = when (direction) {
                            "forward" -> eyeDist / baseEyeDist >= SCALE_FWD
                            "back" -> eyeDist / baseEyeDist <= SCALE_BACK
                            else -> abs(yawProxy) >= TURN_THRESHOLD &&
                                (direction == "left" && yawProxy < -TURN_THRESHOLD ||
                                 direction == "right" && yawProxy > TURN_THRESHOLD)
                        }
                        if (confirmed) {
                            if (++turnHold >= TURN_HOLD_FRAMES) {
                                // anti-spoof: exige piscada OU prova de flash
                                if (!needAntiSpoof || blinkSeen || lumaDelta >= FLASH_LUMA_DELTA) {
                                    val conf = (((maxYaw / TURN_THRESHOLD).coerceIn(0f, 1f).toDouble() * 0.7 +
                                        (if (blinkSeen) 0.2 else 0.0) +
                                        (if (lumaDelta >= FLASH_LUMA_DELTA) 0.1 else 0.0)).coerceIn(0.0, 1.0))
                                    finish(LivenessResult(true, direction, conf, captureFaceCrop(bmp, frame.landmarks)))
                                    return@launch
                                }
                            }
                        } else turnHold = 0
                    }
                }
                delay(DETECT_INTERVAL_MS)
            }
        } catch (e: Exception) {
            Log.e(TAG, "liveness error: ${e.message}")
            finish(LivenessResult(false, reason = "camera_error"))
        }
    }

    return LivenessHandle(done) {
        finish(LivenessResult(false, confidence = 0.0, reason = "timeout"))
    }
}

private fun computeFaceMetrics(lm: List<Pair<Float, Float>>): Pair<Float, Float>? {
    if (lm.size <= RIGHT_EYE_OUTER) return null
    val nose = lm[NOSE_TIP]
    val eyeL = lm[LEFT_EYE_OUTER]
    val eyeR = lm[RIGHT_EYE_OUTER]
    val eyeDist = hypot(eyeR.first - eyeL.first, eyeR.second - eyeL.second)
    if (eyeDist <= 0f) return null
    val midX = (eyeL.first + eyeR.first) / 2f
    val yawProxy = (nose.first - midX) / eyeDist
    return yawProxy to eyeDist
}

/** Crop quadrado 224×224 do rosto (padding 30%x / 35%y — mesmo do web). */
private fun captureFaceCrop(frame: Bitmap, lm: List<Pair<Float, Float>>): Bitmap? {
    return try {
        if (lm.isEmpty()) return null
        val w = frame.width.toFloat(); val h = frame.height.toFloat()
        var minX = 1f; var maxX = 0f; var minY = 1f; var maxY = 0f
        for (p in lm) {
            minX = minOf(minX, p.first); maxX = maxOf(maxX, p.first)
            minY = minOf(minY, p.second); maxY = maxOf(maxY, p.second)
        }
        val padX = (maxX - minX) * 0.30f
        val padY = (maxY - minY) * 0.35f
        minX = (minX - padX).coerceIn(0f, 1f); maxX = (maxX + padX).coerceIn(0f, 1f)
        minY = (minY - padY).coerceIn(0f, 1f); maxY = (maxY + padY).coerceIn(0f, 1f)
        val side = maxOf((maxX - minX) * w, (maxY - minY) * h)
        val cx = ((minX + maxX) / 2f * w); val cy = ((minY + maxY) / 2f * h)
        val x = (cx - side / 2f).coerceIn(0f, w - 1); val y = (cy - side / 2f).coerceIn(0f, h - 1)
        val s = side.toInt().coerceIn(1, minOf(w.toInt(), h.toInt()))
        Bitmap.createScaledBitmap(
            Bitmap.createBitmap(frame, x.toInt(), y.toInt(), s, s), 224, 224, true,
        )
    } catch (e: Exception) { null }
}

// ─── Guest ID + cache de sessão (idênticos ao web) ───────────────────────

fun getGuestId(context: Context): String {
    val prefs = context.getSharedPreferences("livego", Context.MODE_PRIVATE)
    var id = prefs.getString(GUEST_ID_KEY, null)
    if (id.isNullOrEmpty()) {
        id = UUID.randomUUID().toString()
        prefs.edit().putString(GUEST_ID_KEY, id).apply()
    }
    return id
}

object AgeVerifiedCache {
    @Volatile private var sessionVerified: Boolean? = null
    fun get() = sessionVerified
    fun set(v: Boolean?) { sessionVerified = v }
}

// ─── API (backend é a fonte da verdade) ───────────────────────────────────

object AgeVerificationService {
    private var challengeInflight: kotlinx.coroutines.Deferred<JSONObject>? = null
    private val scope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO)

    suspend fun getStatus(context: Context): AgeVerificationStatus {
        val res = callApi("GET", "/api/age-verification/status?guest_id=" +
            java.net.URLEncoder.encode(getGuestId(context), "UTF-8"))
        return AgeVerificationStatus(
            verified = res.optBoolean("verified", false),
            status = res.optString("status", ""),
            verifiedAt = if (res.isNull("verifiedAt")) null else res.optString("verifiedAt"),
        )
    }

    /** Dedupe: chamadas simultâneas compartilham a MESMA promise (web igual). */
    suspend fun getChallenge(context: Context): JSONObject {
        val existing = challengeInflight
        if (existing != null && existing.isActive) return existing.await()
        val deferred = kotlinx.coroutines.CompletableDeferred<JSONObject>()
        challengeInflight = deferred
        try {
            val gid = java.net.URLEncoder.encode(getGuestId(context), "UTF-8")
            val res = callApi("GET", "/api/age-verification/challenge?guest_id=$gid&mode=position")
            deferred.complete(res)
            return res
        } catch (e: Exception) {
            deferred.completeExceptionally(e)
            throw e
        } finally {
            challengeInflight = null
        }
    }

    suspend fun submit(
        challengeToken: String,
        status: AgeVerifyStatus,
        context: Context,
        observedDirection: LivenessDirection? = null,
        confidence: Double? = null,
        estimatedAge: Int? = null,
        ageConfidence: Double? = null,
        ageAttestation: String? = null,
        documentAttestation: String? = null,
    ): JSONObject {
        val body = JSONObject().apply {
            put("challenge_token", challengeToken)
            put("status", status)
            observedDirection?.let { put("observed_direction", it) }
            confidence?.let { put("confidence", it) }
            put("guest_id", getGuestId(context))
            estimatedAge?.let { put("estimated_age", it) }
            ageConfidence?.let { put("age_confidence", it) }
            ageAttestation?.let { put("age_attestation", it) }
            documentAttestation?.let { put("document_attestation", it) }
        }
        return callApi("POST", "/api/age-verification/verify", body)
    }
}
