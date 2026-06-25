package com.clubvdz.wordsearch.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.R
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.components.BigPrimaryButton
import com.clubvdz.wordsearch.ui.components.BigSecondaryButton

/**
 * Splash / Resume (spec §3.1). Instant load; if a game is in progress a big
 * Continue button sits on top, New Puzzle below.
 */
@Composable
fun SplashScreen(
    vm: AppViewModel,
    onContinue: () -> Unit,
    onNewPuzzle: () -> Unit,
) {
    val canResume by vm.hasResumableGame.collectAsState()

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Word Search",
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Large Print",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(48.dp))

            if (canResume) {
                BigPrimaryButton(text = "Continue", onClick = onContinue)
                Spacer(Modifier.height(16.dp))
                BigSecondaryButton(text = "New Puzzle", onClick = onNewPuzzle)
            } else {
                BigPrimaryButton(text = "Start Playing", onClick = onNewPuzzle)
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Free to play. No subscription.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
