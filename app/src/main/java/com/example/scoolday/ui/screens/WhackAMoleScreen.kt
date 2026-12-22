package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.scoolday.data.TapChoiceItem
import com.example.scoolday.data.pickRound
import com.example.scoolday.data.whackAMolePool
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val WHACK_ROUTE = "whackamole_game"
private const val WHACK_ROUND_SIZE = 8
private const val WHACK_TIME_MS = 5000L

/**
 * Quick-reflex math facts: one of 4 "mole holes" holds the correct answer, the rest are
 * near-miss distractors (see whackAMolePool). Tap the right hole before the timer bar
 * runs out. Structurally this is TapChoiceGameScreen's round/anti-repeat/GameResultScreen
 * pipeline with a per-question countdown (borrowed from Number Ninja's timer pattern) and
 * a 2x2 grid instead of a vertical option list, so it reads as its own distinct game.
 */
@Composable
fun WhackAMoleScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var questions by remember { mutableStateOf<List<TapChoiceItem>?>(null) }

    LaunchedEffect(Unit) {
        val gameKey = "whackamole_all"
        val lastShown = app.sessionManager.lastShown(gameKey)
        val round = pickRound(whackAMolePool, { it.id }, lastShown, WHACK_ROUND_SIZE.coerceAtMost(whackAMolePool.size))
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
            Text("No questions available yet.")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }
    var timeLeftMs by remember(currentIndex) { mutableLongStateOf(WHACK_TIME_MS) }

    val question = currentQuestions[currentIndex]
    val total = currentQuestions.size

    LaunchedEffect(question, session.soundEnabled) {
        if (session.soundEnabled) app.speak(question.speechText ?: question.prompt, session.voiceId)
    }

    LaunchedEffect(currentIndex, answered) {
        if (!answered) {
            while (timeLeftMs > 0) {
                delay(100)
                timeLeftMs -= 100
            }
            if (!answered) {
                answered = true
                pickedIndex = null
                if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
            }
        }
    }

    fun goNext() {
        val next = currentIndex + 1
        if (next >= total) {
            navController.navigate("game_result/$WHACK_ROUTE/$correctCount/$total") {
                popUpTo(WHACK_ROUTE) { inclusive = true }
            }
        } else {
            currentIndex = next
            answered = false
            pickedIndex = null
        }
    }

    fun handlePick(index: Int) {
        if (answered) return
        answered = true
        pickedIndex = index
        if (index == question.correctIndex) {
            correctCount++
            if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
        } else {
            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
        }
    }

    LaunchedEffect(answered) {
        if (answered) {
            delay(800)
            goNext()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("🐹 Whack-a-Mole", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Question ${currentIndex + 1} of $total  •  Score: $correctCount", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (timeLeftMs.toFloat() / WHACK_TIME_MS.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = question.prompt,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            val moleRows = question.options.indices.chunked(2)
            moleRows.forEach { rowIndices ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    rowIndices.forEach { index ->
                        val isCorrectOption = index == question.correctIndex
                        val bg = when {
                            !answered -> Color(0xFFD7B899)
                            isCorrectOption -> Color(0xFFA5D6A7)
                            index == pickedIndex -> Color(0xFFEF9A9A)
                            else -> Color(0xFFD7B899)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .background(bg, shape = RoundedCornerShape(20.dp))
                                .clickable(enabled = !answered) { handlePick(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🐹 ${question.options[index]}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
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
