/*
 * Bluv Launcher (based on Zalith Launcher 2 Plus: https://github.com/Star1xr/ZalithLauncher2Plus)
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Copyright (C) 2026 Zikz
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

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.projection.MediaProjection
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.File

private const val TAG = "GameAudioCapture"
private const val SAMPLE_RATE = 44_100
private const val CHANNELS = 2
private const val BYTES_PER_FRAME = 2 * CHANNELS

/**
 * Records internal game audio (sound played by this launcher's own game process)
 * using AudioPlaybackCapture + MediaProjection, encodes it to AAC and writes it to [outFile] (.m4a).
 * [GameRecorder] muxes the result with the video when recording stops.
 */
@RequiresApi(Build.VERSION_CODES.Q)
class GameAudioCapture(
    private val projection: MediaProjection,
    private val outFile: File
) {
    @Volatile private var running = false
    @Volatile var paused = false
    private var thread: Thread? = null

    /** Starts capturing. Throws if the permission or format is unavailable. */
    @android.annotation.SuppressLint("MissingPermission")
    fun start() {
        val config = AudioPlaybackCaptureConfiguration.Builder(projection)
            .addMatchingUsage(AudioAttributes.USAGE_GAME)
            .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
            .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
            .build()
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT)
        val record = AudioRecord.Builder()
            .setAudioPlaybackCaptureConfig(config)
            .setAudioFormat(format)
            .setBufferSizeInBytes(minBuf.coerceAtLeast(4096) * 4)
            .build()
        check(record.state == AudioRecord.STATE_INITIALIZED) { "AudioRecord not initialized" }

        val aacFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, CHANNELS).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        codec.configure(aacFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        outFile.parentFile?.mkdirs()
        outFile.delete()
        val muxer = MediaMuxer(outFile.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

        running = true
        record.startRecording()
        thread = Thread({ loop(record, codec, muxer) }, "GameAudioCapture").also { it.start() }
    }

    private fun loop(record: AudioRecord, codec: MediaCodec, muxer: MediaMuxer) {
        val buf = ByteArray(8192)
        val info = MediaCodec.BufferInfo()
        var totalFrames = 0L
        var track = -1
        var muxerStarted = false

        fun drain(endOfStream: Boolean) {
            while (true) {
                val idx = codec.dequeueOutputBuffer(info, if (endOfStream) 10_000 else 0)
                when {
                    idx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!endOfStream) return else if (!running) return
                    idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        track = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    idx >= 0 -> {
                        val out = codec.getOutputBuffer(idx)
                        if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) info.size = 0
                        if (info.size > 0 && muxerStarted && out != null) {
                            out.position(info.offset)
                            out.limit(info.offset + info.size)
                            muxer.writeSampleData(track, out, info)
                        }
                        codec.releaseOutputBuffer(idx, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                    }
                }
            }
        }

        try {
            while (running) {
                val n = record.read(buf, 0, buf.size)
                if (n <= 0 || paused) continue //while paused the data is discarded to stay in sync with the video
                val inIdx = codec.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    val ib = codec.getInputBuffer(inIdx)!!
                    ib.clear()
                    ib.put(buf, 0, n)
                    val pts = totalFrames * 1_000_000L / SAMPLE_RATE
                    codec.queueInputBuffer(inIdx, 0, n, pts, 0)
                    totalFrames += n / BYTES_PER_FRAME
                }
                drain(false)
            }
            // End of stream
            var eosIdx = codec.dequeueInputBuffer(50_000)
            if (eosIdx >= 0) {
                codec.queueInputBuffer(eosIdx, 0, 0, totalFrames * 1_000_000L / SAMPLE_RATE, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                drain(true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Audio loop failed: ${e.message}")
        } finally {
            runCatching { record.stop() }
            runCatching { record.release() }
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
            if (!muxerStarted) outFile.delete()
        }
    }

    /** Stops capturing and waits for the audio file to finish writing. */
    fun stop() {
        running = false
        runCatching { thread?.join(3000) }
        thread = null
    }
}
