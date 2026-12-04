package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentUid: String = UUID.randomUUID().toString(),
    val firstName: String = "",
    val lastName: String = "",
    val fullName: String = "",
    val className: String,
    val gender: String = "F", // "F" or "M" for French grammar ("Présente" / "Présent")
    val isActive: Boolean = true,
    val avatarColorHex: Long = 0xFF5E4CE6,
    val profilePhotoUri: String? = null,
    val badgeCode: String,
    val encryptedFaceEmbedding: String? = null,
    val embeddingModelVersion: String? = null,
    val embeddingDimension: Int = 0,
    val faceEnrolledAt: Long? = null,
    val biometricConsent: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasEnrolledFace: Boolean
        get() = !encryptedFaceEmbedding.isNullOrBlank() && embeddingDimension > 0

    val resolvedFirstName: String
        get() = firstName.trim().ifEmpty { splitFullName(fullName).first }

    val resolvedLastName: String
        get() = lastName.trim().ifEmpty { splitFullName(fullName).second }

    val displayFullName: String
        get() = composeFullName(resolvedFirstName, resolvedLastName, fullName)

    companion object {
        fun composeFullName(
            firstName: String,
            lastName: String,
            fallbackFullName: String = ""
        ): String {
            val combined = listOf(firstName.trim(), lastName.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" ")
            return combined.ifEmpty { fallbackFullName.trim() }
        }

        fun splitFullName(fullName: String): Pair<String, String> {
            val cleaned = fullName.trim().replace(Regex("\\s+"), " ")
            if (cleaned.isEmpty()) return "" to ""
            val spaceIdx = cleaned.indexOf(' ')
            return if (spaceIdx > 0) {
                cleaned.substring(0, spaceIdx).trim() to cleaned.substring(spaceIdx + 1).trim()
            } else {
                cleaned to ""
            }
        }
    }
}
