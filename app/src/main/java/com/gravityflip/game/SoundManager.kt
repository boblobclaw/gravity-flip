package com.gravityflip.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Sound Manager for game audio effects.
 * 
 * Currently uses haptic feedback as placeholder for sounds.
 * To add actual sounds:
 * 1. Add .ogg or .mp3 files to res/raw/
 * 2. Load them in init block: soundPool.load(context, R.raw.sound_name, 1)
 * 3. Play them in the respective play methods
 * 
 * Suggested sound files to add:
 * - flip.ogg: Quick "whoosh" sound for gravity flip
 * - score.ogg: Pleasant "ding" or "coin" sound
 * - near_miss.ogg: Tense "swoosh" for close calls
 * - death.ogg: Impact/explosion sound
 */
class SoundManager(private val context: Context) {
    
    private val soundPool: SoundPool
    private val vibrator: Vibrator?
    
    // Sound IDs (to be loaded from res/raw/)
    private var flipSoundId = 0
    private var scoreSoundId = 0
    private var nearMissSoundId = 0
    private var deathSoundId = 0
    
    private var soundsEnabled = true
    private var hapticsEnabled = true
    
    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttributes)
            .build()
        
        // Get vibrator service
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        // TODO: Load actual sound files when added to res/raw/
        // Example:
        // flipSoundId = soundPool.load(context, R.raw.flip, 1)
        // scoreSoundId = soundPool.load(context, R.raw.score, 1)
        // nearMissSoundId = soundPool.load(context, R.raw.near_miss, 1)
        // deathSoundId = soundPool.load(context, R.raw.death, 1)
    }
    
    fun playFlip() {
        if (soundsEnabled && flipSoundId != 0) {
            soundPool.play(flipSoundId, 0.7f, 0.7f, 1, 0, 1.2f)
        }
        vibrate(10)
    }
    
    fun playScore() {
        if (soundsEnabled && scoreSoundId != 0) {
            soundPool.play(scoreSoundId, 0.8f, 0.8f, 1, 0, 1.0f)
        }
        vibrate(5)
    }
    
    fun playNearMiss() {
        if (soundsEnabled && nearMissSoundId != 0) {
            soundPool.play(nearMissSoundId, 0.6f, 0.6f, 1, 0, 1.5f)
        }
        vibrate(15)
    }
    
    fun playDeath() {
        if (soundsEnabled && deathSoundId != 0) {
            soundPool.play(deathSoundId, 1.0f, 1.0f, 1, 0, 0.8f)
        }
        vibrate(100)
    }
    
    private fun vibrate(durationMs: Long) {
        if (!hapticsEnabled) return
        
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(durationMs)
            }
        }
    }
    
    fun setSoundsEnabled(enabled: Boolean) {
        soundsEnabled = enabled
    }
    
    fun setHapticsEnabled(enabled: Boolean) {
        hapticsEnabled = enabled
    }
    
    fun release() {
        soundPool.release()
    }
}
