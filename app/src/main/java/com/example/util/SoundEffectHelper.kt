package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object SoundEffectHelper {

    private const val SAMPLE_RATE = 44100
    private val clickBuffers = mutableListOf<ShortArray>()
    private var switchClickBuffer: ShortArray? = null
    private var alarmToneBuffer: ShortArray? = null

    init {
        try {
            // 4 distinct pitch variations for the 4 number plates (0 = Hour Tens, 1 = Hour Ones, 2 = Min Tens, 3 = Min Ones)
            val pitchVariations = listOf(
                Pair(1720.0, 3100.0), // Plate 0: lower, heavier leaf clack
                Pair(1890.0, 3420.0), // Plate 1: medium-low resonant snap
                Pair(2040.0, 3680.0), // Plate 2: crisp mid-high slap
                Pair(2180.0, 3950.0)  // Plate 3: sharp high frequency click
            )

            val durationMs = 35
            val numSamples = (SAMPLE_RATE * durationMs) / 1000

            for ((primaryFreq, secondaryFreq) in pitchVariations) {
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val envelope = exp(-t * 210.0)
                    val tone = 0.48 * sin(2.0 * Math.PI * primaryFreq * t) +
                            0.28 * sin(2.0 * Math.PI * secondaryFreq * t)
                    val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.42
                    val sample = ((tone + noise) * envelope * 24000.0).toInt().coerceIn(-32767, 32767)
                    buffer[i] = sample.toShort()
                }
                clickBuffers.add(buffer)
            }

            // Mechanical switch / knob detent click
            val switchSamples = (SAMPLE_RATE * 24) / 1000
            val sBuffer = ShortArray(switchSamples)
            for (i in 0 until switchSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val envelope = exp(-t * 280.0)
                val tone = 0.6 * sin(2.0 * Math.PI * 2600.0 * t)
                val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.5
                sBuffer[i] = ((tone + noise) * envelope * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            switchClickBuffer = sBuffer

            // Bundled retro alarm sound: 1970s dual-tone electronic pulsed buzzer (BEE-BEE-BEEP)
            val alarmDurationMs = 1200
            val alarmSamples = (SAMPLE_RATE * alarmDurationMs) / 1000
            val aBuffer = ShortArray(alarmSamples)
            for (i in 0 until alarmSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                // 4Hz pulse cycle: 125ms sound on, 125ms silence
                val pulsePhase = (t * 4.0) % 1.0
                if (pulsePhase < 0.55) {
                    // Vintage buzzer: combination of 820Hz + 1640Hz harmonic
                    val s1 = sin(2.0 * Math.PI * 820.0 * t)
                    val s2 = 0.4 * sin(2.0 * Math.PI * 1640.0 * t)
                    val s3 = 0.2 * sin(2.0 * Math.PI * 2460.0 * t)
                    aBuffer[i] = ((s1 + s2 + s3) * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
                } else {
                    aBuffer[i] = 0
                }
            }
            alarmToneBuffer = aBuffer
        } catch (e: Exception) {
            Log.e("SoundEffectHelper", "Error generating PCM sounds", e)
        }
    }

    /**
     * Plays a mechanical flip sound for an individual plate with subtle pitch variation.
     * When multiple plates flip simultaneously, timingStaggerMs staggers the trigger.
     */
    fun playPlateFlip(plateIndex: Int, timingStaggerMs: Long = 0L) {
        val safeIndex = (plateIndex.coerceAtLeast(0)) % clickBuffers.size.coerceAtLeast(1)
        val data = if (clickBuffers.isNotEmpty()) clickBuffers[safeIndex] else return

        CoroutineScope(Dispatchers.Default).launch {
            try {
                if (timingStaggerMs > 0) {
                    delay(timingStaggerMs)
                }
                playShortPcm(data)
            } catch (_: Exception) {}
        }
    }

    fun playMechanicalClick() {
        val data = switchClickBuffer ?: return
        CoroutineScope(Dispatchers.Default).launch {
            try {
                playShortPcm(data)
            } catch (_: Exception) {}
        }
    }

    fun playRetroAlarmPreview() {
        val data = alarmToneBuffer ?: return
        CoroutineScope(Dispatchers.Default).launch {
            try {
                playShortPcm(data)
            } catch (_: Exception) {}
        }
    }

    private fun playShortPcm(data: ShortArray) {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(data.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(data, 0, data.size)
        track.play()
        val durationMs = (data.size * 1000L) / SAMPLE_RATE + 25L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }

    /**
     * Writes the authentic retro alarm sound into a standard WAV audio file so it can be supplied
     * to the system Alarm Manager or ringtone intent.
     */
    fun getBundledAlarmWavUri(context: Context): Uri? {
        val data = alarmToneBuffer ?: return null
        return try {
            val audioDir = File(context.cacheDir, "alarms").apply { mkdirs() }
            val wavFile = File(audioDir, "panasonic_retro_alarm.wav")
            if (!wavFile.exists() || wavFile.length() == 0L) {
                FileOutputStream(wavFile).use { out ->
                    writeWavHeader(out, data.size * 2, SAMPLE_RATE, 1, 16)
                    val byteBuf = ByteArray(data.size * 2)
                    for (i in data.indices) {
                        val s = data[i].toInt()
                        byteBuf[i * 2] = (s and 0xFF).toByte()
                        byteBuf[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
                    }
                    out.write(byteBuf)
                }
            }
            Uri.fromFile(wavFile)
        } catch (e: Exception) {
            Log.e("SoundEffectHelper", "Error writing alarm wav", e)
            null
        }
    }

    private fun writeWavHeader(
        out: FileOutputStream,
        pcmDataLength: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val totalDataLen = pcmDataLength + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // PCM
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * bitsPerSample / 8).toByte()
        header[33] = 0
        header[34] = bitsPerSample.toByte()
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (pcmDataLength and 0xff).toByte()
        header[41] = ((pcmDataLength shr 8) and 0xff).toByte()
        header[42] = ((pcmDataLength shr 16) and 0xff).toByte()
        header[43] = ((pcmDataLength shr 24) and 0xff).toByte()
        out.write(header, 0, 44)
    }
}
