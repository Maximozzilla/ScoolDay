package com.example.scoolday.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.scoolday.data.Question
import com.example.scoolday.data.QuestionBank
import com.example.scoolday.data.Session
import com.example.scoolday.data.Subject
import com.example.scoolday.data.pickRound
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// "_MATH" suffix (like the shared mcq_game/truefalse_game/etc engines) so GameResultScreen
// picks up Subject.MATH automatically for Subject Mastery trophies, even though this game
// isn't one of the generic subject-driven engines. See Graduation.kt's JUNIOR_GAME_TYPES,
// which lists this exact string -- Grade 1-5 (every grade this game is gated to) can always
// reach it, so it's safe to require for the Junior School certificate.
private const val ROCKET_ROUTE = "rocketlaunch_game_MATH"
private const val ROCKET_LEVELS = 5
private const val ROCKET_QUESTIONS_PER_LEVEL = 4
private const val ROCKET_TOTAL = ROCKET_LEVELS * ROCKET_QUESTIONS_PER_LEVEL

private val LEVEL_LABELS = listOf("Liftoff 🚀", "Sky High ☁️", "Stratosphere 🌤️", "Deep Space 🌌", "Moon Approach 🌕")

/**
 * A Grade 1-5 Math bonus game in the same spirit as Times Table Climb -- 5 levels of 4
 * mixed math questions each, drawn from that grade's own question bank (not a fixed
 * multiplication table) via the standard pickRound anti-repeat helper -- but themed as a
 * rocket launch instead of a ladder climb, with a hand-drawn rocket whose flame flickers
 * continuously and flares on every correct answer as it rises toward a looming moon. Like
 * the climb, the rocket only rises on a *correct* answer, and finishing a level (any score)
 * pauses for a confetti + chime celebration with "Continue to the next level" / "Exit"
 * choices rather than barreling on automatically. The final level ends with a moon landing.
 */
