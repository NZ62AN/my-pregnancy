package com.abidarteam.timelapse

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.Surface
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.abidarteam.R
import com.abidarteam.data.PhotoFrameEntity
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.formatLocalizedDate
import com.abidarteam.ui.formatNumberLocalized
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class TimeLapseVideoExporter(private val context: Context) {

    companion object {
        const val VIDEO_WIDTH = 720
        const val VIDEO_HEIGHT = 960
        const val FPS = 10
        private const val BIT_RATE = 2_800_000
        private const val I_FRAME_INTERVAL = 1
        private const val EGL_RECORDABLE_ANDROID = 0x3142
    }

    suspend fun exportVideo(
        frames: List<PhotoFrameEntity>,
        babyBirthGy: Int,
        babyBirthGm: Int,
        babyBirthGd: Int,
        speedMultiplier: Float,
        showWatermark: Boolean,
        isJalali: Boolean,
        isFarsi: Boolean,
        strings: AppStrings,
        onProgress: (progress: Float, currentFrame: Int, totalFrames: Int) -> Unit
    ): VideoExportState = withContext(Dispatchers.IO) {
        if (frames.isEmpty()) {
            return@withContext VideoExportState.Error(strings.videoNoFramesError)
        }

        val outDir = File(context.cacheDir, "timelapse_videos").apply {
            if (!exists()) mkdirs()
        }
        val tempMp4File = File(outDir, "MyBaby_TimeLapse_${System.currentTimeMillis()}.mp4")
        val framesPerPhoto = (FPS / speedMultiplier).roundToInt().coerceIn(2, 24)
        val vazirmatnTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.vazirmatn_bold)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        try {
            renderMp4(
                frames = frames,
                babyBirthGy = babyBirthGy,
                babyBirthGm = babyBirthGm,
                babyBirthGd = babyBirthGd,
                outputFile = tempMp4File,
                framesPerPhoto = framesPerPhoto,
                showWatermark = showWatermark,
                isJalali = isJalali,
                isFarsi = isFarsi,
                strings = strings,
                typeface = vazirmatnTypeface,
                onProgress = onProgress
            )
        } catch (t: Throwable) {
            tempMp4File.delete()
            return@withContext VideoExportState.Error(
                t.localizedMessage ?: strings.videoExportErrorToast
            )
        }

        val galleryUri = saveMp4ToPublicMovies(tempMp4File)
        if (galleryUri != null) {
            VideoExportState.Success(
                outputUri = galleryUri,
                localCacheFile = tempMp4File,
                savedToPublicGallery = true
            )
        } else {
            VideoExportState.NeedsSaveLocation(tempMp4File)
        }
    }

    suspend fun copyTempFileToUri(
        tempFile: File,
        destinationUri: Uri
    ): VideoExportState = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                FileInputStream(tempFile).use { input ->
                    input.copyTo(out)
                }
            } ?: error("Cannot open destination URI")

            VideoExportState.Success(
                outputUri = destinationUri,
                localCacheFile = tempFile,
                savedToPublicGallery = false
            )
        }.getOrElse { error ->
            VideoExportState.Error(error.localizedMessage ?: "Failed to save video")
        }
    }

    private fun saveMp4ToPublicMovies(sourceFile: File): Uri? {
        val fileName = "MyBaby_TimeLapse_${System.currentTimeMillis()}.mp4"
        val resolver = context.contentResolver

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/MyPregnancy")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val uri = resolver.insert(collection, values) ?: return null
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceFile).use { input ->
                            input.copyTo(out)
                        }
                    } ?: return null
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } catch (e: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    null
                }
            } else {
                val hasWrite = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
                if (!hasWrite) return null

                @Suppress("DEPRECATION")
                val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                val targetDir = File(moviesDir, "MyPregnancy").apply { if (!exists()) mkdirs() }
                val destFile = File(targetDir, fileName)
                FileInputStream(sourceFile).use { input ->
                    FileOutputStream(destFile).use { out ->
                        input.copyTo(out)
                    }
                }
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    @Suppress("DEPRECATION")
                    put(MediaStore.Video.Media.DATA, destFile.absolutePath)
                }
                resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: Uri.fromFile(destFile)
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun renderMp4(
        frames: List<PhotoFrameEntity>,
        babyBirthGy: Int,
        babyBirthGm: Int,
        babyBirthGd: Int,
        outputFile: File,
        framesPerPhoto: Int,
        showWatermark: Boolean,
        isJalali: Boolean,
        isFarsi: Boolean,
        strings: AppStrings,
        typeface: Typeface,
        onProgress: (Float, Int, Int) -> Unit
    ) {
        val format = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC,
            VIDEO_WIDTH,
            VIDEO_HEIGHT
        ).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, I_FRAME_INTERVAL)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        var muxer: MediaMuxer? = null
        var eglRenderer: EglInputSurface? = null
        val frameBitmap = Bitmap.createBitmap(VIDEO_WIDTH, VIDEO_HEIGHT, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)

        try {
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            eglRenderer = EglInputSurface(inputSurface, VIDEO_WIDTH, VIDEO_HEIGHT)
            encoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            val frameDurationUs = 1_000_000L / FPS
            var videoFrameIdx = 0L
            val totalPhotos = frames.size

            frames.forEachIndexed { index, entity ->
                drawPhotoFrameBitmap(
                    canvas = frameCanvas,
                    entity = entity,
                    babyBirthGy = babyBirthGy,
                    babyBirthGm = babyBirthGm,
                    babyBirthGd = babyBirthGd,
                    index = index,
                    total = totalPhotos,
                    showWatermark = showWatermark,
                    isJalali = isJalali,
                    isFarsi = isFarsi,
                    strings = strings,
                    typeface = typeface
                )

                eglRenderer.uploadBitmap(frameBitmap)

                repeat(framesPerPhoto) {
                    val result = drainEncoder(
                        encoder = encoder,
                        muxer = muxer,
                        bufferInfo = bufferInfo,
                        trackIndex = trackIndex,
                        muxerStarted = muxerStarted,
                        endOfStream = false
                    )
                    trackIndex = result.first
                    muxerStarted = result.second

                    eglRenderer.drawCurrentTexture(videoFrameIdx * frameDurationUs * 1000L)
                    videoFrameIdx++
                }

                onProgress((index + 1).toFloat() / totalPhotos.toFloat(), index + 1, totalPhotos)
            }

            val result = drainEncoder(
                encoder = encoder,
                muxer = muxer,
                bufferInfo = bufferInfo,
                trackIndex = trackIndex,
                muxerStarted = muxerStarted,
                endOfStream = true
            )
            muxerStarted = result.second

            if (muxerStarted) {
                runCatching { muxer.stop() }
            }
        } finally {
            frameBitmap.recycle()
            runCatching { eglRenderer?.release() }
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            runCatching { muxer?.release() }
        }
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        trackIndex: Int,
        muxerStarted: Boolean,
        endOfStream: Boolean
    ): Pair<Int, Boolean> {
        var currentTrackIndex = trackIndex
        var isStarted = muxerStarted

        if (endOfStream) {
            encoder.signalEndOfInputStream()
        }

        while (true) {
            val status = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (isStarted) error("Output format changed after muxer started")
                currentTrackIndex = muxer.addTrack(encoder.outputFormat)
                muxer.start()
                isStarted = true
            } else if (status >= 0) {
                val encodedData = encoder.getOutputBuffer(status)
                    ?: error("Encoder output buffer was null")

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                    bufferInfo.size = 0
                }

                if (bufferInfo.size > 0) {
                    check(isStarted) { "Muxer has not started" }
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(currentTrackIndex, encodedData, bufferInfo)
                }

                encoder.releaseOutputBuffer(status, false)

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break
                }
            }
        }

        return currentTrackIndex to isStarted
    }

    private fun drawPhotoFrameBitmap(
        canvas: Canvas,
        entity: PhotoFrameEntity,
        babyBirthGy: Int,
        babyBirthGm: Int,
        babyBirthGd: Int,
        index: Int,
        total: Int,
        showWatermark: Boolean,
        isJalali: Boolean,
        isFarsi: Boolean,
        strings: AppStrings,
        typeface: Typeface
    ) {
        canvas.drawColor(Color.rgb(13, 23, 22))

        val photoBitmap = decodeScaledBitmap(entity.filePath, VIDEO_WIDTH, VIDEO_HEIGHT)
        if (photoBitmap != null) {
            val scale = min(
                VIDEO_WIDTH.toFloat() / photoBitmap.width.toFloat(),
                VIDEO_HEIGHT.toFloat() / photoBitmap.height.toFloat()
            )
            val drawnW = photoBitmap.width * scale
            val drawnH = photoBitmap.height * scale
            val left = (VIDEO_WIDTH - drawnW) / 2f
            val top = (VIDEO_HEIGHT - drawnH) / 2f
            val destRect = RectF(left, top, left + drawnW, top + drawnH)
            val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(photoBitmap, null, destRect, bitmapPaint)
            photoBitmap.recycle()
        }

        val dateText = formatLocalizedDate(
            gYear = entity.gYear,
            gMonth = entity.gMonth,
            gDay = entity.gDay,
            isJalali = isJalali,
            isFarsi = isFarsi
        )

        // Top-left date pill (Teal for Baby mode)
        drawPillText(
            canvas = canvas,
            text = dateText,
            xCenter = VIDEO_WIDTH * 0.25f,
            topY = 32f,
            maxWidth = VIDEO_WIDTH * 0.44f,
            textSizeSp = 24f,
            typeface = typeface,
            bgColor = Color.argb(190, 0, 137, 123)
        )

        // Top-right frame counter pill
        val countLabel = "${formatNumberLocalized(index + 1, isFarsi)} / ${formatNumberLocalized(total, isFarsi)}"
        drawPillText(
            canvas = canvas,
            text = countLabel,
            xCenter = VIDEO_WIDTH * 0.80f,
            topY = 32f,
            maxWidth = VIDEO_WIDTH * 0.30f,
            textSizeSp = 22f,
            typeface = typeface,
            bgColor = Color.argb(165, 0, 0, 0)
        )

        if (showWatermark) {
            val babyAge = com.abidarteam.ui.calculateBabyAge(
                birthGy = babyBirthGy,
                birthGm = babyBirthGm,
                birthGd = babyBirthGd,
                currentGy = entity.gYear,
                currentGm = entity.gMonth,
                currentGd = entity.gDay
            )
            val ageLine = strings.babyAgeShortFormat(babyAge)
            val combined = if (entity.note.isNotBlank()) {
                "$ageLine • $dateText\n${entity.note}"
            } else {
                "$ageLine • $dateText"
            }
            drawPillText(
                canvas = canvas,
                text = combined,
                xCenter = VIDEO_WIDTH / 2f,
                topY = VIDEO_HEIGHT - if (entity.note.isNotBlank()) 140f else 104f,
                maxWidth = VIDEO_WIDTH - 72f,
                textSizeSp = 26f,
                typeface = typeface,
                bgColor = Color.argb(185, 18, 12, 16)
            )
        }
    }

    private fun drawPillText(
        canvas: Canvas,
        text: String,
        xCenter: Float,
        topY: Float,
        maxWidth: Float,
        textSizeSp: Float,
        typeface: Typeface,
        bgColor: Int
    ) {
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = textSizeSp
            this.typeface = typeface
        }
        val innerMaxW = (maxWidth - 40f).toInt().coerceAtLeast(100)
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, textPaint, innerMaxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()

        var maxLineW = 0f
        for (i in 0 until layout.lineCount) {
            maxLineW = max(maxLineW, layout.getLineWidth(i))
        }
        val pillW = (maxLineW + 44f).coerceAtMost(maxWidth)
        val pillH = layout.height + 24f
        val left = (xCenter - pillW / 2f).coerceIn(16f, VIDEO_WIDTH - pillW - 16f)
        val rect = RectF(left, topY, left + pillW, topY + pillH)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)

        canvas.save()
        canvas.translate(left + (pillW - innerMaxW) / 2f, topY + 12f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun decodeScaledBitmap(path: String, reqW: Int, reqH: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        var inSample = 1
        while (opts.outWidth / (inSample * 2) >= reqW && opts.outHeight / (inSample * 2) >= reqH) {
            inSample *= 2
        }
        return BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = inSample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    }

    private class EglInputSurface(
        private val surface: Surface,
        private val width: Int,
        private val height: Int
    ) {
        private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        private var programId = 0
        private var textureId = 0
        private var posHandle = 0
        private var texHandle = 0

        private val vertexBuffer: FloatBuffer
        private val texBuffer: FloatBuffer

        init {
            val vertices = floatArrayOf(
                -1f, -1f,
                1f, -1f,
                -1f, 1f,
                1f, 1f
            )
            val texCoords = floatArrayOf(
                0f, 1f,
                1f, 1f,
                0f, 0f,
                1f, 0f
            )
            vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .put(vertices).apply { position(0) }
            texBuffer = ByteBuffer.allocateDirect(texCoords.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .put(texCoords).apply { position(0) }

            eglSetup()
            makeCurrent()
            setupGl()
        }

        private fun eglSetup() {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            check(eglDisplay != EGL14.EGL_NO_DISPLAY) { "Unable to get EGL14 display" }
            val version = IntArray(2)
            check(EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) { "Unable to initialize EGL14" }

            val config = chooseEglConfig(withRecordable = true)
                ?: chooseEglConfig(withRecordable = false)
                ?: error("Unable to find suitable EGLConfig")

            val contextAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            eglContext = EGL14.eglCreateContext(eglDisplay, config, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
            check(eglContext != EGL14.EGL_NO_CONTEXT) { "Failed to create EGL context" }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, config, surface, surfaceAttribs, 0)
            check(eglSurface != EGL14.EGL_NO_SURFACE) { "Failed to create EGL surface" }
        }

        private fun chooseEglConfig(withRecordable: Boolean): EGLConfig? {
            val attribs = if (withRecordable) {
                intArrayOf(
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL_RECORDABLE_ANDROID, 1,
                    EGL14.EGL_NONE
                )
            } else {
                intArrayOf(
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_NONE
                )
            }
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            return if (EGL14.eglChooseConfig(eglDisplay, attribs, 0, configs, 0, 1, numConfigs, 0) && numConfigs[0] > 0) {
                configs[0]
            } else {
                null
            }
        }

        private fun makeCurrent() {
            check(EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                "eglMakeCurrent failed"
            }
        }

        private fun setupGl() {
            val vertexShaderSrc = """
                attribute vec4 aPosition;
                attribute vec2 aTexCoord;
                varying vec2 vTexCoord;
                void main() {
                    gl_Position = aPosition;
                    vTexCoord = aTexCoord;
                }
            """.trimIndent()
            val fragmentShaderSrc = """
                precision mediump float;
                varying vec2 vTexCoord;
                uniform sampler2D uTexture;
                void main() {
                    gl_FragColor = texture2D(uTexture, vTexCoord);
                }
            """.trimIndent()

            val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderSrc)
            val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderSrc)
            programId = GLES20.glCreateProgram()
            GLES20.glAttachShader(programId, vShader)
            GLES20.glAttachShader(programId, fShader)
            GLES20.glLinkProgram(programId)

            posHandle = GLES20.glGetAttribLocation(programId, "aPosition")
            texHandle = GLES20.glGetAttribLocation(programId, "aTexCoord")

            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            textureId = textures[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glViewport(0, 0, width, height)
        }

        private fun compileShader(type: Int, src: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, src)
            GLES20.glCompileShader(shader)
            return shader
        }

        fun uploadBitmap(bitmap: Bitmap) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        }

        fun drawCurrentTexture(presentationTimeNs: Long) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glUseProgram(programId)

            GLES20.glEnableVertexAttribArray(posHandle)
            GLES20.glVertexAttribPointer(posHandle, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer)

            GLES20.glEnableVertexAttribArray(texHandle)
            GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 0, texBuffer)

            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, presentationTimeNs)
            EGL14.eglSwapBuffers(eglDisplay, eglSurface)
        }

        fun release() {
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                EGL14.eglDestroySurface(eglDisplay, eglSurface)
                EGL14.eglDestroyContext(eglDisplay, eglContext)
                EGL14.eglReleaseThread()
                EGL14.eglTerminate(eglDisplay)
            }
            surface.release()
            eglDisplay = EGL14.EGL_NO_DISPLAY
            eglContext = EGL14.EGL_NO_CONTEXT
            eglSurface = EGL14.EGL_NO_SURFACE
        }
    }
}
