package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.TapChoiceItem
import com.example.scoolday.data.animalSoundsPool
import com.example.scoolday.data.contentGrade
import com.example.scoolday.data.balanceItPool
import com.example.scoolday.data.crosswordCluesPool
import com.example.scoolday.data.elementHuntPool
import com.example.scoolday.data.flagMatchPool
import com.example.scoolday.data.generateMathMazeProblems
import com.example.scoolday.data.landmarkMatchPool
import com.example.scoolday.data.oddOneOutPool
import com.example.scoolday.data.pickRound
import com.example.scoolday.data.sentenceDoctorPool
import com.example.scoolday.data.shadowMatchPool
import com.example.scoolday.data.spellingBeePool
import com.example.scoolday.data.whoAmIPool
import kotlinx.coroutines.launch

private const val TAP_ROUND_SIZE = 8

/**
 * Generic "read a prompt, tap the right option" engine shared by several of the newer
 * mini-games (Balance It, Element Hunt, Flag Match, Landmark Match, Sentence Doctor,
 * Who Am I, Math Maze). Mirrors MultipleChoiceGameScreen's round-based pattern (anti-repeat
 * via pickRound/lastShown, ends at the shared GameResultScreen) but is generic over
 * [TapChoiceItem] instead of QuestionBank's Question, so each caller just supplies its own
 * small content pool, a [gameKey] (for anti-repeat memory) and a [gameRoute] (for the
 * game_result navigation target).
 */
