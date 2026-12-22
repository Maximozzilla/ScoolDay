package com.example.scoolday.data

/** A single word for the "Word Scramble" English mini-game: tap scrambled letters in order to spell [word], matching the given [clue]. */
data class WordScrambleItem(val id: String, val grade: Grade, val word: String, val clue: String)

private fun wordScramblePoolImpl(): List<WordScrambleItem> = listOf(
    WordScrambleItem("scramble_g6_1", Grade.G6, "GARDEN", "A place where flowers and vegetables grow"),
    WordScrambleItem("scramble_g6_2", Grade.G6, "PENCIL", "You write with this"),
    WordScrambleItem("scramble_g6_3", Grade.G6, "PLANET", "Earth is one of these"),
    WordScrambleItem("scramble_g6_4", Grade.G6, "FRIEND", "Someone you like and trust"),
    WordScrambleItem("scramble_g6_5", Grade.G6, "WINTER", "The coldest season"),
    WordScrambleItem("scramble_g6_6", Grade.G6, "MARKET", "A place to buy fruits and vegetables"),
    WordScrambleItem("scramble_g7_1", Grade.G7, "JOURNEY", "A long trip from one place to another"),
    WordScrambleItem("scramble_g7_2", Grade.G7, "CAPTAIN", "The leader of a team or ship"),
    WordScrambleItem("scramble_g7_3", Grade.G7, "MYSTERY", "A puzzling problem to be solved"),
    WordScrambleItem("scramble_g7_4", Grade.G7, "COURAGE", "Bravery in the face of danger"),
    WordScrambleItem("scramble_g7_5", Grade.G7, "HARVEST", "Gathering ripe crops from a field"),
    WordScrambleItem("scramble_g7_6", Grade.G7, "LIBRARY", "A place full of books to borrow"),
    WordScrambleItem("scramble_g8_1", Grade.G8, "ADVENTURE", "An exciting and daring experience"),
    WordScrambleItem("scramble_g8_2", Grade.G8, "KNOWLEDGE", "Facts and information gained through learning"),
    WordScrambleItem("scramble_g8_3", Grade.G8, "GENEROUS", "Willing to give freely to others"),
    WordScrambleItem("scramble_g8_4", Grade.G8, "CURIOUS", "Eager to know or learn something"),
    WordScrambleItem("scramble_g8_5", Grade.G8, "HORIZON", "The line where earth meets the sky"),
    WordScrambleItem("scramble_g8_6", Grade.G8, "STRUGGLE", "A hard effort to achieve something"),
    WordScrambleItem("scramble_g9_1", Grade.G9, "PERSEVERE", "To keep trying despite difficulty"),
    WordScrambleItem("scramble_g9_2", Grade.G9, "METAPHOR", "A figure of speech comparing two unlike things"),
    WordScrambleItem("scramble_g9_3", Grade.G9, "AMBIGUOUS", "Open to more than one interpretation"),
    WordScrambleItem("scramble_g9_4", Grade.G9, "ELOQUENT", "Fluent and persuasive in speaking"),
    WordScrambleItem("scramble_g9_5", Grade.G9, "RESILIENT", "Able to recover quickly from difficulty"),
    WordScrambleItem("scramble_g9_6", Grade.G9, "SKEPTICAL", "Having doubts about a claim"),
    WordScrambleItem("scramble_g10_1", Grade.G10, "PARADOX", "A statement that seems to contradict itself"),
    WordScrambleItem("scramble_g10_2", Grade.G10, "INEVITABLE", "Certain to happen, unavoidable"),
    WordScrambleItem("scramble_g10_3", Grade.G10, "MELANCHOLY", "A deep, thoughtful sadness"),
    WordScrambleItem("scramble_g10_4", Grade.G10, "AUTONOMY", "The right to self-govern"),
    WordScrambleItem("scramble_g10_5", Grade.G10, "SCRUTINY", "Careful and close examination"),
    WordScrambleItem("scramble_g10_6", Grade.G10, "CREDIBLE", "Able to be believed, trustworthy")
)
val wordScramblePool: List<WordScrambleItem> = wordScramblePoolImpl()
