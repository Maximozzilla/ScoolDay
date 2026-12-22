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
import com.example.scoolday.data.Question
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Subject
import com.example.scoolday.data.pickRound
import kotlinx.coroutines.launch

private const val MCQ_ROUND_SIZE = 8

/**
 * Generic multiple-choice engine: same screen runs for any grade/subject, driven entirely
 * by QuestionBank content. This is the "one engine, different content" piece of the
 * architecture -- Grade 3 Math and Grade 5 Science both render here unchanged.
 *
 * Each round pulls MCQ_ROUND_SIZE questions from the pool, preferring ones that weren't
 * shown last time (see SessionManager.lastShown/saveShown + pickRound) so replaying the
 * game doesn't just reshuffle the exact same questions.
 *
 * For KG and Grade 1 (see isJungleQuestGrade) the screen also plays the "Jungle Quest"
 * skin: a warmer background plus a short Lottie reaction after each answer and a bigger
 * celebration every 3-answer streak. Older grades keep the plain color-flash feedback.
 */
@Composable
fun MultipleChoiceGameScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }
    val gameRoute = "mcq_game_${subject.name}"

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val jungleMode = isJungleQuestGrade(grade)

    val gameKey = "mcq_${grade.name}_${subject.name}"
    var questions by remember(grade, subject) { mutableStateOf<List<Question>?>(null) }

    LaunchedEffect(grade, subject) {
        val pool = QuestionBank.multipleChoice(grade, subject)
        val lastShown = app.sessionManager.lastShown(gameKey)
        val round = pickRound(pool, { it.id }, lastShown, MCQ_ROUND_SIZE)
        app.sessionManager.saveShown(gameKey, round.map { it.id }.toSet())
        questions = round
    }

    val currentQuestions = questions
    if (currentQuestions == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var reaction by remember { mutableStateOf(AnswerReaction.NONE) }
    var showStreakCelebration by remember { mutableStateOf(false) }

    if (currentQuestions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions available yet for this subject.")
        }
        return
    }

    val question: Question = currentQuestions[currentIndex]
    val total = currentQuestions.size

    LaunchedEffect(question, session.soundEnabled) {
        if (session.soundEnabled) app.speak(question.text, session.voiceId)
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
            .then(if (jungleMode) JungleBackgroundModifier() else Modifier.background(MaterialTheme.colorScheme.background))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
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
                    text = question.text,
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
                                    streak++
                                    if (jungleMode) {
                                        reaction = AnswerReaction.CORRECT
                                        if (streak > 0 && streak % 3 == 0) {
                                            showStreakCelebration = true
                                        }
                                    }
                                    if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                                } else {
                                    streak = 0
                                    if (jungleMode) reaction = AnswerReaction.WRONG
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

        if (jungleMode) {
            AnswerReactionOverlay(reaction = reaction) { reaction = AnswerReaction.NONE }
            StreakCelebrationOverlay(visible = showStreakCelebration) { showStreakCelebration = false }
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
