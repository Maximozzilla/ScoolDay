package com.example.scoolday

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.scoolday.data.Session
import com.example.scoolday.ui.screens.CombinedSSCGameScreen
import com.example.scoolday.ui.screens.ConductorsGameScreen
import com.example.scoolday.ui.screens.FishingGameScreen
import com.example.scoolday.ui.screens.GameResultScreen
import com.example.scoolday.ui.screens.GradeSelectionScreen
import com.example.scoolday.ui.screens.AchievementsScreen
import com.example.scoolday.ui.screens.MainMenuScreen
import com.example.scoolday.ui.screens.MemoryMatchScreen
import com.example.scoolday.ui.screens.MathChallengeScreen
import com.example.scoolday.ui.screens.MatchingGameScreen
import com.example.scoolday.ui.screens.MetalsGameScreen
import com.example.scoolday.ui.screens.MultipleChoiceGameScreen
import com.example.scoolday.ui.screens.SettingsScreen
import com.example.scoolday.ui.screens.sCoolDayBottomBar
import com.example.scoolday.ui.screens.BalanceItScreen
import com.example.scoolday.ui.screens.ClimateMatchScreen
import com.example.scoolday.ui.screens.DiagramLabelScreen
import com.example.scoolday.ui.screens.ElementHuntScreen
import com.example.scoolday.ui.screens.FlagMatchScreen
import com.example.scoolday.ui.screens.LabSortScreen
import com.example.scoolday.ui.screens.LandmarkMatchScreen
import com.example.scoolday.ui.screens.MathMazeScreen
import com.example.scoolday.ui.screens.NumberNinjaScreen
import com.example.scoolday.ui.screens.NameEntryScreen
import com.example.scoolday.ui.screens.OddOneOutScreen
import com.example.scoolday.ui.screens.AnimalSoundsScreen
import com.example.scoolday.ui.screens.ShadowMatchScreen
import com.example.scoolday.ui.screens.SimonSaysScreen
import com.example.scoolday.ui.screens.SpellingBeeScreen
import com.example.scoolday.ui.screens.CrosswordCluesScreen
import com.example.scoolday.ui.screens.FactOrOpinionScreen
import com.example.scoolday.ui.screens.SequencingScreen
import com.example.scoolday.ui.screens.TimesTableClimbScreen
import com.example.scoolday.ui.screens.RocketLaunchScreen
import com.example.scoolday.ui.screens.WhackAMoleScreen
import com.example.scoolday.ui.screens.WordSearchScreen
import com.example.scoolday.ui.screens.SentenceDoctorScreen
import com.example.scoolday.ui.screens.TimelineOrderScreen
import com.example.scoolday.ui.screens.TriviaBlitzScreen
import com.example.scoolday.ui.screens.WhoAmIScreen
import com.example.scoolday.ui.screens.WordScrambleScreen
import com.example.scoolday.ui.screens.sCoolDayTopBar
import com.example.scoolday.ui.screens.StudentDashboardScreen
import com.example.scoolday.ui.screens.SubjectScreen
import com.example.scoolday.ui.screens.TrueFalseGameScreen
import com.example.scoolday.ui.screens.wordsafari.WordSafariScreen
import com.example.scoolday.ui.screens.SnakeGameScreen
import com.example.scoolday.ui.theme.sCoolDayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Light vs dark is a student-controlled Settings toggle (see SettingsScreen /
            // SessionManager.darkModeEnabled) rather than following the device's system
            // theme, and it defaults to light -- so the app looks the same, bright way for
            // every student until they explicitly flip it in Settings.
            val app = LocalContext.current.applicationContext as sCoolDayApplication
            val session by app.sessionManager.sessionFlow.collectAsState(
                initial = Session(name = "Explorer", totalXp = 0, grade = null)
            )
            sCoolDayTheme(darkTheme = session.darkModeEnabled) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    sCoolDayApp()
                }
            }
        }
    }
}

