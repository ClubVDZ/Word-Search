package com.clubvdz.wordsearch.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.data.Difficulty
import com.clubvdz.wordsearch.ui.AppViewModel
import com.clubvdz.wordsearch.ui.components.WordSearchGrid
import kotlinx.coroutines.launch

private const val AD_VALUE_LINE = "Watching a short ad keeps the game free — thanks for the support."

/** Puzzle — the core screen (spec §3.4). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PuzzleScreen(
    vm: AppViewModel,
    activity: Activity,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    val puzzle by vm.puzzle.collectAsState()
    val settings by vm.settings.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showHints by remember { mutableStateOf(false) }
    var showDifficulty by remember { mutableStateOf(false) }

    val state = puzzle
    // Move to the completion screen the moment the last word is found.
    LaunchedEffect(state?.isComplete) {
        if (state?.isComplete == true) onComplete()
    }

    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading…", style = MaterialTheme.typography.titleLarge)
        }
        return
    }

    fun runRewarded(action: () -> Unit) {
        showHints = false
        if (!settings.adValueLineShown) {
            vm.markAdValueLineShown()
            scope.launch { snackbar.showSnackbar(AD_VALUE_LINE) }
        }
        vm.ads.showRewarded(
            activity = activity,
            onReward = action,
            onUnavailable = {
                scope.launch {
                    snackbar.showSnackbar("No video available right now. Please try again in a moment.")
                }
            },
        )
    }

    val foundIndices = state.grid.placements.indices
        .filter { state.grid.placements[it].word in state.found }
        .toSet()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(state.packName, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back (your place is saved)")
                    }
                },
                actions = {
                    IconButton(onClick = { showDifficulty = true }) {
                        Icon(Icons.Filled.Tune, contentDescription = "Difficulty")
                    }
                    TextButton(onClick = { showHints = true }) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null)
                        Spacer(Modifier.height(0.dp))
                        Text("  Hint", style = MaterialTheme.typography.titleMedium)
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Puzzle ${state.puzzleIndex + 1} of ${state.totalPuzzles}  ·  ${state.found.size}/${state.grid.placements.size} found",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            WordSearchGrid(
                grid = state.grid,
                foundPlacementIndices = foundIndices,
                hintCells = state.hintCells,
                onSelection = { cells ->
                    val matched = vm.onSelection(cells)
                    if (matched && settings.soundOn) {
                        // Sound/haptics hook — kept silent by default; wire up a
                        // gentle chime here if soundOn.
                    }
                },
            )

            Spacer(Modifier.height(16.dp))
            WordList(words = state.grid.words, found = state.found)
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showHints) {
        HintDialog(
            freeHintAvailable = !state.freeHintUsed,
            onDismiss = { showHints = false },
            onFreeHint = {
                showHints = false
                if (!vm.useFreeHint()) {
                    scope.launch { snackbar.showSnackbar("You've used your free hint for this puzzle.") }
                }
            },
            onFindWord = { runRewarded { vm.rewardFindWord() } },
            onFirstLetter = { runRewarded { vm.rewardFirstLetter() } },
            onSolveWord = { runRewarded { vm.rewardSolveWord() } },
        )
    }

    if (showDifficulty) {
        DifficultyDialog(
            current = state.difficulty,
            onDismiss = { showDifficulty = false },
            onPick = {
                showDifficulty = false
                vm.setDifficulty(it)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordList(words: List<String>, found: Set<String>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        words.forEach { word ->
            val isFound = word in found
            Text(
                text = word,
                style = MaterialTheme.typography.titleMedium,
                color = if (isFound) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isFound) TextDecoration.LineThrough else null,
                modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun HintDialog(
    freeHintAvailable: Boolean,
    onDismiss: () -> Unit,
    onFreeHint: () -> Unit,
    onFindWord: () -> Unit,
    onFirstLetter: () -> Unit,
    onSolveWord: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Need a hint?", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (freeHintAvailable) "Use your free hint, or watch a short video for more help."
                    else "Watch a short video for more help. Each one keeps the game free.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (freeHintAvailable) {
                    TextButton(onClick = onFreeHint, modifier = Modifier.fillMaxWidth()) {
                        Text("Free hint — first letter", style = MaterialTheme.typography.titleMedium)
                    }
                }
                TextButton(onClick = onFindWord, modifier = Modifier.fillMaxWidth()) {
                    Text("Find a word   ▶ video", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onFirstLetter, modifier = Modifier.fillMaxWidth()) {
                    Text("First letter   ▶ video", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onSolveWord, modifier = Modifier.fillMaxWidth()) {
                    Text("Solve a word   ▶ video", style = MaterialTheme.typography.titleMedium)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", style = MaterialTheme.typography.titleMedium)
            }
        },
    )
}

@Composable
private fun DifficultyDialog(
    current: Difficulty,
    onDismiss: () -> Unit,
    onPick: (Difficulty) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Difficulty", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Bigger grids with more words — never a clock. Change it any time.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                FlowRowDifficulty(current = current, onPick = onPick)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", style = MaterialTheme.typography.titleMedium)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun FlowRowDifficulty(current: Difficulty, onPick: (Difficulty) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Difficulty.entries.forEach { d ->
            val selected = d == current
            AssistChip(
                onClick = { onPick(d) },
                label = { Text("${d.label} (${d.gridSize}×${d.gridSize})") },
                colors = if (selected) {
                    AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        labelColor = MaterialTheme.colorScheme.onPrimary,
                    )
                } else AssistChipDefaults.assistChipColors(),
            )
        }
    }
}
