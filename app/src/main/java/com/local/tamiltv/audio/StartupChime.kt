package com.local.tamiltv.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object StartupChime {
    suspend fun play() = withContext(Dispatchers.Default) {
        try {
            val sampleRate = 44100
            val durationSec = 1.45
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Hit 1: punchy low bass at t = 0.02s
                val hit1 = if (t >= 0.02 && t < 0.42) {
                    val dt = t - 0.02
                    val env = exp(-dt * 9.5)
                    (sin(2 * PI * 74.0 * dt) * 0.55 + sin(2 * PI * 148.0 * dt) * 0.25) * env
                } else 0.0

                // Hit 2: resonant deep chord at t = 0.26s
                val hit2 = if (t >= 0.26) {
                    val dt = t - 0.26
                    val env = exp(-dt * 3.1)
                    (sin(2 * PI * 55.0 * dt) * 0.50 +
                        sin(2 * PI * 110.0 * dt) * 0.30 +
                        sin(2 * PI * 165.0 * dt) * 0.14) * env
                } else 0.0

                val mixed = (hit1 + hit2).coerceIn(-0.95, 0.95)
                pcm[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
            }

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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            kotlinx.coroutines.delay(1500)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack fallback: silent if device audio hardware unavailable
        }
    }
}
