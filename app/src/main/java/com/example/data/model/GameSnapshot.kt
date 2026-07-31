package com.example.data.model

data class GameSnapshot(
    val board: String,
    val notes: List<Set<Int>>
)

data class DynamicRecommendation(
    val difficulty: String,
    val rationale: String
)
