package pro.sketchware.utility

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max

object SafeImageUtils {
    private const val MAX_SAVE_DIMENSION = 4096

    @JvmStatic
    fun decodeTransformedPreview(
        path: String?,
        exifRotation: Int,
        rotationDegrees: Int,
        scaleX: Int,
        scaleY: Int,
        maxDimension: Int,
    ): Bitmap? {
        val source = decodeSampledBitmap(path, maxDimension, maxDimension, Bitmap.Config.RGB_565)
            ?: return null

        return try {
            transform(source, normalizeRotation(exifRotation + rotationDegrees), scaleX, scaleY)
        } catch (_: OutOfMemoryError) {
            source.recycle()
            null
        }
    }

    @JvmStatic
    @Throws(IOException::class)
    fun writeTransformedPng(
        sourcePath: String,
        destPath: String,
        rotationDegrees: Int,
        scaleX: Int,
        scaleY: Int,
    ) {
        val source = decodeSampledBitmap(sourcePath, MAX_SAVE_DIMENSION, MAX_SAVE_DIMENSION, Bitmap.Config.ARGB_8888)
            ?: throw IOException("Unable to decode image: $sourcePath")

        val output = try {
            transform(source, normalizeRotation(rotationDegrees), scaleX, scaleY)
        } catch (error: OutOfMemoryError) {
            source.recycle()
            throw IOException("Image is too large: $sourcePath", error)
        }

        val destination = File(destPath)
        val parent = destination.parentFile
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw IOException("Unable to create image directory: $parent")
        }

        try {
            FileOutputStream(destination).use { stream ->
                output.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        } finally {
            if (output !== source) {
                output.recycle()
            }
            source.recycle()
        }
    }

    @JvmStatic
    fun readExifRotation(path: String?): Int {
        if (path.isNullOrEmpty()) {
            return 0
        }

        return try {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: IOException) {
            0
        }
    }

    @JvmStatic
    fun normalizeRotation(rotation: Int): Int {
        val normalized = rotation % 360
        return if (normalized < 0) normalized + 360 else normalized
    }

    private fun decodeSampledBitmap(
        path: String?,
        reqWidth: Int,
        reqHeight: Int,
        config: Bitmap.Config,
    ): Bitmap? {
        if (path.isNullOrEmpty()) {
            return null
        }

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        var sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
        while (sampleSize <= 64) {
            try {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = config
                }
                return BitmapFactory.decodeFile(path, options)
            } catch (_: OutOfMemoryError) {
                sampleSize *= 2
            }
        }
        return null
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        while (height / inSampleSize > reqHeight || width / inSampleSize > reqWidth) {
            inSampleSize *= 2
        }
        return max(1, inSampleSize)
    }

    private fun transform(source: Bitmap, rotationDegrees: Int, scaleX: Int, scaleY: Int): Bitmap {
        val safeScaleX = if (scaleX == 0) 1 else scaleX
        val safeScaleY = if (scaleY == 0) 1 else scaleY
        if (rotationDegrees == 0 && safeScaleX == 1 && safeScaleY == 1) {
            return source
        }

        val matrix = Matrix().apply {
            if (rotationDegrees != 0) {
                postRotate(rotationDegrees.toFloat())
            }
            if (safeScaleX != 1 || safeScaleY != 1) {
                postScale(safeScaleX.toFloat(), safeScaleY.toFloat())
            }
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }
}
