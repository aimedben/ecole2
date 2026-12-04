package com.example.cast

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import com.example.data.local.entity.StudentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max

/**
 * In-memory & local TV preloaded cache for student profile photos and TV campus backdrop.
 *
 * All active student photos are decoded, center-cropped, resized, and prepared on background
 * startup/sync so that TV check-in result overlays and Google Cast frames display the complete
 * Green / Orange / Red card + student portrait instantaneously in one atomic frame, without
 * live disk decoding or heavy network image transfers at detection time.
 */
object StudentPhotoMemoryCache {

    const val TARGET_AVATAR_PX = 256
    private const val SYNC_JPEG_QUALITY = 84
    private const val MAX_CACHED_STUDENTS = 300
    private const val TV_LOCAL_CACHE_DIR = "tv_photo_cache"

    data class CachedAvatarEntry(
        val studentUid: String,
        val photoUri: String?,
        val signature: String,
        val bitmap: Bitmap,
        val imageBitmap: ImageBitmap,
        val compactJpegBytes: ByteArray
    )

    private val entriesByUid = ConcurrentHashMap<String, CachedAvatarEntry>()
    private val entriesByUri = ConcurrentHashMap<String, CachedAvatarEntry>()

    @Volatile
    private var cachedCampusBackdrop: Bitmap? = null

    @Volatile
    private var cachedCampusBackdropImage: ImageBitmap? = null

    @Volatile
    private var cachedCampusBackdropSize: Pair<Int, Int>? = null

    /**
     * Pure-Kotlin lookup key resolution so tests can verify cache lookup rules cleanly.
     */
    fun resolveLookupKeys(studentUid: String?, photoUri: String?): List<String> {
        val keys = ArrayList<String>(2)
        if (!studentUid.isNullOrBlank()) keys.add("uid:${studentUid.trim()}")
        if (!photoUri.isNullOrBlank()) keys.add("uri:${photoUri.trim()}")
        return keys
    }

    fun computePhotoSignature(photoUri: String?, byteLength: Int = 0): String {
        val clean = photoUri?.trim().orEmpty()
        return "$clean#$byteLength"
    }

    fun encodePhotoToBase64(bytes: ByteArray): String =
        try {
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Throwable) {
            java.util.Base64.getEncoder().encodeToString(bytes)
        }

    fun decodePhotoFromBase64(encoded: String?): ByteArray? {
        if (encoded.isNullOrBlank()) return null
        return try {
            Base64.decode(encoded, Base64.DEFAULT)
        } catch (_: Throwable) {
            runCatching { java.util.Base64.getDecoder().decode(encoded.trim()) }.getOrNull()
        }?.takeIf { it.isNotEmpty() }
    }

    fun getBitmap(studentUid: String? = null, photoUri: String? = null): Bitmap? {
        if (!studentUid.isNullOrBlank()) {
            val byUid = entriesByUid[studentUid]
            if (byUid != null && !byUid.bitmap.isRecycled) {
                if (photoUri.isNullOrBlank() || byUid.photoUri == photoUri) {
                    return byUid.bitmap
                }
            }
        }
        if (!photoUri.isNullOrBlank()) {
            val byUri = entriesByUri[photoUri]
            if (byUri != null && !byUri.bitmap.isRecycled) {
                return byUri.bitmap
            }
        }
        return null
    }

    fun getImageBitmap(studentUid: String? = null, photoUri: String? = null): ImageBitmap? {
        if (!studentUid.isNullOrBlank()) {
            val byUid = entriesByUid[studentUid]
            if (byUid != null && !byUid.bitmap.isRecycled) {
                if (photoUri.isNullOrBlank() || byUid.photoUri == photoUri) {
                    return byUid.imageBitmap
                }
            }
        }
        if (!photoUri.isNullOrBlank()) {
            val byUri = entriesByUri[photoUri]
            if (byUri != null && !byUri.bitmap.isRecycled) {
                return byUri.imageBitmap
            }
        }
        return null
    }

