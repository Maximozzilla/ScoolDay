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
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.TimelineSet
import com.example.scoolday.data.timelineOrderPool
import kotlinx.coroutines.launch

private const val TIMELINE_GAME_ROUTE = "timelineorder_game"

/**
 * Tap shuffled historical events, in the order the student believes they happened, to
 * build a timeline. One set per round (like PairMatchScreen), scored by how many events
 * land in the correct position once all are placed, then routed to the shared
 * GameResultScreen.
 */
@Composable
fun TimelineOrderScreen(navController: NavController) {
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

    val gameKey = "timeline_${grade.name}"
    var setState by remember(grade) { mutableStateOf<TimelineSet?>(null) }
    var loaded by remember(grade) { mutableStateOf(false) }

    LaunchedEffect(grade) {
        val pool = timelineOrderPool.filter { it.grade == grade.contentGrade() }
        val lastShown = app.sessionManager.lastShown(gameKey)
        val fresh = pool.filter { it.id !in lastShown }
        val chosen = (fresh.ifEmpty { pool }).randomOrNull()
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
            Text("No timeline available yet for this grade.")
        }
        return
    }

    val correctOrder = timelineSet.eventsInOrder
    val shuffledEvents = remember(timelineSet) { correctOrder.shuffled() }
    var placed by remember(timelineSet) { mutableStateOf(listOf<String>()) }
    val allPlaced = placed.size == correctOrder.size

    LaunchedEffect(timelineSet, session.soundEnabled) {
        if (session.soundEnabled) app.speak("${timelineSet.topic}. Tap the events in the order they happened.", session.voiceId)
    }

    fun finish() {
        val correct = placed.indices.count { placed[it] == correctOrder[it] }
        navController.navigate("game_result/$TIMELINE_GAME_ROUTE/$correct/${correctOrder.size}") {
            popUpTo(TIMELINE_GAME_ROUTE) { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Timeline Order", fontSize = 14.sp, color = Color.Gray)
            Text(timelineSet.topic, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Tap events in the order they happened", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                correctOrder.indices.forEach { i ->
                    val eventHere = placed.getOrNull(i)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Text("${i + 1}.", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = if (eventHere != null) Color(0xFFBBDEFB) else Color(0xFFEEEEEE))
                        ) {
                            Text(
                                eventHere ?: "",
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
                shuffledEvents.filter { it !in placed }.forEach { ev ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        TextButton(
                            onClick = { placed = placed + ev },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(ev, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
