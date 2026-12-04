package com.example.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.vision.FaceRecognitionEngine
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DecodedFaceVectorRecord(
    val studentUid: String,
    val studentId: Int,
    val firstName: String = "",
    val lastName: String = "",
    val fullName: String,
    val className: String,
    val badgeCode: String,
    val biometricConsent: Boolean,
    val modelVersion: String,
    val embeddingDimension: Int,
    val vector: FloatArray,
    val faceEnrolledAt: Long?
)

data class DualDbExportResult(
    val folderDisplayPath: String,
    val databaseFileDisplay: String,
    val visagesFileDisplay: String,
    val classesCount: Int,
    val studentsCount: Int,
    val attendanceCount: Int,
    val faceVectorCount: Int,
    val skippedUnreadableFaces: Int
)

data class DualDbImportResult(
    val hasSchoolDatabase: Boolean,
    val hasFacesDatabase: Boolean,
    val importedClassesCount: Int,
    val importedStudentsCount: Int,
    val importedAttendanceCount: Int,
    val attachedFacesCount: Int,
    val skippedIncompatibleFaces: Int
)

data class ParsedSchoolDb(
    val classes: List<SchoolClassEntity>,
    val students: List<StudentEntity>,
    val attendance: List<AttendanceEntity>
)

data class ParsedFacesDb(
    val vectors: List<DecodedFaceVectorRecord>,
    val skippedIncompatibleCount: Int
)

data class DualDbUploadInspection(
    val schoolDbUri: Uri? = null,
    val schoolFileName: String? = null,
    val parsedSchool: ParsedSchoolDb? = null,
    val facesDbUri: Uri? = null,
    val facesFileName: String? = null,
    val parsedFaces: ParsedFacesDb? = null,
    val unrecognizedFilesCount: Int = 0
) {
    val hasSchoolDb: Boolean get() = parsedSchool != null
    val hasFacesDb: Boolean get() = parsedFaces != null
    val hasAnyValidDb: Boolean get() = hasSchoolDb || hasFacesDb
    val classesCount: Int get() = parsedSchool?.classes?.size ?: 0
    val studentsCount: Int get() = parsedSchool?.students?.size ?: 0
    val attendanceCount: Int get() = parsedSchool?.attendance?.size ?: 0
    val faceVectorsCount: Int get() = parsedFaces?.vectors?.size ?: 0
    val skippedIncompatibleFacesCount: Int get() = parsedFaces?.skippedIncompatibleCount ?: 0
}

object DualDatabaseStorage {

    const val SUBFOLDER_NAME = "ecole"
    const val DATABASE_FILE_NAME = "database.db"
    const val VISAGES_FILE_NAME = "visages.db"
    const val EXPORT_SCHEMA_VERSION = "1"
    const val SQLITE_MIME_TYPE = "application/x-sqlite3"

    fun publicFolderDisplayPath(): String =
        "${Environment.DIRECTORY_DOWNLOADS}/$SUBFOLDER_NAME"

    fun encodeFloatArrayToBlob(vector: FloatArray): ByteArray {
        val buffer = ByteBuffer.allocate(vector.size * Float.SIZE_BYTES)
            .order(ByteOrder.BIG_ENDIAN)
        for (value in vector) {
            buffer.putFloat(value)
        }
        return buffer.array()
    }

