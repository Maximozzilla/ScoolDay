package com.example.scoolday.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.data.ShapeType
import com.example.scoolday.ui.components.ShapeDrawer

@Composable
fun ShapesScreen(navController: NavController) {
    var currentShape by remember { mutableStateOf(ShapeType.entries.random()) }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(Color.Black) }

    val options = remember(currentShape) {
        (listOf(currentShape) + ShapeType.entries.filter { it != currentShape }.shuffled().take(2))
            .shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Which shape is this?", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(48.dp))

        Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            ShapeDrawer(shapeType = currentShape)
        }

        Spacer(modifier = Modifier.height(64.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { option ->
                Button(
                    onClick = {
                        if (option == currentShape) {
                            feedbackText = "Correct! It's a ${option.displayName}!"
                            feedbackColor = Color(0xFF4CAF50)
                        } else {
                            feedbackText = "Try again!"
                            feedbackColor = Color(0xFFF44336)
                        }
                    },
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = option.displayName, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(text = feedbackText, fontSize = 20.sp, color = feedbackColor, fontWeight = FontWeight.Medium)

        if (feedbackText.startsWith("Correct")) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                var next = ShapeType.entries.random()
                while (next == currentShape) next = ShapeType.entries.random()
                currentShape = next
                feedbackText = ""
            }) {
                Text("Next Shape")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
        }
    }
}
