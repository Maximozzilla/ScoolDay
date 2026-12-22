package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.scoolday.data.Grade
import com.example.scoolday.ui.theme.sCoolDayOnTile
import kotlinx.coroutines.launch

// Same bright crayon-box palette as MainMenuScreen's TILE_* colors (see Theme.kt) so the
// grade picker feels like the same cheerful, school-appropriate app.
private data class GradeCard(val grade: Grade, val emoji: String, val color: Color)

private val gradeCards = listOf(
    GradeCard(Grade.KG, "🧸", Color(0xFFFFCB6B)),
    GradeCard(Grade.G1, "1️⃣", Color(0xFFA9D3FF)),
    GradeCard(Grade.G2, "2️⃣", Color(0xFF80E9D3)),
    GradeCard(Grade.G3, "3️⃣", Color(0xFFFFF176)),
    GradeCard(Grade.G4, "4️⃣", Color(0xFFC9A6FF)),
    GradeCard(Grade.G5, "5️⃣", Color(0xFFFF9EC4)),
    GradeCard(Grade.G6, "6️⃣", Color(0xFF8FE3A0)),
    GradeCard(Grade.G7, "7️⃣", Color(0xFFFFB37A)),
    GradeCard(Grade.G8, "8️⃣", Color(0xFF9FC8FF)),
    GradeCard(Grade.G9, "9️⃣", Color(0xFFE3A6FF)),
    GradeCard(Grade.G10, "🔟", Color(0xFFFFE28A)),
    GradeCard(Grade.G11, "🎓", Color(0xFFB5EAD7)),
    GradeCard(Grade.G12, "🏁", Color(0xFFFFC4C4)),
)

/**
 * Shown once (before the dashboard) until the student picks a grade. The chosen grade is
 * saved locally and filters everything downstream: KG keeps its own hand-built games,
 * while Grade 1-5 pull grade-appropriate content from QuestionBank via the generic game
 * engine (MultipleChoiceGameScreen, TrueFalseGameScreen, MatchingGameScreen, MathChallengeScreen).
 */
@Composable
fun GradeSelectionScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Which grade are you in?",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = "We'll pick the right games for you",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(gradeCards) { card ->
                Card(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable {
                            scope.launch {
                                app.sessionManager.setGrade(card.grade)
                                // Clear the whole back stack, not just "grade_gate": this
                                // screen is reachable both from the cold-start gate and
                                // later from "Change grade" on the dashboard/main menu, and
                                // "grade_gate" only exists on the backstack in the first case.
                                navController.navigate("dashboard") {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = card.color),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = card.emoji, fontSize = 46.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = card.grade.label,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = sCoolDayOnTile,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
