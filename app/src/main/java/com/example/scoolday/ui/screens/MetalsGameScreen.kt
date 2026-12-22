package com.example.scoolday.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.R
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.ClassificationItem
import com.example.scoolday.data.Session
import com.example.scoolday.data.buildDeck
import com.example.scoolday.data.metalsNonMetalsPool
import com.example.scoolday.data.livingNonLivingPool
import com.example.scoolday.data.physicalChemicalChangePool
import com.example.scoolday.data.gameTypeForRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val START_LIVES = 3
private const val ROUND_ITEMS = 12
private const val CORRECT_XP = 3

/**
 * A standalone Chemistry classification game: tap whether each item is a Metal or a
 * Non-metal (CBSE Class 8/10 "Metals and Non-metals" chapter). Separate from
 * ConductorsGameScreen per the user's request for two distinct games rather than one
 * game with two rounds -- each has its own item pool and its own anti-repeat history.
 */
@Composable
fun MetalsGameScreen(navController: NavController) {
    ClassificationGameScreen(
        navController = navController,
        gameKey = "metals_game",
        title = "Metals vs Non-metals",
        emoji = "🧪",
        categoryATrue = "Metal",
        categoryBFalse = "Non-metal",
        pool = metalsNonMetalsPool,
        accent = Color(0xFFD6B3FF)
    )
}

@Composable
fun ConductorsGameScreen(navController: NavController) {
    ClassificationGameScreen(
        navController = navController,
        gameKey = "conductors_game",
        title = "Conductors vs Non-conductors",
        emoji = "⚡",
        categoryATrue = "Conductor",
        categoryBFalse = "Non-conductor",
        pool = com.example.scoolday.data.conductorsPool,
        accent = Color(0xFFFFD54F)
    )
}

@Composable
fun LabSortScreen(navController: NavController, grade: com.example.scoolday.data.Grade?) {
    val useLiving = grade == null || grade.ordinal <= com.example.scoolday.data.Grade.G7.ordinal
    if (useLiving) {
        ClassificationGameScreen(
            navController = navController,
            gameKey = "labsort_living_game",
            title = "Lab Sort: Living vs Non-living",
            emoji = "\uD83E\uDDEA",
            categoryATrue = "Living",
            categoryBFalse = "Non-living",
            pool = livingNonLivingPool,
            accent = Color(0xFFA5D6A7)
        )
    } else {
        ClassificationGameScreen(
            navController = navController,
            gameKey = "labsort_change_game",
            title = "Lab Sort: Physical vs Chemical Change",
            emoji = "\uD83E\uDDEA",
            categoryATrue = "Physical",
            categoryBFalse = "Chemical",
            pool = physicalChemicalChangePool,
            accent = Color(0xFFA5D6A7)
        )
    }
}

