package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettings
import com.example.data.local.DecodedFaceVectorRecord
import com.example.data.local.DualDatabaseStorage
import com.example.data.local.DualDbExportResult
import com.example.data.local.DualDbImportResult
import com.example.data.local.DualDbUploadInspection
import com.example.data.local.MealPhotoStorage
import com.example.data.local.ParsedFacesDb
import com.example.data.local.ParsedSchoolDb
import com.example.data.local.ProfilePhotoStorage
import com.example.data.local.SettingsStore
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.CustomMealItemEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.security.ArchiveInspectionResult
import com.example.data.security.BiometricCryptoManager
import com.example.data.security.EncryptedArchivePayload
import com.example.data.security.ExportedStudentProfile
import com.example.vision.FaceRecognitionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface CheckInOutcome {
    data class Accepted(val student: StudentEntity, val record: AttendanceEntity) : CheckInOutcome
    data class AlreadyCheckedIn(val student: StudentEntity, val existingRecord: AttendanceEntity) : CheckInOutcome
    data object Unknown : CheckInOutcome
}

data class LocalBackupSummary(
    val fileName: String,
    val timestampMillis: Long,
    val studentCount: Int,
    val sizeBytes: Long
)

class CanteenRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val settingsStore: SettingsStore,
    val cryptoManager: BiometricCryptoManager = BiometricCryptoManager()
) {
    private val dao = database.schoolDao()

    val allClasses: Flow<List<SchoolClassEntity>> = dao.observeClasses()
    val allStudents: Flow<List<StudentEntity>> = dao.observeAllStudents()
    val activeStudents: Flow<List<StudentEntity>> = dao.observeActiveStudents()
    val allAttendance: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val weeklyMeals: Flow<List<MealPlanEntity>> = dao.observeWeeklyMeals()
    val customMealItems: Flow<List<CustomMealItemEntity>> = dao.observeCustomMealItems()
    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    suspend fun ensureDefaultMealsSeeded() {
        if (dao.getMealCount() < MealPlanEntity.SCHOOL_DAY_INDICES.size) {
            dao.insertMealsIfMissing(MealPlanEntity.defaultWeekMeals())
        }
    }

    suspend fun saveMealForDay(
        dayIndex: Int,
        mainDish: String,
        sideDish: String,
        dessert: String,
        dishStyleKey: String? = null,
        mainPhotoUri: String? = null,
        sidePhotoUri: String? = null,
        dessertPhotoUri: String? = null,
        isLastMinuteModified: Boolean = false
    ) {
        val safeDay = dayIndex.coerceIn(0, 4)
        val defaults = MealPlanEntity.defaultWeekMeals()[safeDay]
        val cleanMain = mainDish.trim().ifBlank { defaults.mainDish }
        val cleanSide = sideDish.trim().ifBlank { MealPlanEntity.DEFAULT_SIDE_DISH }
        val cleanDessert = dessert.trim().ifBlank { defaults.dessert }
        val resolvedStyle = dishStyleKey?.takeIf { it in MealPlanEntity.ALL_STYLES }
            ?: MealPlanEntity.inferStyleKeyFromDish(cleanMain, safeDay)
        dao.upsertMeal(
            MealPlanEntity(
                dayIndex = safeDay,
                mainDish = cleanMain,
                sideDish = cleanSide,
                dessert = cleanDessert,
                dishStyleKey = resolvedStyle,
                mainPhotoUri = mainPhotoUri?.takeIf { it.isNotBlank() },
                sidePhotoUri = sidePhotoUri?.takeIf { it.isNotBlank() },
                dessertPhotoUri = dessertPhotoUri?.takeIf { it.isNotBlank() },
                isLastMinuteModified = isLastMinuteModified,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCustomMealItem(
        name: String,
        category: String,
        photoUri: String?,
        dishStyleKey: String
    ): Long {
        val cleanName = name.trim()
        val safeCategory = when (category) {
            CustomMealItemEntity.CATEGORY_DESSERT -> CustomMealItemEntity.CATEGORY_DESSERT
            CustomMealItemEntity.CATEGORY_SIDE -> CustomMealItemEntity.CATEGORY_SIDE
            else -> CustomMealItemEntity.CATEGORY_MAIN
        }
        val resolvedStyle = dishStyleKey.takeIf { it in MealPlanEntity.ALL_STYLES }
            ?: MealPlanEntity.inferStyleKeyFromDish(cleanName, 0)
        return dao.insertCustomMealItem(
            CustomMealItemEntity(
                name = cleanName,
                category = safeCategory,
                photoUri = photoUri?.takeIf { it.isNotBlank() },
                dishStyleKey = resolvedStyle,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomMealItem(item: CustomMealItemEntity) {
        dao.deleteCustomMealItem(item)
        val uri = item.photoUri ?: return
        val stillInMeals = dao.getWeeklyMealsOnce().any {
            it.mainPhotoUri == uri || it.sidePhotoUri == uri || it.dessertPhotoUri == uri
        }
        val stillInCatalog = dao.getCustomMealItemsOnce().any { it.photoUri == uri }
        if (!stillInMeals && !stillInCatalog) {
            MealPhotoStorage.deletePhotoIfManaged(context, uri)
        }
    }

    suspend fun resetWeeklyMealsToDefaults() {
        dao.replaceAllMeals(MealPlanEntity.defaultWeekMeals())
    }

    fun observeAttendanceForDate(dateKey: String): Flow<List<AttendanceEntity>> =
        dao.observeAttendanceByDate(dateKey)

    fun observeLatestAttendanceForDate(dateKey: String): Flow<AttendanceEntity?> =
        dao.observeLatestAttendanceForDate(dateKey)

    suspend fun getAllStudentsOnce(): List<StudentEntity> = dao.getAllStudentsOnce()

    suspend fun getStudentById(id: Int): StudentEntity? = dao.getStudentById(id)

    suspend fun getStudentByBadgeCode(badgeCode: String): StudentEntity? =
        dao.getStudentByBadgeCode(badgeCode)

    fun getFastInitialSettings(): AppSettings = settingsStore.getFastInitialSettings()

    suspend fun saveSettings(settings: AppSettings) = settingsStore.saveSettings(settings)

    suspend fun getAttendanceForDateOnce(dateKey: String): List<AttendanceEntity> =
        dao.getAttendanceForDateOnce(dateKey)

    suspend fun performCheckIn(
        student: StudentEntity,
        method: String,
        dateKey: String = currentDateKey()
    ): CheckInOutcome {
        if (!student.isActive) return CheckInOutcome.Unknown
        val existing = dao.getAttendanceForStudentOnDate(student.id, dateKey)
        if (existing != null) {
            return CheckInOutcome.AlreadyCheckedIn(student, existing)
        }
        val now = System.currentTimeMillis()
        val newRecord = AttendanceEntity(
            studentId = student.id,
            studentName = student.fullName,
            className = student.className,
            gender = student.gender,
            dateKey = dateKey,
            timestampMillis = now,
            timeFormatted = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(now)),
            method = method,
            status = "PRESENT"
        )
        val id = dao.insertAttendance(newRecord).toInt()
        return CheckInOutcome.Accepted(student, newRecord.copy(id = id))
    }

    suspend fun setStudentAttendanceStatus(
        student: StudentEntity,
        dateKey: String,
        markPresent: Boolean
    ): Boolean {
        if (!student.isActive) return false
        return if (markPresent) {
            val existing = dao.getAttendanceForStudentOnDate(student.id, dateKey)
            if (existing == null) {
                val now = System.currentTimeMillis()
                val newRecord = AttendanceEntity(
                    studentId = student.id,
                    studentName = student.fullName,
                    className = student.className,
                    gender = student.gender,
                    dateKey = dateKey,
                    timestampMillis = now,
                    timeFormatted = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(now)),
                    method = "MANUEL",
                    status = "PRESENT"
                )
                dao.insertAttendance(newRecord)
            }
            true
        } else {
            dao.deleteAttendanceForStudentOnDate(student.id, dateKey)
            false
        }
    }

    suspend fun upsertStudent(student: StudentEntity): Long {
        val normalizedFirst = student.resolvedFirstName
        val normalizedLast = student.resolvedLastName
        val normalized = student.copy(
            firstName = normalizedFirst,
            lastName = normalizedLast,
            fullName = StudentEntity.composeFullName(normalizedFirst, normalizedLast, student.fullName)
        )
        return if (normalized.id == 0) {
            dao.insertStudent(normalized)
        } else {
            val previous = dao.getStudentById(normalized.id)
            if (previous?.profilePhotoUri != null && previous.profilePhotoUri != normalized.profilePhotoUri) {
                ProfilePhotoStorage.deletePhotoIfManaged(context, previous.profilePhotoUri)
            }
            dao.updateStudent(normalized)
            normalized.id.toLong()
        }
    }

    suspend fun enrollStudentEmbedding(studentId: Int, encryptedEmbedding: String): StudentEntity? {
        val current = dao.getStudentById(studentId) ?: return null
        val updated = current.copy(
            encryptedFaceEmbedding = encryptedEmbedding,
            embeddingModelVersion = FaceRecognitionEngine.MODEL_VERSION,
            embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
            faceEnrolledAt = System.currentTimeMillis(),
            biometricConsent = true
        )
        dao.updateStudent(updated)
        return updated
    }

    suspend fun deleteStudent(student: StudentEntity) {
        ProfilePhotoStorage.deletePhotoIfManaged(context, student.profilePhotoUri)
        dao.deleteStudent(student)
    }

    suspend fun insertClass(schoolClass: SchoolClassEntity): Long = dao.insertClass(schoolClass)

    suspend fun updateClass(oldName: String, updatedClass: SchoolClassEntity) =
        dao.renameClassAndPropagate(oldName, updatedClass)

    suspend fun deleteClass(schoolClass: SchoolClassEntity) = dao.deleteClass(schoolClass)

    suspend fun createEncryptedBackupArchive(
        password: String,
        includeAttendanceHistory: Boolean
    ): String = withContext(Dispatchers.IO) {
        val classes = dao.getAllClassesOnce()
        val students = dao.getAllStudentsOnce()
        val attendance = if (includeAttendanceHistory) dao.getAllAttendanceOnce() else emptyList()

        val exportedProfiles = students.map { stu ->
            val decryptedVec = stu.encryptedFaceEmbedding?.let { enc ->
                cryptoManager.decryptEmbedding(enc)?.toList()
            }
            ExportedStudentProfile(
                studentUid = stu.studentUid,
                firstName = stu.resolvedFirstName,
                lastName = stu.resolvedLastName,
                fullName = stu.displayFullName,
                className = stu.className,
                gender = stu.gender,
                isActive = stu.isActive,
                avatarColorHex = stu.avatarColorHex,
                badgeCode = stu.badgeCode,
                biometricConsent = stu.biometricConsent,
                embeddingModelVersion = if (decryptedVec != null) stu.embeddingModelVersion else null,
                embeddingDimension = if (decryptedVec != null) decryptedVec.size else 0,
                faceVector = decryptedVec,
                faceEnrolledAt = stu.faceEnrolledAt,
                createdAt = stu.createdAt
            )
        }

        val payload = EncryptedArchivePayload(
            exportedAtMillis = System.currentTimeMillis(),
            includesAttendanceHistory = includeAttendanceHistory,
            modelVersion = FaceRecognitionEngine.MODEL_VERSION,
            embeddingDimension = FaceRecognitionEngine.EMBEDDING_DIMENSION,
            classes = classes,
            students = exportedProfiles,
            attendance = attendance
        )
        cryptoManager.encryptArchive(payload, password)
    }

    suspend fun saveEncryptedLocalSnapshot(
        password: String,
        includeAttendanceHistory: Boolean = true
    ): LocalBackupSummary = withContext(Dispatchers.IO) {
        val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
        val studentsCount = dao.getStudentCount()
        val now = System.currentTimeMillis()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now))
        val fileName = "horizon_biometric_$stamp.ehbackup"
        val encrypted = createEncryptedBackupArchive(password, includeAttendanceHistory)
        val file = File(backupDir, fileName)
        file.writeText(encrypted)
        LocalBackupSummary(
            fileName = fileName,
            timestampMillis = now,
            studentCount = studentsCount,
            sizeBytes = file.length()
        )
    }

    suspend fun listLocalBackups(): List<LocalBackupSummary> = withContext(Dispatchers.IO) {
        val backupDir = File(context.filesDir, "backups")
        if (!backupDir.exists()) return@withContext emptyList()
        backupDir.listFiles { f -> f.extension == "ehbackup" }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                LocalBackupSummary(
                    fileName = file.name,
                    timestampMillis = file.lastModified(),
                    studentCount = 0,
                    sizeBytes = file.length()
                )
            } ?: emptyList()
    }

    suspend fun readLocalBackupText(fileName: String): String? = withContext(Dispatchers.IO) {
        val backupDir = File(context.filesDir, "backups").canonicalFile
        val target = File(backupDir, fileName).canonicalFile
        if (!target.path.startsWith(backupDir.path + File.separator) || !target.exists()) {
            return@withContext null
        }
        target.readText()
    }

    fun inspectEncryptedArchive(
        rawArchive: String,
        password: String
    ): ArchiveInspectionResult = cryptoManager.decryptAndVerifyArchive(rawArchive, password)

    suspend fun applyValidatedArchive(payload: EncryptedArchivePayload): Int =
        withContext(Dispatchers.IO) {
            val reEncryptedStudents = payload.students.map { profile ->
                val encryptedVector = profile.faceVector?.let { floats ->
                    cryptoManager.encryptEmbedding(floats.toFloatArray())
                }
                val split = StudentEntity.splitFullName(profile.fullName)
                val first = profile.firstName.trim().ifEmpty { split.first }
                val last = profile.lastName.trim().ifEmpty { split.second }
                StudentEntity(
                    studentUid = profile.studentUid,
                    firstName = first,
                    lastName = last,
                    fullName = StudentEntity.composeFullName(first, last, profile.fullName),
                    className = profile.className,
                    gender = profile.gender,
                    isActive = profile.isActive,
                    avatarColorHex = profile.avatarColorHex,
                    badgeCode = profile.badgeCode,
                    encryptedFaceEmbedding = encryptedVector,
                    embeddingModelVersion = if (encryptedVector != null) profile.embeddingModelVersion else null,
                    embeddingDimension = if (encryptedVector != null) profile.embeddingDimension else 0,
                    faceEnrolledAt = profile.faceEnrolledAt,
                    biometricConsent = profile.biometricConsent,
                    createdAt = profile.createdAt
                )
            }

            if (payload.includesAttendanceHistory) {
                dao.clearAttendance()
            }
            ProfilePhotoStorage.clearAllManagedPhotos(context)
            dao.clearStudents()
            if (payload.classes.isNotEmpty()) {
                dao.clearClasses()
                dao.insertClasses(payload.classes)
            }
            dao.insertStudents(reEncryptedStudents)

            if (payload.includesAttendanceHistory && payload.attendance.isNotEmpty()) {
                val restoredStudents = dao.getAllStudentsOnce().associateBy { it.fullName }
                val remappedAttendance = payload.attendance.mapNotNull { rec ->
                    val targetStudent = restoredStudents[rec.studentName] ?: return@mapNotNull null
                    rec.copy(id = 0, studentId = targetStudent.id)
                }
                dao.insertAttendances(remappedAttendance)
            }
            reEncryptedStudents.size
        }

    suspend fun exportDualDatabasesToEcoleFolder(): DualDbExportResult =
        withContext(Dispatchers.IO) {
            val classes = dao.getAllClassesOnce()
            val students = dao.getAllStudentsOnce()
            val attendance = dao.getAllAttendanceOnce()

            val faceRecords = ArrayList<DecodedFaceVectorRecord>()
            var skippedUnreadable = 0

            for (stu in students) {
                val enc = stu.encryptedFaceEmbedding
                if (!enc.isNullOrBlank()) {
                    val decrypted = cryptoManager.decryptEmbedding(enc)
                    if (decrypted != null && decrypted.isNotEmpty()) {
                        faceRecords.add(
                            DecodedFaceVectorRecord(
                                studentUid = stu.studentUid,
                                studentId = stu.id,
                                firstName = stu.resolvedFirstName,
                                lastName = stu.resolvedLastName,
                                fullName = stu.displayFullName,
                                className = stu.className,
                                badgeCode = stu.badgeCode,
                                biometricConsent = stu.biometricConsent,
                                modelVersion = stu.embeddingModelVersion ?: FaceRecognitionEngine.MODEL_VERSION,
                                embeddingDimension = decrypted.size,
                                vector = decrypted,
                                faceEnrolledAt = stu.faceEnrolledAt
                            )
                        )
                    } else {
                        skippedUnreadable++
                    }
                }
            }

            DualDatabaseStorage.exportToPublicEcoleFolder(
                context = context,
                classes = classes,
                students = students,
                attendance = attendance,
                faceRecords = faceRecords,
                skippedUnreadableFaces = skippedUnreadable
            )
        }

    suspend fun findPublicEcoleDatabaseUris(): Pair<Uri?, Uri?> =
        withContext(Dispatchers.IO) {
            DualDatabaseStorage.tryOpenPublicEcoleUris(context)
        }

    suspend fun inspectDualDbUris(
        existing: DualDbUploadInspection,
        uris: List<Uri>
    ): DualDbUploadInspection = withContext(Dispatchers.IO) {
        DualDatabaseStorage.inspectUrisIntoUploadState(context, existing, uris)
    }

    suspend fun inspectPublicEcoleFolder(): DualDbUploadInspection =
        withContext(Dispatchers.IO) {
            DualDatabaseStorage.inspectPublicEcoleFolder(context)
        }

    suspend fun applyInspectedDualDatabase(
        inspection: DualDbUploadInspection
    ): DualDbImportResult = withContext(Dispatchers.IO) {
        applyDualDatabaseImport(inspection.parsedSchool, inspection.parsedFaces)
    }

    suspend fun importDualDatabasesFromEcoleFolder(): DualDbImportResult =
        withContext(Dispatchers.IO) {
            val (schoolUri, facesUri) = DualDatabaseStorage.tryOpenPublicEcoleUris(context)
            val (parsedSchool, parsedFaces) = DualDatabaseStorage.readAndParseDatabasesFromUris(
                context = context,
                schoolDbUri = schoolUri,
                facesDbUri = facesUri
            )
            applyDualDatabaseImport(parsedSchool, parsedFaces)
        }

    suspend fun importDualDatabasesFromUris(uris: List<Uri>): DualDbImportResult =
        withContext(Dispatchers.IO) {
            val (parsedSchool, parsedFaces) = DualDatabaseStorage.classifyAndParseUris(context, uris)
            applyDualDatabaseImport(parsedSchool, parsedFaces)
        }

    private suspend fun applyDualDatabaseImport(
        parsedSchool: ParsedSchoolDb?,
        parsedFaces: ParsedFacesDb?
    ): DualDbImportResult {
        if (parsedSchool == null && parsedFaces == null) {
            return DualDbImportResult(
                hasSchoolDatabase = false,
                hasFacesDatabase = false,
                importedClassesCount = 0,
                importedStudentsCount = 0,
                importedAttendanceCount = 0,
                attachedFacesCount = 0,
                skippedIncompatibleFaces = 0
            )
        }

        val skippedIncompatible = parsedFaces?.skippedIncompatibleCount ?: 0
        val faceList = parsedFaces?.vectors ?: emptyList()
        val faceByUid = faceList.filter { it.studentUid.isNotBlank() }.associateBy { it.studentUid }
        val faceByBadge = faceList.filter { it.badgeCode.isNotBlank() }.associateBy { it.badgeCode }
        val faceByName = faceList.filter { it.fullName.isNotBlank() }.associateBy { it.fullName.trim().lowercase(Locale.ROOT) }

        fun findMatchingFace(uid: String, badge: String, fullName: String): DecodedFaceVectorRecord? =
            faceByUid[uid] ?: faceByBadge[badge] ?: faceByName[fullName.trim().lowercase(Locale.ROOT)]

        if (parsedSchool != null) {
            val existingByUid = dao.getAllStudentsOnce().associateBy { it.studentUid }
            var attachedFaces = 0
            val studentsToInsert = parsedSchool.students.map { stu ->
                val matchedFace = findMatchingFace(stu.studentUid, stu.badgeCode, stu.fullName)
                if (matchedFace != null) {
                    attachedFaces++
                    val reEncrypted = cryptoManager.encryptEmbedding(matchedFace.vector)
                    stu.copy(
                        id = 0,
                        encryptedFaceEmbedding = reEncrypted,
                        embeddingModelVersion = matchedFace.modelVersion,
                        embeddingDimension = matchedFace.embeddingDimension,
                        faceEnrolledAt = matchedFace.faceEnrolledAt ?: System.currentTimeMillis(),
                        biometricConsent = matchedFace.biometricConsent
                    )
                } else {
                    val prev = existingByUid[stu.studentUid]
                    val inlineOk = !stu.encryptedFaceEmbedding.isNullOrBlank() &&
                        cryptoManager.decryptEmbedding(stu.encryptedFaceEmbedding) != null
                    if (inlineOk) {
                        attachedFaces++
                        stu.copy(id = 0, profilePhotoUri = prev?.profilePhotoUri)
                    } else {
                        stu.copy(
                            id = 0,
                            profilePhotoUri = prev?.profilePhotoUri,
                            encryptedFaceEmbedding = if (parsedFaces == null) prev?.encryptedFaceEmbedding else null,
                            embeddingModelVersion = if (parsedFaces == null) prev?.embeddingModelVersion else null,
                            embeddingDimension = if (parsedFaces == null) (prev?.embeddingDimension ?: 0) else 0,
                            faceEnrolledAt = if (parsedFaces == null) prev?.faceEnrolledAt else null
                        )
                    }
                }
            }

            dao.clearAttendance()
            dao.clearStudents()
            if (parsedSchool.classes.isNotEmpty()) {
                dao.clearClasses()
                dao.insertClasses(parsedSchool.classes.map { it.copy(id = 0) })
            }
            dao.insertStudents(studentsToInsert)

            val restoredStudents = dao.getAllStudentsOnce()
            val byName = restoredStudents.associateBy { it.fullName }
            val oldIdToNewId = HashMap<Int, Int>(parsedSchool.students.size)
            val restoredByUid = restoredStudents.associateBy { it.studentUid }
            for (orig in parsedSchool.students) {
                val restored = restoredByUid[orig.studentUid] ?: byName[orig.fullName]
                if (orig.id > 0 && restored != null) {
                    oldIdToNewId[orig.id] = restored.id
                }
            }

            val remappedAttendance = parsedSchool.attendance.mapNotNull { rec ->
                val newStuId = oldIdToNewId[rec.studentId]
                    ?: byName[rec.studentName]?.id
                    ?: return@mapNotNull null
                rec.copy(id = 0, studentId = newStuId)
            }
            if (remappedAttendance.isNotEmpty()) {
                dao.insertAttendances(remappedAttendance)
            }

            return DualDbImportResult(
                hasSchoolDatabase = true,
                hasFacesDatabase = parsedFaces != null,
                importedClassesCount = parsedSchool.classes.size,
                importedStudentsCount = studentsToInsert.size,
                importedAttendanceCount = remappedAttendance.size,
                attachedFacesCount = attachedFaces,
                skippedIncompatibleFaces = skippedIncompatible
            )
        } else {
            val currentStudents = dao.getAllStudentsOnce()
            var attachedFaces = 0
            for (stu in currentStudents) {
                val matchedFace = findMatchingFace(stu.studentUid, stu.badgeCode, stu.fullName)
                if (matchedFace != null) {
                    val reEncrypted = cryptoManager.encryptEmbedding(matchedFace.vector)
                    dao.updateStudent(
                        stu.copy(
                            encryptedFaceEmbedding = reEncrypted,
                            embeddingModelVersion = matchedFace.modelVersion,
                            embeddingDimension = matchedFace.embeddingDimension,
                            faceEnrolledAt = matchedFace.faceEnrolledAt ?: System.currentTimeMillis(),
                            biometricConsent = matchedFace.biometricConsent
                        )
                    )
                    attachedFaces++
                }
            }

            return DualDbImportResult(
                hasSchoolDatabase = false,
                hasFacesDatabase = true,
                importedClassesCount = 0,
                importedStudentsCount = 0,
                importedAttendanceCount = 0,
                attachedFacesCount = attachedFaces,
                skippedIncompatibleFaces = skippedIncompatible
            )
        }
    }

    suspend fun createAttendanceCsv(dateKey: String? = null): String =
        withContext(Dispatchers.IO) {
            val records = dao.getAllAttendanceOnce().let { list ->
                if (dateKey != null) list.filter { it.dateKey == dateKey } else list
            }
            buildString {
                appendLine("Date,Heure,Eleve,Classe,Methode,Statut")
                for (r in records) {
                    val safeName = "\"${r.studentName.replace("\"", "\"\"")}\""
                    appendLine("${r.dateKey},${r.timeFormatted},$safeName,${r.className},${r.method},${r.status}")
                }
            }
        }

    suspend fun purgeAllBiometricVectors(): Int = withContext(Dispatchers.IO) {
        val students = dao.getAllStudentsOnce()
        var count = 0
        for (s in students) {
            if (s.encryptedFaceEmbedding != null) {
                dao.updateStudent(
                    s.copy(
                        encryptedFaceEmbedding = null,
                        embeddingModelVersion = null,
                        embeddingDimension = 0,
                        faceEnrolledAt = null
                    )
                )
                count++
            }
        }
        count
    }

    suspend fun verifyZeroStoredPhotos(): Boolean = withContext(Dispatchers.IO) {
        val avatarsDir = File(context.filesDir, "avatars")
        val profilePhotosDir = File(context.filesDir, ProfilePhotoStorage.DIRECTORY_NAME).canonicalFile
        val mealPhotosDir = File(context.filesDir, MealPhotoStorage.DIRECTORY_NAME).canonicalFile
        val hasFilesInAvatars = avatarsDir.exists() && (avatarsDir.listFiles()?.isNotEmpty() == true)
        val hasBiometricCameraMedia = context.filesDir.walkTopDown().any { file ->
            val path = runCatching { file.canonicalFile.path }.getOrDefault("")
            val inManagedPhotos =
                path.startsWith(profilePhotosDir.path + File.separator) ||
                    path == profilePhotosDir.path ||
                    path.startsWith(mealPhotosDir.path + File.separator) ||
                    path == mealPhotosDir.path
            !inManagedPhotos &&
                file.isFile &&
                file.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp", "bmp")
        }
        !hasFilesInAvatars && !hasBiometricCameraMedia
    }

    companion object {
        fun currentDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
    }
}