@Composable
fun RocketLaunchScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    DisposableEffect(Unit) { onDispose { soundPool.release() } }

    val gradeForContent = remember(session.grade) { session.grade ?: Grade.G1 }
    var levels by remember { mutableStateOf<List<List<Question>>?>(null) }
    var shownIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(gradeForContent) {
        val pool = QuestionBank.multipleChoice(gradeForContent, Subject.MATH)
        val lastShown = app.sessionManager.lastShown(ROCKET_ROUTE)
        val round = pickRound(pool, { it.id }, lastShown, ROCKET_TOTAL)
        shownIds = round.map { it.id }.toSet()
        levels = round.chunked(ROCKET_QUESTIONS_PER_LEVEL)
    }

    val loadedLevels = levels
    if (loadedLevels == null || loadedLevels.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var currentLevelIndex by remember { mutableIntStateOf(0) }
    var questionInLevel by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctInLevel by remember { mutableIntStateOf(0) }
    var totalCorrect by remember { mutableIntStateOf(0) }
    var totalAnswered by remember { mutableIntStateOf(0) }
    var showLevelComplete by remember { mutableStateOf(false) }
    var completedLevels by remember { mutableStateOf(BooleanArray(loadedLevels.size)) }
    var boosting by remember { mutableStateOf(false) }

    val totalLevels = loadedLevels.size
    val isFinalLevel = currentLevelIndex >= totalLevels - 1
    val currentLevelQuestions = loadedLevels[currentLevelIndex]
    val questionsInThisLevel = currentLevelQuestions.size
    val question: Question = currentLevelQuestions[questionInLevel.coerceIn(0, questionsInThisLevel - 1)]
    // Once the whole journey (all levels) is won, the rocket doesn't just stop at the top
    // of its final stage -- it keeps flying, off the top of the frame, toward the moon.
    val launching = showLevelComplete && isFinalLevel

    LaunchedEffect(question, showLevelComplete, session.soundEnabled) {
        if (!showLevelComplete && session.soundEnabled) app.speak(question.text, session.voiceId)
    }

    // Brief engine-flare "boost" whenever a correct answer lands, on top of the constant
    // idle flame flicker -- gives every correct answer its own little burst of motion.
    LaunchedEffect(correctInLevel) {
        if (correctInLevel > 0) {
            boosting = true
            delay(320)
            boosting = false
        }
    }

    // Little three-note ascending chime (the same coin sound pitched up each time, since
    // there's no separate fanfare asset) followed by a spoken line about how the level went.
    LaunchedEffect(showLevelComplete) {
        if (showLevelComplete && session.soundEnabled) {
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.0f)
            delay(180)
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.25f)
            delay(180)
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.6f)
            delay(300)
            val line = when {
                correctInLevel == questionsInThisLevel && isFinalLevel -> "Touchdown! You landed perfectly on the moon!"
                isFinalLevel -> "You made it to the moon! $correctInLevel out of $questionsInThisLevel correct on the final leg."
                correctInLevel == questionsInThisLevel -> "Perfect stage! Full power to the next level!"
                else -> "Stage complete! $correctInLevel out of $questionsInThisLevel correct."
            }
            app.speak(line, session.voiceId)
        }
    }

    fun selectAnswer(index: Int) {
        if (selectedOption != null) return
        selectedOption = index
        totalAnswered++
        if (index == question.correctIndex) {
            correctInLevel++
            totalCorrect++
            if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
        } else {
            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
        }
    }

    fun advance() {
        val nextQ = questionInLevel + 1
        if (nextQ < questionsInThisLevel) {
            questionInLevel = nextQ
            selectedOption = null
        } else {
            val updated = completedLevels.copyOf()
            updated[currentLevelIndex] = true
            completedLevels = updated
            showLevelComplete = true
        }
    }

    fun continueToNextLevel() {
        currentLevelIndex = (currentLevelIndex + 1).coerceAtMost(totalLevels - 1)
        questionInLevel = 0
        correctInLevel = 0
        selectedOption = null
        showLevelComplete = false
    }

    fun exitToResults() {
        scope.launch { app.sessionManager.saveShown(ROCKET_ROUTE, shownIds) }
        navController.navigate("game_result/$ROCKET_ROUTE/$totalCorrect/${totalAnswered.coerceAtLeast(1)}") {
            popUpTo(ROCKET_ROUTE) { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚀 Rocket Launch", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "Stage ${currentLevelIndex + 1} of $totalLevels: ${LEVEL_LABELS.getOrElse(currentLevelIndex) { "Onward" }}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1565C0)
            )

            Spacer(modifier = Modifier.height(6.dp))
            LevelDotsRow(totalLevels = totalLevels, currentLevel = currentLevelIndex, completedLevels = completedLevels)

            Spacer(modifier = Modifier.height(10.dp))

            RocketAscent(
                progressFraction = correctInLevel.toFloat() / questionsInThisLevel.toFloat(),
                levelIndex = currentLevelIndex,
                totalLevels = totalLevels,
                celebrating = showLevelComplete,
                boosting = boosting,
                launching = launching,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text("Question ${questionInLevel + 1} of $questionsInThisLevel", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = question.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(20.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            question.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                val isCorrectOption = index == question.correctIndex
                val containerColor = when {
                    selectedOption == null -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> Color(0xFFC8E6C9)
                    isSelected -> Color(0xFFFFCDD2)
                    else -> MaterialTheme.colorScheme.surface
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    TextButton(
                        onClick = { selectAnswer(index) },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(option, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedOption != null) {
                Button(
                    onClick = { advance() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (questionInLevel + 1 >= questionsInThisLevel) "Finish Stage" else "Full Throttle", fontSize = 18.sp)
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

        if (showLevelComplete) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
            ConfettiOverlay(modifier = Modifier.fillMaxSize())
            if (isFinalLevel) {
                FireworksOverlay(modifier = Modifier.fillMaxSize())
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isFinalLevel) "🎆🌕🎆" else if (correctInLevel == questionsInThisLevel) "🚀" else "🛰️",
                            fontSize = 44.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when {
                                isFinalLevel && correctInLevel == questionsInThisLevel -> "You landed on the Moon!"
                                isFinalLevel -> "Journey Complete!"
                                correctInLevel == questionsInThisLevel -> "Full Power!"
                                else -> "Stage Complete!"
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("$correctInLevel out of $questionsInThisLevel correct", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isFinalLevel) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "🎉 Fireworks light up the sky over the Moon! 🎉",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFEF6C00),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        if (isFinalLevel) {
                            Button(
                                onClick = { exitToResults() },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("See Results", fontSize = 17.sp)
                            }
                        } else {
                            Button(
                                onClick = { continueToNextLevel() },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Continue to Stage ${currentLevelIndex + 2}", fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { exitToResults() },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Exit", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A row of small dots across the top showing overall standing among the levels -- filled
 *  green for a finished level, a highlighted dot for the level in progress, and a plain dot
 *  for levels not reached yet. */
@Composable
private fun LevelDotsRow(totalLevels: Int, currentLevel: Int, completedLevels: BooleanArray) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (i in 0 until totalLevels) {
            val isCurrent = i == currentLevel
            val isDone = completedLevels.getOrElse(i) { false }
            Box(
                modifier = Modifier
                    .size(if (isCurrent) 12.dp else 9.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> Color(0xFF43A047)
                            isCurrent -> Color(0xFF2196F3)
                            else -> Color(0xFFCFD8DC)
                        }
                    )
            )
        }
    }
}

/**
 * A hand-drawn rocket rising through a sky that darkens into space as [levelIndex] climbs
 * from 0 to [totalLevels] - 1 -- more stars, thinner clouds, and eventually a big moon
 * looming at the top. Within the current level, the rocket's height is driven by
 * [progressFraction] (0..1, one correct answer at a time). The engine flame flickers
 * continuously and flares brighter for a moment on [boosting] (right after a correct
 * answer), and [celebrating] switches to a triumphant pose with sparkles once the level or
 * whole journey is complete.
 */
@Composable
private fun RocketAscent(
    progressFraction: Float,
    levelIndex: Int,
    totalLevels: Int,
    celebrating: Boolean,
    boosting: Boolean,
    launching: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "rocketProgress"
    )
    // When the whole journey is complete, the rocket keeps climbing right off the top of the
    // frame toward the moon over a couple of seconds, instead of freezing in place -- this is
    // what plays underneath the "You landed on the Moon!" celebration card.
    val launchProgress by animateFloatAsState(
        targetValue = if (launching) 1f else 0f,
        animationSpec = tween(2200),
        label = "launchProgress"
    )
    val levelFrac = if (totalLevels > 1) levelIndex.toFloat() / (totalLevels - 1).toFloat() else 1f

    val flameTransition = rememberInfiniteTransition(label = "flame")
    val flameFlicker by flameTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(180), repeatMode = RepeatMode.Reverse),
        label = "flameFlicker"
    )
    val boostFlame by animateFloatAsState(targetValue = if (boosting) 1.8f else 1f, animationSpec = tween(150), label = "boostFlame")
    // The engine burns hotter with every correct answer banked this level, on top of the
    // instant boost flare, and roars at full power during the final launch-to-the-moon flight.
    val flameGrowth = 1f + animatedProgress * 0.9f + launchProgress * 1.6f

    val sparkleTransition = rememberInfiniteTransition(label = "sparkle")
    val sparkleAlpha by sparkleTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(500), repeatMode = RepeatMode.Reverse),
        label = "sparkleAlpha"
    )
    val twinkleTransition = rememberInfiniteTransition(label = "starTwinkle")
    val twinkle by twinkleTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "starTwinkleValue"
    )

    // Sky fades from a bright day-blue at liftoff to a starry black by the final stage.
    val skyTop = lerpColor(Color(0xFF64B5F6), Color(0xFF060714), levelFrac)
    val skyBottom = lerpColor(Color(0xFFE1F5FE), Color(0xFF1A1D3A), levelFrac)

    val stars = remember(totalLevels) {
        List(30) { Offset(Random.nextFloat(), Random.nextFloat() * 0.75f) }
    }
    val starsVisible = (stars.size * levelFrac.coerceIn(0f, 1f)).toInt().coerceAtLeast(if (levelIndex > 0) 4 else 0)

    Box(modifier = modifier.background(Brush.verticalGradient(listOf(skyTop, skyBottom)))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Stars, more of them the higher (later) the level.
            for (i in 0 until starsVisible) {
                val s = stars[i]
                drawCircle(color = Color.White.copy(alpha = twinkle * (0.4f + 0.6f * (i % 3) / 2f)), radius = w * 0.006f, center = Offset(s.x * w, s.y * h))
            }

            // Sun for the earliest stages, fading out as the sky darkens.
            if (levelFrac < 0.6f) {
                drawCircle(color = Color(0xFFFFF176).copy(alpha = (1f - levelFrac / 0.6f)), radius = w * 0.07f, center = Offset(w * 0.85f, h * 0.12f))
            }

            // The moon grows and drifts inward as the final stage approaches.
            if (levelFrac > 0.35f) {
                val moonT = ((levelFrac - 0.35f) / 0.65f).coerceIn(0f, 1f)
                val moonRadius = w * (0.05f + 0.16f * moonT)
                val moonCenter = Offset(w * (0.88f - 0.28f * moonT), h * (0.16f + 0.02f * moonT))
                drawCircle(color = Color(0xFFECEFF1), radius = moonRadius, center = moonCenter)
                drawCircle(color = Color(0xFFB0BEC5).copy(alpha = 0.5f), radius = moonRadius * 0.28f, center = Offset(moonCenter.x - moonRadius * 0.3f, moonCenter.y - moonRadius * 0.2f))
                drawCircle(color = Color(0xFFB0BEC5).copy(alpha = 0.4f), radius = moonRadius * 0.18f, center = Offset(moonCenter.x + moonRadius * 0.35f, moonCenter.y + moonRadius * 0.3f))
            }

            // A couple of clouds for the lower stages only.
            if (levelFrac < 0.5f) {
                val cloudAlpha = (1f - levelFrac / 0.5f)
                listOf(Offset(w * 0.18f, h * 0.24f), Offset(w * 0.26f, h * 0.2f)).forEach { c ->
                    drawCircle(color = Color.White.copy(alpha = 0.85f * cloudAlpha), radius = w * 0.05f, center = c)
                }
            }

            // A simple launch tower on the ground for the very first stage.
            if (levelIndex == 0) {
                val groundTop = h * 0.94f
                drawRect(color = Color(0xFF8D6E63), topLeft = Offset(0f, groundTop), size = Size(w, h - groundTop))
                drawRect(color = Color(0xFFB0BEC5), topLeft = Offset(w * 0.72f, h * 0.3f), size = Size(w * 0.03f, groundTop - h * 0.3f))
                drawRect(color = Color(0xFFB0BEC5), topLeft = Offset(w * 0.82f, h * 0.3f), size = Size(w * 0.03f, groundTop - h * 0.3f))
            }

            if (celebrating) {
                val sparkleColor = Color(0xFFFFF176).copy(alpha = sparkleAlpha)
                drawSparkle(center = Offset(w * 0.72f, h * 0.15f), armLength = w * 0.035f, color = sparkleColor)
                drawSparkle(center = Offset(w * 0.28f, h * 0.24f), armLength = w * 0.025f, color = sparkleColor)
            }

            // Rocket body, climbing from the bottom of this stage's view to near the top --
            // and, once the whole journey is won, continuing right off the top of the frame
            // toward the moon (shrinking a little for perspective) instead of stopping there.
            val rocketBottomY = h * 0.90f
            val rocketTopY = h * 0.14f
            val rocketY = rocketBottomY - (rocketBottomY - rocketTopY) * animatedProgress - h * 0.75f * launchProgress
            val cx = w * 0.5f
            val rocketScale = 1f - launchProgress * 0.55f
            val bodyW = w * 0.14f * rocketScale
            val bodyH = h * 0.28f * rocketScale

            // Flame -- always flickering a little, flaring brighter right after a correct
            // answer, growing hotter with every correct answer banked, and roaring at full
            // power during the final launch, so the rocket never looks static.
            val flameScale = flameFlicker * boostFlame * flameGrowth
            val flameLen = bodyH * 0.34f * flameScale
            drawPath(
                path = Path().apply {
                    moveTo(cx - bodyW * 0.28f, rocketY + bodyH * 0.46f)
                    lineTo(cx, rocketY + bodyH * 0.46f + flameLen)
                    lineTo(cx + bodyW * 0.28f, rocketY + bodyH * 0.46f)
                    close()
                },
                color = if (boosting) Color(0xFFFFEE58) else Color(0xFFFFA726)
            )
            drawPath(
                path = Path().apply {
                    moveTo(cx - bodyW * 0.14f, rocketY + bodyH * 0.46f)
                    lineTo(cx, rocketY + bodyH * 0.46f + flameLen * 0.6f)
                    lineTo(cx + bodyW * 0.14f, rocketY + bodyH * 0.46f)
                    close()
                },
                color = Color(0xFFFFF59D)
            )

            // Fins.
            drawPath(
                path = Path().apply {
                    moveTo(cx - bodyW * 0.5f, rocketY + bodyH * 0.3f)
                    lineTo(cx - bodyW * 0.9f, rocketY + bodyH * 0.5f)
                    lineTo(cx - bodyW * 0.5f, rocketY + bodyH * 0.46f)
                    close()
                },
                color = Color(0xFFE53935)
            )
            drawPath(
                path = Path().apply {
                    moveTo(cx + bodyW * 0.5f, rocketY + bodyH * 0.3f)
                    lineTo(cx + bodyW * 0.9f, rocketY + bodyH * 0.5f)
                    lineTo(cx + bodyW * 0.5f, rocketY + bodyH * 0.46f)
                    close()
                },
                color = Color(0xFFE53935)
            )

            // Body.
            drawRoundRect(
                color = Color(0xFFECEFF1),
                topLeft = Offset(cx - bodyW / 2f, rocketY - bodyH * 0.5f),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(bodyW * 0.5f, bodyW * 0.5f),
                style = Fill
            )
            // A racing stripe down the body.
            drawRoundRect(
                color = Color(0xFFEF5350),
                topLeft = Offset(cx - bodyW * 0.09f, rocketY - bodyH * 0.35f),
                size = Size(bodyW * 0.18f, bodyH * 0.75f),
                cornerRadius = CornerRadius(bodyW * 0.08f, bodyW * 0.08f)
            )
            // Nose cone.
            drawPath(
                path = Path().apply {
                    moveTo(cx - bodyW * 0.5f, rocketY - bodyH * 0.5f)
                    quadraticBezierTo(cx, rocketY - bodyH * 0.98f, cx + bodyW * 0.5f, rocketY - bodyH * 0.5f)
                    close()
                },
                color = Color(0xFFE53935)
            )
            // Window.
            drawCircle(color = Color(0xFF1565C0), radius = bodyW * 0.28f, center = Offset(cx, rocketY - bodyH * 0.08f))
            drawCircle(color = Color(0xFF90CAF9), radius = bodyW * 0.16f, center = Offset(cx, rocketY - bodyH * 0.08f))
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = bodyW * 0.05f, center = Offset(cx - bodyW * 0.06f, rocketY - bodyH * 0.13f))
        }

        // Stage-progress markers (small dashes) beside the rocket's flight path.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val bottomFrac = 0.90f
            val topFrac = 0.14f
            for (q in 0 until ROCKET_QUESTIONS_PER_LEVEL) {
                val stepFrac = bottomFrac - (bottomFrac - topFrac) * (q + 1) / ROCKET_QUESTIONS_PER_LEVEL.toFloat()
                Text(
                    text = "${q + 1}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = maxWidth * 0.14f, y = maxHeight * stepFrac - 8.dp)
                )
            }
        }
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * f,
        green = start.green + (end.green - start.green) * f,
        blue = start.blue + (end.blue - start.blue) * f,
        alpha = 1f
    )
}
