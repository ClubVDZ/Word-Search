package com.clubvdz.wordsearch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.clubvdz.wordsearch.game.Cell
import com.clubvdz.wordsearch.game.GeneratedGrid
import com.clubvdz.wordsearch.ui.theme.LocalGameColors
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val EIGHT_DIRECTIONS = listOf(
    1 to 0, -1 to 0, 0 to 1, 0 to -1,
    1 to 1, 1 to -1, -1 to 1, -1 to -1,
)

/**
 * The play grid. Supports both senior-friendly input methods (spec §2):
 *  - **Swipe**: drag across letters; the selection snaps to the nearest of the
 *    eight straight lines so a shaky drag still reads cleanly.
 *  - **Tap**: tap the first letter, then the last letter of a word.
 *
 * Letters scale with the chosen text size because the whole grid scales to fill
 * the width at the current [GeneratedGrid.size].
 */
@Composable
@Suppress("unused")
fun WordSearchGrid(
    grid: GeneratedGrid,
    foundPlacementIndices: Set<Int>,
    hintCells: List<Cell>,
    onSelection: (List<Cell>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = LocalGameColors
    val letterColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val boardColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth().aspectRatio(1f)) {
        val boardPx = with(density) { maxWidth.toPx() }
        val cell = boardPx / grid.size

        // Live selection state (cells under the current swipe/tap interaction).
        var selection by remember { mutableStateOf<List<Cell>>(emptyList()) }
        var tapAnchor by remember { mutableStateOf<Cell?>(null) }

        fun cellAt(offset: Offset): Cell {
            val col = (offset.x / cell).toInt().coerceIn(0, grid.size - 1)
            val row = (offset.y / cell).toInt().coerceIn(0, grid.size - 1)
            return Cell(row, col)
        }

        val letterPaint = remember(cell, letterColor) {
            android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = letterColor.toArgb()
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = cell * 0.6f
                isFakeBoldText = true
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(grid) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            tapAnchor = null
                            selection = listOf(cellAt(offset))
                        },
                        onDrag = { change, _ ->
                            val anchor = selection.firstOrNull() ?: return@detectDragGestures
                            selection = lineBetween(anchor, cellAt(change.position), grid.size)
                            change.consume()
                        },
                        onDragEnd = {
                            if (selection.size >= 2) onSelection(selection)
                            selection = emptyList()
                        },
                        onDragCancel = { selection = emptyList() },
                    )
                }
                .pointerInput(grid) {
                    detectTapGestures { offset ->
                        val tapped = cellAt(offset)
                        val anchor = tapAnchor
                        if (anchor == null) {
                            tapAnchor = tapped
                            selection = listOf(tapped)
                        } else if (anchor == tapped) {
                            // Tapping the anchor again cancels.
                            tapAnchor = null
                            selection = emptyList()
                        } else {
                            val line = lineBetween(anchor, tapped, grid.size)
                            if (line.size >= 2) onSelection(line)
                            tapAnchor = null
                            selection = emptyList()
                        }
                    }
                },
        ) {
            drawBoard(boardColor)

            // Found words: a soft coloured capsule behind the letters.
            grid.placements.forEachIndexed { index, placement ->
                if (index in foundPlacementIndices) {
                    val color = gameColors.foundPalette[index % gameColors.foundPalette.size]
                    drawCapsule(placement.start, placement.end, cell, color.copy(alpha = 0.45f))
                }
            }

            // Hint highlight (first letter or a whole word) — distinct hint colour.
            hintCells.forEach { c -> drawCellHighlight(c, cell, gameColors.hint.copy(alpha = 0.40f)) }

            // Current interactive selection.
            if (selection.size >= 2) {
                drawCapsule(selection.first(), selection.last(), cell, gameColors.selection.copy(alpha = 0.55f))
            } else if (selection.size == 1) {
                drawCellHighlight(selection.first(), cell, gameColors.selection.copy(alpha = 0.45f))
            }

            // Letters on top. Draw straight to the native canvas for speed.
            val nativeCanvas = drawContext.canvas.nativeCanvas
            val baselineShift = (letterPaint.descent() + letterPaint.ascent()) / 2f
            for (r in 0 until grid.size) {
                for (col in 0 until grid.size) {
                    val cx = col * cell + cell / 2f
                    val cy = r * cell + cell / 2f - baselineShift
                    nativeCanvas.drawText(grid.letterAt(r, col).toString(), cx, cy, letterPaint)
                }
            }
        }
    }
}

private fun DrawScope.drawBoard(board: Color) {
    drawRoundRect(
        color = board,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
    )
}

private fun DrawScope.drawCellHighlight(c: Cell, cell: Float, color: Color) {
    drawCircle(
        color = color,
        radius = cell * 0.42f,
        center = Offset(c.col * cell + cell / 2f, c.row * cell + cell / 2f),
    )
}

private fun DrawScope.drawCapsule(start: Cell, end: Cell, cell: Float, color: Color) {
    val from = Offset(start.col * cell + cell / 2f, start.row * cell + cell / 2f)
    val to = Offset(end.col * cell + cell / 2f, end.row * cell + cell / 2f)
    drawLine(
        color = color,
        start = from,
        end = to,
        strokeWidth = cell * 0.78f,
        cap = StrokeCap.Round,
    )
}

/**
 * Snap [target] onto the nearest of the eight straight lines from [anchor] and
 * return the cells along it. This keeps a shaky drag readable — exactly the
 * motor-friendliness the audience needs.
 */
private fun lineBetween(anchor: Cell, target: Cell, size: Int): List<Cell> {
    val dr = target.row - anchor.row
    val dc = target.col - anchor.col
    if (dr == 0 && dc == 0) return listOf(anchor)

    // Choose the unit direction whose ray best aligns with the drag vector.
    var bestDir = EIGHT_DIRECTIONS[0]
    var bestScore = Float.NEGATIVE_INFINITY
    for (d in EIGHT_DIRECTIONS) {
        val mag = sqrt((d.first * d.first + d.second * d.second).toFloat())
        val score = (dr * d.first + dc * d.second) / mag
        if (score > bestScore) {
            bestScore = score
            bestDir = d
        }
    }
    val (ur, uc) = bestDir
    // Project the drag length onto the chosen direction (in whole cells).
    val dot = dr * ur + dc * uc
    val lenSq = ur * ur + uc * uc
    val steps = (dot.toFloat() / lenSq).roundToInt().coerceAtLeast(1)

    val cells = ArrayList<Cell>(steps + 1)
    for (i in 0..steps) {
        val rr = anchor.row + ur * i
        val cc = anchor.col + uc * i
        if (rr !in 0 until size || cc !in 0 until size) break
        cells.add(Cell(rr, cc))
    }
    return cells
}
