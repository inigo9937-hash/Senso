package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import com.example.model.NoiseType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SensoryAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var noiseJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var currentNoiseType: NoiseType = NoiseType.NONE

    @Volatile
    private var currentVolume: Float = 0f

    @Volatile
    private var isNoisePlaying: Boolean = false

    private var mediaPlayer: MediaPlayer? = null
    private var loadedMusicUri: Uri? = null

    fun startOrUpdateNoise(noiseType: NoiseType, levelPercent: Int, attenuationDb: Int, enabled: Boolean) {
        currentNoiseType = noiseType
        val attenuationFactor = ((40 + attenuationDb).coerceIn(5, 40)) / 40f
        currentVolume = if (enabled && noiseType != NoiseType.NONE) {
            (levelPercent.coerceIn(0, 100) / 100f) * 0.45f * (0.5f + 0.5f * attenuationFactor)
        } else {
            0f
        }

        if (!enabled || noiseType == NoiseType.NONE || levelPercent <= 0) {
            stopNoise()
            return
        }

        if (!isNoisePlaying) {
            startNoiseLoop()
        }
    }

    private fun startNoiseLoop() {
        noiseJob?.cancel()
        isNoisePlaying = true
        noiseJob = scope.launch {
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            runCatching { track.play() }

            val samples = ShortArray(bufferSize / 2)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var b3 = 0.0
            var b4 = 0.0
            var b5 = 0.0
            var b6 = 0.0
            var brown = 0.0
            var rainPhase = 0.0
            var smoothedGain = 0.0f

            while (isActive && isNoisePlaying) {
                val type = currentNoiseType
                val targetGain = currentVolume
                for (i in samples.indices) {
                    smoothedGain += (targetGain - smoothedGain) * 0.002f
                    val white = Random.nextDouble(-1.0, 1.0)
                    val sample = when (type) {
                        NoiseType.NONE -> 0.0
                        NoiseType.WHITE -> white * 0.35
                        NoiseType.PINK -> {
                            b0 = 0.99886 * b0 + white * 0.0555179
                            b1 = 0.99332 * b1 + white * 0.0750759
                            b2 = 0.96900 * b2 + white * 0.1538520
                            b3 = 0.86650 * b3 + white * 0.3104856
                            b4 = 0.55000 * b4 + white * 0.5329522
                            b5 = -0.7616 * b5 - white * 0.0168980
                            val pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
                            b6 = white * 0.115926
                            pink
                        }
                        NoiseType.BROWN -> {
                            brown = (brown + 0.02 * white) / 1.02
                            brown * 3.2
                        }
                        NoiseType.RAIN -> {
                            b0 = 0.997 * b0 + white * 0.04
                            b1 = 0.985 * b1 + white * 0.08
                            rainPhase += 0.00018
                            val swell = 0.7 + 0.3 * sin(rainPhase * 2.0 * PI)
                            val drop = if (Random.nextFloat() < 0.0012f) white * 0.35 else 0.0
                            ((b0 + b1) * 0.85 * swell) + drop
                        }
                    }
                    val scaled = (sample * smoothedGain * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    samples[i] = scaled.toShort()
                }
                val written = runCatching { track.write(samples, 0, samples.size) }.getOrDefault(-1)
                if (written < 0) break
            }
            runCatching {
                track.stop()
                track.release()
            }
            if (audioTrack === track) {
                audioTrack = null
            }
        }
    }

    fun stopNoise() {
        isNoisePlaying = false
        noiseJob?.cancel()
        noiseJob = null
    }

    fun playPersonalMusic(uri: Uri, onCompletion: () -> Unit, onError: (String) -> Unit): Boolean {
        return runCatching {
            if (loadedMusicUri != uri || mediaPlayer == null) {
                releaseMusic()
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(context, uri)
                    isLooping = true
                    setOnCompletionListener { onCompletion() }
                    prepare()
                }
                mediaPlayer = mp
                loadedMusicUri = uri
            }
            mediaPlayer?.start()
            true
        }.getOrElse { err ->
            onError(err.localizedMessage ?: "No se pudo reproducir el audio")
            false
        }
    }

    fun pausePersonalMusic() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun releaseMusic() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        loadedMusicUri = null
    }

    fun release() {
        stopNoise()
        releaseMusic()
    }
}
