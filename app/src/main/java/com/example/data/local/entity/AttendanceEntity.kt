package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val gender: String = "F",
    val dateKey: String, // yyyy-MM-dd
    val timestampMillis: Long,
    val timeFormatted: String, // HH:mm
    val method: String = "FACIAL", // FACIAL, QR_BADGE, MANUEL
    val status: String = "PRESENT" // PRESENT
)