// Routes where the persistent top bar (grade / XP) and bottom nav bar (Home / Games /
// Back / Settings) would just be noise -- the loading gate has nothing to show yet, and
// the grade picker IS the grade control.
private val CHROME_HIDDEN_ROUTES = setOf("grade_gate", "name_entry", "grade_select")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun sCoolDayApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            if (currentRoute !in CHROME_HIDDEN_ROUTES) {
                sCoolDayTopBar(navController = navController, session = session)
            }
        },
        bottomBar = {
            if (currentRoute !in CHROME_HIDDEN_ROUTES) {
                sCoolDayBottomBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->
        // No login/account system, but we still need one gate before the dashboard: has this
        // device picked a grade yet? If not, show the grade picker first (once); after that,
        // the dashboard/main menu read the saved grade from SessionManager directly.
        NavHost(
            navController = navController,
            startDestination = "grade_gate",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("grade_gate") {
                LaunchedEffect(Unit) {
                    val current = app.sessionManager.currentSession()
                    val destination = when {
                        current.grade != null -> "dashboard"
                        current.name.isBlank() || current.name == "Explorer" -> "name_entry"
                        else -> "grade_select"
                    }
                    navController.navigate(destination) {
                        popUpTo("grade_gate") { inclusive = true }
                    }
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            composable("name_entry") { NameEntryScreen(navController) }
            composable("grade_select") { GradeSelectionScreen(navController) }
            composable("dashboard") { StudentDashboardScreen(navController) }
            composable("settings") { SettingsScreen(navController) }
            composable("achievements") { AchievementsScreen(navController) }

            composable("main_menu") { MainMenuScreen(navController) }

            // KG's own hand-built games.
            composable("word_safari") { WordSafariScreen(navController) }
            composable("combined_ssc") { CombinedSSCGameScreen(navController) }

            // Grade 6-10: real-time arcade games that quiz the student on one subject's
            // own question bank -- reached from that subject's SubjectScreen, not a
            // generic cross-subject "Bonus" tile (see SubjectScreen.kt).
            composable(
                route = "fishing_game/{subject}",
                arguments = listOf(navArgument("subject") { type = NavType.StringType })
            ) { backStackEntry ->
                FishingGameScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subject")!!
                )
            }

            // Chemistry-only classification games (Grade 7-10).
            composable("metals_game") { MetalsGameScreen(navController) }
            composable("conductors_game") { ConductorsGameScreen(navController) }

            // Newer per-subject mini-games (Grade 6-10), reached from SubjectScreen.
            composable("labsort_game") { LabSortScreen(navController, app.sessionManager.sessionFlow.collectAsState(initial = Session(name = "Explorer", totalXp = 0, grade = null)).value.grade) }
            composable("balanceit_game") { BalanceItScreen(navController) }
            composable("elementhunt_game") { ElementHuntScreen(navController) }
            composable("flagmatch_game") { FlagMatchScreen(navController) }
            composable("landmarkmatch_game") { LandmarkMatchScreen(navController) }
            composable("mathmaze_game") { MathMazeScreen(navController) }
            composable("sentencedoctor_game") { SentenceDoctorScreen(navController) }
            composable("whoami_game") { WhoAmIScreen(navController) }
            composable("diagramlabel_game") { DiagramLabelScreen(navController) }
            composable("climatematch_game") { ClimateMatchScreen(navController) }
            composable("numberninja_game") { NumberNinjaScreen(navController) }
            composable("wordscramble_game") { WordScrambleScreen(navController) }
            composable("timelineorder_game") { TimelineOrderScreen(navController) }
            composable("triviablitz_game") { TriviaBlitzScreen(navController) }
            composable("oddoneout_game") { OddOneOutScreen(navController) }
            composable("animalsounds_game") { AnimalSoundsScreen(navController) }
            composable("shadowmatch_game") { ShadowMatchScreen(navController) }
            composable("simonsays_game") { SimonSaysScreen(navController) }
            composable("spellingbee_game") { SpellingBeeScreen(navController) }
            composable("crosswordclues_game") { CrosswordCluesScreen(navController) }
            composable("factoropinion_game") { FactOrOpinionScreen(navController) }
            composable("sequencing_game") { SequencingScreen(navController) }
            composable("timestableclimb_game") { TimesTableClimbScreen(navController) }
            composable("rocketlaunch_game_MATH") { RocketLaunchScreen(navController) }
            composable("whackamole_game") { WhackAMoleScreen(navController) }
            composable("wordsearch_game") { WordSearchScreen(navController) }

            // Grade 1 Number & Letter Snake (see ui/screens/SnakeGameScreen.kt).
            composable("numbersnake_game") { SnakeGameScreen(navController) }

            // Grade 1-5: Subject -> generic, data-driven game engine (see QuestionBank).
            composable(
                route = "subject/{subjectName}",
                arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
            ) { backStackEntry ->
                SubjectScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subjectName")!!
                )
            }
            composable(
                route = "mcq_game_{subject}",
                arguments = listOf(navArgument("subject") { type = NavType.StringType })
            ) { backStackEntry ->
                MultipleChoiceGameScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subject")!!
                )
            }
            composable(
                route = "truefalse_game_{subject}",
                arguments = listOf(navArgument("subject") { type = NavType.StringType })
            ) { backStackEntry ->
                TrueFalseGameScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subject")!!
                )
            }
            composable(
                route = "matching_game_{subject}",
                arguments = listOf(navArgument("subject") { type = NavType.StringType })
            ) { backStackEntry ->
                MatchingGameScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subject")!!
                )
            }
            composable(
                route = "memorymatch_game_{subject}",
                arguments = listOf(navArgument("subject") { type = NavType.StringType })
            ) { backStackEntry ->
                MemoryMatchScreen(
                    navController = navController,
                    subjectName = backStackEntry.arguments!!.getString("subject")!!
                )
            }
            composable("math_challenge") { MathChallengeScreen(navController) }

            composable(
                route = "game_result/{gameRoute}/{correct}/{total}",
                arguments = listOf(
                    navArgument("gameRoute") { type = NavType.StringType },
                    navArgument("correct") { type = NavType.IntType },
                    navArgument("total") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments!!
                GameResultScreen(
                    navController = navController,
                    gameRoute = args.getString("gameRoute")!!,
                    correctAnswers = args.getInt("correct"),
                    totalQuestions = args.getInt("total")
                )
            }
        }
    }
}
