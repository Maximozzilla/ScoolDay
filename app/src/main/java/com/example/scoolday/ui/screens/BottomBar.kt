package com.example.scoolday.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * Standard bottom navigation shown on every screen (wired in once via MainActivity's
 * Scaffold, same as sCoolDayTopBar): Home (progress summary), Games (subject/game picker),
 * Achievements (trophy milestones), Settings (sound toggle, grade change). There's no
 * standalone Back item any more -- most screens already have their own in-content Back
 * control, which freed up the slot for Achievements/Settings. Uses the app's Material 3
 * surface/primary tones (see ui/theme/Theme.kt) instead of a one-off color.
 */
@Composable
fun sCoolDayBottomBar(navController: NavController, currentRoute: String?) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = {
                navController.navigate("dashboard") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = navBarItemColors()
        )
        NavigationBarItem(
            selected = currentRoute == "main_menu",
            onClick = {
                navController.navigate("main_menu") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Games") },
            label = { Text("Games") },
            colors = navBarItemColors()
        )
        NavigationBarItem(
            selected = currentRoute == "achievements",
            onClick = {
                navController.navigate("achievements") {
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements") },
            label = { Text("Achievements") },
            colors = navBarItemColors()
        )
        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = {
                navController.navigate("settings") {
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            colors = navBarItemColors()
        )
    }
}

@Composable
private fun navBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer
)
