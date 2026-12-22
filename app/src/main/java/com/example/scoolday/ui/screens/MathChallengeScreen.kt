package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.contentGrade
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val SESSION_SECONDS = 60

private data class MathProblem(val prompt: String, val optionLabels: List<String>, val correctIndex: Int)

private fun formatTenths(v: Int): String = "${v / 10}.${v % 10}"

private fun buildIntProblem(prompt: String, correct: Int): MathProblem {
    val distractors = generateSequence { correct + Random.nextInt(-6, 7) }
        .filter { it != correct && it >= 0 }
        .distinct()
        .take(2)
        .toList()
    val options = (listOf(correct) + distractors).shuffled()
    return MathProblem(prompt, options.map { it.toString() }, options.indexOf(correct))
}

private fun buildDecimalProblem(prompt: String, correctTenths: Int): MathProblem {
    val distractors = generateSequence { correctTenths + Random.nextInt(-6, 7) }
        .filter { it != correctTenths && it >= 0 }
        .distinct()
        .take(2)
        .toList()
    val options = (listOf(correctTenths) + distractors).shuffled()
    return MathProblem(prompt, options.map { formatTenths(it) }, options.indexOf(correctTenths))
}

/**
 * A single procedurally-generated problem, scaled by [grade] and a session-local
 * [level] (0-3) that rises after streaks of correct answers and falls after mistakes --
 * a light, in-session version of the "adaptive difficulty" idea from the original spec.
 */
private fun generateProblem(grade: Grade, level: Int): MathProblem {
    // Content is only authored through Grade 10 -- Grade 11/12 reuse Grade 10's problems
    // (see Grade.contentGrade()) rather than needing a dedicated, harder problem set.
    return when (grade.contentGrade()) {
        Grade.G1 -> {
            val max = (10 + level * 4).coerceAtMost(20)
            val a = Random.nextInt(1, max + 1)
            val b = Random.nextInt(1, max + 1)
            if (Random.nextBoolean()) buildIntProblem("$a + $b = ?", a + b)
            else {
                val hi = maxOf(a, b); val lo = minOf(a, b)
                buildIntProblem("$hi - $lo = ?", hi - lo)
            }
        }
        Grade.G2 -> {
            val max = (30 + level * 20).coerceAtMost(100)
            val a = Random.nextInt(10, max + 1)
            val b = Random.nextInt(10, max + 1)
            if (Random.nextBoolean()) buildIntProblem("$a + $b = ?", a + b)
            else {
                val hi = maxOf(a, b); val lo = minOf(a, b)
                buildIntProblem("$hi - $lo = ?", hi - lo)
            }
        }
        Grade.G3 -> {
            val max = (5 + level * 2).coerceAtMost(12)
            val a = Random.nextInt(2, max + 1)
            val b = Random.nextInt(2, max + 1)
            if (Random.nextBoolean()) buildIntProblem("$a x $b = ?", a * b)
            else {
                val product = a * b
                buildIntProblem("$product ÷ $a = ?", b)
            }
        }
        Grade.G4 -> {
            if (Random.nextBoolean()) {
                val a = Random.nextInt(11, 25 + level * 5)
                val b = Random.nextInt(2, 9)
                buildIntProblem("$a x $b = ?", a * b)
            } else {
                val a = Random.nextInt(100, 400 + level * 150)
                val b = Random.nextInt(100, 400 + level * 150)
                buildIntProblem("$a + $b = ?", a + b)
            }
        }
        Grade.G5 -> {
            val max = 30 + level * 20
            val aTenths = Random.nextInt(10, max)
            val bTenths = Random.nextInt(10, max)
            if (Random.nextBoolean()) buildDecimalProblem("${formatTenths(aTenths)} + ${formatTenths(bTenths)} = ?", aTenths + bTenths)
            else {
                val hi = maxOf(aTenths, bTenths); val lo = minOf(aTenths, bTenths)
                buildDecimalProblem("${formatTenths(hi)} - ${formatTenths(lo)} = ?", hi - lo)
            }
        }
        Grade.G6 -> {
            // Order of operations / percentages -- CBSE Class 6-7 pre-algebra territory.
            if (Random.nextBoolean()) {
                val a = Random.nextInt(2, 8 + level * 2)
                val b = Random.nextInt(2, 8 + level * 2)
                val c = Random.nextInt(2, 6 + level)
                buildIntProblem("($a + $b) x $c = ?", (a + b) * c)
            } else {
                val pct = listOf(10, 20, 25, 50).random()
                val base = (Random.nextInt(2, 10 + level * 4)) * 4 // keeps percentages whole
                buildIntProblem("What is $pct% of $base?", (pct * base) / 100)
            }
        }
        Grade.G7 -> {
            // Evaluate a simple algebraic expression by substitution -- non-negative result.
            val x = Random.nextInt(2, 10 + level * 2)
            val coeff = Random.nextInt(2, 5 + level)
            val add = Random.nextInt(1, 10 + level * 3)
            buildIntProblem("If x = $x, what is ${coeff}x + $add?", coeff * x + add)
        }
        Grade.G8 -> {
            // Solve a one-step linear equation for x, engineered so x comes out as a
            // positive integer (coeff*x + add = total).
            val x = Random.nextInt(2, 12 + level * 3)
            val coeff = Random.nextInt(2, 6)
            val add = Random.nextInt(1, 15 + level * 3)
            val total = coeff * x + add
            buildIntProblem("${coeff}x + $add = $total. What is x?", x)
        }
        Grade.G9 -> {
            // Squares / square roots of perfect squares -- CBSE Class 9 number-systems flavor.
            if (Random.nextBoolean()) {
                val a = Random.nextInt(4, 15 + level * 2)
                buildIntProblem("What is $a squared?", a * a)
            } else {
                val root = Random.nextInt(3, 14 + level * 2)
                val square = root * root
                buildIntProblem("What is the square root of $square?", root)
            }
        }
        Grade.G10, Grade.G11, Grade.G12 -> {
            // A mix of exponents and a difference-of-squares style expression, a notch
            // past Grade 9 -- kept as quick mental math rather than full quadratic-formula
            // work, since this screen is a rapid-fire drill, not the full curriculum.
            if (Random.nextBoolean()) {
                val base = Random.nextInt(2, 6 + level)
                val exp = Random.nextInt(2, 4)
                buildIntProblem("What is $base to the power of $exp?", Math.pow(base.toDouble(), exp.toDouble()).toInt())
            } else {
                val a = Random.nextInt(6, 15 + level * 2)
                val b = Random.nextInt(2, a)
                // a^2 - b^2 -- a handy identity at this level.
                buildIntProblem("What is $a squared minus $b squared?", a * a - b * b)
            }
        }
        Grade.KG -> buildIntProblem("1 + 1 = ?", 2)
    }
}

