/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 ItsZikz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.zikz.bluvlauncher.game.recorder

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import java.nio.ByteBuffer
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.util.Log
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import com.zikz.bluvlauncher.setting.AllSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "GameRecorder"
private const val MIN_VIDEO_BIT_RATE = 1_000_000L
private const val MAX_VIDEO_BIT_RATE = 60_000_000L

object GameRecorder {
    private val _state = MutableStateFlow(RecordingState.IDLE)
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val timerScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null
    @Volatile private var accumulatedMs = 0L
    @Volatile private var resumeTimeMs = 0L

    @Volatile private var recorder: MediaRecorder? = null
    @Volatile private var inputSurface: android.view.Surface? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null
    private val isCapturing = AtomicBoolean(false)
    @Volatile private var pendingUri: android.net.Uri? = null
    @Volatile private var pendingFile: File? = null

    // Output options (read from settings when recording starts)
    @Volatile private var frameIntervalNs = 33_333_333L
    @Volatile private var nextFrameAtNs = 0L
    @Volatile private var outWidth = 0
    @Volatile private var outHeight = 0
    private var frameBitmap: Bitmap? = null
    private val scalePaint = Paint(Paint.FILTER_BITMAP_FLAG)

    // Audio internal game (AudioPlaybackCapture)
    @Volatile private var projection: MediaProjection? = null
    @Volatile private var audioCapture: GameAudioCapture? = null
    @Volatile private var videoTemp: File? = null
    @Volatile private var audioTemp: File? = null

    /** Called when the system stops the MediaProjection (e.g. the user revokes permission). */
    fun onProjectionStopped() {
        audioCapture?.stop()
        audioCapture = null
        projection = null
    }

    /** Output size: [RecorderResolution.NATIVE] follows the game view, otherwise the short side is the chosen height. */
    private fun computeOutputSize(viewW: Int, viewH: Int): Pair<Int, Int> {
        val target = AllSettings.recorderResolution.getValue().height
        var w = viewW
        var h = viewH
        if (target > 0) {
            //the short side of the video is the chosen height, the long side keeps the aspect ratio
            if (viewW >= viewH) {
                h = target
                w = (viewW.toLong() * target / viewH).toInt()
            } else {
                w = target
                h = (viewH.toLong() * target / viewW).toInt()
            }
        }
        return Pair((w.coerceAtLeast(2) / 2) * 2, (h.coerceAtLeast(2) / 2) * 2)
    }

