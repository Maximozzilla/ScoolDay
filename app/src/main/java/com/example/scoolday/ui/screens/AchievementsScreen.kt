package com.example.scoolday.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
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
import com.example.scoolday.data.GraduationProgress
import com.example.scoolday.data.GraduationTier
import com.example.scoolday.data.Session
import com.example.scoolday.data.Subject
import com.example.scoolday.data.graduationProgress
import com.example.scoolday.data.GRADUATION_MIN_ACCURACY
import com.example.scoolday.util.CertificateGenerator

private data class Milestone(val xp: Int, val label: String)
private data class Tier(val name: String, val emoji: String, val milestones: List<Milestone>)

private val TIERS = listOf(
    Tier("Easy", "🌱", listOf(Milestone(100, "100"), Milestone(500, "500"))),
    Tier("Medium", "🔥", listOf(Milestone(1000, "1K"), Milestone(5000, "5K"))),
    Tier("Hard", "💎", listOf(Milestone(10000, "10K"), Milestone(20000, "20K")))
)

// Bronze/Silver/Gold thresholds for the Subject Mastery trophy rows -- "XP earned within
// one subject" on this fixed scale.
private val MASTERY_MILESTONES = listOf(
    Milestone(200, "Bronze"),
    Milestone(1000, "Silver"),
    Milestone(3000, "Gold")
)

// Perfect Rounds trophies scale by how many perfect (100% correct) rounds the student
// has ever finished, across any game/subject/grade.
private val PERFECT_ROUND_MILESTONES = listOf(
    Milestone(1, "Bronze"),
    Milestone(10, "Silver"),
    Milestone(50, "Gold")
)

// Games Played trophies scale by how many games the student has completed in total --
// rewards just showing up and playing, independent of how well they're scoring.
private val GAMES_PLAYED_MILESTONES = listOf(
    Milestone(10, "Bronze"),
    Milestone(50, "Silver"),
    Milestone(150, "Gold")
)

private val GOLD = Color(0xFFFFC107)
private val GOLD_DARK = Color(0xFF7A5200)
private val GREY = Color(0xFFBDBDBD)
private val GREY_DARK = Color(0xFF616161)

/**
 * Trophy-case screen: one trophy per XP milestone (100/500/1000/5000/10000/20000),
 * grouped into Easy/Medium/Hard tiers. A trophy turns gold once the student's total XP
 * reaches its threshold; it stays greyed out until then. Reachable from the bottom bar
 * (replacing the old Settings slot -- Settings now lives in the top bar, see TopBar.kt).
 */
