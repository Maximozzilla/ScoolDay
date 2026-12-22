package com.example.scoolday.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val START_LIVES = 3
private const val ROUND_QUESTIONS = 10
private const val CORRECT_XP = 3
private const val POND_HEIGHT_DP = 320
private const val TICK_MS = 100L

private val FISH_EMOJIS = listOf("🐟", "🐠", "🐡", "🎣")

private data class FishingDifficulty(
    val label: String,
    val secondsPerQuestion: Int,
    val swimPeriodMs: Int,
    val pondTint: Color,
    val pondAccent: Color
)

private fun difficultyFor(grade: Grade?): FishingDifficulty = when (grade) {
    Grade.G6 -> FishingDifficulty(
        label = "Shallow Waters",
        secondsPerQuestion = 17,
        swimPeriodMs = 3800,
        pondTint = Color(0xFFB2EBF2),
        pondAccent = Color(0xFF00ACC1)
    )
    Grade.G7, Grade.G8 -> FishingDifficulty(
        label = "Coral Reef",
        secondsPerQuestion = 14,
        swimPeriodMs = 2900,
        pondTint = Color(0xFF4DD0E1),
        pondAccent = Color(0xFF00838F)
    )
    Grade.G9, Grade.G10, Grade.G11, Grade.G12 -> FishingDifficulty(
        label = "Open Ocean",
        secondsPerQuestion = 12,
        swimPeriodMs = 2050,
        pondTint = Color(0xFF1976D2),
        pondAccent = Color(0xFF0D47A1)
    )
    else -> FishingDifficulty(
        label = "Shallow Waters",
        secondsPerQuestion = 17,
        swimPeriodMs = 3800,
        pondTint = Color(0xFFB2EBF2),
        pondAccent = Color(0xFF00ACC1)
    )
}

/**
 * Fishing Game is reached from a specific subject's SubjectScreen (see the "Fishing Game"
 * GameTypeButton there) instead of a generic Grade 6-10 "Bonus" tile that mixed every
 * subject together -- so [subjectName] pins every question in the round to that subject.
 */
