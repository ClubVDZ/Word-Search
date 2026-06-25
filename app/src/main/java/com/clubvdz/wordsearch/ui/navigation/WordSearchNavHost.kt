package com.clubvdz.wordsearch.ui.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.screens.HomeScreen
import com.clubvdz.wordsearch.ui.screens.PuzzleCompleteScreen
import com.clubvdz.wordsearch.ui.screens.PuzzleScreen
import com.clubvdz.wordsearch.ui.screens.SettingsScreen
import com.clubvdz.wordsearch.ui.screens.SplashScreen
import com.clubvdz.wordsearch.ui.screens.ThemeSelectScreen

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val THEMES = "themes"
    const val PUZZLE = "puzzle"
    const val COMPLETE = "complete"
    const val SETTINGS = "settings"
}

@Composable
fun WordSearchNavHost(vm: AppViewModel, activity: Activity) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                vm = vm,
                onContinue = {
                    // Keep Home at the bottom of the stack so "back" from the
                    // resumed puzzle lands on the hub, not the splash.
                    vm.resumeSaved()
                    nav.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    nav.navigate(Routes.PUZZLE)
                },
                onNewPuzzle = {
                    nav.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                activity = activity,
                onPlay = { vm.playDefault(); nav.navigate(Routes.PUZZLE) },
                onThemes = { nav.navigate(Routes.THEMES) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.THEMES) {
            ThemeSelectScreen(
                vm = vm,
                activity = activity,
                onBack = { nav.popBackStack() },
                onPlayPack = { packId ->
                    vm.startNextInPack(packId)
                    nav.navigate(Routes.PUZZLE)
                },
            )
        }
        composable(Routes.PUZZLE) {
            PuzzleScreen(
                vm = vm,
                activity = activity,
                onBack = { nav.popBackStack() },
                onComplete = {
                    nav.navigate(Routes.COMPLETE) {
                        popUpTo(Routes.PUZZLE) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.COMPLETE) {
            PuzzleCompleteScreen(
                vm = vm,
                activity = activity,
                onNext = {
                    vm.startNextPuzzle()
                    nav.navigate(Routes.PUZZLE) {
                        popUpTo(Routes.COMPLETE) { inclusive = true }
                    }
                },
                onThemes = {
                    nav.navigate(Routes.THEMES) {
                        popUpTo(Routes.COMPLETE) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(vm = vm, onBack = { nav.popBackStack() })
        }
    }
}