@Composable
fun AchievementsScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = Session(name = "Explorer", totalXp = 0, grade = null)
    )

    val unlockedCount = TIERS.sumOf { tier -> tier.milestones.count { session.totalXp >= it.xp } }
    val totalCount = TIERS.sumOf { it.milestones.size }

    // Holds the bitmap generated for whichever certificate's Download button was just
    // tapped, so the CreateDocument callback (which only receives the chosen Uri, not any
    // caller-supplied data) knows what to write once the student/parent picks a location.
    var pendingCertificate by remember { mutableStateOf<Bitmap?>(null) }
    val saveCertificateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val bitmap = pendingCertificate
        if (uri != null && bitmap != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        pendingCertificate = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = GOLD,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Achievements",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            "$unlockedCount / $totalCount trophies earned  •  ${session.totalXp} XP",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        TIERS.forEach { tier ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        "${tier.emoji}  ${tier.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        tier.milestones.forEach { milestone ->
                            TrophyBadge(milestone = milestone, unlocked = session.totalXp >= milestone.xp)
                        }
                    }
                }
            }
        }

        val subjectsWithProgress = session.subjectXp.filterValues { it > 0 }.toList().sortedBy { it.first.ordinal }
        if (subjectsWithProgress.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader("📚", "Subject Mastery")
            subjectsWithProgress.forEach { (subject, xp) ->
                MasteryCard(title = "${subject.emoji} ${subject.label}", points = xp, unit = "XP")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SectionHeader("✨", "Perfect Rounds")
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    "Finish a round with every answer correct",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    PERFECT_ROUND_MILESTONES.forEach { milestone ->
                        TierTrophyBadge(
                            milestone = milestone,
                            unlocked = session.perfectRounds >= milestone.xp,
                            subtitle = if (milestone.xp == 1) "1 perfect round" else "${milestone.xp} perfect rounds"
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SectionHeader("🎮", "Games Played")
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    "Complete games, any subject, any score",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    GAMES_PLAYED_MILESTONES.forEach { milestone ->
                        TierTrophyBadge(
                            milestone = milestone,
                            unlocked = session.gamesPlayed >= milestone.xp,
                            subtitle = "${milestone.xp} games played"
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SectionHeader("🏅", "Special Badges")
        val profileComplete = session.name.isNotBlank() && session.name != "Explorer" &&
            session.grade != null && session.profilePhotoPath != null
        CapstoneBadge(
            emoji = "🚀",
            title = "Getting Started",
            description = "Set your name, grade, and profile photo",
            unlocked = profileComplete
        )
        Spacer(modifier = Modifier.height(10.dp))
        val subjectsTried = Subject.entries.count { (session.subjectXp[it] ?: 0) > 0 }
        val allSubjectsTried = subjectsTried >= Subject.entries.size
        CapstoneBadge(
            emoji = "🌈",
            title = "All-Subject Explorer",
            description = if (allSubjectsTried) "Earned XP in every subject!" else "Earn XP in every subject ($subjectsTried / ${Subject.entries.size} so far)",
            unlocked = allSubjectsTried
        )
        Spacer(modifier = Modifier.height(10.dp))
        val lowerSchoolDone = (session.gradeXp[Grade.G5] ?: 0) > 0
        CapstoneBadge(
            emoji = "🎒",
            title = "Lower School Graduate",
            description = "Earn XP in Grade 5",
            unlocked = lowerSchoolDone
        )
        Spacer(modifier = Modifier.height(10.dp))
        val highSchoolDone = (session.gradeXp[Grade.G10] ?: 0) > 0
        CapstoneBadge(
            emoji = "🎓",
            title = "High School Graduate",
            description = "Earn XP in Grade 10",
            unlocked = highSchoolDone
        )

        Spacer(modifier = Modifier.height(12.dp))
        SectionHeader("📜", "Graduation Certificates")
        Text(
            "Play every game type in a grade band, hit its XP goal, and keep a 70%+ quiz average to unlock a downloadable certificate",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        GraduationTier.entries.forEach { tier ->
            val progress = graduationProgress(session, tier)
            GraduationCertificateCard(
                progress = progress,
                onDownload = {
                    pendingCertificate = CertificateGenerator.generate(session.name, tier)
                    val fileName = "ScoolDay_${tier.label.replace(" ", "_")}_Certificate.png"
                    saveCertificateLauncher.launch(fileName)
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun GraduationCertificateCard(progress: GraduationProgress, onDownload: () -> Unit) {
    val unlocked = progress.unlocked
    val bg = if (unlocked) GOLD.copy(alpha = 0.18f) else GREY.copy(alpha = 0.18f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(bg, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎓", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${progress.tier.label} Diploma",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val xpLabel = if (progress.xpStrictlyGreater) "more than ${progress.xpGoal}" else "${progress.xpGoal}"
                    Text(
                        "${progress.typesCompleted}/${progress.typesTotal} games played  •  ${progress.xpEarned}/$xpLabel XP",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Quiz average: ${(progress.accuracy * 100).toInt()}% (need 70%+)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (unlocked) {
                Button(
                    onClick = onDownload,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download Certificate", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                val gameProgress = if (progress.typesTotal > 0) progress.typesCompleted.toFloat() / progress.typesTotal.toFloat() else 0f
                val xpProgress = if (progress.xpGoal > 0) progress.xpEarned.toFloat() / progress.xpGoal.toFloat() else 0f
                val accuracyProgress = (progress.accuracy / GRADUATION_MIN_ACCURACY).coerceIn(0f, 1f)
                val combined = ((gameProgress + xpProgress.coerceIn(0f, 1f) + accuracyProgress) / 3f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { combined },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = GOLD,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Keep playing to unlock this certificate!",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CapstoneBadge(emoji: String, title: String, description: String, unlocked: Boolean) {
    val bg = if (unlocked) GOLD.copy(alpha = 0.18f) else GREY.copy(alpha = 0.18f)
    val textColor = if (unlocked) GOLD_DARK else GREY_DARK

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(bg, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (unlocked) "Unlocked" else "Locked",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Composable
private fun SectionHeader(emoji: String, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$emoji  $title", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun MasteryCard(title: String, points: Int, unit: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Text(
                "$title  •  $points $unit",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MASTERY_MILESTONES.forEach { milestone ->
                    TierTrophyBadge(
                        milestone = milestone,
                        unlocked = points >= milestone.xp,
                        subtitle = "${milestone.xp} $unit"
                    )
                }
            }
        }
    }
}

@Composable
private fun TierTrophyBadge(milestone: Milestone, unlocked: Boolean, subtitle: String) {
    val bg = if (unlocked) GOLD.copy(alpha = 0.18f) else GREY.copy(alpha = 0.18f)
    val iconTint = if (unlocked) GOLD else GREY
    val textColor = if (unlocked) GOLD_DARK else GREY_DARK

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(bg, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = if (unlocked) "${milestone.label} trophy unlocked" else "${milestone.label} trophy locked",
                tint = iconTint,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(milestone.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        Text(subtitle, fontSize = 10.sp, color = textColor.copy(alpha = 0.8f), textAlign = TextAlign.Center)
    }
}

@Composable
private fun TrophyBadge(milestone: Milestone, unlocked: Boolean) {
    val bg = if (unlocked) GOLD.copy(alpha = 0.18f) else GREY.copy(alpha = 0.18f)
    val iconTint = if (unlocked) GOLD else GREY
    val textColor = if (unlocked) GOLD_DARK else GREY_DARK

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(bg, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = if (unlocked) "${milestone.label} XP trophy unlocked" else "${milestone.label} XP trophy locked",
                tint = iconTint,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "${milestone.label} XP",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
        Text(
            if (unlocked) "Unlocked" else "Locked",
            fontSize = 11.sp,
            color = textColor.copy(alpha = 0.8f)
        )
    }
}
