package com.clubvdz.wordsearch.game

import com.clubvdz.wordsearch.data.Difficulty
import com.clubvdz.wordsearch.data.Direction
import kotlin.random.Random

/** A single cell coordinate in the grid. */
data class Cell(val row: Int, val col: Int)

/** A placed word and the exact cells it occupies (in reading order). */
data class WordPlacement(
    val word: String,
    val cells: List<Cell>,
    val direction: Direction,
) {
    val start: Cell get() = cells.first()
    val end: Cell get() = cells.last()
}

/**
 * A fully realised puzzle board: the letter grid plus where every answer word
 * sits. Generated deterministically so a resumed puzzle regenerates identically
 * (spec §6).
 */
data class GeneratedGrid(
    val size: Int,
    val grid: Array<CharArray>,
    val placements: List<WordPlacement>,
) {
    val words: List<String> get() = placements.map { it.word }

    fun letterAt(row: Int, col: Int): Char = grid[row][col]

    // Identity is defined by content so Compose can treat it as stable state.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GeneratedGrid) return false
        return size == other.size &&
            placements == other.placements &&
            grid.contentDeepEquals(other.grid)
    }

    override fun hashCode(): Int =
        31 * (31 * size + placements.hashCode()) + grid.contentDeepHashCode()
}

/**
 * Places a word list onto a square grid and fills the gaps with random letters.
 *
 * Determinism: a [seed] derived from the puzzle id and difficulty drives all
 * randomness, so the same puzzle always produces the same board — essential for
 * save/resume, which stores only the found-word set.
 */
object GridGenerator {

    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val MAX_PLACEMENT_ATTEMPTS = 300

    /** Stable 64-bit seed from a puzzle id + difficulty name. */
    fun seedFor(puzzleId: String, difficulty: Difficulty): Long {
        var h = 1125899906842597L // prime
        val s = "$puzzleId|${difficulty.name}"
        for (c in s) h = 31 * h + c.code
        return h
    }

    /**
     * Generate a board for [puzzleId] using [difficulty]. Words are taken from
     * [wordPool], filtered to those that fit, deterministically shuffled, and
     * placed until [Difficulty.wordCount] are on the board.
     */
    fun generate(
        puzzleId: String,
        wordPool: List<String>,
        difficulty: Difficulty,
    ): GeneratedGrid {
        val size = difficulty.gridSize
        val rng = Random(seedFor(puzzleId, difficulty))

        val candidates = wordPool
            .map { it.uppercase().filter { ch -> ch in 'A'..'Z' } }
            .filter { it.length in 3..size }
            .distinct()
            .shuffled(rng)

        val grid = Array(size) { CharArray(size) { ' ' } }
        val placements = ArrayList<WordPlacement>()
        val target = difficulty.wordCount

        for (word in candidates) {
            if (placements.size >= target) break
            val placement = tryPlace(word, grid, size, difficulty.directions, rng)
            if (placement != null) {
                placements += placement
                placement.cells.forEachIndexed { i, cell -> grid[cell.row][cell.col] = word[i] }
            }
        }

        // Fill remaining blanks with random letters.
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (grid[r][c] == ' ') grid[r][c] = ALPHABET[rng.nextInt(ALPHABET.length)]
            }
        }

        return GeneratedGrid(size, grid, placements)
    }

    private fun tryPlace(
        word: String,
        grid: Array<CharArray>,
        size: Int,
        directions: Set<Direction>,
        rng: Random,
    ): WordPlacement? {
        val dirs = directions.shuffled(rng)
        repeat(MAX_PLACEMENT_ATTEMPTS) {
            val dir = dirs[rng.nextInt(dirs.size)]
            val row = rng.nextInt(size)
            val col = rng.nextInt(size)
            val cells = cellsFor(word, row, col, dir, size) ?: return@repeat
            if (fits(word, cells, grid)) {
                return WordPlacement(word, cells, dir)
            }
        }
        return null
    }

    private fun cellsFor(
        word: String,
        startRow: Int,
        startCol: Int,
        dir: Direction,
        size: Int,
    ): List<Cell>? {
        val endRow = startRow + dir.dRow * (word.length - 1)
        val endCol = startCol + dir.dCol * (word.length - 1)
        if (endRow !in 0 until size || endCol !in 0 until size) return null
        return List(word.length) { i ->
            Cell(startRow + dir.dRow * i, startCol + dir.dCol * i)
        }
    }

    /** A word fits if every cell is blank or already holds the same letter. */
    private fun fits(word: String, cells: List<Cell>, grid: Array<CharArray>): Boolean {
        for (i in cells.indices) {
            val existing = grid[cells[i].row][cells[i].col]
            if (existing != ' ' && existing != word[i]) return false
        }
        return true
    }
}
