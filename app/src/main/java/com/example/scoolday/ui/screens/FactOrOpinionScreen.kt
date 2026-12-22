package com.example.scoolday.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.scoolday.data.factOrOpinionPool

/**
 * Fact or Opinion Sorter: reuses the tap-to-classify engine originally built for Chemistry
 * (ClassificationGameScreen, see MetalsGameScreen.kt) with "Fact" / "Opinion" as the two
 * categories instead of Metal / Non-metal.
 */
@Composable
fun FactOrOpinionScreen(navController: NavController) {
    ClassificationGameScreen(
        navController = navController,
        gameKey = "factoropinion_game",
        title = "Fact or Opinion",
        emoji = "🧠",
        categoryATrue = "Fact",
        categoryBFalse = "Opinion",
        pool = factOrOpinionPool,
        accent = Color(0xFF80CBC4)
    )
}
