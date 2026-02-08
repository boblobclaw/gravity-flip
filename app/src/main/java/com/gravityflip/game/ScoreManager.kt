package com.gravityflip.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages score persistence using SharedPreferences.
 * Tracks high score and statistics.
 */
class ScoreManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PREFS_NAME = "gravity_flip_scores"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_TOTAL_GAMES = "total_games"
        private const val KEY_TOTAL_SCORE = "total_score"
        private const val KEY_TOTAL_FLIPS = "total_flips"
    }
    
    /**
     * Submit a score after game over.
     * Returns true if it's a new high score.
     */
    fun submitScore(score: Int): Boolean {
        val currentHigh = getHighScore()
        val isNewHigh = score > currentHigh
        
        if (isNewHigh) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
        
        // Update statistics
        val totalGames = prefs.getInt(KEY_TOTAL_GAMES, 0)
        val totalScore = prefs.getLong(KEY_TOTAL_SCORE, 0)
        
        prefs.edit()
            .putInt(KEY_TOTAL_GAMES, totalGames + 1)
            .putLong(KEY_TOTAL_SCORE, totalScore + score)
            .apply()
        
        return isNewHigh
    }
    
    fun getHighScore(): Int {
        return prefs.getInt(KEY_HIGH_SCORE, 0)
    }
    
    fun getTotalGames(): Int {
        return prefs.getInt(KEY_TOTAL_GAMES, 0)
    }
    
    fun getAverageScore(): Float {
        val total = prefs.getLong(KEY_TOTAL_SCORE, 0)
        val games = prefs.getInt(KEY_TOTAL_GAMES, 0)
        return if (games > 0) total.toFloat() / games else 0f
    }
    
    fun resetStats() {
        prefs.edit().clear().apply()
    }
}
