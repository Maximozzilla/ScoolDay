package com.example.scoolday.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "scoolday_session")

private const val DEFAULT_NAME = "Explorer"
private const val DEFAULT_VOICE_ID = "voice1"

/**
 * A student's local progress on this device. [grade] is null until they've picked one on
 * the grade-selection screen (see MainActivity's "grade_gate"). [profilePhotoPath] is the
 * absolute path to a copy of a picture the student chose from their device gallery (see
 * TopBar.kt), stored in the app's own internal files dir so it survives even if the
 * original gallery image is later moved or deleted; null until they've set one.
 */
data class Session(
    val name: String,
    val totalXp: Int,
    val grade: Grade?,
    val soundEnabled: Boolean = true,
    /**
     * Whether the student has switched the app into dark mode from Settings. Defaults to
     * false (light mode) rather than following the system theme -- the app's palette and
     * illustrations are designed and tested for the light look first, so a fresh install
     * always opens light regardless of the device's system-wide dark mode setting.
     */
    val darkModeEnabled: Boolean = false,
    val voiceId: String = DEFAULT_VOICE_ID,
    val profilePhotoPath: String? = null,
    /**
     * XP earned while each grade was the active one (see SessionManager.addXp), keyed by
     * grade. Lets the dashboard show a "points by grade" breakdown for a student who has
     * played under more than one grade -- most entries will be 0 for a student who has
     * only ever used one grade.
     */
    val gradeXp: Map<Grade, Int> = emptyMap(),
    /**
     * XP earned per subject across all grades (see SessionManager.addXp), keyed by
     * Subject. Powers the Subject Mastery trophies on the Achievements screen -- most
     * entries will be 0 for subjects the student hasn't tried yet.
     */
    val subjectXp: Map<Subject, Int> = emptyMap(),
    /**
     * How many rounds (multiple choice / true-false / matching / memory match, etc) the
     * student has finished with a perfect score. Powers the Perfect Rounds trophies.
     */
    val perfectRounds: Int = 0,
    /** Total number of games completed (see GameResultScreen). Powers the Games Played trophies. */
    val gamesPlayed: Int = 0,
    /**
     * Grade-agnostic game-type identifiers (see data/Graduation.kt's gameTypeForRoute) the
     * student has finished at least once while each grade was active, keyed by grade.
     * Powers the graduation-certificate completion checklist on the Achievements screen.
     */
    val completedGameTypes: Map<Grade, Set<String>> = emptyMap(),
    /**
     * Running "correct answers out of questions answered" totals per grade, from
     * quiz-style rounds only (multiple choice / true-false / matching / memory match /
     * math challenge -- see GameResultScreen). Arcade-style games with their own live
     * scoring (Fishing Game, Car Race, Number Ninja, Metals/Conductors/LabSort) don't
     * report here, same as they don't feed Perfect Rounds today. Powers the "good passing
     * score" requirement on graduation certificates (see data/Graduation.kt).
     */
    val correctAnswersByGrade: Map<Grade, Int> = emptyMap(),
    val totalAnswersByGrade: Map<Grade, Int> = emptyMap()
)

/**
 * Persists the student's progress (XP) and chosen grade directly on-device. There is no
 * login/account system: the app opens straight into the dashboard for a single local
 * profile per device. (A previous version required a name+PIN login against a backend
 * server -- removed because it added a login step this single-device MVP doesn't need,
 * and it didn't work well on a physical phone anyway.)
 */
