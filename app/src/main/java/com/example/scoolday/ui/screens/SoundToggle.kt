package com.example.scoolday.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Small speaker toggle placed in the corner of every game screen so a student (or
 * parent) can flip the voice-over on/off without leaving the game to visit Settings.
 * It reads/writes the same SessionManager.soundEnabled flag as the Settings screen
 * switch -- there's only one sound preference, just two convenient places to flip it.
 */
@Composable
fun VoiceOverToggle(enabled: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = { onToggle(!enabled) },
        modifier = modifier.background(Color(0x33000000), shape = CircleShape)
    ) {
        Icon(
            imageVector = if (enabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
            contentDescription = if (enabled) "Turn voice-over off" else "Turn voice-over on",
            tint = Color.White
        )
    }
}
