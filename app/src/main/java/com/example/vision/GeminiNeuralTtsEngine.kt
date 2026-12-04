package com.example.vision

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

sealed interface NeuralTtsResult {
    data class Success(val audioFile: File, val fromCache: Boolean) : NeuralTtsResult
    data class Failure(val errorMessage: String) : NeuralTtsResult
}

/**
 * High-quality multilingual neural TTS backed by Firebase AI Logic (`gemini-3.8-flash-lite-tts`
 * with automatic failover to `gemini-3.8-flash-tts`) plus persistent on-device WAV caching so
 * student greetings play instantaneously offline during school canteen hours.
 */
@OptIn(PublicPreviewAPI::class)
class GeminiNeuralTtsEngine(context: Context) {

    private val cacheDir = File(context.applicationContext.filesDir, CACHE_DIR_NAME).apply {
        mkdirs()
    }

    private fun createTtsModel(modelName: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice(VOICE_NAME))
            }
        )

    private val primaryTtsModel: GenerativeModel by lazy {
        createTtsModel(PRIMARY_TTS_MODEL)
    }

    private val fallbackTtsModel: GenerativeModel by lazy {
        createTtsModel(FALLBACK_TTS_MODEL)
    }

    fun getCachedAudioFileIfPresent(studentFullName: String, voiceLanguage: String): File? {
        val (transcript, _) = buildTranscriptAndStyle(studentFullName, voiceLanguage) ?: return null
        return getCachedAudioFileForTranscript(transcript, voiceLanguage)
    }

    fun getCachedAudioFileForTranscript(transcript: String, voiceLanguage: String): File? {
        val clean = transcript.trim()
        if (clean.isEmpty()) return null
        val normalizedLang = normalizeVoiceLanguage(voiceLanguage)
        val file = cacheFileFor(clean, normalizedLang)
        return file.takeIf { it.exists() && it.length() > WAV_HEADER_SIZE_BYTES }
    }

    fun countCachedGreetings(studentNames: List<String>, voiceLanguage: String): Int {
        return studentNames.count { name -> getCachedAudioFileIfPresent(name, voiceLanguage) != null }
    }

    fun countCachedTranscripts(transcripts: List<String>, voiceLanguage: String): Int {
        return transcripts.count { transcript -> getCachedAudioFileForTranscript(transcript, voiceLanguage) != null }
    }

    suspend fun getOrSynthesizeGreeting(
        studentFullName: String,
        voiceLanguage: String
    ): NeuralTtsResult {
        val pair = buildTranscriptAndStyle(studentFullName, voiceLanguage)
            ?: return NeuralTtsResult.Failure("Empty student name")
        return getOrSynthesizeTranscript(pair.first, voiceLanguage, pair.second)
    }

    suspend fun getOrSynthesizeTranscript(
        transcript: String,
        voiceLanguage: String,
        styleOverride: String? = null
    ): NeuralTtsResult = withContext(Dispatchers.IO) {
        val cleanTranscript = transcript.trim()
        if (cleanTranscript.isEmpty()) {
            return@withContext NeuralTtsResult.Failure("Empty transcript")
        }
        val normalizedLang = normalizeVoiceLanguage(voiceLanguage)
        val style = styleOverride ?: styleForLanguage(normalizedLang)
        val targetFile = cacheFileFor(cleanTranscript, normalizedLang)

        if (targetFile.exists() && targetFile.length() > WAV_HEADER_SIZE_BYTES) {
            return@withContext NeuralTtsResult.Success(targetFile, fromCache = true)
        }

        try {
            val prompt = content {
                text(cleanTranscript, SpeechMetadata(style = style))
            }

            val response = runWithFallback { model ->
                model.generateContent(prompt)
            }

            val audioPart = response.candidates.firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull { it.mimeType.contains("audio", ignoreCase = true) }

            val rawBytes = audioPart?.inlineData
            if (rawBytes == null || rawBytes.isEmpty()) {
                val msg = "Neural TTS returned no audio payload"
                Log.e(TAG, msg)
                return@withContext NeuralTtsResult.Failure(msg)
            }

            val wavBytes = ensureWavBytes(rawBytes, audioPart.mimeType)
            val tempFile = File(cacheDir, "${targetFile.name}.tmp")
            FileOutputStream(tempFile).use { fos ->
                fos.write(wavBytes)
                fos.flush()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            NeuralTtsResult.Success(targetFile, fromCache = false)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Neural TTS timed out after fallback attempt", e)
            NeuralTtsResult.Failure("Délai dépassé lors de la synthèse vocale neurale.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Neural TTS generation failed", e)
            NeuralTtsResult.Failure(e.localizedMessage ?: "Échec de la synthèse vocale neurale.")
        }
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryTtsModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary TTS model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary TTS model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackTtsModel) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun cacheFileFor(transcript: String, normalizedLang: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$CACHE_SCHEMA_VERSION|$VOICE_NAME|$normalizedLang|$transcript".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        return File(cacheDir, "tts_${normalizedLang.lowercase()}_$hex.wav")
    }

    companion object {
        private const val TAG = "GeminiNeuralTtsEngine"
        private const val CACHE_DIR_NAME = "neural_voice_cache"
        private const val CACHE_SCHEMA_VERSION = "v1"
        const val VOICE_NAME = "Aoede"
        const val PRIMARY_TTS_MODEL = "gemini-3.8-flash-lite-tts"
        const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-tts"

        private const val PRIMARY_TIMEOUT_MS = 18_000L
        private const val FALLBACK_TIMEOUT_MS = 28_000L
        private const val DEFAULT_PCM_SAMPLE_RATE = 24_000
        private const val WAV_HEADER_SIZE_BYTES = 44

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )

        fun normalizeVoiceLanguage(voiceLanguage: String): String =
            if (voiceLanguage.equals("AR", ignoreCase = true)) "AR" else "FR"

        fun styleForLanguage(voiceLanguage: String): String =
            if (voiceLanguage.equals("AR", ignoreCase = true)) {
                "Warm, welcoming, articulate female school canteen assistant speaking Modern Standard Arabic clearly"
            } else {
                "Warm, cheerful, articulate female school canteen assistant speaking clear French"
            }

        fun buildTranscriptAndStyle(studentFullName: String, voiceLanguage: String): Pair<String, String>? {
            val cleanName = VoiceAssistantPlayer.normalizeNameForSpeech(studentFullName)
            if (cleanName.isBlank()) return null

            return if (voiceLanguage.equals("AR", ignoreCase = true)) {
                "مرحباً، $cleanName" to styleForLanguage("AR")
            } else {
                "Marhabane, $cleanName" to styleForLanguage("FR")
            }
        }

        fun ensureWavBytes(rawBytes: ByteArray, mimeType: String): ByteArray {
            val hasRiffHeader = rawBytes.size >= 12 &&
                rawBytes[0] == 'R'.code.toByte() &&
                rawBytes[1] == 'I'.code.toByte() &&
                rawBytes[2] == 'F'.code.toByte() &&
                rawBytes[3] == 'F'.code.toByte()
            if (hasRiffHeader || (mimeType.contains("wav", ignoreCase = true) && rawBytes.size > WAV_HEADER_SIZE_BYTES)) {
                return rawBytes
            }

            // Wrap headerless 16-bit mono PCM (24 kHz) in a standard 44-byte RIFF/WAV header
            val sampleRate = DEFAULT_PCM_SAMPLE_RATE
            val channels = 1
            val bitsPerSample = 16
            val byteRate = sampleRate * channels * (bitsPerSample / 8)
            val blockAlign = channels * (bitsPerSample / 8)
            val dataSize = rawBytes.size
            val chunkSize = 36 + dataSize

            val out = ByteArray(WAV_HEADER_SIZE_BYTES + dataSize)
            fun writeAscii(offset: Int, text: String) {
                text.forEachIndexed { idx, c -> out[offset + idx] = c.code.toByte() }
            }
            fun writeIntLE(offset: Int, value: Int) {
                out[offset] = (value and 0xFF).toByte()
                out[offset + 1] = ((value ushr 8) and 0xFF).toByte()
                out[offset + 2] = ((value ushr 16) and 0xFF).toByte()
                out[offset + 3] = ((value ushr 24) and 0xFF).toByte()
            }
            fun writeShortLE(offset: Int, value: Int) {
                out[offset] = (value and 0xFF).toByte()
                out[offset + 1] = ((value ushr 8) and 0xFF).toByte()
            }

            writeAscii(0, "RIFF")
            writeIntLE(4, chunkSize)
            writeAscii(8, "WAVE")
            writeAscii(12, "fmt ")
            writeIntLE(16, 16) // PCM subchunk size
            writeShortLE(20, 1) // AudioFormat = 1 (PCM)
            writeShortLE(22, channels)
            writeIntLE(24, sampleRate)
            writeIntLE(28, byteRate)
            writeShortLE(32, blockAlign)
            writeShortLE(34, bitsPerSample)
            writeAscii(36, "data")
            writeIntLE(40, dataSize)
            System.arraycopy(rawBytes, 0, out, WAV_HEADER_SIZE_BYTES, dataSize)
            return out
        }
    }
}
