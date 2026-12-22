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
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Subject
import com.example.scoolday.data.TrueFalseQuestion
import com.example.scoolday.data.pickRound
import kotlinx.coroutines.launch

private const val TF_ROUND_SIZE = 6

/**
 * Same anti-repeat approach as the MCQ engine: each round draws TF_ROUND_SIZE statements
 * from the pool, preferring ones not shown in the previous round. For KG/Grade 1 (see
 * isJungleQuestGrade) it also plays the "Jungle Quest" reaction skin, same as the MCQ
 * screen.
 */
@Composable
fun TrueFalseGameScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }
    val gameRoute = "truefalse_game_${subject.name}"

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val jungleMode = isJungleQuestGrade(grade)

    val gameKey = "tf_${grade.name}_${subject.name}"
    var questions by remember(grade, subject) { mutableStateOf<List<TrueFalseQuestion>?>(null) }

    LaunchedEffect(grade, subject) {
        val pool = QuestionBank.trueFalse(grade, subject)
        val lastShown = app.sessionManager.lastShown(gameKey)
        val round = pickRound(pool, { it.id }, lastShown, TF_ROUND_SIZE)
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
    var selectedAnswer by remember { mutableStateOf<Boolean?>(null) }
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

    val question = currentQuestions[currentIndex]
    val total = currentQuestions.size

    LaunchedEffect(question, session.soundEnabled) {
        if (session.soundEnabled) app.speak("True or false. ${question.statement}", session.voiceId)
    }

    fun goNext() {
        val next = currentIndex + 1
        if (next >= total) {
            navController.navigate("game_result/$gameRoute/$correctCount/$total") {
                popUpTo(gameRoute) { inclusive = true }
            }
        } else {
            currentIndex = next
            selectedAnswer = null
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Question ${currentIndex + 1} of $total", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = question.statement,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                listOf(true, false).forEach { choice ->
                    val isSelected = selectedAnswer == choice
                    val isCorrectChoice = choice == question.isTrue
                    val color = when {
                        selectedAnswer == null -> if (choice) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                        isCorrectChoice -> Color(0xFFC8E6C9)
                        isSelected -> Color(0xFFFFCDD2)
                        else -> Color(0xFFEEEEEE)
                    }
                    Button(
                        onClick = {
                            if (selectedAnswer == null) {
                                selectedAnswer = choice
                                if (isCorrectChoice) {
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
                        modifier = Modifier.size(width = 130.dp, height = 80.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color)
                    ) {
                        Text(if (choice) "TRUE" else "FALSE", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                    }
                }
            }

            if (selectedAnswer != null && question.explanation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(question.explanation, fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedAnswer != null) {
                Button(
                    onClick = { goNext() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (currentIndex + 1 >= total) "See Results" else "Next Question", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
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
