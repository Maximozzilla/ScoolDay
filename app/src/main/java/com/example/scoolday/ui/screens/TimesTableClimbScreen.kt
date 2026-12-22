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
import com.example.scoolday.data.CLIMB_LEVELS
import com.example.scoolday.data.CLIMB_QUESTIONS_PER_LEVEL
import com.example.scoolday.data.TapChoiceItem
import com.example.scoolday.data.generateTimesTableClimbLevels
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CLIMB_GAME_ROUTE = "timestableclimb_game"

/**
 * Climb the times tables across 10 levels, 5 mixed-table questions (1x through 10x) each.
 * Unlike the original version of this game, a level is no longer pinned to one specific
 * times table -- every question draws its own random table and multiplier, so each level is
 * genuine mixed practice. The ladder for the current level has exactly 5 rungs, one per
 * question, and the climber only rises on a *correct* answer -- so getting all 5 right in a
 * level is literally what carries the climber to the top. Finishing a level (any score)
 * triggers a confetti + chime celebration, then offers "Continue to the next level" or
 * "Exit" (which banks the score so far and heads to the results screen) rather than barreling
 * straight into the next level automatically.
 *
 * Deliberately does NOT reuse the generic TapChoiceGameScreen engine (unlike Balance It /
 * Math Maze / etc) because that engine always shuffles its round via pickRound and has no
 * concept of levels -- this renders each level's already-generated question list directly.
 */
