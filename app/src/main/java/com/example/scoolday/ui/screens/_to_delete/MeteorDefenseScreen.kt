package com.example.scoolday.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.R
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.Question
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Subject
import com.example.scoolday.data.buildDeck
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val START_LIVES = 3
private const val ROUND_BUDGET_MS = 45_000L
private const val PLAY_AREA_HEIGHT_DP = 420
private const val ASTEROID_SIZE_DP = 92
private const val BASE_HEIGHT_DP = 56
private const val CORRECT_XP = 3

private data class MeteorDifficulty(
    val label: String,
    val fallSpeedDpPerMs: Float,
    val baseTint: Color,
    val baseAccent: Color
)

private fun difficultyFor(grade: Grade?): MeteorDifficulty = when (grade) {
    Grade.G6 -> MeteorDifficulty(
        label = "Near-Base Watch",
        fallSpeedDpPerMs = 0.055f,
        baseTint = Color(0xFF2E7D32),
        baseAccent = Color(0xFFA5D6A7)
    )
    Grade.G7, Grade.G8 -> MeteorDifficulty(
        label = "Orbital Patrol",
        fallSpeedDpPerMs = 0.075f,
        baseTint = Color(0xFFEF6C00),
        baseAccent = Color(0xFFFFCC80)
    )
    Grade.G9, Grade.G10 -> MeteorDifficulty(
        label = "Deep Space Sentinel",
        fallSpeedDpPerMs = 0.1f,
        baseTint = Color(0xFFC62828),
        baseAccent = Color(0xFFEF9A9A)
    )
    else -> MeteorDifficulty(
        label = "Near-Base Watch",
        fallSpeedDpPerMs = 0.055f,
        baseTint = Color(0xFF2E7D32),
        baseAccent = Color(0xFFA5D6A7)
    )
}

private class FallingAsteroid(val id: Int, val lane: Int, val optionIndex: Int, val isCorrect: Boolean) {
    var y by mutableFloatStateOf(-ASTEROID_SIZE_DP.toFloat())
    var destroyed by mutableStateOf(false)
    var hitWrong by mutableStateOf(false)
}

/**
 * Meteor Defense is now reached from a specific subject's SubjectScreen (see the
 * "Meteor Defense" GameTypeButton there) instead of being a generic Grade 6-10 "Bonus"
 * tile that mixed every subject together -- so [subjectName] pins every question in the
 * round to that one subject, matching how Quiz Challenge / True or False already work.
 */
