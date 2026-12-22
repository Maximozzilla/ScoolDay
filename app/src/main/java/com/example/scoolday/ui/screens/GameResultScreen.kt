package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Subject
import com.example.scoolday.data.Xp
import com.example.scoolday.data.gameTypeForRoute

/**
 * Shared end-of-game screen. Every game navigates here with its raw correct/total counts
 * instead of showing its own ad hoc "you win" UI. XP is awarded and saved to this device's
 * local profile here -- there's no backend/account system, so this never fails offline.
 * Sharing now lives only on the dashboard (see StudentDashboardScreen.kt), which has the
 * student's running total score rather than just one round's result.
 */
@Composable
fun GameResultScreen(
    navController: NavController,
    gameRoute: String,
    correctAnswers: Int,
    totalQuestions: Int
) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication

    var newTotalXp by remember { mutableIntStateOf(0) }
    var saved by remember { mutableStateOf(false) }

    val xpEarned = Xp.xpForResult(correctAnswers)
    // Most game routes end in "_<SUBJECT_NAME>" (e.g. "mcq_game_MATH", "truefalse_game_LIFE_SKILLS"),
    // so the subject can be recovered from the route itself without every game screen
    // needing to pass it along separately. Games with no subject (arcade minigames, Simon
    // Says, Word Scramble, etc.) simply won't match any suffix, which is fine -- their XP
    // still counts toward the total and grade, just not toward Subject Mastery trophies.
    val subject = remember(gameRoute) { Subject.entries.firstOrNull { gameRoute.endsWith("_${it.name}") } }
    val isPerfectRound = totalQuestions > 0 && correctAnswers == totalQuestions

    LaunchedEffect(gameRoute, correctAnswers, totalQuestions) {
        newTotalXp = app.sessionManager.addXp(xpEarned, subject)
        if (isPerfectRound) {
            app.sessionManager.incrementPerfectRounds()
        }
        app.sessionManager.incrementGamesPlayed()
        // Powers the graduation-certificate checklist (see data/Graduation.kt) -- recorded
        // regardless of score, since finishing the round is what counts here.
        app.sessionManager.recordGameTypeCompleted(gameTypeForRoute(gameRoute))
        // Powers the "good passing score" requirement on graduation certificates -- see
        // SessionManager.recordQuizAccuracy and data/Graduation.kt.
        app.sessionManager.recordQuizAccuracy(correctAnswers, totalQuestions)
        saved = true
    }

    val accuracy = if (totalQuestions > 0) (correctAnswers * 100) / totalQuestions else 0
    val newLevel = Xp.levelFor(newTotalXp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(MaterialTheme.colorScheme.tertiary, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Great Job!",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ResultRow("Score", "$correctAnswers / $totalQuestions")
                ResultRow("Accuracy", "$accuracy%")
                ResultRow("XP Earned", "+$xpEarned XP")

                Spacer(modifier = Modifier.height(16.dp))

                if (saved) {
                    Text(
                        "You're now Level $newLevel with $newTotalXp XP!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Saving your progress...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate(gameRoute) {
                    popUpTo("dashboard")
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Play Again", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                navController.navigate("main_menu") {
                    popUpTo("dashboard")
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Back to Menu", fontSize = 18.sp)
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
