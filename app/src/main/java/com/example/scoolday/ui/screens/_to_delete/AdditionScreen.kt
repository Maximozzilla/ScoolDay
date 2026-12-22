package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.ui.components.VisualNumber
import kotlinx.coroutines.launch
import kotlin.random.Random

// Number of questions in one play session before results are reported and saved.
private const val SESSION_LENGTH = 5

@Composable
fun AdditionScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()

    var num1 by remember { mutableIntStateOf(Random.nextInt(1, 6)) }
    var num2 by remember { mutableIntStateOf(Random.nextInt(1, 5)) }
    var feedbackText by remember { mutableStateOf("") }
    var isCorrectFeedback by remember { mutableStateOf(true) }

    var questionsCompleted by remember { mutableIntStateOf(0) }
    var correctAttempts by remember { mutableIntStateOf(0) }
    var totalAttempts by remember { mutableIntStateOf(0) }

    val correctAnswer = num1 + num2
    val options = remember(num1, num2) {
        (listOf(correctAnswer) + (1..10).filter { it != correctAnswer }.shuffled().take(2))
            .shuffled()
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "How many in total?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Question ${questionsCompleted + 1} of $SESSION_LENGTH", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            VisualNumber(num1, MaterialTheme.colorScheme.primary)
            Text(text = " + ", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            VisualNumber(num2, MaterialTheme.colorScheme.secondary)
            Text(text = " = ?", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(64.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { option ->
                Button(
                    onClick = {
                        totalAttempts++
                        if (option == correctAnswer) {
                            correctAttempts++
                            feedbackText = "Well done! $num1 + $num2 = $correctAnswer"
                            isCorrectFeedback = true
                            if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
                        } else {
                            feedbackText = "Count again!"
                            isCorrectFeedback = false
                            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
                        }
                    },
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(text = option.toString(), fontSize = 28.sp)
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

        if (feedbackText.startsWith("Well done")) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                val nextCompleted = questionsCompleted + 1
                if (nextCompleted >= SESSION_LENGTH) {
                    navController.navigate("game_result/addition/$correctAttempts/$totalAttempts") {
                        popUpTo("addition") { inclusive = true }
                    }
                } else {
                    questionsCompleted = nextCompleted
                    num1 = Random.nextInt(1, 6)
                    num2 = Random.nextInt(1, 5)
                    feedbackText = ""
                }
            }) {
                Text(if (questionsCompleted + 1 >= SESSION_LENGTH) "See Results" else "Next Question")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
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
