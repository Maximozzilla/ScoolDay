package com.example.scoolday.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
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
import com.example.scoolday.ui.components.LetterButton
import java.util.*

@Composable
fun PhoneticMatchScreen(navController: NavController) {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var targetLetter by remember { mutableStateOf("A") }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(Color.Black) }

    val praises = listOf("Awesome!", "Great Job!", "Perfect!", "Well done!", "You're a star!")
    val encourages = listOf("Almost there!", "Give it another try!", "You can do it!")

    DisposableEffect(Unit) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Initial target
                targetLetter = ('A'..'Z').random().toString()
            }
        }
        // Slower pace for kids (1.0 is normal)
        ttsInstance.setSpeechRate(0.7f)
        // Slightly higher pitch for a friendlier tone
        ttsInstance.setPitch(1.2f)
        ttsInstance.language = Locale.US
        tts = ttsInstance
        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    val options = remember(targetLetter) {
        (listOf(targetLetter) + ('A'..'Z').map { it.toString() }.filter { it != targetLetter }.shuffled().take(3))
            .shuffled()
    }

    fun playPrompt() {
        tts?.speak("Can you find the letter $targetLetter?", TextToSpeech.QUEUE_FLUSH, null, null)
    }

    LaunchedEffect(targetLetter) {
        playPrompt()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Listen and Match!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { playPrompt() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Hear Sound Again")
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Grid of 4 options
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                options.take(2).forEach { option ->
                    LetterButton(option) {
                        if (option == targetLetter) {
                            val praise = praises.random()
                            feedbackText = "$praise That's $targetLetter!"
                            feedbackColor = Color(0xFF4CAF50)
                            tts?.speak("$praise You found the letter $targetLetter!", TextToSpeech.QUEUE_FLUSH, null, null)
                        } else {
                            val encourage = encourages.random()
                            feedbackText = encourage
                            feedbackColor = Color(0xFFF44336)
                            tts?.speak(encourage, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                options.drop(2).forEach { option ->
                    LetterButton(option) {
                        if (option == targetLetter) {
                            val praise = praises.random()
                            feedbackText = "$praise That's $targetLetter!"
                            feedbackColor = Color(0xFF4CAF50)
                            tts?.speak("$praise You found the letter $targetLetter!", TextToSpeech.QUEUE_FLUSH, null, null)
                        } else {
                            val encourage = encourages.random()
                            feedbackText = encourage
                            feedbackColor = Color(0xFFF44336)
                            tts?.speak(encourage, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(text = feedbackText, fontSize = 20.sp, color = feedbackColor, fontWeight = FontWeight.Medium)
        
        if (feedbackText.startsWith("Great")) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                targetLetter = ('A'..'Z').random().toString()
                feedbackText = ""
            }) {
                Text("Next Letter")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
        }
    }
}
