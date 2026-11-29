package com.myname.mygame.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.myname.mygame.ui.screens.GameOverScreen
import com.myname.mygame.ui.screens.GameScreen
import com.myname.mygame.ui.screens.HomeScreen
import com.myname.mygame.ui.screens.SettingsScreen
import com.myname.mygame.ui.screens.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val GAME = "game"
    const val SETTINGS = "settings"
    const val GAME_OVER = "gameover/{score}/{isNewBest}"

    fun gameOverRoute(score: Int, isNewBest: Boolean): String {
        return "gameover/$score/$isNewBest"
    }
}

/**
 * Manages navigation between Splash, Home, Game, Settings, and Game Over screens.
 */
@Composable
fun AppNavigation(
    highScore: Int,
    soundEnabled: Boolean,
    darkModeEnabled: Boolean,
    onBallTapped: () -> Unit,
    onRoundFinished: (score: Int) -> Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // 1. Splash Screen (2 seconds)
        composable(Routes.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 2. Home Screen
        composable(Routes.HOME) {
            HomeScreen(
                highScore = highScore,
                onPlayClick = { navController.navigate(Routes.GAME) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }

        // 3. Tap Game Screen (30-second timer)
        composable(Routes.GAME) {
            GameScreen(
                highScore = highScore,
                onBallTapped = onBallTapped,
                onBackClick = { navController.popBackStack() },
                onGameOver = { finalScore ->
                    val isNewBest = onRoundFinished(finalScore)
                    navController.navigate(Routes.gameOverRoute(finalScore, isNewBest)) {
                        popUpTo(Routes.GAME) { inclusive = true }
                    }
                }
            )
        }

        // 4. Settings Screen
        composable(Routes.SETTINGS) {
            SettingsScreen(
                soundEnabled = soundEnabled,
                darkModeEnabled = darkModeEnabled,
                onToggleSound = onToggleSound,
                onToggleDarkMode = onToggleDarkMode,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 5. Game Over Screen
        composable(
            route = Routes.GAME_OVER,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("isNewBest") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val finalScore = backStackEntry.arguments?.getInt("score") ?: 0
            val isNewBest = backStackEntry.arguments?.getBoolean("isNewBest") ?: false

            GameOverScreen(
                score = finalScore,
                highScore = highScore,
                isNewHighScore = isNewBest,
                onPlayAgainClick = {
                    navController.navigate(Routes.GAME) {
                        popUpTo(Routes.GAME_OVER) { inclusive = true }
                    }
                },
                onHomeClick = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
    }
}