@Composable
fun FishingGameScreen(navController: NavController, subjectName: String) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val subject = remember(subjectName) { Subject.valueOf(subjectName) }

    if (session.grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var attemptId by remember { mutableIntStateOf(0) }
    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    val crashSoundId = remember { soundPool.load(context, R.raw.crash, 1) }
    DisposableEffect(Unit) { onDispose { soundPool.release() } }

    val difficulty = remember(session.grade) { difficultyFor(session.grade) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        key(attemptId) {
            FishingRound(
                app = app,
                grade = session.grade!!,
                subject = subject,
                soundEnabled = session.soundEnabled,
                voiceId = session.voiceId,
                difficulty = difficulty,
                onCorrectCatch = { if (session.soundEnabled) soundPool.play(coinSoundId, 0.9f, 0.9f, 1, 0, 1f) },
                onWrongCatch = { if (session.soundEnabled) soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f) },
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
private fun FishingRound(
    app: sCoolDayApplication,
    grade: Grade,
    subject: Subject,
    soundEnabled: Boolean,
    voiceId: String?,
    difficulty: FishingDifficulty,
    onCorrectCatch: () -> Unit,
    onWrongCatch: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var lives by remember { mutableIntStateOf(START_LIVES) }
    var score by remember { mutableIntStateOf(0) }
    var xpEarned by remember { mutableIntStateOf(0) }
    var questionsAnswered by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var xpAwarded by remember { mutableStateOf(false) }

    val gameKey = remember(grade, subject) { "fishing_${grade.name}_${subject.name}" }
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

    fun drawNext(): Question? {
        if (deck.isEmpty()) return null
        val q = deck.removeAt(0)
        shownIds.add(q.id)
        return q
    }

    var questionIndex by remember { mutableIntStateOf(0) }
    var currentQuestion by remember { mutableStateOf<Question?>(null) }
    var lanes by remember { mutableStateOf(listOf(0, 1, 2, 3)) }
    var timeLeftMs by remember { mutableIntStateOf(difficulty.secondsPerQuestion * 1000) }
    var caughtLane by remember { mutableStateOf<Int?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    // Draw the very first question once the deck has finished loading.
    LaunchedEffect(deckReady) {
        if (deckReady && currentQuestion == null) {
            currentQuestion = drawNext()
            if (currentQuestion == null) running = false
        }
    }

    // (Re)shuffle lanes whenever a new question is loaded.
    LaunchedEffect(questionIndex, currentQuestion) {
        lanes = listOf(0, 1, 2, 3).shuffled()
        timeLeftMs = difficulty.secondsPerQuestion * 1000
        caughtLane = null
        feedback = null
    }

    // Speak the question text when it (re)loads.
    LaunchedEffect(currentQuestion, soundEnabled) {
        val q = currentQuestion
        if (q != null && soundEnabled) {
            app.speak(q.text, voiceId)
        }
    }

    // Per-question countdown ticking down to auto-advance.
    LaunchedEffect(questionIndex, currentQuestion, running, deckReady) {
        if (!running || !deckReady) return@LaunchedEffect
        while (isActive && running && timeLeftMs > 0 && caughtLane == null) {
            delay(TICK_MS)
            timeLeftMs = (timeLeftMs - TICK_MS.toInt()).coerceAtLeast(0)
        }
        if (running && caughtLane == null && timeLeftMs <= 0) {
            // Time ran out on this question: counts as a miss.
            lives -= 1
            feedback = "Time's up!"
            onWrongCatch()
            if (soundEnabled) app.speakWrongFeedback(voiceId)
            delay(500)
            val nextAnswered = questionsAnswered + 1
            questionsAnswered = nextAnswered
            if (lives <= 0 || nextAnswered >= ROUND_QUESTIONS) {
                running = false
            } else {
                val next = drawNext()
                if (next == null) {
                    running = false
                } else {
                    questionIndex += 1
                    currentQuestion = next
                }
            }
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
                app.sessionManager.recordGameTypeCompleted("fishing_game")
            }
        }
    }

    fun handleCatch(lane: Int, isCorrect: Boolean) {
        if (!running || caughtLane != null) return
        caughtLane = lane
        if (isCorrect) {
            score += 1
            xpEarned += CORRECT_XP
            feedback = "Caught it!"
            onCorrectCatch()
            if (soundEnabled) scope.launch { app.speakCorrectFeedback(voiceId) }
        } else {
            lives -= 1
            feedback = "Wrong fish!"
            onWrongCatch()
            if (soundEnabled) scope.launch { app.speakWrongFeedback(voiceId) }
        }
        scope.launch {
            delay(600)
            val nextAnswered = questionsAnswered + 1
            questionsAnswered = nextAnswered
            if (lives <= 0 || nextAnswered >= ROUND_QUESTIONS) {
                running = false
            } else {
                val next = drawNext()
                if (next == null) {
                    running = false
                } else {
                    questionIndex += 1
                    currentQuestion = next
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Fishing Game 🎣",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${subject.emoji} ${subject.label} • ${difficulty.label}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                repeat(START_LIVES) { i ->
                    Icon(
                        imageVector = if (i < lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
            }
            Text(
                text = "Score: $score  •  XP: $xpEarned",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val progress = if (difficulty.secondsPerQuestion > 0) {
            timeLeftMs.toFloat() / (difficulty.secondsPerQuestion * 1000f)
        } else 0f
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        val question = currentQuestion
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = question?.text ?: "Loading question...",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(POND_HEIGHT_DP.dp)
                .background(difficulty.pondTint, RoundedCornerShape(20.dp))
                .padding(12.dp)
        ) {
            if (question != null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    lanes.forEachIndexed { laneIndex, optionIndex ->
                        FishLane(
                            emoji = FISH_EMOJIS[laneIndex % FISH_EMOJIS.size],
                            optionText = question.options[optionIndex],
                            accent = difficulty.pondAccent,
                            swimPeriodMs = difficulty.swimPeriodMs,
                            phaseOffset = laneIndex,
                            disabled = caughtLane != null,
                            highlighted = caughtLane == laneIndex,
                            isCorrectLane = optionIndex == question.correctIndex,
                            onCatch = { handleCatch(laneIndex, optionIndex == question.correctIndex) }
                        )
                    }
                }
            } else if (!deckReady) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            feedback?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = msg, color = Color.White, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBackToMenu,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Back to Menu")
        }
    }

    if (!running) {
        RoundEndOverlay(
            score = score,
            totalQuestions = questionsAnswered.coerceAtMost(ROUND_QUESTIONS),
            xpEarned = xpEarned,
            onPlayAgain = onPlayAgain,
            onBackToMenu = onBackToMenu
        )
    }
}

@Composable
private fun FishLane(
    emoji: String,
    optionText: String,
    accent: Color,
    swimPeriodMs: Int,
    phaseOffset: Int,
    disabled: Boolean,
    highlighted: Boolean,
    isCorrectLane: Boolean,
    onCatch: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fishSwim$phaseOffset")
    val swimFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = swimPeriodMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fishSwimFraction$phaseOffset"
    )

    val backgroundColor by animateFloatAsState(
        targetValue = if (highlighted) 1f else 0f,
        animationSpec = tween(200),
        label = "fishHighlight"
    )
    val cardColor = if (highlighted) {
        if (isCorrectLane) Color(0xFF43A047) else Color(0xFFE53935)
    } else {
        MaterialTheme.colorScheme.surface
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        val maxOffsetDp = (maxWidth - 180.dp).coerceAtLeast(0.dp)
        val offsetX = maxOffsetDp * swimFraction

        Card(
            modifier = Modifier
                .offset(x = offsetX)
                .width(180.dp)
                .fillMaxHeight()
                .clickable(enabled = !disabled) { onCatch() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = optionText,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun RoundEndOverlay(
    score: Int,
    totalQuestions: Int,
    xpEarned: Int,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(24.dp).fillMaxWidth(0.85f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Round Complete!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "You caught $score out of $totalQuestions fish!",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "XP earned: +$xpEarned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Play Again", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Back to Menu", fontSize = 16.sp)
                }
            }
        }
    }
}
