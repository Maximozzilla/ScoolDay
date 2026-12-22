package com.example.scoolday.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.ColorItem
import com.example.scoolday.data.ShapeType
import com.example.scoolday.data.learningColors
import com.example.scoolday.ui.components.ShapeDrawer
import kotlinx.coroutines.launch

private const val SESSION_LENGTH = 5

// A cheerful, high-contrast palette for the option cards -- cycled through by index so
// every round looks colorful regardless of how many options are showing.
private val OPTION_COLORS = listOf(
    Color(0xFFFFE082), Color(0xFFA5D6A7), Color(0xFF90CAF9), Color(0xFFF8BBD0)
)
private val OPTION_COLORS_DARK = listOf(
    Color(0xFF4A3800), Color(0xFF1B4D1E), Color(0xFF0D3C61), Color(0xFF4A0E28)
)

sealed class Challenge {
    data class ShapeChallenge(val type: ShapeType) : Challenge()
    data class ColorChallenge(val item: ColorItem) : Challenge()
    data class SoundChallenge(val letter: String) : Challenge()
}

/**
 * Kindergarten's "Shapes, Sounds & Colors" -- always played by the youngest learners (see
 * kgGames in MainMenuScreen.kt, the only place this route is reached from), so it always
 * gets the warm "Jungle Quest" visual skin (see JungleQuest.kt) unconditionally, unlike the
 * shared Quiz/True-False/Matching engines which only turn it on for KG/Grade 1 among the
 * grades they serve.
 */
