package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Offline procedural audio synthesizer using Android AudioTrack (equivalent to Web Audio API
 * oscillators without external sound files). Pre-generates clean PCM buffers on init for crisp,
 * low-latency, pleasant feedback tailored for older adults.
 */
class SoundSynthesizer {
  private val sampleRate = 22050
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  @Volatile var isEnabled: Boolean = true

  private val popBuffer: ShortArray by lazy { generatePopSamples(baseFreq = 420.0) }
  private val popHighBuffer: ShortArray by lazy { generatePopSamples(baseFreq = 520.0) }
  private val multiTapBuffers: List<ShortArray> by lazy {
    listOf(
      generateChimeNote(freq = 523.25, durationSec = 0.14, amplitude = 0.40), // C5
      generateChimeNote(freq = 659.25, durationSec = 0.14, amplitude = 0.42), // E5
      generateChimeNote(freq = 783.99, durationSec = 0.16, amplitude = 0.45), // G5
    )
  }
  private val holdStartBuffer: ShortArray by lazy {
    generateChimeNote(freq = 440.0, durationSec = 0.12, amplitude = 0.28)
  }
  private val holdCompleteBuffer: ShortArray by lazy {
    generateChordArpeggio(listOf(523.25, 659.25, 783.99), noteDurSec = 0.08, amplitude = 0.42)
  }
  private val missTapBuffer: ShortArray by lazy {
    generateChimeNote(freq = 220.0, durationSec = 0.09, amplitude = 0.16)
  }
  private val objectiveCompleteBuffer: ShortArray by lazy {
    generateChordArpeggio(
      listOf(523.25, 659.25, 783.99, 1046.50),
      noteDurSec = 0.13,
      amplitude = 0.46,
    )
  }
  private val victoryBuffer: ShortArray by lazy {
    generateChordArpeggio(
      listOf(523.25, 659.25, 783.99, 1046.50, 783.99, 1046.50),
      noteDurSec = 0.15,
      amplitude = 0.48,
    )
  }
  private val waterSplashBuffer: ShortArray by lazy { generateWaterBubbleSamples() }
  private val plantBloomBuffer: ShortArray by lazy {
    generateChordArpeggio(listOf(587.33, 739.99, 880.00), noteDurSec = 0.09, amplitude = 0.42)
  }
  private val basketDropBuffer: ShortArray by lazy {
    generateChordArpeggio(listOf(659.25, 987.77), noteDurSec = 0.08, amplitude = 0.42)
  }

  fun playPop(highPitch: Boolean = false) {
    if (!isEnabled) return
    playSamples(if (highPitch) popHighBuffer else popBuffer)
  }

  fun playMultiTapStep(stepIndex: Int) {
    if (!isEnabled) return
    val idx = stepIndex.coerceIn(0, multiTapBuffers.lastIndex)
    playSamples(multiTapBuffers[idx])
  }

  fun playHoldStart() {
    if (!isEnabled) return
    playSamples(holdStartBuffer)
  }

  fun playHoldComplete() {
    if (!isEnabled) return
    playSamples(holdCompleteBuffer)
  }

  fun playWaterSplash() {
    if (!isEnabled) return
    playSamples(waterSplashBuffer)
  }

  fun playPlantBloom() {
    if (!isEnabled) return
    playSamples(plantBloomBuffer)
  }

  fun playBasketDrop() {
    if (!isEnabled) return
    playSamples(basketDropBuffer)
  }

  fun playGentleMiss() {
    if (!isEnabled) return
    playSamples(missTapBuffer)
  }

  fun playObjectiveComplete() {
    if (!isEnabled) return
    playSamples(objectiveCompleteBuffer)
  }

  fun playVictory() {
    if (!isEnabled) return
    playSamples(victoryBuffer)
  }

  fun release() {
    scope.cancel()
  }