    fun decodeBlobToFloatArray(blob: ByteArray): FloatArray? {
        if (blob.isEmpty() || blob.size % Float.SIZE_BYTES != 0) return null
        val count = blob.size / Float.SIZE_BYTES
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.BIG_ENDIAN)
        return FloatArray(count) { buffer.getFloat() }
    }

    fun encodeFloatArrayToJson(vector: FloatArray): String =
        buildString(vector.size * 10) {
            append('[')
            for (i in vector.indices) {
                if (i > 0) append(',')
                val clean = if (vector[i].isFinite()) vector[i] else 0f
                append(clean)
            }
            append(']')
        }

    fun decodeJsonToFloatArray(jsonText: String): FloatArray? {
        val trimmed = jsonText.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return null
        val inner = trimmed.substring(1, trimmed.length - 1).trim()
        if (inner.isEmpty()) return FloatArray(0)
        val parts = inner.split(',')
        val result = FloatArray(parts.size)
        for (i in parts.indices) {
            val parsed = parts[i].trim().toFloatOrNull() ?: return null
            if (!parsed.isFinite()) return null
            result[i] = parsed
        }
        return result
    }

    fun exportToPublicEcoleFolder(
        context: Context,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        attendance: List<AttendanceEntity>,
        faceRecords: List<DecodedFaceVectorRecord>,
        skippedUnreadableFaces: Int
    ): DualDbExportResult {
        val workDir = File(context.cacheDir, "dual_db_export").apply { mkdirs() }
        val tempSchoolDb = File(workDir, DATABASE_FILE_NAME)
        val tempFacesDb = File(workDir, VISAGES_FILE_NAME)

        tempSchoolDb.delete()
        tempFacesDb.delete()

        try {
            val enrolledUids = faceRecords.map { it.studentUid }.toSet()
            writeSchoolDatabaseFile(
                targetFile = tempSchoolDb,
                classes = classes,
                students = students,
                attendance = attendance,
                enrolledUids = enrolledUids,
                faceVectorCount = faceRecords.size
            )
            writeFacesDatabaseFile(
                targetFile = tempFacesDb,
                faceRecords = faceRecords
            )

            val dbDisplay = publishFileToEcoleDownloads(context, tempSchoolDb, DATABASE_FILE_NAME)
            val visagesDisplay = publishFileToEcoleDownloads(context, tempFacesDb, VISAGES_FILE_NAME)

            return DualDbExportResult(
                folderDisplayPath = dbDisplay.substringBeforeLast('/', publicFolderDisplayPath()),
                databaseFileDisplay = dbDisplay,
                visagesFileDisplay = visagesDisplay,
                classesCount = classes.size,
                studentsCount = students.size,
                attendanceCount = attendance.size,
                faceVectorCount = faceRecords.size,
                skippedUnreadableFaces = skippedUnreadableFaces
            )
        } finally {
            tempSchoolDb.delete()
            tempFacesDb.delete()
        }
    }

    fun tryOpenPublicEcoleUris(context: Context): Pair<Uri?, Uri?> {
        var dbUri: Uri? = null
        var visagesUri: Uri? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            dbUri = findExistingMediaStoreDownloadUri(context, DATABASE_FILE_NAME)
            visagesUri = findExistingMediaStoreDownloadUri(context, VISAGES_FILE_NAME)
        }

        val legacyDir = legacyEcoleDownloadDir()
        if (dbUri == null) {
            val f = File(legacyDir, DATABASE_FILE_NAME)
            if (f.exists() && f.canRead() && f.length() > 0L) {
                dbUri = Uri.fromFile(f)
            }
        }
        if (visagesUri == null) {
            val f = File(legacyDir, VISAGES_FILE_NAME)
            if (f.exists() && f.canRead() && f.length() > 0L) {
                visagesUri = Uri.fromFile(f)
            }
        }

        if (dbUri == null && visagesUri == null) {
            val appFallbackDir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                SUBFOLDER_NAME
            )
            val fallbackDb = File(appFallbackDir, DATABASE_FILE_NAME)
            val fallbackVisages = File(appFallbackDir, VISAGES_FILE_NAME)
            if (fallbackDb.exists() && fallbackDb.canRead()) dbUri = Uri.fromFile(fallbackDb)
            if (fallbackVisages.exists() && fallbackVisages.canRead()) visagesUri = Uri.fromFile(fallbackVisages)
        }

        return dbUri to visagesUri
    }

    fun readAndParseDatabasesFromUris(
        context: Context,
        schoolDbUri: Uri?,
        facesDbUri: Uri?
    ): Pair<ParsedSchoolDb?, ParsedFacesDb?> {
        val workDir = File(context.cacheDir, "dual_db_import").apply { mkdirs() }
        val tempSchool = File(workDir, "import_$DATABASE_FILE_NAME")
        val tempFaces = File(workDir, "import_$VISAGES_FILE_NAME")
        tempSchool.delete()
        tempFaces.delete()

        try {
            val parsedSchool = schoolDbUri?.let { uri ->
                if (copyUriToFile(context, uri, tempSchool)) {
                    readSchoolDatabaseFile(tempSchool)
                } else {
                    null
                }
            }
            val parsedFaces = facesDbUri?.let { uri ->
                if (copyUriToFile(context, uri, tempFaces)) {
                    readFacesDatabaseFile(tempFaces)
                } else {
                    null
                }
            }
            return parsedSchool to parsedFaces
        } finally {
            tempSchool.delete()
            tempFaces.delete()
        }
    }

    fun classifyAndParseUris(
        context: Context,
        uris: List<Uri>
    ): Pair<ParsedSchoolDb?, ParsedFacesDb?> {
        val inspected = inspectUrisIntoUploadState(
            context = context,
            existing = DualDbUploadInspection(),
            newUris = uris
        )
        return inspected.parsedSchool to inspected.parsedFaces
    }

    fun inspectPublicEcoleFolder(context: Context): DualDbUploadInspection {
        val (schoolUri, facesUri) = tryOpenPublicEcoleUris(context)
        val uris = listOfNotNull(schoolUri, facesUri)
        if (uris.isEmpty()) return DualDbUploadInspection()
        return inspectUrisIntoUploadState(
            context = context,
            existing = DualDbUploadInspection(),
            newUris = uris
        )
    }

    fun inspectUrisIntoUploadState(
        context: Context,
        existing: DualDbUploadInspection,
        newUris: List<Uri>
    ): DualDbUploadInspection {
        if (newUris.isEmpty()) return existing
        val workDir = File(context.cacheDir, "dual_db_import").apply { mkdirs() }
        var state = existing.copy(unrecognizedFilesCount = 0)
        var unrecognized = 0

        newUris.forEachIndexed { idx, uri ->
            val temp = File(workDir, "picked_${System.currentTimeMillis()}_$idx.db")
            temp.delete()
            try {
                val displayName = resolveDisplayName(context, uri)
                if (!copyUriToFile(context, uri, temp)) {
                    unrecognized++
                    return@forEachIndexed
                }
                val asFaces = readFacesDatabaseFile(temp)
                val asSchool = readSchoolDatabaseFile(temp)
                if (asFaces == null && asSchool == null) {
                    unrecognized++
                    return@forEachIndexed
                }
                if (asFaces != null) {
                    state = state.copy(
                        facesDbUri = uri,
                        facesFileName = displayName,
                        parsedFaces = asFaces
                    )
                }
                if (asSchool != null) {
                    state = state.copy(
                        schoolDbUri = uri,
                        schoolFileName = displayName,
                        parsedSchool = asSchool
                    )
                }
            } finally {
                temp.delete()
            }
        }
        return state.copy(unrecognizedFilesCount = unrecognized)
    }

    fun resolveDisplayName(context: Context, uri: Uri): String {
        if (uri.scheme == "file") {
            return uri.lastPathSegment ?: "database.db"
        }
        val queried = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
            }
        }.getOrNull()
        return queried?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')
            ?: "database.db"
    }

    private fun writeSchoolDatabaseFile(
        targetFile: File,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        attendance: List<AttendanceEntity>,
        enrolledUids: Set<String>,
        faceVectorCount: Int
    ) {
        val db = SQLiteDatabase.openOrCreateDatabase(targetFile, null)
        try {
            db.rawQuery("PRAGMA journal_mode=DELETE", null).use { it.moveToFirst() }
            db.beginTransaction()
            try {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS export_metadata (
                        key TEXT PRIMARY KEY,
                        value TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS school_classes (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL,
                        level TEXT NOT NULL,
                        teacher_name TEXT NOT NULL,
                        color_hex INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS students (
                        id INTEGER PRIMARY KEY,
                        student_uid TEXT NOT NULL UNIQUE,
                        first_name TEXT NOT NULL DEFAULT '',
                        last_name TEXT NOT NULL DEFAULT '',
                        full_name TEXT NOT NULL,
                        class_name TEXT NOT NULL,
                        gender TEXT NOT NULL,
                        is_active INTEGER NOT NULL,
                        avatar_color_hex INTEGER NOT NULL,
                        badge_code TEXT NOT NULL,
                        biometric_consent INTEGER NOT NULL,
                        has_enrolled_face INTEGER NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS attendance_records (
                        id INTEGER PRIMARY KEY,
                        student_id INTEGER NOT NULL,
                        student_uid TEXT,
                        student_name TEXT NOT NULL,
                        class_name TEXT NOT NULL,
                        gender TEXT NOT NULL,
                        date_key TEXT NOT NULL,
                        timestamp_millis INTEGER NOT NULL,
                        time_formatted TEXT NOT NULL,
                        method TEXT NOT NULL,
                        status TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                val now = System.currentTimeMillis()
                val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date(now))
                val meta = listOf(
                    "schema_version" to EXPORT_SCHEMA_VERSION,
                    "app_name" to "École",
                    "exported_at_millis" to now.toString(),
                    "exported_at_iso" to iso,
                    "classes_count" to classes.size.toString(),
                    "students_count" to students.size.toString(),
                    "attendance_count" to attendance.size.toString(),
                    "enrolled_faces_count" to faceVectorCount.toString(),
                    "companion_faces_db" to VISAGES_FILE_NAME
                )
                for ((k, v) in meta) {
                    db.insert(
                        "export_metadata",
                        null,
                        ContentValues().apply {
                            put("key", k)
                            put("value", v)
                        }
                    )
                }

                for (cls in classes) {
                    db.insert(
                        "school_classes",
                        null,
                        ContentValues().apply {
                            put("id", cls.id)
                            put("name", cls.name)
                            put("level", cls.level)
                            put("teacher_name", cls.teacherName)
                            put("color_hex", cls.colorHex)
                        }
                    )
                }

                val uidByStudentId = HashMap<Int, String>(students.size)
                for (stu in students) {
                    uidByStudentId[stu.id] = stu.studentUid
                    val hasFace = stu.studentUid in enrolledUids || stu.hasEnrolledFace
                    db.insert(
                        "students",
                        null,
                        ContentValues().apply {
                            put("id", stu.id)
                            put("student_uid", stu.studentUid)
                            put("first_name", stu.resolvedFirstName)
                            put("last_name", stu.resolvedLastName)
                            put("full_name", stu.displayFullName)
                            put("class_name", stu.className)
                            put("gender", stu.gender)
                            put("is_active", if (stu.isActive) 1 else 0)
                            put("avatar_color_hex", stu.avatarColorHex)
                            put("badge_code", stu.badgeCode)
                            put("biometric_consent", if (stu.biometricConsent) 1 else 0)
                            put("has_enrolled_face", if (hasFace) 1 else 0)
                            put("created_at", stu.createdAt)
                        }
                    )
                }

                for (att in attendance) {
                    db.insert(
                        "attendance_records",
                        null,
                        ContentValues().apply {
                            put("id", att.id)
                            put("student_id", att.studentId)
                            put("student_uid", uidByStudentId[att.studentId])
                            put("student_name", att.studentName)
                            put("class_name", att.className)
                            put("gender", att.gender)
                            put("date_key", att.dateKey)
                            put("timestamp_millis", att.timestampMillis)
                            put("time_formatted", att.timeFormatted)
                            put("method", att.method)
                            put("status", att.status)
                        }
                    )
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } finally {
            db.close()
        }
    }

    private fun writeFacesDatabaseFile(
        targetFile: File,
        faceRecords: List<DecodedFaceVectorRecord>
    ) {
        val db = SQLiteDatabase.openOrCreateDatabase(targetFile, null)
        try {
            db.rawQuery("PRAGMA journal_mode=DELETE", null).use { it.moveToFirst() }
            db.beginTransaction()
            try {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS visages_metadata (
                        key TEXT PRIMARY KEY,
                        value TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS face_vectors (
                        student_uid TEXT PRIMARY KEY,
                        student_id INTEGER NOT NULL,
                        first_name TEXT NOT NULL DEFAULT '',
                        last_name TEXT NOT NULL DEFAULT '',
                        full_name TEXT NOT NULL,
                        class_name TEXT NOT NULL,
                        badge_code TEXT NOT NULL,
                        biometric_consent INTEGER NOT NULL,
                        model_version TEXT NOT NULL,
                        embedding_dimension INTEGER NOT NULL,
                        vector_json TEXT NOT NULL,
                        vector_blob BLOB NOT NULL,
                        face_enrolled_at INTEGER
                    )
                    """.trimIndent()
                )

                val now = System.currentTimeMillis()
                val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date(now))
                val meta = listOf(
                    "schema_version" to EXPORT_SCHEMA_VERSION,
                    "model_version" to FaceRecognitionEngine.MODEL_VERSION,
                    "embedding_dimension" to FaceRecognitionEngine.EMBEDDING_DIMENSION.toString(),
                    "face_vector_count" to faceRecords.size.toString(),
                    "exported_at_millis" to now.toString(),
                    "exported_at_iso" to iso,
                    "companion_school_db" to DATABASE_FILE_NAME
                )
                for ((k, v) in meta) {
                    db.insert(
                        "visages_metadata",
                        null,
                        ContentValues().apply {
                            put("key", k)
                            put("value", v)
                        }
                    )
                }

                for (record in faceRecords) {
                    val split = StudentEntity.splitFullName(record.fullName)
                    val first = record.firstName.trim().ifEmpty { split.first }
                    val last = record.lastName.trim().ifEmpty { split.second }
                    val composedFull = StudentEntity.composeFullName(first, last, record.fullName)
                    db.insert(
                        "face_vectors",
                        null,
                        ContentValues().apply {
                            put("student_uid", record.studentUid)
                            put("student_id", record.studentId)
                            put("first_name", first)
                            put("last_name", last)
                            put("full_name", composedFull)
                            put("class_name", record.className)
                            put("badge_code", record.badgeCode)
                            put("biometric_consent", if (record.biometricConsent) 1 else 0)
                            put("model_version", record.modelVersion)
                            put("embedding_dimension", record.embeddingDimension)
                            put("vector_json", encodeFloatArrayToJson(record.vector))
                            put("vector_blob", encodeFloatArrayToBlob(record.vector))
                            if (record.faceEnrolledAt != null) {
                                put("face_enrolled_at", record.faceEnrolledAt)
                            } else {
                                putNull("face_enrolled_at")
                            }
                        }
                    )
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } finally {
            db.close()
        }
    }

    private fun readSchoolDatabaseFile(file: File): ParsedSchoolDb? {
        if (!file.exists() || file.length() == 0L) return null
        val db = runCatching {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
        }.getOrNull() ?: return null

        return try {
            val tableNames = queryTableNames(db)
            if ("students" !in tableNames) return null

            val classes = mutableListOf<SchoolClassEntity>()
            if ("school_classes" in tableNames) {
                val clsCols = queryColumnNames(db, "school_classes")
                val roomClasses = "teacherName" in clsCols && "colorHex" in clsCols
                val clsQuery = if (roomClasses) {
                    "SELECT id, name, level, teacherName, colorHex FROM school_classes ORDER BY id ASC"
                } else {
                    "SELECT id, name, level, teacher_name, color_hex FROM school_classes ORDER BY id ASC"
                }
                db.rawQuery(clsQuery, null).use { cursor ->
                    while (cursor.moveToNext()) {
                        classes.add(
                            SchoolClassEntity(
                                id = cursor.getInt(0),
                                name = cursor.getString(1) ?: continue,
                                level = cursor.getString(2) ?: "CP",
                                teacherName = cursor.getString(3) ?: "",
                                colorHex = cursor.getLong(4)
                            )
                        )
                    }
                }
            }

            val students = mutableListOf<StudentEntity>()
            val colNames = queryColumnNames(db, "students")
            val isRoomFormat = "fullName" in colNames && "studentUid" in colNames
            if (isRoomFormat) {
                val hasSplitCols = "firstName" in colNames && "lastName" in colNames
                val hasRoomVectors = "encryptedFaceEmbedding" in colNames &&
                    "embeddingModelVersion" in colNames &&
                    "embeddingDimension" in colNames &&
                    "faceEnrolledAt" in colNames
                val selectCols = buildList {
                    add("id")
                    add("studentUid")
                    add("fullName")
                    add("className")
                    add("gender")
                    add("isActive")
                    add("avatarColorHex")
                    add("badgeCode")
                    add("biometricConsent")
                    add("createdAt")
                    if (hasSplitCols) {
                        add("firstName")
                        add("lastName")
                    }
                    if (hasRoomVectors) {
                        add("encryptedFaceEmbedding")
                        add("embeddingModelVersion")
                        add("embeddingDimension")
                        add("faceEnrolledAt")
                    }
                }
                val stuQuery = "SELECT ${selectCols.joinToString(", ")} FROM students"
                db.rawQuery(stuQuery, null).use { cursor ->
                    while (cursor.moveToNext()) {
                        val rawFullName = cursor.getString(2) ?: continue
                        val split = StudentEntity.splitFullName(rawFullName)
                        var idx = 10
                        val firstName = if (hasSplitCols) (cursor.getString(idx++) ?: "").trim().ifEmpty { split.first } else split.first
                        val lastName = if (hasSplitCols) (cursor.getString(idx++) ?: "").trim().ifEmpty { split.second } else split.second
                        val encVec = if (hasRoomVectors && !cursor.isNull(idx)) cursor.getString(idx) else null
                        if (hasRoomVectors) idx++
                        val modelVer = if (hasRoomVectors && !cursor.isNull(idx)) cursor.getString(idx) else null
                        if (hasRoomVectors) idx++
                        val dim = if (hasRoomVectors) cursor.getInt(idx++) else 0
                        val enrolledAt = if (hasRoomVectors && !cursor.isNull(idx)) cursor.getLong(idx) else null

                        students.add(
                            StudentEntity(
                                id = cursor.getInt(0),
                                studentUid = cursor.getString(1) ?: "",
                                firstName = firstName,
                                lastName = lastName,
                                fullName = StudentEntity.composeFullName(firstName, lastName, rawFullName),
                                className = cursor.getString(3) ?: "",
                                gender = cursor.getString(4) ?: "F",
                                isActive = cursor.getInt(5) != 0,
                                avatarColorHex = cursor.getLong(6),
                                badgeCode = cursor.getString(7) ?: "",
                                biometricConsent = cursor.getInt(8) != 0,
                                createdAt = cursor.getLong(9),
                                encryptedFaceEmbedding = encVec,
                                embeddingModelVersion = modelVer,
                                embeddingDimension = dim,
                                faceEnrolledAt = enrolledAt
                            )
                        )
                    }
                }
            } else {
                val hasSplitCols = "first_name" in colNames && "last_name" in colNames
                val stuQuery = if (hasSplitCols) {
                    "SELECT id, student_uid, full_name, class_name, gender, is_active, avatar_color_hex, badge_code, biometric_consent, created_at, first_name, last_name FROM students"
                } else {
                    "SELECT id, student_uid, full_name, class_name, gender, is_active, avatar_color_hex, badge_code, biometric_consent, created_at FROM students"
                }
                db.rawQuery(stuQuery, null).use { cursor ->
                    while (cursor.moveToNext()) {
                        val rawFullName = cursor.getString(2) ?: continue
                        val split = StudentEntity.splitFullName(rawFullName)
                        val firstName = if (hasSplitCols) (cursor.getString(10) ?: "").trim().ifEmpty { split.first } else split.first
                        val lastName = if (hasSplitCols) (cursor.getString(11) ?: "").trim().ifEmpty { split.second } else split.second
                        students.add(
                            StudentEntity(
                                id = cursor.getInt(0),
                                studentUid = cursor.getString(1) ?: "",
                                firstName = firstName,
                                lastName = lastName,
                                fullName = StudentEntity.composeFullName(firstName, lastName, rawFullName),
                                className = cursor.getString(3) ?: "",
                                gender = cursor.getString(4) ?: "F",
                                isActive = cursor.getInt(5) != 0,
                                avatarColorHex = cursor.getLong(6),
                                badgeCode = cursor.getString(7) ?: "",
                                biometricConsent = cursor.getInt(8) != 0,
                                createdAt = cursor.getLong(9)
                            )
                        )
                    }
                }
            }

            val attendance = mutableListOf<AttendanceEntity>()
            if ("attendance_records" in tableNames) {
                val attCols = queryColumnNames(db, "attendance_records")
                val roomAtt = "studentName" in attCols
                if (roomAtt) {
                    db.rawQuery(
                        "SELECT id, studentId, studentName, className, gender, dateKey, timestampMillis, timeFormatted, method, status FROM attendance_records",
                        null
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            attendance.add(
                                AttendanceEntity(
                                    id = cursor.getInt(0),
                                    studentId = cursor.getInt(1),
                                    studentName = cursor.getString(2) ?: continue,
                                    className = cursor.getString(3) ?: "",
                                    gender = cursor.getString(4) ?: "F",
                                    dateKey = cursor.getString(5) ?: "",
                                    timestampMillis = cursor.getLong(6),
                                    timeFormatted = cursor.getString(7) ?: "",
                                    method = cursor.getString(8) ?: "FACIAL",
                                    status = cursor.getString(9) ?: "PRESENT"
                                )
                            )
                        }
                    }
                } else {
                    db.rawQuery(
                        "SELECT id, student_id, student_name, class_name, gender, date_key, timestamp_millis, time_formatted, method, status FROM attendance_records",
                        null
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            attendance.add(
                                AttendanceEntity(
                                    id = cursor.getInt(0),
                                    studentId = cursor.getInt(1),
                                    studentName = cursor.getString(2) ?: continue,
                                    className = cursor.getString(3) ?: "",
                                    gender = cursor.getString(4) ?: "F",
                                    dateKey = cursor.getString(5) ?: "",
                                    timestampMillis = cursor.getLong(6),
                                    timeFormatted = cursor.getString(7) ?: "",
                                    method = cursor.getString(8) ?: "FACIAL",
                                    status = cursor.getString(9) ?: "PRESENT"
                                )
                            )
                        }
                    }
                }
            }

            ParsedSchoolDb(classes = classes, students = students, attendance = attendance)
        } finally {
            db.close()
        }
    }

    private fun readFacesDatabaseFile(file: File): ParsedFacesDb? {
        if (!file.exists() || file.length() == 0L) return null
        val db = runCatching {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
        }.getOrNull() ?: return null

        return try {
            val tableNames = queryTableNames(db)
            if ("face_vectors" !in tableNames) return null

            val faceCols = queryColumnNames(db, "face_vectors")
            val hasSplitCols = "first_name" in faceCols && "last_name" in faceCols
            val vectors = mutableListOf<DecodedFaceVectorRecord>()
            var skippedIncompatible = 0

            val faceSelect = if (hasSplitCols) {
                """
                SELECT student_uid, student_id, full_name, class_name, badge_code,
                       biometric_consent, model_version, embedding_dimension,
                       vector_json, vector_blob, face_enrolled_at, first_name, last_name
                FROM face_vectors
                """.trimIndent()
            } else {
                """
                SELECT student_uid, student_id, full_name, class_name, badge_code,
                       biometric_consent, model_version, embedding_dimension,
                       vector_json, vector_blob, face_enrolled_at
                FROM face_vectors
                """.trimIndent()
            }

            db.rawQuery(faceSelect, null).use { cursor ->
                while (cursor.moveToNext()) {
                    val uid = cursor.getString(0) ?: ""
                    val studentId = cursor.getInt(1)
                    val rawFullName = cursor.getString(2) ?: ""
                    val split = StudentEntity.splitFullName(rawFullName)
                    val className = cursor.getString(3) ?: ""
                    val badgeCode = cursor.getString(4) ?: ""
                    val consent = cursor.getInt(5) != 0
                    val modelVersion = cursor.getString(6) ?: ""
                    val dimension = cursor.getInt(7)
                    val vectorJson = cursor.getString(8)
                    val vectorBlob = if (!cursor.isNull(9)) cursor.getBlob(9) else null
                    val enrolledAt = if (!cursor.isNull(10)) cursor.getLong(10) else null
                    val firstName = if (hasSplitCols) (cursor.getString(11) ?: "").trim().ifEmpty { split.first } else split.first
                    val lastName = if (hasSplitCols) (cursor.getString(12) ?: "").trim().ifEmpty { split.second } else split.second

                    val floats = vectorBlob?.let { decodeBlobToFloatArray(it) }
                        ?: vectorJson?.let { decodeJsonToFloatArray(it) }

                    if (floats == null ||
                        modelVersion != FaceRecognitionEngine.MODEL_VERSION ||
                        dimension != FaceRecognitionEngine.EMBEDDING_DIMENSION ||
                        floats.size != FaceRecognitionEngine.EMBEDDING_DIMENSION
                    ) {
                        skippedIncompatible++
                        continue
                    }

                    vectors.add(
                        DecodedFaceVectorRecord(
                            studentUid = uid,
                            studentId = studentId,
                            firstName = firstName,
                            lastName = lastName,
                            fullName = StudentEntity.composeFullName(firstName, lastName, rawFullName),
                            className = className,
                            badgeCode = badgeCode,
                            biometricConsent = consent,
                            modelVersion = modelVersion,
                            embeddingDimension = dimension,
                            vector = floats,
                            faceEnrolledAt = enrolledAt
                        )
                    )
                }
            }

            ParsedFacesDb(vectors = vectors, skippedIncompatibleCount = skippedIncompatible)
        } finally {
            db.close()
        }
    }

    private fun queryTableNames(db: SQLiteDatabase): Set<String> {
        val names = HashSet<String>()
        db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { cursor ->
            while (cursor.moveToNext()) {
                cursor.getString(0)?.let { names.add(it) }
            }
        }
        return names
    }

    private fun queryColumnNames(db: SQLiteDatabase, table: String): Set<String> {
        val cols = HashSet<String>()
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            while (cursor.moveToNext()) {
                cursor.getString(1)?.let { cols.add(it) }
            }
        }
        return cols
    }

    private fun publishFileToEcoleDownloads(
        context: Context,
        sourceFile: File,
        displayName: String
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val relativeDir = "${Environment.DIRECTORY_DOWNLOADS}/$SUBFOLDER_NAME"
            findExistingMediaStoreDownloadUri(context, displayName)?.let { oldUri ->
                runCatching { resolver.delete(oldUri, null, null) }
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, SQLITE_MIME_TYPE)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val itemUri = resolver.insert(collection, values)
            if (itemUri != null) {
                try {
                    resolver.openOutputStream(itemUri, "wt")?.use { out ->
                        sourceFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    } ?: error("Cannot open MediaStore stream for $displayName")

                    val readyValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }
                    resolver.update(itemUri, readyValues, null, null)
                    return "$relativeDir/$displayName"
                } catch (e: Throwable) {
                    runCatching { resolver.delete(itemUri, null, null) }
                    throw e
                }
            }
        }

        // API 24-28 fallback (no broad storage permission requested)
        val publicDir = legacyEcoleDownloadDir()
        val copiedToPublic = runCatching {
            if (!publicDir.exists()) publicDir.mkdirs()
            val dst = File(publicDir, displayName)
            sourceFile.copyTo(dst, overwrite = true)
            dst.absolutePath
        }.getOrNull()
        if (copiedToPublic != null) return copiedToPublic

        val appDownloadsDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            SUBFOLDER_NAME
        ).apply { mkdirs() }
        val appTarget = File(appDownloadsDir, displayName)
        sourceFile.copyTo(appTarget, overwrite = true)
        return appTarget.absolutePath
    }

    private fun findExistingMediaStoreDownloadUri(context: Context, displayName: String): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.RELATIVE_PATH
        )
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
        val selectionArgs = arrayOf(displayName, "%$SUBFOLDER_NAME%")
        return runCatching {
            context.contentResolver.query(collection, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(0)
                    ContentUris.withAppendedId(collection, id)
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun legacyEcoleDownloadDir(): File =
        File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            SUBFOLDER_NAME
        )

    private fun copyUriToFile(context: Context, uri: Uri, dest: File): Boolean =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { out ->
                    input.copyTo(out)
                }
                dest.exists() && dest.length() > 0L
            } ?: false
        }.getOrDefault(false)
}
