package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_session")
data class GameSession(
    @PrimaryKey val id: Int = 1, // 1 for regular game, 2 for daily challenge
    val difficulty: String,
    val elapsedTimeSeconds: Long,
    val currentBoard: String, // 81 characters, '0'-'9'
    val initialBoard: String, // 81 characters, '0'-'9'
    val solutionBoard: String, // 81 characters, '1'-'9'
    val notes: String, // Notes for 81 cells, e.g., "1,2,3|4,5|||..." (separated by |)
    val isDailyChallenge: Boolean = false,
    val dateString: String = ""
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val difficulty: String, // "Easy", "Medium", "Hard", "Expert"
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val bestTimeSeconds: Long = Long.MAX_VALUE,
    val totalTimeSeconds: Long = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0
)

@Entity(tableName = "daily_challenge")
data class DailyChallenge(
    @PrimaryKey val dateString: String, // "YYYY-MM-DD"
    val isCompleted: Boolean = false,
    val elapsedTimeSeconds: Long = 0,
    val medalEarned: String = "" // "None", "Bronze", "Silver", "Gold"
)

@Entity(tableName = "score_record")
data class ScoreRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val difficulty: String,
    val elapsedTimeSeconds: Long,
    val playerName: String,
    val timestamp: Long = System.currentTimeMillis()
)
