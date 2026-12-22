package com.example.skool.data

import kotlinx.serialization.Serializable

/**
 * Wire types shared with the minimal progress backend (see backend/README.md).
 * The backend never sees questions/game content, only the results below.
 */

@Serializable
data class AuthRequest(val name: String, val pin: String)

@Serializable
data class AuthResponse(
    val token: String,
    val studentId: Long,
    val name: String,
    val totalXp: Int,
    val level: Int
)

@Serializable
data class StudentSummary(
    val studentId: Long,
    val name: String,
    val totalXp: Int,
    val level: Int
)

@Serializable
data class GameResultRequest(
    val gameRoute: String,
    val score: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val xpEarned: Int
)

@Serializable
data class GameResultHistoryItem(
    val id: Long,
    val gameRoute: String,
    val score: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val xpEarned: Int,
    val playedAt: String
)

@Serializable
data class ApiError(val error: String)
