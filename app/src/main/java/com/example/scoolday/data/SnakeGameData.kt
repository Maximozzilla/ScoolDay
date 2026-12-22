package com.example.scoolday.data

import kotlin.random.Random

/** What kind of item is currently on the board for the snake to catch (or avoid). */
enum class SnakeItemKind { NUMBER, LETTER, APPLE, DIAMOND, BOMB }

/** The single item currently sitting on the board: what it is, its label, and its cell. */
data class SnakeItem(val kind: SnakeItemKind, val label: String, val cell: Pair<Int, Int>)

/**
 * Picks one random empty cell (not in [exclude], which is normally the snake's current
 * body) and decides what kind of item goes there. Only one item is ever on the board at a
 * time -- catching it (or getting rid of a bomb) is what causes the next one to spawn, via
 * another call to this function -- so a young player always has exactly one clear target
 * to aim for instead of a whole board of choices.
 *
 * Roughly 1 in 12 spawns is a bomb (avoid it -- see SnakeGameScreen); the rest are split
 * evenly between a random digit, a random letter, an apple, and a diamond, so every catch
 * still feels a little different from the last one.
 */
fun randomSnakeItem(cols: Int, rows: Int, exclude: Set<Pair<Int, Int>>, rnd: Random): SnakeItem {
    val available = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val cell = r to c
            if (cell !in exclude) available.add(cell)
        }
    }
    val cell = if (available.isNotEmpty()) available.random(rnd) else (0 to 0)

    val roll = rnd.nextInt(12)
    return when {
        roll == 0 -> SnakeItem(SnakeItemKind.BOMB, "💣", cell)
        roll in 1..3 -> SnakeItem(SnakeItemKind.NUMBER, rnd.nextInt(0, 10).toString(), cell)
        roll in 4..6 -> SnakeItem(SnakeItemKind.LETTER, ('A' + rnd.nextInt(26)).toString(), cell)
        roll in 7..9 -> SnakeItem(SnakeItemKind.APPLE, "🍎", cell)
        else -> SnakeItem(SnakeItemKind.DIAMOND, "💎", cell)
    }
}
