package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
    UI_CLICK,
    ATTACH_PART,
    REMOVE_PART,
    LAUNCH,
    SCIENCE_PING,
    BOOST_PULSE,
    MISSION_SUCCESS,
    MISSION_ALERT
}

/**
 * Lightweight procedural sci-fi sound synthesizer using AudioTrack.
 * Produces clean, battery-friendly tones with zero bundled audio files.
 */
class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.75f

    fun play(effect: SoundEffect) {
        if (!isEnabled || volume <= 0.01f) return
        val currentVol = volume.coerceIn(0f, 1f)
        scope.launch {
            runCatching {
                when (effect) {
                    SoundEffect.UI_CLICK -> playToneSequence(listOf(640.0 to 45), currentVol * 0.35f)
                    SoundEffect.ATTACH_PART -> playToneSequence(listOf(520.0 to 55, 780.0 to 80), currentVol * 0.45f)
                    SoundEffect.REMOVE_PART -> playToneSequence(listOf(420.0 to 60, 290.0 to 70), currentVol * 0.4f)
                    SoundEffect.LAUNCH -> playSweep(190.0, 620.0, 280, currentVol * 0.5f)
                    SoundEffect.SCIENCE_PING -> playToneSequence(listOf(880.0 to 65, 1175.0 to 90), currentVol * 0.48f)
                    SoundEffect.BOOST_PULSE -> playSweep(420.0, 960.0, 160, currentVol * 0.45f)
                    SoundEffect.MISSION_SUCCESS -> playToneSequence(
                        listOf(523.25 to 95, 659.25 to 95, 783.99 to 110, 1046.5 to 180),
                        currentVol * 0.55f
                    )
                    SoundEffect.MISSION_ALERT -> playToneSequence(listOf(330.0 to 120, 240.0 to 180), currentVol * 0.45f)
                }
            }
        }
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>, gain: Float) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val envelope = sin(PI * progress) * exp(-1.2 * progress)
                val sample = sin(2.0 * PI * freq * t) * envelope * gain
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            offset += count
        }
        writePcm(pcm, sampleRate)
    }

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int, gain: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / sampleRate
            val envelope = sin(PI * progress)
            val sample = sin(phase) * envelope * gain
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(pcm, sampleRate)
    }

    private fun writePcm(pcm: ShortArray, sampleRate: Int) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size * 1000L) / sampleRate) + 40L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            track.release()
        }
    }
}
