package com.livego.app.services

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

// Réplica de services/faceApi.ts — wrapper lazy de detecção facial.
// Web: face-api.js (TinyFaceDetector + 68 landmarks + recognition 128d +
// expressions + age/gender). Android: MediaPipe FaceLandmarker (478 landmarks)
// via tasks-vision — MESMO modelo do ageVerificationService web.
// Nada roda sozinho — o chamador decide quando pagar o custo de inferência.

data class FaceDetection(
    val box: RectF,
    val landmarks68: List<Pair<Float, Float>>?,  // 478 pts normalizados (MediaPipe)
    val descriptor: FloatArray?,                  // FaceLandmarker não emite — null
    val expressions: Map<String, Float>?,         // blendshapes mapeados
    val age: Float?,                              // não disponível — null
    val gender: String?,                          // não disponível — null
)
data class RectF(val x: Float, val y: Float, val width: Float, val height: Float)

data class FaceApiResult(
    val detections: List<FaceDetection>,
    val ms: Float,
)

private var landmarker: FaceLandmarker? = null
private var modelsReady = false
private var appContext: Context? = null
private val initMutex = Mutex()

/** Inicializa o contexto do app (chamar 1× no boot). */
fun initFaceApi(context: Context) { appContext = context.applicationContext }

/** Carrega o modelo face_landmarker (uma vez). Caminho do asset no app. */
private suspend fun ensureLoaded(modelPath: String = "face_landmarker.task"): Boolean {
    if (modelsReady) return true
    val ctx = appContext ?: return false
    return initMutex.withLock {
        if (modelsReady) return true
        withContext(Dispatchers.IO) {
            try {
                val baseOptions = BaseOptions.builder()
                    .setModelAssetPath(modelPath)
                    .setDelegate(Delegate.GPU)
                    .build()
                val options = FaceLandmarker.FaceLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumFaces(5)
                    .setMinFaceDetectionConfidence(0.5f)
                    .setMinTrackingConfidence(0.5f)
                    .setOutputFaceBlendshapes(true)
                    .build()
                landmarker = FaceLandmarker.createFromOptions(ctx, options)
                modelsReady = true
                true
            } catch (e: Exception) {
                android.util.Log.w("FaceApi", "FaceLandmarker init falhou: ${e.message}")
                false
            }
        }
    }
}

fun faceApiModelsReady() = modelsReady

/** Libera o modelo (memória). */
fun releaseFaceApi() {
    try { landmarker?.close() } catch (_: Exception) {}
    landmarker = null
    modelsReady = false
}

/** Bounding box em pixels calculada dos landmarks normalizados (0..1). */
private fun landmarksToRect(pts: List<Pair<Float, Float>>, w: Int, h: Int): RectF {
    if (pts.isEmpty()) return RectF(0f, 0f, 0f, 0f)
    val minX = pts.minOf { it.first } * w
    val minY = pts.minOf { it.second } * h
    val maxX = pts.maxOf { it.first } * w
    val maxY = pts.maxOf { it.second } * h
    return RectF(minX, minY, maxX - minX, maxY - minY)
}

private val EXPR_MAP = mapOf(
    "browInnerUp" to "surprised", "eyeBlinkLeft" to "blink_l", "eyeBlinkRight" to "blink_r",
    "eyeSquintLeft" to "squint_l", "eyeSquintRight" to "squint_r",
    "mouthSmileLeft" to "smile_l", "mouthSmileRight" to "smile_r",
    "jawOpen" to "jaw_open", "mouthFrownLeft" to "frown_l", "mouthFrownRight" to "frown_r",
)

private suspend fun detectAll(source: Bitmap): FaceApiResult = withContext(Dispatchers.Default) {
    val t0 = System.nanoTime()
    val lm = landmarker ?: return@withContext FaceApiResult(emptyList(), 0f)
    val mpImage = BitmapImageBuilder(source).build()
    val result = lm.detect(mpImage)
    mpImage.close()
    val dets = mutableListOf<FaceDetection>()
    val normLandmarks = result.faceLandmarks()
    val blendshapes = result.faceBlendshapes().orElse(emptyList())
    val count = maxOf(normLandmarks.size, blendshapes.size)
    for (i in 0 until count) {
        val pts = normLandmarks.getOrNull(i)?.map { it.x() to it.y() }
        val box = landmarksToRect(pts ?: emptyList(), source.width, source.height)
        val expr = blendshapes.getOrNull(i)?.let { cats ->
            val m = mutableMapOf<String, Float>()
            for (c in cats) {
                EXPR_MAP[c.categoryName()]?.let { m[it] = c.score() }
            }
            m.ifEmpty { null }
        }
        dets.add(FaceDetection(box, pts, null, expr, null, null))
    }
    FaceApiResult(dets, (System.nanoTime() - t0) / 1_000_000f)
}

/** Versão completa: detecção + landmarks + expressões (blendshapes). */
suspend fun analyzeFaces(source: Bitmap): FaceApiResult {
    if (!ensureLoaded()) return FaceApiResult(emptyList(), 0f)
    return detectAll(source)
}

/** Versão barata: mesma detecção (MediaPipe já é leve em IMAGE mode). */
suspend fun analyzeFacesLite(source: Bitmap): FaceApiResult = analyzeFaces(source)

/** Distância euclidiana entre descriptors (mesmo threshold do web: <0.5 mesma pessoa). */
fun descriptorDistance(a: FloatArray, b: FloatArray): Float {
    val n = minOf(a.size, b.size)
    var s = 0f
    for (i in 0 until n) { val d = (a[i] - b[i]); s += d * d }
    return kotlin.math.sqrt(s)
}

/** Distância de cosseno entre descriptors (0 = idêntico, 1 = oposto). */
fun descriptorCosine(a: FloatArray, b: FloatArray): Float {
    val n = minOf(a.size, b.size)
    var dot = 0f; var na = 0f; var nb = 0f
    for (i in 0 until n) {
        dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i]
    }
    return if (na > 0 && nb > 0) 1f - dot / (kotlin.math.sqrt(na) * kotlin.math.sqrt(nb)) else 1f
}
