package com.example.scoolday.data

/**
 * Maps a game's nav route (as passed to GameResultScreen, or used directly by the arcade
 * screens that track their own scoring -- Car Race, Fishing Game, Metals, Number Ninja) to
 * a grade-agnostic "game type" identifier used by the graduation-certificate completion
 * check (see SessionManager.recordGameTypeCompleted and AchievementsScreen). Most routes
 * already are the game type (e.g. "wordsearch_game"); the four subject-driven generic
 * engines and Fishing Game carry a "_SUBJECT" (or "/SUBJECT") suffix that needs stripping
 * so every subject variant counts toward the same type.
 */
fun gameTypeForRoute(route: String): String {
    val subjectSuffixed = listOf("mcq_game", "truefalse_game", "matching_game", "memorymatch_game")
    for (prefix in subjectSuffixed) {
        if (route.startsWith("${prefix}_")) return prefix
    }
    if (route.startsWith("fishing_game")) return "fishing_game"
    // LabSortScreen picks one of two content pools by grade (living-vs-non-living for
    // Grade <= 7, physical-vs-chemical-change otherwise -- see MetalsGameScreen.kt's
    // LabSortScreen) and uses a different gameKey per pool for its own anti-repeat
    // history, but both are the same "game type" for the graduation checklist: a High
    // School student (Grade 9-12) can only ever trigger the "change" pool, so requiring
    // both variants would make that certificate impossible to unlock.
    if (route == "labsort_living_game" || route == "labsort_change_game") return "labsort_game"
    return route
}

/** Kindergarten's own hand-built game grid (see MainMenuScreen's kgGames). */
val KG_GAME_TYPES: Set<String> = setOf("combined_ssc", "word_safari")

/**
 * Every game type reachable at Grade 1-5 (Junior School) -- the "all-grade skill games"
 * (Flag Match, Simon Says, Odd One Out, Emoji Quiz, Rhyme Time, etc. -- see SubjectScreen's
 * hasFlagMatch/hasSimonSays/... flags) plus the four subject-driven generic engines and
 * Math Challenge. Unlike the Middle/High School list below, this does NOT include the
 * real-time arcade games (Fishing Game, Metals, Lab Sort, Number Ninja, and friends) --
 * those are gated to Grade 6+ only (see SubjectScreen's ARCADE_GRADES), so a Junior School
 * student can never reach them and requiring them here would make the certificate
 * impossible to unlock.
 */
// Several "all-grade skill games" are deliberately absent below because they're now
// grade-gated in SubjectScreen (hasAnimalSounds) to keep them age-appropriate, which
// means they're no longer reachable by every grade in this band:
//  - animalsounds_game: KG/Grade 1 only -- a Junior student starting at Grade 2-5
//    could never reach it.
// shadowmatch_game, simonsays_game, factoropinion_game, and sequencing_game are also
// absent -- all four were removed from every grade per an explicit request (see
// SubjectScreen's hasShadowMatch/hasSimonSays/hasFactOrOpinion/hasSequencing), so no
// student can reach them anywhere.
// Requiring any of these here would make the Junior School certificate impossible to
// unlock for some students, the same trap the arcade-games exclusion above avoids.
val JUNIOR_GAME_TYPES: Set<String> = setOf(
    "mcq_game", "truefalse_game", "matching_game", "memorymatch_game", "math_challenge",
    "flagmatch_game",
    "oddoneout_game", "spellingbee_game",
    "crosswordclues_game", "wordsearch_game",
    "timestableclimb_game", "rocketlaunch_game_MATH"
)

/**
 * Every game type reachable from Grade 6 through Grade 12 -- there's no code-level split
 * between "middle school" and "high school" game availability (see MainMenuScreen /
 * SubjectScreen, both of which only gate content by subject, not by a middle/high split),
 * so this same checklist backs both the Middle School and High School graduation
 * certificates, just checked against a different band of grades.
 */
// flagmatch_game is deliberately absent -- it's now grade-gated in SubjectScreen to
// Grade 5 and below, so no Grade 6-12 student can ever reach it. memorymatch_game,
// fishing_game, labsort_game, and diagramlabel_game are also absent -- all four were
// removed from Grade 6-12 per an explicit request (see SubjectScreen's hasMemoryMatch/
// hasArcadeGames/hasScienceGames), so no Grade 6-12 student can reach them either.
// shadowmatch_game, simonsays_game, factoropinion_game, and sequencing_game are absent
// too -- all four were removed from every grade per an explicit request (see
// SubjectScreen's hasShadowMatch/hasSimonSays/hasFactOrOpinion/hasSequencing), so no
// student can reach them anywhere.
val MIDDLE_HIGH_GAME_TYPES: Set<String> = setOf(
    "mcq_game", "truefalse_game", "matching_game", "math_challenge",
    "metals_game", "conductors_game", "balanceit_game",
    "elementhunt_game", "landmarkmatch_game", "mathmaze_game",
    "sentencedoctor_game", "whoami_game", "climatematch_game",
    "wordscramble_game", "timelineorder_game", "triviablitz_game",
    "oddoneout_game", "spellingbee_game", "crosswordclues_game",
    "timestableclimb_game",
    "wordsearch_game", "carrace_game"
)

