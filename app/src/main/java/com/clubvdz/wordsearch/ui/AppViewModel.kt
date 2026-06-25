package com.clubvdz.wordsearch.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clubvdz.wordsearch.WordSearchApp
import com.clubvdz.wordsearch.ads.AdManager
import com.clubvdz.wordsearch.data.AppPreferences
import com.clubvdz.wordsearch.data.ContentRepository
import com.clubvdz.wordsearch.data.Difficulty
import com.clubvdz.wordsearch.data.Progress
import com.clubvdz.wordsearch.data.SavedGame
import com.clubvdz.wordsearch.data.Settings
import com.clubvdz.wordsearch.data.TextSize
import com.clubvdz.wordsearch.data.ThemeMode
import com.clubvdz.wordsearch.game.Cell
import com.clubvdz.wordsearch.game.GeneratedGrid
import com.clubvdz.wordsearch.game.GridGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A pack as shown on the theme-select screen. */
data class PackSummary(
    val id: String,
    val name: String,
    val emoji: String,
    val completed: Int,
    val total: Int,
    val locked: Boolean,
)

/** Everything the puzzle screen needs to render and play one board. */
data class PuzzleUiState(
    val packId: String,
    val packName: String,
    val puzzleId: String,
    val puzzleIndex: Int,
    val totalPuzzles: Int,
    val difficulty: Difficulty,
    val grid: GeneratedGrid,
    val found: Set<String> = emptySet(),
    val freeHintUsed: Boolean = false,
    /** Cells currently highlighted by a hint (first letter or a whole word). */
    val hintCells: List<Cell> = emptyList(),
) {
    val isComplete: Boolean get() = found.size >= grid.placements.size && grid.placements.isNotEmpty()
    val remainingWords: List<String> get() = grid.words.filter { it !in found }
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val content: ContentRepository = (app as WordSearchApp).contentRepository
    private val prefs: AppPreferences = (app as WordSearchApp).preferences
    val ads: AdManager = (app as WordSearchApp).adManager

    val settings: StateFlow<Settings> =
        prefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    private val progressFlow: StateFlow<Progress> =
        prefs.progress.stateIn(viewModelScope, SharingStarted.Eagerly, Progress())

    private val _packs = MutableStateFlow<List<PackSummary>>(emptyList())
    val packs: StateFlow<List<PackSummary>> = _packs.asStateFlow()

    private val _puzzle = MutableStateFlow<PuzzleUiState?>(null)
    val puzzle: StateFlow<PuzzleUiState?> = _puzzle.asStateFlow()

    /** True when a previous game can be resumed (drives the splash screen). */
    val hasResumableGame: StateFlow<Boolean> =
        MutableStateFlow(false).also { flow ->
            viewModelScope.launch {
                prefs.progress.collect { flow.value = it.current != null }
            }
        }

    init {
        refreshPacks()
        viewModelScope.launch {
            settings.collect { ads.setAdsRemoved(it.removeAds) }
        }
    }

    // ---- Settings mutations ----
    fun setTextSize(v: TextSize) = viewModelScope.launch { prefs.setTextSize(v) }
    fun setThemeMode(v: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(v) }
    fun setSoundOn(v: Boolean) = viewModelScope.launch { prefs.setSoundOn(v) }
    fun setRemoveAds(v: Boolean) = viewModelScope.launch { prefs.setRemoveAds(v) }
    fun markAdValueLineShown() = viewModelScope.launch { prefs.setAdValueLineShown(true) }

    /** Changing difficulty regenerates the live board around the same puzzle id. */
    fun setDifficulty(v: Difficulty) = viewModelScope.launch {
        prefs.setDifficulty(v)
        _puzzle.value?.let { startPuzzle(it.packId, it.puzzleId, replaceProgress = true) }
    }

    // ---- Pack / progress helpers ----
    fun refreshPacks() = viewModelScope.launch {
        val manifest = content.manifest()
        val prog = progressFlow.value
        _packs.value = manifest.mapIndexed { index, entry ->
            val total = content.loadPack(entry.id)?.puzzles?.size ?: 0
            val done = prog.completed[entry.id]?.size ?: 0
            PackSummary(
                id = entry.id,
                name = entry.name,
                emoji = entry.emoji,
                completed = done,
                total = total,
                locked = isLocked(entry.id, index, prog),
            )
        }
    }

    private fun isLocked(packId: String, index: Int, prog: Progress): Boolean {
        if (index < content.freePackCount) return false
        if (packId in prog.unlockedPacks) return false
        // Progression: a pack also unlocks once the previous pack is finished.
        return true
    }

    fun unlockPack(packId: String) = viewModelScope.launch {
        prefs.updateProgress { it.copy(unlockedPacks = (it.unlockedPacks + packId).distinct()) }
        refreshPacks()
    }

    // ---- Starting / resuming puzzles ----

    /** Home "Play": resume the saved game, else start the first pack. */
    fun playDefault() = viewModelScope.launch {
        val saved = progressFlow.value.current
        if (saved != null) {
            startPuzzle(saved.packId, saved.puzzleId)
        } else {
            content.firstPackId()?.let { startNextInPack(it) }
        }
    }

    fun resumeSaved() = viewModelScope.launch {
        progressFlow.value.current?.let { startPuzzle(it.packId, it.puzzleId) }
    }

    /** Start the first not-yet-completed puzzle in a pack (or replay the first). */
    fun startNextInPack(packId: String) = viewModelScope.launch {
        val pack = content.loadPack(packId) ?: return@launch
        val done = progressFlow.value.completed[packId]?.toSet() ?: emptySet()
        val next = pack.puzzles.firstOrNull { it.id !in done } ?: pack.puzzles.firstOrNull()
        next?.let { startPuzzle(packId, it.id) }
    }

    fun startPuzzle(packId: String, puzzleId: String, replaceProgress: Boolean = false) =
        viewModelScope.launch { loadPuzzle(packId, puzzleId, replaceProgress) }

    private suspend fun loadPuzzle(packId: String, puzzleId: String, replaceProgress: Boolean) {
        val pack = content.loadPack(packId) ?: return
        val index = pack.puzzles.indexOfFirst { it.id == puzzleId }.coerceAtLeast(0)
        val words = pack.puzzles.getOrNull(index)?.words ?: return
        val difficulty = settings.value.difficulty
        val grid = GridGenerator.generate(puzzleId, words, difficulty)

        val saved = progressFlow.value.current
        val resumeFound =
            if (!replaceProgress && saved?.puzzleId == puzzleId && saved.difficulty == difficulty.name)
                saved.found.toSet().filter { it in grid.words }.toSet()
            else emptySet()
        val resumeFreeHint =
            !replaceProgress && saved?.puzzleId == puzzleId && saved.freeHintUsed

        _puzzle.value = PuzzleUiState(
            packId = packId,
            packName = pack.name,
            puzzleId = puzzleId,
            puzzleIndex = index,
            totalPuzzles = pack.puzzles.size,
            difficulty = difficulty,
            grid = grid,
            found = resumeFound,
            freeHintUsed = resumeFreeHint,
        )
        persistCurrent()
        ads.preloadRewarded()
    }

    /** Move to the next puzzle in the current pack after completion. */
    fun startNextPuzzle() = viewModelScope.launch {
        val state = _puzzle.value ?: return@launch
        val pack = content.loadPack(state.packId) ?: return@launch
        val next = pack.puzzles.getOrNull(state.puzzleIndex + 1)
            ?: pack.puzzles.firstOrNull()
            ?: return@launch
        loadPuzzle(state.packId, next.id, replaceProgress = true)
    }

    // ---- Gameplay ----

    /**
     * Called when the player finishes a swipe/tap selection. If the ordered
     * cells spell an un-found answer word (in either reading direction) it is
     * marked found. Returns true on a successful match (for sound/haptics).
     */
    fun onSelection(cells: List<Cell>): Boolean {
        val state = _puzzle.value ?: return false
        if (cells.size < 2) return false
        for (placement in state.grid.placements) {
            if (placement.word in state.found) continue
            if (placement.cells == cells || placement.cells == cells.asReversed()) {
                val found = state.found + placement.word
                val cleared = state.hintCells.filterNot { it in placement.cells }
                _puzzle.value = state.copy(found = found, hintCells = cleared)
                viewModelScope.launch { onWordFound(found) }
                return true
            }
        }
        return false
    }

    private suspend fun onWordFound(found: Set<String>) {
        val state = _puzzle.value ?: return
        if (state.found != found) return
        if (state.isComplete) {
            markPuzzleComplete(state)
        } else {
            persistCurrent()
        }
    }

    private suspend fun markPuzzleComplete(state: PuzzleUiState) {
        // Record completion and (if the pack is now finished) unlock the next
        // pack — all in one atomic update so we never read a stale count.
        val manifest = content.manifest()
        val idx = manifest.indexOfFirst { it.id == state.packId }
        val packSize = content.loadPack(state.packId)?.puzzles?.size ?: 0
        prefs.updateProgress { prog ->
            val done = (prog.completed[state.packId] ?: emptyList())
                .toMutableSet().apply { add(state.puzzleId) }
            val unlocked = prog.unlockedPacks.toMutableList()
            if (idx >= 0 && idx + 1 < manifest.size && done.size >= packSize) {
                val nextId = manifest[idx + 1].id
                if (nextId !in unlocked) unlocked.add(nextId)
            }
            prog.copy(
                completed = prog.completed + (state.packId to done.toList()),
                unlockedPacks = unlocked,
                current = null,
            )
        }
        refreshPacks()
    }

    // ---- Hints ----

    /** One free hint per puzzle: flash the first letter of an un-found word. */
    fun useFreeHint(): Boolean {
        val state = _puzzle.value ?: return false
        if (state.freeHintUsed) return false
        val target = pickUnfound(state) ?: return false
        _puzzle.value = state.copy(freeHintUsed = true, hintCells = listOf(target.cells.first()))
        viewModelScope.launch { persistCurrent() }
        return true
    }

    /** Rewarded "First letter": flash the first letter of an un-found word. */
    fun rewardFirstLetter() {
        val state = _puzzle.value ?: return
        val target = pickUnfound(state) ?: return
        _puzzle.value = state.copy(hintCells = listOf(target.cells.first()))
    }

    /** Rewarded "Find a word": highlight a whole un-found word's location. */
    fun rewardFindWord() {
        val state = _puzzle.value ?: return
        val target = pickUnfound(state) ?: return
        _puzzle.value = state.copy(hintCells = target.cells)
    }

    /** Rewarded "Solve a word": auto-find one full word. */
    fun rewardSolveWord() {
        val state = _puzzle.value ?: return
        val target = pickUnfound(state) ?: return
        onSelection(target.cells)
    }

    fun clearHint() {
        _puzzle.value = _puzzle.value?.copy(hintCells = emptyList())
    }

    private fun pickUnfound(state: PuzzleUiState) =
        state.grid.placements.firstOrNull { it.word !in state.found }

    private suspend fun persistCurrent() {
        val state = _puzzle.value ?: return
        if (state.isComplete) return
        prefs.updateProgress {
            it.copy(
                current = SavedGame(
                    packId = state.packId,
                    puzzleId = state.puzzleId,
                    difficulty = state.difficulty.name,
                    found = state.found.toList(),
                    freeHintUsed = state.freeHintUsed,
                ),
            )
        }
    }
}
