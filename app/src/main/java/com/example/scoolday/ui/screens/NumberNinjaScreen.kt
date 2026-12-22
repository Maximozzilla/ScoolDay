package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val NINJA_ROUND_ITEMS = 15
private const val NINJA_START_LIVES = 3
private const val NINJA_CORRECT_XP = 2
private const val NINJA_TIME_MS = 4000L

private data class NumberRule(val label: String, val range: IntRange, val isMatch: (Int) -> Boolean)

private fun isPrime(n: Int): Boolean {
    if (n < 2) return false
    var i = 2
    while (i * i <= n) {
        if (n % i == 0) return false
        i++
    }
    return true
}

private fun ruleForGrade(grade: Grade): NumberRule = when (grade) {
    Grade.G6 -> NumberRule("Slice multiples of 3", 1..40) { it % 3 == 0 }
    Grade.G7 -> NumberRule("Slice multiples of 4", 1..60) { it % 4 == 0 }
    Grade.G8 -> NumberRule("Slice prime numbers", 2..50) { isPrime(it) }
    Grade.G9 -> NumberRule("Slice perfect squares", 1..100) { val r = Math.sqrt(it.toDouble()).toInt(); r * r == it }
    else -> NumberRule("Slice multiples of 7", 1..100) { it % 7 == 0 }
}

/**
 * Reflex Math mini-game: a rule (varies by grade -- multiples of N, primes, perfect
 * squares) is shown, then numbers appear one at a time with a shrinking timer. Tap
 * "Slice!" if the number matches the rule, "Let it pass" if it doesn't; running out of
 * time on a number counts as a miss. Lives/score/XP managed live (like Fishing Game /
 * Meteor Defense) rather than routing through GameResultScreen.
 */
@Composable
fun NumberNinjaScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade ?: Grade.G6
    val rule = remember(grade) { ruleForGrade(grade) }

    var attemptId by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        key(attemptId) {
            NumberNinjaRound(
                app = app,
                rule = rule,
                soundEnabled = session.soundEnabled,
                voiceId = session.voiceId,
                onPlayAgain = { attemptId++ },
                onBackToMenu = { navController.popBackStack() }
            )
        }
        VoiceOverToggle(
            enabled = session.soundEnabled,
            onToggle = { enabled -> scope.launch { app.sessionManager.setSoundEnabled(enabled) }; if (!enabled) app.stopSpeaking() },
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        )
    }
}

@Composable
private fun NumberNinjaRound(
    app: sCoolDayApplication,
    rule: NumberRule,
    soundEnabled: Boolean,
    voiceId: String?,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var lives by remember { mutableIntStateOf(NINJA_START_LIVES) }
    var score by remember { mutableIntStateOf(0) }
    var xpEarned by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var xpAwarded by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var lastPickCorrect by remember { mutableStateOf<Boolean?>(null) }
    var currentNumber by remember { mutableStateOf<Int?>(null) }
    var timeLeftMs by remember { mutableLongStateOf(NINJA_TIME_MS) }

    fun nextNumber() {
        currentNumber = rule.range.random()
        timeLeftMs = NINJA_TIME_MS
    }

    LaunchedEffect(Unit) { nextNumber() }

    LaunchedEffect(running) {
        if (!running) {
            if (!xpAwarded) {
                xpAwarded = true
                if (xpEarned > 0) app.sessionManager.addXp(xpEarned)
                app.sessionManager.recordGameTypeCompleted("numberninja_game")
            }
        }
    }

    LaunchedEffect(currentNumber, running, lastPickCorrect) {
        if (running && currentNumber != null && lastPickCorrect == null) {
            while (timeLeftMs > 0) {
                delay(100)
                timeLeftMs -= 100
            }
            if (lastPickCorrect == null) {
                lastPickCorrect = false
                lives -= 1
                feedback = "Too slow!"
                if (soundEnabled) app.speakWrongFeedback(voiceId)
            }
        }
    }

    fun endOrAdvance(nextAnswered: Int) {
        answered = nextAnswered
        if (lives <= 0 || nextAnswered >= NINJA_ROUND_ITEMS) {
            running = false
            currentNumber = null
        } else {
            nextNumber()
        }
    }

    fun handleChoice(saidMatch: Boolean) {
        val n = currentNumber ?: return
        if (!running || lastPickCorrect != null) return
        val correct = saidMatch == rule.isMatch(n)
        lastPickCorrect = correct
        if (correct) {
            score += 1
            xpEarned += NINJA_CORRECT_XP
            feedback = "Correct!"
            if (soundEnabled) app.speakCorrectFeedback(voiceId)
        } else {
            lives -= 1
            feedback = "Not quite!"
            if (soundEnabled) app.speakWrongFeedback(voiceId)
        }
    }

    LaunchedEffect(lastPickCorrect) {
        if (lastPickCorrect != null) {
            delay(600)
            lastPickCorrect = null
            feedback = null
            endOrAdvance(answered + 1)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🥷 Number Ninja", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(rule.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Number ${answered + 1} of $NINJA_ROUND_ITEMS", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                repeat(NINJA_START_LIVES) { i ->
                    Icon(
                        imageVector = if (i < lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
            }
            Text("Score: $score  •  XP: $xpEarned", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { (timeLeftMs.toFloat() / NINJA_TIME_MS.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFD6B3FF).copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            val n = currentNumber
            if (n != null) {
                Card(
                    modifier = Modifier.padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "$n", fontSize = 56.sp, fontWeight = FontWeight.Bold)
                        feedback?.let { msg ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = msg,
                                color = if (lastPickCorrect == true) Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (running) {
                CircularProgressIndicator()
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { handleChoice(true) },
                enabled = running && currentNumber != null && lastPickCorrect == null,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Slice!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { handleChoice(false) },
                enabled = running && currentNumber != null && lastPickCorrect == null,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Let it pass", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onBackToMenu) {
            Text("Back to Menu")
        }
    }

    if (!running) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xAA000000)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lives <= 0) "Out of Lives!" else "Round Complete!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Correct: $score / ${answered.coerceAtMost(NINJA_ROUND_ITEMS)}", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "XP Earned: $xpEarned",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Play Again", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onBackToMenu, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Back to Menu", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
