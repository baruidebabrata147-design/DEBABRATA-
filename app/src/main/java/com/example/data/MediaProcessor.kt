package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

data class ProcessedVideo(
    val posterBase64: String,
    val localPath: String,
    val durationMs: Long
)

object MediaProcessor {
    // Firestore rule caps mediaDataBase64 at 300,000 chars (~215 KB raw JPEG)
    private const val MAX_IMAGE_DIM = 720
    private const val MAX_BASE64_CHARS = 280_000
    private const val MAX_VIDEO_COPY_BYTES = 45L * 1024L * 1024L // 45 MB safety cap

    private val bitmapCache = object : LruCache<Int, ImageBitmap>(24) {}

    fun decodeBase64Image(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        val key = base64.hashCode()
        bitmapCache.get(key)?.let { return it }
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            bitmapCache.put(key, imageBitmap)
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    suspend fun compressPhotoToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
                var sampleSize = 1
                while (largest / sampleSize > MAX_IMAGE_DIM * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image"))

                val rotated = applyExifRotation(context, uri, rawBitmap)
                val scaled = scaleDown(rotated, MAX_IMAGE_DIM)
                val encoded = encodeWithinLimit(scaled)
                if (scaled !== rotated) scaled.recycle()
                if (rotated !== rawBitmap) rotated.recycle()
                rawBitmap.recycle()

                if (encoded.length > MAX_BASE64_CHARS) {
                    Result.failure(IllegalStateException("Image is too large to upload"))
                } else {
                    Result.success(encoded)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun processPickedVideo(context: Context, uri: Uri): Result<ProcessedVideo> =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val durationMs = (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L).coerceIn(0L, 600_000L)
                val frame = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: return@withContext Result.failure(IllegalStateException("Unable to read video thumbnail"))

                val scaled = scaleDown(frame, MAX_IMAGE_DIM)
                val posterBase64 = encodeWithinLimit(scaled)
                if (scaled !== frame) scaled.recycle()
                frame.recycle()

                val videosDir = File(context.filesDir, "videos").apply { mkdirs() }
                val outFile = File(videosDir, "mehfil_${UUID.randomUUID()}.mp4")
                var copiedBytes = 0L
                val savedPath = try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(outFile).use { output ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                copiedBytes += read
                                if (copiedBytes > MAX_VIDEO_COPY_BYTES) {
                                    throw IllegalStateException("Video too large to cache locally")
                                }
                                output.write(buffer, 0, read)
                            }
                        }
                    }
                    if (copiedBytes > 0L) outFile.absolutePath else ""
                } catch (_: Exception) {
                    if (outFile.exists()) outFile.delete()
                    ""
                }

                Result.success(
                    ProcessedVideo(
                        posterBase64 = posterBase64,
                        localPath = savedPath,
                        durationMs = durationMs
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap
            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) {
            bitmap
        }
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val width = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val height = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun encodeWithinLimit(bitmap: Bitmap): String {
        val qualities = listOf(78, 66, 54, 42, 30)
        var lastEncoded = ""
        for (q in qualities) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            lastEncoded = encoded
            if (encoded.length <= MAX_BASE64_CHARS) return encoded
        }
        return lastEncoded
    }
}
