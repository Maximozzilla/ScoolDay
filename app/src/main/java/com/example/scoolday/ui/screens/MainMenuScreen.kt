package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.Subject
import com.example.scoolday.ui.theme.sCoolDayOnTile

data class GameInfo(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val color: Color
)

// A bright, playful crayon-box palette (still light enough for the fixed-dark sCoolDayOnTile
// icon/text to stay readable in both light and dark mode -- see Theme.kt) so the tile
// grid feels cheerful and school-appropriate rather than corporate.
private val TILE_INDIGO = Color(0xFFA9D3FF)
private val TILE_TEAL = Color(0xFF80E9D3)
private val TILE_GREEN = Color(0xFFC3EC7C)
private val TILE_AMBER = Color(0xFFFFD54F)
private val TILE_ROSE = Color(0xFFFF9EC4)
private val TILE_SKY = Color(0xFF8AD8FF)
private val TILE_LILAC = Color(0xFFD6B3FF)
private val TILE_MINT = Color(0xFFA0EAB5)
private val TILE_PEACH = Color(0xFFFFC08A)

private val kgGames = listOf(
    GameInfo("Shapes, Sounds & Colors", "combined_ssc", Icons.Default.AutoAwesome, TILE_TEAL),
    GameInfo("Word Safari", "word_safari", Icons.Default.Pets, TILE_GREEN)
)

private data class SubjectCard(val subject: Subject, val icon: ImageVector, val color: Color)

private val subjectCards = listOf(
    SubjectCard(Subject.MATH, Icons.Default.Calculate, TILE_AMBER),
    SubjectCard(Subject.ENGLISH, Icons.Default.MenuBook, TILE_INDIGO),
    SubjectCard(Subject.SCIENCE, Icons.Default.Science, TILE_TEAL),
    SubjectCard(Subject.GK, Icons.Default.Public, TILE_ROSE),
)

// Chemistry, Geography & History unlock as dedicated subjects once students reach Grade 7 --
// QuestionBank.kt only has content for these at grades 7-10, so they're gated here rather
// than being shown (and finding no questions) at earlier grades.
private val seniorSubjectCards = listOf(
    SubjectCard(Subject.CHEMISTRY, Icons.Default.Science, TILE_LILAC),
    SubjectCard(Subject.GEOGRAPHY, Icons.Default.Map, TILE_MINT),
    SubjectCard(Subject.HISTORY, Icons.Default.History, TILE_PEACH),
)

private val seniorGrades = setOf(Grade.G7, Grade.G8, Grade.G9, Grade.G10, Grade.G11, Grade.G12)

// Life Skills, Art & Music, and Physical Education are age-appropriate at every grade from
// Grade 1 onward. Environmental Science needs a bit more reading/reasoning so it starts at
// Grade 2, and Computer Science starts at Grade 3. KG keeps its own separate hand-built
// game grid and is not part of this subject-card system at all.
private val coreExtraSubjectCards = listOf(
    SubjectCard(Subject.LIFE_SKILLS, Icons.Default.EmojiObjects, TILE_SKY),
    SubjectCard(Subject.ART_MUSIC, Icons.Default.Palette, TILE_ROSE),
    SubjectCard(Subject.PHYSICAL_EDUCATION, Icons.Default.SportsSoccer, TILE_GREEN),
)
private val environmentalScienceCard = SubjectCard(Subject.ENVIRONMENTAL_SCIENCE, Icons.Default.Eco, TILE_MINT)
private val computerScienceCard = SubjectCard(Subject.COMPUTER_SCIENCE, Icons.Default.Computer, TILE_LILAC)
private val environmentalScienceGrades = setOf(Grade.G2, Grade.G3, Grade.G4, Grade.G5, Grade.G6, Grade.G7, Grade.G8, Grade.G9, Grade.G10, Grade.G11, Grade.G12)
private val computerScienceGrades = setOf(Grade.G3, Grade.G4, Grade.G5, Grade.G6, Grade.G7, Grade.G8, Grade.G9, Grade.G10, Grade.G11, Grade.G12)

/**
 * KG keeps its original hand-built game grid. Grade 1-5 instead pick a subject, which
 * leads to SubjectScreen and then into the generic, data-driven game engine.
 *
 * Grade/XP/settings used to have a duplicate chip here; that's now handled once by the
 * persistent top bar in MainActivity, so this screen just shows the game grid.
 */
@Composable
fun MainMenuScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val grade = session.grade

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "School Fun!",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        }
        Text(
            text = if (grade == Grade.KG || grade == null) "Pick a game to start learning" else "Pick a subject to start learning",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (grade == Grade.KG || grade == null) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(kgGames) { game ->
                    SquareTile(
                        title = game.title,
                        icon = game.icon,
                        color = game.color,
                        onClick = { navController.navigate(game.route) }
                    )
                }
            }
        } else {
            var cardsToShow = if (grade in seniorGrades) subjectCards + seniorSubjectCards else subjectCards
            cardsToShow = cardsToShow + coreExtraSubjectCards
            if (grade in environmentalScienceGrades) cardsToShow = cardsToShow + environmentalScienceCard
            if (grade in computerScienceGrades) cardsToShow = cardsToShow + computerScienceCard
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(cardsToShow) { card ->
                    SquareTile(
                        title = "${card.subject.emoji} ${card.subject.label}",
                        icon = card.icon,
                        color = card.color,
                        onClick = { navController.navigate("subject/${card.subject.name}") }
                    )
                }
            }
        }
    }
}

@Composable
private fun SquareTile(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = sCoolDayOnTile
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = sCoolDayOnTile,
                textAlign = TextAlign.Center,
                lineHeight = 21.sp
            )
        }
    }
}
