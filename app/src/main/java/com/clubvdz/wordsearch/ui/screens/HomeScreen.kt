package com.clubvdz.wordsearch.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.components.AdBanner
import com.clubvdz.wordsearch.ui.components.BigPrimaryButton
import com.clubvdz.wordsearch.ui.components.BigSecondaryButton

/** Home (spec §3.2): a big Play button, Themes, Settings, and an honest line. */
@Composable
fun HomeScreen(
    vm: AppViewModel,
    activity: Activity,
    onPlay: () -> Unit,
    onThemes: () -> Unit,
    onSettings: () -> Unit,
) {
    val settings by vm.settings.collectAsState()

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Word Search",
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(40.dp))

                BigPrimaryButton(text = "Play", icon = Icons.Filled.PlayArrow, onClick = onPlay)
                Spacer(Modifier.height(18.dp))
                BigSecondaryButton(text = "Themes", icon = Icons.Outlined.GridView, onClick = onThemes)
                Spacer(Modifier.height(18.dp))
                BigSecondaryButton(text = "Settings", icon = Icons.Filled.Settings, onClick = onSettings)

                Spacer(Modifier.height(28.dp))
                Text(
                    text = "Free to play. No subscription.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            // Optional anchored banner, clearly separated from the buttons and
            // never over the grid. Hidden once the user removes ads.
            if (!settings.removeAds) {
                AdBanner(activity = activity, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
