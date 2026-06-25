package com.clubvdz.wordsearch

import com.clubvdz.wordsearch.data.Difficulty
import com.clubvdz.wordsearch.game.GridGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridGeneratorTest {

    private val pool = listOf(
        "CAT", "HORSE", "RABBIT", "SPARROW", "TIGER", "ZEBRA",
        "MOUSE", "GOAT", "OTTER", "ROBIN", "FINCH", "PANDA",
    )

    @Test
    fun `generation is deterministic for the same id and difficulty`() {
        val a = GridGenerator.generate("animals-001", pool, Difficulty.EASY)
        val b = GridGenerator.generate("animals-001", pool, Difficulty.EASY)
        assertEquals(a.placements, b.placements)
        assertTrue(a.grid.contentDeepEquals(b.grid))
    }

    @Test
    fun `grid size matches the chosen difficulty`() {
        val grid = GridGenerator.generate("animals-002", pool, Difficulty.HARD)
        assertEquals(Difficulty.HARD.gridSize, grid.size)
        assertEquals(Difficulty.HARD.gridSize, grid.grid.size)
    }

    @Test
    fun `every placed word actually reads correctly along its cells`() {
        val grid = GridGenerator.generate("animals-003", pool, Difficulty.MEDIUM)
        assertTrue("expected at least one word placed", grid.placements.isNotEmpty())
        for (placement in grid.placements) {
            val spelled = placement.cells.map { grid.letterAt(it.row, it.col) }.joinToString("")
            assertEquals(placement.word, spelled)
        }
    }

    @Test
    fun `very easy uses only forward straight directions`() {
        val grid = GridGenerator.generate("animals-004", pool, Difficulty.VERY_EASY)
        for (placement in grid.placements) {
            assertTrue(placement.direction in Difficulty.VERY_EASY.directions)
        }
    }
}
