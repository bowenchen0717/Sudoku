package com.example.ui.components.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SudokuBoard(
    currentBoard: String,
    initialBoard: String,
    notes: List<Set<Int>>,
    selectedCell: Int?,
    errorIndices: List<Int>,
    highlightedValue: Char?,
    inputMode: String,
    selectedNumber: Int?,
    onCellSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(
                BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                RoundedCornerShape(12.dp)
            )
            .background(MaterialTheme.colorScheme.surface)
            .testTag("sudoku_grid")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (blockRow in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (blockCol in 0..2) {
                        // 3x3 block container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(
                                    BorderStroke(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    )
                                )
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                for (cellRowInBlock in 0..2) {
                                    Row(modifier = Modifier.weight(1f)) {
                                        for (cellColInBlock in 0..2) {
                                            val globalRow = blockRow * 3 + cellRowInBlock
                                            val globalCol = blockCol * 3 + cellColInBlock
                                            val cellIndex = globalRow * 9 + globalCol

                                            val isSelected = selectedCell == cellIndex
                                            val initialVal = initialBoard.getOrElse(cellIndex) { '0' }
                                            val currentVal = currentBoard.getOrElse(cellIndex) { '0' }
                                            val isStartingClue = initialVal != '0'

                                            val isError = errorIndices.contains(cellIndex)

                                            // Selection row/col/box highlight
                                            val inSelectionRowOrCol = selectedCell?.let { sel ->
                                                val selRow = sel / 9
                                                val selCol = sel % 9
                                                val selBlockRow = selRow / 3
                                                val selBlockCol = selCol / 3
                                                globalRow == selRow || globalCol == selCol || (globalRow / 3 == selBlockRow && globalCol / 3 == selBlockCol)
                                            } ?: false

                                            // Matching number highlight
                                            val isSameValueHighlight = highlightedValue != null && currentVal == highlightedValue && currentVal != '0'

                                            val cellBgColor = when {
                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                                                isSameValueHighlight -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                                inSelectionRowOrCol -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                                else -> Color.Transparent
                                            }

                                            val numberColor = when {
                                                isStartingClue -> MaterialTheme.colorScheme.primary
                                                isError -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .border(
                                                        BorderStroke(
                                                            0.5.dp,
                                                            MaterialTheme.colorScheme.outlineVariant
                                                        )
                                                    )
                                                    .background(cellBgColor)
                                                    .clickable { onCellSelect(cellIndex) }
                                                    .testTag("cell_$cellIndex"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (currentVal != '0') {
                                                    Text(
                                                        text = currentVal.toString(),
                                                        fontSize = 20.sp,
                                                        fontWeight = if (isStartingClue) FontWeight.ExtraBold else FontWeight.Bold,
                                                        color = numberColor
                                                    )
                                                } else {
                                                    val cellNotes = notes.getOrElse(cellIndex) { emptySet() }
                                                    if (cellNotes.isNotEmpty()) {
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(1.dp)
                                                        ) {
                                                            for (r in 0..2) {
                                                                Row(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .weight(1f)
                                                                ) {
                                                                    for (c in 1..3) {
                                                                        val noteNum = r * 3 + c
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .weight(1f)
                                                                                .fillMaxHeight(),
                                                                            contentAlignment = Alignment.Center
                                                                        ) {
                                                                            if (cellNotes.contains(noteNum)) {
                                                                                val isHighlighted = (inputMode == "NumberFirst" && selectedNumber == noteNum)
                                                                                Text(
                                                                                    text = noteNum.toString(),
                                                                                    fontSize = 9.sp,
                                                                                    lineHeight = 9.sp,
                                                                                    fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Bold,
                                                                                    color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                                                    textAlign = TextAlign.Center
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