@Composable
fun TapChoiceGameScreen(
    navController: NavController,
    gameKey: String,
    gameRoute: String,
    title: String,
    pool: List<TapChoiceItem>
) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var questions by remember(gameKey) { mutableStateOf<List<TapChoiceItem>?>(null) }

    LaunchedEffect(gameKey, pool) {
        if (pool.isNotEmpty()) {
            val lastShown = app.sessionManager.lastShown(gameKey)
            val round = pickRound(pool, { it.id }, lastShown, TAP_ROUND_SIZE.coerceAtMost(pool.size))
            app.sessionManager.saveShown(gameKey, round.map { it.id }.toSet())
            questions = round
        } else {
            questions = emptyList()
        }
    }

    val currentQuestions = questions
    if (currentQuestions == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (currentQuestions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions available yet for this grade.")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }

    val question = currentQuestions[currentIndex]
    val total = currentQuestions.size

    LaunchedEffect(question, session.soundEnabled) {
        if (session.soundEnabled) app.speak(question.speechText ?: question.prompt, session.voiceId)
    }

    fun goNext() {
        val next = currentIndex + 1
        if (next >= total) {
            navController.navigate("game_result/$gameRoute/$correctCount/$total") {
                popUpTo(gameRoute) { inclusive = true }
            }
        } else {
            currentIndex = next
            selectedOption = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Question ${currentIndex + 1} of $total", fontSize = 14.sp, color = Color.Gray)
            LinearProgressIndicator(
                progress = { (currentIndex).toFloat() / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = question.prompt,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(20.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            question.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                val isCorrectOption = index == question.correctIndex
                val containerColor = when {
                    selectedOption == null -> Color.White
                    isCorrectOption -> Color(0xFFC8E6C9)
                    isSelected -> Color(0xFFFFCDD2)
                    else -> Color.White
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    TextButton(
                        onClick = {
                            if (selectedOption == null) {
                                selectedOption = index
                                if (isCorrectOption) {
                                    correctCount++
                                    if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                                } else {
                                    if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(option, fontSize = 17.sp, color = Color(0xFF333333))
                    }
                }
            }

            if (selectedOption != null && question.explanation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    question.explanation,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedOption != null) {
                Button(
                    onClick = { goNext() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (currentIndex + 1 >= total) "See Results" else "Next Question", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }

        VoiceOverToggle(
            enabled = session.soundEnabled,
            onToggle = { enabled ->
                scope.launch { app.sessionManager.setSoundEnabled(enabled) }
                if (!enabled) app.stopSpeaking()
            },
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        )
    }
}

private fun currentGradeOrDefault(grade: Grade?): Grade = grade ?: Grade.G6

@Composable
fun BalanceItScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    val pool = remember(grade) { balanceItPool.filter { it.grade == grade.contentGrade() } }
    TapChoiceGameScreen(navController, "balanceit_${grade.name}", "balanceit_game", "Balance It", pool)
}

@Composable
fun ElementHuntScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    val pool = remember(grade) { elementHuntPool.filter { it.grade == grade.contentGrade() } }
    TapChoiceGameScreen(navController, "elementhunt_${grade.name}", "elementhunt_game", "Element Hunt", pool)
}

@Composable
fun FlagMatchScreen(navController: NavController) {
    // Flag knowledge isn't grade-scaled like the other tap-choice games, so every grade
    // draws from the SAME full set of world flags (see flagMatchPool) instead of a
    // per-grade slice -- more countries in the shared pool means rounds take much longer
    // to cycle back to a flag the student has already seen.
    TapChoiceGameScreen(navController, "flagmatch_all", "flagmatch_game", "Flag Match", flagMatchPool)
}

@Composable
fun LandmarkMatchScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    val pool = remember(grade) { landmarkMatchPool.filter { it.grade == grade.contentGrade() } }
    TapChoiceGameScreen(navController, "landmarkmatch_${grade.name}", "landmarkmatch_game", "Landmark Match", pool)
}

@Composable
fun SentenceDoctorScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    val pool = remember(grade) { sentenceDoctorPool.filter { it.grade == grade.contentGrade() } }
    TapChoiceGameScreen(navController, "sentencedoctor_${grade.name}", "sentencedoctor_game", "Sentence Doctor", pool)
}

@Composable
fun WhoAmIScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    val pool = remember(grade) { whoAmIPool.filter { it.grade == grade.contentGrade() } }
    TapChoiceGameScreen(navController, "whoami_${grade.name}", "whoami_game", "Who Am I", pool)
}

@Composable
fun MathMazeScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = currentGradeOrDefault(session.grade)
    // Freshly generated each time the screen is entered (seeded from elapsed nanoTime so
    // it differs run to run) -- no static pool needed, so no anti-repeat bookkeeping either.
    val pool = remember(grade) {
        generateMathMazeProblems(grade, 20, (System.nanoTime() and 0x7fffffff).toInt())
    }
    TapChoiceGameScreen(navController, "mathmaze_${grade.name}", "mathmaze_game", "Math Maze", pool)
}


@Composable
fun OddOneOutScreen(navController: NavController) {
    // Math number-sense categorization (multiples, primes, squares, shapes) -- works the
    // same across grades, so it shares one pool like Flag Match.
    TapChoiceGameScreen(navController, "oddoneout_all", "oddoneout_game", "Odd One Out", oddOneOutPool)
}

@Composable
fun AnimalSoundsScreen(navController: NavController) {
    // Science / living things: match the sound clue to the animal. Same pool for every
    // grade -- recognizing an animal sound doesn't need grade-scaled difficulty.
    TapChoiceGameScreen(navController, "animalsounds_all", "animalsounds_game", "Animal Sounds Match", animalSoundsPool)
}

@Composable
fun ShadowMatchScreen(navController: NavController) {
    // GK: match a silhouette-style description to the animal/landmark it belongs to.
    // Same pool for every grade, following the Flag Match precedent.
    TapChoiceGameScreen(navController, "shadowmatch_all", "shadowmatch_game", "Shadow Match", shadowMatchPool)
}

@Composable
fun SpellingBeeScreen(navController: NavController) {
    // English: pick the correctly spelled word among common misspellings.
    TapChoiceGameScreen(navController, "spellingbee_all", "spellingbee_game", "Spelling Bee", spellingBeePool)
}

@Composable
fun CrosswordCluesScreen(navController: NavController) {
    // English: a crossword-style clue with word-length-appropriate options instead of a
    // full interlocking grid -- same "read prompt, tap the right option" engine, framed as
    // crossword clues.
    TapChoiceGameScreen(navController, "crosswordclues_all", "crosswordclues_game", "Crossword Clues", crosswordCluesPool)
}