@Composable
fun TimesTableClimbScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    DisposableEffect(Unit) { onDispose { soundPool.release() } }

    val levels = remember { generateTimesTableClimbLevels((System.nanoTime() and 0x7fffffff).toInt()) }

    var currentLevelIndex by remember { mutableIntStateOf(0) }
    var questionInLevel by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctInLevel by remember { mutableIntStateOf(0) }
    var totalCorrect by remember { mutableIntStateOf(0) }
    var totalAnswered by remember { mutableIntStateOf(0) }
    var showLevelComplete by remember { mutableStateOf(false) }
    var completedLevels by remember { mutableStateOf(BooleanArray(CLIMB_LEVELS)) }

    val isFinalLevel = currentLevelIndex == CLIMB_LEVELS - 1
    val question: TapChoiceItem = levels[currentLevelIndex][questionInLevel]

    LaunchedEffect(question, showLevelComplete, session.soundEnabled) {
        if (!showLevelComplete && session.soundEnabled) app.speak(question.prompt, session.voiceId)
    }

    // Little three-note ascending chime (the same coin sound pitched up each time, since
    // there's no separate fanfare asset) followed by a spoken line about how the level went,
    // every time a level's 5 questions are finished.
    LaunchedEffect(showLevelComplete) {
        if (showLevelComplete && session.soundEnabled) {
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.0f)
            delay(180)
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.25f)
            delay(180)
            soundPool.play(coinSoundId, 1f, 1f, 1, 0, 1.6f)
            delay(300)
            val line = when {
                correctInLevel == CLIMB_QUESTIONS_PER_LEVEL && isFinalLevel -> "Perfect climb! You reached the top of the very last level!"
                correctInLevel == CLIMB_QUESTIONS_PER_LEVEL -> "Perfect! You reached the top of level ${currentLevelIndex + 1}!"
                isFinalLevel -> "You finished the whole climb! $correctInLevel out of ${CLIMB_QUESTIONS_PER_LEVEL} correct on the last level."
                else -> "Level ${currentLevelIndex + 1} complete! $correctInLevel out of ${CLIMB_QUESTIONS_PER_LEVEL} correct."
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
        if (nextQ < CLIMB_QUESTIONS_PER_LEVEL) {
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
        currentLevelIndex += 1
        questionInLevel = 0
        correctInLevel = 0
        selectedOption = null
        showLevelComplete = false
    }

    fun exitToResults() {
        navController.navigate("game_result/$CLIMB_GAME_ROUTE/$totalCorrect/${totalAnswered.coerceAtLeast(1)}") {
            popUpTo(CLIMB_GAME_ROUTE) { inclusive = true }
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
            Text("🧗 Times Table Climb", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text("Level ${currentLevelIndex + 1} of $CLIMB_LEVELS", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))

            Spacer(modifier = Modifier.height(6.dp))
            LevelDotsRow(totalLevels = CLIMB_LEVELS, currentLevel = currentLevelIndex, completedLevels = completedLevels)

            Spacer(modifier = Modifier.height(10.dp))

            ClimbLadder(
                progressFraction = correctInLevel.toFloat() / CLIMB_QUESTIONS_PER_LEVEL.toFloat(),
                reachedRungs = correctInLevel,
                totalRungs = CLIMB_QUESTIONS_PER_LEVEL,
                celebrating = showLevelComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text("Question ${questionInLevel + 1} of $CLIMB_QUESTIONS_PER_LEVEL", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = question.prompt,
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
                    Text(if (questionInLevel + 1 >= CLIMB_QUESTIONS_PER_LEVEL) "Finish Level" else "Keep Climbing", fontSize = 18.sp)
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
                        Text(if (correctInLevel == CLIMB_QUESTIONS_PER_LEVEL) "🏆" else "🧗", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (correctInLevel == CLIMB_QUESTIONS_PER_LEVEL) "You reached the top!" else "Level Complete!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("$correctInLevel out of $CLIMB_QUESTIONS_PER_LEVEL correct", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                Text("Continue to Level ${currentLevelIndex + 2}", fontSize = 16.sp)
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

/** A row of small dots across the top showing overall standing among the 10 levels --
 *  filled green for a finished level, a highlighted ring for the level in progress, and a
 *  plain outline for levels not reached yet. */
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
 * A hand-drawn ladder against a little sky/ground scene, with a friendly climber figure that
 * visibly moves up a rung with every correct answer (smoothly animated between positions
 * rather than jumping). [totalRungs] evenly-spaced rungs run from the ground to a small flag
 * at the top -- rungs already reached (up to [reachedRungs]) are drawn brighter than the
 * ones still ahead, so getting all of them lit up is a clear visual goal. When [celebrating]
 * is true (the level is finished) the climber throws both arms up in a cheer pose and a
 * couple of sparkles twinkle by the flag.
 */
@Composable
private fun ClimbLadder(
    progressFraction: Float,
    reachedRungs: Int,
    totalRungs: Int,
    celebrating: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "climbProgress"
    )
    val sparkleTransition = rememberInfiniteTransition(label = "sparkle")
    val sparkleAlpha by sparkleTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(500), repeatMode = RepeatMode.Reverse),
        label = "sparkleAlpha"
    )
    val bounceTransition = rememberInfiniteTransition(label = "cheerBounce")
    val bounce by bounceTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(420), repeatMode = RepeatMode.Reverse),
        label = "cheerBounceValue"
    )

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF8ECBFF), Color(0xFFCDEBFF), Color(0xFFEFFFEA)))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sun, tucked in the top corner.
            drawCircle(color = Color(0xFFFFF176), radius = w * 0.06f, center = Offset(w * 0.88f, h * 0.14f))

            // A couple of simple puffy clouds for depth.
            listOf(Offset(w * 0.16f, h * 0.16f), Offset(w * 0.24f, h * 0.14f)).forEach { c ->
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = w * 0.05f, center = c)
            }

            // Ground strip.
            val groundTop = h * 0.94f
            drawRect(color = Color(0xFF8BC34A), topLeft = Offset(0f, groundTop), size = Size(w, h - groundTop))

            // Ladder rails.
            val railLeftX = w * 0.42f
            val railRightX = w * 0.58f
            val ladderTopY = h * 0.10f
            val ladderBottomY = groundTop
            val railColor = Color(0xFF8D6E63)
            drawLine(color = railColor, start = Offset(railLeftX, ladderTopY), end = Offset(railLeftX, ladderBottomY), strokeWidth = w * 0.02f, cap = StrokeCap.Round)
            drawLine(color = railColor, start = Offset(railRightX, ladderTopY), end = Offset(railRightX, ladderBottomY), strokeWidth = w * 0.02f, cap = StrokeCap.Round)

            // Flag at the top of the ladder -- the climbing goal.
            drawLine(color = Color(0xFF5D4037), start = Offset(w * 0.5f, ladderTopY), end = Offset(w * 0.5f, ladderTopY - h * 0.08f), strokeWidth = w * 0.012f, cap = StrokeCap.Round)
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.5f, ladderTopY - h * 0.08f)
                    lineTo(w * 0.5f + w * 0.09f, ladderTopY - h * 0.065f)
                    lineTo(w * 0.5f, ladderTopY - h * 0.05f)
                    close()
                },
                color = Color(0xFFE53935)
            )

            if (celebrating) {
                // A couple of twinkling sparkles by the flag once the level is done.
                val sparkleColor = Color(0xFFFFF176).copy(alpha = sparkleAlpha)
                drawSparkle(center = Offset(w * 0.68f, ladderTopY - h * 0.09f), armLength = w * 0.035f, color = sparkleColor)
                drawSparkle(center = Offset(w * 0.32f, ladderTopY - h * 0.02f), armLength = w * 0.025f, color = sparkleColor)
            }

            // Rungs, evenly spaced, bottom (question 1) to top (question [totalRungs]).
            // Rungs already reached (correct answers so far) glow brighter than the rest.
            val rungGap = (ladderBottomY - ladderTopY) / (totalRungs + 0.4f)
            for (rung in 0 until totalRungs) {
                val y = ladderBottomY - rungGap * (rung + 1)
                val isReached = rung < reachedRungs
                drawLine(
                    color = if (isReached) Color(0xFF2E7D32) else Color(0xFFA1887F),
                    start = Offset(railLeftX, y),
                    end = Offset(railRightX, y),
                    strokeWidth = if (isReached) w * 0.02f else w * 0.013f,
                    cap = StrokeCap.Round
                )
            }

            // Climber: positioned by [animatedProgress] between the ground and the top rung,
            // with a little cheer-bounce riding on top once the level is complete.
            val bounceOffset = if (celebrating) (bounce - 0.5f) * h * 0.02f else 0f
            val climberY = ladderBottomY - (ladderBottomY - (ladderTopY + rungGap * 0.6f)) * animatedProgress + bounceOffset
            val climberCenterX = (railLeftX + railRightX) / 2f
            val headR = w * 0.05f
            val bodyW = w * 0.11f
            val bodyH = h * 0.095f
            val limbColor = Color(0xFF4E342E)
            val handColor = Color(0xFFFFCC80)

            if (celebrating) {
                // Cheer pose: both arms thrown up in a "V", hands as little circles.
                val leftHand = Offset(climberCenterX - bodyW * 0.95f, climberY - bodyH * 0.95f)
                val rightHand = Offset(climberCenterX + bodyW * 0.95f, climberY - bodyH * 0.95f)
                drawLine(color = limbColor, start = Offset(climberCenterX - bodyW * 0.3f, climberY - bodyH * 0.05f), end = leftHand, strokeWidth = w * 0.016f, cap = StrokeCap.Round)
                drawLine(color = limbColor, start = Offset(climberCenterX + bodyW * 0.3f, climberY - bodyH * 0.05f), end = rightHand, strokeWidth = w * 0.016f, cap = StrokeCap.Round)
                drawCircle(color = handColor, radius = w * 0.014f, center = leftHand)
                drawCircle(color = handColor, radius = w * 0.014f, center = rightHand)
            } else {
                // Arms reaching out to grip each rail, little hands at the end.
                val leftHand = Offset(railLeftX, climberY - bodyH * 0.15f)
                val rightHand = Offset(railRightX, climberY - bodyH * 0.15f)
                drawLine(color = limbColor, start = Offset(climberCenterX, climberY), end = leftHand, strokeWidth = w * 0.016f, cap = StrokeCap.Round)
                drawLine(color = limbColor, start = Offset(climberCenterX, climberY), end = rightHand, strokeWidth = w * 0.016f, cap = StrokeCap.Round)
                drawCircle(color = handColor, radius = w * 0.012f, center = leftHand)
                drawCircle(color = handColor, radius = w * 0.012f, center = rightHand)
            }

            // Legs reaching down to the rung below, little feet/shoes at the end.
            val leftFoot = Offset(railLeftX, climberY + bodyH * 0.78f)
            val rightFoot = Offset(railRightX, climberY + bodyH * 0.78f)
            drawLine(color = limbColor, start = Offset(climberCenterX, climberY + bodyH * 0.42f), end = leftFoot, strokeWidth = w * 0.018f, cap = StrokeCap.Round)
            drawLine(color = limbColor, start = Offset(climberCenterX, climberY + bodyH * 0.42f), end = rightFoot, strokeWidth = w * 0.018f, cap = StrokeCap.Round)
            drawRoundRect(color = Color(0xFF3949AB), topLeft = Offset(leftFoot.x - w * 0.018f, leftFoot.y - w * 0.008f), size = Size(w * 0.036f, w * 0.016f), cornerRadius = CornerRadius(w * 0.008f, w * 0.008f))
            drawRoundRect(color = Color(0xFF3949AB), topLeft = Offset(rightFoot.x - w * 0.018f, rightFoot.y - w * 0.008f), size = Size(w * 0.036f, w * 0.016f), cornerRadius = CornerRadius(w * 0.008f, w * 0.008f))

            // A tiny backpack peeking out behind the torso, for a bit of character.
            drawRoundRect(
                color = Color(0xFF00897B),
                topLeft = Offset(climberCenterX - bodyW * 0.62f, climberY - bodyH * 0.02f),
                size = Size(bodyW * 0.28f, bodyH * 0.5f),
                cornerRadius = CornerRadius(bodyW * 0.1f, bodyW * 0.1f)
            )

            // Body (torso) -- a bright shirt with a contrasting stripe.
            drawRoundRect(
                color = Color(0xFFFF7043),
                topLeft = Offset(climberCenterX - bodyW / 2f, climberY - bodyH * 0.1f),
                size = Size(bodyW, bodyH * 0.6f),
                cornerRadius = CornerRadius(bodyW * 0.35f, bodyW * 0.35f),
                style = Fill
            )
            drawRoundRect(
                color = Color(0xFFFFCCBC),
                topLeft = Offset(climberCenterX - bodyW * 0.16f, climberY - bodyH * 0.05f),
                size = Size(bodyW * 0.32f, bodyH * 0.5f),
                cornerRadius = CornerRadius(bodyW * 0.1f, bodyW * 0.1f)
            )

            // Head, with rosy cheeks, a big happy smile, and a little climbing cap.
            val headCenter = Offset(climberCenterX, climberY - bodyH * 0.34f)
            drawCircle(color = Color(0xFFFFCC80), radius = headR, center = headCenter)
            drawCircle(color = Color(0xFFFFAB91).copy(alpha = 0.55f), radius = headR * 0.22f, center = Offset(headCenter.x - headR * 0.5f, headCenter.y + headR * 0.15f))
            drawCircle(color = Color(0xFFFFAB91).copy(alpha = 0.55f), radius = headR * 0.22f, center = Offset(headCenter.x + headR * 0.5f, headCenter.y + headR * 0.15f))
            // Eyes.
            drawCircle(color = Color(0xFF3E2723), radius = headR * 0.1f, center = Offset(headCenter.x - headR * 0.35f, headCenter.y - headR * 0.05f))
            drawCircle(color = Color(0xFF3E2723), radius = headR * 0.1f, center = Offset(headCenter.x + headR * 0.35f, headCenter.y - headR * 0.05f))
            // Smile -- a wider open grin while celebrating.
            drawArc(
                color = Color(0xFF3E2723),
                startAngle = 20f,
                sweepAngle = if (celebrating) 140f else 110f,
                useCenter = false,
                topLeft = Offset(headCenter.x - headR * 0.5f, headCenter.y - headR * 0.15f),
                size = Size(headR, headR * (if (celebrating) 0.85f else 0.7f)),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.008f, cap = StrokeCap.Round)
            )
            // A little cap on top, brim facing forward.
            drawArc(
                color = Color(0xFF43A047),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y - headR * 1.25f),
                size = Size(headR * 2.1f, headR * 1.3f)
            )
            drawRoundRect(
                color = Color(0xFF2E7D32),
                topLeft = Offset(headCenter.x - headR * 0.1f, headCenter.y - headR * 0.65f),
                size = Size(headR * 1.3f, headR * 0.28f),
                cornerRadius = CornerRadius(headR * 0.14f, headR * 0.14f)
            )
        }

        // Rung-number labels (1 through [totalRungs]) beside each rung.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val groundFrac = 0.94f
            val topFrac = 0.10f
            val rungGapFrac = (groundFrac - topFrac) / (totalRungs + 0.4f)
            for (rung in 0 until totalRungs) {
                val yFrac = groundFrac - rungGapFrac * (rung + 1)
                val isReached = rung < reachedRungs
                Text(
                    text = "${rung + 1}",
                    fontSize = if (isReached) 12.sp else 10.sp,
                    fontWeight = if (isReached) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isReached) Color(0xFF1B5E20) else Color(0xFF6D4C41).copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = maxWidth * 0.66f,
                            y = maxHeight * yFrac - 8.dp
                        )
                )
            }
        }
    }
}
