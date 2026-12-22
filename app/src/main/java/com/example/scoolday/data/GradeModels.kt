package com.example.scoolday.data

/**
 * Core content model for grade 1-10 (KG keeps its own hand-built games, unchanged).
 *
 * This is the "reusable engine, not hard-coded pages" layer the app is built around:
 * Grade -> Subject -> Topic -> Question/MatchingSet feeds a small set of generic game
 * screens (MultipleChoiceGameScreen, TrueFalseGameScreen, MatchingGameScreen,
 * MathChallengeScreen). Adding a new grade or subject later means adding enum entries
 * and content in QuestionBank.kt -- no screen code changes required.
 */
enum class Grade(val label: String) {
    KG("Kindergarten"),
    G1("Grade 1"),
    G2("Grade 2"),
    G3("Grade 3"),
    G4("Grade 4"),
    G5("Grade 5"),
    G6("Grade 6"),
    G7("Grade 7"),
    G8("Grade 8"),
    G9("Grade 9"),
    G10("Grade 10"),
    G11("Grade 11"),
    G12("Grade 12")
}

// Content (questions/matching sets/etc.) is only authored up through Grade 10 -- Grade 11
// and 12 reuse Grade 10's content and difficulty tuning rather than needing a full new set
// of authored questions. Anywhere that looks up grade-specific CONTENT (not XP/progress,
// which stay tracked per exact grade) should resolve through this first.
fun Grade.contentGrade(): Grade = if (this.ordinal > Grade.G10.ordinal) Grade.G10 else this

enum class Subject(val label: String, val emoji: String) {
    MATH("Mathematics", "🔢"),
    ENGLISH("English", "📖"),
    SCIENCE("Science", "🔬"),
    GK("General Knowledge", "🌍"),
    CHEMISTRY("Chemistry", "🧪"),
    GEOGRAPHY("Geography", "🗺️"),
    HISTORY("History", "🏛️"),
    LIFE_SKILLS("Life Skills", "🧭"),
    ART_MUSIC("Art & Music", "🎨"),
    PHYSICAL_EDUCATION("Physical Education", "🏃"),
    ENVIRONMENTAL_SCIENCE("Environmental Science", "🌱"),
    COMPUTER_SCIENCE("Computer Science", "💻")
}

enum class Difficulty { EASY, MEDIUM, HARD }

/** A single multiple-choice question. [options] always has exactly 4 entries. */
data class Question(
    val id: String,
    val grade: Grade,
    val subject: Subject,
    val topic: String,
    val difficulty: Difficulty,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = ""
)

data class TrueFalseQuestion(
    val id: String,
    val grade: Grade,
    val subject: Subject,
    val topic: String,
    val statement: String,
    val isTrue: Boolean,
    val explanation: String = ""
)

data class MatchPair(val left: String, val right: String)

data class MatchingSet(
    val id: String,
    val grade: Grade,
    val subject: Subject,
    val topic: String,
    val pairs: List<MatchPair>
)