@Composable
fun CombinedSSCGameScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    // Initial challenge pool
    val initialPool = remember {
        val list = mutableListOf<Challenge>()
        ShapeType.entries.forEach { list.add(Challenge.ShapeChallenge(it)) }
        learningColors.forEach { list.add(Challenge.ColorChallenge(it)) }
        ('A'..'Z').forEach { list.add(Challenge.SoundChallenge(it.toString())) }
        list.shuffled()
    }

    var remainingChallenges by remember { mutableStateOf(initialPool) }
    var currentChallenge by remember { mutableStateOf(remainingChallenges.first()) }
    var feedbackText by remember { mutableStateOf("") }
    var isCorrectFeedback by remember { mutableStateOf(true) }

    var questionsCompleted by remember { mutableIntStateOf(0) }
    var correctAttempts by remember { mutableIntStateOf(0) }
    var totalAttempts by remember { mutableIntStateOf(0) }

    var streak by remember { mutableIntStateOf(0) }
    var reaction by remember { mutableStateOf(AnswerReaction.NONE) }
    var showStreakCelebration by remember { mutableStateOf(false) }

    fun playSoundPrompt(letter: String) {
        if (session.soundEnabled) app.speak("Can you find the letter $letter?", session.voiceId)
    }

    LaunchedEffect(currentChallenge, session.soundEnabled) {
        if (currentChallenge is Challenge.SoundChallenge) {
            playSoundPrompt((currentChallenge as Challenge.SoundChallenge).letter)
        }
    }

    fun nextChallenge() {
        val nextCompleted = questionsCompleted + 1
        if (nextCompleted >= SESSION_LENGTH) {
            navController.navigate("game_result/combined_ssc/$correctAttempts/$totalAttempts") {
                popUpTo("combined_ssc") { inclusive = true }
            }
            return
        }
        questionsCompleted = nextCompleted
        val nextList = remainingChallenges.drop(1)
        remainingChallenges = if (nextList.isEmpty()) initialPool.shuffled() else nextList
        currentChallenge = remainingChallenges.first()
        feedbackText = ""
    }

    fun registerAttempt(isCorrect: Boolean) {
        totalAttempts++
        if (isCorrect) correctAttempts++
    }

    fun handleCorrect(label: String) {
        feedbackText = label
        isCorrectFeedback = true
        streak++
        reaction = AnswerReaction.CORRECT
        if (streak > 0 && streak % 3 == 0) showStreakCelebration = true
        if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
    }

    fun handleWrong(label: String) {
        feedbackText = label
        isCorrectFeedback = false
        streak = 0
        reaction = AnswerReaction.WRONG
        if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
    }

    Box(modifier = JungleBackgroundModifier()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            val (emoji, title) = when (currentChallenge) {
                is Challenge.ShapeChallenge -> "🔺" to "Which shape is this?"
                is Challenge.ColorChallenge -> "🎨" to "What color is this?"
                is Challenge.SoundChallenge -> "🔊" to "Listen and Match!"
            }
            Text(text = emoji, fontSize = 40.sp)
            Text(text = title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF33691E))

            Spacer(modifier = Modifier.height(10.dp))

            // Dot progress indicator instead of plain "Question X of 5" text.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(SESSION_LENGTH) { index ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                if (index <= questionsCompleted) Color(0xFF43A047) else Color.White.copy(alpha = 0.6f),
                                shape = CircleShape,
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Central Display -- a big white "sticker" card so the shape/color/sound-button
            // pops against the jungle background instead of floating on it directly.
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Box(modifier = Modifier.size(200.dp).padding(20.dp), contentAlignment = Alignment.Center) {
                    when (val c = currentChallenge) {
                        is Challenge.ShapeChallenge -> ShapeDrawer(c.type)
                        is Challenge.ColorChallenge -> Box(
                            modifier = Modifier.fillMaxSize().background(c.item.color, RoundedCornerShape(28.dp))
                        )
                        is Challenge.SoundChallenge -> Button(
                            onClick = { playSoundPrompt(c.letter) },
                            modifier = Modifier.size(100.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = Color(0xFF4A3800)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Options
            val options: List<String> = remember(currentChallenge) {
                when (val c = currentChallenge) {
                    is Challenge.ShapeChallenge -> (listOf(c.type.displayName) + ShapeType.entries.filter { it != c.type }.shuffled().take(2).map { it.displayName }).shuffled()
                    is Challenge.ColorChallenge -> (listOf(c.item.name) + learningColors.filter { it != c.item }.shuffled().take(2).map { it.name }).shuffled()
                    is Challenge.SoundChallenge -> (listOf(c.letter) + ('A'..'Z').map { it.toString() }.filter { it != c.letter }.shuffled().take(3)).shuffled()
                }
            }

            if (currentChallenge is Challenge.SoundChallenge) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        options.take(2).forEachIndexed { i, option ->
                            SscOptionCard(text = option, colorIndex = i, big = true) {
                                val isCorrect = option == (currentChallenge as Challenge.SoundChallenge).letter
                                registerAttempt(isCorrect)
                                if (isCorrect) handleCorrect("That's $option!") else handleWrong("Try again!")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        options.drop(2).forEachIndexed { i, option ->
                            SscOptionCard(text = option, colorIndex = i + 2, big = true) {
                                val isCorrect = option == (currentChallenge as Challenge.SoundChallenge).letter
                                registerAttempt(isCorrect)
                                if (isCorrect) handleCorrect("That's $option!") else handleWrong("Try again!")
                            }
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.forEachIndexed { i, option ->
                        Box(modifier = Modifier.weight(1f)) {
                            SscOptionCard(text = option, colorIndex = i, big = false, fillWidth = true) {
                                val isCorrect = when (val c = currentChallenge) {
                                    is Challenge.ShapeChallenge -> option == c.type.displayName
                                    is Challenge.ColorChallenge -> option == c.item.name
                                    else -> false
                                }
                                registerAttempt(isCorrect)
                                if (isCorrect) handleCorrect("Correct!") else handleWrong("Oops! Try again.")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            if (feedbackText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isCorrectFeedback) Color(0xFF66BB6A).copy(alpha = 0.2f) else Color(0xFFEF5350).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = feedbackText,
                        fontSize = 18.sp,
                        color = if (isCorrectFeedback) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isCorrectFeedback && feedbackText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { nextChallenge() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(52.dp),
                ) {
                    Text(if (questionsCompleted + 1 >= SESSION_LENGTH) "See Results ⭐" else "Next Challenge ⭐", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Back to Menu", color = Color(0xFF33691E))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        AnswerReactionOverlay(reaction = reaction) { reaction = AnswerReaction.NONE }
        StreakCelebrationOverlay(visible = showStreakCelebration) { showStreakCelebration = false }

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

/** A big, colorful, slightly-elevated tap target for one answer option. */
@Composable
private fun SscOptionCard(text: String, colorIndex: Int, big: Boolean, fillWidth: Boolean = false, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (pressed) 0.94f else 1f, label = "sscOptionScale")
    val bg = OPTION_COLORS[colorIndex % OPTION_COLORS.size]
    val onBg = OPTION_COLORS_DARK[colorIndex % OPTION_COLORS_DARK.size]

    val sizeModifier = if (big) {
        Modifier.size(100.dp)
    } else {
        (if (fillWidth) Modifier.fillMaxWidth() else Modifier).height(72.dp)
    }

    Card(
        modifier = sizeModifier.scale(scale),
        shape = RoundedCornerShape(if (big) 24.dp else 20.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = {
            pressed = true
            onClick()
        },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = text, fontSize = if (big) 34.sp else 18.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
        }
    }

    LaunchedEffect(pressed) {
        if (pressed) {
            kotlinx.coroutines.delay(120)
            pressed = false
        }
    }
}
