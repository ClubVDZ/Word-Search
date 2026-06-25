package com.clubvdz.wordsearch.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.PackSummary
import com.clubvdz.wordsearch.ui.components.BigPrimaryButton
import com.clubvdz.wordsearch.ui.components.BigSecondaryButton
import kotlinx.coroutines.launch

/** Theme / Pack select (spec §3.3): big cards, progress, opt-in unlocks. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectScreen(
    vm: AppViewModel,
    activity: Activity,
    onBack: () -> Unit,
    onPlayPack: (String) -> Unit,
) {
    val packs by vm.packs.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.refreshPacks() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Themes", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        ) {
            items(packs, key = { it.id }) { pack ->
                PackCard(
                    pack = pack,
                    onPlay = { onPlayPack(pack.id) },
                    onUnlock = {
                        vm.ads.showRewarded(
                            activity = activity,
                            onReward = { vm.unlockPack(pack.id) },
                            onUnavailable = {
                                scope.launch {
                                    snackbar.showSnackbar("No video available right now. Please try again in a moment.")
                                }
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun PackCard(pack: PackSummary, onPlay: () -> Unit, onUnlock: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pack.emoji, style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.size(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        pack.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${pack.completed} / ${pack.total} puzzles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (pack.locked) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            if (pack.total > 0) {
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { if (pack.total == 0) 0f else pack.completed.toFloat() / pack.total },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )
            }

            Spacer(Modifier.height(16.dp))
            if (pack.locked) {
                BigSecondaryButton(
                    text = "Unlock with a short video  ▶",
                    icon = Icons.Filled.Lock,
                    onClick = onUnlock,
                )
            } else {
                BigPrimaryButton(text = "Play", icon = Icons.Filled.PlayArrow, onClick = onPlay)
            }
        }
    }
}
