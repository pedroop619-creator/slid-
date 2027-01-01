package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R

enum class MusicTrack {
    NONE,
    MENU,
    GAMEPLAY
}

enum class SoundEffect(val resource: Int) {
    BLOCK_SLIDE(R.raw.sfx_block_slide),
    HERO_SLIDE(R.raw.sfx_hero_slide),
    UNDO(R.raw.sfx_undo),
    NAV_BACK(R.raw.sfx_nav_back),
    HINT(R.raw.sfx_hint),
    VICTORY(R.raw.sfx_victory),
    TIME_UP(R.raw.sfx_time_up),
    UI_CLICK(R.raw.sfx_ui_click),
    COIN_REWARD(R.raw.sfx_coin_reward),
    HEART_REFILL(R.raw.sfx_heart_refill),
    TIME_BOOST(R.raw.sfx_time_boost),
    WHEEL_SPIN(R.raw.sfx_wheel_spin),
    CHEST_OPEN(R.raw.sfx_chest_open),
    PIGGY_BREAK(R.raw.sfx_piggy_break)
}

class SlideAudioEngine(context: Context) {
    private val app = context.applicationContext
    private val effects = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val samples = SoundEffect.entries.associateWith { effects.load(app, it.resource, 1) }
    private var musicEnabled = false
    private var sfxEnabled = false
    private var foreground = false
    private var tutorialPlaying = false
    private var desiredTrack = MusicTrack.MENU
    private var activeTrack = MusicTrack.NONE
    private var player: MediaPlayer? = null

    fun setAudioSettings(music: Boolean, sfx: Boolean) {
        musicEnabled = music
        sfxEnabled = sfx
        refreshPlayback()
    }

    fun setTrack(track: MusicTrack) {
        desiredTrack = track
        refreshPlayback()
    }

    fun setAppInForeground(inForeground: Boolean) {
        foreground = inForeground
        refreshPlayback()
    }

    fun setTutorialPlaying(playing: Boolean) {
        tutorialPlaying = playing
        refreshPlayback()
    }

    fun playSfx(effect: SoundEffect) {
        if (!sfxEnabled || !foreground || tutorialPlaying) return
        val volume = when (effect) {
            SoundEffect.UI_CLICK, SoundEffect.BLOCK_SLIDE, SoundEffect.HERO_SLIDE -> 0.32f
            else -> 0.38f
        }
        effects.play(samples.getValue(effect), volume, volume, 1, 0, 1f)
    }

    private fun refreshPlayback() {
        if (!foreground || !sfxEnabled || tutorialPlaying) effects.autoPause()
        if (activeTrack != desiredTrack) {
            player?.release()
            player = null
            activeTrack = MusicTrack.NONE
        }
        if (!foreground || !musicEnabled || tutorialPlaying || desiredTrack == MusicTrack.NONE) {
            player?.pause()
            return
        }
        if (player == null) {
            val resource = if (desiredTrack == MusicTrack.MENU) R.raw.music_menu else R.raw.music_play
            player = MediaPlayer.create(app, resource)?.apply {
                isLooping = true
                setVolume(0.32f, 0.32f)
            }
            activeTrack = desiredTrack
        }
        if (player?.isPlaying == false) player?.start()
    }

    fun release() {
        player?.release()
        effects.release()
    }
}