    fun getCompactJpegBytes(studentUid: String? = null, photoUri: String? = null): ByteArray? {
        if (!studentUid.isNullOrBlank()) {
            val byUid = entriesByUid[studentUid]
            if (byUid != null && (photoUri.isNullOrBlank() || byUid.photoUri == photoUri)) {
                return byUid.compactJpegBytes
            }
        }
        if (!photoUri.isNullOrBlank()) {
            return entriesByUri[photoUri]?.compactJpegBytes
        }
        return null
    }

    fun getCachedSignature(studentUid: String): String? = entriesByUid[studentUid]?.signature

    fun cachedCount(): Int = entriesByUid.size

    fun getCampusBackdropImageBitmap(): ImageBitmap? = cachedCampusBackdropImage

    fun getCampusBackdropBitmap(targetWidth: Int, targetHeight: Int): Bitmap? {
        val current = cachedCampusBackdrop
        val currentSize = cachedCampusBackdropSize
        if (current != null && !current.isRecycled && currentSize == (targetWidth to targetHeight)) {
            return current
        }
        return null
    }

    suspend fun preloadCampusBackdrop(
        context: Context,
        targetWidth: Int = 1280,
        targetHeight: Int = 720
    ) = withContext(Dispatchers.IO) {
        val existing = cachedCampusBackdrop
        if (existing != null && !existing.isRecycled && cachedCampusBackdropSize == (targetWidth to targetHeight)) {
            return@withContext
        }
        runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.img_ecole_accueil_1796324527153)
                ?: return@runCatching
            val scaled = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(scaled)
            val scale = max(targetWidth.toFloat() / raw.width, targetHeight.toFloat() / raw.height)
            val dx = (targetWidth - raw.width * scale) / 2f
            val dy = (targetHeight - raw.height * scale) / 2f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            canvas.drawBitmap(raw, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
            raw.recycle()
            cachedCampusBackdrop = scaled
            cachedCampusBackdropSize = targetWidth to targetHeight
            cachedCampusBackdropImage = scaled.asImageBitmap()
        }
    }

    suspend fun preloadStudents(
        context: Context,
        students: List<StudentEntity>
    ) = withContext(Dispatchers.IO) {
        val activeWithPhotos = students
            .filter { it.isActive && !it.profilePhotoUri.isNullOrBlank() }
            .take(MAX_CACHED_STUDENTS)

        val validUids = activeWithPhotos.mapTo(HashSet()) { it.studentUid }
        val validUris = activeWithPhotos.mapNotNullTo(HashSet()) { it.profilePhotoUri }

        // Evict deleted or photo-cleared students
        entriesByUid.keys.toList().forEach { uid ->
            if (uid !in validUids) {
                entriesByUid.remove(uid)
            }
        }
        entriesByUri.keys.toList().forEach { uri ->
            if (uri !in validUris) {
                entriesByUri.remove(uri)
            }
        }

        for (student in activeWithPhotos) {
            val uri = student.profilePhotoUri ?: continue
            val existing = entriesByUid[student.studentUid]
            if (existing != null && existing.photoUri == uri && !existing.bitmap.isRecycled) {
                continue
            }
            val decoded = decodeCenterCroppedSquare(context, uri, TARGET_AVATAR_PX) ?: continue
            val jpegBytes = compressSquareJpeg(decoded)
            val sig = computePhotoSignature(uri, jpegBytes.size)
            val entry = CachedAvatarEntry(
                studentUid = student.studentUid,
                photoUri = uri,
                signature = sig,
                bitmap = decoded,
                imageBitmap = decoded.asImageBitmap(),
                compactJpegBytes = jpegBytes
            )
            entriesByUid[student.studentUid] = entry
            entriesByUri[uri] = entry
        }
    }

    /**
     * Stores a pre-synced student photo received over LAN on the TV receiver into RAM
     * and mirrors it in `cacheDir/tv_photo_cache` for instant reuse.
     */
    fun putFromSyncedBytes(
        context: Context,
        studentUid: String,
        photoUri: String?,
        bytes: ByteArray
    ): CachedAvatarEntry? {
        if (bytes.isEmpty()) return null
        val decoded = runCatching {
            val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            cropCenterSquare(raw, TARGET_AVATAR_PX).also { cropped ->
                if (cropped !== raw) raw.recycle()
            }
        }.getOrNull() ?: return null

        val sig = computePhotoSignature(photoUri ?: studentUid, bytes.size)
        val entry = CachedAvatarEntry(
            studentUid = studentUid,
            photoUri = photoUri,
            signature = sig,
            bitmap = decoded,
            imageBitmap = decoded.asImageBitmap(),
            compactJpegBytes = bytes
        )
        if (studentUid.isNotBlank()) {
            entriesByUid[studentUid] = entry
        }
        if (!photoUri.isNullOrBlank()) {
            entriesByUri[photoUri] = entry
        }

        // Persist lightweight thumbnail in TV local cache folder so restarts are instant too
        if (studentUid.isNotBlank()) {
            runCatching {
                val cacheDir = File(context.cacheDir, TV_LOCAL_CACHE_DIR).apply { mkdirs() }
                val safeName = studentUid.replace(Regex("[^A-Za-z0-9._-]"), "_")
                FileOutputStream(File(cacheDir, "$safeName.jpg")).use { out ->
                    out.write(bytes)
                }
            }
        }
        return entry
    }

    /**
     * Restores previously synced TV thumbnails from `cacheDir/tv_photo_cache` into RAM
     * immediately when the TV display screen opens.
     */
    suspend fun warmTvLocalDiskCacheIntoMemory(context: Context) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, TV_LOCAL_CACHE_DIR)
        if (!dir.exists() || !dir.isDirectory) return@withContext
        val files = dir.listFiles { f -> f.isFile && f.extension.equals("jpg", ignoreCase = true) }
            ?: return@withContext
        for (file in files.take(MAX_CACHED_STUDENTS)) {
            val uid = file.nameWithoutExtension
            if (entriesByUid.containsKey(uid)) continue
            runCatching {
                val bytes = file.readBytes()
                if (bytes.isNotEmpty()) {
                    putFromSyncedBytes(context, uid, null, bytes)
                }
            }
        }
    }

    fun collectSyncPayloads(students: List<StudentEntity>): List<Triple<String, String?, String>> {
        val payloads = mutableListOf<Triple<String, String?, String>>()
        for (stu in students) {
            if (!stu.isActive || stu.profilePhotoUri.isNullOrBlank()) continue
            val entry = entriesByUid[stu.studentUid] ?: entriesByUri[stu.profilePhotoUri] ?: continue
            payloads.add(Triple(stu.studentUid, stu.profilePhotoUri, entry.signature))
        }
        return payloads
    }

    private fun decodeCenterCroppedSquare(context: Context, photoUri: String, targetPx: Int): Bitmap? {
        return runCatching {
            val parsed = Uri.parse(photoUri)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openPhotoStream(context, parsed, photoUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                val minSide = minOf(boundsOpts.outWidth, boundsOpts.outHeight)
                while (minSide / (sampleSize * 2) >= targetPx) {
                    sampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = openPhotoStream(context, parsed, photoUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val cropped = cropCenterSquare(raw, targetPx)
            if (cropped !== raw) {
                raw.recycle()
            }
            cropped
        }.getOrNull()
    }

    private fun openPhotoStream(context: Context, parsed: Uri, rawUri: String) =
        if (parsed.scheme.isNullOrBlank()) {
            File(rawUri).takeIf { it.exists() }?.inputStream()
        } else {
            context.contentResolver.openInputStream(parsed)
        }

    private fun cropCenterSquare(source: Bitmap, targetPx: Int): Bitmap {
        val out = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val srcW = source.width.toFloat().coerceAtLeast(1f)
        val srcH = source.height.toFloat().coerceAtLeast(1f)
        val scale = max(targetPx / srcW, targetPx / srcH)
        val dx = (targetPx - srcW * scale) / 2f
        val dy = (targetPx - srcH * scale) / 2f
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        canvas.drawBitmap(source, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        return out
    }

    private fun compressSquareJpeg(bitmap: Bitmap): ByteArray {
        val out = ByteArrayOutputStream(16_384)
        bitmap.compress(Bitmap.CompressFormat.JPEG, SYNC_JPEG_QUALITY, out)
        return out.toByteArray()
    }
}
