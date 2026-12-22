package com.example.scoolday.data

/**
 * Mirrors the backend's level curve exactly (backend/src/level.js) so the app can show
 * a progress bar without waiting on a round trip. The backend remains the source of
 * truth for the stored total.
 */
object Xp {
    private const val XP_PER_LEVEL = 100

    fun levelFor(totalXp: Int): Int = (totalXp.coerceAtLeast(0) / XP_PER_LEVEL) + 1

    fun xpIntoCurrentLevel(totalXp: Int): Int = totalXp.coerceAtLeast(0) % XP_PER_LEVEL

    fun xpNeededForLevel(): Int = XP_PER_LEVEL

    /** Simple, consistent XP award: 10 per correct answer. */
    fun xpForResult(correctAnswers: Int): Int = correctAnswers * 10
}
