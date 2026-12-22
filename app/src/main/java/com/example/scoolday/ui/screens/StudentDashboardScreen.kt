package com.example.scoolday.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Grade
import com.example.scoolday.data.Session
import com.example.scoolday.data.Xp
import java.util.Calendar

/**
 * Home screen: an at-a-glance summary card (grade, level/experience, total points, and
 * how many points are left to reach the next level), a "next trophy" progress teaser, a
 * daily rotating encouragement message, and -- once XP has been earned in two or more
 * grades -- a pie chart breaking down total points by grade. Navigation to games/settings
 * lives in the persistent bottom bar (see BottomBar.kt), so this screen doesn't need its
 * own buttons.
 */
@Composable
fun StudentDashboardScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication

    // No login/account system -- this is always this device's single local profile.
    val session by app.sessionManager.sessionFlow.collectAsState(initial = Session(name = "Explorer", totalXp = 0, grade = null))

    DashboardContent(session = session)
}

// Same XP ladder as the Easy/Medium/Hard trophy tiers on AchievementsScreen (kept as a
// separate, smaller list here since that screen's TIERS is private) -- used to tell the
// student how close they are to unlocking their next trophy.
private val NEXT_TROPHY_XP_STEPS = listOf(100, 500, 1000, 5000, 10000, 20000)

// A rotating pool of short, kid-friendly encouragement lines and fun facts. One is picked
// per calendar day (not per session) so it stays put all day but changes daily.
private val DAILY_MESSAGES = listOf(
    "Great things take practice -- keep going! 🌟",
    "Every question you try makes your brain stronger. 🧠",
    "Mistakes are just proof you're trying. Keep at it! 💪",
    "Fun fact: your brain makes new connections every time you learn something new!",
    "You're doing amazing -- one game at a time. 🎮",
    "Curiosity is a superpower. Keep asking questions! 🔍",
    "Fun fact: octopuses have three hearts!",
    "Small steps every day add up to big wins. 🚀",
    "Believe in yourself -- you've got this! ✨",
    "Fun fact: honey never spoils, even after thousands of years!",
    "Learning is a journey, not a race. Enjoy it! 🗺️",
    "You made it here today -- that's worth celebrating! 🎉",
    "Fun fact: a bolt of lightning is hotter than the surface of the sun!",
    "Practice makes progress, not perfect. 🌱",
    "Fun fact: sea otters hold hands while sleeping so they don't drift apart!",
    "Keep your curiosity switched on today! 💡",
    "Every expert was once a beginner. Keep playing! 🏆",
    "Fun fact: a group of flamingos is called a 'flamboyance'!",
    "You're building great habits, one round at a time. 📚",
    "Fun fact: bananas are berries, but strawberries aren't!"
)

private fun dailyMessage(): String {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    return DAILY_MESSAGES[dayOfYear % DAILY_MESSAGES.size]
}

@Composable
private fun DashboardContent(session: Session) {
    val context = LocalContext.current
    val level = Xp.levelFor(session.totalXp)
    val xpIntoLevel = Xp.xpIntoCurrentLevel(session.totalXp)
    val xpTarget = Xp.xpNeededForLevel()
    val xpToNextLevel = (xpTarget - xpIntoLevel).coerceAtLeast(0)
    val progress = xpIntoLevel.toFloat() / xpTarget.toFloat()
    val gradesAttempted = remember(session.gradeXp) { session.gradeXp.filter { it.value > 0 } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Welcome back, ${session.name}!",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Grade
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = { Text(session.grade?.label ?: "No grade set", fontWeight = FontWeight.SemiBold) },
                    colors = AssistChipDefaults.assistChipColors(
                        disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        disabledLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Level / experience badge
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("LEVEL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Text("$level", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    StatColumn(label = "Points", value = "${session.totalXp}", icon = Icons.Default.Star)
                    StatColumn(label = "To next level", value = "$xpToNextLevel pts")
                }

                Spacer(modifier = Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "$xpIntoLevel / $xpTarget XP toward Level ${level + 1}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        NextTrophyCard(totalXp = session.totalXp)

        Spacer(modifier = Modifier.height(20.dp))
        DailyMessageCard()

        if (gradesAttempted.size >= 2) {
            Spacer(modifier = Modifier.height(20.dp))
            GradePointsPieCard(gradesAttempted)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sharing lives only here -- the dashboard has the student's running total score,
        // rather than a single round's result (see GameResultScreen, which no longer has
        // its own Share button).
        OutlinedButton(
            onClick = {
                val shareText = "${session.name} is Level $level with ${session.totalXp} XP on ScoolDay! 🎓"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share your score"))
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share Score", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun NextTrophyCard(totalXp: Int) {
    val nextStep = NEXT_TROPHY_XP_STEPS.firstOrNull { it > totalXp }
    val previousStep = NEXT_TROPHY_XP_STEPS.lastOrNull { it <= totalXp } ?: 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.tertiaryContainer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (nextStep != null) {
                    val remaining = nextStep - totalXp
                    Text(
                        "$remaining XP to your next trophy!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val span = (nextStep - previousStep).coerceAtLeast(1)
                    val fraction = ((totalXp - previousStep).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    Text(
                        "You've unlocked every XP trophy! 🏆",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyMessageCard() {
    val message = remember { dailyMessage() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            message,
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.Center
        )
    }
}

// Same palette as the grade cards on GradeSelectionScreen, so a grade's slice color always
// matches the color the student picked it by.
private val GRADE_PIE_COLORS: Map<Grade, Color> = mapOf(
    Grade.KG to Color(0xFFFFCB6B),
    Grade.G1 to Color(0xFFA9D3FF),
    Grade.G2 to Color(0xFF80E9D3),
    Grade.G3 to Color(0xFFFFF176),
    Grade.G4 to Color(0xFFC9A6FF),
    Grade.G5 to Color(0xFFFF9EC4),
    Grade.G6 to Color(0xFF8FE3A0),
    Grade.G7 to Color(0xFFFFB37A),
    Grade.G8 to Color(0xFF9FC8FF),
    Grade.G9 to Color(0xFFE3A6FF),
    Grade.G10 to Color(0xFFFFE28A),
    Grade.G11 to Color(0xFFB5EAD7),
    Grade.G12 to Color(0xFFFFC4C4)
)

private fun colorForGrade(grade: Grade): Color = GRADE_PIE_COLORS[grade] ?: Color(0xFFBDBDBD)

@Composable
private fun GradePointsPieCard(gradesAttempted: Map<Grade, Int>) {
    val total = gradesAttempted.values.sum().coerceAtLeast(1)
    val ordered = remember(gradesAttempted) { gradesAttempted.entries.sortedBy { it.key.ordinal } }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Text(
                "Points by Grade",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(140.dp)) {
                    val stroke = size.minDimension * 0.28f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = androidx.compose.ui.geometry.Offset(stroke / 2f, stroke / 2f)
                    var startAngle = -90f
                    ordered.forEach { (grade, points) ->
                        val sweep = 360f * (points.toFloat() / total.toFloat())
                        drawArc(
                            color = colorForGrade(grade),
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke)
                        )
                        startAngle += sweep
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column(modifier = Modifier.weight(1f)) {
                    ordered.forEach { (grade, points) ->
                        val percent = (points * 100f / total).let { if (it < 1f && it > 0f) "<1" else "${it.toInt()}" }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(colorForGrade(grade), shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                grade.label,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "$points pts ($percent%)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        } else {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
