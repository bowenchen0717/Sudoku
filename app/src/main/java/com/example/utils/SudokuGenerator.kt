package com.example.utils

import kotlin.random.Random

object SudokuGenerator {

    data class BoardResult(
        val initialBoard: String,
        val solutionBoard: String
    )

    // Generate a new Sudoku puzzle based on difficulty and an optional seed
    fun generatePuzzle(difficulty: String, seed: Long? = null): BoardResult {
        val random = if (seed != null) Random(seed) else Random.Default
        val board = Array(9) { IntArray(9) { 0 } }

        // 1. Fill diagonal 3x3 blocks
        fillDiagonal(board, random)

        // 2. Solve the rest of the board to get a full solved board
        solveSudoku(board)

        // 3. Save the solution
        val solutionBuilder = StringBuilder()
        for (r in 0..8) {
            for (c in 0..8) {
                solutionBuilder.append(board[r][c])
            }
        }
        val solutionBoardStr = solutionBuilder.toString()

        // 4. Remove cells according to difficulty
        val cluesToRemove = when (difficulty) {
            "Easy" -> 30 // Leaves 51 clues
            "Medium" -> 42 // Leaves 39 clues
            "Hard" -> 51 // Leaves 30 clues
            "Expert" -> 57 // Leaves 24 clues
            else -> 35
        }

        removeClues(board, cluesToRemove, random)

        // 5. Construct initial board string
        val initialBuilder = StringBuilder()
        for (r in 0..8) {
            for (c in 0..8) {
                initialBuilder.append(board[r][c])
            }
        }
        val initialBoardStr = initialBuilder.toString()

        return BoardResult(
            initialBoard = initialBoardStr,
            solutionBoard = solutionBoardStr
        )
    }

    private fun fillDiagonal(board: Array<IntArray>, random: Random) {
        for (i in 0 until 9 step 3) {
            fillBox(board, i, i, random)
        }
    }

    private fun fillBox(board: Array<IntArray>, row: Int, col: Int, random: Random) {
        val numbers = (1..9).shuffled(random).toIntArray()
        var numIdx = 0
        for (r in 0..2) {
            for (c in 0..2) {
                board[row + r][col + c] = numbers[numIdx++]
            }
        }
    }

    private fun isSafe(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        // Check row and column
        for (i in 0..8) {
            if (board[row][i] == num || board[i][col] == num) {
                return false
            }
        }
        // Check 3x3 block
        val startRow = row - row % 3
        val startCol = col - col % 3
        for (r in 0..2) {
            for (c in 0..2) {
                if (board[startRow + r][startCol + c] == num) {
                    return false
                }
            }
        }
        return true
    }

    private fun solveSudoku(board: Array<IntArray>): Boolean {
        var row = -1
        var col = -1
        var isEmpty = true
        for (r in 0..8) {
            for (c in 0..8) {
                if (board[r][c] == 0) {
                    row = r
                    col = c
                    isEmpty = false
                    break
                }
            }
            if (!isEmpty) {
                break
            }
        }

        if (isEmpty) {
            return true
        }

        for (num in 1..9) {
            if (isSafe(board, row, col, num)) {
                board[row][col] = num
                if (solveSudoku(board)) {
                    return true
                }
                board[row][col] = 0
            }
        }
        return false
    }

    private fun removeClues(board: Array<IntArray>, count: Int, random: Random) {
        var removed = 0
        while (removed < count) {
            val cellId = random.nextInt(81)
            val r = cellId / 9
            val c = cellId % 9
            if (board[r][c] != 0) {
                board[r][c] = 0
                removed++
            }
        }
    }

    // Helper to validate if a whole board string is complete and correct
    fun isValidSolution(current: String, solution: String): Boolean {
        if (current.length != 81 || solution.length != 81) return false
        for (i in 0 until 81) {
            if (current[i] == '0' || current[i] != solution[i]) {
                return false
            }
        }
        return true
    }

    // Identify cells that have errors
    fun getErrorIndices(current: String, solution: String): List<Int> {
        val errorIndices = mutableListOf<Int>()
        for (i in 0 until 81) {
            if (current[i] != '0' && current[i] != solution[i]) {
                errorIndices.add(i)
            }
        }
        return errorIndices
    }
}
