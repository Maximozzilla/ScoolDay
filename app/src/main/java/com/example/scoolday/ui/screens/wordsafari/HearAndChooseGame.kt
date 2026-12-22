package com.example.scoolday.ui.screens.wordsafari

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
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
fun HearAndChooseGame(level: SafariLevel, navController: NavController, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var wordIndex by remember { mutableIntStateOf(0) }
    val currentWord = level.words[wordIndex]

    val options = remember(currentWord) {
        (listOf(currentWord) + level.words.filter { it != currentWord }.shuffled().take(2))
            .shuffled()
    }

    var feedbackText by remember { mutableStateOf("") }
    var isCorrectFeedback by remember { mutableStateOf(true) }
    var wordsCompleted by remember { mutableIntStateOf(0) }

    fun playPrompt() {
        if (session.soundEnabled) app.speak("Can you find the ${currentWord.word}?", session.voiceId)
    }

    LaunchedEffect(currentWord, session.soundEnabled) {
        feedbackText = ""
        playPrompt()
    }

    fun advance() {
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
                "Hear & Choose",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text("⭐ ${wordIndex + 1}/${level.words.size}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { playPrompt() },
            modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Icon(
                Icons.Default.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }

        Spacer(modifier = Modifier.height(64.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                OptionCard(option) {
                    if (option == currentWord) {
                        feedbackText = "Amazing! It's a ${option.word}!"
                        isCorrectFeedback = true
                        if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                    } else {
                        feedbackText = "Try again!"
                        isCorrectFeedback = false
                        if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = feedbackText,
            fontSize = 24.sp,
            color = if (isCorrectFeedback) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )

        if (feedbackText.startsWith("Amazing")) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { advance() }) {
                Text("Next Word ⭐", fontSize = 20.sp)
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
fun OptionCard(option: SafariWord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(option.emoji, fontSize = 60.sp)
        }
    }
}
