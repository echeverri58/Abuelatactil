package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Offline relaxing "Flow Music" generator using Android AudioTrack with a seamless 16-second
 * ambient pentatonic & warm chord loop. Designed to be calming, pleasant, and non-fatiguing
 * for older adults while leaving room for sound effects.
 */
class FlowMusicPlayer {
  private val sampleRate = 22050
  private val loopDurationSec = 16.0
  private val totalSamples = (sampleRate * loopDurationSec).toInt()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  private var audioTrack: AudioTrack? = null
  private var cachedLoop: ShortArray? = null

  @Volatile var isMusicEnabled: Boolean = true
    private set

  @Volatile private var isForegroundActive: Boolean = true

  fun setMusicEnabled(enabled: Boolean) {
    isMusicEnabled = enabled
    if (enabled && isForegroundActive) {
      startIfNeeded()
    } else {
      pause()
    }
  }

  fun onAppResume() {
    isForegroundActive = true
    if (isMusicEnabled) {
      startIfNeeded()
    }
  }

  fun onAppPause() {
    isForegroundActive = false
    pause()
  }

  fun startIfNeeded() {
    if (!isMusicEnabled || !isForegroundActive) return
    scope.launch {
      try {
        val existing = audioTrack
        if (existing != null) {
          if (existing.playState != AudioTrack.PLAYSTATE_PLAYING) {
            existing.play()
          }
          return@launch
        }

        val samples = cachedLoop ?: generateFlowMusicLoop().also { cachedLoop = it }
        if (!isMusicEnabled || !isForegroundActive) return@launch

        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()

        track.write(samples, 0, samples.size)
        track.setLoopPoints(0, samples.size, -1)
        track.setVolume(0.45f)
        audioTrack = track
        if (isMusicEnabled && isForegroundActive) {
          track.play()
        }
      } catch (_: Throwable) {
        // Ignore audio hardware failures on headless test environments
      }
    }
  }

  fun pause() {
    try {
      audioTrack?.let { track ->
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.pause()
        }
      }
    } catch (_: Throwable) {
    }
  }

  fun release() {
    try {
      audioTrack?.stop()
      audioTrack?.release()
    } catch (_: Throwable) {
    } finally {
      audioTrack = null
      scope.cancel()
    }
  }

  private fun generateFlowMusicLoop(): ShortArray {
    val accum = DoubleArray(totalSamples)

    // 8 warm soothing chords (2.0 seconds each = 16.0 seconds total)
    val chords =
      listOf(
        listOf(130.81, 196.00, 246.94, 329.63), // Cmaj7
        listOf(110.00, 164.81, 220.00, 261.63), // Am7
        listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
        listOf(196.00, 246.94, 293.66, 329.63), // G6
        listOf(130.81, 196.00, 261.63, 329.63), // C
        listOf(164.81, 246.94, 293.66, 392.00), // Em7
        listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
        listOf(196.00, 246.94, 293.66, 392.00), // G
      )

    val chordDur = 2.0
    val chordSamples = (sampleRate * chordDur).toInt()
    val fadeSamples = (sampleRate * 0.25).toInt()

    // 1. Soft warm ambient pad layer
    chords.forEachIndexed { chordIdx, freqs ->
      val start = chordIdx * chordSamples
      for (j in 0 until chordSamples + fadeSamples) {
        val pos = (start + j) % totalSamples
        val t = j.toDouble() / sampleRate
        val env =
          when {
            j < fadeSamples -> 0.5 - 0.5 * cos(PI * j / fadeSamples)
            j >= chordSamples -> 0.5 + 0.5 * cos(PI * (j - chordSamples) / fadeSamples)
            else -> 1.0
          }
        var sampleVal = 0.0
        for (f in freqs) {
          sampleVal += sin(2.0 * PI * f * t) * 0.22
        }
        // Subtle gentle breathing LFO
        val lfo = 0.85 + 0.15 * sin(2.0 * PI * 0.25 * (pos.toDouble() / sampleRate))
        accum[pos] += sampleVal * env * lfo * 0.18
      }
    }

    // 2. Gentle kalimba / harp pentatonic flow melody (every 0.5s)
    val melodyNotes =
      listOf(
        523.25, 659.25, 783.99, 659.25, // Bar 1 (Cmaj7)
        440.00, 523.25, 659.25, 523.25, // Bar 2 (Am7)
        523.25, 659.25, 880.00, 783.99, // Bar 3 (Fmaj7)
        587.33, 659.25, 783.99, 659.25, // Bar 4 (G6)
        523.25, 783.99, 1046.50, 783.99, // Bar 5 (C)
        493.88, 587.33, 783.99, 659.25, // Bar 6 (Em7)
        523.25, 659.25, 880.00, 659.25, // Bar 7 (Fmaj7)
        587.33, 783.99, 659.25, 587.33, // Bar 8 (G)
      )

    val noteStepSamples = (sampleRate * 0.5).toInt()
    val noteLenSamples = (sampleRate * 0.9).toInt()

    melodyNotes.forEachIndexed { idx, freq ->
      val start = idx * noteStepSamples
      for (j in 0 until noteLenSamples) {
        val pos = (start + j) % totalSamples
        val t = j.toDouble() / sampleRate
        val attack = if (t < 0.025) t / 0.025 else 1.0
        val decay = exp(-t * 3.8)
        val tone = sin(2.0 * PI * freq * t) * 0.82 + sin(2.0 * PI * freq * 2.0 * t) * 0.14
        accum[pos] += tone * attack * decay * 0.13
      }
    }

    return ShortArray(totalSamples) { i ->
      val scaled = (accum[i].coerceIn(-0.85, 0.85) * Short.MAX_VALUE).toInt()
      scaled.toShort()
    }
  }
}