@Composable
fun ClassificationGameScreen(
    navController: NavController,
    gameKey: String,
    title: String,
    emoji: String,
    categoryATrue: String,
    categoryBFalse: String,
    pool: List<ClassificationItem>,
    accent: Color
) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    var attemptId by remember { mutableIntStateOf(0) }

    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
    }
    val coinSoundId = remember { soundPool.load(context, R.raw.coin, 1) }
    val crashSoundId = remember { soundPool.load(context, R.raw.crash, 1) }
    DisposableEffect(Unit) { onDispose { soundPool.release() } }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        key(attemptId) {
            ClassificationRound(
                app = app,
                gameKey = gameKey,
                title = title,
                emoji = emoji,
                categoryATrue = categoryATrue,
                categoryBFalse = categoryBFalse,
                pool = pool,
                accent = accent,
                soundEnabled = session.soundEnabled,
                voiceId = session.voiceId,
                onCorrect = { if (session.soundEnabled) soundPool.play(coinSoundId, 0.9f, 0.9f, 1, 0, 1f) },
                onWrong = { if (session.soundEnabled) soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f) },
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
private fun ClassificationRound(
    app: sCoolDayApplication,
    gameKey: String,
    title: String,
    emoji: String,
    categoryATrue: String,
    categoryBFalse: String,
    pool: List<ClassificationItem>,
    accent: Color,
    soundEnabled: Boolean,
    voiceId: String?,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var lives by remember { mutableIntStateOf(START_LIVES) }
    var score by remember { mutableIntStateOf(0) }
    var xpEarned by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var xpAwarded by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var lastPickCorrect by remember { mutableStateOf<Boolean?>(null) }

    val deck = remember { mutableStateListOf<ClassificationItem>() }
    val shownIds = remember { mutableSetOf<String>() }
    var deckReady by remember { mutableStateOf(false) }
    var currentItem by remember { mutableStateOf<ClassificationItem?>(null) }

    LaunchedEffect(Unit) {
        val lastShown = app.sessionManager.lastShown(gameKey)
        deck.clear()
        deck.addAll(buildDeck(pool, { it.id }, lastShown))
        deckReady = true
        if (deck.isNotEmpty()) {
            val q = deck.removeAt(0)
            shownIds.add(q.id)
            currentItem = q
        } else {
            running = false
        }
    }

    LaunchedEffect(currentItem, soundEnabled) {
        val item = currentItem
        if (item != null && soundEnabled) {
            app.speak(item.label, voiceId)
        }
    }

    LaunchedEffect(running) {
        if (!running) {
            app.sessionManager.saveShown(gameKey, shownIds.toSet())
            if (!xpAwarded) {
                xpAwarded = true
                if (xpEarned > 0) app.sessionManager.addXp(xpEarned)
                app.sessionManager.recordGameTypeCompleted(gameTypeForRoute(gameKey))
            }
        }
    }

    fun endOrAdvance(nextAnswered: Int) {
        answered = nextAnswered
        if (lives <= 0 || nextAnswered >= ROUND_ITEMS || deck.isEmpty()) {
            running = false
            currentItem = null
        } else {
            val next = deck.removeAt(0)
            shownIds.add(next.id)
            currentItem = next
        }
    }

    fun handleChoice(pickedTrue: Boolean) {
        val item = currentItem ?: return
        if (!running || lastPickCorrect != null) return
        val correct = pickedTrue == item.isCategoryA
        lastPickCorrect = correct
        if (correct) {
            score += 1
            xpEarned += CORRECT_XP
            feedback = "Correct!"
            onCorrect()
            if (soundEnabled) app.speakCorrectFeedback(voiceId)
        } else {
            lives -= 1
            feedback = "Not quite -- ${item.label} is ${if (item.isCategoryA) categoryATrue else categoryBFalse}"
            onWrong()
            if (soundEnabled) app.speakWrongFeedback(voiceId)
        }
    }

    LaunchedEffect(lastPickCorrect) {
        if (lastPickCorrect != null) {
            delay(700)
            lastPickCorrect = null
            feedback = null
            endOrAdvance(answered + 1)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$emoji $title", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Item ${answered + 1} of $ROUND_ITEMS",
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

        Spacer(modifier = Modifier.height(24.dp))

        val item = currentItem
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(accent.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (item != null) {
                Card(
                    modifier = Modifier.padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = item.emoji, fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.label,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        feedback?.let { msg ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = msg,
                                color = if (lastPickCorrect == true) Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (running) {
                CircularProgressIndicator()
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { handleChoice(true) },
                enabled = running && item != null && lastPickCorrect == null,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(categoryATrue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { handleChoice(false) },
                enabled = running && item != null && lastPickCorrect == null,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(categoryBFalse, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onBackToMenu) {
            Text("Back to Menu")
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
                        text = if (lives <= 0) "Out of Lives!" else "Round Complete!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Correct: $score / ${answered.coerceAtMost(ROUND_ITEMS)}", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "XP Earned: $xpEarned",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Play Again", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onBackToMenu, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Back to Menu", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
