package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.SubcomposeAsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import com.example.scoolday.sCoolDayApplication
import kotlinx.coroutines.launch

data class QuizItem(val letter: String, val imageUrl: String, val name: String)

private const val SESSION_LENGTH = 5

val quizItems = listOf(
    QuizItem("A", "https://images.unsplash.com/photo-1567306226416-28f0efdc88ce?q=80&w=400&h=400&auto=format&fit=crop", "Apple"),
    QuizItem("B", "https://images.unsplash.com/photo-1580087444694-06043d0fba85?q=80&w=400&h=400&auto=format&fit=crop", "Ball"),
    QuizItem("C", "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=400&h=400&auto=format&fit=crop", "Cat"),
    QuizItem("D", "https://images.unsplash.com/photo-1517849845537-4d257902454a?q=80&w=400&h=400&auto=format&fit=crop", "Dog"),
    QuizItem("E", "https://images.unsplash.com/photo-1582722872445-44c501f3c8b7?q=80&w=400&h=400&auto=format&fit=crop", "Egg"),
    QuizItem("F", "https://images.unsplash.com/photo-1524704654690-b56c05c78a00?q=80&w=400&h=400&auto=format&fit=crop", "Fish"),
    QuizItem("G", "https://images.unsplash.com/photo-1533228892524-217c7295197b?q=80&w=400&h=400&auto=format&fit=crop", "Grapes"),
    QuizItem("H", "https://images.unsplash.com/photo-1518717758536-85ae29035b6d?q=80&w=400&h=400&auto=format&fit=crop", "Horse"),
    QuizItem("I", "https://images.unsplash.com/photo-1505322022379-7c3353ee6291?q=80&w=400&h=400&auto=format&fit=crop", "Igloo"),
    QuizItem("J", "https://images.unsplash.com/photo-1577744486770-020ab432da67?q=80&w=400&h=400&auto=format&fit=crop", "Jar"),
    QuizItem("K", "https://images.unsplash.com/photo-1563820250583-5c8c9a4439c0?q=80&w=400&h=400&auto=format&fit=crop", "King"),
    QuizItem("L", "https://images.unsplash.com/photo-1546182990-dffeafbe841d?q=80&w=400&h=400&auto=format&fit=crop", "Lion"),
    QuizItem("M", "https://images.unsplash.com/photo-1519052537078-e6302a4968d4?q=80&w=400&h=400&auto=format&fit=crop", "Monkey"),
    QuizItem("N", "https://images.unsplash.com/photo-1518717758536-85ae29035b6d?q=80&w=400&h=400&auto=format&fit=crop", "Nose"),
    QuizItem("O", "https://images.unsplash.com/photo-1562690862-30bb54a65b4f?q=80&w=400&h=400&auto=format&fit=crop", "Owl"),
    QuizItem("P", "https://images.unsplash.com/photo-1516734212186-a967f81ad0d7?q=80&w=400&h=400&auto=format&fit=crop", "Pig")
)

@Composable
fun GuessLetterScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var remainingIndices by remember { mutableStateOf(quizItems.indices.shuffled()) }
    var currentIndex by remember { mutableIntStateOf(remainingIndices.first()) }

    var feedbackText by remember { mutableStateOf("") }
    var isCorrectFeedback by remember { mutableStateOf(true) }

    var questionsCompleted by remember { mutableIntStateOf(0) }
    var correctAttempts by remember { mutableIntStateOf(0) }
    var totalAttempts by remember { mutableIntStateOf(0) }

    val currentItem = quizItems[currentIndex]
    val options = remember(currentIndex) {
        val distractors = quizItems.map { it.letter }
            .filter { it != currentItem.letter }
            .distinct()
            .shuffled()
            .take(2)
        (listOf(currentItem.letter) + distractors).shuffled()
    }

    LaunchedEffect(currentIndex, session.soundEnabled) {
        if (session.soundEnabled) app.speak("What letter does ${currentItem.name} start with?", session.voiceId)
    }

    fun nextObject() {
        val nextCompleted = questionsCompleted + 1
        if (nextCompleted >= SESSION_LENGTH) {
            navController.navigate("game_result/guess_letter/$correctAttempts/$totalAttempts") {
                popUpTo("guess_letter") { inclusive = true }
            }
            return
        }
        questionsCompleted = nextCompleted
        val nextList = remainingIndices.drop(1)
        remainingIndices = if (nextList.isEmpty()) quizItems.indices.shuffled() else nextList
        currentIndex = remainingIndices.first()
        feedbackText = ""
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "What letter does this start with?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(text = "Question ${questionsCompleted + 1} of $SESSION_LENGTH", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.size(250.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            SubcomposeAsyncImage(
                model = currentItem.imageUrl,
                contentDescription = currentItem.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    }
                },
                error = {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.ImageNotSupported,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { nextObject() }) {
                            Text("Try Another One")
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { option ->
                Button(
                    onClick = {
                        totalAttempts++
                        if (option == currentItem.letter) {
                            correctAttempts++
                            feedbackText = "Correct! It's ${currentItem.name}!"
                            isCorrectFeedback = true
                            if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                        } else {
                            feedbackText = "Try Again!"
                            isCorrectFeedback = false
                            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                        }
                    },
                    modifier = Modifier.size(80.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = option, fontSize = 28.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = feedbackText,
            fontSize = 20.sp,
            color = if (isCorrectFeedback) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Medium
        )

        if (feedbackText.startsWith("Correct")) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { nextObject() }) {
                Text(if (questionsCompleted + 1 >= SESSION_LENGTH) "See Results" else "Next Object")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
        }
        Spacer(modifier = Modifier.height(16.dp))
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
