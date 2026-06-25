package com.clubvdz.wordsearch.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Content is pure data — themes scale infinitely with no new art (spec §5).
 * We store only word *pools* per puzzle; the grid itself is generated at
 * runtime so storage stays tiny and difficulty can change anywhere.
 */
@Serializable
data class Pack(
    val id: String,
    @SerialName("pack") val name: String,
    val emoji: String = "",
    val puzzles: List<PuzzleDef> = emptyList(),
)

@Serializable
data class PuzzleDef(
    val id: String,
    val words: List<String> = emptyList(),
)

@Serializable
data class PackManifest(val packs: List<PackEntry> = emptyList())

@Serializable
data class PackEntry(
    val id: String,
    val name: String,
    val emoji: String = "",
    val file: String,
)

/**
 * Difficulty is expressed through grid size and word count — never a clock
 * (spec §5). New players default to [EASY] and may change it anywhere.
 */
enum class Difficulty(
    val label: String,
    val gridSize: Int,
    val wordCount: Int,
    val directions: Set<Direction>,
) {
    VERY_EASY("Very Easy", 7, 5, Direction.STRAIGHT_FORWARD),
    EASY("Easy", 9, 7, Direction.FORWARD_WITH_DIAGONALS),
    MEDIUM("Medium", 11, 9, Direction.PLUS_REVERSED),
    HARD("Hard", 13, 11, Direction.ALL);

    companion object {
        val DEFAULT = EASY
        fun fromName(name: String?): Difficulty =
            Difficulty.entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

/** User-adjustable type scale (spec §2: Large / Larger / Largest). */
enum class TextSize(val label: String, val scale: Float) {
    LARGE("Large", 1.0f),
    LARGER("Larger", 1.18f),
    LARGEST("Largest", 1.38f);

    companion object {
        val DEFAULT = LARGE
        fun fromName(name: String?): TextSize =
            TextSize.entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Match device");

    companion object {
        val DEFAULT = LIGHT
        fun fromName(name: String?): ThemeMode =
            ThemeMode.entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

/**
 * The eight placement directions. Each is tagged so difficulty tiers can opt
 * in to forward-only, diagonals, and reversed words progressively.
 */
enum class Direction(val dRow: Int, val dCol: Int) {
    EAST(0, 1),
    SOUTH(1, 0),
    SOUTH_EAST(1, 1),
    NORTH_EAST(-1, 1),
    WEST(0, -1),
    NORTH(-1, 0),
    NORTH_WEST(-1, -1),
    SOUTH_WEST(1, -1);

    companion object {
        /** Horizontal + vertical, reading forward only. */
        val STRAIGHT_FORWARD = setOf(EAST, SOUTH)

        /** Adds the forward-reading diagonals. */
        val FORWARD_WITH_DIAGONALS = STRAIGHT_FORWARD + setOf(SOUTH_EAST, NORTH_EAST)

        /** Adds reversed horizontal/vertical reading. */
        val PLUS_REVERSED = FORWARD_WITH_DIAGONALS + setOf(WEST, NORTH)

        /** Every direction, including reversed diagonals. */
        val ALL = setOf(
            EAST, SOUTH, SOUTH_EAST, NORTH_EAST, WEST, NORTH, NORTH_WEST, SOUTH_WEST,
        )
    }
}
