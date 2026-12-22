package com.example.scoolday.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.SnakeItem
import com.example.scoolday.data.SnakeItemKind
import com.example.scoolday.data.randomSnakeItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val SNAKE_ROUTE = "numbersnake_game"
private const val GRID_COLS = 9
private const val GRID_ROWS = 11
private val CELL_SIZE = 30.dp
private const val START_MS = 650L
private const val MIN_MS = 320L
private const val MS_STEP_PER_LEVEL = 30L
private const val CATCHES_PER_LEVEL = 5
private const val ROUND_GOAL = 20
private const val MIN_SNAKE_LENGTH = 3
private const val BOMB_SHRINK = 2
private val START_BODY = listOf(5 to 3, 5 to 2, 5 to 1)

private enum class SnakeDirection(val dRow: Int, val dCol: Int) {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);

    fun isOppositeOf(other: SnakeDirection) = dRow == -other.dRow && dCol == -other.dCol
}

/**
 * Grade 1 "Number & Letter Snake": a classic arcade Snake where only ONE item -- a number,
 * a letter, an apple, or a diamond -- is ever on the board at a time. Catching it grows the
 * snake by one segment and immediately spawns the next item somewhere else; there's no fixed
 * order to follow, just catch whatever shows up. Every few good catches the snake speeds up
 * a little (a simple "level"), so the challenge ramps up gradually instead of all at once.
 *
 * A bomb occasionally shows up instead -- eating one flashes red, shrinks the snake by a
 * couple of segments (never below its starting length), and play continues right away. There
 * is no game-over state anywhere: running into a wall wraps the snake around to the opposite
 * edge, running into its own tail gently resets it back to its starting length/position, and
 * a bomb just costs a little size. On-screen arrow buttons (not swipe) are deliberate here --
 * a continuous drag gesture has been the source of bugs in a couple of the other new games,
 * and a snake's own moving body means there's no safe "resting" position to swipe from anyway.
 */
