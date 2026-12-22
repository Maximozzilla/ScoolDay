package com.example.scoolday.data

import kotlin.random.Random

/**
 * A single Word Search puzzle: a topic (shown as the puzzle title) plus the list of words
 * hidden in the grid. [grade] is an unused placeholder (see rhymeTimePool and friends) --
 * like Flag Match, finding hidden words doesn't need grade-scaled difficulty, so every
 * grade shares the same pool of puzzles.
 */
data class WordSearchPuzzle(val id: String, val grade: Grade, val topic: String, val words: List<String>)

/** One word placed in the grid: its cells, in order from the word's first letter to its last. */
data class WordPlacement(val word: String, val cells: List<Pair<Int, Int>>)

/** A generated puzzle grid: every cell's letter, plus where each word actually landed. */
data class WordSearchGrid(val letters: List<List<Char>>, val placements: List<WordPlacement>)

/**
 * Places each word horizontally (left-to-right) or vertically (top-to-bottom) only -- no
 * diagonals or reversed placement -- so the on-screen "tap the first and last letter"
 * selection logic (WordSearchScreen.kt) only ever has to reason about a straight row or
 * column of cells. Words that share letters are allowed to cross (e.g. two words sharing
 * a common letter at the intersection), same as a real word search. Remaining empty cells
 * are filled with random letters so the hidden words aren't obvious.
 */
fun generateWordSearchGrid(words: List<String>, size: Int, seed: Int): WordSearchGrid {
    val rnd = Random(seed)
    val grid = Array(size) { CharArray(size) { ' ' } }
    val placements = mutableListOf<WordPlacement>()

    for (rawWord in words) {
        val word = rawWord.uppercase()
        if (word.length > size) continue
        var placed = false
        var attempts = 0
        while (!placed && attempts < 300) {
            attempts++
            val horizontal = rnd.nextBoolean()
            val row: Int
            val col: Int
            if (horizontal) {
                row = rnd.nextInt(size)
                col = rnd.nextInt(size - word.length + 1)
            } else {
                row = rnd.nextInt(size - word.length + 1)
                col = rnd.nextInt(size)
            }
            var fits = true
            val cells = mutableListOf<Pair<Int, Int>>()
            for (i in word.indices) {
                val r = if (horizontal) row else row + i
                val c = if (horizontal) col + i else col
                val existing = grid[r][c]
                if (existing != ' ' && existing != word[i]) {
                    fits = false
                    break
                }
                cells.add(r to c)
            }
            if (fits) {
                for (i in word.indices) {
                    val (r, c) = cells[i]
                    grid[r][c] = word[i]
                }
                placements.add(WordPlacement(word, cells))
                placed = true
            }
        }
    }

    for (r in 0 until size) {
        for (c in 0 until size) {
            if (grid[r][c] == ' ') {
                grid[r][c] = 'A' + rnd.nextInt(26)
            }
        }
    }

    return WordSearchGrid(grid.map { row -> row.toList() }, placements)
}

private fun wordSearchPoolImpl(): List<WordSearchPuzzle> = listOf(
    WordSearchPuzzle(id = "ws_animals", grade = Grade.G6, topic = "Animals", words = listOf("LION", "TIGER", "ZEBRA", "MONKEY", "EAGLE", "SNAKE")),
    WordSearchPuzzle(id = "ws_colors", grade = Grade.G6, topic = "Colors", words = listOf("RED", "BLUE", "GREEN", "PURPLE", "YELLOW", "BLACK")),
    WordSearchPuzzle(id = "ws_fruits", grade = Grade.G6, topic = "Fruits", words = listOf("APPLE", "MANGO", "GRAPE", "LEMON", "PEACH", "MELON")),
    WordSearchPuzzle(id = "ws_space", grade = Grade.G6, topic = "Space", words = listOf("MOON", "STAR", "COMET", "EARTH", "ORBIT", "VENUS")),
    WordSearchPuzzle(id = "ws_school", grade = Grade.G6, topic = "School Supplies", words = listOf("BOOK", "PEN", "RULER", "ERASER", "CHALK", "DESK")),
    WordSearchPuzzle(id = "ws_sports", grade = Grade.G6, topic = "Sports", words = listOf("SOCCER", "TENNIS", "CHESS", "RUGBY", "GOLF", "BOXING")),
    WordSearchPuzzle(id = "ws_weather", grade = Grade.G6, topic = "Weather", words = listOf("RAIN", "SNOW", "CLOUD", "STORM", "WIND", "SUNNY")),
    WordSearchPuzzle(id = "ws_ocean", grade = Grade.G6, topic = "Ocean Life", words = listOf("SHARK", "WHALE", "CORAL", "OCTOPUS", "CRAB", "SQUID")),
)
val wordSearchPool: List<WordSearchPuzzle> = wordSearchPoolImpl()
