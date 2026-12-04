package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores explicit student profile photos selected via Android's zero-permission Photo Picker
 * inside app-private storage (`filesDir/profile_photos`).
 *
 * Strictly separated from live camera biometric recognition (which stores 0 camera photos).
 */
object ProfilePhotoStorage {
    const val DIRECTORY_NAME = "profile_photos"
    private const val MAX_DIMENSION_PX = 512

    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(context, sourceUri) ?: return@runCatching null
            val dir = File(context.filesDir, DIRECTORY_NAME).apply { mkdirs() }
            val targetFile = File(dir, "profile_${UUID.randomUUID()}.jpg")
            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
            targetFile.toURI().toString()
        }.getOrNull()
    }

    fun deletePhotoIfManaged(context: Context, photoUri: String?) {
        if (photoUri.isNullOrBlank()) return
        runCatching {
            val dir = File(context.filesDir, DIRECTORY_NAME).canonicalFile
            val path = if (photoUri.startsWith("file:")) {
                Uri.parse(photoUri).path
            } else {
                photoUri
            } ?: return@runCatching
            val target = File(path).canonicalFile
            if (target.path.startsWith(dir.path + File.separator) && target.exists()) {
                target.delete()
            }
        }
    }

    fun clearAllManagedPhotos(context: Context) {
        runCatching {
            File(context.filesDir, DIRECTORY_NAME).deleteRecursively()
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                if (width > MAX_DIMENSION_PX || height > MAX_DIMENSION_PX) {
                    val scale = MAX_DIMENSION_PX.toFloat() / maxOf(width, height).toFloat()
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        }

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val origW = boundsOptions.outWidth
        val origH = boundsOptions.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > MAX_DIMENSION_PX * 2 || origH / sampleSize > MAX_DIMENSION_PX * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val maxSide = maxOf(decoded.width, decoded.height)
        return if (maxSide > MAX_DIMENSION_PX) {
            val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
            val scaled = Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
            if (scaled !== decoded) decoded.recycle()
            scaled
        } else {
            decoded
        }
    }
}
