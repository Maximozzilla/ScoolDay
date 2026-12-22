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
import com.example.scoolday.data.contentGrade
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.MatchingSet
import com.example.scoolday.data.diagramLabelPool
import com.example.scoolday.data.climateMatchPool
import com.example.scoolday.data.pickMatchingSet

/**
 * Same tap-to-match interaction as MatchingGameScreen, but driven by a caller-supplied
 * pool + gameKey/gameRoute instead of QuestionBank -- powers the newer dedicated matching
 * mini-games (Diagram Label, Climate Match) which have their own small curated pools
 * rather than being mixed into the subject-wide "Match the Pairs" content.
 */
@Composable
fun PairMatchScreen(navController: NavController, gameKey: String, gameRoute: String, title: String, pool: List<MatchingSet>) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var matchingSetState by remember(gameKey) { mutableStateOf<MatchingSet?>(null) }
    var loaded by remember(gameKey) { mutableStateOf(false) }

    LaunchedEffect(gameKey, pool) {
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
            Text("No matching game available yet for this grade.")
        }
        return
    }

    val pairs = matchingSet.pairs
    val leftItems = remember(matchingSet) { pairs.map { it.left }.shuffled() }
    val rightItems = remember(matchingSet) { pairs.map { it.right }.shuffled() }
    val correctRightFor = remember(matchingSet) { pairs.associate { it.left to it.right } }

    var selectedLeft by remember { mutableStateOf<String?>(null) }
    var matchedLefts by remember { mutableStateOf(setOf<String>()) }
    var mistakes by remember { mutableIntStateOf(0) }
    var wrongFlash by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(wrongFlash) {
        if (wrongFlash != null) {
            delay(500)
            wrongFlash = null
        }
    }

    val total = pairs.size
    val allMatched = matchedLefts.size == total

    LaunchedEffect(matchingSet, session.soundEnabled) {
        if (session.soundEnabled) app.speak("${matchingSet.topic}. Tap a card, then tap its match.", session.voiceId)
    }

    fun finish() {
        val correct = (total - mistakes).coerceAtLeast(0)
        navController.navigate("game_result/$gameRoute/$correct/$total") {
            popUpTo(gameRoute) { inclusive = true }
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
            Text(title, fontSize = 14.sp, color = Color.Gray)
            Text(matchingSet.topic, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Tap a card, then tap its match", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    leftItems.forEach { left ->
                        val isMatched = left in matchedLefts
                        val isSelected = selectedLeft == left
                        PairMatchCard(
                            text = left,
                            matched = isMatched,
                            selected = isSelected,
                            wrong = false,
                            enabled = !isMatched,
                            onClick = { selectedLeft = if (isSelected) null else left }
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    rightItems.forEach { right ->
                        val isMatched = matchedLefts.any { correctRightFor[it] == right }
                        val isWrongFlash = wrongFlash == right
                        PairMatchCard(
                            text = right,
                            matched = isMatched,
                            selected = false,
                            wrong = isWrongFlash,
                            enabled = !isMatched,
                            onClick = {
                                val left = selectedLeft
                                if (left != null && !isMatched) {
                                    if (correctRightFor[left] == right) {
                                        matchedLefts = matchedLefts + left
                                        selectedLeft = null
                                        if (session.soundEnabled) app.speak("Great match!", session.voiceId)
                                    } else {
                                        mistakes++
                                        wrongFlash = right
                                        selectedLeft = null
                                        if (session.soundEnabled) app.speak("Not a match. Try again!", session.voiceId)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Matched: ${matchedLefts.size} / $total   •   Mistakes: $mistakes", fontSize = 14.sp, color = Color.Gray)

            if (allMatched) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { finish() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("See Results", fontSize = 18.sp)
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

@Composable
private fun PairMatchCard(text: String, matched: Boolean, selected: Boolean, wrong: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val color = when {
        matched -> Color(0xFFC8E6C9)
        wrong -> Color(0xFFFFCDD2)
        selected -> Color(0xFFBBDEFB)
        else -> Color.White
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF333333), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DiagramLabelScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = session.grade ?: com.example.scoolday.data.Grade.G6
    val pool = remember(grade) { diagramLabelPool.filter { it.grade == grade.contentGrade() } }
    PairMatchScreen(navController, "diagramlabel_${grade.name}", "diagramlabel_game", "Diagram Label", pool)
}

@Composable
fun ClimateMatchScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = session.grade ?: com.example.scoolday.data.Grade.G7
    val pool = remember(grade) { climateMatchPool.filter { it.grade == grade.contentGrade() } }
    PairMatchScreen(navController, "climatematch_${grade.name}", "climatematch_game", "Climate Match", pool)
}
