package com.example.scoolday.ui.screens.wordsafari

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.scoolday.ui.screens.VoiceOverToggle
import kotlinx.coroutines.launch

@Composable
fun BuildWordGame(level: SafariLevel, navController: NavController, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var wordIndex by remember { mutableIntStateOf(0) }
    val currentWord = level.words[wordIndex]

    var assembledLetters by remember { mutableStateOf("") }
    var jumbledLetters by remember(currentWord) {
        mutableStateOf(currentWord.word.toList().shuffled())
    }

    var showCelebration by remember { mutableStateOf(false) }
    var wordsCompleted by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentWord, session.soundEnabled) {
        assembledLetters = ""
        showCelebration = false
        if (session.soundEnabled) app.speak("Can you build the word ${currentWord.word}?", session.voiceId)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                level.name,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text("⭐ ${wordIndex + 1}/${level.words.size}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Animal Emoji Display
        Text(
            text = currentWord.emoji,
            fontSize = 120.sp,
            modifier = Modifier.animateContentSize()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Assembled Word Display
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(80.dp)
        ) {
            currentWord.word.forEachIndexed { index, char ->
                val letter = assembledLetters.getOrNull(index)?.toString() ?: ""
                LetterSlot(letter)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        if (showCelebration) {
            Celebration(currentWord) {
                val nextCompleted = wordsCompleted + 1
                if (wordIndex < level.words.size - 1) {
                    wordsCompleted = nextCompleted
                    wordIndex++
                } else {
                    navController.navigate("game_result/word_safari/$nextCompleted/${level.words.size}") {
                        popUpTo("word_safari") { inclusive = true }
                    }
                }
            }
        } else {
            // Jumbled Letters Selection
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                jumbledLetters.forEachIndexed { index, char ->
                    LetterButton(char.toString()) {
                        val expectedLetter = currentWord.word[assembledLetters.length]
                        if (char == expectedLetter) {
                            assembledLetters += char
                            if (session.soundEnabled) app.speak(char.toString(), session.voiceId)

                            if (assembledLetters == currentWord.word) {
                                if (session.soundEnabled) app.speak(currentWord.word, session.voiceId)
                                showCelebration = true
                            }
                        } else {
                            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                        }
                    }
                }
            }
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

@Composable
fun LetterSlot(letter: String) {
    Surface(
        modifier = Modifier.size(60.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (letter.isEmpty()) ButtonDefaults.outlinedButtonBorder else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(letter, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun LetterButton(letter: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(70.dp)
            .clickable { onClick() },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondary,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(letter, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}

@Composable
fun Celebration(word: SafariWord, onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Amazing! You built ${word.word}!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNext,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Next Word ⭐", fontSize = 20.sp, modifier = Modifier.padding(8.dp))
        }
    }
}
