package com.example.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.vision.FaceRecognitionEngine
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

interface BiometricKeyProvider {
    fun getOrCreateMasterKey(): SecretKey
}

class AndroidKeystoreBiometricKeyProvider : BiometricKeyProvider {
    override fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val KEY_ALIAS = "ecole_horizon_biometric_master_v1"
    }
}

@Serializable
data class ExportedStudentProfile(
    val studentUid: String,
    val firstName: String = "",
    val lastName: String = "",
    val fullName: String,
    val className: String,
    val gender: String,
    val isActive: Boolean,
    val avatarColorHex: Long,
    val badgeCode: String,
    val biometricConsent: Boolean,
    val embeddingModelVersion: String? = null,
    val embeddingDimension: Int = 0,
    val faceVector: List<Float>? = null,
    val faceEnrolledAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class EncryptedArchivePayload(
    val exportedAtMillis: Long,
    val appVersion: String = "1.1",
    val includesAttendanceHistory: Boolean,
    val modelVersion: String,
    val embeddingDimension: Int,
    val classes: List<SchoolClassEntity>,
    val students: List<ExportedStudentProfile>,
    val attendance: List<AttendanceEntity>
)

@Serializable
data class EncryptedBackupEnvelope(
    val format: String = ARCHIVE_FORMAT,
    val archiveVersion: Int = ARCHIVE_VERSION,
    val modelVersion: String,
    val embeddingDimension: Int,
    val saltBase64: String,
    val ivBase64: String,
    val ciphertextBase64: String,
    val hmacBase64: String
) {
    companion object {
        const val ARCHIVE_FORMAT = "ECOLE_HORIZON_BIOMETRIC_ARCHIVE"
        const val ARCHIVE_VERSION = 1
    }
}

sealed interface ArchiveInspectionResult {
    data class Valid(
        val payload: EncryptedArchivePayload,
        val facialProfileCount: Int
    ) : ArchiveInspectionResult

    data object InvalidFormat : ArchiveInspectionResult
    data object CorruptedOrWrongPassword : ArchiveInspectionResult
    data class IncompatibleModel(val found: String, val expected: String) : ArchiveInspectionResult
    data class IncompatibleDimensions(val found: Int, val expected: Int) : ArchiveInspectionResult
}

class BiometricCryptoManager(
    private val keyProvider: BiometricKeyProvider = AndroidKeystoreBiometricKeyProvider()
) {
    private val json = Json { prettyPrint = false; ignoreUnknownKeys = true }
    private val random = SecureRandom()

    fun encryptEmbedding(vector: FloatArray): String {
        val rawBytes = floatsToBytes(vector)
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keyProvider.getOrCreateMasterKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(rawBytes)
        val ivB64 = encodeB64(iv)
        val dataB64 = encodeB64(encrypted)
        return "KS1:$ivB64:$dataB64"
    }

    fun decryptEmbedding(encoded: String): FloatArray? = runCatching {
        val parts = encoded.split(":")
        if (parts.size != 3 || parts[0] != "KS1") return@runCatching null
        val iv = decodeB64(parts[1])
        val ciphertext = decodeB64(parts[2])
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            keyProvider.getOrCreateMasterKey(),
            GCMParameterSpec(128, iv)
        )
        val plain = cipher.doFinal(ciphertext)
        bytesToFloats(plain)
    }.getOrNull()

    fun encryptArchive(
        payload: EncryptedArchivePayload,
        password: String
    ): String {
        require(password.length >= 4) { "Le mot de passe doit contenir au moins 4 caractères" }
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val (encKey, macKey) = deriveKeys(password, salt)

        val payloadJson = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, encKey, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(payloadJson)

        val saltB64 = encodeB64(salt)
        val ivB64 = encodeB64(iv)
        val cipherB64 = encodeB64(ciphertext)
        val hmacB64 = computeHmac(
            macKey,
            buildAuthTranscript(
                archiveVersion = EncryptedBackupEnvelope.ARCHIVE_VERSION,
                modelVersion = payload.modelVersion,
                embeddingDimension = payload.embeddingDimension,
                saltB64 = saltB64,
                ivB64 = ivB64,
                cipherB64 = cipherB64
            )
        )

        val envelope = EncryptedBackupEnvelope(
            modelVersion = payload.modelVersion,
            embeddingDimension = payload.embeddingDimension,
            saltBase64 = saltB64,
            ivBase64 = ivB64,
            ciphertextBase64 = cipherB64,
            hmacBase64 = hmacB64
        )
        return Json { prettyPrint = true }.encodeToString(envelope)
    }

    fun decryptAndVerifyArchive(
        rawArchiveText: String,
        password: String
    ): ArchiveInspectionResult {
        val envelope = runCatching {
            json.decodeFromString<EncryptedBackupEnvelope>(rawArchiveText)
        }.getOrNull() ?: return ArchiveInspectionResult.InvalidFormat

        if (envelope.format != EncryptedBackupEnvelope.ARCHIVE_FORMAT ||
            envelope.archiveVersion != EncryptedBackupEnvelope.ARCHIVE_VERSION
        ) {
            return ArchiveInspectionResult.InvalidFormat
        }

        if (envelope.modelVersion != FaceRecognitionEngine.MODEL_VERSION) {
            return ArchiveInspectionResult.IncompatibleModel(
                found = envelope.modelVersion,
                expected = FaceRecognitionEngine.MODEL_VERSION
            )
        }

        if (envelope.embeddingDimension != FaceRecognitionEngine.EMBEDDING_DIMENSION) {
            return ArchiveInspectionResult.IncompatibleDimensions(
                found = envelope.embeddingDimension,
                expected = FaceRecognitionEngine.EMBEDDING_DIMENSION
            )
        }

        val salt = runCatching { decodeB64(envelope.saltBase64) }.getOrNull()
            ?: return ArchiveInspectionResult.InvalidFormat
        val iv = runCatching { decodeB64(envelope.ivBase64) }.getOrNull()
            ?: return ArchiveInspectionResult.InvalidFormat
        val ciphertext = runCatching { decodeB64(envelope.ciphertextBase64) }.getOrNull()
            ?: return ArchiveInspectionResult.InvalidFormat

        val (encKey, macKey) = deriveKeys(password, salt)
        val expectedHmac = computeHmac(
            macKey,
            buildAuthTranscript(
                archiveVersion = envelope.archiveVersion,
                modelVersion = envelope.modelVersion,
                embeddingDimension = envelope.embeddingDimension,
                saltB64 = envelope.saltBase64,
                ivB64 = envelope.ivBase64,
                cipherB64 = envelope.ciphertextBase64
            )
        )

        if (!MessageDigest.isEqual(
                expectedHmac.toByteArray(Charsets.UTF_8),
                envelope.hmacBase64.toByteArray(Charsets.UTF_8)
            )
        ) {
            return ArchiveInspectionResult.CorruptedOrWrongPassword
        }

        val plainBytes = runCatching {
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, encKey, GCMParameterSpec(128, iv))
            cipher.doFinal(ciphertext)
        }.getOrNull() ?: return ArchiveInspectionResult.CorruptedOrWrongPassword

        val payload = runCatching {
            json.decodeFromString<EncryptedArchivePayload>(plainBytes.toString(Charsets.UTF_8))
        }.getOrNull() ?: return ArchiveInspectionResult.InvalidFormat

        if (payload.modelVersion != FaceRecognitionEngine.MODEL_VERSION) {
            return ArchiveInspectionResult.IncompatibleModel(
                found = payload.modelVersion,
                expected = FaceRecognitionEngine.MODEL_VERSION
            )
        }
        if (payload.embeddingDimension != FaceRecognitionEngine.EMBEDDING_DIMENSION) {
            return ArchiveInspectionResult.IncompatibleDimensions(
                found = payload.embeddingDimension,
                expected = FaceRecognitionEngine.EMBEDDING_DIMENSION
            )
        }

        // Verify every student facial vector matches expected model version and dimension
        for (stu in payload.students) {
            val vec = stu.faceVector
            if (vec != null) {
                if (stu.embeddingModelVersion != FaceRecognitionEngine.MODEL_VERSION) {
                    return ArchiveInspectionResult.IncompatibleModel(
                        found = stu.embeddingModelVersion ?: "inconnu",
                        expected = FaceRecognitionEngine.MODEL_VERSION
                    )
                }
                if (vec.size != FaceRecognitionEngine.EMBEDDING_DIMENSION ||
                    stu.embeddingDimension != FaceRecognitionEngine.EMBEDDING_DIMENSION
                ) {
                    return ArchiveInspectionResult.IncompatibleDimensions(
                        found = vec.size,
                        expected = FaceRecognitionEngine.EMBEDDING_DIMENSION
                    )
                }
            }
        }

        val facialProfiles = payload.students.count { it.faceVector != null }
        return ArchiveInspectionResult.Valid(payload = payload, facialProfileCount = facialProfiles)
    }

    private fun deriveKeys(password: String, salt: ByteArray): Pair<SecretKeySpec, SecretKeySpec> {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, 512)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        spec.clearPassword()
        val encBytes = derived.copyOfRange(0, 32)
        val macBytes = derived.copyOfRange(32, 64)
        return SecretKeySpec(encBytes, "AES") to SecretKeySpec(macBytes, "HmacSHA256")
    }

    private fun buildAuthTranscript(
        archiveVersion: Int,
        modelVersion: String,
        embeddingDimension: Int,
        saltB64: String,
        ivB64: String,
        cipherB64: String
    ): ByteArray = "$archiveVersion|$modelVersion|$embeddingDimension|$saltB64|$ivB64|$cipherB64"
        .toByteArray(Charsets.UTF_8)

    private fun computeHmac(key: SecretKeySpec, data: ByteArray): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        return encodeB64(mac.doFinal(data))
    }

    private fun floatsToBytes(vector: FloatArray): ByteArray {
        val buf = ByteBuffer.allocate(vector.size * 4).order(ByteOrder.BIG_ENDIAN)
        for (v in vector) buf.putFloat(v)
        return buf.array()
    }

    private fun bytesToFloats(bytes: ByteArray): FloatArray {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val count = bytes.size / 4
        return FloatArray(count) { buf.getFloat() }
    }

    private fun encodeB64(bytes: ByteArray): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val sb = StringBuilder(((bytes.size + 2) / 3) * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val hasB1 = i + 1 < bytes.size
            val hasB2 = i + 2 < bytes.size
            val b1 = if (hasB1) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (hasB2) bytes[i + 2].toInt() and 0xFF else 0
            val triple = (b0 shl 16) or (b1 shl 8) or b2
            sb.append(alphabet[(triple ushr 18) and 0x3F])
            sb.append(alphabet[(triple ushr 12) and 0x3F])
            sb.append(if (hasB1) alphabet[(triple ushr 6) and 0x3F] else '=')
            sb.append(if (hasB2) alphabet[triple and 0x3F] else '=')
            i += 3
        }
        return sb.toString()
    }

    private fun decodeB64(str: String): ByteArray {
        val clean = str.trim()
        require(clean.length % 4 == 0) { "Invalid Base64 length" }
        val out = ArrayList<Byte>((clean.length * 3) / 4)
        var i = 0
        while (i < clean.length) {
            val c0 = decodeB64Char(clean[i])
            val c1 = decodeB64Char(clean[i + 1])
            val pad2 = clean[i + 2] == '='
            val pad3 = clean[i + 3] == '='
            val c2 = if (pad2) 0 else decodeB64Char(clean[i + 2])
            val c3 = if (pad3) 0 else decodeB64Char(clean[i + 3])
            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            out.add(((triple ushr 16) and 0xFF).toByte())
            if (!pad2) out.add(((triple ushr 8) and 0xFF).toByte())
            if (!pad3) out.add((triple and 0xFF).toByte())
            i += 4
        }
        return out.toByteArray()
    }

    private fun decodeB64Char(c: Char): Int = when (c) {
        in 'A'..'Z' -> c.code - 'A'.code
        in 'a'..'z' -> c.code - 'a'.code + 26
        in '0'..'9' -> c.code - '0'.code + 52
        '+' -> 62
        '/' -> 63
        else -> throw IllegalArgumentException("Invalid Base64 char: $c")
    }

    companion object {
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PBKDF2_ITERATIONS = 120_000
    }
}
