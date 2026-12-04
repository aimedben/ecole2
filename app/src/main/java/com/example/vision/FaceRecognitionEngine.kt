package com.example.vision

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import com.example.data.local.entity.StudentEntity
import com.example.data.security.BiometricCryptoManager
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

data class FaceMatchResult(
    val student: StudentEntity,
    val confidence: Float
)

enum class FaceQualityStatus(val message: String, val isAcceptable: Boolean) {
    NO_FACE("Placez votre visage dans le cadre", false),
    MULTIPLE_FACES("Un seul élève doit être devant la caméra", false),
    TOO_SMALL("Rapprochez légèrement votre visage", false),
    OFF_CENTER("Centrez votre visage dans l'ovale", false),
    BAD_POSE("Regardez bien droit vers la caméra", false),
    MISSING_LANDMARKS("Éclairage insuffisant ou visage masqué", false),
    READY("Qualité optimale — Prêt pour capture", true)
}

data class FaceQualityAssessment(
    val status: FaceQualityStatus,
    val face: Face? = null
)

class FaceRecognitionEngine(
    val cryptoManager: BiometricCryptoManager = BiometricCryptoManager()
) {

    private val detectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setMinFaceSize(0.18f)
        .build()

    val faceDetector: FaceDetector by lazy {
        FaceDetection.getClient(detectorOptions)
    }

    val barcodeScanner: BarcodeScanner by lazy {
        BarcodeScanning.getClient()
    }

    suspend fun detectFaces(bitmap: Bitmap): List<Face> = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        faceDetector.process(image)
            .addOnSuccessListener { faces ->
                if (cont.isActive) cont.resume(faces)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(emptyList())
            }
    }

    fun assessFaceQuality(
        faces: List<Face>,
        imageWidth: Int,
        imageHeight: Int
    ): FaceQualityAssessment {
        if (faces.isEmpty()) return FaceQualityAssessment(FaceQualityStatus.NO_FACE)
        if (faces.size > 1) return FaceQualityAssessment(FaceQualityStatus.MULTIPLE_FACES)

        val face = faces.first()
        val box = face.boundingBox
        val w = imageWidth.coerceAtLeast(1).toFloat()
        val h = imageHeight.coerceAtLeast(1).toFloat()

        val widthRatio = box.width() / w
        val heightRatio = box.height() / h
        if (widthRatio < 0.20f || heightRatio < 0.20f) {
            return FaceQualityAssessment(FaceQualityStatus.TOO_SMALL, face)
        }

        val cx = box.exactCenterX() / w
        val cy = box.exactCenterY() / h
        if (cx !in 0.22f..0.78f || cy !in 0.18f..0.82f) {
            return FaceQualityAssessment(FaceQualityStatus.OFF_CENTER, face)
        }

        if (abs(face.headEulerAngleY) > 16f || abs(face.headEulerAngleZ) > 14f) {
            return FaceQualityAssessment(FaceQualityStatus.BAD_POSE, face)
        }

        val hasCoreLandmarks = face.getLandmark(FaceLandmark.LEFT_EYE) != null &&
            face.getLandmark(FaceLandmark.RIGHT_EYE) != null &&
            face.getLandmark(FaceLandmark.NOSE_BASE) != null &&
            face.getLandmark(FaceLandmark.MOUTH_BOTTOM) != null
        if (!hasCoreLandmarks) {
            return FaceQualityAssessment(FaceQualityStatus.MISSING_LANDMARKS, face)
        }

        return FaceQualityAssessment(FaceQualityStatus.READY, face)
    }

    fun extractEncryptedEmbedding(bitmap: Bitmap, face: Face): String {
        val descriptor = extractFaceDescriptor(bitmap, face)
        return cryptoManager.encryptEmbedding(descriptor)
    }

    /**
     * Computes a compact, L2-normalized offline 52-D facial descriptor combining:
     * 1. Scale- and translation-invariant facial landmark distance ratios (16 dims)
     * 2. Illumination-normalized 6x6 face luminance patch grid (36 dims)
     * Used identically during both Enrollment and Check-In recognition.
     */
    fun extractFaceDescriptor(bitmap: Bitmap, face: Face): FloatArray {
        val features = FloatArray(EMBEDDING_DIMENSION)

        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        val nose = face.getLandmark(FaceLandmark.NOSE_BASE)?.position
        val mouthLeft = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position
        val mouthRight = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position
        val mouthBottom = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position
        val leftCheek = face.getLandmark(FaceLandmark.LEFT_CHEEK)?.position
        val rightCheek = face.getLandmark(FaceLandmark.RIGHT_CHEEK)?.position

        val box = face.boundingBox
        val boxW = box.width().coerceAtLeast(1).toFloat()
        val boxH = box.height().coerceAtLeast(1).toFloat()
        val eyeDist = if (leftEye != null && rightEye != null) {
            hypot(rightEye.x - leftEye.x, rightEye.y - leftEye.y).coerceAtLeast(1f)
        } else {
            boxW * 0.42f
        }

        val geoWeight = 1.6f
        features[0] = (eyeDist / boxW) * geoWeight
        features[1] = (boxW / boxH) * geoWeight
        if (leftEye != null && nose != null) {
            features[2] = (hypot(nose.x - leftEye.x, nose.y - leftEye.y) / eyeDist) * geoWeight
            features[3] = (abs(nose.y - leftEye.y) / boxH) * geoWeight
        }
        if (rightEye != null && nose != null) {
            features[4] = (hypot(nose.x - rightEye.x, nose.y - rightEye.y) / eyeDist) * geoWeight
        }
        if (mouthLeft != null && mouthRight != null) {
            val mouthWidth = hypot(mouthRight.x - mouthLeft.x, mouthRight.y - mouthLeft.y)
            features[5] = (mouthWidth / eyeDist) * geoWeight
            features[6] = (mouthWidth / boxW) * geoWeight
        }
        if (nose != null && mouthBottom != null) {
            features[7] = (hypot(mouthBottom.x - nose.x, mouthBottom.y - nose.y) / eyeDist) * geoWeight
            features[8] = (abs(mouthBottom.y - nose.y) / boxH) * geoWeight
        }
        if (leftEye != null && mouthLeft != null) {
            features[9] = (hypot(mouthLeft.x - leftEye.x, mouthLeft.y - leftEye.y) / eyeDist) * geoWeight
        }
        if (rightEye != null && mouthRight != null) {
            features[10] = (hypot(mouthRight.x - rightEye.x, mouthRight.y - rightEye.y) / eyeDist) * geoWeight
        }
        if (leftCheek != null && rightCheek != null) {
            val cheekWidth = hypot(rightCheek.x - leftCheek.x, rightCheek.y - leftCheek.y)
            features[11] = (cheekWidth / eyeDist) * geoWeight
            features[12] = (cheekWidth / boxW) * geoWeight
        }
        if (leftEye != null && rightEye != null && mouthBottom != null) {
            val midEyeX = (leftEye.x + rightEye.x) / 2f
            val midEyeY = (leftEye.y + rightEye.y) / 2f
            features[13] = (hypot(mouthBottom.x - midEyeX, mouthBottom.y - midEyeY) / eyeDist) * geoWeight
        }
        if (leftCheek != null && nose != null) {
            features[14] = (hypot(nose.x - leftCheek.x, nose.y - leftCheek.y) / eyeDist) * geoWeight
        }
        if (rightCheek != null && nose != null) {
            features[15] = (hypot(nose.x - rightCheek.x, nose.y - rightCheek.y) / eyeDist) * geoWeight
        }

        val patch = extractNormalizedLuminanceGrid(bitmap, box, 6)
        for (i in patch.indices) {
            features[16 + i] = patch[i]
        }

        return l2Normalize(features)
    }

    private fun extractNormalizedLuminanceGrid(bitmap: Bitmap, rawBox: Rect, gridSize: Int): FloatArray {
        val left = rawBox.left.coerceIn(0, bitmap.width - 1)
        val top = rawBox.top.coerceIn(0, bitmap.height - 1)
        val right = rawBox.right.coerceIn(left + 1, bitmap.width)
        val bottom = rawBox.bottom.coerceIn(top + 1, bitmap.height)
        val cropped = Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
        val tiny = Bitmap.createScaledBitmap(cropped, gridSize, gridSize, true)
        if (cropped != bitmap) cropped.recycle()

        val vals = FloatArray(gridSize * gridSize)
        var sum = 0f
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val pixel = tiny.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val idx = y * gridSize + x
                vals[idx] = lum
                sum += lum
            }
        }
        tiny.recycle()

        val mean = sum / vals.size
        var variance = 0f
        for (i in vals.indices) {
            val d = vals[i] - mean
            vals[i] = d
            variance += d * d
        }
        val std = sqrt((variance / vals.size).coerceAtLeast(1e-5f))
        for (i in vals.indices) {
            vals[i] = vals[i] / std
        }
        return vals
    }

    fun findBestMatch(
        probe: FloatArray,
        students: List<StudentEntity>,
        threshold: Float
    ): FaceMatchResult? {
        if (probe.size != EMBEDDING_DIMENSION) return null
        var bestStudent: StudentEntity? = null
        var bestScore = -1f
        for (student in students) {
            if (!student.isActive || !student.biometricConsent) continue
            if (student.embeddingModelVersion != MODEL_VERSION ||
                student.embeddingDimension != EMBEDDING_DIMENSION
            ) continue
            val encrypted = student.encryptedFaceEmbedding ?: continue
            val enrolled = cryptoManager.decryptEmbedding(encrypted) ?: continue
            if (enrolled.size != EMBEDDING_DIMENSION) continue
            val score = cosineSimilarity(probe, enrolled)
            if (score > bestScore) {
                bestScore = score
                bestStudent = student
            }
        }
        val matched = bestStudent ?: return null
        return if (bestScore >= threshold) {
            FaceMatchResult(matched, bestScore)
        } else {
            null
        }
    }

    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size || a.isEmpty()) return 0f
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        val denom = sqrt(normA) * sqrt(normB)
        return if (denom > 1e-6f) (dot / denom).coerceIn(-1f, 1f) else 0f
    }

    private fun l2Normalize(vec: FloatArray): FloatArray {
        var sumSq = 0f
        for (v in vec) sumSq += v * v
        val norm = sqrt(sumSq).coerceAtLeast(1e-6f)
        return FloatArray(vec.size) { i -> vec[i] / norm }
    }

    fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun close() {
        runCatching { faceDetector.close() }
        runCatching { barcodeScanner.close() }
    }

    companion object {
        const val MODEL_VERSION = "horizon-face-v1"
        const val EMBEDDING_DIMENSION = 52
    }
}
