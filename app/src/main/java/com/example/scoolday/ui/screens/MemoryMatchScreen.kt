package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.scoolday.data.MatchingSet
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Subject
import com.example.scoolday.data.pickMatchingSet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MemoryCard(val id: Int, val pairKey: String, val text: String)

private const val PREVIEW_SECONDS = 5

/**
 * Card-flip memory game: every card is shown face-up for a few seconds at the start so
 * the student can memorize where things are, then all cards flip face-down together and
 * play begins -- tap two face-down cards, they flip face-up; if they're a matching
 * left/right pair they stay revealed, otherwise they flip back after a short beat.
 * Reuses the same MatchingSet/MatchPair content QuestionBank already has for each
 * grade/subject (the same pairs "Match the Pairs" uses) so this ties directly into that
 * subject's own topic instead of being generic trivia. The whole grid is sized to fit
 * the screen without scrolling (up to 10 cards / 5 pairs per set).
 */
@Composable
fun MemoryMatchScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }
    val gameRoute = "memorymatch_game_${subject.name}"

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val gameKey = "memorymatch_${grade.name}_${subject.name}"
    var matchingSetState by remember(grade, subject) { mutableStateOf<MatchingSet?>(null) }
    var loaded by remember(grade, subject) { mutableStateOf(false) }

    LaunchedEffect(grade, subject) {
        val pool = QuestionBank.matchingSets(grade, subject)
        val lastShown = app.sessionManager.lastShown(gameKey)
        val chosen = pickMatchingSet(pool, lastShown)
        if (chosen != null) {
            app.sessionManager.saveShown(gameKey, setOf(chosen.id))
        }
        matchingSetState = chosen
        loaded = true
    }

    if (!loaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val matchingSet = matchingSetState
    if (matchingSet == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No memory match game available yet for this subject.")
        }
        return
    }

    val pairs = matchingSet.pairs
    val cards = remember(matchingSet) {
        val list = mutableListOf<MemoryCard>()
        pairs.forEachIndexed { i, pair ->
            list.add(MemoryCard(id = i * 2, pairKey = "pair$i", text = pair.left))
            list.add(MemoryCard(id = i * 2 + 1, pairKey = "pair$i", text = pair.right))
        }
        list.shuffled()
    }
    val columns = if (cards.size > 8) 4 else 3

    var flippedIds by remember(matchingSet) { mutableStateOf(setOf<Int>()) }
    var matchedIds by remember(matchingSet) { mutableStateOf(setOf<Int>()) }
    var mistakes by remember(matchingSet) { mutableIntStateOf(0) }
    var busy by remember(matchingSet) { mutableStateOf(false) }
    var previewing by remember(matchingSet) { mutableStateOf(true) }
    var previewSecondsLeft by remember(matchingSet) { mutableIntStateOf(PREVIEW_SECONDS) }

    val total = pairs.size
    val allMatched = matchedIds.size == cards.size

    // Show every card face-up first so the student can memorize the layout, counting down
    // out loud, then flip everything face-down together before play starts.
    LaunchedEffect(matchingSet) {
        previewing = true
        if (session.soundEnabled) app.speak("${matchingSet.topic}. Memorize the cards!", session.voiceId)
        for (t in PREVIEW_SECONDS downTo 1) {
            previewSecondsLeft = t
            delay(1000)
        }
        previewing = false
        if (session.soundEnabled) app.speak("Go! Flip two cards to find a match.", session.voiceId)
    }

    fun finish() {
        val correct = (total - mistakes).coerceAtLeast(0)
        navController.navigate("game_result/$gameRoute/$correct/$total") {
            popUpTo(gameRoute) { inclusive = true }
        }
    }

    fun onCardTap(card: MemoryCard) {
        if (previewing || busy || card.id in matchedIds || card.id in flippedIds) return
        val newFlipped = flippedIds + card.id
        flippedIds = newFlipped
        if (newFlipped.size == 2) {
            busy = true
            val flippedCards = cards.filter { it.id in newFlipped }
            val a = flippedCards[0]
            val b = flippedCards[1]
            scope.launch {
                delay(600)
                if (a.pairKey == b.pairKey) {
                    matchedIds = matchedIds + a.id + b.id
                    if (session.soundEnabled) app.speak("Great match!", session.voiceId)
                } else {
                    mistakes++
                    if (session.soundEnabled) app.speak("Not a match. Try again!", session.voiceId)
                }
                flippedIds = emptySet()
                busy = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(matchingSet.topic, fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center, maxLines = 1)
            Text(
                text = when {
                    previewing -> "Memorize! Cards flip in $previewSecondsLeft..."
                    else -> "Flip two cards to find a match"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (previewing) Color(0xFFD84315) else Color.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                userScrollEnabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(cards) { card ->
                    val faceUp = previewing || card.id in flippedIds || card.id in matchedIds
                    val matched = card.id in matchedIds
                    Card(
                        modifier = Modifier.aspectRatio(0.8f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                matched -> Color(0xFFC8E6C9)
                                faceUp -> Color(0xFFBBDEFB)
                                else -> Color(0xFF7E57C2)
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        TextButton(
                            onClick = { onCardTap(card) },
                            enabled = !matched && !busy && !previewing,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (faceUp) {
                                Text(card.text, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF333333), textAlign = TextAlign.Center, maxLines = 3)
                            } else {
                                Text("❓", fontSize = 20.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Matched: ${matchedIds.size / 2} / $total   •   Mistakes: $mistakes", fontSize = 13.sp, color = Color.Gray)

            if (allMatched) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { finish() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("See Results", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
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
