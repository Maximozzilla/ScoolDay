package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import com.example.scoolday.data.contentGrade
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.WordScrambleItem
import com.example.scoolday.data.pickRound
import com.example.scoolday.data.wordScramblePool
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SCRAMBLE_ROUND_SIZE = 6
private const val MAX_ATTEMPTS = 2

/**
 * Tap scrambled letters, in order, to spell the word matching the clue. Up to
 * MAX_ATTEMPTS tries per word: a wrong full arrangement clears back to scrambled letters;
 * exhausting attempts reveals the answer and moves on, counted as incorrect for scoring.
 * Round-based like MultipleChoiceGameScreen, ending at the shared GameResultScreen.
 */
@Composable
fun WordScrambleScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade
    val gameRoute = "wordscramble_game"

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val gameKey = "wordscramble_${grade.name}"
    var words by remember(grade) { mutableStateOf<List<WordScrambleItem>?>(null) }

    LaunchedEffect(grade) {
        val pool = wordScramblePool.filter { it.grade == grade.contentGrade() }
        val lastShown = app.sessionManager.lastShown(gameKey)
        val round = pickRound(pool, { it.id }, lastShown, SCRAMBLE_ROUND_SIZE.coerceAtMost(pool.size.coerceAtLeast(1)))
        app.sessionManager.saveShown(gameKey, round.map { it.id }.toSet())
        words = round
    }

    val currentWords = words
    if (currentWords == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (currentWords.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No words available yet for this grade.")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    val total = currentWords.size
    val item = currentWords[currentIndex]

    var attempts by remember(item) { mutableIntStateOf(0) }
    var picked by remember(item) { mutableStateOf(listOf<Int>()) }
    var status by remember(item) { mutableStateOf<String?>(null) }
    var revealAnswer by remember(item) { mutableStateOf(false) }
    val letterSlots = remember(item) { item.word.toCharArray().toList() }

    LaunchedEffect(item, session.soundEnabled) {
        if (session.soundEnabled) app.speak(item.clue, session.voiceId)
    }

    fun goNext(wasCorrect: Boolean) {
        if (wasCorrect) correctCount++
        val next = currentIndex + 1
        if (next >= total) {
            navController.navigate("game_result/$gameRoute/$correctCount/$total") {
                popUpTo(gameRoute) { inclusive = true }
            }
        } else {
            currentIndex = next
        }
    }

    LaunchedEffect(picked) {
        if (picked.size == letterSlots.size && letterSlots.isNotEmpty()) {
            val attempt = picked.map { letterSlots[it] }.joinToString("")
            if (attempt == item.word) {
                status = "Correct!"
                if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                delay(700)
                goNext(true)
            } else {
                attempts++
                if (attempts >= MAX_ATTEMPTS) {
                    status = "The word was: ${item.word}"
                    revealAnswer = true
                    if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                    delay(1200)
                    goNext(false)
                } else {
                    status = "Not quite -- try again"
                    if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                    delay(700)
                    status = null
                    picked = emptyList()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Word Scramble", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Word ${currentIndex + 1} of $total", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    item.clue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(20.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                letterSlots.indices.forEach { slotIdx ->
                    val filledLetterIdx = picked.getOrNull(slotIdx)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (filledLetterIdx != null) Color(0xFFBBDEFB) else Color(0xFFE0E0E0), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (filledLetterIdx != null) letterSlots[filledLetterIdx].toString() else "",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val scrambledIndices = remember(item) { letterSlots.indices.shuffled() }
            FlowRowSimple {
                scrambledIndices.forEach { idx ->
                    val used = idx in picked
                    Card(
                        modifier = Modifier.padding(4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = if (used) Color(0xFFEEEEEE) else Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        TextButton(
                            enabled = !used && !revealAnswer,
                            onClick = { picked = picked + idx },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text(letterSlots[idx].toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (picked.isNotEmpty() && !revealAnswer) {
                TextButton(onClick = { picked = emptyList() }) {
                    Text("Clear")
                }
            }

            status?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, fontSize = 14.sp, color = if (it.startsWith("Correct")) Color(0xFF2E7D32) else Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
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

/** Minimal wrapping row so scrambled letter chips flow onto multiple lines on narrow screens. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowSimple(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        content()
    }
}
