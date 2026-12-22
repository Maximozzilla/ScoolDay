package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val TILE_COLORS = listOf(
    Color(0xFFEF5350),
    Color(0xFF42A5F5),
    Color(0xFFFFCA28),
    Color(0xFF66BB6A)
)
private const val GAME_ROUTE = "simonsays_game"

/**
 * Classic "Simon Says" pattern-repeat game: the app lights up a growing sequence of
 * colored tiles, the student taps them back in the same order. No text/reading content
 * at all -- it's a pure visual sequence-memory skill, which is why it works equally well
 * for a KG student and a Grade 10 student without any grade-specific pool. Score = the
 * longest sequence correctly repeated, reported to GameResultScreen as correct/total so
 * XP scales with how far the student got.
 */
@Composable
fun SimonSaysScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var playerIndex by remember { mutableIntStateOf(0) }
    var litTile by remember { mutableStateOf<Int?>(null) }
    var showingSequence by remember { mutableStateOf(true) }
    var level by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }
    var inputEnabled by remember { mutableStateOf(false) }

    fun startGame() {
        sequence = listOf(Random.nextInt(4))
        level = 1
        playerIndex = 0
        gameOver = false
        showingSequence = true
    }

    LaunchedEffect(Unit) { startGame() }

    LaunchedEffect(sequence, showingSequence) {
        if (showingSequence && sequence.isNotEmpty()) {
            inputEnabled = false
            delay(500)
            for (tile in sequence) {
                litTile = tile
                delay(450)
                litTile = null
                delay(200)
            }
            showingSequence = false
            inputEnabled = true
        }
    }

    fun finish() {
        val best = (level - 1).coerceAtLeast(0)
        val total = best.coerceAtLeast(1)
        navController.navigate("game_result/$GAME_ROUTE/$best/$total") {
            popUpTo(GAME_ROUTE) { inclusive = true }
        }
    }

    fun onTileTap(tileIndex: Int) {
        if (!inputEnabled || gameOver) return
        if (sequence[playerIndex] == tileIndex) {
            litTile = tileIndex
            scope.launch {
                delay(200)
                litTile = null
            }
            if (playerIndex == sequence.lastIndex) {
                inputEnabled = false
                level++
                playerIndex = 0
                scope.launch {
                    delay(500)
                    sequence = sequence + Random.nextInt(4)
                    showingSequence = true
                }
            } else {
                playerIndex++
            }
        } else {
            inputEnabled = false
            gameOver = true
            if (session.soundEnabled) app.speak("Oops! You reached level $level.", session.voiceId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text("🎵 Simon Says", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            text = when {
                gameOver -> "Game over -- you reached level $level!"
                showingSequence -> "Watch the pattern..."
                else -> "Your turn! Repeat it"
            },
            fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (row in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (col in 0..1) {
                        val tileIndex = row * 2 + col
                        val baseColor = TILE_COLORS[tileIndex]
                        val isLit = litTile == tileIndex
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLit) baseColor else baseColor.copy(alpha = 0.45f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isLit) 8.dp else 2.dp)
                        ) {
                            TextButton(
                                onClick = { onTileTap(tileIndex) },
                                enabled = inputEnabled && !gameOver,
                                modifier = Modifier.fillMaxSize()
                            ) {}
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Level: $level", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(16.dp))
        if (gameOver) {
            Button(
                onClick = { finish() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("See Results", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { startGame() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Try Again", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
