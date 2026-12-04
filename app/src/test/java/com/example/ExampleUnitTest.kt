package com.example

import androidx.compose.ui.unit.dp
import com.example.cast.TvCastEvent
import com.example.cast.TvCastHttpServer
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.security.ArchiveInspectionResult
import com.example.data.security.BiometricCryptoManager
import com.example.data.security.BiometricKeyProvider
import com.example.data.security.EncryptedArchivePayload
import com.example.data.security.EncryptedBackupEnvelope
import com.example.data.security.ExportedStudentProfile
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.FrenchStrings
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.localizedMessage
import com.example.ui.i18n.localizedTvTexts
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.ScreenWidthClass
import com.example.vision.FaceQualityStatus
import com.example.vision.FaceRecognitionEngine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

private class InMemoryTestKeyProvider : BiometricKeyProvider {
    private val key: SecretKey = SecretKeySpec(ByteArray(32) { i -> (i * 7 + 3).toByte() }, "AES")
    override fun getOrCreateMasterKey(): SecretKey = key
}

class ExampleUnitTest {

    private fun buildTestCryptoAndEngine(): Pair<BiometricCryptoManager, FaceRecognitionEngine> {
        val crypto = BiometricCryptoManager(InMemoryTestKeyProvider())
        val engine = FaceRecognitionEngine(crypto)
        return crypto to engine
    }