private val JUNIOR_SCHOOL_GRADES = setOf(Grade.G1, Grade.G2, Grade.G3, Grade.G4, Grade.G5)
private val MIDDLE_SCHOOL_GRADES = setOf(Grade.G6, Grade.G7, Grade.G8)
private val HIGH_SCHOOL_GRADES = setOf(Grade.G9, Grade.G10, Grade.G11, Grade.G12)

/**
 * Minimum quiz accuracy (see Session.correctAnswersByGrade/totalAnswersByGrade) a student
 * must be averaging within a grade band before any certificate in that band unlocks -- the
 * "good passing score" requirement, on top of XP and having played every game type. A
 * student who hasn't answered any quiz-style questions yet in the band has 0% accuracy, so
 * this also naturally requires at least some quiz-style play, not just arcade-game XP.
 */
const val GRADUATION_MIN_ACCURACY = 0.70f

/**
 * The four graduation certificates offered on the Achievements screen. Each ties a label, a
 * band of grades, the checklist of game types that must all be played at least once
 * somewhere within that band, and an XP goal for that band. [xpStrictlyGreater] controls
 * whether the XP goal is a "reach at least" bar (the default) or a "go past" bar -- Middle
 * School's requirement was specified as strictly "more than 7500 XP" rather than "7500 or
 * more".
 */
enum class GraduationTier(
    val label: String,
    val grades: Set<Grade>,
    val gameTypes: Set<String>,
    val xpGoal: Int,
    val xpStrictlyGreater: Boolean = false
) {
    KINDERGARTEN("Kindergarten", setOf(Grade.KG), KG_GAME_TYPES, xpGoal = 2500),
    JUNIOR_SCHOOL("Junior School", JUNIOR_SCHOOL_GRADES, JUNIOR_GAME_TYPES, xpGoal = 5000),
    MIDDLE_SCHOOL("Middle School", MIDDLE_SCHOOL_GRADES, MIDDLE_HIGH_GAME_TYPES, xpGoal = 7500, xpStrictlyGreater = true),
    HIGH_SCHOOL("High School", HIGH_SCHOOL_GRADES, MIDDLE_HIGH_GAME_TYPES, xpGoal = 10000)
}

/** How much of [tier]'s game-type checklist, XP goal, and accuracy bar a student has cleared. */
data class GraduationProgress(
    val tier: GraduationTier,
    val xpEarned: Int,
    val xpGoal: Int,
    val xpStrictlyGreater: Boolean,
    val typesCompleted: Int,
    val typesTotal: Int,
    val correctAnswers: Int,
    val totalAnswers: Int
) {
    val xpMet: Boolean get() = if (xpStrictlyGreater) xpEarned > xpGoal else xpEarned >= xpGoal
    val accuracy: Float get() = if (totalAnswers > 0) correctAnswers.toFloat() / totalAnswers.toFloat() else 0f
    val accuracyMet: Boolean get() = accuracy >= GRADUATION_MIN_ACCURACY
    val unlocked: Boolean get() = xpMet && typesCompleted >= typesTotal && accuracyMet
}

/**
 * Computes [tier]'s current progress from [session]: XP, quiz accuracy, and completed game
 * types are all summed/unioned across every grade in the tier's band (e.g. Grade 6 + 7 + 8
 * for Middle School) -- so switching grades within a band (say playing Chemistry-only games
 * under Grade 8 after starting the band at Grade 6) still counts toward the same
 * certificate.
 */
fun graduationProgress(session: Session, tier: GraduationTier): GraduationProgress {
    val xp = tier.grades.sumOf { session.gradeXp[it] ?: 0 }
    val completedTypes = tier.grades.flatMap { session.completedGameTypes[it] ?: emptySet() }.toSet()
    val correct = tier.grades.sumOf { session.correctAnswersByGrade[it] ?: 0 }
    val total = tier.grades.sumOf { session.totalAnswersByGrade[it] ?: 0 }
    return GraduationProgress(
        tier = tier,
        xpEarned = xp,
        xpGoal = tier.xpGoal,
        xpStrictlyGreater = tier.xpStrictlyGreater,
        typesCompleted = tier.gameTypes.count { it in completedTypes },
        typesTotal = tier.gameTypes.size,
        correctAnswers = correct,
        totalAnswers = total
    )
}
