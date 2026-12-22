package com.example.scoolday.data

/**
 * Picks the next round of items from a content pool, preferring items that were NOT
 * shown in the immediately previous round (tracked via SessionManager.lastShown/saveShown).
 * This is what makes replaying a game feel fresh instead of showing the exact same
 * shuffled set every time -- once the pool is large enough (see QuestionBank), a replay
 * mostly surfaces different questions until the pool cycles back around.
 *
 * If the pool is too small to fill a round without repeats, we fill the rest from the
 * previously-shown items rather than crash or show fewer items than requested.
 */
fun <T> pickRound(pool: List<T>, idOf: (T) -> String, lastShown: Set<String>, roundSize: Int): List<T> {
    if (pool.isEmpty()) return emptyList()
    if (pool.size <= roundSize) return pool.shuffled()

    val fresh = pool.filter { idOf(it) !in lastShown }.shuffled()
    val chosen = if (fresh.size >= roundSize) {
        fresh.take(roundSize)
    } else {
        val stale = pool.filter { idOf(it) in lastShown }.shuffled()
        (fresh + stale).take(roundSize)
    }
    return chosen.shuffled()
}

/**
 * Picks one matching set from [pool] (there are usually 2+ per grade/subject), preferring
 * one that wasn't used last time so back-to-back replays of the matching game don't show
 * the exact same pairs.
 */
fun pickMatchingSet(pool: List<MatchingSet>, lastShown: Set<String>): MatchingSet? {
    if (pool.isEmpty()) return null
    val fresh = pool.filter { it.id !in lastShown }
    return (fresh.ifEmpty { pool }).random()
}

/**
 * Builds a shuffled "deck" to draw from one at a time (via removeFirstOrNull) for
 * real-time games that ask many questions back-to-back in a single round (Fishing Game,
 * Meteor Defense) rather than a single fixed-size round. Items not shown last replay come
 * first (shuffled among themselves), followed by the ones that were shown last time
 * (also shuffled) -- so a round never repeats a question until the whole pool has been
 * drawn once, and replaying right after a round still leads with fresh content.
 */
fun <T> buildDeck(pool: List<T>, idOf: (T) -> String, lastShown: Set<String>): List<T> {
    if (pool.isEmpty()) return emptyList()
    val fresh = pool.filter { idOf(it) !in lastShown }.shuffled()
    val stale = pool.filter { idOf(it) in lastShown }.shuffled()
    return fresh + stale
}
