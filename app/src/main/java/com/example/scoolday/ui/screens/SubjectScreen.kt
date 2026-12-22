package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Subject
import com.example.scoolday.data.balanceItPool
import com.example.scoolday.data.contentGrade
import com.example.scoolday.data.elementHuntPool

private val ARCADE_GRADES = setOf(Grade.G6, Grade.G7, Grade.G8, Grade.G9, Grade.G10, Grade.G11, Grade.G12)

private data class GameEntry(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val onColor: Color,
    val route: String
)

/**
 * Grade -> Subject -> Topic -> Game. There's one topic per grade/subject right now (see
 * QuestionBank), so this screen shows that topic plus a button per available game type
 * for it -- only the ones with content actually show up, so it never leads to an empty
 * game screen.
 *
 * Grade 6-10 also get the real-time arcade games (Fishing Game / Meteor Defense) here,
 * scoped to this one subject's own question bank rather than mixing every subject
 * together the way the old "Bonus" tiles on the main menu used to. Chemistry additionally
 * gets two standalone classification games (Metals vs Non-metals, Conductors vs
 * Non-conductors) that don't use the QuestionBank MCQ pool at all.
 *
 * Some subject/grade combos (Chemistry, Geography, Math, English, History at Grade 6-10)
 * can unlock 4-6 game types at once, so the list is built as data (GameEntry) and rendered
 * in a LazyColumn rather than a fixed Column -- it scrolls smoothly and only composes
 * what's on screen, instead of risking overflow/clipping on shorter phones.
 */
