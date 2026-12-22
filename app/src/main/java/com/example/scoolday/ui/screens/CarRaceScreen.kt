package com.example.scoolday.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.R
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val SESSION_MS = 30_000L
private const val START_LIVES = 3
private const val TRACK_HEIGHT_DP = 400
private const val CAR_SIZE_DP = 56
private const val ITEM_SIZE_DP = 44
private const val COIN_XP = 2

private enum class ItemType { COIN, OBSTACLE }

/** A single falling coin/obstacle. [y] is its own observable state so only that item's
 *  icon recomposes as it falls, instead of the whole track redrawing every frame. */
private class FallingItem(val id: Int, val lane: Int, val type: ItemType) {
    var y by mutableFloatStateOf(-ITEM_SIZE_DP.toFloat())
}

/**
 * How hard the race is, scaled to the student's grade: older grades get more lanes to
 * watch, faster falling traffic, a shorter spawn gap, and a higher share of obstacles vs
 * coins, so the bonus game stays a fun challenge instead of trivial once a student has
 * outgrown the KG/Grade 1 pace it was originally tuned for.
 */
private data class RaceDifficulty(
    val label: String,
    val lanes: Int,
    val fallSpeedDpPerMs: Float,
    val spawnIntervalMs: Long,
    val obstaclePercent: Int,
    val carTint: Color,
    val carAccent: Color
)

private fun difficultyFor(grade: Grade?): RaceDifficulty = when (grade) {
    null, Grade.KG, Grade.G1 ->
        RaceDifficulty("Rookie Track", lanes = 3, fallSpeedDpPerMs = 0.16f, spawnIntervalMs = 640L, obstaclePercent = 22, carTint = Color(0xFFE53935), carAccent = Color(0xFFFFCDD2))
    Grade.G2, Grade.G3 ->
        RaceDifficulty("Junior Track", lanes = 3, fallSpeedDpPerMs = 0.195f, spawnIntervalMs = 560L, obstaclePercent = 30, carTint = Color(0xFF1E88E5), carAccent = Color(0xFFBBDEFB))
    Grade.G4, Grade.G5, Grade.G6 ->
        RaceDifficulty("Pro Track", lanes = 4, fallSpeedDpPerMs = 0.235f, spawnIntervalMs = 480L, obstaclePercent = 38, carTint = Color(0xFF8E24AA), carAccent = Color(0xFFE1BEE7))
    else ->
        RaceDifficulty("Expert Track", lanes = 4, fallSpeedDpPerMs = 0.275f, spawnIntervalMs = 400L, obstaclePercent = 47, carTint = Color(0xFF212121), carAccent = Color(0xFFFFD54F))
}

/**
 * Bonus arcade mini-game: steer a car between lanes with the left/right buttons, collect
 * falling coins for bonus XP, and dodge obstacles for 30 seconds. Difficulty (lane count,
 * traffic speed/density) scales up with the student's grade so it stays challenging as
 * they progress. Unlike the quiz-style games this is real-time, so it deliberately skips
 * per-item voice-over (it would spam over itself) and only speaks a start prompt and the
 * wrap-up; coin pickups and crashes instead get short synthesized sound effects.
 */
