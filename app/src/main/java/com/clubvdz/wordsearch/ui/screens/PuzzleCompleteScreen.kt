package com.clubvdz.wordsearch.ui.screens

import android.app.Activity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.components.AdBanner
import com.clubvdz.wordsearch.ui.components.BigPrimaryButton
import com.clubvdz.wordsearch.ui.components.BigSecondaryButton

/**
 * Puzzle complete (spec §3.5): calm congratulations, a gentle (non-flashing)
 * animation, Next puzzle (primary) and Back to themes (secondary). This is the
 * only place an interstitial may ever appear — and only at pack completion,
 * capped and muted (disabled in v1 via [com.clubvdz.wordsearch.ads.AdManager]).
 */
@Composable
fun PuzzleCompleteScreen(
    vm: AppViewModel,
    activity: Activity,
    onNext: () -> Unit,
    onThemes: () -> Unit,
) {
    val puzzle by vm.puzzle.collectAsState()
    val settings by vm.settings.collectAsState()

    var appear by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (appear) 1f else 0.6f,
        animationSpec = tween(durationMillis = 450),
        label = "checkScale",
    )

    LaunchedEffect(Unit) {
        appear = true
        // At pack completion only; no-op in v1 (interstitials disabled).
        vm.ads.maybeShowInterstitialAtPackComplete(activity)
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(110.dp).scale(scale),
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "Well done!",
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    puzzle?.let { "You finished puzzle ${it.puzzleIndex + 1} of ${it.totalPuzzles}." }
                        ?: "Puzzle complete.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(40.dp))

                BigPrimaryButton(text = "Next puzzle", onClick = onNext)
                Spacer(Modifier.height(16.dp))
                BigSecondaryButton(text = "Back to themes", onClick = onThemes)
            }

            if (!settings.removeAds) {
                AdBanner(activity = activity, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
