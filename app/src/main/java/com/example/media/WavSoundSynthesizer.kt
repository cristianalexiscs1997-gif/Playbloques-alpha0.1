package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class SynthWaveform(val labelEs: String) {
    SQUARE("Cuadrada"),
    SINE("Senoidal"),
    TRIANGLE("Triangular"),
    NOISE("Ruido")
}

data class SynthParams(
    val waveform: SynthWaveform = SynthWaveform.SQUARE,
    val startFreqHz: Float = 320f,
    val endFreqHz: Float = 720f,
    val durationMs: Int = 240,
    val volume: Float = 0.7f
)

enum class SynthPreset(val labelEs: String, val params: SynthParams) {
    JUMP("Salto", SynthParams(SynthWaveform.SQUARE, 260f, 680f, 220, 0.65f)),
    COIN("Moneda", SynthParams(SynthWaveform.SINE, 780f, 1320f, 180, 0.75f)),
    LASER("Láser", SynthParams(SynthWaveform.TRIANGLE, 920f, 220f, 260, 0.7f)),
    HIT("Golpe", SynthParams(SynthWaveform.NOISE, 220f, 90f, 200, 0.8f)),
    WIN("Victoria", SynthParams(SynthWaveform.TRIANGLE, 440f, 990f, 450, 0.75f))
}

object WavSoundSynthesizer {
    const val SAMPLE_RATE = 22050

    fun generateSamples(params: SynthParams): ShortArray {
        val totalSamples = ((SAMPLE_RATE * params.durationMs.coerceIn(60, 1500)) / 1000).coerceAtLeast(1)
        val samples = ShortArray(totalSamples)
        var phase = 0.0
        val rand = Random(42)

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / totalSamples
            val freq = params.startFreqHz + (params.endFreqHz - params.startFreqHz) * t
            phase += (2.0 * PI * freq) / SAMPLE_RATE

            val rawWave = when (params.waveform) {
                SynthWaveform.SINE -> sin(phase)
                SynthWaveform.SQUARE -> if (sin(phase) >= 0.0) 1.0 else -1.0
                SynthWaveform.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                SynthWaveform.NOISE -> rand.nextDouble(-1.0, 1.0)
            }

            // Smooth attack and decay envelope so clips never click
            val attack = (i / (SAMPLE_RATE * 0.01f)).coerceIn(0f, 1f)
            val decay = (1f - t).coerceIn(0f, 1f)
            val amp = rawWave * attack * decay * params.volume.coerceIn(0.1f, 1f)
            samples[i] = (amp * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    fun writeWavFile(samples: ShortArray, sampleRate: Int, outFile: File) {
        val dataSize = samples.size * 2
        val totalSize = 36 + dataSize
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat = 1 (PCM)
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2) // ByteRate
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }

        val pcmBuffer = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            pcmBuffer.putShort(s)
        }

        FileOutputStream(outFile).use { fos ->
            fos.write(header.array())
            fos.write(pcmBuffer.array())
        }
    }

    fun playPreviewSamples(samples: ShortArray) {
        if (samples.isEmpty()) return
        try {
            val byteData = ByteArray(samples.size * 2)
            ByteBuffer.wrap(byteData).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteData.size.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(byteData, 0, byteData.size)
            track.setNotificationMarkerPosition(samples.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack?) {
                    try {
                        t?.stop()
                        t?.release()
                    } catch (_: Exception) {
                    }
                }
                override fun onPeriodicNotification(t: AudioTrack?) = Unit
            })
            track.play()
        } catch (_: Exception) {
        }
    }
}
