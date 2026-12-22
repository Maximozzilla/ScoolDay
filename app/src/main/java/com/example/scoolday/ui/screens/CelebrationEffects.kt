package com.example.scoolday.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

/**
 * Small, self-contained "level/round complete" visual flourishes shared by any game screen
 * that wants a celebration moment without pulling in a real particle-system library --
 * originally written for Times Table Climb and reused as-is for Rocket Launch. Kept in one
 * place so future celebration screens don't each reinvent falling confetti.
 */

/** A handful of falling confetti squares, looping continuously -- drop this over a screen
 *  (typically behind a celebration card) while a "level complete" moment is showing. */
data class ConfettiPiece(val x: Float, val phase: Float, val color: Color, val sizeDp: Float, val spin: Float)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val pieces = remember {
        val colors = listOf(Color(0xFFFFC107), Color(0xFFE53935), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFFAB47BC), Color(0xFFFF7043))
        List(30) { i ->
            ConfettiPiece(
                x = Random.nextFloat(),
                phase = Random.nextFloat(),
                color = colors[i % colors.size],
                sizeDp = 6f + Random.nextFloat() * 7f,
                spin = 180f + Random.nextFloat() * 360f
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val t
    by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2800, easing = LinearEasing)),
        label = "confettiT"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        pieces.forEach { p ->
            val fallT = (t + p.phase) % 1f
            val y = fallT * h
            val x = p.x * w + kotlin.math.sin((fallT * 6.28f) + p.phase * 6.28f) * (w * 0.03f)
            rotate(degrees = fallT * p.spin, pivot = Offset(x, y)) {
                drawRect(color = p.color, topLeft = Offset(x - p.sizeDp / 2f, y - p.sizeDp / 2f), size = Size(p.sizeDp, p.sizeDp))
            }
        }
    }
}

/** A small four-point sparkle/twinkle, drawn as two crossed lines. */
fun DrawScope.drawSparkle(center: Offset, armLength: Float, color: Color) {
    drawLine(color = color, start = Offset(center.x - armLength, center.y), end = Offset(center.x + armLength, center.y), strokeWidth = armLength * 0.18f, cap = StrokeCap.Round)
    drawLine(color = color, start = Offset(center.x, center.y - armLength), end = Offset(center.x, center.y + armLength), strokeWidth = armLength * 0.18f, cap = StrokeCap.Round)
}

/** A handful of looping firework bursts -- radiating sparks that expand and fade, then
 *  reappear from a new phase -- used for a "whole game complete" finale (e.g. Rocket
 *  Launch's moon landing), layered on top of [ConfettiOverlay] for a bigger celebration. */
data class FireworkBurst(val cx: Float, val cy: Float, val phase: Float, val color: Color)

@Composable
fun FireworksOverlay(modifier: Modifier = Modifier) {
    val bursts = remember {
        val colors = listOf(Color(0xFFFFEE58), Color(0xFFFF7043), Color(0xFF29B6F6), Color(0xFFAB47BC), Color(0xFF66BB6A), Color(0xFFEF5350))
        List(6) { i ->
            FireworkBurst(
                cx = 0.15f + Random.nextFloat() * 0.7f,
                cy = 0.1f + Random.nextFloat() * 0.45f,
                phase = i / 6f,
                color = colors[i % colors.size]
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "fireworks")
    val t by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = LinearEasing)),
        label = "fireworksT"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        bursts.forEach { b ->
            val localT = (t + b.phase) % 1f
            if (localT < 0.85f) {
                val expand = (localT / 0.5f).coerceIn(0f, 1f)
                val fade = 1f - ((localT - 0.5f) / 0.35f).coerceIn(0f, 1f)
                val center = Offset(b.cx * w, b.cy * h)
                val radius = w * 0.015f + w * 0.11f * expand
                val sparkCount = 10
                for (s in 0 until sparkCount) {
                    val angle = (2.0 * Math.PI * s / sparkCount).toFloat()
                    val end = Offset(center.x + radius * kotlin.math.cos(angle), center.y + radius * kotlin.math.sin(angle))
                    drawLine(color = b.color.copy(alpha = fade), start = center, end = end, strokeWidth = w * 0.006f, cap = StrokeCap.Round)
                }
                drawCircle(color = b.color.copy(alpha = fade * 0.7f), radius = w * 0.014f, center = center)
            }
        }
    }
}