class SessionManager(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val GRADE = stringPreferencesKey("grade")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val VOICE_ID = stringPreferencesKey("voice_id")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val PERFECT_ROUNDS = intPreferencesKey("perfect_rounds")
        val GAMES_PLAYED = intPreferencesKey("games_played")
    }

    /** Per-grade XP bucket, e.g. "grade_xp_G6" -- one key per Grade enum value. */
    private fun gradeXpKey(grade: Grade) = intPreferencesKey("grade_xp_${grade.name}")

    /** Per-subject XP bucket, e.g. "subject_xp_MATH" -- one key per Subject enum value. */
    private fun subjectXpKey(subject: Subject) = intPreferencesKey("subject_xp_${subject.name}")

    /** Per-grade set of completed game-type identifiers, e.g. "completed_types_G6". */
    private fun completedTypesKey(grade: Grade) = stringSetPreferencesKey("completed_types_${grade.name}")

    /** Per-grade running quiz-accuracy counters, e.g. "correct_answers_G6" / "total_answers_G6". */
    private fun correctAnswersKey(grade: Grade) = intPreferencesKey("correct_answers_${grade.name}")
    private fun totalAnswersKey(grade: Grade) = intPreferencesKey("total_answers_${grade.name}")

    val sessionFlow: Flow<Session> = context.dataStore.data.map { prefs ->
        Session(
            name = prefs[Keys.NAME] ?: DEFAULT_NAME,
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            grade = prefs[Keys.GRADE]?.let { stored -> Grade.entries.firstOrNull { it.name == stored } },
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            darkModeEnabled = prefs[Keys.DARK_MODE_ENABLED] ?: false,
            voiceId = prefs[Keys.VOICE_ID] ?: DEFAULT_VOICE_ID,
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH],
            gradeXp = Grade.entries.associateWith { g -> prefs[gradeXpKey(g)] ?: 0 },
            subjectXp = Subject.entries.associateWith { subj -> prefs[subjectXpKey(subj)] ?: 0 },
            perfectRounds = prefs[Keys.PERFECT_ROUNDS] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            completedGameTypes = Grade.entries.associateWith { g -> prefs[completedTypesKey(g)] ?: emptySet() },
            correctAnswersByGrade = Grade.entries.associateWith { g -> prefs[correctAnswersKey(g)] ?: 0 },
            totalAnswersByGrade = Grade.entries.associateWith { g -> prefs[totalAnswersKey(g)] ?: 0 }
        )
    }

    suspend fun currentSession(): Session = sessionFlow.first()

    suspend fun setName(name: String) {
        context.dataStore.edit { prefs -> prefs[Keys.NAME] = name }
    }

    suspend fun setGrade(grade: Grade) {
        context.dataStore.edit { prefs -> prefs[Keys.GRADE] = grade.name }
    }

    /** Turns spoken questions/appreciations on or off. Read by every game screen. */
    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_ENABLED] = enabled }
    }

    /** Switches the app between light and dark mode. Read once at app start (see MainActivity). */
    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE_ENABLED] = enabled }
    }

    /** Which of the 4 voice-over options (see sCoolDayApplication.availableVoiceOptions) to speak with. */
    suspend fun setVoiceId(voiceId: String) {
        context.dataStore.edit { prefs -> prefs[Keys.VOICE_ID] = voiceId }
    }

    /** Sets (or clears, with null) the local file path of the student's profile picture. */
    suspend fun setProfilePhotoPath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path == null) prefs.remove(Keys.PROFILE_PHOTO_PATH) else prefs[Keys.PROFILE_PHOTO_PATH] = path
        }
    }

    /**
     * Adds [amount] XP to the running total and returns the new total. Also credits
     * whichever grade is currently active (see Session.gradeXp) so the dashboard can show
     * a per-grade breakdown for students who've played under more than one grade.
     */
    suspend fun addXp(amount: Int, subject: Subject? = null): Int {
        var newTotal = 0
        context.dataStore.edit { prefs ->
            newTotal = (prefs[Keys.TOTAL_XP] ?: 0) + amount
            prefs[Keys.TOTAL_XP] = newTotal
            val activeGrade = prefs[Keys.GRADE]?.let { stored -> Grade.entries.firstOrNull { it.name == stored } }
            if (activeGrade != null) {
                val key = gradeXpKey(activeGrade)
                prefs[key] = (prefs[key] ?: 0) + amount
            }
            if (subject != null) {
                val subjKey = subjectXpKey(subject)
                prefs[subjKey] = (prefs[subjKey] ?: 0) + amount
            }
        }
        return newTotal
    }

    /**
     * Records that a round was finished with a perfect score (every question correct).
     * Returns the new lifetime perfect-round count, used by the Perfect Rounds trophies.
     */
    suspend fun incrementPerfectRounds(): Int {
        var newCount = 0
        context.dataStore.edit { prefs ->
            newCount = (prefs[Keys.PERFECT_ROUNDS] ?: 0) + 1
            prefs[Keys.PERFECT_ROUNDS] = newCount
        }
        return newCount
    }

    /**
     * Records that one more game was completed end-to-end (see GameResultScreen). Returns
     * the new lifetime count, used by the Games Played trophies. Arcade-style games that
     * manage their own live scoring instead of routing through GameResultScreen (Fishing
     * Game, Car Race, Number Ninja, Metals/Conductors) don't call this -- same as they
     * don't credit Subject Mastery or Perfect Rounds today.
     */
    suspend fun incrementGamesPlayed(): Int {
        var newCount = 0
        context.dataStore.edit { prefs ->
            newCount = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            prefs[Keys.GAMES_PLAYED] = newCount
        }
        return newCount
    }

    /**
     * Records that one round of [gameType] (a grade-agnostic game identifier -- see
     * data/Graduation.kt's gameTypeForRoute) was finished while the currently active grade
     * was in effect. Powers the graduation-certificate checklist on the Achievements
     * screen. Unlike addXp, this is called even when a round scores 0 -- finishing the
     * round is what counts toward "played every game type", not the score.
     */
    suspend fun recordGameTypeCompleted(gameType: String) {
        context.dataStore.edit { prefs ->
            val activeGrade = prefs[Keys.GRADE]?.let { stored -> Grade.entries.firstOrNull { it.name == stored } }
            if (activeGrade != null) {
                val key = completedTypesKey(activeGrade)
                prefs[key] = (prefs[key] ?: emptySet()) + gameType
            }
        }
    }

    /**
     * Adds [correct] out of [total] to the running quiz-accuracy tally for whichever grade
     * is currently active. Called from GameResultScreen for every quiz-style round
     * (multiple choice / true-false / matching / memory match / math challenge),
     * regardless of score -- both a 0/10 and a 10/10 round need to count toward the
     * denominator for the "good passing score" graduation-certificate requirement to mean
     * anything. Does nothing if [total] is 0 (nothing was actually answered).
     */
    suspend fun recordQuizAccuracy(correct: Int, total: Int) {
        if (total <= 0) return
        context.dataStore.edit { prefs ->
            val activeGrade = prefs[Keys.GRADE]?.let { stored -> Grade.entries.firstOrNull { it.name == stored } }
            if (activeGrade != null) {
                val correctKey = correctAnswersKey(activeGrade)
                val totalKey = totalAnswersKey(activeGrade)
                prefs[correctKey] = (prefs[correctKey] ?: 0) + correct
                prefs[totalKey] = (prefs[totalKey] ?: 0) + total
            }
        }
    }

    /**
     * Anti-repeat memory: for a given [gameKey] (e.g. "mcq_G1_MATH"), remembers the ids
     * shown in the most recent round so the next round can prefer content that wasn't
     * just seen. Stored as a plain string set keyed per game+grade+subject, so each
     * combo tracks its own history independently.
     */
    private fun lastShownKey(gameKey: String) = stringSetPreferencesKey("last_shown_$gameKey")

    suspend fun lastShown(gameKey: String): Set<String> {
        val prefs = context.dataStore.data.first()
        return prefs[lastShownKey(gameKey)] ?: emptySet()
    }

    suspend fun saveShown(gameKey: String, ids: Set<String>) {
        context.dataStore.edit { prefs -> prefs[lastShownKey(gameKey)] = ids }
    }

    /** Wipes all local progress on this device, including the chosen grade. */
    suspend fun resetProgress() {
        context.dataStore.edit { it.clear() }
    }
}