@Composable
fun SubjectScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = session.grade
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val topic = remember(grade, subject) { QuestionBank.topicFor(grade, subject) ?: "Coming soon" }
    val hasQuiz = remember(grade, subject) { QuestionBank.multipleChoice(grade, subject).isNotEmpty() }
    val hasTrueFalse = remember(grade, subject) { QuestionBank.trueFalse(grade, subject).isNotEmpty() }
    val hasMatching = remember(grade, subject) { QuestionBank.matchingSets(grade, subject).isNotEmpty() }
    val hasMathChallenge = subject == Subject.MATH
    // Removed entirely per an explicit request -- Fishing Game only ever showed for
    // Grade 6-12 (ARCADE_GRADES) in the first place, so this permanently disables it
    // for every subject rather than just hiding it from one.
    val hasArcadeGames = false
    val hasChemistryGames = subject == Subject.CHEMISTRY && grade in ARCADE_GRADES
    // Balance It / Element Hunt only have authored content through Grade 10 (like the
    // rest of the app's per-grade content pools), so -- unlike hasChemistryGames above,
    // which backs Metals/Conductors that use one shared, non-grade-gated pool -- these
    // two are checked against the actual (grade-clamped) pool instead of just ARCADE_GRADES,
    // so a Grade 11/12 student is never sent to an empty question screen.
    val hasBalanceIt = subject == Subject.CHEMISTRY && balanceItPool.any { it.grade == grade.contentGrade() }
    val hasElementHunt = subject == Subject.CHEMISTRY && elementHuntPool.any { it.grade == grade.contentGrade() }
    // Removed per an explicit request -- Lab Sort and Diagram Label (the two games this
    // backed) only ever showed for Grade 6-12 Science, so this permanently disables both.
    val hasScienceGames = false
    val hasGkGames = subject == Subject.GK && grade in ARCADE_GRADES
    // Flag Match works for any age -- it doesn't need reading-heavy content the way
    // Trivia Blitz does -- so it's available for every grade, not just Grade 6-10.
    // Restricted to Grade 5 and below -- Grade 6+ gets the more grown-up GK arcade
    // games instead (Trivia Blitz, Landmark Match, Climate Match -- see hasGkGames /
    // hasGeographyGames), so Flag Match doesn't need to also show for teenagers.
    val hasFlagMatch = subject == Subject.GK && grade !in ARCADE_GRADES
    // These 6 all-grade skill games each tie into one subject's own topic (see
    // NewGamesData.kt / MemoryMatchScreen / SimonSaysScreen) instead of being
    // disconnected general trivia, and -- like Flag Match -- aren't grade-gated since
    // none of them need grade-scaled reading difficulty.
    // Restricted below Grade 6 -- Memory Match is removed from Grade 6-12 across every
    // subject per an explicit request, while staying available for KG-Grade 5 as before.
    val hasMemoryMatch = hasMatching && grade !in ARCADE_GRADES
    val hasOddOneOut = subject == Subject.MATH
    // Restricted to KG/Grade 1 -- a simple sound-recognition game meant for the
    // youngest learners, not appropriate as a Middle/High School skill game.
    val hasAnimalSounds = subject == Subject.SCIENCE && grade in setOf(Grade.KG, Grade.G1)
    // Shadow-silhouette matching and a Simon-Says memory sequence are early-childhood
    // games in both mechanic and theme -- restricted to KG through Grade 3.
    // Removed from every grade per an explicit request.
    val hasShadowMatch = false
    val hasSimonSays = false
    val hasGeographyGames = subject == Subject.GEOGRAPHY && grade in ARCADE_GRADES
    val hasMathGames = subject == Subject.MATH && grade in ARCADE_GRADES
    val hasEnglishGames = subject == Subject.ENGLISH && grade in ARCADE_GRADES
    val hasHistoryGames = subject == Subject.HISTORY && grade in ARCADE_GRADES
    // Second wave of all-grade skill games (Rhyme Time, Spelling Bee, Crossword Clues,
    // Fact or Opinion, Sequencing, Times Table Climb, Whack-a-Mole, Word Search) -- same
    // "single shared pool, not grade-gated" pattern as Flag Match / Simon Says above.
    val hasSpellingBee = subject == Subject.ENGLISH
    val hasCrosswordClues = subject == Subject.ENGLISH
    // Fact-vs-opinion is too abstract a concept for KG/Grade 1/Grade 2 readers, but
    // stays available all the way through Grade 12 -- it's a real media-literacy skill,
    // not just a young-kid game. Sequencing (ordering a short set of steps/events) is
    // the opposite case -- a Junior-School-level skill, so it's capped at Grade 5.
    // Both removed from every grade per an explicit request.
    val hasFactOrOpinion = false
    val hasSequencing = false
    val hasWordSearch = subject == Subject.GK
    val hasTimesTableClimb = subject == Subject.MATH
    // A Grade 1-5 Math bonus game (rocket launch to the moon), in the same spirit as
    // Times Table Climb but pulling mixed questions from the grade's own Math question
    // bank instead of a fixed multiplication table.
    val hasRocketLaunch = subject == Subject.MATH && grade.ordinal in Grade.G1.ordinal..Grade.G5.ordinal
    // Removed entirely per an explicit request.
    val hasWhackAMole = false
    val hasNumberSnake = grade == Grade.G1 && (subject == Subject.MATH || subject == Subject.ENGLISH)

    // Resolved here (inside the @Composable body) since MaterialTheme.colorScheme is only
    // readable from composable context -- the remember{buildList{}} block below is a plain
    // lambda, so it captures these already-resolved Color values instead of calling back
    // into MaterialTheme itself.
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer = MaterialTheme.colorScheme.onSecondaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer = MaterialTheme.colorScheme.onTertiaryContainer
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val games = remember(
        hasQuiz, hasTrueFalse, hasMatching, hasMemoryMatch, hasMathChallenge, hasArcadeGames, hasRocketLaunch,
        hasChemistryGames, hasBalanceIt, hasElementHunt, hasScienceGames, hasAnimalSounds, hasFlagMatch,
        hasShadowMatch, hasSimonSays, hasGkGames, hasGeographyGames, hasMathGames, hasOddOneOut,
        hasEnglishGames, hasHistoryGames, hasSpellingBee,
        hasCrosswordClues, hasFactOrOpinion, hasSequencing, hasWordSearch, hasTimesTableClimb,
        hasWhackAMole, hasNumberSnake
    ) {
        buildList {
            if (hasQuiz) add(GameEntry("Quiz Challenge", Icons.Default.Quiz, primaryContainer, onPrimaryContainer, "mcq_game_${subject.name}"))
            if (hasTrueFalse) add(GameEntry("True or False", Icons.Default.Rule, secondaryContainer, onSecondaryContainer, "truefalse_game_${subject.name}"))
            if (hasMatching) add(GameEntry("Match the Pairs", Icons.Default.Extension, tertiaryContainer, onTertiaryContainer, "matching_game_${subject.name}"))
            if (hasMemoryMatch) add(GameEntry("Memory Match 🧠", Icons.Default.Extension, Color(0xFFF48FB1), Color(0xFF4A0E28), "memorymatch_game_${subject.name}"))
            if (hasMathChallenge) add(GameEntry("Math Challenge", Icons.Default.Timer, surfaceVariant, onSurfaceVariant, "math_challenge"))
            if (hasArcadeGames) add(GameEntry("Fishing Game 🎣", Icons.Default.Pool, Color(0xFF8AD8FF), Color(0xFF08324A), "fishing_game/${subject.name}"))
            if (hasChemistryGames) {
                add(GameEntry("Metals vs Non-metals", Icons.Default.Science, Color(0xFFD6B3FF), Color(0xFF3A1660), "metals_game"))
                add(GameEntry("Conductors vs Non-conductors", Icons.Default.Bolt, Color(0xFFFFD54F), Color(0xFF5C4300), "conductors_game"))
            }
            if (hasBalanceIt) add(GameEntry("Balance It ⚗️", Icons.Default.Science, Color(0xFFB39DDB), Color(0xFF2E1A47), "balanceit_game"))
            if (hasElementHunt) add(GameEntry("Element Hunt 🔎", Icons.Default.Science, Color(0xFF80CBC4), Color(0xFF00332E), "elementhunt_game"))
            if (hasScienceGames) {
                add(GameEntry("Lab Sort 🧫", Icons.Default.Science, Color(0xFFA5D6A7), Color(0xFF1B4D1E), "labsort_game"))
                add(GameEntry("Diagram Label 🏷️", Icons.Default.Extension, Color(0xFF90CAF9), Color(0xFF0D3C61), "diagramlabel_game"))
            }
            if (hasAnimalSounds) add(GameEntry("Animal Sounds Match 🔊", Icons.Default.Science, Color(0xFF80CBC4), Color(0xFF00332E), "animalsounds_game"))
            if (hasFlagMatch) add(GameEntry("Flag Match 🚩", Icons.Default.Rule, Color(0xFFFFAB91), Color(0xFF4E1C00), "flagmatch_game"))
            if (hasShadowMatch) add(GameEntry("Shadow Match 🌑", Icons.Default.Extension, Color(0xFF90A4AE), Color(0xFF1A2327), "shadowmatch_game"))
            if (hasSimonSays) add(GameEntry("Simon Says 🎵", Icons.Default.Bolt, Color(0xFFCE93D8), Color(0xFF3B0A47), "simonsays_game"))
            if (hasGkGames) add(GameEntry("Trivia Blitz ⚡", Icons.Default.Bolt, Color(0xFFFFF59D), Color(0xFF4A4300), "triviablitz_game"))
            if (hasGeographyGames) {
                add(GameEntry("Landmark Match 🗺️", Icons.Default.Extension, Color(0xFFCE93D8), Color(0xFF3B0A47), "landmarkmatch_game"))
                add(GameEntry("Climate Match 🌦️", Icons.Default.Extension, Color(0xFF80DEEA), Color(0xFF003337), "climatematch_game"))
            }
            // Number Ninja removed entirely per an explicit request -- Math Maze (the
            // other game this flag backs) stays.
            if (hasMathGames) {
                add(GameEntry("Math Maze 🧩", Icons.Default.Timer, Color(0xFFFFE082), Color(0xFF4A3800), "mathmaze_game"))
            }
            if (hasOddOneOut) add(GameEntry("Odd One Out 🔢", Icons.Default.Extension, Color(0xFFA5D6A7), Color(0xFF1B4D1E), "oddoneout_game"))
            if (hasEnglishGames) {
                add(GameEntry("Sentence Doctor ✍️", Icons.Default.Rule, Color(0xFFB0BEC5), Color(0xFF1C2529), "sentencedoctor_game"))
                add(GameEntry("Word Scramble 🔤", Icons.Default.Extension, Color(0xFF9FA8DA), Color(0xFF1A237E), "wordscramble_game"))
            }
            if (hasHistoryGames) {
                add(GameEntry("Who Am I? 🕵️", Icons.Default.Rule, Color(0xFFBCAAA4), Color(0xFF3E2723), "whoami_game"))
                add(GameEntry("Timeline Order ⏳", Icons.Default.Timer, Color(0xFFFFCC80), Color(0xFF4A2E00), "timelineorder_game"))
            }
            if (hasSpellingBee) add(GameEntry("Spelling Bee 🐝", Icons.Default.Rule, Color(0xFFFFE082), Color(0xFF4A3800), "spellingbee_game"))
            if (hasCrosswordClues) add(GameEntry("Crossword Clues 🧩", Icons.Default.Extension, Color(0xFF9FA8DA), Color(0xFF1A237E), "crosswordclues_game"))
            if (hasFactOrOpinion) add(GameEntry("Fact or Opinion 🧠", Icons.Default.Rule, Color(0xFF80CBC4), Color(0xFF00332E), "factoropinion_game"))
            if (hasSequencing) add(GameEntry("Sequencing Puzzle 🔢", Icons.Default.Extension, Color(0xFFCE93D8), Color(0xFF3B0A47), "sequencing_game"))
            if (hasWordSearch) add(GameEntry("Word Search 🔍", Icons.Default.Extension, Color(0xFF90CAF9), Color(0xFF0D3C61), "wordsearch_game"))
            if (hasTimesTableClimb) add(GameEntry("Times Table Climb 🧗", Icons.Default.Timer, Color(0xFFA5D6A7), Color(0xFF1B4D1E), "timestableclimb_game"))
            if (hasRocketLaunch) add(GameEntry("Rocket Launch 🚀", Icons.Default.Timer, Color(0xFF90CAF9), Color(0xFF0D3C61), "rocketlaunch_game_MATH"))
            if (hasWhackAMole) add(GameEntry("Whack-a-Mole 🐹", Icons.Default.Bolt, Color(0xFFD7B899), Color(0xFF3E2723), "whackamole_game"))
            if (hasNumberSnake) add(GameEntry("Number & Letter Snake 🐍", Icons.Default.Extension, Color(0xFF81C784), Color(0xFF1B5E20), "numbersnake_game"))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = subject.emoji, fontSize = 44.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subject.label,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = topic, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(games) { game ->
                GameTypeButton(game.label, game.icon, game.color, game.onColor) {
                    navController.navigate(game.route)
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Back to Subjects", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun GameTypeButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        TextButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = onColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = onColor)
        }
    }
}
