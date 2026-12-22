package com.example.scoolday.data

import kotlin.random.Random

const val CLIMB_LEVELS = 10
const val CLIMB_QUESTIONS_PER_LEVEL = 5

/**
 * Generates 10 fresh levels for the times-table climb, 5 questions each, freshly randomized
 * every time the game is entered (like Math Maze's generateMathMazeProblems) rather than a
 * static content pool. Unlike the original version of this game -- where each level was
 * pinned to one specific times table (level 1 = table 2, level 2 = table 3, and so on) --
 * every question here draws its own random table and multiplier, both from 1 through 10, so
 * a level is a genuine mixed-practice round rather than a single repeated table. The screen
 * (TimesTableClimbScreen) climbs its ladder by *correct* answers within the level, not just
 * by questions seen, so getting all 5 right in a level is what carries the climber to the
 * very top of that level's ladder.
 */
fun generateTimesTableClimbLevels(seed: Int): List<List<TapChoiceItem>> {
    val rnd = Random(seed)
    return (0 until CLIMB_LEVELS).map { levelIndex ->
        (0 until CLIMB_QUESTIONS_PER_LEVEL).map { q ->
            val table = rnd.nextInt(1, 11)
            val other = rnd.nextInt(1, 11)
            val correct = table * other
            val distractors = mutableSetOf<Int>()
            while (distractors.size < 3) {
                val delta = listOf(-table, table, -other, other, 1, -1, 2, -2).random(rnd)
                val candidate = correct + delta
                if (candidate > 0 && candidate != correct) distractors.add(candidate)
            }
            val options = (listOf(correct) + distractors.toList()).shuffled(rnd)
            TapChoiceItem(
                id = "climb_${levelIndex}_${q}_${rnd.nextInt(100000)}",
                grade = Grade.G6,
                prompt = "$table × $other = ?",
                options = options.map { it.toString() },
                correctIndex = options.indexOf(correct),
                explanation = "$table × $other = $correct"
            )
        }
    }
}
