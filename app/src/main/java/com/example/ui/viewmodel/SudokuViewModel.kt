package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.DailyChallenge
import com.example.data.model.DynamicRecommendation
import com.example.data.model.GameSession
import com.example.data.model.GameSnapshot
import com.example.data.model.ScoreRecord
import com.example.data.model.UserStats
import com.example.data.repository.SudokuRepository
import com.example.ui.theme.SudokuTheme
import com.example.utils.SudokuGenerator
import com.example.utils.SoundEffectsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SudokuViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("sudoku_prefs", Context.MODE_PRIVATE)

    private val repository: SudokuRepository
    val allStats: StateFlow<List<UserStats>>
    val allDailyChallenges: StateFlow<List<DailyChallenge>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SudokuRepository(database.sudokuDao())
        allStats = repository.allStats.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allDailyChallenges = repository.allDailyChallenges.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        // Initialize sound effects system
        SoundEffectsManager.init()
        SoundEffectsManager.setSoundEnabled(prefs.getBoolean("is_sound_enabled", true))
    }

    // --- GAME STATES ---
    private val _currentBoard = MutableStateFlow("0".repeat(81))
    val currentBoard: StateFlow<String> = _currentBoard.asStateFlow()

    private val _initialBoard = MutableStateFlow("0".repeat(81))
    val initialBoard: StateFlow<String> = _initialBoard.asStateFlow()

    private val _solutionBoard = MutableStateFlow("1".repeat(81))
    val solutionBoard: StateFlow<String> = _solutionBoard.asStateFlow()

    private val _notes = MutableStateFlow<List<Set<Int>>>(List(81) { emptySet() })
    val notes: StateFlow<List<Set<Int>>> = _notes.asStateFlow()

    private val _selectedCell = MutableStateFlow<Int?>(null)
    val selectedCell: StateFlow<Int?> = _selectedCell.asStateFlow()

    private val _elapsedTimeSeconds = MutableStateFlow(0L)
    val elapsedTimeSeconds: StateFlow<Long> = _elapsedTimeSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _isGameCompleted = MutableStateFlow(false)
    val isGameCompleted: StateFlow<Boolean> = _isGameCompleted.asStateFlow()

    private val _difficulty = MutableStateFlow("Medium")
    val difficulty: StateFlow<String> = _difficulty.asStateFlow()

    private val _isDailyChallenge = MutableStateFlow(false)
    val isDailyChallenge: StateFlow<Boolean> = _isDailyChallenge.asStateFlow()

    private val _currentDateString = MutableStateFlow("")
    val currentDateString: StateFlow<String> = _currentDateString.asStateFlow()

    private val _hintsUsed = MutableStateFlow(0)
    val hintsUsed: StateFlow<Int> = _hintsUsed.asStateFlow()

    // Preferences / Toggles
    private val _autoCheckErrors = MutableStateFlow(true)
    val autoCheckErrors: StateFlow<Boolean> = _autoCheckErrors.asStateFlow()

    private val _isNotesMode = MutableStateFlow(false)
    val isNotesMode: StateFlow<Boolean> = _isNotesMode.asStateFlow()

    private val _inputMode = MutableStateFlow("CellFirst") // "CellFirst" or "NumberFirst"
    val inputMode: StateFlow<String> = _inputMode.asStateFlow()

    private val _selectedNumber = MutableStateFlow<Int?>(null) // NumberFirst selected number
    val selectedNumber: StateFlow<Int?> = _selectedNumber.asStateFlow()

    private val _appTheme = MutableStateFlow(SudokuTheme.CLASSIC)
    val appTheme: StateFlow<SudokuTheme> = _appTheme.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _appLanguage = MutableStateFlow(prefs.getString("app_language", "zh") ?: "zh")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(prefs.getBoolean("is_sound_enabled", true))
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    // Undo / Redo lists
    private val undoStack = mutableListOf<GameSnapshot>()
    private val redoStack = mutableListOf<GameSnapshot>()

    private var timerJob: Job? = null

    // --- LEADERBOARD & STATS STREAMS ---
    fun getTopScores(difficulty: String): StateFlow<List<ScoreRecord>> {
        return repository.getTopScores(difficulty).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // --- APP THEME & DARK MODE TOGGLES ---
    fun setTheme(theme: SudokuTheme) {
        _appTheme.value = theme
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setSoundEnabled(enabled: Boolean) {
        _isSoundEnabled.value = enabled
        prefs.edit().putBoolean("is_sound_enabled", enabled).apply()
        SoundEffectsManager.setSoundEnabled(enabled)
    }

    fun setLanguage(lang: String) {
        _appLanguage.value = lang
        prefs.edit().putString("app_language", lang).apply()
    }

    // --- GAME ENGINE ---

    // Generate/Start New Game
    fun resumeGame() {
        startNewGame(_difficulty.value, isDaily = false)
    }

    fun startDailyChallenge() {
        val today = getTodayDateString()
        startNewGame("Medium", isDaily = true, dateStr = today)
    }

    fun startNewGame(diff: String, isDaily: Boolean = false, dateStr: String = "") {
        viewModelScope.launch {
            stopTimer()
            _selectedCell.value = null
            _selectedNumber.value = null
            _elapsedTimeSeconds.value = 0L
            _isGameCompleted.value = false
            _hintsUsed.value = 0
            _isDailyChallenge.value = isDaily
            _difficulty.value = diff
            _currentDateString.value = dateStr
            undoStack.clear()
            redoStack.clear()

            val seed = if (isDaily && dateStr.isNotEmpty()) {
                dateStr.hashCode().toLong()
            } else {
                null
            }

            // Check if there is an active saved session
            val savedSessionId = if (isDaily) 2 else 1
            val savedSession = repository.getGameSession(savedSessionId)

            if (savedSession != null && !isDaily) {
                // Resume saved game
                _difficulty.value = savedSession.difficulty
                _elapsedTimeSeconds.value = savedSession.elapsedTimeSeconds
                _currentBoard.value = savedSession.currentBoard
                _initialBoard.value = savedSession.initialBoard
                _solutionBoard.value = savedSession.solutionBoard
                _notes.value = deserializeNotes(savedSession.notes)
                _isDailyChallenge.value = savedSession.isDailyChallenge
                _currentDateString.value = savedSession.dateString
            } else {
                // Generate brand new board
                val puzzle = SudokuGenerator.generatePuzzle(diff, seed)
                _currentBoard.value = puzzle.initialBoard
                _initialBoard.value = puzzle.initialBoard
                _solutionBoard.value = puzzle.solutionBoard
                _notes.value = List(81) { emptySet() }

                // Save game immediately
                saveGameSession()
            }

            startTimer()
        }
    }

    // Restart the current game board
    fun restartCurrentGame() {
        _currentBoard.value = _initialBoard.value
        _notes.value = List(81) { emptySet() }
        _selectedCell.value = null
        _elapsedTimeSeconds.value = 0L
        _isGameCompleted.value = false
        _hintsUsed.value = 0
        undoStack.clear()
        redoStack.clear()
        startTimer()
        saveGameSession()
    }

    // Check if there is a saved game
    suspend fun hasSavedRegularGame(): Boolean {
        return repository.getGameSession(1) != null
    }

    // Delete active game session (on completion or manually)
    private fun deleteActiveGameSession() {
        viewModelScope.launch {
            val id = if (_isDailyChallenge.value) 2 else 1
            repository.deleteGameSession(id)
        }
    }

    // Save Game state to Database
    private fun saveGameSession() {
        viewModelScope.launch {
            val id = if (_isDailyChallenge.value) 2 else 1
            val session = GameSession(
                id = id,
                difficulty = _difficulty.value,
                elapsedTimeSeconds = _elapsedTimeSeconds.value,
                currentBoard = _currentBoard.value,
                initialBoard = _initialBoard.value,
                solutionBoard = _solutionBoard.value,
                notes = serializeNotes(_notes.value),
                isDailyChallenge = _isDailyChallenge.value,
                dateString = _currentDateString.value
            )
            repository.insertGameSession(session)
        }
    }

    // --- TIMER CONTROLS ---
    fun startTimer() {
        if (_isTimerRunning.value || _isGameCompleted.value) return
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_isTimerRunning.value) {
                delay(1000)
                _elapsedTimeSeconds.value += 1
                // Auto-save elapsed time periodically
                if (_elapsedTimeSeconds.value % 5 == 0L) {
                    saveGameSession()
                }
            }
        }
    }

    fun stopTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    // --- GAME ACTIONS ---

    // Toggle auto-check errors preference
    fun toggleAutoCheckErrors() {
        _autoCheckErrors.value = !_autoCheckErrors.value
    }

    // Toggle pencil notes mode
    fun toggleNotesMode() {
        _isNotesMode.value = !_isNotesMode.value
        SoundEffectsManager.playPencil()
    }

    // Switch Input control mode ("CellFirst" or "NumberFirst")
    fun setInputMode(mode: String) {
        _inputMode.value = mode
        _selectedCell.value = null
        _selectedNumber.value = null
    }

    // Highlight chosen number in number-first mode
    fun selectNumber(num: Int) {
        if (_inputMode.value == "NumberFirst") {
            _selectedNumber.value = if (_selectedNumber.value == num) null else num
        } else {
            // CellFirst mode: fill selected cell with this number
            val cell = _selectedCell.value
            if (cell != null) {
                onNumberInput(cell, num)
            }
        }
    }

    // Select cell in cell-first mode
    fun selectCell(index: Int) {
        if (_isGameCompleted.value) return
        if (_inputMode.value == "CellFirst") {
            _selectedCell.value = if (_selectedCell.value == index) null else index
        } else {
            // NumberFirst mode: fill tapped cell with selected number
            val num = _selectedNumber.value
            if (num != null) {
                onNumberInput(index, num)
            } else {
                _selectedCell.value = if (_selectedCell.value == index) null else index
            }
        }
    }

    // Clear selected cell
    fun clearSelectedCell() {
        val cell = _selectedCell.value ?: return
        // Cannot clear pre-defined clues
        if (_initialBoard.value[cell] != '0') return

        pushToUndoStack()
        updateBoardCell(cell, '0')
        // Also clear notes for this cell
        val updatedNotes = _notes.value.toMutableList()
        updatedNotes[cell] = emptySet()
        _notes.value = updatedNotes

        SoundEffectsManager.playErase()

        saveGameSession()
        checkGameCompletion()
    }

    // Check if a number conflicts with placed digits in the same row, col, or 3x3 box
    fun isNumberConflictInRowColBox(cellIndex: Int, number: Int): Boolean {
        val charNum = number.digitToChar()
        val row = cellIndex / 9
        val col = cellIndex % 9
        val boxRowStart = (row / 3) * 3
        val boxColStart = (col / 3) * 3

        val board = _currentBoard.value
        for (i in 0 until 81) {
            if (i == cellIndex) continue
            val r = i / 9
            val c = i % 9
            val inSameRow = (r == row)
            val inSameCol = (c == col)
            val inSameBox = (r / 3 * 3 == boxRowStart && c / 3 * 3 == boxColStart)

            if ((inSameRow || inSameCol || inSameBox) && board[i] == charNum) {
                return true
            }
        }
        return false
    }

    // Helper: Remove candidate number from notes of cellIndex and all its peer cells (row, col, box)
    private fun removeCandidateFromPeers(cellIndex: Int, number: Int) {
        val updatedNotes = _notes.value.toMutableList()
        updatedNotes[cellIndex] = emptySet()

        val row = cellIndex / 9
        val col = cellIndex % 9
        val boxRowStart = (row / 3) * 3
        val boxColStart = (col / 3) * 3

        for (i in 0 until 81) {
            val r = i / 9
            val c = i % 9
            val inSameRow = (r == row)
            val inSameCol = (c == col)
            val inSameBox = (r / 3 * 3 == boxRowStart && c / 3 * 3 == boxColStart)

            if (i != cellIndex && (inSameRow || inSameCol || inSameBox)) {
                updatedNotes[i] = updatedNotes[i] - number
            }
        }
        _notes.value = updatedNotes
    }

    // Auto-fill all valid candidate notes for every empty cell on the board
    fun autoFillNotes() {
        if (_isGameCompleted.value) return
        pushToUndoStack()

        val updatedNotes = MutableList(81) { emptySet<Int>() }
        val board = _currentBoard.value

        for (i in 0 until 81) {
            if (board[i] == '0') {
                val validCandidates = mutableSetOf<Int>()
                for (num in 1..9) {
                    if (!isNumberConflictInRowColBox(i, num)) {
                        validCandidates.add(num)
                    }
                }
                updatedNotes[i] = validCandidates
            }
        }

        _notes.value = updatedNotes
        SoundEffectsManager.playPencil()
        saveGameSession()
    }

    // Clear all notes across the board
    fun clearAllNotes() {
        if (_isGameCompleted.value) return
        pushToUndoStack()
        _notes.value = List(81) { emptySet() }
        SoundEffectsManager.playErase()
        saveGameSession()
    }

    // Write number input to selected cell
    private fun onNumberInput(cellIndex: Int, number: Int) {
        // Cannot edit initial clues
        if (_initialBoard.value[cellIndex] != '0') return

        if (_isNotesMode.value) {
            // Notes/pencil marks are strictly for empty cells
            if (_currentBoard.value[cellIndex] != '0') return

            pushToUndoStack()

            val updatedNotes = _notes.value.toMutableList()
            val currentCellNotes = updatedNotes[cellIndex]

            if (currentCellNotes.contains(number)) {
                // Toggle OFF candidate
                updatedNotes[cellIndex] = currentCellNotes - number
                _notes.value = updatedNotes
                SoundEffectsManager.playPencil()
            } else {
                // Check if adding this candidate conflicts with placed digits
                if (isNumberConflictInRowColBox(cellIndex, number) && _autoCheckErrors.value) {
                    SoundEffectsManager.playError()
                } else {
                    updatedNotes[cellIndex] = currentCellNotes + number
                    _notes.value = updatedNotes
                    SoundEffectsManager.playPencil()
                }
            }
        } else {
            // Normal number writing
            pushToUndoStack()

            val currentVal = _currentBoard.value[cellIndex].digitToInt()
            val newValue = if (currentVal == number) '0' else number.toString()[0]
            updateBoardCell(cellIndex, newValue)
            
            if (newValue == '0') {
                val updatedNotes = _notes.value.toMutableList()
                updatedNotes[cellIndex] = emptySet()
                _notes.value = updatedNotes
                SoundEffectsManager.playErase()
            } else {
                // Clear notes for this cell and auto-erase this candidate from peer notes
                removeCandidateFromPeers(cellIndex, number)

                if (_autoCheckErrors.value && newValue != _solutionBoard.value[cellIndex]) {
                    SoundEffectsManager.playError()
                } else {
                    SoundEffectsManager.playTap()
                }
            }
        }

        saveGameSession()
        checkGameCompletion()
    }

    private fun updateBoardCell(index: Int, char: Char) {
        val boardSb = StringBuilder(_currentBoard.value)
        boardSb.setCharAt(index, char)
        _currentBoard.value = boardSb.toString()
    }

    // --- UNDO / REDO ---
    private fun pushToUndoStack() {
        undoStack.add(GameSnapshot(_currentBoard.value, _notes.value))
        redoStack.clear() // Clear redo stack on new action
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(GameSnapshot(_currentBoard.value, _notes.value))
            val last = undoStack.removeAt(undoStack.size - 1)
            _currentBoard.value = last.board
            _notes.value = last.notes
            SoundEffectsManager.playUndo()
            saveGameSession()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(GameSnapshot(_currentBoard.value, _notes.value))
            val next = redoStack.removeAt(redoStack.size - 1)
            _currentBoard.value = next.board
            _notes.value = next.notes
            SoundEffectsManager.playRedo()
            saveGameSession()
        }
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    // --- HINT SYSTEM ---
    fun useHint() {
        val cell = _selectedCell.value
        if (cell == null) {
            // Find first empty or incorrect cell to give a hint
            for (i in 0 until 81) {
                if (_currentBoard.value[i] == '0' || _currentBoard.value[i] != _solutionBoard.value[i]) {
                    provideHintAt(i)
                    return
                }
            }
        } else {
            provideHintAt(cell)
        }
    }

    private fun provideHintAt(cellIndex: Int) {
        if (_initialBoard.value[cellIndex] != '0') return // Cannot hint initial cells
        pushToUndoStack()
        val correctChar = _solutionBoard.value[cellIndex]
        updateBoardCell(cellIndex, correctChar)
        _selectedCell.value = cellIndex
        _hintsUsed.value += 1

        // Clear notes for this cell and auto-erase this candidate from peer notes
        removeCandidateFromPeers(cellIndex, correctChar.digitToInt())

        SoundEffectsManager.playHint()

        saveGameSession()
        checkGameCompletion()
    }

    // --- GAME WIN/LOSS CHECKS ---
    private fun checkGameCompletion() {
        if (SudokuGenerator.isValidSolution(_currentBoard.value, _solutionBoard.value)) {
            stopTimer()
            _isGameCompleted.value = true
            deleteActiveGameSession()

            SoundEffectsManager.playVictory()

            // Record stats & achievement
            viewModelScope.launch {
                if (_isDailyChallenge.value) {
                    val date = _currentDateString.value
                    val time = _elapsedTimeSeconds.value
                    val medal = when {
                        time < 300 -> "Gold"   // < 5 mins
                        time < 600 -> "Silver" // < 10 mins
                        time < 900 -> "Bronze" // < 15 mins
                        else -> "Bronze"       // Standard completion reward
                    }
                    repository.insertDailyChallenge(
                        DailyChallenge(
                            dateString = date,
                            isCompleted = true,
                            elapsedTimeSeconds = time,
                            medalEarned = medal
                        )
                    )
                } else {
                    repository.recordGameWin(_difficulty.value, _elapsedTimeSeconds.value)
                }
            }
        }
    }

    // --- ADAPTIVE DYNAMIC DIFFICULTY ---
    // Returns recommended difficulty based on win rates, streak, and completion speeds
    fun getDynamicDifficultyRecommendation(statsList: List<UserStats>): DynamicRecommendation {
        if (statsList.isEmpty()) {
            return DynamicRecommendation("Easy", "rec_start_easy")
        }

        val totalPlayed = statsList.sumOf { it.gamesPlayed }
        val totalWon = statsList.sumOf { it.gamesWon }

        if (totalPlayed == 0) {
            return DynamicRecommendation("Easy", "rec_first_easy")
        }

        val overallWinRate = (totalWon.toFloat() / totalPlayed.toFloat()) * 100f

        // Let's check stats by difficulty
        val easyStats = statsList.find { it.difficulty == "Easy" }
        val mediumStats = statsList.find { it.difficulty == "Medium" }
        val hardStats = statsList.find { it.difficulty == "Hard" }
        val expertStats = statsList.find { it.difficulty == "Expert" }

        return when {
            // If completed expert or has high win rate on Hard
            hardStats != null && hardStats.gamesPlayed > 0 && (hardStats.gamesWon.toFloat() / hardStats.gamesPlayed) >= 0.75f -> {
                DynamicRecommendation("Expert", "rec_hard_expert")
            }
            // If completed medium or has high win rate on Medium
            mediumStats != null && mediumStats.gamesPlayed > 0 && (mediumStats.gamesWon.toFloat() / mediumStats.gamesPlayed) >= 0.75f -> {
                DynamicRecommendation("Hard", "rec_medium_hard")
            }
            // If completed easy with high win rate
            easyStats != null && easyStats.gamesPlayed > 3 && (easyStats.gamesWon.toFloat() / easyStats.gamesPlayed) >= 0.8f -> {
                DynamicRecommendation("Medium", "rec_easy_medium")
            }
            else -> {
                // Return difficulty with lowest completion time or first uncompleted
                if (easyStats == null || easyStats.gamesWon == 0) {
                    DynamicRecommendation("Easy", "rec_master_easy")
                } else {
                    DynamicRecommendation("Medium", "rec_step_medium")
                }
            }
        }
    }

    // --- DAILY CHALLENGE HELPER ---
    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun isChallengeCompletedToday(challenges: List<DailyChallenge>): Boolean {
        val today = getTodayDateString()
        return challenges.any { it.dateString == today && it.isCompleted }
    }

    // --- NOTE SERIALIZATION & DESERIALIZATION ---
    private fun serializeNotes(notesList: List<Set<Int>>): String {
        return notesList.joinToString("|") { set -> set.joinToString(",") }
    }

    private fun deserializeNotes(notesStr: String): List<Set<Int>> {
        val parts = notesStr.split("|")
        return List(81) { i ->
            if (i < parts.size && parts[i].isNotEmpty()) {
                parts[i].split(",").map { it.toInt() }.toSet()
            } else {
                emptySet()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        SoundEffectsManager.release()
    }
}
