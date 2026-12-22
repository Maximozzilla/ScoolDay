package com.example.scoolday.ui.screens.wordsafari

enum class SafariGameType {
    BUILD_WORD,
    HEAR_CHOOSE,
    MATCH_PICTURE
}

data class SafariWord(
    val word: String,
    val emoji: String,
    val phonetic: String
)

data class SafariLevel(
    val id: Int,
    val name: String,
    val words: List<SafariWord>,
    val color: Long
)

val safariLevels = listOf(
    SafariLevel(
        1, "Jungle Path",
        listOf(
            SafariWord("CAT", "🐱", "C-A-T"),
            SafariWord("DOG", "🐶", "D-O-G"),
            SafariWord("SUN", "☀️", "S-U-N"),
            SafariWord("HAT", "🎩", "H-A-T")
        ),
        0xFFC8E6C9
    ),
    SafariLevel(
        2, "Monkey Forest",
        listOf(
            SafariWord("MAP", "🗺️", "M-A-P"),
            SafariWord("CUP", "🥤", "C-U-P"),
            SafariWord("BUS", "🚌", "B-U-S"),
            SafariWord("PIG", "🐷", "P-I-G")
        ),
        0xFFFFF9C4
    ),
    SafariLevel(
        3, "River Crossing",
        listOf(
            SafariWord("FISH", "🐟", "F-I-S-H"),
            SafariWord("SHIP", "🚢", "S-H-I-P"),
            SafariWord("FROG", "🐸", "F-R-O-G"),
            SafariWord("TREE", "🌳", "T-R-E-E")
        ),
        0xFFBBDEFB
    ),
    SafariLevel(
        4, "Deep Jungle",
        listOf(
            SafariWord("JUMP", "🦘", "J-U-M-P"),
            SafariWord("MILK", "🥛", "M-I-L-K"),
            SafariWord("BOOK", "📚", "B-O-O-K"),
            SafariWord("MOON", "🌙", "M-O-O-N")
        ),
        0xFFE1BEE7
    ),
    SafariLevel(
        5, "Explorer Hero",
        listOf(
            SafariWord("APPLE", "🍎", "A-P-P-L-E"),
            SafariWord("BIRD", "🐦", "B-I-R-D"),
            SafariWord("FLOWER", "🌸", "F-L-O-W-E-R"),
            SafariWord("SNAKE", "🐍", "S-N-A-K-E")
        ),
        0xFFFFCCBC
    )
)
