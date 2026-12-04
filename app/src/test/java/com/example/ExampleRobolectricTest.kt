package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsStore
import com.example.data.local.entity.StudentEntity
import com.example.data.repository.CanteenRepository
import com.example.data.repository.CheckInOutcome
import com.example.data.security.BiometricCryptoManager
import com.example.data.security.BiometricKeyProvider
import com.example.vision.FaceRecognitionEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

private class RobolectricTestKeyProvider : BiometricKeyProvider {
    private val key: SecretKey = SecretKeySpec(ByteArray(32) { 0x2A }, "AES")
    override fun getOrCreateMasterKey(): SecretKey = key
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Ecole Horizon`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("École Horizon", appName)
    }

    @Test
    fun `face recognition engine matches closest enrolled student above threshold`() {
        val crypto = BiometricCryptoManager(RobolectricTestKeyProvider())
        val engine = FaceRecognitionEngine(crypto)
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

        val probe = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply {
            this[0] = 0.98f
            this[1] = 0.05f
        }
        val match = engine.findBestMatch(probe, students, 0.72f)
        assertNotNull(match)
        assertEquals("Inès Benali", match?.student?.fullName)

        val unknown = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[10] = 1f }
        val noMatch = engine.findBestMatch(unknown, students, 0.72f)
        assertNull(noMatch)
    }

    @Test
    fun `canteen repository accepts first check-in detects duplicate and verifies zero photos`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val crypto = BiometricCryptoManager(RobolectricTestKeyProvider())
        val repo = CanteenRepository(context, db, SettingsStore(context), crypto)

        val id = repo.upsertStudent(
            StudentEntity(
                fullName = "Sara Khelifi",
                className = "CP B",
                gender = "F",
                badgeCode = "HORIZON-003"
            )
        ).toInt()
        val vec = FloatArray(FaceRecognitionEngine.EMBEDDING_DIMENSION).apply { this[4] = 1f }
        repo.enrollStudentEmbedding(id, crypto.encryptEmbedding(vec))

        val student = repo.getStudentById(id)!!
        assertTrue(student.hasEnrolledFace)
        assertTrue(repo.verifyZeroStoredPhotos())

        val first = repo.performCheckIn(student, method = "FACIAL", dateKey = "2026-12-03")
        assertTrue(first is CheckInOutcome.Accepted)

        val second = repo.performCheckIn(student, method = "FACIAL", dateKey = "2026-12-03")
        assertTrue(second is CheckInOutcome.AlreadyCheckedIn)

        db.close()
    }

    @Test
    fun `canteen repository seeds 5-day menu applies last-minute change and resets defaults`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val crypto = BiometricCryptoManager(RobolectricTestKeyProvider())
        val repo = CanteenRepository(context, db, SettingsStore(context), crypto)

        repo.ensureDefaultMealsSeeded()
        val initialMeals = db.schoolDao().getWeeklyMealsOnce()
        assertEquals(5, initialMeals.size)
        assertEquals(listOf(0, 1, 2, 3, 4), initialMeals.map { it.dayIndex })

        repo.saveMealForDay(
            dayIndex = 2,
            mainDish = "Loubia mijotée express",
            sideDish = "Pain chaud maison",
            dessert = "Banane",
            isLastMinuteModified = true
        )

        val updatedTuesday = db.schoolDao().getWeeklyMealsOnce().first { it.dayIndex == 2 }
        assertEquals("Loubia mijotée express", updatedTuesday.mainDish)
        assertEquals("Pain chaud maison", updatedTuesday.sideDish)
        assertEquals("Banane", updatedTuesday.dessert)
        assertEquals(com.example.data.local.entity.MealPlanEntity.STYLE_LOUBIA_LENTILLES, updatedTuesday.dishStyleKey)
        assertTrue(updatedTuesday.isLastMinuteModified)

        repo.resetWeeklyMealsToDefaults()
        val resetTuesday = db.schoolDao().getWeeklyMealsOnce().first { it.dayIndex == 2 }
        assertEquals(com.example.data.local.entity.MealPlanEntity.STYLE_RIZ, resetTuesday.dishStyleKey)
        assertEquals(false, resetTuesday.isLastMinuteModified)

        db.close()
    }
}
