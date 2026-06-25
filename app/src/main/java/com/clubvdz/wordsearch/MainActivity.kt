package com.clubvdz.wordsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.navigation.WordSearchNavHost
import com.clubvdz.wordsearch.ui.theme.WordSearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Gather consent + initialise ads. Nothing auto-plays; rewarded video is
        // only ever shown when the user taps a hint button (spec §2/§4).
        (application as WordSearchApp).adManager.initialize(this)

        setContent {
            val vm: AppViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            WordSearchTheme(
                themeMode = settings.themeMode,
                textSize = settings.textSize,
            ) {
                WordSearchNavHost(vm = vm, activity = this)
            }
        }
    }
}