  private fun playSamples(samples: ShortArray) {
    scope.launch {
      try {
        val byteCount = samples.size * 2
        val track =
          AudioTrack.Builder()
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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(byteCount)
            .build()

        track.write(samples, 0, samples.size)
        track.play()

        val durationMs = (samples.size * 1000L) / sampleRate + 60L
        kotlinx.coroutines.delay(durationMs)
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Ignore audio hardware failures on headless test environments
      }
    }
  }

  private fun generatePopSamples(baseFreq: Double): ShortArray {
    val durationSec = 0.14
    val totalSamples = (sampleRate * durationSec).toInt()
    val out = ShortArray(totalSamples)
    var phase = 0.0
    for (i in 0 until totalSamples) {
      val t = i.toDouble() / sampleRate
      // Warm upward pitch pop followed by quick soft drop
      val freq = baseFreq * (1.0 + 1.3 * exp(-t * 32.0)) * (1.0 - t * 1.4).coerceAtLeast(0.45)
      val envelope =
        if (t < 0.008) (t / 0.008) else exp(-(t - 0.008) * 26.0)
      phase += 2.0 * PI * freq / sampleRate
      val wave = sin(phase) * 0.78 + sin(phase * 2.0) * 0.15
      val sample = (wave * envelope * 0.52 * Short.MAX_VALUE).toInt()
      out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }

  private fun generateChimeNote(freq: Double, durationSec: Double, amplitude: Double): ShortArray {
    val totalSamples = (sampleRate * durationSec).toInt()
    val out = ShortArray(totalSamples)
    for (i in 0 until totalSamples) {
      val t = i.toDouble() / sampleRate
      val attack = if (t < 0.01) t / 0.01 else 1.0
      val decay = exp(-t * 14.0)
      val wave = sin(2.0 * PI * freq * t) * 0.8 + sin(2.0 * PI * freq * 2.0 * t) * 0.2
      val sample = (wave * attack * decay * amplitude * Short.MAX_VALUE).toInt()
      out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }

  private fun generateChordArpeggio(
    freqs: List<Double>,
    noteDurSec: Double,
    amplitude: Double,
  ): ShortArray {
    val noteSamples = (sampleRate * noteDurSec).toInt()
    val tailSamples = (sampleRate * 0.25).toInt()
    val totalSamples = freqs.size * noteSamples + tailSamples
    val accum = DoubleArray(totalSamples)

    freqs.forEachIndexed { idx, freq ->
      val start = idx * noteSamples
      val len = noteSamples + tailSamples
      for (j in 0 until len) {
        val pos = start + j
        if (pos >= totalSamples) break
        val t = j.toDouble() / sampleRate
        val attack = if (t < 0.012) t / 0.012 else 1.0
        val decay = exp(-t * 9.5)
        val wave = sin(2.0 * PI * freq * t) * 0.78 + sin(2.0 * PI * freq * 2.0 * t) * 0.22
        accum[pos] += wave * attack * decay * amplitude
      }
    }

    return ShortArray(totalSamples) { i ->
      val scaled = (accum[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt()
      scaled.toShort()
    }
  }

  private fun generateWaterBubbleSamples(): ShortArray {
    val durationSec = 0.16
    val totalSamples = (sampleRate * durationSec).toInt()
    val out = ShortArray(totalSamples)
    var phase = 0.0
    for (i in 0 until totalSamples) {
      val t = i.toDouble() / sampleRate
      // Gentle bubbly rising chirp (water droplet splash)
      val freq = 340.0 + 420.0 * (1.0 - exp(-t * 18.0))
      val attack = if (t < 0.01) t / 0.01 else 1.0
      val decay = exp(-t * 19.0)
      phase += 2.0 * PI * freq / sampleRate
      val wave = sin(phase) * 0.85 + sin(phase * 1.5) * 0.15
      val sample = (wave * attack * decay * 0.36 * Short.MAX_VALUE).toInt()
      out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }
}
