package com.example.vision

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.local.AppSettings
import com.example.data.local.entity.StudentEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

data class VoiceSpeechPreferences(
    val voiceLanguage: String = "FR",
    val readNameOrder: String = ORDER_FIRST_LAST,
    val customGreeting: String = "",
    val closingEnabled: Boolean = false,
    val customClosing: String = ""
) {
    companion object {
        const val ORDER_FIRST_ONLY = "FIRST_ONLY"
        const val ORDER_LAST_ONLY = "LAST_ONLY"
        const val ORDER_FIRST_LAST = "FIRST_LAST"
        const val ORDER_LAST_FIRST = "LAST_FIRST"

        fun fromSettings(settings: AppSettings): VoiceSpeechPreferences = VoiceSpeechPreferences(
            voiceLanguage = settings.voiceAssistantLanguage,
            readNameOrder = settings.voiceReadNameOrder,
            customGreeting = settings.voiceCustomGreeting,
            closingEnabled = settings.voiceClosingEnabled,
            customClosing = settings.voiceCustomClosing
        )
    }
}

data class VoiceAvailability(
    val isReady: Boolean = true,
    val hasFrenchVoice: Boolean = true,
    val hasArabicVoice: Boolean = true,
    val hasSystemArabicVoice: Boolean = false,
    val hasSystemFrenchVoice: Boolean = false,
    val cachedStudentCount: Int = 0,
    val totalActiveStudents: Int = 0,
    val isPrecaching: Boolean = false,
    val lastNeuralError: String? = null,
    val activeEnginePackage: String? = "firebase.ai.tts"
)

data class SpeechSegment(
    val text: String,
    val languageCode: String // "fr" or "ar"
)

/**
 * Neural-first multilingual voice assistant (Arabic + French):
 * 1. Primary: Plays natural studio-grade neural audio via [GeminiNeuralTtsEngine] (`gemini-3.8-flash-lite-tts`
 *    with `gemini-3.8-flash-tts` failover) + persistent local WAV disk cache (`0 ms` offline replay).
 * 2. Fallback: If a greeting is not cached yet and the device is offline, falls back gracefully to
 *    Android [TextToSpeech] so check-in never blocks or crashes.
 */
class VoiceAssistantPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val neuralEngine = GeminiNeuralTtsEngine(appContext)
    private val speechGeneration = AtomicLong(0L)

    private var activeSpeechJob: Job? = null
    private var precacheJob: Job? = null
    private var delayedStartRunnable: Runnable? = null
    private var segmentTimeoutRunnable: Runnable? = null
    private var activeFocusRequest: AudioFocusRequest? = null

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    @Volatile
    private var fallbackTts: TextToSpeech? = null

    @Volatile
    private var systemFrenchVoice: Voice? = null

    @Volatile
    private var systemArabicVoice: Voice? = null

    @Volatile
    private var systemTtsReady: Boolean = false

    @Volatile
    private var isReleased: Boolean = false

    private val _availability = MutableStateFlow(VoiceAvailability())
    val availability: StateFlow<VoiceAvailability> = _availability.asStateFlow()

    init {
        initFallbackSystemTts()
    }

    private fun initFallbackSystemTts() {
        runCatching {
            fallbackTts = TextToSpeech(appContext) { status ->
                if (isReleased) return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    fallbackTts?.let { engine ->
                        runCatching {
                            engine.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build()
                            )
                        }
                        systemTtsReady = true
                        refreshVoices()
                    }
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "Optional system TTS fallback init skipped", err)
        }
    }

    fun refreshVoices() {
        if (isReleased) return
        val engine = fallbackTts
        if (engine != null && systemTtsReady) {
            val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
            systemFrenchVoice = selectBestSystemVoice(voices, "fr", FRENCH_PREFERRED_TAGS)
            systemArabicVoice = selectBestSystemVoice(voices, "ar", ARABIC_PREFERRED_TAGS)
            val hasSysFr = systemFrenchVoice != null || isLocaleSupported(engine, FRENCH_FALLBACK_LOCALES)
            val hasSysAr = systemArabicVoice != null || isLocaleSupported(engine, ARABIC_FALLBACK_LOCALES)
            _availability.update {
                it.copy(
                    isReady = true,
                    hasFrenchVoice = true,
                    hasArabicVoice = true,
                    hasSystemFrenchVoice = hasSysFr,
                    hasSystemArabicVoice = hasSysAr
                )
            }
        }
    }

    fun refreshCacheStats(studentNames: List<String>, voiceLanguage: String) {
        if (isReleased) return
        val activeNames = studentNames.filter { it.isNotBlank() }
        val cached = neuralEngine.countCachedGreetings(activeNames, voiceLanguage)
        _availability.update {
            it.copy(
                cachedStudentCount = cached,
                totalActiveStudents = activeNames.size
            )
        }
    }

    fun refreshCustomCacheStats(students: List<StudentEntity>, preferences: VoiceSpeechPreferences) {
        if (isReleased) return
        val transcripts = students
            .map { buildCustomGreetingTranscript(it, preferences) }
            .filter { it.isNotBlank() }
        val cached = neuralEngine.countCachedTranscripts(transcripts, preferences.voiceLanguage)
        _availability.update {
            it.copy(
                cachedStudentCount = cached,
                totalActiveStudents = transcripts.size
            )
        }
    }

    fun precacheStudentGreetings(studentNames: List<String>, voiceLanguage: String) {
        val prefs = VoiceSpeechPreferences(voiceLanguage = voiceLanguage)
        val syntheticStudents = studentNames
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .map { name -> StudentEntity(fullName = name, className = "", badgeCode = "") }
        precacheCustomStudentGreetings(syntheticStudents, prefs)
    }

    fun precacheCustomStudentGreetings(
        students: List<StudentEntity>,
        preferences: VoiceSpeechPreferences
    ) {
        if (isReleased) return
        val transcripts = students
            .map { buildCustomGreetingTranscript(it, preferences) }
            .filter { it.isNotBlank() }
            .distinct()
        precacheJob?.cancel()
        if (transcripts.isEmpty()) {
            _availability.update {
                it.copy(cachedStudentCount = 0, totalActiveStudents = 0, isPrecaching = false)
            }
            return
        }

        val pendingCount = transcripts.count {
            neuralEngine.getCachedAudioFileForTranscript(it, preferences.voiceLanguage) == null
        }
        if (pendingCount == 0) {
            _availability.update {
                it.copy(
                    cachedStudentCount = transcripts.size,
                    totalActiveStudents = transcripts.size,
                    isPrecaching = false
                )
            }
            return
        }

        precacheJob = scope.launch {
            _availability.update {
                it.copy(
                    isPrecaching = true,
                    totalActiveStudents = transcripts.size,
                    lastNeuralError = null
                )
            }
            var firstError: String? = null
            for (transcript in transcripts) {
                if (neuralEngine.getCachedAudioFileForTranscript(transcript, preferences.voiceLanguage) != null) {
                    continue
                }
                val res = neuralEngine.getOrSynthesizeTranscript(transcript, preferences.voiceLanguage)
                if (res is NeuralTtsResult.Failure && firstError == null) {
                    firstError = res.errorMessage
                }
                val count = neuralEngine.countCachedTranscripts(transcripts, preferences.voiceLanguage)
                _availability.update {
                    it.copy(
                        cachedStudentCount = count,
                        totalActiveStudents = transcripts.size
                    )
                }
            }
            val finalCount = neuralEngine.countCachedTranscripts(transcripts, preferences.voiceLanguage)
            _availability.update {
                it.copy(
                    cachedStudentCount = finalCount,
                    totalActiveStudents = transcripts.size,
                    isPrecaching = false,
                    lastNeuralError = firstError
                )
            }
        }
    }

    fun speakStudentGreeting(
        studentFullName: String,
        enabled: Boolean,
        voiceLanguage: String,
        speechRate: Float = DEFAULT_SPEECH_RATE,
        delayMillis: Long = 0L
    ) {
        speakStudentGreeting(
            student = StudentEntity(fullName = studentFullName, className = "", badgeCode = ""),
            preferences = VoiceSpeechPreferences(voiceLanguage = voiceLanguage),
            enabled = enabled,
            speechRate = speechRate,
            preferImmediateOnCacheMiss = true,
            delayMillis = delayMillis
        )
    }

    fun speakStudentGreeting(
        student: StudentEntity,
        preferences: VoiceSpeechPreferences,
        enabled: Boolean,
        speechRate: Float = DEFAULT_SPEECH_RATE,
        preferImmediateOnCacheMiss: Boolean = true,
        delayMillis: Long = 0L
    ) {
        if (!enabled || isReleased) return
        val transcript = buildCustomGreetingTranscript(student, preferences)
        if (transcript.isBlank()) return

        val gen = speechGeneration.incrementAndGet()
        cancelActivePlayback()

        val clampedRate = speechRate.coerceIn(MIN_SPEECH_RATE, MAX_SPEECH_RATE)
        val cachedWav = neuralEngine.getCachedAudioFileForTranscript(transcript, preferences.voiceLanguage)

        if (cachedWav != null) {
            activeSpeechJob = scope.launch {
                if (delayMillis > 0L) {
                    kotlinx.coroutines.delay(delayMillis)
                }
                if (isReleased || speechGeneration.get() != gen) return@launch
                _availability.update { it.copy(lastNeuralError = null) }
                playWavFilePreparedOffMain(cachedWav, clampedRate, gen)
            }
            return
        }

        if (preferImmediateOnCacheMiss) {
            // Speak immediately via local engine (0 ms network stall), while caching neural WAV silently in background.
            if (delayMillis <= 0L) {
                speakCustomWithSystemFallback(student, preferences, clampedRate, gen)
            } else {
                activeSpeechJob = scope.launch {
                    kotlinx.coroutines.delay(delayMillis)
                    if (isReleased || speechGeneration.get() != gen) return@launch
                    speakCustomWithSystemFallback(student, preferences, clampedRate, gen)
                }
            }
            scope.launch {
                neuralEngine.getOrSynthesizeTranscript(transcript, preferences.voiceLanguage)
            }
            return
        }

        // Settings preview mode: fetch neural WAV directly (with local fallback on failure)
        activeSpeechJob = scope.launch {
            if (delayMillis > 0L) {
                kotlinx.coroutines.delay(delayMillis)
            }
            if (isReleased || speechGeneration.get() != gen) return@launch

            when (val result = neuralEngine.getOrSynthesizeTranscript(transcript, preferences.voiceLanguage)) {
                is NeuralTtsResult.Success -> {
                    if (isReleased || speechGeneration.get() != gen) return@launch
                    _availability.update { it.copy(lastNeuralError = null) }
                    playWavFilePreparedOffMain(result.audioFile, clampedRate, gen)
                }
                is NeuralTtsResult.Failure -> {
                    Log.w(TAG, "Neural TTS unavailable (${result.errorMessage}); trying local fallback")
                    _availability.update { it.copy(lastNeuralError = result.errorMessage) }
                    if (isReleased || speechGeneration.get() != gen) return@launch
                    speakCustomWithSystemFallback(student, preferences, clampedRate, gen)
                }
            }
        }
    }

    private suspend fun playWavFilePreparedOffMain(
        file: File,
        uiSpeechRate: Float,
        generation: Long
    ) {
        val neuralSpeed = (uiSpeechRate / DEFAULT_SPEECH_RATE).coerceIn(0.75f, 1.35f)
        val preparedPlayer = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                prepare()
            }
        }.onFailure { err ->
            Log.e(TAG, "Failed to prepare neural WAV file off-main", err)
        }.getOrNull() ?: return

        withContext(Dispatchers.Main) {
            if (isReleased || speechGeneration.get() != generation) {
                runCatching { preparedPlayer.release() }
                return@withContext
            }
            releaseMediaPlayerQuietly()
            requestTransientAudioFocus()
            try {
                preparedPlayer.apply {
                    runCatching {
                        playbackParams = playbackParams.setSpeed(neuralSpeed)
                    }
                    setOnCompletionListener { mp ->
                        if (mediaPlayer === mp) {
                            releaseMediaPlayerQuietly()
                            abandonAudioFocus()
                        } else {
                            runCatching { mp.release() }
                        }
                    }
                    setOnErrorListener { mp, what, extra ->
                        Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                        if (mediaPlayer === mp) {
                            releaseMediaPlayerQuietly()
                            abandonAudioFocus()
                        } else {
                            runCatching { mp.release() }
                        }
                        true
                    }
                    start()
                }
                mediaPlayer = preparedPlayer
            } catch (e: CancellationException) {
                runCatching { preparedPlayer.release() }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start neural WAV playback", e)
                runCatching { preparedPlayer.release() }
                abandonAudioFocus()
            }
        }
    }

    private fun speakCustomWithSystemFallback(
        student: StudentEntity,
        preferences: VoiceSpeechPreferences,
        speechRate: Float,
        generation: Long
    ) {
        val engine = fallbackTts
        if (engine == null || !systemTtsReady) return
        val dispatch: () -> Unit = {
            if (!isReleased && speechGeneration.get() == generation) {
                val avail = _availability.value
                val segments = planCustomSpeechSegments(
                    firstName = student.resolvedFirstName,
                    lastName = student.resolvedLastName,
                    fullName = student.displayFullName,
                    preferences = preferences,
                    hasArabicVoice = avail.hasSystemArabicVoice,
                    hasFrenchVoice = avail.hasSystemFrenchVoice
                )
                if (segments.isNotEmpty()) {
                    requestTransientAudioFocus()
                    speakFallbackSegment(engine, segments, 0, speechRate, generation)
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dispatch()
        } else {
            mainHandler.post(dispatch)
        }
    }

    private fun speakFallbackSegment(
        engine: TextToSpeech,
        segments: List<SpeechSegment>,
        index: Int,
        speechRate: Float,
        generation: Long
    ) {
        if (isReleased || speechGeneration.get() != generation || index >= segments.size) {
            abandonAudioFocus()
            return
        }
        val segment = segments[index]
        val isArabic = segment.languageCode.equals("ar", ignoreCase = true)
        val voice = if (isArabic) systemArabicVoice else systemFrenchVoice
        if (voice != null) {
            runCatching { engine.setVoice(voice) }
        } else {
            val locales = if (isArabic) ARABIC_FALLBACK_LOCALES else FRENCH_FALLBACK_LOCALES
            locales.firstOrNull {
                val res = runCatching { engine.setLanguage(it) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }

        val utteranceId = "horizon_fb_${generation}_$index"
        var advanced = false
        val advance = {
            mainHandler.post {
                if (!advanced && !isReleased && speechGeneration.get() == generation) {
                    advanced = true
                    clearSegmentTimeout()
                    if (index + 1 < segments.size) {
                        val nextRun = Runnable {
                            speakFallbackSegment(engine, segments, index + 1, speechRate, generation)
                        }
                        delayedStartRunnable = nextRun
                        mainHandler.postDelayed(nextRun, 25L)
                    } else {
                        abandonAudioFocus()
                    }
                }
            }
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}
            override fun onDone(id: String?) {
                if (id == utteranceId) advance()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) advance()
            }

            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) advance()
            }
        })

        clearSegmentTimeout()
        val timeoutRun = Runnable { advance() }
        segmentTimeoutRunnable = timeoutRun
        mainHandler.postDelayed(timeoutRun, 2800L)

        runCatching {
            engine.setSpeechRate(speechRate)
            val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f) }
            if (engine.speak(segment.text, TextToSpeech.QUEUE_FLUSH, params, utteranceId) == TextToSpeech.ERROR) {
                advance()
            }
        }.onFailure {
            advance()
        }
    }

    private fun cancelActivePlayback() {
        activeSpeechJob?.cancel()
        activeSpeechJob = null
        val stopOnMain: () -> Unit = {
            delayedStartRunnable?.let { mainHandler.removeCallbacks(it) }
            delayedStartRunnable = null
            clearSegmentTimeout()
            releaseMediaPlayerQuietly()
            runCatching { fallbackTts?.stop() }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            stopOnMain()
        } else {
            mainHandler.post(stopOnMain)
        }
    }

    private fun clearSegmentTimeout() {
        segmentTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        segmentTimeoutRunnable = null
    }

    private fun releaseMediaPlayerQuietly() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
    }

    private fun isLocaleSupported(engine: TextToSpeech, candidates: List<Locale>): Boolean {
        return candidates.any { locale ->
            val res = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun selectBestSystemVoice(
        voices: List<Voice>,
        langPrefix: String,
        preferredTags: List<String>
    ): Voice? {
        val matching = voices.filter { voice ->
            voice.locale?.language?.equals(langPrefix, ignoreCase = true) == true &&
                !voice.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        if (matching.isEmpty()) return null

        return matching.maxWithOrNull(
            compareBy<Voice>(
                { !it.isNetworkConnectionRequired && it.quality >= Voice.QUALITY_NORMAL },
                { it.quality },
                { !it.isNetworkConnectionRequired },
                {
                    val tag = it.locale.toLanguageTag().lowercase(Locale.US)
                    val idx = preferredTags.indexOfFirst { pref -> tag == pref || tag.startsWith("$pref-") }
                    if (idx >= 0) preferredTags.size - idx else 0
                },
                { -it.latency }
            )
        )
    }

    private fun requestTransientAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener {}
                    .build()
                activeFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                activeFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    fun release() {
        isReleased = true
        speechGeneration.incrementAndGet()
        precacheJob?.cancel()
        cancelActivePlayback()
        abandonAudioFocus()
        scope.cancel()
        val tts = fallbackTts
        fallbackTts = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        systemTtsReady = false
    }

    companion object {
        private const val TAG = "VoiceAssistantPlayer"
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        const val SAMSUNG_TTS_PACKAGE = "com.samsung.SMT"
        const val DEFAULT_SPEECH_RATE = 0.88f
        const val MIN_SPEECH_RATE = 0.70f
        const val MAX_SPEECH_RATE = 1.15f
        const val CHIME_CLEARANCE_DELAY_MS = 340L

        private val FRENCH_PREFERRED_TAGS = listOf("fr-fr", "fr-ca", "fr-be", "fr-ch", "fr")
        private val ARABIC_PREFERRED_TAGS = listOf("ar-xa", "ar-sa", "ar-ae", "ar-eg", "ar-dz", "ar-ma", "ar-tn", "ar")
        private val FRENCH_FALLBACK_LOCALES = listOf(Locale.FRANCE, Locale.FRENCH)
        private val ARABIC_FALLBACK_LOCALES = listOf(
            Locale.forLanguageTag("ar-XA"),
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar-AE"),
            Locale.forLanguageTag("ar-EG"),
            Locale.forLanguageTag("ar-DZ"),
            Locale.forLanguageTag("ar-MA"),
            Locale.forLanguageTag("ar")
        )

        fun buildPreferredEngineOrder(installedEngines: List<String>, defaultEngine: String?): List<String> {
            return buildList {
                if (GOOGLE_TTS_PACKAGE in installedEngines) add(GOOGLE_TTS_PACKAGE)
                if (SAMSUNG_TTS_PACKAGE in installedEngines) add(SAMSUNG_TTS_PACKAGE)
                if (!defaultEngine.isNullOrBlank() && defaultEngine !in this) add(defaultEngine)
                installedEngines.forEach { pkg ->
                    if (pkg.isNotBlank() && pkg !in this) add(pkg)
                }
            }
        }

        fun buildGreetingPhrase(studentFullName: String, voiceLanguage: String): String {
            val cleanName = studentFullName.trim()
            return if (voiceLanguage.equals("AR", ignoreCase = true)) {
                "مرحباً $cleanName"
            } else {
                "Marhaban $cleanName"
            }
        }

        fun normalizeNameForSpeech(rawName: String): String {
            val collapsed = rawName
                .replace('_', ' ')
                .replace('/', ' ')
                .replace(Regex("\\s+"), " ")
                .trim()
            if (collapsed.isEmpty()) return ""

            return collapsed.split(" ").joinToString(" ") { token ->
                val letters = token.filter { it.isLetter() }
                if (letters.length >= 2 && letters.all { it.isUpperCase() }) {
                    token.split("-").joinToString("-") { part ->
                        part.lowercase(Locale.FRANCE).replaceFirstChar { ch ->
                            if (ch.isLowerCase()) ch.titlecase(Locale.FRANCE) else ch.toString()
                        }
                    }
                } else {
                    token
                }
            }
        }

        fun containsArabicScript(text: String): Boolean {
            return text.any { ch ->
                val code = ch.code
                code in 0x0600..0x06FF ||
                    code in 0x0750..0x077F ||
                    code in 0x08A0..0x08FF ||
                    code in 0xFB50..0xFDFF ||
                    code in 0xFE70..0xFEFF
            }
        }

        fun transliterateLatinToArabic(input: String): String {
            val normalized = input
                .lowercase(Locale.FRANCE)
                .replace('é', 'e')
                .replace('è', 'e')
                .replace('ê', 'e')
                .replace('ë', 'e')
                .replace('à', 'a')
                .replace('â', 'a')
                .replace('î', 'i')
                .replace('ï', 'i')
                .replace('ô', 'o')
                .replace('û', 'u')
                .replace('ù', 'u')
                .replace('ç', 's')
                .replace('-', ' ')

            val sb = StringBuilder(normalized.length * 2)
            var i = 0
            while (i < normalized.length) {
                val two = if (i + 1 < normalized.length) normalized.substring(i, i + 2) else ""
                when (two) {
                    "ch", "sh" -> { sb.append('ش'); i += 2; continue }
                    "ou" -> { sb.append('و'); i += 2; continue }
                    "kh" -> { sb.append('خ'); i += 2; continue }
                    "gh" -> { sb.append('غ'); i += 2; continue }
                    "th" -> { sb.append('ث'); i += 2; continue }
                    "ph" -> { sb.append('ف'); i += 2; continue }
                    "dj" -> { sb.append('ج'); i += 2; continue }
                    "ai", "ei", "ey" -> { sb.append("اي"); i += 2; continue }
                }
                val ch = normalized[i]
                val next = normalized.getOrNull(i + 1)
                when (ch) {
                    'a' -> sb.append('ا')
                    'b' -> sb.append('ب')
                    'c' -> sb.append(if (next == 'e' || next == 'i' || next == 'y') 'س' else 'ك')
                    'd' -> sb.append('د')
                    'e' -> if (next != null && next != ' ') sb.append('ي')
                    'f' -> sb.append('ف')
                    'g' -> sb.append(if (next == 'e' || next == 'i') 'ج' else 'غ')
                    'h' -> sb.append('ه')
                    'i', 'y' -> sb.append('ي')
                    'j' -> sb.append('ج')
                    'k' -> sb.append('ك')
                    'l' -> sb.append('ل')
                    'm' -> sb.append('م')
                    'n' -> sb.append('ن')
                    'o', 'u', 'w' -> sb.append('و')
                    'p' -> sb.append('ب')
                    'q' -> sb.append('ك')
                    'r' -> sb.append('ر')
                    's' -> sb.append('س')
                    't' -> sb.append('ت')
                    'v' -> sb.append('ف')
                    'x' -> sb.append("كس")
                    'z' -> sb.append('ز')
                    ' ' -> sb.append(' ')
                    else -> if (ch.isDigit()) sb.append(ch)
                }
                i++
            }
            return sb.toString().replace(Regex("\\s+"), " ").trim()
        }

        fun selectSpokenStudentName(
            firstName: String,
            lastName: String,
            fullName: String,
            readNameOrder: String
        ): String {
            val fallbackSplit = StudentEntity.splitFullName(fullName)
            val first = normalizeNameForSpeech(firstName.trim().ifEmpty { fallbackSplit.first })
            val last = normalizeNameForSpeech(lastName.trim().ifEmpty { fallbackSplit.second })
            val full = normalizeNameForSpeech(fullName)
            return when (readNameOrder.uppercase(Locale.ROOT)) {
                VoiceSpeechPreferences.ORDER_FIRST_ONLY ->
                    first.ifEmpty { last }.ifEmpty { full }
                VoiceSpeechPreferences.ORDER_LAST_ONLY ->
                    last.ifEmpty { first }.ifEmpty { full }
                VoiceSpeechPreferences.ORDER_LAST_FIRST ->
                    listOf(last, first).filter { it.isNotEmpty() }.joinToString(" ").ifEmpty { full }
                else ->
                    listOf(first, last).filter { it.isNotEmpty() }.joinToString(" ").ifEmpty { full }
            }
        }

        fun resolveGreetingText(customGreeting: String, voiceLanguage: String): String {
            val trimmed = customGreeting.trim()
            if (trimmed.isNotEmpty()) return trimmed
            return if (voiceLanguage.equals("AR", ignoreCase = true)) "مرحباً" else "Marhabane"
        }

        fun resolveClosingText(
            closingEnabled: Boolean,
            customClosing: String,
            voiceLanguage: String
        ): String {
            if (!closingEnabled) return ""
            val trimmed = customClosing.trim()
            if (trimmed.isNotEmpty()) return trimmed
            return if (voiceLanguage.equals("AR", ignoreCase = true)) "بالصحة و الهنا" else "Bon appétit"
        }

        fun buildCustomGreetingTranscript(
            student: StudentEntity,
            preferences: VoiceSpeechPreferences
        ): String = buildCustomGreetingTranscript(
            firstName = student.resolvedFirstName,
            lastName = student.resolvedLastName,
            fullName = student.displayFullName,
            preferences = preferences
        )

        fun buildCustomGreetingTranscript(
            firstName: String,
            lastName: String,
            fullName: String,
            preferences: VoiceSpeechPreferences
        ): String {
            val spokenName = selectSpokenStudentName(
                firstName = firstName,
                lastName = lastName,
                fullName = fullName,
                readNameOrder = preferences.readNameOrder
            )
            if (spokenName.isEmpty()) return ""
            val greeting = resolveGreetingText(preferences.customGreeting, preferences.voiceLanguage)
            val closing = resolveClosingText(
                closingEnabled = preferences.closingEnabled,
                customClosing = preferences.customClosing,
                voiceLanguage = preferences.voiceLanguage
            )
            val separator = if (preferences.voiceLanguage.equals("AR", ignoreCase = true)) "، " else ", "
            return listOf(greeting, spokenName, closing)
                .filter { it.isNotBlank() }
                .joinToString(separator)
        }

        fun planCustomSpeechSegments(
            firstName: String,
            lastName: String,
            fullName: String,
            preferences: VoiceSpeechPreferences,
            hasArabicVoice: Boolean,
            hasFrenchVoice: Boolean
        ): List<SpeechSegment> {
            val spokenName = selectSpokenStudentName(
                firstName = firstName,
                lastName = lastName,
                fullName = fullName,
                readNameOrder = preferences.readNameOrder
            )
            if (spokenName.isEmpty()) return emptyList()

            val preferArabic = preferences.voiceLanguage.equals("AR", ignoreCase = true)
            val parts = listOf(
                resolveGreetingText(preferences.customGreeting, preferences.voiceLanguage),
                spokenName,
                resolveClosingText(
                    preferences.closingEnabled,
                    preferences.customClosing,
                    preferences.voiceLanguage
                )
            ).filter { it.isNotBlank() }

            val rawSegments = parts.mapNotNull { part ->
                val isArabicText = containsArabicScript(part)
                when {
                    isArabicText && hasArabicVoice -> SpeechSegment(part, "ar")
                    !isArabicText && hasFrenchVoice -> SpeechSegment(part, "fr")
                    !isArabicText && hasArabicVoice ->
                        SpeechSegment(transliterateLatinToArabic(part).ifBlank { part }, "ar")
                    isArabicText -> {
                        val fallbackText = if (part == "مرحباً") "Marhabane" else part
                        if (preferArabic && hasArabicVoice) SpeechSegment(part, "ar")
                        else SpeechSegment(fallbackText, "fr")
                    }
                    else -> SpeechSegment(part, "fr")
                }
            }
            if (rawSegments.isEmpty()) return emptyList()

            // Merge consecutive segments with the same language for zero-gap fluid pronunciation
            val merged = ArrayList<SpeechSegment>(rawSegments.size)
            for (seg in rawSegments) {
                val last = merged.lastOrNull()
                if (last != null && last.languageCode == seg.languageCode) {
                    val sep = if (seg.languageCode == "ar") "، " else ", "
                    merged[merged.lastIndex] = last.copy(text = "${last.text}$sep${seg.text}")
                } else {
                    merged.add(seg)
                }
            }
            return merged
        }

        fun planSpeechSegments(
            studentFullName: String,
            preferredLanguage: String,
            hasArabicVoice: Boolean,
            hasFrenchVoice: Boolean
        ): List<SpeechSegment> {
            val cleanName = normalizeNameForSpeech(studentFullName)
            if (cleanName.isEmpty()) return emptyList()

            val preferArabicGreeting = preferredLanguage.equals("AR", ignoreCase = true)
            val greetingLang = if (preferArabicGreeting && hasArabicVoice) "ar" else "fr"
            val nameIsArabic = containsArabicScript(cleanName)

            val resolvedName: String
            val nameLang: String
            when {
                nameIsArabic && hasArabicVoice -> {
                    resolvedName = cleanName
                    nameLang = "ar"
                }
                !nameIsArabic && hasFrenchVoice -> {
                    resolvedName = cleanName
                    nameLang = "fr"
                }
                !nameIsArabic && hasArabicVoice -> {
                    resolvedName = transliterateLatinToArabic(cleanName).ifBlank { cleanName }
                    nameLang = "ar"
                }
                nameIsArabic -> {
                    resolvedName = cleanName
                    nameLang = "ar"
                }
                else -> {
                    resolvedName = cleanName
                    nameLang = "fr"
                }
            }

            return if (greetingLang == nameLang) {
                val combined = if (greetingLang == "ar") {
                    "مرحباً، $resolvedName"
                } else {
                    "Marhabane, $resolvedName"
                }
                listOf(SpeechSegment(text = combined, languageCode = greetingLang))
            } else {
                val greetingOnly = if (greetingLang == "ar") "مرحباً" else "Marhabane,"
                listOf(
                    SpeechSegment(text = greetingOnly, languageCode = greetingLang),
                    SpeechSegment(text = resolvedName, languageCode = nameLang)
                )
            }
        }

        fun openArabicVoiceInstall(context: Context) {
            val googleInstall = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                .setPackage(GOOGLE_TTS_PACKAGE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val genericInstall = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val opened = runCatching { context.startActivity(googleInstall) }.isSuccess ||
                runCatching { context.startActivity(genericInstall) }.isSuccess
            if (!opened) {
                openTtsSettings(context)
            }
        }

        fun openTtsSettings(context: Context) {
            val ttsSettings = Intent("com.android.settings.TTS_SETTINGS")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val installData = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val fallback = Intent(Settings.ACTION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val opened = runCatching { context.startActivity(ttsSettings) }.isSuccess ||
                runCatching { context.startActivity(installData) }.isSuccess
            if (!opened) {
                runCatching { context.startActivity(fallback) }
            }
        }
    }
}
