package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DailyChallenge
import com.example.data.model.GameSession
import com.example.data.model.ScoreRecord
import com.example.data.model.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface SudokuDao {
    // Game Session
    @Query("SELECT * FROM game_session WHERE id = :id")
    suspend fun getGameSession(id: Int): GameSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameSession(session: GameSession)

    @Query("DELETE FROM game_session WHERE id = :id")
    suspend fun deleteGameSession(id: Int)

    // User Stats
    @Query("SELECT * FROM user_stats")
    fun getAllStats(): Flow<List<UserStats>>

    @Query("SELECT * FROM user_stats WHERE difficulty = :difficulty")
    suspend fun getStatsByDifficulty(difficulty: String): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    // Daily Challenge
    @Query("SELECT * FROM daily_challenge WHERE dateString = :dateString")
    suspend fun getDailyChallenge(dateString: String): DailyChallenge?

    @Query("SELECT * FROM daily_challenge")
    fun getAllDailyChallenges(): Flow<List<DailyChallenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyChallenge(challenge: DailyChallenge)

    // Leaderboard/Score Records
    @Query("SELECT * FROM score_record WHERE difficulty = :difficulty ORDER BY elapsedTimeSeconds ASC LIMIT 10")
    fun getTopScores(difficulty: String): Flow<List<ScoreRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScoreRecord(record: ScoreRecord)
}
