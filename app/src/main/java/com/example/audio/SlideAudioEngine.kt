package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

enum class MusicTrack {
    NONE,
    MENU,
    GAMEPLAY
}

enum class SoundEffect {
    BLOCK_SLIDE,
    HERO_SLIDE,
    UNDO,
    NAV_BACK,
    HINT,
    VICTORY,
    TIME_UP,
    UI_CLICK,
    COIN_REWARD,
    HEART_REFILL,
    TIME_BOOST,
    WHEEL_SPIN,
    CHEST_OPEN,
    PIGGY_BREAK
}

/**
 * Zero-asset procedural cartoon-arcade audio synthesizer for Slide Quest.
 * Produces adrenaline-boosting upbeat drum + bouncy bass + bright synth loops
 * (124 BPM Menu, 132 BPM Gameplay) and punchy redesigned cartoon SFX.
 */
class SlideAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var sfxEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = true

    @Volatile
    private var desiredTrack: MusicTrack = MusicTrack.MENU

    private var activeTrack: MusicTrack = MusicTrack.NONE
    private var musicJob: Job? = null

    private val sfxCache: Map<SoundEffect, ShortArray> by lazy {
        mapOf(
            SoundEffect.BLOCK_SLIDE to synthCartoonBlockSlide(isHero = false),
            SoundEffect.HERO_SLIDE to synthCartoonBlockSlide(isHero = true),
            SoundEffect.UNDO to synthElasticUndo(),
            SoundEffect.NAV_BACK to synthNavBackSwoosh(),
            SoundEffect.HINT to synthHintSparkle(),
            SoundEffect.VICTORY to synthArcadeVictoryFanfare(),
            SoundEffect.TIME_UP to synthCartoonTimeUp(),
            SoundEffect.UI_CLICK to synthBubblePopClick(),
            SoundEffect.COIN_REWARD to synthCoinBurst(),
            SoundEffect.HEART_REFILL to synthHeartRefill(),
            SoundEffect.TIME_BOOST to synthTimeBoost(),
            SoundEffect.WHEEL_SPIN to synthWheelTickBurst(),
            SoundEffect.CHEST_OPEN to synthChestJackpot(),
            SoundEffect.PIGGY_BREAK to synthPiggySmash()
        )
    }

    private val menuLoopPcm: ShortArray by lazy { synthAdrenalineCartoonMenuLoop() }
    private val gameplayLoopPcm: ShortArray by lazy { synthAdrenalineCartoonGameplayLoop() }

    fun setAudioSettings(music: Boolean, sfx: Boolean) {
        val musicChanged = musicEnabled != music
        musicEnabled = music
        sfxEnabled = sfx
        if (musicChanged) {
            refreshMusicPlayback()
        }
    }

    fun setTrack(track: MusicTrack) {
        if (desiredTrack == track && musicJob?.isActive == true) return
        desiredTrack = track
        refreshMusicPlayback()
    }

    fun setAppInForeground(inForeground: Boolean) {
        if (appInForeground == inForeground) return
        appInForeground = inForeground
        refreshMusicPlayback()
    }

    fun playSfx(effect: SoundEffect) {
        if (!sfxEnabled || !appInForeground) return
        scope.launch {
            playOneShotPcm(sfxCache[effect] ?: return@launch)
        }
    }

    @Synchronized
    private fun refreshMusicPlayback() {
        val shouldPlay = musicEnabled && appInForeground && desiredTrack != MusicTrack.NONE
        if (!shouldPlay) {
            musicJob?.cancel()
            musicJob = null
            activeTrack = MusicTrack.NONE
            return
        }

        if (activeTrack == desiredTrack && musicJob?.isActive == true) return

        musicJob?.cancel()
        activeTrack = desiredTrack
        val target = desiredTrack
        musicJob = scope.launch {
            streamMusicLoop(target)
        }
    }

    private suspend fun streamMusicLoop(track: MusicTrack) {
        val pcm = when (track) {
            MusicTrack.MENU -> menuLoopPcm
            MusicTrack.GAMEPLAY -> gameplayLoopPcm
            MusicTrack.NONE -> return
        }
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return

        val audioTrack = try {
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf * 2, CHUNK_SAMPLES * 2))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            return
        }

        try {
            audioTrack.play()
            var offset = 0
            while (coroutineContextIsActive() && musicEnabled && appInForeground && desiredTrack == track) {
                val remaining = pcm.size - offset
                val toWrite = minOf(CHUNK_SAMPLES, remaining)
                val written = audioTrack.write(pcm, offset, toWrite)
                if (written < 0) break
                offset += toWrite
                if (offset >= pcm.size) offset = 0
            }
        } catch (_: Throwable) {
            // Safe ignore on focus loss or teardown
        } finally {
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }

    private suspend fun coroutineContextIsActive(): Boolean = kotlin.coroutines.coroutineContext[Job]?.isActive == true

    private suspend fun playOneShotPcm(pcm: ShortArray) {
        val byteLen = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return

        val track = try {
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, byteLen))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Throwable) {
            return
        }

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toLong() * 1000L) / SAMPLE_RATE) + 45L
            delay(durationMs)
        } catch (_: Throwable) {
            // Safe ignore
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        musicJob?.cancel()
        scope.cancel()
    }

    // -------------------------------------------------------------------------
    // High-Energy Cartoon Arcade Music Synthesizers (Upbeat Drums + Bouncy Synth)
    // -------------------------------------------------------------------------

    /**
     * Upbeat 124 BPM Cartoon-Arcade Menu Theme (4 bars = 16 beats, ~7.74s seamless loop).
     * Features punchy 4-on-the-floor kick, snappy snare, crisp offbeat hi-hats,
     * funky octave synth bass, and a bright joyful lead hook.
     */
    private fun synthAdrenalineCartoonMenuLoop(): ShortArray {
        val bpm = 124.0
        val stepsPerBar = 16 // 16th-note resolution
        val bars = 4
        val totalSteps = bars * stepsPerBar // 64 steps
        val stepSec = 60.0 / bpm / 4.0
        val totalSamples = (totalSteps * stepSec * SAMPLE_RATE).roundToInt()
        val mix = FloatArray(totalSamples)

        // Bright upbeat progression: C -> G -> Am -> F (classic cartoon arcade adventure)
        val bassRoots = doubleArrayOf(130.81, 98.00, 110.00, 87.31)
        val chordStabs = listOf(
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(246.94, 293.66, 392.00), // G
            doubleArrayOf(220.00, 261.63, 329.63), // Am
            doubleArrayOf(220.00, 261.63, 349.23)  // F
        )

        // Catchy 32-step (8th-note) arcade synth lead melody
        val leadMelody = doubleArrayOf(
            523.25, 0.0, 659.25, 783.99, 1046.50, 0.0, 783.99, 659.25,
            587.33, 0.0, 783.99, 987.77, 880.00, 783.99, 659.25, 0.0,
            659.25, 0.0, 783.99, 880.00, 1046.50, 0.0, 880.00, 783.99,
            698.46, 880.00, 1046.50, 880.00, 783.99, 659.25, 587.33, 659.25
        )

        var noiseSeed = 1337
        for (step in 0 until totalSteps) {
            val startIdx = (step * stepSec * SAMPLE_RATE).roundToInt()
            val bar = step / 16
            val stepInBar = step % 16

            // 1. Punchy Kick on beats 0, 4, 8, 12 (+ upbeat syncopation on 14)
            if (stepInBar % 4 == 0 || stepInBar == 14) {
                addKickDrum(mix, startIdx, amp = if (stepInBar % 4 == 0) 0.42f else 0.24f)
            }
            // 2. Crisp Arcade Snare/Clap on beats 4 & 12
            if (stepInBar == 4 || stepInBar == 12) {
                noiseSeed = addSnareClap(mix, startIdx, noiseSeed, amp = 0.28f)
            }
            // 3. Energetic Hi-Hat on every offbeat 8th + 16th groove
            if (stepInBar % 2 == 1) {
                noiseSeed = addHiHat(mix, startIdx, noiseSeed, amp = if (stepInBar % 4 == 2) 0.14f else 0.11f)
            }
            // 4. Bouncy Octave Synth Bass
            val root = bassRoots[bar]
            val bassFreq = if (stepInBar % 4 == 2) root * 2.0 else root
            if (stepInBar % 2 == 0 || stepInBar == 15) {
                addBouncyBass(mix, startIdx, bassFreq, durSec = stepSec * 1.65, amp = 0.22f)
            }
            // 5. Rhythmic Cartoon Chord Stabs on offbeats
            if (stepInBar == 2 || stepInBar == 6 || stepInBar == 10 || stepInBar == 14) {
                addBrightChordStab(mix, startIdx, chordStabs[bar], durSec = stepSec * 1.8, amp = 0.11f)
            }
            // 6. Joyful Arcade Lead Hook (on 8th-note grid)
            if (step % 2 == 0) {
                val freq = leadMelody[step / 2]
                if (freq > 0.0) {
                    addCartoonSynthLead(mix, startIdx, freq, durSec = stepSec * 2.2, amp = 0.18f)
                }
            }
        }

        return floatToPcm16(mix, masterGain = 0.56f)
    }

    /**
     * Adrenaline-Boosting 132 BPM Gameplay Arcade Loop (4 bars = 64 16th-steps, ~7.27s loop).
     * Driving drums, pulsing 16th-note arpeggio, energetic syncopated bass, and heroic arcade melody!
     */
    private fun synthAdrenalineCartoonGameplayLoop(): ShortArray {
        val bpm = 132.0
        val totalSteps = 64
        val stepSec = 60.0 / bpm / 4.0
        val totalSamples = (totalSteps * stepSec * SAMPLE_RATE).roundToInt()
        val mix = FloatArray(totalSamples)

        // Heroic high-momentum minor-to-major arcade progression: Dm -> Bb -> C -> A7/C#
        val bassRoots = doubleArrayOf(146.83, 116.54, 130.81, 110.00)
        val arpChords = listOf(
            doubleArrayOf(293.66, 349.23, 440.00, 587.33), // Dm
            doubleArrayOf(233.08, 293.66, 349.23, 466.16), // Bb
            doubleArrayOf(261.63, 329.63, 392.00, 523.25), // C
            doubleArrayOf(220.00, 277.18, 329.63, 440.00)  // A
        )
        val heroLead = doubleArrayOf(
            587.33, 659.25, 698.46, 880.00, 783.99, 698.46, 659.25, 587.33,
            466.16, 587.33, 698.46, 932.33, 880.00, 698.46, 587.33, 0.0,
            523.25, 659.25, 783.99, 1046.50, 987.77, 783.99, 659.25, 783.99,
            880.00, 0.0, 1046.50, 880.00, 783.99, 659.25, 554.37, 659.25
        )

        var noiseSeed = 4242
        for (step in 0 until totalSteps) {
            val startIdx = (step * stepSec * SAMPLE_RATE).roundToInt()
            val bar = step / 16
            val stepInBar = step % 16

            // Driving kick on every beat + double-kick energy at end of bar 2 & 4
            if (stepInBar % 4 == 0 || (bar % 2 == 1 && stepInBar == 14)) {
                addKickDrum(mix, startIdx, amp = 0.44f)
            }
            // Punchy snare on 4 & 12 + ghost snare on 15
            if (stepInBar == 4 || stepInBar == 12) {
                noiseSeed = addSnareClap(mix, startIdx, noiseSeed, amp = 0.30f)
            } else if (stepInBar == 15) {
                noiseSeed = addSnareClap(mix, startIdx, noiseSeed, amp = 0.14f)
            }
            // Fast 16th-note arcade hi-hat pulse
            if (stepInBar % 2 == 1) {
                noiseSeed = addHiHat(mix, startIdx, noiseSeed, amp = 0.13f)
            }

            // Pumping octave arcade bass
            val root = bassRoots[bar]
            val freqBass = if (stepInBar % 2 == 1) root * 2.0 else root
            addBouncyBass(mix, startIdx, freqBass, durSec = stepSec * 0.92, amp = 0.21f)

            // Sparkling 16th-note cartoon arpeggiator
            val chord = arpChords[bar]
            val arpNote = chord[stepInBar % chord.size]
            addArcadeArpPluck(mix, startIdx, arpNote * 2.0, durSec = stepSec * 1.1, amp = 0.085f)

            // Energetic Lead Synth
            if (step % 2 == 0) {
                val leadFreq = heroLead[step / 2]
                if (leadFreq > 0.0) {
                    addCartoonSynthLead(mix, startIdx, leadFreq, durSec = stepSec * 1.9, amp = 0.17f)
                }
            }
        }

        return floatToPcm16(mix, masterGain = 0.54f)
    }

    private fun addKickDrum(mix: FloatArray, startIdx: Int, amp: Float) {
        val len = (SAMPLE_RATE * 0.14).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 46.0 + 130.0 * exp(-t * 36.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 22.0)
            mix[idx] += (tanh(sin(phase) * 1.7) * env * amp).toFloat()
        }
    }

    private fun addSnareClap(mix: FloatArray, startIdx: Int, seedIn: Int, amp: Float): Int {
        val len = (SAMPLE_RATE * 0.13).toInt()
        var seed = seedIn
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            seed = seed * 1664525 + 1013904223
            val white = ((seed shr 16) and 0xFFFF) / 32768.0 - 1.0
            val body = sin(2.0 * PI * 195.0 * t) * exp(-t * 32.0)
            val snap = white * exp(-t * 28.0)
            mix[idx] += ((body * 0.45 + snap * 0.72) * amp).toFloat()
        }
        return seed
    }

    private fun addHiHat(mix: FloatArray, startIdx: Int, seedIn: Int, amp: Float): Int {
        val len = (SAMPLE_RATE * 0.045).toInt()
        var seed = seedIn
        var prev = 0.0
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            seed = seed * 1664525 + 1013904223
            val white = ((seed shr 16) and 0xFFFF) / 32768.0 - 1.0
            // Simple high-pass difference for crisp metallic tick
            val hp = (white - prev) * 0.5
            prev = white
            mix[idx] += (hp * exp(-t * 68.0) * amp).toFloat()
        }
        return seed
    }

    private fun addBouncyBass(mix: FloatArray, startIdx: Int, freq: Double, durSec: Double, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.008).coerceAtMost(1.0)
            val decay = exp(-t * 6.5)
            // Warm punchy cartoon square-saw hybrid
            val s = sin(2.0 * PI * freq * t) +
                0.42 * sin(2.0 * PI * freq * 2.0 * t) +
                0.22 * sin(2.0 * PI * freq * 3.0 * t)
            mix[idx] += (tanh(s * 1.1) * attack * decay * amp).toFloat()
        }
    }

    private fun addBrightChordStab(mix: FloatArray, startIdx: Int, chord: DoubleArray, durSec: Double, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.01).coerceAtMost(1.0)
            val decay = exp(-t * 11.0)
            var sum = 0.0
            for (f in chord) {
                sum += sin(2.0 * PI * f * t) + 0.25 * sin(2.0 * PI * f * 2.0 * t)
            }
            mix[idx] += ((sum / chord.size) * attack * decay * amp).toFloat()
        }
    }

    private fun addCartoonSynthLead(mix: FloatArray, startIdx: Int, freq: Double, durSec: Double, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.008).coerceAtMost(1.0)
            val decay = exp(-t * 5.2)
            // Bright playful toy-synth timbre with gentle vibrato
            val vib = 1.0 + 0.004 * sin(2.0 * PI * 6.5 * t)
            val f = freq * vib
            val wave = sin(2.0 * PI * f * t) +
                0.35 * sin(2.0 * PI * f * 2.0 * t) +
                0.18 * sin(2.0 * PI * f * 3.0 * t)
            mix[idx] += (tanh(wave * 0.9) * attack * decay * amp).toFloat()
        }
    }

    private fun addArcadeArpPluck(mix: FloatArray, startIdx: Int, freq: Double, durSec: Double, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        for (i in 0 until len) {
            val idx = (startIdx + i) % mix.size
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.004).coerceAtMost(1.0)
            val decay = exp(-t * 18.0)
            val wave = sin(2.0 * PI * freq * t) + 0.30 * sin(2.0 * PI * freq * 2.0 * t)
            mix[idx] += (wave * attack * decay * amp).toFloat()
        }
    }

    // -------------------------------------------------------------------------
    // Redesigned Punchy Cartoon-Arcade Sound Effects
    // -------------------------------------------------------------------------

    /**
     * Juicy cartoon glossy pop-whoosh + tactile wooden snap for sliding blocks.
     * Hero block adds a bright golden crystal chime sparkle!
     */
    private fun synthCartoonBlockSlide(isHero: Boolean): ShortArray {
        val duration = if (isHero) 0.17 else 0.13
        val samples = (SAMPLE_RATE * duration).toInt()
        val buf = FloatArray(samples)
        val fStart = if (isHero) 360.0 else 210.0
        val fEnd = if (isHero) 940.0 else 520.0
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / samples
            val freq = fStart + (fEnd - fStart) * (p * p)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val bodyEnv = sin(PI * p) * exp(-t * 10.5)
            // Snappy cartoon pop at arrival
            val pop = if (p > 0.56) {
                val pt = (p - 0.56) / 0.44
                val popFreq = if (isHero) 1320.0 else 820.0
                (sin(2.0 * PI * popFreq * t) + 0.4 * sin(2.0 * PI * popFreq * 1.5 * t)) * exp(-pt * 8.5) * 0.62
            } else {
                0.0
            }
            val heroSparkle = if (isHero && p > 0.45) {
                sin(2.0 * PI * 1760.0 * t) * exp(-(p - 0.45) * 9.0) * 0.30
            } else {
                0.0
            }
            buf[i] = ((sin(phase) * 0.62 + sin(phase * 2.0) * 0.22) * bodyEnv + pop + heroSparkle).toFloat()
        }
        return floatToPcm16(buf, masterGain = 0.78f)
    }

    /**
     * Playful glossy bubble-pop arcade tap for button clicks.
     */
    private fun synthBubblePopClick(): ShortArray {
        val samples = (SAMPLE_RATE * 0.068).toInt()
        val buf = FloatArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / samples
            // Upward bubble-pop chirp: 520 Hz -> 1240 Hz
            val freq = 520.0 + 720.0 * (1.0 - (1.0 - p) * (1.0 - p))
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * p) * exp(-t * 36.0)
            buf[i] = ((sin(phase) + 0.28 * sin(phase * 2.0)) * env * 0.85).toFloat()
        }
        return floatToPcm16(buf, masterGain = 0.62f)
    }

    /**
     * Distinct playful downward swoosh-pop for Back navigation.
     */
    private fun synthNavBackSwoosh(): ShortArray {
        val samples = (SAMPLE_RATE * 0.14).toInt()
        val buf = FloatArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / samples
            // Crisp downward glide: 880 Hz -> 310 Hz
            val freq = 880.0 - 570.0 * p
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * p) * exp(-t * 14.0)
            val tail = if (p > 0.65) sin(2.0 * PI * 310.0 * t) * exp(-(p - 0.65) * 10.0) * 0.35 else 0.0
            buf[i] = ((sin(phase) * 0.72 + sin(phase * 2.0) * 0.18) * env + tail).toFloat()
        }
        return floatToPcm16(buf, masterGain = 0.66f)
    }

    /**
     * Elastic cartoon spring-rewind for Undo move.
     */
    private fun synthElasticUndo(): ShortArray {
        val samples = (SAMPLE_RATE * 0.16).toInt()
        val buf = FloatArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / samples
            val wobble = sin(2.0 * PI * 22.0 * t) * 45.0
            val freq = 640.0 - 290.0 * p + wobble
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * p) * exp(-t * 10.0)
            buf[i] = (sin(phase) * env * 0.75).toFloat()
        }
        return floatToPcm16(buf, masterGain = 0.64f)
    }

    /**
     * Triumphant high-energy arcade victory brass fanfare + sparkling coin cascade!
     */
    private fun synthArcadeVictoryFanfare(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 1.45).toInt()
        val mix = FloatArray(totalSamples)
        // Triumphant brassy fanfare: C5 -> E5 -> G5 -> C6! -> G5 -> C6+E6+G6 power chord
        val notes = listOf(
            Triple(523.25, 0.00, 0.14),
            Triple(659.25, 0.10, 0.14),
            Triple(783.99, 0.20, 0.16),
            Triple(1046.50, 0.32, 0.24),
            Triple(783.99, 0.50, 0.14),
            Triple(1046.50, 0.62, 0.78),
            Triple(1318.51, 0.64, 0.76),
            Triple(1567.98, 0.66, 0.74)
        )
        for ((freq, startSec, durSec) in notes) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val len = (durSec * SAMPLE_RATE).toInt()
            for (i in 0 until len) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (t / 0.012).coerceAtMost(1.0)
                val decay = exp(-t * (2.6 / durSec.coerceAtLeast(0.14)))
                val brass = sin(2.0 * PI * freq * t) +
                    0.42 * sin(2.0 * PI * freq * 2.0 * t) +
                    0.20 * sin(2.0 * PI * freq * 3.0 * t)
                mix[idx] += (tanh(brass * 0.9) * attack * decay * 0.26).toFloat()
            }
        }
        // Celebratory sparkle coins at tail
        val sparkles = listOf(1567.98 to 0.75, 2093.00 to 0.85, 2637.02 to 0.95)
        for ((freq, startSec) in sparkles) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val len = (SAMPLE_RATE * 0.25).toInt()
            for (i in 0 until len) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                mix[idx] += (sin(2.0 * PI * freq * t) * exp(-t * 14.0) * 0.16).toFloat()
            }
        }
        return floatToPcm16(mix, masterGain = 0.78f)
    }

    private fun synthHintSparkle(): ShortArray {
        return synthNoteSequence(
            notes = listOf(659.25 to 0.07, 880.00 to 0.07, 1174.66 to 0.09, 1567.98 to 0.22),
            gain = 0.62f
        )
    }

    private fun synthCartoonTimeUp(): ShortArray {
        return synthNoteSequence(
            notes = listOf(440.00 to 0.13, 392.00 to 0.13, 349.23 to 0.13, 261.63 to 0.30),
            gain = 0.62f
        )
    }

    private fun synthCoinBurst(): ShortArray {
        return synthNoteSequence(
            notes = listOf(1046.50 to 0.06, 1318.51 to 0.06, 1567.98 to 0.08, 2093.00 to 0.22),
            gain = 0.66f
        )
    }

    private fun synthHeartRefill(): ShortArray {
        return synthNoteSequence(
            notes = listOf(523.25 to 0.08, 659.25 to 0.08, 783.99 to 0.10, 1046.50 to 0.24),
            gain = 0.64f
        )
    }

    private fun synthTimeBoost(): ShortArray {
        return synthNoteSequence(
            notes = listOf(587.33 to 0.06, 739.99 to 0.06, 880.00 to 0.06, 1174.66 to 0.20),
            gain = 0.62f
        )
    }

    private fun synthWheelTickBurst(): ShortArray {
        return synthNoteSequence(
            notes = listOf(
                700.0 to 0.05, 820.0 to 0.05, 960.0 to 0.05, 1120.0 to 0.06,
                1320.0 to 0.07, 1560.0 to 0.09, 2093.0 to 0.22
            ),
            gain = 0.62f
        )
    }

    private fun synthChestJackpot(): ShortArray {
        return synthNoteSequence(
            notes = listOf(
                523.25 to 0.07, 659.25 to 0.07, 783.99 to 0.07,
                1046.50 to 0.09, 1318.51 to 0.10, 1567.98 to 0.26
            ),
            gain = 0.72f
        )
    }

    private fun synthPiggySmash(): ShortArray {
        return synthNoteSequence(
            notes = listOf(
                880.00 to 0.05, 1318.51 to 0.06, 1046.50 to 0.06,
                1567.98 to 0.08, 2093.00 to 0.28
            ),
            gain = 0.72f
        )
    }

    private fun synthNoteSequence(notes: List<Pair<Double, Double>>, gain: Float): ShortArray {
        val totalSec = notes.sumOf { it.second }
        val totalSamples = (SAMPLE_RATE * totalSec).toInt().coerceAtLeast(1)
        val mix = FloatArray(totalSamples)
        var cursor = 0
        for ((freq, dur) in notes) {
            val len = (SAMPLE_RATE * dur).toInt()
            for (i in 0 until len) {
                if (cursor + i >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (t / 0.007).coerceAtMost(1.0)
                val decay = exp(-t * (4.2 / dur.coerceAtLeast(0.05)))
                val wave = sin(2.0 * PI * freq * t) + 0.28 * sin(2.0 * PI * freq * 2.0 * t)
                mix[cursor + i] += (wave * attack * decay * 0.68).toFloat()
            }
            cursor += len
        }
        return floatToPcm16(mix, masterGain = gain)
    }

    private fun floatToPcm16(samples: FloatArray, masterGain: Float): ShortArray {
        val out = ShortArray(samples.size)
        for (i in samples.indices) {
            val v = (samples[i] * masterGain).coerceIn(-0.96f, 0.96f)
            out[i] = (v * Short.MAX_VALUE).roundToInt().toShort()
        }
        return out
    }

    private companion object {
        const val SAMPLE_RATE = 22050
        const val CHUNK_SAMPLES = 2048
    }
}