@Composable
fun SnakeGameScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    val roundSeed = remember { Random.nextInt() }
    val rnd = remember(roundSeed) { Random(roundSeed) }

    var snakeBody by remember(roundSeed) { mutableStateOf(START_BODY) }
    var direction by remember(roundSeed) { mutableStateOf(SnakeDirection.RIGHT) }
    var pendingDirection by remember(roundSeed) { mutableStateOf<SnakeDirection?>(null) }
    var currentItem by remember(roundSeed) {
        mutableStateOf(randomSnakeItem(GRID_COLS, GRID_ROWS, START_BODY.toSet(), rnd))
    }
    var catches by remember(roundSeed) { mutableStateOf(0) }
    var wrongFlashCell by remember(roundSeed) { mutableStateOf<Pair<Int, Int>?>(null) }
    var bumpedMessage by remember(roundSeed) { mutableStateOf(false) }
    var bombMessage by remember(roundSeed) { mutableStateOf(false) }
    var roundComplete by remember(roundSeed) { mutableStateOf(false) }

    val level = (catches / CATCHES_PER_LEVEL) + 1
    val tickMillis = (START_MS - (level - 1) * MS_STEP_PER_LEVEL).coerceAtLeast(MIN_MS)

    LaunchedEffect(roundSeed, session.soundEnabled) {
        if (session.soundEnabled) {
            app.speak(
                "Guide the snake with the arrows and catch whatever shows up on the board. Watch out for bombs!",
                session.voiceId,
            )
        }
    }

    LaunchedEffect(wrongFlashCell) {
        if (wrongFlashCell != null) {
            delay(350)
            wrongFlashCell = null
        }
    }

    LaunchedEffect(bumpedMessage) {
        if (bumpedMessage) {
            delay(1200)
            bumpedMessage = false
        }
    }

    LaunchedEffect(bombMessage) {
        if (bombMessage) {
            delay(700)
            bombMessage = false
        }
    }

    LaunchedEffect(roundSeed) {
        while (!roundComplete) {
            delay(tickMillis)

            val pending = pendingDirection
            if (pending != null && !pending.isOppositeOf(direction)) {
                direction = pending
            }
            pendingDirection = null

            val head = snakeBody.first()
            val newHead = Pair(
                (head.first + direction.dRow).mod(GRID_ROWS),
                (head.second + direction.dCol).mod(GRID_COLS),
            )

            if (newHead in snakeBody) {
                // Ran into its own tail -- gentle reset, not a game over. The current item
                // stays on the board and the catch count/level are untouched.
                bumpedMessage = true
                snakeBody = START_BODY
                direction = SnakeDirection.RIGHT
                pendingDirection = null
                continue
            }

            when {
                newHead == currentItem.cell && currentItem.kind == SnakeItemKind.BOMB -> {
                    // Boom -- visible flash, snake shrinks (never below its starting length),
                    // and play continues immediately with a fresh item.
                    bombMessage = true
                    val grown = listOf(newHead) + snakeBody
                    val targetLength = (grown.size - BOMB_SHRINK).coerceAtLeast(MIN_SNAKE_LENGTH)
                    snakeBody = grown.take(targetLength)
                    currentItem = randomSnakeItem(GRID_COLS, GRID_ROWS, snakeBody.toSet(), rnd)
                }
                newHead == currentItem.cell -> {
                    // A good catch -- grow by one segment, speed up a little every few
                    // catches, and spawn the next item right away.
                    snakeBody = listOf(newHead) + snakeBody
                    catches += 1
                    if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                    if (catches >= ROUND_GOAL) {
                        roundComplete = true
                    } else {
                        currentItem = randomSnakeItem(GRID_COLS, GRID_ROWS, snakeBody.toSet(), rnd)
                    }
                }
                else -> {
                    snakeBody = listOf(newHead) + snakeBody.dropLast(1)
                }
            }
        }
    }

    fun setDirection(newDirection: SnakeDirection) {
        pendingDirection = newDirection
    }

    fun finish() {
        navController.navigate("game_result/$SNAKE_ROUTE/$catches/${ROUND_GOAL}") {
            popUpTo(SNAKE_ROUTE) { inclusive = true }
        }
    }

    // One shared pulse animation for the current target -- simpler and safer than starting a
    // separate infinite animation per grid cell.
    val itemPulseTransition = rememberInfiniteTransition(label = "itemPulse")
    val itemPulse by itemPulseTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(500), repeatMode = RepeatMode.Reverse),
        label = "pulseScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFDCEDC8), Color(0xFF81C784)))
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("🐍 Number & Letter Snake", fontSize = 14.sp, color = Color(0xFF1B5E20), fontWeight = FontWeight.SemiBold)
            Text("Catch it, avoid the bombs!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Score: $catches / $ROUND_GOAL", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFD54F))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Level $level", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF33691E))
                    .padding(4.dp)
            ) {
                Column {
                    for (r in 0 until GRID_ROWS) {
                        Row {
                            for (c in 0 until GRID_COLS) {
                                val cell = r to c
                                val isHead = snakeBody.firstOrNull() == cell
                                val isBody = !isHead && cell in snakeBody
                                val isItemHere = currentItem.cell == cell
                                val isBomb = isItemHere && currentItem.kind == SnakeItemKind.BOMB
                                val isWrongFlash = cell == wrongFlashCell

                                // Empty cells stay fully transparent (no checkerboard) -- only
                                // the snake and the current item are drawn, so the board reads
                                // as blank space rather than a grid of squares.
                                val bg = when {
                                    isHead && bombMessage && isBomb -> Color(0xFFFF7043)
                                    isHead -> Color(0xFF1B5E20)
                                    isBody -> Color(0xFF43A047)
                                    isWrongFlash -> Color(0xFFEF5350)
                                    isBomb -> Color(0xFFFFCDD2)
                                    isItemHere -> Color(0xFFFFD54F)
                                    else -> Color.Transparent
                                }
                                val shape = if (isHead) RoundedCornerShape(50) else RoundedCornerShape(6.dp)

                                val pulse = if (isItemHere) itemPulse else 1f

                                Box(
                                    modifier = Modifier
                                        .size(CELL_SIZE)
                                        .padding(1.dp)
                                        .background(bg, shape = shape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isHead) {
                                        // Two eye dots placed toward whichever edge the snake is
                                        // currently heading, so the head visibly "looks" that way.
                                        val (eye1, eye2) = when (direction) {
                                            SnakeDirection.UP -> Alignment.TopStart to Alignment.TopEnd
                                            SnakeDirection.DOWN -> Alignment.BottomStart to Alignment.BottomEnd
                                            SnakeDirection.LEFT -> Alignment.TopStart to Alignment.BottomStart
                                            SnakeDirection.RIGHT -> Alignment.TopEnd to Alignment.BottomEnd
                                        }
                                        Box(modifier = Modifier.matchParentSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .align(eye1)
                                                    .padding(4.dp)
                                                    .size(6.dp)
                                                    .background(Color.White, CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(eye2)
                                                    .padding(4.dp)
                                                    .size(6.dp)
                                                    .background(Color.White, CircleShape)
                                            )
                                        }
                                    } else if (isItemHere) {
                                        Text(
                                            currentItem.label,
                                            fontSize = (13 * pulse).sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isBomb) Color(0xFFB71C1C) else Color(0xFF5D4037),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            when {
                bombMessage -> Text("💥 Boom! The snake shrank a bit -- keep going!", fontSize = 13.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Medium)
                bumpedMessage -> Text("Oops! Bumped your tail -- try again! 🙂", fontSize = 13.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Medium)
                else -> Text("Length: ${snakeBody.size}", fontSize = 13.sp, color = Color(0xFF1B5E20), fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // D-pad: plain tap buttons rather than swipe, so there's no continuous drag
            // gesture competing with anything else on screen for the touch.
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SnakeDirectionButton(Icons.Default.KeyboardArrowUp, "Up") { setDirection(SnakeDirection.UP) }
                Row(horizontalArrangement = Arrangement.spacedBy(64.dp)) {
                    SnakeDirectionButton(Icons.Default.KeyboardArrowLeft, "Left") { setDirection(SnakeDirection.LEFT) }
                    SnakeDirectionButton(Icons.Default.KeyboardArrowRight, "Right") { setDirection(SnakeDirection.RIGHT) }
                }
                SnakeDirectionButton(Icons.Default.KeyboardArrowDown, "Down") { setDirection(SnakeDirection.DOWN) }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Back", color = Color(0xFF1B5E20))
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

        if (roundComplete) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.padding(32.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🎉", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Great catching! You reached level $level!", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { finish() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("See Results", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnakeDirectionButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(60.dp)
            .clip(CircleShape)
            .background(Color(0xFF2E7D32))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(34.dp))
    }
}