    private fun sampleEmbedding(seed: Int): FloatArray {
        val vec = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION) { idx ->
            if (idx == seed % FaceRecognitionEngine.EMBEDDING_DIMENSION) 1f else 0.02f * ((idx + seed) % 5)
        }
        return vec
    }

    @Test
    fun encryptedEmbedding_roundtripAndUniqueCiphertextPerEncryption() {
        val (crypto, _) = buildTestCryptoAndEngine()
        val vec = sampleEmbedding(3)

        val enc1 = crypto.encryptEmbedding(vec)
        val enc2 = crypto.encryptEmbedding(vec)

        assertTrue(enc1.startsWith("KS1:"))
        assertNotEquals("Each AES-GCM encryption must generate a distinct IV", enc1, enc2)

        val dec1 = crypto.decryptEmbedding(enc1)
        val dec2 = crypto.decryptEmbedding(enc2)
        assertNotNull(dec1)
        assertNotNull(dec2)
        assertArrayEquals(vec, dec1!!, 1e-5f)
        assertArrayEquals(vec, dec2!!, 1e-5f)
    }

    @Test
    fun faceRecognitionEngine_matchesClosestEncryptedStudentAboveThreshold() {
        val (crypto, engine) = buildTestCryptoAndEngine()
        val vecA = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[0] = 1f }
        val vecB = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[1] = 1f }

        val students = listOf(
            StudentEntity(
                id = 1,
                fullName = "Inès Benali",
                className = "CP A",
                badgeCode = "HORIZON-001",
                encryptedFaceEmbedding = crypto.encryptEmbedding(vecA),
                embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                biometricConsent = true
            ),
            StudentEntity(
                id = 2,
                fullName = "Yanis Bouchareb",
                className = "CP A",
                badgeCode = "HORIZON-002",
                encryptedFaceEmbedding = crypto.encryptEmbedding(vecB),
                embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                biometricConsent = true
            )
        )

        val probeNearA = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply {
            this[0] = 0.98f
            this[1] = 0.05f
        }
        val match = engine.findBestMatch(probeNearA, students, 0.72f)
        assertNotNull(match)
        assertEquals("Inès Benali", match?.student?.fullName)

        val unknownProbe = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[25] = 1f }
        val noMatch = engine.findBestMatch(unknownProbe, students, 0.72f)
        assertNull(noMatch)
    }

    @Test
    fun faceRecognitionEngine_respectsConsentActiveStatusAndModelVersion() {
        val (crypto, engine) = buildTestCryptoAndEngine()
        val vec = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[0] = 1f }

        val students = listOf(
            StudentEntity(
                id = 1,
                fullName = "Élève Sans Consentement",
                className = "CP A",
                badgeCode = "HORIZON-010",
                encryptedFaceEmbedding = crypto.encryptEmbedding(vec),
                embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                biometricConsent = false
            ),
            StudentEntity(
                id = 2,
                fullName = "Élève Inactif",
                className = "CP A",
                badgeCode = "HORIZON-011",
                encryptedFaceEmbedding = crypto.encryptEmbedding(vec),
                embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                isActive = false,
                biometricConsent = true
            ),
            StudentEntity(
                id = 3,
                fullName = "Ancien Modèle",
                className = "CP A",
                badgeCode = "HORIZON-012",
                encryptedFaceEmbedding = crypto.encryptEmbedding(vec),
                embeddingModelVersion = "legacy-v0",
                embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                biometricConsent = true
            )
        )

        val match = engine.findBestMatch(vec, students, 0.72f)
        assertNull(match)
    }

    @Test
    fun encryptedArchive_exportImportRoundtripAndZeroPhotos() {
        val (crypto, _) = buildTestCryptoAndEngine()
        val vec = sampleEmbedding(7).toList()

        val payload = EncryptedArchivePayload(
            exportedAtMillis = 1_796_290_000_000L,
            includesAttendanceHistory = false,
            modelVersion = FaceRecognitionEngine.MODEL_VERSION,
            embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
            classes = listOf(SchoolClassEntity(id = 1, name = "CP A", level = "CP", teacherName = "Mme Laurent", colorHex = 0xFF3B82F6L)),
            students = listOf(
                ExportedStudentProfile(
                    studentUid = "uid-ines-001",
                    fullName = "Inès Benali",
                    className = "CP A",
                    gender = "F",
                    isActive = true,
                    avatarColorHex = 0xFF5E4CE6L,
                    badgeCode = "HORIZON-001",
                    biometricConsent = true,
                    embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                    embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                    faceVector = vec,
                    faceEnrolledAt = 1_796_290_000_000L
                )
            ),
            attendance = emptyList()
        )

        val archiveText = crypto.encryptArchive(payload, "Horizon2026!")
        assertFalse("Archive must be encrypted and not contain plaintext student names", archiveText.contains("Inès Benali"))

        val validResult = crypto.decryptAndVerifyArchive(archiveText, "Horizon2026!")
        assertTrue(validResult is ArchiveInspectionResult.Valid)
        val valid = validResult as ArchiveInspectionResult.Valid
        assertEquals(1, valid.facialProfileCount)
        assertEquals("uid-ines-001", valid.payload.students.first().studentUid)
        assertEquals(FaceRecognitionEngine.EMBEDDING_DIMENSION, valid.payload.students.first().faceVector?.size)
    }

    @Test
    fun encryptedArchive_rejectsWrongPasswordTamperingAndIncompatibleModels() {
        val (crypto, _) = buildTestCryptoAndEngine()
        val vec = sampleEmbedding(2).toList()

        val validPayload = EncryptedArchivePayload(
            exportedAtMillis = 1_796_290_000_000L,
            includesAttendanceHistory = false,
            modelVersion = FaceRecognitionEngine.MODEL_VERSION,
            embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
            classes = emptyList(),
            students = listOf(
                ExportedStudentProfile(
                    studentUid = "uid-1",
                    fullName = "Sara Khelifi",
                    className = "CP B",
                    gender = "F",
                    isActive = true,
                    avatarColorHex = 0xFFEC4899L,
                    badgeCode = "HORIZON-003",
                    biometricConsent = true,
                    embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
                    embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                    faceVector = vec
                )
            ),
            attendance = emptyList()
        )

        val archiveText = crypto.encryptArchive(validPayload, "MotDePasseValide")

        // 1. Wrong password
        val wrongPwd = crypto.decryptAndVerifyArchive(archiveText, "MauvaisMotDePasse")
        assertTrue(wrongPwd is ArchiveInspectionResult.CorruptedOrWrongPassword)

        // 2. Tampered ciphertext / HMAC rejection
        val envelope = Json { ignoreUnknownKeys = true }.decodeFromString<EncryptedBackupEnvelope>(archiveText)
        val tamperedCipher = envelope.ciphertextBase64.replaceFirstChar {
            if (it == 'A') 'B' else 'A'
        }
        val tamperedJson = Json.encodeToString(envelope.copy(ciphertextBase64 = tamperedCipher))
        val tamperedRes = crypto.decryptAndVerifyArchive(tamperedJson, "MotDePasseValide")
        assertTrue(tamperedRes is ArchiveInspectionResult.CorruptedOrWrongPassword)

        // 3. Incompatible model version
        val oldModelPayload = validPayload.copy(modelVersion = "horizon-face-v0")
        val oldModelArchive = crypto.encryptArchive(oldModelPayload, "MotDePasseValide")
        val oldModelRes = crypto.decryptAndVerifyArchive(oldModelArchive, "MotDePasseValide")
        assertTrue(oldModelRes is ArchiveInspectionResult.IncompatibleModel)

        // 4. Incompatible embedding dimension
        val badDimPayload = validPayload.copy(embeddingDimension = 128)
        val badDimArchive = crypto.encryptArchive(badDimPayload, "MotDePasseValide")
        val badDimRes = crypto.decryptAndVerifyArchive(badDimArchive, "MotDePasseValide")
        assertTrue(badDimRes is ArchiveInspectionResult.IncompatibleDimensions)

        // 5. Invalid format
        val invalidRes = crypto.decryptAndVerifyArchive("{not valid archive}", "MotDePasseValide")
        assertTrue(invalidRes is ArchiveInspectionResult.InvalidFormat)
    }

    @Test
    fun tvCastEvent_serializesExpectedOverlayStatesSafely() {
        val json = Json { ignoreUnknownKeys = true }

        val accepted = TvCastEvent(
            type = "ACCEPTED",
            displayName = "Inès Benali",
            className = "CP A",
            gender = "F",
            timeFormatted = "12:10",
            presentCount = 12,
            remainingCount = 8
        )
        val decodedAccepted = json.decodeFromString<TvCastEvent>(json.encodeToString(accepted))
        assertEquals("ACCEPTED", decodedAccepted.type)
        assertEquals("Inès Benali", decodedAccepted.displayName)

        val unknown = TvCastEvent(type = "UNKNOWN", displayName = "", className = "")
        val decodedUnknown = json.decodeFromString<TvCastEvent>(json.encodeToString(unknown))
        assertEquals("UNKNOWN", decodedUnknown.type)
        assertEquals("", decodedUnknown.displayName)
        assertEquals("", decodedUnknown.className)
    }

    @Test
    fun responsiveBreakpoints_classifyPhonesTabletsAndDesktopsAccurately() {
        // Small, standard, and large phones -> COMPACT (< 600.dp)
        listOf(320.dp, 360.dp, 375.dp, 412.dp, 430.dp, 599.dp).forEach { width ->
            assertEquals("Expected COMPACT for $width", ScreenWidthClass.COMPACT, HorizonBreakpoints.classifyWidth(width))
            assertTrue("Expected phone width for $width", HorizonBreakpoints.isPhoneWidth(width))
        }

        // Tablets -> MEDIUM (600.dp .. 1023.dp)
        listOf(600.dp, 720.dp, 800.dp, 960.dp, 1023.dp).forEach { width ->
            assertEquals("Expected MEDIUM for $width", ScreenWidthClass.MEDIUM, HorizonBreakpoints.classifyWidth(width))
            assertFalse("Tablet width $width must preserve tablet layout", HorizonBreakpoints.isPhoneWidth(width))
        }

        // Large tablets / desktop -> EXPANDED (>= 1024.dp)
        listOf(1024.dp, 1280.dp, 1440.dp).forEach { width ->
            assertEquals("Expected EXPANDED for $width", ScreenWidthClass.EXPANDED, HorizonBreakpoints.classifyWidth(width))
            assertFalse("Desktop width $width must preserve wide layout", HorizonBreakpoints.isPhoneWidth(width))
        }
    }

    @Test
    fun i18n_arabicFrenchEnglishTablesAreCompleteAndDistinct() {
        assertEquals(FrenchStrings, stringsForLanguage("FR"))
        assertEquals(ArabicStrings, stringsForLanguage("AR"))
        assertEquals(ArabicStrings, stringsForLanguage("ar"))
        assertEquals(EnglishStrings, stringsForLanguage("EN"))

        val getters = HorizonStrings::class.java.methods.filter {
            it.parameterCount == 0 && it.returnType == String::class.java && it.name.startsWith("get")
        }
        assertTrue("Expected extensive HorizonStrings getters", getters.size >= 150)

        getters.forEach { getter ->
            val frVal = getter.invoke(FrenchStrings) as String
            val arVal = getter.invoke(ArabicStrings) as String
            val enVal = getter.invoke(EnglishStrings) as String
            assertTrue("French getter ${getter.name} must not be blank", frVal.isNotBlank())
            assertTrue("Arabic getter ${getter.name} must not be blank", arVal.isNotBlank())
            assertTrue("English getter ${getter.name} must not be blank", enVal.isNotBlank())
            if (getter.name !in setOf("getTvButtonLabel", "getCsvButton", "getCastGoogleCastLabel")) {
                assertNotEquals(
                    "Arabic getter ${getter.name} should be translated from French ($frVal)",
                    frVal,
                    arVal
                )
            }
        }

        FaceQualityStatus.entries.forEach { status ->
            assertTrue(status.localizedMessage(ArabicStrings).isNotBlank())
            assertTrue(status.localizedMessage(FrenchStrings).isNotBlank())
            assertTrue(status.localizedMessage(EnglishStrings).isNotBlank())
        }
    }

    @Test
    fun i18n_tvTextsTranslateDefaultsAndPreserveCustomizations() {
        val (arW, arS, arF) = localizedTvTexts(
            rawWelcome = FrenchStrings.tvDefaultWelcome,
            rawSubtitle = FrenchStrings.tvDefaultSubtitle,
            rawFooter = FrenchStrings.tvDefaultFooter,
            strings = ArabicStrings
        )
        assertEquals(ArabicStrings.tvDefaultWelcome, arW)
        assertEquals(ArabicStrings.tvDefaultSubtitle, arS)
        assertEquals(ArabicStrings.tvDefaultFooter, arF)

        val (customW, customS, customF) = localizedTvTexts(
            rawWelcome = "Bon appétit",
            rawSubtitle = FrenchStrings.tvDefaultSubtitle,
            rawFooter = "Menu spécial",
            strings = ArabicStrings
        )
        assertEquals("Bon appétit", customW)
        assertEquals(ArabicStrings.tvDefaultSubtitle, customS)
        assertEquals("Menu spécial", customF)
    }

    @Test
    fun studentEntity_profilePhotoUriDefaultsToNullAndUpdatesCleanly() {
        val student = StudentEntity(
            fullName = "Inès Benali",
            className = "CP A",
            badgeCode = "HORIZON-001"
        )
        assertNull(student.profilePhotoUri)

        val withPhoto = student.copy(profilePhotoUri = "/data/user/0/app/files/profile_photos/photo_1.jpg")
        assertEquals("/data/user/0/app/files/profile_photos/photo_1.jpg", withPhoto.profilePhotoUri)
    }

    @Test
    fun tvCastHttpServer_servesVersionedJpegWithCorsAndStatus() {
        val server = TvCastHttpServer()
        try {
            val port = server.ensureStarted()
            assertTrue("Expected bound port > 0", port > 0)
            assertTrue(server.isRunning)

            // Before a frame is pushed, server responds 503 Service Unavailable cleanly
            val preFrameConn = (java.net.URL("http://127.0.0.1:$port/horizon-tv-0.jpg").openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(503, preFrameConn.responseCode)
            preFrameConn.disconnect()

            val fakeJpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 1, 2, 3, 4)
            val version = server.updateFrame(fakeJpeg)
            val url = java.net.URL(server.buildFrameUrl("127.0.0.1", version))

            val getConn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(200, getConn.responseCode)
            assertEquals("image/jpeg", getConn.contentType)
            assertEquals("*", getConn.getHeaderField("Access-Control-Allow-Origin"))
            val body = getConn.inputStream.use { it.readBytes() }
            assertArrayEquals(fakeJpeg, body)
            getConn.disconnect()

            val headConn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(200, headConn.responseCode)
            assertEquals("image/jpeg", headConn.contentType)
            headConn.disconnect()

            val optionsConn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "OPTIONS"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(204, optionsConn.responseCode)
            assertEquals("*", optionsConn.getHeaderField("Access-Control-Allow-Origin"))
            optionsConn.disconnect()

            val statusConn = (java.net.URL("http://127.0.0.1:$port/status").openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(200, statusConn.responseCode)
            val statusJson = statusConn.inputStream.bufferedReader().use { it.readText() }
            assertTrue(statusJson.contains("\"version\":$version"))
            statusConn.disconnect()
        } finally {
            server.stop()
            assertFalse(server.isRunning)
        }
    }

    @Test
    fun tvDisplaySnapshot_andCastEventPreserveProfilePhotoAndLanguage() {
        val json = Json { ignoreUnknownKeys = true }
        val ev = TvCastEvent(
            type = "ACCEPTED",
            displayName = "إيناس بن علي",
            className = "CP A",
            gender = "F",
            timeFormatted = "12:35",
            presentCount = 15,
            remainingCount = 5,
            profilePhotoUri = "/data/user/0/app/files/profile_photos/p1.jpg"
        )
        val decoded = json.decodeFromString<TvCastEvent>(json.encodeToString(ev))
        assertEquals("/data/user/0/app/files/profile_photos/p1.jpg", decoded.profilePhotoUri)

        val snapshot = com.example.cast.TvDisplaySnapshot(
            languageCode = "AR",
            schoolName = "متوسطة الإخوة قنيني",
            presentCount = 15,
            remainingCount = 5,
            latestStudentName = decoded.displayName,
            latestStudentPhotoUri = decoded.profilePhotoUri,
            activeEvent = decoded
        )
        assertEquals("AR", snapshot.languageCode)
        assertEquals("متوسطة الإخوة قنيني", snapshot.schoolName)
        assertEquals(decoded, snapshot.activeEvent)
    }

    @Test
    fun voiceAssistantPlayer_buildsExactMarhabanGreetingInFrenchAndArabic() {
        assertEquals(
            "Marhaban Yanis Bouchareb",
            com.example.vision.VoiceAssistantPlayer.buildGreetingPhrase("  Yanis Bouchareb  ", "FR")
        )
        assertEquals(
            "مرحباً إيناس بن علي",
            com.example.vision.VoiceAssistantPlayer.buildGreetingPhrase("إيناس بن علي", "AR")
        )
    }

    @Test
    fun appSettings_defaultsStartWithCleanSchoolSetupAndVoiceEnabled() {
        val defaults = com.example.data.local.AppSettings()
        assertEquals("", defaults.schoolName)
        assertFalse(defaults.schoolSetupCompleted)
        assertTrue(defaults.voiceAssistantEnabled)
        assertEquals("FR", defaults.voiceAssistantLanguage)
    }

    @Test
    fun tvCastHttpServer_servesMjpegLiveStreamWithBoundaryAndJpegChunk() {
        val server = TvCastHttpServer()
        try {
            server.ensureStarted()
            val fakeJpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 11, 22, 33, 44)
            server.updateFrame(fakeJpeg)

            val streamUrl = java.net.URL(server.buildLiveStreamUrl("127.0.0.1"))
            val conn = (streamUrl.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(200, conn.responseCode)
            assertEquals(
                "multipart/x-mixed-replace; boundary=${TvCastHttpServer.MJPEG_BOUNDARY}",
                conn.contentType
            )

            val buf = ByteArray(512)
            val bytesRead = conn.inputStream.use { it.read(buf) }
            assertTrue("Expected multipart JPEG chunk bytes", bytesRead > 0)
            val payloadStr = String(buf, 0, bytesRead, Charsets.US_ASCII)
            assertTrue(payloadStr.contains("--${TvCastHttpServer.MJPEG_BOUNDARY}"))
            assertTrue(payloadStr.contains("Content-Type: image/jpeg"))
            assertTrue(payloadStr.contains("Content-Length: ${fakeJpeg.size}"))
            conn.disconnect()
        } finally {
            server.stop()
        }
    }

    @Test
    fun soundFeedbackPlayer_synthesizesDistinctNonClippingChimesWithSmoothTails() {
        val accepted = com.example.vision.SoundFeedbackPlayer.buildAcceptedChimeSamples()
        val already = com.example.vision.SoundFeedbackPlayer.buildAlreadyCheckedInSamples()
        val unknown = com.example.vision.SoundFeedbackPlayer.buildUnknownAlertSamples()

        assertEquals((com.example.vision.SoundFeedbackPlayer.SAMPLE_RATE * 480) / 1000, accepted.size)
        assertEquals((com.example.vision.SoundFeedbackPlayer.SAMPLE_RATE * 280) / 1000, already.size)
        assertEquals((com.example.vision.SoundFeedbackPlayer.SAMPLE_RATE * 370) / 1000, unknown.size)

        listOf(accepted, already, unknown).forEach { samples ->
            val maxAbs = samples.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Expected audible non-silent PCM buffer", maxAbs > 2_000)
            assertTrue("Expected safe non-clipping headroom", maxAbs <= (Short.MAX_VALUE * 0.5).toInt())
            assertEquals("Expected zero-click ending on final sample", 0, samples.last().toInt())
        }

        // Verify buffers have distinct acoustic energy/profiles
        assertFalse(accepted.contentEquals(already))
        assertFalse(already.contentEquals(unknown))
        assertFalse(accepted.contentEquals(unknown))
    }

    @Test
    fun voiceAssistantPlayer_normalizesNamesAndPlansScriptAwareSpeechSegments() {
        assertEquals(
            "Yassine Benali",
            com.example.vision.VoiceAssistantPlayer.normalizeNameForSpeech("  YASSINE_BENALI  ")
        )
        assertEquals(
            "Jean-Luc Martin",
            com.example.vision.VoiceAssistantPlayer.normalizeNameForSpeech("JEAN-LUC MARTIN")
        )

        // French greeting + Latin name -> single fluent phonetic utterance
        val frLatin = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "YASSINE BENALI",
            preferredLanguage = "FR",
            hasArabicVoice = true,
            hasFrenchVoice = true
        )
        assertEquals(1, frLatin.size)
        assertEquals("fr", frLatin[0].languageCode)
        assertEquals("Marhabane, Yassine Benali", frLatin[0].text)

        // Arabic greeting + Arabic name -> single crisp Arabic utterance
        val arArabic = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "إيناس بن علي",
            preferredLanguage = "AR",
            hasArabicVoice = true,
            hasFrenchVoice = true
        )
        assertEquals(1, arArabic.size)
        assertEquals("ar", arArabic[0].languageCode)
        assertEquals("مرحباً، إيناس بن علي", arArabic[0].text)

        // Mixed-script: French greeting + Arabic student name -> switches voice per segment
        val frArabicName = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "إيناس بن علي",
            preferredLanguage = "FR",
            hasArabicVoice = true,
            hasFrenchVoice = true
        )
        assertEquals(2, frArabicName.size)
        assertEquals("fr", frArabicName[0].languageCode)
        assertEquals("Marhabane,", frArabicName[0].text)
        assertEquals("ar", frArabicName[1].languageCode)
        assertEquals("إيناس بن علي", frArabicName[1].text)

        // Mixed-script: Arabic greeting + Latin student name -> splits cleanly to dedicated FR engine
        val arLatinName = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "Inès Benali",
            preferredLanguage = "AR",
            hasArabicVoice = true,
            hasFrenchVoice = true
        )
        assertEquals(2, arLatinName.size)
        assertEquals("ar", arLatinName[0].languageCode)
        assertEquals("مرحباً", arLatinName[0].text)
        assertEquals("fr", arLatinName[1].languageCode)
        assertEquals("Inès Benali", arLatinName[1].text)

        // Arabic-only device: phonetic Latin -> Arabic transliteration avoids letter-by-letter spelling
        val transliterated = com.example.vision.VoiceAssistantPlayer.transliterateLatinToArabic("Yanis Bouchareb")
        assertTrue(com.example.vision.VoiceAssistantPlayer.containsArabicScript(transliterated))
        val arOnlyLatinName = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "Yanis Bouchareb",
            preferredLanguage = "AR",
            hasArabicVoice = true,
            hasFrenchVoice = false
        )
        assertEquals(1, arOnlyLatinName.size)
        assertEquals("ar", arOnlyLatinName[0].languageCode)
        assertTrue(arOnlyLatinName[0].text.startsWith("مرحباً، "))

        // Fallback when Arabic voice is absent on device
        val arMissingFallback = com.example.vision.VoiceAssistantPlayer.planSpeechSegments(
            studentFullName = "Inès Benali",
            preferredLanguage = "AR",
            hasArabicVoice = false,
            hasFrenchVoice = true
        )
        assertEquals(1, arMissingFallback.size)
        assertEquals("fr", arMissingFallback[0].languageCode)
        assertEquals("Marhabane, Inès Benali", arMissingFallback[0].text)

        // Engine ranking prioritizes Google Speech Services first for high-quality neural voices
        val rankedEngines = com.example.vision.VoiceAssistantPlayer.buildPreferredEngineOrder(
            installedEngines = listOf(
                "com.example.other",
                com.example.vision.VoiceAssistantPlayer.SAMSUNG_TTS_PACKAGE,
                com.example.vision.VoiceAssistantPlayer.GOOGLE_TTS_PACKAGE
            ),
            defaultEngine = "com.example.other"
        )
        assertEquals(
            listOf(
                com.example.vision.VoiceAssistantPlayer.GOOGLE_TTS_PACKAGE,
                com.example.vision.VoiceAssistantPlayer.SAMSUNG_TTS_PACKAGE,
                "com.example.other"
            ),
            rankedEngines
        )
    }

    @Test
    fun geminiNeuralTtsEngine_buildsTranscriptsAndWrapsPcmIntoValidWav() {
        val arPair = com.example.vision.GeminiNeuralTtsEngine.buildTranscriptAndStyle("  إيناس بن علي ", "AR")
        assertNotNull(arPair)
        assertEquals("مرحباً، إيناس بن علي", arPair!!.first)
        assertTrue(arPair.second.contains("Arabic"))

        val frPair = com.example.vision.GeminiNeuralTtsEngine.buildTranscriptAndStyle("YASSINE_BENALI", "FR")
        assertNotNull(frPair)
        assertEquals("Marhabane, Yassine Benali", frPair!!.first)
        assertTrue(frPair.second.contains("French"))

        // Headerless raw PCM must be wrapped in a 44-byte RIFF/WAVE header
        val rawPcm = ByteArray(100) { (it % 127).toByte() }
        val wavWrapped = com.example.vision.GeminiNeuralTtsEngine.ensureWavBytes(rawPcm, "audio/l16")
        assertEquals(144, wavWrapped.size)
        assertEquals("RIFF", String(wavWrapped, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wavWrapped, 8, 4, Charsets.US_ASCII))

        // Already-valid WAV payload must be preserved verbatim
        val passThrough = com.example.vision.GeminiNeuralTtsEngine.ensureWavBytes(wavWrapped, "audio/wav")
        assertArrayEquals(wavWrapped, passThrough)
    }

    @Test
    fun tvCastManager_selectsWelcomeSnapshotWhenCameraOffAndTracksVisualChanges() {
        assertEquals(
            com.example.cast.CastMediaMode.STATIC_WELCOME_SNAPSHOT,
            com.example.cast.TvCastManager.desiredCastMediaMode(isCameraLiveStreaming = false)
        )
        assertEquals(
            com.example.cast.CastMediaMode.STATIC_WELCOME_SNAPSHOT,
            com.example.cast.TvCastManager.desiredCastMediaMode(isCameraLiveStreaming = true)
        )

        val base = com.example.cast.TvDisplaySnapshot(
            schoolName = "École Horizon",
            languageCode = "FR",
            currentTime = "12:05",
            presentCount = 10,
            remainingCount = 5
        )
        assertEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base.copy())
        )
        assertNotEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base.copy(currentTime = "12:06"))
        )
        assertNotEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(base.copy(presentCount = 11))
        )

        val json = Json { ignoreUnknownKeys = true }
        val statusEvent = TvCastEvent(
            type = "STREAM_STATUS",
            presentCount = 10,
            remainingCount = 5,
            liveStreamUrl = null,
            schoolName = "École Horizon"
        )
        val roundTrip = json.decodeFromString<TvCastEvent>(json.encodeToString(statusEvent))
        assertEquals("STREAM_STATUS", roundTrip.type)
        assertNull(roundTrip.liveStreamUrl)
        assertEquals("École Horizon", roundTrip.schoolName)
    }

    @Test
    fun dualDatabaseStorage_encodesAndDecodesFloatVectorsCleanly() {
        val original = sampleEmbedding(11)
        val blob = com.example.data.local.DualDatabaseStorage.encodeFloatArrayToBlob(original)
        assertEquals(original.size * Float.SIZE_BYTES, blob.size)
        val decodedBlob = com.example.data.local.DualDatabaseStorage.decodeBlobToFloatArray(blob)
        assertNotNull(decodedBlob)
        assertArrayEquals(original, decodedBlob!!, 1e-6f)

        val jsonText = com.example.data.local.DualDatabaseStorage.encodeFloatArrayToJson(original)
        assertTrue(jsonText.startsWith("["))
        assertTrue(jsonText.endsWith("]"))
        val decodedJson = com.example.data.local.DualDatabaseStorage.decodeJsonToFloatArray(jsonText)
        assertNotNull(decodedJson)
        assertArrayEquals(original, decodedJson!!, 1e-5f)

        assertNull(com.example.data.local.DualDatabaseStorage.decodeBlobToFloatArray(byteArrayOf(1, 2, 3)))
        assertNull(com.example.data.local.DualDatabaseStorage.decodeJsonToFloatArray("invalid"))
        assertEquals("ecole", com.example.data.local.DualDatabaseStorage.SUBFOLDER_NAME)
        assertEquals("database.db", com.example.data.local.DualDatabaseStorage.DATABASE_FILE_NAME)
        assertEquals("visages.db", com.example.data.local.DualDatabaseStorage.VISAGES_FILE_NAME)

        val emptyInspection = com.example.data.local.DualDbUploadInspection()
        assertFalse(emptyInspection.hasAnyValidDb)
        assertEquals(0, emptyInspection.studentsCount)
        assertEquals(0, emptyInspection.faceVectorsCount)

        val populatedInspection = com.example.data.local.DualDbUploadInspection(
            schoolFileName = "database.db",
            parsedSchool = com.example.data.local.ParsedSchoolDb(
                classes = listOf(SchoolClassEntity(id = 1, name = "CP A", level = "CP", teacherName = "Mme A", colorHex = 0xFF3B82F6L)),
                students = listOf(StudentEntity(id = 1, fullName = "Inès Benali", className = "CP A", badgeCode = "HORIZON-001")),
                attendance = emptyList()
            ),
            facesFileName = "visages.db",
            parsedFaces = com.example.data.local.ParsedFacesDb(
                vectors = listOf(
                    com.example.data.local.DecodedFaceVectorRecord(
                        studentUid = "uid-1",
                        studentId = 1,
                        fullName = "Inès Benali",
                        className = "CP A",
                        badgeCode = "HORIZON-001",
                        biometricConsent = true,
                        modelVersion = FaceRecognitionEngine.MODEL_VERSION,
                        embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
                        vector = original,
                        faceEnrolledAt = 1_796_290_000_000L
                    )
                ),
                skippedIncompatibleCount = 0
            )
        )
        assertTrue(populatedInspection.hasSchoolDb)
        assertTrue(populatedInspection.hasFacesDb)
        assertTrue(populatedInspection.hasAnyValidDb)
        assertEquals(1, populatedInspection.classesCount)
        assertEquals(1, populatedInspection.studentsCount)
        assertEquals(1, populatedInspection.faceVectorsCount)
    }

    @Test
    fun studentEntity_splitsAndComposesFirstAndLastNamesCleanly() {
        val explicit = StudentEntity(
            firstName = "Inès",
            lastName = "Benali",
            fullName = "Inès Benali",
            className = "CP A",
            badgeCode = "HORIZON-001"
        )
        assertEquals("Inès", explicit.resolvedFirstName)
        assertEquals("Benali", explicit.resolvedLastName)
        assertEquals("Inès Benali", explicit.displayFullName)

        // Legacy entity with only fullName falls back transparently
        val legacy = StudentEntity(
            fullName = "  Yanis   Bouchareb ",
            className = "CE1 B",
            badgeCode = "HORIZON-002"
        )
        assertEquals("Yanis", legacy.resolvedFirstName)
        assertEquals("Bouchareb", legacy.resolvedLastName)
        assertEquals("Yanis Bouchareb", legacy.displayFullName)

        assertEquals(
            "Sara Khelifi",
            StudentEntity.composeFullName(" Sara ", " Khelifi ")
        )
        assertEquals("Amine" to "Mansouri", StudentEntity.splitFullName("Amine Mansouri"))
        assertEquals("Lina" to "", StudentEntity.splitFullName("Lina"))
    }

    @Test
    fun voiceAssistant_customizesNameOrderGreetingAndClosingAcrossLanguages() {
        val stu = StudentEntity(
            firstName = "Inès",
            lastName = "Benali",
            fullName = "Inès Benali",
            className = "CP A",
            badgeCode = "HORIZON-001"
        )

        val firstOnlyFr = com.example.vision.VoiceSpeechPreferences(
            voiceLanguage = "FR",
            readNameOrder = com.example.vision.VoiceSpeechPreferences.ORDER_FIRST_ONLY,
            customGreeting = "",
            closingEnabled = false
        )
        assertEquals(
            "Marhabane, Inès",
            com.example.vision.VoiceAssistantPlayer.buildCustomGreetingTranscript(stu, firstOnlyFr)
        )

        val lastOnlyCustomFr = com.example.vision.VoiceSpeechPreferences(
            voiceLanguage = "FR",
            readNameOrder = com.example.vision.VoiceSpeechPreferences.ORDER_LAST_ONLY,
            customGreeting = "Bonjour",
            closingEnabled = true,
            customClosing = "Bon appétit"
        )
        assertEquals(
            "Bonjour, Benali, Bon appétit",
            com.example.vision.VoiceAssistantPlayer.buildCustomGreetingTranscript(stu, lastOnlyCustomFr)
        )

        val lastFirstAr = com.example.vision.VoiceSpeechPreferences(
            voiceLanguage = "AR",
            readNameOrder = com.example.vision.VoiceSpeechPreferences.ORDER_LAST_FIRST,
            customGreeting = "السلام عليكم",
            closingEnabled = true,
            customClosing = ""
        )
        val arStu = StudentEntity(
            firstName = "إيناس",
            lastName = "بن علي",
            fullName = "إيناس بن علي",
            className = "CP A",
            badgeCode = "HORIZON-010"
        )
        assertEquals(
            "السلام عليكم، بن علي إيناس، بالصحة و الهنا",
            com.example.vision.VoiceAssistantPlayer.buildCustomGreetingTranscript(arStu, lastFirstAr)
        )

        val arSegments = com.example.vision.VoiceAssistantPlayer.planCustomSpeechSegments(
            firstName = arStu.resolvedFirstName,
            lastName = arStu.resolvedLastName,
            fullName = arStu.displayFullName,
            preferences = lastFirstAr,
            hasArabicVoice = true,
            hasFrenchVoice = true
        )
        assertEquals(1, arSegments.size)
        assertEquals("ar", arSegments[0].languageCode)
        assertEquals("السلام عليكم، بن علي إيناس، بالصحة و الهنا", arSegments[0].text)

        val fromSettings = com.example.vision.VoiceSpeechPreferences.fromSettings(
            com.example.data.local.AppSettings(
                voiceAssistantLanguage = "FR",
                voiceReadNameOrder = com.example.vision.VoiceSpeechPreferences.ORDER_FIRST_ONLY,
                voiceCustomGreeting = "Bienvenue",
                voiceClosingEnabled = true,
                voiceCustomClosing = "Bon appétit"
            )
        )
        assertEquals("Bienvenue, Inès, Bon appétit", com.example.vision.VoiceAssistantPlayer.buildCustomGreetingTranscript(stu, fromSettings))
    }

    @Test
    fun studentPhotoMemoryCache_resolvesKeysAndEncodesSyncPayloadsWithoutLiveCheckInBloat() {
        assertEquals(256, com.example.cast.StudentPhotoMemoryCache.TARGET_AVATAR_PX)
        assertEquals(1280, com.example.cast.TvFrameRenderer.TV_WIDTH)
        assertEquals(720, com.example.cast.TvFrameRenderer.TV_HEIGHT)

        val keys = com.example.cast.StudentPhotoMemoryCache.resolveLookupKeys(
            studentUid = "uid-42",
            photoUri = "file:///data/user/0/app/files/profile_photos/p42.jpg"
        )
        assertEquals(listOf("uid:uid-42", "uri:file:///data/user/0/app/files/profile_photos/p42.jpg"), keys)

        val rawBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 10, 20, 30, 40, 50)
        val encoded = com.example.cast.StudentPhotoMemoryCache.encodePhotoToBase64(rawBytes)
        val decoded = com.example.cast.StudentPhotoMemoryCache.decodePhotoFromBase64(encoded)
        assertNotNull(decoded)
        assertArrayEquals(rawBytes, decoded!!)
        assertNull(com.example.cast.StudentPhotoMemoryCache.decodePhotoFromBase64(""))

        val sigA = com.example.cast.StudentPhotoMemoryCache.computePhotoSignature("file:///a.jpg", rawBytes.size)
        val sigB = com.example.cast.StudentPhotoMemoryCache.computePhotoSignature("file:///a.jpg", rawBytes.size + 1)
        assertNotEquals(sigA, sigB)

        val json = Json { ignoreUnknownKeys = true }
        val syncEvent = TvCastEvent(
            type = "PHOTO_SYNC",
            studentUid = "uid-42",
            profilePhotoUri = "file:///a.jpg",
            photoBase64 = encoded
        )
        val parsedSync = json.decodeFromString<TvCastEvent>(json.encodeToString(syncEvent))
        assertEquals("PHOTO_SYNC", parsedSync.type)
        assertEquals("uid-42", parsedSync.studentUid)
        assertEquals(encoded, parsedSync.photoBase64)

        val checkInEvent = TvCastEvent(
            type = "ACCEPTED",
            studentUid = "uid-42",
            displayName = "Inès Benali",
            className = "CP A",
            gender = "F"
        )
        assertNull(checkInEvent.photoBase64)

        val snapA = com.example.cast.TvDisplaySnapshot(latestStudentUid = "uid-1")
        val snapB = com.example.cast.TvDisplaySnapshot(latestStudentUid = "uid-2")
        assertNotEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(snapA),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(snapB)
        )
    }

    @Test
    fun tvCastHttpServer_respondsNotFoundForMissingPreloadedStudentPhoto() {
        val server = TvCastHttpServer()
        try {
            val port = server.ensureStarted()
            val conn = (java.net.URL("http://127.0.0.1:$port/student-photo/unknown-uid.jpg").openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2000
                readTimeout = 2000
            }
            assertEquals(404, conn.responseCode)
            conn.disconnect()
        } finally {
            server.stop()
        }
    }

    @Test
    fun mealPlanEntity_coversFiveSchoolDaysAndInfersAlgerianSpecialties() {
        val defaults = com.example.data.local.entity.MealPlanEntity.defaultWeekMeals(now = 1_796_395_000_000L)
        assertEquals(listOf(0, 1, 2, 3, 4), defaults.map { it.dayIndex })
        assertEquals(5, defaults.size)
        defaults.forEach { meal ->
            assertTrue(meal.mainDish.isNotBlank())
            assertEquals("Salade fraîche", meal.sideDish)
            assertEquals(com.example.data.local.entity.MealPlanEntity.DEFAULT_SIDE_DISH, meal.sideDish)
            assertTrue(meal.dessert.isNotBlank())
            assertNull(meal.mainPhotoUri)
            assertNull(meal.dessertPhotoUri)
            assertFalse(meal.isLastMinuteModified)
        }

        val customDish = com.example.data.local.entity.CustomMealItemEntity(
            name = "Chorba frik",
            category = com.example.data.local.entity.CustomMealItemEntity.CATEGORY_MAIN,
            photoUri = "file:///data/user/0/app/files/meal_photos/chorba.jpg",
            dishStyleKey = com.example.data.local.entity.MealPlanEntity.STYLE_COUSCOUS
        )
        assertEquals(com.example.data.local.entity.CustomMealItemEntity.CATEGORY_MAIN, customDish.category)
        assertEquals("file:///data/user/0/app/files/meal_photos/chorba.jpg", customDish.photoUri)

        val customDessert = com.example.data.local.entity.CustomMealItemEntity(
            name = "Flan caramel maison",
            category = com.example.data.local.entity.CustomMealItemEntity.CATEGORY_DESSERT,
            photoUri = "file:///data/user/0/app/files/meal_photos/flan.jpg"
        )
        assertEquals(com.example.data.local.entity.CustomMealItemEntity.CATEGORY_DESSERT, customDessert.category)
        assertEquals("file:///data/user/0/app/files/meal_photos/flan.jpg", customDessert.photoUri)

        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_COUSCOUS,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("Couscous royal aux légumes", 2)
        )
        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_TLITLI,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("تليتلي بالدجاج", 0)
        )
        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_RIZ,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("Riz aux petits pois", 0)
        )
        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_LOUBIA_LENTILLES,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("Loubia blanche aux épices", 0)
        )
        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_LOUBIA_LENTILLES,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("Lentilles cuisinées", 0)
        )
        assertEquals(
            com.example.data.local.entity.MealPlanEntity.STYLE_PUREE,
            com.example.data.local.entity.MealPlanEntity.inferStyleKeyFromDish("Purée maison & escalope", 0)
        )

        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.SUNDAY)
        assertEquals(0, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
        assertEquals(1, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.TUESDAY)
        assertEquals(2, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.WEDNESDAY)
        assertEquals(3, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.THURSDAY)
        assertEquals(4, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.FRIDAY)
        assertEquals(0, com.example.data.local.entity.MealPlanEntity.currentSchoolDayIndex(cal))
    }

    @Test
    fun mealPlanEntity_infersBuiltInDessertPresetsWithPhotosAndPropagatesToTv() {
        val mealClass = com.example.data.local.entity.MealPlanEntity
        assertEquals(6, mealClass.ALL_DESSERT_KEYS.size)
        assertEquals(mealClass.DESSERT_YAOURT, mealClass.inferDessertKey("Yaourt nature"))
        assertEquals(mealClass.DESSERT_BANANE, mealClass.inferDessertKey("Banane fraîche"))
        assertEquals(mealClass.DESSERT_POMME, mealClass.inferDessertKey("Pomme rouge"))
        assertEquals(mealClass.DESSERT_PECHE, mealClass.inferDessertKey("Pêche juteuse"))
        assertEquals(mealClass.DESSERT_FROMAGE, mealClass.inferDessertKey("Portion de fromage"))
        assertEquals(mealClass.DESSERT_JUS, mealClass.inferDessertKey("Jus (brique 33cl)"))
        assertEquals(mealClass.DESSERT_JUS, mealClass.inferDessertKey("عصير (علبة 33 سل)"))

        // All 5 default days have a recognized built-in dessert photo key and Salade side key
        mealClass.defaultWeekMeals().forEach { meal ->
            assertNotNull(
                "Default dessert '${meal.dessert}' must resolve to a bundled photo key",
                mealClass.inferDessertKey(meal.dessert)
            )
            assertEquals(mealClass.SIDE_SALADE, mealClass.inferSideKey(meal.sideDish))
            assertNull(meal.sidePhotoUri)
        }
        assertEquals(mealClass.SIDE_SALADE, mealClass.inferSideKey("سلطة طازجة"))

        val customSide = com.example.data.local.entity.CustomMealItemEntity(
            name = "Salade variée",
            category = com.example.data.local.entity.CustomMealItemEntity.CATEGORY_SIDE,
            photoUri = "file:///data/user/0/app/files/meal_photos/salade_variee.jpg"
        )
        assertEquals(com.example.data.local.entity.CustomMealItemEntity.CATEGORY_SIDE, customSide.category)

        val baseSnap = com.example.cast.TvDisplaySnapshot(
            schoolName = "École Horizon",
            todayMealDayIndex = 0,
            todayMealMainDish = "Couscous royal",
            todayMealSideDish = "Salade fraîche",
            todayMealDessert = "Yaourt"
        )
        val updatedSnap = baseSnap.copy(todayMealDessert = "Jus (brique 33cl)")
        assertNotEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(baseSnap),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(updatedSnap)
        )
        val updatedSidePhotoSnap = baseSnap.copy(todayMealSidePhotoUri = customSide.photoUri)
        assertNotEquals(
            com.example.cast.TvCastManager.buildSnapshotVisualKey(baseSnap),
            com.example.cast.TvCastManager.buildSnapshotVisualKey(updatedSidePhotoSnap)
        )

        val json = Json { ignoreUnknownKeys = true }
        val statusWithMeal = TvCastEvent(
            type = "STREAM_STATUS",
            todayMealDayIndex = 2,
            todayMealMainDish = "Tlitli au poulet",
            todayMealSideDish = "Salade fraîche",
            todayMealDessert = "Pêche",
            todayMealStyleKey = mealClass.STYLE_TLITLI,
            todayMealSidePhotoUri = customSide.photoUri
        )
        val decoded = json.decodeFromString<TvCastEvent>(json.encodeToString(statusWithMeal))
        assertEquals(2, decoded.todayMealDayIndex)
        assertEquals("Tlitli au poulet", decoded.todayMealMainDish)
        assertEquals("Salade fraîche", decoded.todayMealSideDish)
        assertEquals("Pêche", decoded.todayMealDessert)
        assertEquals(mealClass.STYLE_TLITLI, decoded.todayMealStyleKey)
        assertEquals(customSide.photoUri, decoded.todayMealSidePhotoUri)
    }

    @Test
    fun statisticsAggregator_filtersByPeriodAndAggregatesClassesAndMeals() {
        val locale = java.util.Locale.FRANCE
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 17, 12, 0, 0) // Tuesday
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val anchorMs = cal.timeInMillis

        val dayRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.DAY,
            anchorMillis = anchorMs,
            customStartMillis = null,
            customEndMillis = null,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-11-17", dayRange.startDateKey)
        assertEquals("2026-11-17", dayRange.endDateKey)

        val weekRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.WEEK,
            anchorMillis = anchorMs,
            customStartMillis = null,
            customEndMillis = null,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-11-15", weekRange.startDateKey)
        assertEquals("2026-11-21", weekRange.endDateKey)

        val monthRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.MONTH,
            anchorMillis = anchorMs,
            customStartMillis = null,
            customEndMillis = null,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-11-01", monthRange.startDateKey)
        assertEquals("2026-11-30", monthRange.endDateKey)

        val quarterRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.QUARTER,
            anchorMillis = anchorMs,
            customStartMillis = null,
            customEndMillis = null,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-10-01", quarterRange.startDateKey)
        assertEquals("2026-12-31", quarterRange.endDateKey)
        assertTrue(quarterRange.displayLabel.startsWith("T4 2026"))

        val yearRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.YEAR,
            anchorMillis = anchorMs,
            customStartMillis = null,
            customEndMillis = null,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-01-01", yearRange.startDateKey)
        assertEquals("2026-12-31", yearRange.endDateKey)

        val customStartCal = java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.NOVEMBER, 15, 0, 0, 0) }
        val customEndCal = java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.NOVEMBER, 18, 0, 0, 0) }
        val customRange = com.example.ui.screens.StatisticsAggregator.computePeriodRange(
            filter = com.example.ui.screens.StatsPeriodFilter.CUSTOM,
            anchorMillis = anchorMs,
            customStartMillis = customStartCal.timeInMillis,
            customEndMillis = customEndCal.timeInMillis,
            locale = locale,
            quarterFmt = "T%d %d"
        )
        assertEquals("2026-11-15", customRange.startDateKey)
        assertEquals("2026-11-18", customRange.endDateKey)

        val classes = listOf(
            SchoolClassEntity(id = 1, name = "CP A", level = "CP", teacherName = "Mme A", colorHex = 0xFFEA580CL),
            SchoolClassEntity(id = 2, name = "CE1 B", level = "CE1", teacherName = "M. B", colorHex = 0xFF22C55EL)
        )
        val students = listOf(
            StudentEntity(id = 1, fullName = "Inès Benali", className = "CP A", badgeCode = "H-1", isActive = true),
            StudentEntity(id = 2, fullName = "Yanis B", className = "CE1 B", badgeCode = "H-2", isActive = true)
        )
        val attendance = listOf(
            com.example.data.local.entity.AttendanceEntity(
                studentId = 1, studentName = "Inès Benali", className = "CP A", gender = "F",
                dateKey = "2026-11-15", timestampMillis = 1L, timeFormatted = "12:05", method = "FACIAL"
            ),
            com.example.data.local.entity.AttendanceEntity(
                studentId = 2, studentName = "Yanis B", className = "CE1 B", gender = "M",
                dateKey = "2026-11-17", timestampMillis = 2L, timeFormatted = "12:15", method = "QR_BADGE"
            ),
            // Outside custom range (December)
            com.example.data.local.entity.AttendanceEntity(
                studentId = 1, studentName = "Inès Benali", className = "CP A", gender = "F",
                dateKey = "2026-12-02", timestampMillis = 3L, timeFormatted = "12:10", method = "MANUEL"
            )
        )
        val meals = com.example.data.local.entity.MealPlanEntity.defaultWeekMeals()

        val result = com.example.ui.screens.StatisticsAggregator.computeStats(
            filter = com.example.ui.screens.StatsPeriodFilter.CUSTOM,
            range = customRange,
            classes = classes,
            students = students,
            allAttendance = attendance,
            weeklyMeals = meals,
            locale = locale
        )

        assertEquals(2, result.totalCheckIns)
        assertEquals(2, result.activeDaysCount)
        assertEquals(1, result.facialCount)
        assertEquals(1, result.qrCount)
        assertEquals(0, result.manualCount)
        assertEquals(2, result.classConsumption.size)
        assertEquals(1, result.classConsumption.first().servingsCount)
        assertTrue(result.mainDishChoices.isNotEmpty())
        assertTrue(result.sideDishChoices.any { it.name == com.example.data.local.entity.MealPlanEntity.DEFAULT_SIDE_DISH && it.count == 2 })
        assertEquals(2, result.dessertChoices.sumOf { it.count })
    }
}
