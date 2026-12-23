package com.abidarteam.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.joda.time.Days
import org.joda.time.LocalDate
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

class PhotoStorageRepository(private val context: Context) {

    private val dao: PhotoFrameDao = AppDatabase.getInstance(context).photoFrameDao()

    val allFrames: Flow<List<PhotoFrameEntity>> = dao.getAllFramesChronological()
    val latestFrame: Flow<PhotoFrameEntity?> = dao.getLatestFrame()

    private fun framesDir(): File {
        val dir = File(context.filesDir, "baby_frames")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun calculateWeekAndDay(
        startGy: Int,
        startGm: Int,
        startGd: Int,
        captureGy: Int,
        captureGm: Int,
        captureGd: Int
    ): Pair<Int, Int> {
        return try {
            val startDate = LocalDate(startGy, startGm, startGd)
            val captureDate = LocalDate(captureGy, captureGm, captureGd)
            val totalDays = Days.daysBetween(startDate, captureDate).days
            if (totalDays >= 0) {
                val inclusiveDays = totalDays + 1
                (inclusiveDays / 7) to (inclusiveDays % 7)
            } else {
                0 to 0
            }
        } catch (_: Exception) {
            0 to 0
        }
    }

    suspend fun getAllFramesSnapshot(): List<PhotoFrameEntity> = withContext(Dispatchers.IO) {
        dao.getAllFramesSnapshot()
    }

    suspend fun getLatestFrameSnapshot(): PhotoFrameEntity? = withContext(Dispatchers.IO) {
        dao.getLatestFrameSnapshot()
    }

    suspend fun saveCapturedFile(
        sourceFile: File,
        startGy: Int,
        startGm: Int,
        startGd: Int,
        captureGy: Int,
        captureGm: Int,
        captureGd: Int,
        note: String,
        deleteSourceAfterSave: Boolean = true
    ): Result<PhotoFrameEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(
                framesDir(),
                "frame_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
            )
            processAndSaveFile(sourceFile, destFile)
            if (deleteSourceAfterSave && sourceFile.exists() && sourceFile.absolutePath != destFile.absolutePath) {
                sourceFile.delete()
            }
            val (week, day) = calculateWeekAndDay(startGy, startGm, startGd, captureGy, captureGm, captureGd)
            val entity = PhotoFrameEntity(
                filePath = destFile.absolutePath,
                captureTimestamp = System.currentTimeMillis(),
                gYear = captureGy,
                gMonth = captureGm,
                gDay = captureGd,
                weekNumber = week,
                dayRemainder = day,
                note = note.trim()
            )
            val insertedId = dao.insertFrame(entity)
            entity.copy(id = insertedId)
        }
    }

    suspend fun importFromUri(
        sourceUri: Uri,
        startGy: Int,
        startGm: Int,
        startGd: Int,
        captureGy: Int,
        captureGm: Int,
        captureGd: Int,
        note: String = ""
    ): Result<PhotoFrameEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "import_tmp_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Cannot open selected image")

            try {
                saveCapturedFile(
                    sourceFile = tempFile,
                    startGy = startGy,
                    startGm = startGm,
                    startGd = startGd,
                    captureGy = captureGy,
                    captureGm = captureGm,
                    captureGd = captureGd,
                    note = note,
                    deleteSourceAfterSave = true
                ).getOrThrow()
            } finally {
                if (tempFile.exists()) {
                    tempFile.delete()
                }
            }
        }
    }

    suspend fun updateNote(frame: PhotoFrameEntity, newNote: String) = withContext(Dispatchers.IO) {
        dao.updateFrame(frame.copy(note = newNote.trim()))
    }

    suspend fun deleteFrame(frame: PhotoFrameEntity) = withContext(Dispatchers.IO) {
        dao.deleteFrame(frame)
        val file = File(frame.filePath)
        if (file.exists()) {
            file.delete()
        }
    }

    suspend fun exportFrameToGallery(frame: PhotoFrameEntity): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceFile = File(frame.filePath)
            require(sourceFile.exists()) { "Source frame file does not exist" }

            val fileName = "MyPregnancy_W${frame.weekNumber}_D${frame.dayRemainder}_${frame.captureTimestamp}.jpg"
            val resolver = context.contentResolver

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MyPregnancy")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val uri = resolver.insert(collection, contentValues)
                    ?: error("Failed to create MediaStore image entry")

                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceFile).use { input ->
                            input.copyTo(out)
                        }
                    } ?: error("Failed to open output stream for gallery image")

                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                    uri
                } catch (t: Throwable) {
                    resolver.delete(uri, null, null)
                    throw t
                }
            } else {
                @Suppress("DEPRECATION")
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val targetDir = File(picturesDir, "MyPregnancy")
                if (!targetDir.exists()) {
                    targetDir.mkdirs()
                }
                val destFile = File(targetDir, fileName)
                FileInputStream(sourceFile).use { input ->
                    FileOutputStream(destFile).use { out ->
                        input.copyTo(out)
                    }
                }
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    @Suppress("DEPRECATION")
                    put(MediaStore.Images.Media.DATA, destFile.absolutePath)
                }
                resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: Uri.fromFile(destFile)
            }
        }
    }

    private fun processAndSaveFile(sourceFile: File, destFile: File) {
        val exif = ExifInterface(sourceFile.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
        val maxDim = 1440
        var inSampleSize = 1
        val rawMax = max(bounds.outWidth, bounds.outHeight)
        while (rawMax / (inSampleSize * 2) >= maxDim) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOpts)
            ?: error("Unable to decode image file")

        val oriented = applyExifOrientation(decoded, orientation)
        if (oriented !== decoded) {
            decoded.recycle()
        }

        val finalBitmap = scaleDownIfNeeded(oriented, maxDim)
        if (finalBitmap !== oriented) {
            oriented.recycle()
        }

        FileOutputStream(destFile).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        finalBitmap.recycle()
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val currentMax = max(width, height)
        if (currentMax <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / currentMax.toFloat()
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.preScale(-1f, 1f)
                matrix.postRotate(270f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.preScale(-1f, 1f)
                matrix.postRotate(90f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
