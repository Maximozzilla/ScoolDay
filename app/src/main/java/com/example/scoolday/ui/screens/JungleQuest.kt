package com.example.scoolday.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.scoolday.R
import com.example.scoolday.data.Grade

/**
 * "Jungle Quest" visual skin for KG and Grade 1 games: a warmer jungle-toned background
 * plus short Lottie celebration/consolation animations that play after each answer,
 * instead of the plain color-flash used for older grades. Purely presentational --
 * it wraps the existing game screens without changing any question/scoring logic.
 */
fun isJungleQuestGrade(grade: Grade?): Boolean = grade == Grade.KG || grade == Grade.G1

/** Which reaction to show after the current answer, or none while nothing is selected. */
enum class AnswerReaction { NONE, CORRECT, WRONG }

/**
 * Warm jungle-gradient background used in place of the flat gray for KG/Grade 1 rounds.
 * Kept as a simple gradient (rather than an animated Lottie background) so it never
 * distracts from the question itself.
 */
@Composable
fun JungleBackgroundModifier(): Modifier = Modifier
    .fillMaxSize()
    .background(
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE8F6E3), Color(0xFFFFF7DE))
        )
    )

/**
 * Plays a short Lottie animation reacting to the just-submitted answer (a bouncy star +
 * confetti for correct, a gentle wobble for wrong), then calls [onFinished] once. Renders
 * nothing when [reaction] is NONE.
 */
@Composable
fun AnswerReactionOverlay(reaction: AnswerReaction, onFinished: () -> Unit) {
    if (reaction == AnswerReaction.NONE) return

    val rawRes = if (reaction == AnswerReaction.CORRECT) R.raw.lottie_correct else R.raw.lottie_wrong
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        speed = 1f
    )

    var finished by remember(reaction) { mutableStateOf(false) }
    LaunchedEffect(reaction, progress) {
        if (!finished && composition != null && progress >= 1f) {
            finished = true
            onFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(160.dp)
        )
    }
}

/**
 * Full-screen star-burst celebration shown every few correct answers in a row, to give
 * young learners an extra reward beyond the per-question reaction.
 */
@Composable
fun StreakCelebrationOverlay(visible: Boolean, onFinished: () -> Unit) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_streak))
        val progress by animateLottieCompositionAsState(
            composition = composition,
            iterations = 1,
            speed = 1f
        )

        var finished by remember(visible) { mutableStateOf(false) }
        LaunchedEffect(visible, progress) {
            if (visible && !finished && composition != null && progress >= 1f) {
                finished = true
                onFinished()
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(240.dp)
            )
        }
    }
}