@Composable
fun CarRaceScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    // Bumping attemptId forces every remember{} below back to its initial value, which is
    // the simplest way to give "Play Again" a fully clean run.
    var attemptId by remember { mutableIntStateOf(0) }

    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    val crashSoundId = remember { soundPool.load(context, R.raw.crash, 1) }
    DisposableEffect(Unit) {
        onDispose { soundPool.release() }
    }

    val difficulty = remember(session.grade) { difficultyFor(session.grade) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        key(attemptId) {
            CarRaceRound(
                app = app,
                soundEnabled = session.soundEnabled,
                voiceId = session.voiceId,
                difficulty = difficulty,
                onCoinCollected = { if (session.soundEnabled) soundPool.play(coinSoundId, 0.9f, 0.9f, 1, 0, 1f) },
                onObstacleHit = { if (session.soundEnabled) soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f) },
                onPlayAgain = { attemptId++ },
                onBackToMenu = { navController.popBackStack() }
            )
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
private fun CarRaceRound(
    app: sCoolDayApplication,
    soundEnabled: Boolean,
    voiceId: String?,
    difficulty: RaceDifficulty,
    onCoinCollected: () -> Unit,
    onObstacleHit: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val lanes = difficulty.lanes
    var carLane by remember { mutableIntStateOf(lanes / 2) }
    var lives by remember { mutableIntStateOf(START_LIVES) }
    var coinsCollected by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableLongStateOf(SESSION_MS) }
    var running by remember { mutableStateOf(true) }
    var xpAwarded by remember { mutableStateOf(false) }
    val items = remember { mutableStateListOf<FallingItem>() }
    var nextId by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (soundEnabled) app.speak("Collect the coins and dodge the obstacles! Good luck on the ${difficulty.label}.", voiceId)
    }

    LaunchedEffect(Unit) {
        var elapsed = 0L
        var sinceSpawn = 0L
        val hitZoneStart = (TRACK_HEIGHT_DP - CAR_SIZE_DP - 12).toFloat()
        val hitZoneEnd = (TRACK_HEIGHT_DP - CAR_SIZE_DP + 20).toFloat()
        val fallSpeedPerFrame = difficulty.fallSpeedDpPerMs * 16f

        while (isActive && elapsed < SESSION_MS && lives > 0) {
            kotlinx.coroutines.delay(16)
            elapsed += 16
            timeLeftMs = (SESSION_MS - elapsed).coerceAtLeast(0)

            sinceSpawn += 16
            if (sinceSpawn >= difficulty.spawnIntervalMs) {
                sinceSpawn = 0
                val type = if (Random.nextInt(100) < difficulty.obstaclePercent) ItemType.OBSTACLE else ItemType.COIN
                items.add(FallingItem(nextId++, Random.nextInt(lanes), type))
            }

            val toRemove = mutableListOf<FallingItem>()
            for (item in items) {
                item.y += fallSpeedPerFrame
                if (item.y in hitZoneStart..hitZoneEnd && item.lane == carLane) {
                    if (item.type == ItemType.COIN) {
                        coinsCollected++
                        onCoinCollected()
                    } else {
                        lives--
                        onObstacleHit()
                    }
                    toRemove.add(item)
                } else if (item.y > TRACK_HEIGHT_DP) {
                    toRemove.add(item)
                }
            }
            if (toRemove.isNotEmpty()) items.removeAll(toRemove)
        }
        running = false
    }

    LaunchedEffect(running) {
        if (!running && !xpAwarded) {
            xpAwarded = true
            app.sessionManager.addXp(coinsCollected * COIN_XP)
            app.sessionManager.recordGameTypeCompleted("carrace_game")
            if (soundEnabled) {
                val line = if (coinsCollected > 0) "Great driving! You collected $coinsCollected coins." else "Nice try! Let's collect some coins next time."
                app.speak(line, voiceId)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        Text("Car Race 🏎️", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
        Text(difficulty.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = difficulty.carTint)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(START_LIVES) { i ->
                    Icon(
                        imageVector = if (i < lives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text("🪙 $coinsCollected", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("⏱️ ${(timeLeftMs / 1000) + 1}s", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(TRACK_HEIGHT_DP.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp))
        ) {
            val laneWidth = maxWidth / lanes

            // Lane dividers
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(lanes - 1) {
                    Spacer(modifier = Modifier.width(laneWidth))
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(2.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
            }

            items.forEach { item ->
                val x = laneWidth * item.lane + (laneWidth - ITEM_SIZE_DP.dp) / 2
                Box(
                    modifier = Modifier
                        .offset(x = x, y = item.y.dp)
                        .size(ITEM_SIZE_DP.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (item.type == ItemType.COIN) "🪙" else "🪨", fontSize = 30.sp)
                }
            }

            val carTargetX = laneWidth * carLane + (laneWidth - CAR_SIZE_DP.dp) / 2
            val carX by animateDpAsState(targetValue = carTargetX, animationSpec = tween(150), label = "carX")
            RacingCar(
                tint = difficulty.carTint,
                accent = difficulty.carAccent,
                modifier = Modifier
                    .offset(x = carX, y = (TRACK_HEIGHT_DP - CAR_SIZE_DP).dp)
                    .size(CAR_SIZE_DP.dp)
            )

            if (!running) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (lives <= 0) "Out of lives!" else "Time's up!",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "You collected $coinsCollected coins",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "+${coinsCollected * COIN_XP} XP",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onPlayAgain,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Play Again")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onBackToMenu,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Back to Menu")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            FilledIconButton(
                onClick = { if (running) carLane = (carLane - 1).coerceAtLeast(0) },
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                enabled = running
            ) {
                Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Move left", modifier = Modifier.size(28.dp))
            }
            FilledIconButton(
                onClick = { if (running) carLane = (carLane + 1).coerceAtMost(lanes - 1) },
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                enabled = running
            ) {
                Icon(Icons.Default.ArrowForwardIos, contentDescription = "Move right", modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onBackToMenu) {
            Text("Back to Menu")
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * A simple top-down racecar drawn with Canvas instead of an emoji, so it always renders
 * consistently and -- unlike the sideways-leaning car emoji -- clearly faces forward (nose
 * pointing up, toward the oncoming traffic falling down the track): windshield and
 * headlights up top, wheels on all four corners, taillights at the rear. Tinted per
 * difficulty tier so the car's look changes as the grade-based challenge ramps up.
 */
@Composable
private fun RacingCar(tint: Color, accent: Color, modifier: Modifier = Modifier) {
    val wheelColor = Color(0xFF1A1A1A)
    val glassColor = Color(0xFF263238).copy(alpha = 0.85f)
    val headlightColor = Color(0xFFFFF59D)
    val taillightColor = Color(0xFFEF5350)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyLeft = w * 0.14f
        val bodyWidth = w * 0.72f
        val bodyTop = h * 0.04f
        val bodyHeight = h * 0.92f

        // Wheels (drawn first so the body overlaps their inner edge, like they're
        // tucked into the wheel wells).
        val wheelWidth = w * 0.14f
        val wheelHeight = h * 0.24f
        listOf(
            Offset(bodyLeft - wheelWidth * 0.55f, h * 0.10f),
            Offset(bodyLeft + bodyWidth - wheelWidth * 0.45f, h * 0.10f),
            Offset(bodyLeft - wheelWidth * 0.55f, h * 0.66f),
            Offset(bodyLeft + bodyWidth - wheelWidth * 0.45f, h * 0.66f)
        ).forEach { pos ->
            drawRoundRect(
                color = wheelColor,
                topLeft = pos,
                size = Size(wheelWidth, wheelHeight),
                cornerRadius = CornerRadius(wheelWidth * 0.35f, wheelWidth * 0.35f),
                style = Fill
            )
        }

        // Main body.
        drawRoundRect(
            color = tint,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(bodyWidth * 0.32f, bodyWidth * 0.32f),
            style = Fill
        )

        // Nose taper highlight so the front reads as narrower/aerodynamic.
        drawRoundRect(
            color = accent.copy(alpha = 0.55f),
            topLeft = Offset(bodyLeft + bodyWidth * 0.28f, bodyTop),
            size = Size(bodyWidth * 0.44f, bodyHeight * 0.16f),
            cornerRadius = CornerRadius(bodyWidth * 0.2f, bodyWidth * 0.2f),
            style = Fill
        )

        // Windshield, set back from the nose -- the clearest "which way is forward" cue.
        drawRoundRect(
            color = glassColor,
            topLeft = Offset(bodyLeft + bodyWidth * 0.16f, bodyTop + bodyHeight * 0.20f),
            size = Size(bodyWidth * 0.68f, bodyHeight * 0.22f),
            cornerRadius = CornerRadius(bodyWidth * 0.16f, bodyWidth * 0.16f),
            style = Fill
        )

        // Racing stripe down the spine.
        drawRoundRect(
            color = accent,
            topLeft = Offset(bodyLeft + bodyWidth * 0.46f, bodyTop + bodyHeight * 0.05f),
            size = Size(bodyWidth * 0.08f, bodyHeight * 0.9f),
            cornerRadius = CornerRadius(bodyWidth * 0.04f, bodyWidth * 0.04f),
            style = Fill
        )

        // Headlights at the front (top).
        val headlightRadius = bodyWidth * 0.09f
        drawCircle(color = headlightColor, radius = headlightRadius, center = Offset(bodyLeft + bodyWidth * 0.18f, bodyTop + bodyHeight * 0.07f))
        drawCircle(color = headlightColor, radius = headlightRadius, center = Offset(bodyLeft + bodyWidth * 0.82f, bodyTop + bodyHeight * 0.07f))

        // Taillights at the rear (bottom).
        val taillightRadius = bodyWidth * 0.075f
        drawCircle(color = taillightColor, radius = taillightRadius, center = Offset(bodyLeft + bodyWidth * 0.2f, bodyTop + bodyHeight * 0.94f))
        drawCircle(color = taillightColor, radius = taillightRadius, center = Offset(bodyLeft + bodyWidth * 0.8f, bodyTop + bodyHeight * 0.94f))

        // Rear spoiler.
        drawRoundRect(
            color = wheelColor,
            topLeft = Offset(bodyLeft + bodyWidth * 0.08f, bodyTop + bodyHeight * 0.86f),
            size = Size(bodyWidth * 0.84f, bodyHeight * 0.05f),
            cornerRadius = CornerRadius(bodyWidth * 0.02f, bodyWidth * 0.02f),
            style = Fill
        )
    }
}
