package com.example.data.repository

import com.example.data.database.SudokuDao
import com.example.data.model.DailyChallenge
import com.example.data.model.GameSession
import com.example.data.model.ScoreRecord
import com.example.data.model.UserStats
import kotlinx.coroutines.flow.Flow

class SudokuRepository(private val sudokuDao: SudokuDao) {

    val allStats: Flow<List<UserStats>> = sudokuDao.getAllStats()
    val allDailyChallenges: Flow<List<DailyChallenge>> = sudokuDao.getAllDailyChallenges()

    fun getTopScores(difficulty: String): Flow<List<ScoreRecord>> = sudokuDao.getTopScores(difficulty)

    suspend fun getGameSession(id: Int): GameSession? = sudokuDao.getGameSession(id)

    suspend fun insertGameSession(session: GameSession) = sudokuDao.insertGameSession(session)

    suspend fun deleteGameSession(id: Int) = sudokuDao.deleteGameSession(id)

    suspend fun getStatsByDifficulty(difficulty: String): UserStats? = sudokuDao.getStatsByDifficulty(difficulty)

    suspend fun insertUserStats(stats: UserStats) = sudokuDao.insertUserStats(stats)

    suspend fun getDailyChallenge(dateString: String): DailyChallenge? = sudokuDao.getDailyChallenge(dateString)

    suspend fun insertDailyChallenge(challenge: DailyChallenge) = sudokuDao.insertDailyChallenge(challenge)

    suspend fun insertScoreRecord(record: ScoreRecord) = sudokuDao.insertScoreRecord(record)

    suspend fun recordGameWin(difficulty: String, elapsedTimeSeconds: Long) {
        // Update user stats
        val existingStats = getStatsByDifficulty(difficulty) ?: UserStats(difficulty = difficulty)
        val newPlayed = existingStats.gamesPlayed + 1
        val newWon = existingStats.gamesWon + 1
        val newBestTime = if (elapsedTimeSeconds < existingStats.bestTimeSeconds) elapsedTimeSeconds else existingStats.bestTimeSeconds
        val newTotalTime = existingStats.totalTimeSeconds + elapsedTimeSeconds
        val newStreak = existingStats.currentStreak + 1
        val newMaxStreak = if (newStreak > existingStats.maxStreak) newStreak else existingStats.maxStreak

        insertUserStats(
            existingStats.copy(
                gamesPlayed = newPlayed,
                gamesWon = newWon,
                bestTimeSeconds = newBestTime,
                totalTimeSeconds = newTotalTime,
                currentStreak = newStreak,
                maxStreak = newMaxStreak
            )
        )

        // Insert score record for local leaderboard
        insertScoreRecord(
            ScoreRecord(
                difficulty = difficulty,
                elapsedTimeSeconds = elapsedTimeSeconds,
                playerName = "You"
            )
        )
    }

    suspend fun recordGameLoss(difficulty: String) {
        // Break current streak, but count played game
        val existingStats = getStatsByDifficulty(difficulty) ?: UserStats(difficulty = difficulty)
        insertUserStats(
            existingStats.copy(
                gamesPlayed = existingStats.gamesPlayed + 1,
                currentStreak = 0
            )
        )
    }
}
