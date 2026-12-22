package com.example.scoolday.ui.screens.wordsafari

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordSafariScreen(navController: NavController) {
    var selectedLevel by remember { mutableStateOf<SafariLevel?>(null) }
    var selectedGameType by remember { mutableStateOf<SafariGameType?>(null) }

    if (selectedLevel == null) {
        LevelSelector(navController) { selectedLevel = it }
    } else if (selectedGameType == null) {
        GameTypeSelector(selectedLevel!!) {
            if (it == null) selectedLevel = null
            else selectedGameType = it
        }
    } else {
        when (selectedGameType) {
            SafariGameType.BUILD_WORD -> BuildWordGame(selectedLevel!!, navController) { selectedGameType = null }
            SafariGameType.HEAR_CHOOSE -> HearAndChooseGame(selectedLevel!!, navController) { selectedGameType = null }
            SafariGameType.MATCH_PICTURE -> MatchWordToPictureGame(selectedLevel!!, navController) { selectedGameType = null }
            null -> {}
        }
    }
}

@Composable
fun GameTypeSelector(level: SafariLevel, onGameSelected: (SafariGameType?) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Level ${level.id}: ${level.name}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(32.dp))

        GameTypeButton(
            "Build the Word", Icons.Default.Edit,
            MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            onGameSelected(SafariGameType.BUILD_WORD)
        }
        Spacer(modifier = Modifier.height(16.dp))
        GameTypeButton(
            "Hear & Choose", Icons.Default.VolumeUp,
            MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer
        ) {
            onGameSelected(SafariGameType.HEAR_CHOOSE)
        }
        Spacer(modifier = Modifier.height(16.dp))
        GameTypeButton(
            "Match Picture", Icons.Default.Image,
            MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            onGameSelected(SafariGameType.MATCH_PICTURE)
        }

        Spacer(modifier = Modifier.height(48.dp))
        TextButton(onClick = { onGameSelected(null) }) {
            Text("Back to Levels", fontSize = 18.sp)
        }
    }
}

@Composable
fun GameTypeButton(title: String, icon: ImageVector, color: Color, onColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Icon(icon, contentDescription = null, tint = onColor, modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelector(navController: NavController, onLevelSelected: (SafariLevel) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Word Safari 🦁", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Choose a jungle level to explore!",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(safariLevels) { level ->
                LevelCard(level) { onLevelSelected(level) }
            }
        }
    }
}

@Composable
fun LevelCard(level: SafariLevel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(level.color)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(level.id.toString(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(level.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B22))
                Text("${level.words.size} Words to learn", fontSize = 14.sp, color = Color(0xFF46464F))
            }
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD600))
        }
    }
}