@Composable
fun MathChallengeScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val grade = session.grade

    if (grade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var timeLeft by remember { mutableIntStateOf(SESSION_SECONDS) }
    var level by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf(generateProblem(grade, 0)) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        finished = true
    }

    LaunchedEffect(finished) {
        if (finished) {
            navController.navigate("game_result/math_challenge/$correctCount/$totalCount") {
                popUpTo("math_challenge") { inclusive = true }
            }
        }
    }

    LaunchedEffect(problem, session.soundEnabled) {
        if (session.soundEnabled) app.speak(problem.prompt, session.voiceId)
    }

    fun answer(index: Int) {
        if (selectedOption != null || finished) return
        selectedOption = index
        totalCount++
        if (index == problem.correctIndex) {
            correctCount++
            streak++
            if (streak >= 3) {
                level = (level + 1).coerceAtMost(3)
                streak = 0
            }
            if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
        } else {
            streak = 0
            level = (level - 1).coerceAtLeast(0)
            if (session.soundEnabled) app.speakWrongFeedback(session.voiceId)
        }
    }

    fun next() {
        problem = generateProblem(grade, level)
        selectedOption = null
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("⏱️ ${timeLeft}s", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Score: $correctCount / $totalCount", fontSize = 16.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = problem.prompt,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(32.dp),
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            problem.optionLabels.forEachIndexed { index, label ->
                val isSelected = selectedOption == index
                val isCorrectOption = index == problem.correctIndex
                val color = when {
                    selectedOption == null -> Color.White
                    isCorrectOption -> Color(0xFFC8E6C9)
                    isSelected -> Color(0xFFFFCDD2)
                    else -> Color.White
                }
                Button(
                    onClick = { answer(index) },
                    modifier = Modifier.weight(1f).height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color)
                ) {
                    Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (selectedOption != null) {
            Button(
                onClick = { next() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Next Question", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Quit")
        }
    }

    VoiceOverToggle(
        enabled = session.soundEnabled,
        onToggle = { enabled ->
            scope.launch { app.sessionManager.setSoundEnabled(enabled) }
            if (!enabled) app.stopSpeaking()
        },
        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
    )
    }
}