@Composable
fun MeteorDefenseScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    var attemptId by remember { mutableIntStateOf(0) }
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }

    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    val crashSoundId = remember { soundPool.load(context, R.raw.crash, 1) }
    DisposableEffect(Unit) { onDispose { soundPool.release() } }

    val grade = session.grade
    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val difficulty = remember(grade) { difficultyFor(grade) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        key(attemptId) {
            MeteorDefenseRound(
                app = app,
                grade = grade,
                subject = subject,
                soundEnabled = session.soundEnabled,
                voiceId = session.voiceId,
                difficulty = difficulty,
                onCorrectHit = { if (session.soundEnabled) soundPool.play(coinSoundId, 0.9f, 0.9f, 1, 0, 1f) },
                onWrongHit = { if (session.soundEnabled) soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f) },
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
private fun MeteorDefenseRound(
    app: sCoolDayApplication,
    grade: Grade,
    subject: Subject,
    soundEnabled: Boolean,
    voiceId: String?,
    difficulty: MeteorDifficulty,
    onCorrectHit: () -> Unit,
    onWrongHit: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var lives by remember { mutableIntStateOf(START_LIVES) }
    var score by remember { mutableIntStateOf(0) }
    var xpEarned by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var xpAwarded by remember { mutableStateOf(false) }
    var baseFlash by remember { mutableStateOf(false) }
    var nextAsteroidId by remember { mutableIntStateOf(0) }

    val gameKey = remember(grade, subject) { "meteor_${grade.name}_${subject.name}" }
    // The full deck for this round, drawn one question at a time via removeAt(0) below so
    // a round never repeats a question until the whole pool has cycled through once.
    val deck = remember(grade, subject) { mutableStateListOf<Question>() }
    val shownIds = remember(grade, subject) { mutableSetOf<String>() }
    var deckReady by remember { mutableStateOf(false) }

    LaunchedEffect(grade, subject) {
        val pool = QuestionBank.multipleChoice(grade, subject)
        val lastShown = app.sessionManager.lastShown(gameKey)
        deck.clear()
        deck.addAll(buildDeck(pool, { it.id }, lastShown))
        deckReady = true
    }

    var currentQuestion by remember { mutableStateOf<Question?>(null) }
    val asteroids = remember { mutableStateListOf<FallingAsteroid>() }

    fun loadNewQuestion() {
        if (deck.isEmpty()) {
            currentQuestion = null
            asteroids.clear()
            return
        }
        val q = deck.removeAt(0)
        shownIds.add(q.id)
        currentQuestion = q
        asteroids.clear()
        val lanes = (0..3).shuffled()
        for (i in 0 until 4) {
            asteroids.add(
                FallingAsteroid(
                    id = nextAsteroidId++,
                    lane = lanes[i],
                    optionIndex = i,
                    isCorrect = i == q.correctIndex
                )
            )
        }
    }

    // Kick off the very first question once the deck has loaded (fixes the earlier bug
    // where no asteroids ever appeared for the first question of a round).
    LaunchedEffect(deckReady) {
        if (deckReady && currentQuestion == null) {
            loadNewQuestion()
        }
    }

    // Speak the question when it changes.
    LaunchedEffect(currentQuestion, soundEnabled) {
        val q = currentQuestion
        if (q != null && soundEnabled) {
            app.speak(q.text, voiceId)
        }
    }

    // Game loop: advance falling asteroids.
    LaunchedEffect(running, deckReady) {
        if (!deckReady) return@LaunchedEffect
        var lastTime = System.currentTimeMillis()
        while (isActive && running) {
            kotlinx.coroutines.delay(16)
            val now = System.currentTimeMillis()
            val dt = now - lastTime
            lastTime = now
            elapsedMs += dt

            if (elapsedMs >= ROUND_BUDGET_MS) {
                running = false
                break
            }

            var forceAdvance = false
            for (asteroid in asteroids) {
                if (asteroid.destroyed) continue
                asteroid.y += difficulty.fallSpeedDpPerMs * dt
                if (asteroid.y >= PLAY_AREA_HEIGHT_DP - BASE_HEIGHT_DP - ASTEROID_SIZE_DP) {
                    if (asteroid.isCorrect) {
                        // Correct answer reached the base without being tapped: costs a life.
                        lives -= 1
                        baseFlash = true
                        onWrongHit()
                        if (soundEnabled) app.speakWrongFeedback(voiceId)
                        forceAdvance = true
                    }
                    asteroid.destroyed = true
                }
            }

            if (forceAdvance) {
                if (lives <= 0) {
                    running = false
                } else {
                    loadNewQuestion()
                    if (currentQuestion == null) running = false
                }
            }
        }
    }

    // Reset the flash indicator shortly after it triggers.
    LaunchedEffect(baseFlash) {
        if (baseFlash) {
            kotlinx.coroutines.delay(220)
            baseFlash = false
        }
    }

    LaunchedEffect(running) {
        if (!running) {
            app.sessionManager.saveShown(gameKey, shownIds.toSet())
            if (!xpAwarded) {
                xpAwarded = true
                if (xpEarned > 0) {
                    app.sessionManager.addXp(xpEarned)
                }
            }
        }
    }

    fun handleTap(asteroid: FallingAsteroid) {
        if (!running || asteroid.destroyed) return
        if (asteroid.isCorrect) {
            score += 1
            xpEarned += CORRECT_XP
            onCorrectHit()
            if (soundEnabled) app.speakCorrectFeedback(voiceId)
            asteroid.destroyed = true
            for (other in asteroids) other.destroyed = true
            loadNewQuestion()
            if (currentQuestion == null) {
                running = false
            }
        } else {
            lives -= 1
            asteroid.hitWrong = true
            asteroid.destroyed = true
            baseFlash = true
            onWrongHit()
            if (soundEnabled) app.speakWrongFeedback(voiceId)
            if (lives <= 0) {
                running = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Meteor Defense ☄️",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${subject.emoji} ${subject.label} • ${difficulty.label}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                for (i in 0 until START_LIVES) {
                    Icon(
                        imageVector = if (i < lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
            Text(
                text = "Score: $score  •  XP: $xpEarned",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val question = currentQuestion
        if (question != null && running) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = question.text,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(PLAY_AREA_HEIGHT_DP.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0B1024))
        ) {
            val laneCount = 4
            val laneWidth = maxWidth / laneCount

            for (asteroid in asteroids) {
                if (asteroid.destroyed && !asteroid.hitWrong) continue
                val q = question ?: continue
                if (asteroid.optionIndex >= q.options.size) continue

                val fadeAlpha by animateFloatAsState(
                    targetValue = if (asteroid.destroyed) 0f else 1f,
                    animationSpec = tween(220),
                    label = "asteroidFade"
                )
                val scaleValue by animateFloatAsState(
                    targetValue = if (asteroid.destroyed) 0.3f else 1f,
                    animationSpec = tween(220),
                    label = "asteroidScale"
                )
                if (asteroid.destroyed && fadeAlpha <= 0.01f) continue

                Box(
                    modifier = Modifier
                        .offset(x = laneWidth * asteroid.lane + (laneWidth - ASTEROID_SIZE_DP.dp) / 2, y = asteroid.y.dp)
                        .size(ASTEROID_SIZE_DP.dp)
                        .alpha(fadeAlpha)
                        .scale(scaleValue)
                        .clip(CircleShape)
                        .background(Color(0xFF5D4037))
                        .border(2.dp, Color(0xFF8D6E63), CircleShape)
                        .clickable(enabled = running && !asteroid.destroyed) { handleTap(asteroid) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = q.options[asteroid.optionIndex],
                        modifier = Modifier.padding(6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 12.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val flashColor by animateFloatAsState(
                targetValue = if (baseFlash) 1f else 0f,
                animationSpec = tween(150),
                label = "baseFlash"
            )
            val baseColor = androidx.compose.ui.graphics.lerp(difficulty.baseTint, Color(0xFFFFFFFF), flashColor * 0.5f)

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(BASE_HEIGHT_DP.dp)
                    .background(baseColor, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .border(2.dp, difficulty.baseAccent, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SHIELD BASE",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!deckReady) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            }

            if (!running) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xAA000000)),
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
                                text = if (lives <= 0) "Base Overrun!" else "Round Complete!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Meteors Destroyed: $score",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "XP Earned: $xpEarned",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth()) {
                                Text("Play Again")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = onBackToMenu, modifier = Modifier.fillMaxWidth()) {
                                Text("Back to Menu")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onBackToMenu) {
            Text("Back to Menu")
        }
    }
}
