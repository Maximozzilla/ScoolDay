package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.data.learningColors

@Composable
fun ColorsScreen(navController: NavController) {
    var currentIndex by remember { mutableIntStateOf(learningColors.indices.random()) }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(Color.Black) }

    val currentItem = learningColors[currentIndex]
    val options = remember(currentIndex) {
        (listOf(currentItem) + learningColors.filter { it != currentItem }.shuffled().take(2))
            .shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "What color is this?", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .background(currentItem.color, RoundedCornerShape(32.dp))
                .padding(16.dp)
        )

        Spacer(modifier = Modifier.height(64.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { option ->
                Button(
                    onClick = {
                        if (option == currentItem) {
                            feedbackText = "Correct! That's ${option.name}!"
                            feedbackColor = Color(0xFF4CAF50)
                        } else {
                            feedbackText = "Try again!"
                            feedbackColor = Color(0xFFF44336)
                        }
                    },
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = option.name, fontSize = 18.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(text = feedbackText, fontSize = 20.sp, color = feedbackColor, fontWeight = FontWeight.Medium)

        if (feedbackText.startsWith("Correct")) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                var nextIndex = learningColors.indices.random()
                while (nextIndex == currentIndex) nextIndex = learningColors.indices.random()
                currentIndex = nextIndex
                feedbackText = ""
            }) {
                Text("Next Color")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
        }
    }
}
