package com.myname.mygame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.myname.mygame.audio.SoundEffects
import com.myname.mygame.data.GamePreferences
import com.myname.mygame.ui.navigation.AppNavigation
import com.myname.mygame.ui.theme.MyGameAppTheme

/**
 * Main entry point of Sky Fight.
 * Initializes saved preferences, sound effects, Material 3 theme, and screen navigation.
 */
class MainActivity : ComponentActivity() {

    private lateinit var preferences: GamePreferences
    private lateinit var soundEffects: SoundEffects

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = GamePreferences(applicationContext)
        soundEffects = SoundEffects()

        // Observable app state backed by SharedPreferences
        var highScore by mutableIntStateOf(preferences.getHighScore())
        var soundEnabled by mutableStateOf(preferences.isSoundEnabled())
        var darkModeEnabled by mutableStateOf(preferences.isDarkMode())

        setContent {
            MyGameAppTheme(darkTheme = darkModeEnabled) {
                AppNavigation(
                    highScore = highScore,
                    soundEnabled = soundEnabled,
                    darkModeEnabled = darkModeEnabled,
                    onBallTapped = {
                        soundEffects.playTap(soundEnabled)
                    },
                    onRoundFinished = { finalScore ->
                        soundEffects.playGameOver(soundEnabled)
                        val isNewBest = preferences.saveHighScoreIfHigher(finalScore)
                        if (isNewBest) {
                            highScore = finalScore
                        }
                        isNewBest
                    },
                    onToggleSound = { enabled ->
                        soundEnabled = enabled
                        preferences.setSoundEnabled(enabled)
                        if (enabled) {
                            soundEffects.playTap(true)
                        }
                    },
                    onToggleDarkMode = { enabled ->
                        darkModeEnabled = enabled
                        preferences.setDarkMode(enabled)
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        soundEffects.release()
        super.onDestroy()
    }
}
