package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.CompressionConfig
import com.example.model.CompressionResultInfo
import com.example.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageCompressor {

    data class CompressedPayload(
        val bytes: ByteArray,
        val bitmap: Bitmap,
        val info: CompressionResultInfo
    )

    /**
     * Compresses the bitmap according to CompressionConfig.
     * Supports Target KB mode (smart iterative compression) or manual quality/scale settings.
     */
    suspend fun compressBitmap(
        sourceBitmap: Bitmap,
        config: CompressionConfig
    ): CompressedPayload = withContext(Dispatchers.Default) {
        val originalStream = ByteArrayOutputStream()
        sourceBitmap.compress(Bitmap.CompressFormat.JPEG, 100, originalStream)
        val originalBytesSize = originalStream.size().toLong()

        if (config.targetKb != null && config.targetKb > 0) {
            return@withContext compressToTargetKb(
                sourceBitmap,
                config.targetKb * 1024L,
                config.format,
                originalBytesSize
            )
        }

        // Manual compression
        val scalePercent = config.scalePercent.coerceIn(10, 100)
        val targetWidth = config.customWidth ?: ((sourceBitmap.width * scalePercent) / 100).coerceAtLeast(1)
        val targetHeight = config.customHeight ?: ((sourceBitmap.height * scalePercent) / 100).coerceAtLeast(1)

        val resizedBitmap = if (targetWidth != sourceBitmap.width || targetHeight != sourceBitmap.height) {
            Bitmap.createScaledBitmap(sourceBitmap, targetWidth, targetHeight, true)
        } else {
            sourceBitmap
        }

        val compressFormat = when (config.format) {
            ExportFormat.JPEG -> Bitmap.CompressFormat.JPEG
            ExportFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            ExportFormat.PNG -> Bitmap.CompressFormat.PNG
        }

        val quality = if (config.format == ExportFormat.PNG) 100 else config.quality.coerceIn(1, 100)

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(compressFormat, quality, outputStream)
        val compressedBytes = outputStream.toByteArray()

        val decompressedBitmap = BitmapFactory.decodeByteArray(compressedBytes, 0, compressedBytes.size)
            ?: resizedBitmap

        val info = CompressionResultInfo(
            originalSizeBytes = originalBytesSize,
            compressedSizeBytes = compressedBytes.size.toLong(),
            originalWidth = sourceBitmap.width,
            originalHeight = sourceBitmap.height,
            outputWidth = targetWidth,
            outputHeight = targetHeight,
            format = config.format,
            quality = quality
        )

        CompressedPayload(
            bytes = compressedBytes,
            bitmap = decompressedBitmap,
            info = info
        )
    }

    /**
     * Smart optimizer that iteratively tunes quality and dimensions to hit exact max target bytes.
     */
    private fun compressToTargetKb(
        source: Bitmap,
        targetBytes: Long,
        format: ExportFormat,
        originalBytesSize: Long
    ): CompressedPayload {
        var lowQuality = 10
        var highQuality = 95
        var bestBytes: ByteArray? = null
        var bestQuality = 85
        var currentScale = 1.0f

        val compressFormat = when (format) {
            ExportFormat.JPEG -> Bitmap.CompressFormat.JPEG
            ExportFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            ExportFormat.PNG -> Bitmap.CompressFormat.PNG
        }

        var scaledBitmap = source

        // Try reducing dimensions first if target is very small (< 20% of original)
        if (targetBytes < originalBytesSize * 0.25f && originalBytesSize > 1_000_000) {
            currentScale = 0.7f
            scaledBitmap = Bitmap.createScaledBitmap(
                source,
                (source.width * currentScale).toInt().coerceAtLeast(10),
                (source.height * currentScale).toInt().coerceAtLeast(10),
                true
            )
        }

        // Binary search for optimal quality
        for (attempt in 0..7) {
            val midQuality = (lowQuality + highQuality) / 2
            val stream = ByteArrayOutputStream()
            scaledBitmap.compress(compressFormat, midQuality, stream)
            val bytes = stream.toByteArray()

            if (bytes.size <= targetBytes) {
                bestBytes = bytes
                bestQuality = midQuality
                lowQuality = midQuality + 1 // try higher quality to get closer to target
            } else {
                highQuality = midQuality - 1
            }

            if (lowQuality > highQuality) break
        }

        // If quality 10 is still too large, downscale image resolution further
        if (bestBytes == null || bestBytes.size > targetBytes) {
            for (scaleStep in listOf(0.6f, 0.45f, 0.3f, 0.2f)) {
                scaledBitmap = Bitmap.createScaledBitmap(
                    source,
                    (source.width * scaleStep).toInt().coerceAtLeast(10),
                    (source.height * scaleStep).toInt().coerceAtLeast(10),
                    true
                )
                val stream = ByteArrayOutputStream()
                scaledBitmap.compress(compressFormat, 65, stream)
                val bytes = stream.toByteArray()
                bestBytes = bytes
                bestQuality = 65
                if (bytes.size <= targetBytes) {
                    break
                }
            }
        }

        val finalBytes = bestBytes ?: run {
            val fallback = ByteArrayOutputStream()
            source.compress(compressFormat, 50, fallback)
            fallback.toByteArray()
        }

        val decodedBitmap = BitmapFactory.decodeByteArray(finalBytes, 0, finalBytes.size) ?: scaledBitmap

        val info = CompressionResultInfo(
            originalSizeBytes = originalBytesSize,
            compressedSizeBytes = finalBytes.size.toLong(),
            originalWidth = source.width,
            originalHeight = source.height,
            outputWidth = scaledBitmap.width,
            outputHeight = scaledBitmap.height,
            format = format,
            quality = bestQuality
        )

        return CompressedPayload(finalBytes, decodedBitmap, info)
    }

    /**
     * Saves compressed image bytes into local cache or public pictures gallery.
     */
    suspend fun saveImageToGallery(
        context: Context,
        bytes: ByteArray,
        format: ExportFormat,
        fileNamePrefix: String = "PhotoForge"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.${format.extension}"
            val mimeType = format.mimeType

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PhotoForge")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

                resolver.openOutputStream(uri)?.use { os ->
                    os.write(bytes)
                    os.flush()
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                Result.success(uri)
            } else {
                // Fallback for older APIs
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val appDir = File(dir, "PhotoForge").apply { if (!exists()) mkdirs() }
                val file = File(appDir, fileName)
                FileOutputStream(file).use { fos ->
                    fos.write(bytes)
                    fos.flush()
                }
                Result.success(Uri.fromFile(file))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Writes to cache file for sharing intent.
     */
    suspend fun writeToCache(context: Context, bytes: ByteArray, format: ExportFormat): File = withContext(Dispatchers.IO) {
        val cacheDir = File(context.cacheDir, "shared_images").apply { if (!exists()) mkdirs() }
        val file = File(cacheDir, "PhotoForge_${System.currentTimeMillis()}.${format.extension}")
        FileOutputStream(file).use { fos ->
            fos.write(bytes)
            fos.flush()
        }
        file
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
            else -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