    fun start(context: Context, withMic: Boolean = false, projection: MediaProjection? = null) {
        if (_state.value != RecordingState.IDLE) return

        val view = GameSurfaceRegistry.getView()
        if (view == null) {
            Log.e(TAG, "No game surface registered — cannot start recording")
            return
        }

        val (w, h) = computeOutputSize(view.width.coerceAtLeast(2), view.height.coerceAtLeast(2))
        val fps = AllSettings.recorderFps.getValue().fps
        val bitRate = (w.toLong() * h * fps * AllSettings.recorderQuality.getValue().bitsPerPixel)
            .toLong().coerceIn(MIN_VIDEO_BIT_RATE, MAX_VIDEO_BIT_RATE).toInt()

        try {
            val (uri, file) = createOutputEntry(context)
            pendingUri = uri
            pendingFile = file

            outWidth = w
            outHeight = h
            frameIntervalNs = 1_000_000_000L / fps
            nextFrameAtNs = 0L

            val internalAudio = projection != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            this.projection = projection
            if (internalAudio) {
                videoTemp = File(context.cacheDir, "bluv_rec_video.mp4").also { it.delete() }
                audioTemp = File(context.cacheDir, "bluv_rec_audio.m4a").also { it.delete() }
            } else {
                videoTemp = null
                audioTemp = null
            }

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.apply {
                if (withMic && !internalAudio) setAudioSource(MediaRecorder.AudioSource.MIC)
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                if (withMic && !internalAudio) {
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioEncodingBitRate(128_000)
                    setAudioSamplingRate(44_100)
                }
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                setVideoSize(w, h)
                setVideoFrameRate(fps)
                setVideoEncodingBitRate(bitRate)
                if (internalAudio) {
                    setOutputFile(videoTemp!!.path)
                } else {
                    setOutputFile(
                        context.contentResolver.openFileDescriptor(uri, "w")!!.fileDescriptor
                    )
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaRecorder error what=$what extra=$extra")
                    cleanup()
                }
                prepare()
            }

            inputSurface = rec.surface
            recorder = rec
            rec.start()

            if (internalAudio && projection != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    audioCapture = GameAudioCapture(projection, audioTemp!!).also { it.start() }
                } catch (e: Exception) {
                    Log.e(TAG, "Internal audio unavailable, recording video only: ${e.message}")
                    audioCapture = null
                }
            }

            //low priority so the capture does not compete with the game render thread
            captureThread = HandlerThread("GameRecorder-Capture", android.os.Process.THREAD_PRIORITY_BACKGROUND).also { it.start() }
            captureHandler = Handler(captureThread!!.looper)

            isCapturing.set(true)
            _state.value = RecordingState.RECORDING

            accumulatedMs = 0L
            resumeTimeMs = System.currentTimeMillis()
            _elapsedMs.value = 0L
            startTimerTick()

            scheduleNextFrame()

            Log.i(TAG, "Recording started ${w}x${h}@$fps ${bitRate / 1000}kbps mic=$withMic")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording: ${e.message}")
            cleanup()
        }
    }

    fun pause() {
        if (_state.value != RecordingState.RECORDING) return
        try {
            recorder?.pause()
            audioCapture?.paused = true
            accumulatedMs += System.currentTimeMillis() - resumeTimeMs
            timerJob?.cancel()
            timerJob = null
            _state.value = RecordingState.PAUSED
            Log.i(TAG, "Recording paused at ${accumulatedMs}ms")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to pause: ${e.message}")
        }
    }

    fun resume() {
        if (_state.value != RecordingState.PAUSED) return
        try {
            recorder?.resume()
            audioCapture?.paused = false
            resumeTimeMs = System.currentTimeMillis()
            startTimerTick()
            _state.value = RecordingState.RECORDING
            nextFrameAtNs = 0L
            scheduleNextFrame()
            Log.i(TAG, "Recording resumed")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resume: ${e.message}")
        }
    }

    fun stopAndSave(context: Context) {
        val current = _state.value
        if (current == RecordingState.IDLE || current == RecordingState.STOPPING) return
        _state.value = RecordingState.STOPPING
        isCapturing.set(false)

        timerJob?.cancel()
        timerJob = null

        captureHandler?.post { finalise(context) }
            ?: run { finalise(context) }
    }

    private fun scheduleNextFrame() {
        if (!isCapturing.get() || _state.value != RecordingState.RECORDING) return
        val now = System.nanoTime()
        if (nextFrameAtNs == 0L) nextFrameAtNs = now
        nextFrameAtNs += frameIntervalNs
        if (nextFrameAtNs < now) nextFrameAtNs = now //fell behind: do not catch up with a burst
        captureHandler?.postDelayed({ captureFrame() }, (nextFrameAtNs - now) / 1_000_000L)
    }

    private fun captureFrame() {
        if (!isCapturing.get()) return
        if (_state.value != RecordingState.RECORDING) return

        val view = GameSurfaceRegistry.getView()
        val surface = inputSurface
        if (view == null || surface == null) { scheduleNextFrame(); return }

        when (view) {
            is SurfaceView -> captureFromSurfaceView(view, surface)
            is TextureView -> captureFromTextureView(view, surface)
            else           -> scheduleNextFrame()
        }
    }

    private fun captureFromSurfaceView(sv: SurfaceView, out: android.view.Surface) {
        val handler = captureHandler ?: return
        //PixelCopy scales straight to the output size, so a lower resolution means less copy work
        val bmp = obtainFrameBitmap(outWidth.coerceAtLeast(2), outHeight.coerceAtLeast(2))
        PixelCopy.request(sv, bmp, { result ->
            if (result == PixelCopy.SUCCESS) drawToSurface(bmp, out)
            scheduleNextFrame()
        }, handler)
    }

    private fun captureFromTextureView(tv: TextureView, out: android.view.Surface) {
        val bmp = obtainFrameBitmap(outWidth.coerceAtLeast(2), outHeight.coerceAtLeast(2))
        if (tv.getBitmap(bmp) != null) drawToSurface(bmp, out)
        scheduleNextFrame()
    }

    /** Bitmap reused between frames (only touched from the capture thread). */
    private fun obtainFrameBitmap(w: Int, h: Int): Bitmap {
        val cur = frameBitmap
        if (cur != null && cur.width == w && cur.height == h && !cur.isRecycled) return cur
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { frameBitmap = it }
    }

    @Suppress("DEPRECATION")
    private fun drawToSurface(bmp: Bitmap, surface: android.view.Surface) {
        runCatching {
            val canvas = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) surface.lockHardwareCanvas()
                else surface.lockCanvas(null)
            } catch (_: Exception) {
                surface.lockCanvas(null)
            }
            canvas.drawBitmap(bmp, null, Rect(0, 0, canvas.width, canvas.height), scalePaint)
            surface.unlockCanvasAndPost(canvas)
        }.onFailure { Log.w(TAG, "drawToSurface failed: ${it.message}") }
    }

    private fun startTimerTick() {
        timerJob?.cancel()
        timerJob = timerScope.launch {
            while (isActive) {
                _elapsedMs.value = accumulatedMs + (System.currentTimeMillis() - resumeTimeMs)
                delay(250L)
            }
        }
    }

    private fun finalise(context: Context) {
        try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            inputSurface?.release()
            inputSurface = null

            audioCapture?.stop()
            audioCapture = null
            val video = videoTemp
            val uriForMux = pendingUri
            if (video != null && uriForMux != null && video.exists()) {
                try {
                    mux(context, video, audioTemp, uriForMux)
                } catch (e: Exception) {
                    Log.e(TAG, "Mux failed: ${e.message}")
                }
            }

            pendingUri?.let { uri ->
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                try {
                    context.contentResolver.update(uri, values, null, null)
                    Log.i(TAG, "Recording saved: $uri")
                } catch (e: Exception) {
                    Log.e(TAG, "MediaStore update failed: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Finalise error: ${e.message}")
        } finally {
            releaseAudioResources(context)
            captureThread?.quit()
            captureThread = null
            captureHandler = null
            frameBitmap = null
            pendingUri = null
            pendingFile = null
            timerJob?.cancel()
            timerJob = null
            _elapsedMs.value = 0L
            accumulatedMs = 0L
            _state.value = RecordingState.IDLE
        }
    }

    private fun cleanup() {
        isCapturing.set(false)
        runCatching { audioCapture?.stop() }
        audioCapture = null
        runCatching { projection?.stop() }
        projection = null
        videoTemp?.delete(); videoTemp = null
        audioTemp?.delete(); audioTemp = null
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        runCatching { inputSurface?.release() }
        inputSurface = null
        captureThread?.quit()
        captureThread = null
        captureHandler = null
        frameBitmap = null
        timerJob?.cancel()
        timerJob = null
        _elapsedMs.value = 0L
        accumulatedMs = 0L
        _state.value = RecordingState.IDLE
    }

    private fun releaseAudioResources(context: Context) {
        runCatching { projection?.stop() }
        projection = null
        videoTemp?.delete(); videoTemp = null
        audioTemp?.delete(); audioTemp = null
        runCatching { AudioCaptureService.stop(context) }
    }

    /** Muxes the (silent) video and the game audio (AAC) into a single MP4 in MediaStore. */
    private fun mux(context: Context, video: File, audio: File?, uri: android.net.Uri) {
        val vEx = MediaExtractor().apply { setDataSource(video.path) }
        val aEx = audio?.takeIf { it.exists() && it.length() > 0 }?.let { f ->
            MediaExtractor().apply { setDataSource(f.path) }
        }
        fun select(ex: MediaExtractor, prefix: String): Pair<Int, MediaFormat>? {
            for (i in 0 until ex.trackCount) {
                val f = ex.getTrackFormat(i)
                if (f.getString(MediaFormat.KEY_MIME)?.startsWith(prefix) == true) { ex.selectTrack(i); return i to f }
            }
            return null
        }
        val v = select(vEx, "video/") ?: error("no video track")
        val a = aEx?.let { select(it, "audio/") }
        context.contentResolver.openFileDescriptor(uri, "rw")!!.use { pfd ->
            val muxer = MediaMuxer(pfd.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val vOut = muxer.addTrack(v.second)
            val aOut = a?.let { muxer.addTrack(it.second) }
            muxer.start()
            fun copy(ex: MediaExtractor, out: Int) {
                val buf = ByteBuffer.allocate(1 shl 20)
                val info = MediaCodec.BufferInfo()
                while (true) {
                    val size = ex.readSampleData(buf, 0)
                    if (size < 0) break
                    val flags = if (ex.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                    info.set(0, size, ex.sampleTime, flags)
                    muxer.writeSampleData(out, buf, info)
                    ex.advance()
                }
            }
            copy(vEx, vOut)
            if (aEx != null && aOut != null) copy(aEx, aOut)
            muxer.stop()
            muxer.release()
        }
        vEx.release()
        aEx?.release()
    }

    private fun createOutputEntry(context: Context): Pair<android.net.Uri, File> {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "BluvRec_$ts.mp4"
        val relPath = "Movies/Bluv Recordings"

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, relPath)
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Failed to create MediaStore entry for recording")

        val publicMovies = android.os.Environment.getExternalStoragePublicDirectory(
            android.os.Environment.DIRECTORY_MOVIES
        )
        val file = File(publicMovies, "Bluv Recordings/$fileName")
        return Pair(uri, file)
    }
}
