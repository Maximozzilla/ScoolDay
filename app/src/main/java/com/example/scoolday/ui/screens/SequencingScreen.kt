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
import com.example.scoolday.data.TimelineSet
import com.example.scoolday.data.sequencingPool
import kotlinx.coroutines.launch

private const val SEQUENCING_GAME_ROUTE = "sequencing_game"

/**
 * Everyday/science process ordering, e.g. "Life Cycle of a Butterfly" or "The Water Cycle"
 * (see sequencingPool) -- tap the shuffled steps back into the order they happen. This is
 * TimelineOrderScreen's exact engine (built for History's date-ordering game) pointed at a
 * general-knowledge process pool instead, and -- like Flag Match -- not grade-filtered,
 * since ordering a familiar process doesn't need grade-scaled reading difficulty.
 */
@Composable
fun SequencingScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var setState by remember { mutableStateOf<TimelineSet?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val gameKey = "sequencing_all"
        val lastShown = app.sessionManager.lastShown(gameKey)
        val fresh = sequencingPool.filter { it.id !in lastShown }
        val chosen = (fresh.ifEmpty { sequencingPool }).randomOrNull()
        if (chosen != null) app.sessionManager.saveShown(gameKey, setOf(chosen.id))
        setState = chosen
        loaded = true
    }

    if (!loaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val timelineSet = setState
    if (timelineSet == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No sequencing puzzle available yet.")
        }
        return
    }

    val correctOrder = timelineSet.eventsInOrder
    val shuffledEvents = remember(timelineSet) { correctOrder.shuffled() }
    var placed by remember(timelineSet) { mutableStateOf(listOf<String>()) }
    val allPlaced = placed.size == correctOrder.size

    LaunchedEffect(timelineSet, session.soundEnabled) {
        if (session.soundEnabled) app.speak("${timelineSet.topic}. Tap the steps in the order they happen.", session.voiceId)
    }

    fun finish() {
        val correct = placed.indices.count { placed[it] == correctOrder[it] }
        navController.navigate("game_result/$SEQUENCING_GAME_ROUTE/$correct/${correctOrder.size}") {
            popUpTo(SEQUENCING_GAME_ROUTE) { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Sequencing Puzzle", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(timelineSet.topic, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Tap the steps in the order they happen", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                correctOrder.indices.forEach { i ->
                    val stepHere = placed.getOrNull(i)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Text("${i + 1}.", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = if (stepHere != null) Color(0xFFBBDEFB) else Color(0xFFEEEEEE))
                        ) {
                            Text(
                                stepHere ?: "",
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp),
                                minLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                shuffledEvents.filter { it !in placed }.forEach { step ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        TextButton(
                            onClick = { placed = placed + step },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(step, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            if (placed.isNotEmpty() && !allPlaced) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { placed = placed.dropLast(1) }) {
                    Text("Undo last")
                }
            }

            if (allPlaced) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { finish() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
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
