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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val BLITZ_ROUND_SIZE = 12
private const val BLITZ_TIME_MS = 20000L
private const val BLITZ_GAME_ROUTE = "triviablitz_game"

/**
 * "Trivia Blitz": a fast-paced GK round reusing the existing True/False content pool
 * (no new content needed) but with a bigger round (12 vs the standard 6) and a per-question
 * countdown (20 seconds per question) -- answer within BLITZ_TIME_MS or it's marked wrong
 * automatically, for a more reflex-driven feel than the standard True/False game.
 */
@Composable
fun TriviaBlitzScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val gameKey = "triviablitz_${grade.name}"
    var questions by remember(grade) { mutableStateOf<List<TrueFalseQuestion>?>(null) }

    LaunchedEffect(grade) {
        val pool = QuestionBank.trueFalse(grade, Subject.GK)
        val lastShown = app.sessionManager.lastShown(gameKey)
        val round = pickRound(pool, { it.id }, lastShown, BLITZ_ROUND_SIZE.coerceAtMost(pool.size.coerceAtLeast(1)))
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
    if (currentQuestions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No trivia available yet for this grade.")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Boolean?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember(currentIndex) { mutableLongStateOf(BLITZ_TIME_MS) }
    var timedOut by remember(currentIndex) { mutableStateOf(false) }

    val question = currentQuestions[currentIndex]
    val total = currentQuestions.size

    LaunchedEffect(question, session.soundEnabled) {
        if (session.soundEnabled) app.speak(question.statement, session.voiceId)
    }

    fun goNext() {
        val next = currentIndex + 1
        if (next >= total) {
            navController.navigate("game_result/$BLITZ_GAME_ROUTE/$correctCount/$total") {
                popUpTo(BLITZ_GAME_ROUTE) { inclusive = true }
            }
        } else {
            currentIndex = next
            selectedAnswer = null
        }
    }

    LaunchedEffect(currentIndex) {
        while (timeLeftMs > 0 && selectedAnswer == null) {
            delay(100)
            timeLeftMs -= 100
        }
        if (selectedAnswer == null) {
            timedOut = true
            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
            delay(500)
            goNext()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Trivia Blitz • Question ${currentIndex + 1} of $total", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (timeLeftMs.toFloat() / BLITZ_TIME_MS.toFloat()).coerceIn(0f, 1f) },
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
                        selectedAnswer == null && !timedOut -> if (choice) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                        isCorrectChoice -> Color(0xFFC8E6C9)
                        isSelected -> Color(0xFFFFCDD2)
                        else -> Color(0xFFEEEEEE)
                    }
                    Button(
                        onClick = {
                            if (selectedAnswer == null && !timedOut) {
                                selectedAnswer = choice
                                if (isCorrectChoice) {
                                    correctCount++
                                    if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                                } else {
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
            if (timedOut) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Time's up!", fontSize = 14.sp, color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedAnswer != null && !timedOut) {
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
