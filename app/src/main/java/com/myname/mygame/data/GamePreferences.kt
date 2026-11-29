package com.myname.mygame.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Simple helper class using Android SharedPreferences to save and load
 * the player's high score, sound setting, and dark mode preference.
 */
class GamePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Returns the saved high score (defaults to 0). */
    fun getHighScore(): Int {
        return prefs.getInt(KEY_HIGH_SCORE, 0)
    }

    /** Saves a new high score if it beats the current saved value. */
    fun saveHighScoreIfHigher(score: Int): Boolean {
        val currentBest = getHighScore()
        return if (score > currentBest) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
            true
        } else {
            false
        }
    }

    /** Returns true when sound effects are enabled (defaults to true). */
    fun isSoundEnabled(): Boolean {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true)
    }

    /** Saves the user's sound ON/OFF choice. */
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    /** Returns true when Dark Mode is enabled (defaults to false). */
    fun isDarkMode(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    /** Saves the user's Dark Mode ON/OFF choice. */
    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "my_game_app_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_DARK_MODE = "dark_mode"
    }
}
