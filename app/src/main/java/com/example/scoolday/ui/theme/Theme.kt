package com.example.scoolday.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// A single, cohesive Material 3 palette used app-wide -- indigo as the primary "brand"
// color (trustworthy, legible, not too playful), teal as a secondary accent, and warm
// amber reserved for achievement/XP moments (streaks, level-ups, stars). Individual
// screens should read colors from MaterialTheme.colorScheme rather than hardcoding hex,
// so the whole app stays visually consistent and this palette can be retuned in one place.
val sCoolDayPrimary = Color(0xFF1E88E5)
val sCoolDayOnPrimary = Color(0xFFFFFFFF)
val sCoolDayPrimaryContainer = Color(0xFFCFE6FF)
val sCoolDayOnPrimaryContainer = Color(0xFF06325C)

val sCoolDaySecondary = Color(0xFF2E9E5B)
val sCoolDayOnSecondary = Color(0xFFFFFFFF)
val sCoolDaySecondaryContainer = Color(0xFFCFF3D9)
val sCoolDayOnSecondaryContainer = Color(0xFF0B4023)

val sCoolDayTertiary = Color(0xFFFB8C00)
val sCoolDayOnTertiary = Color(0xFF3A1D00)
val sCoolDayTertiaryContainer = Color(0xFFFFDDB3)
val sCoolDayOnTertiaryContainer = Color(0xFF4A2600)

val sCoolDayBackground = Color(0xFFF6FAFF)
val sCoolDaySurface = Color(0xFFFFFFFF)
val sCoolDaySurfaceVariant = Color(0xFFE7F1FF)
val sCoolDayOnSurface = Color(0xFF1B1B22)
val sCoolDayOnSurfaceVariant = Color(0xFF46464F)
val sCoolDayOutline = Color(0xFFC6C6D0)

// Fixed (non-theme-reactive) foreground colors for the muted pastel tile/card backgrounds
// used by MainMenuScreen and GradeSelectionScreen (see their TILE_*/gradeCards colors).
// Those backgrounds are deliberately the same light pastel in both light and dark mode,
// so their icon/text must stay fixed dark too -- using MaterialTheme.colorScheme.onSurface
// there would flip to a near-white tone in dark mode and become nearly invisible against
// the still-light card.
val sCoolDayOnTile = Color(0xFF1B1B22)
val sCoolDayOnTileVariant = Color(0xFF46464F)

// Kept for any leftover reference; new work should prefer the tokens above.
val SoftBlue = sCoolDayPrimary
val BrightYellow = sCoolDayTertiary
val FunPink = Color(0xFFF06292)
val PlayfulGreen = sCoolDaySecondary

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CCBFF),
    onPrimary = Color(0xFF063258),
    primaryContainer = Color(0xFF1B4A78),
    onPrimaryContainer = sCoolDayPrimaryContainer,
    secondary = Color(0xFF7FE3A8),
    onSecondary = Color(0xFF04351C),
    secondaryContainer = Color(0xFF0F5A34),
    onSecondaryContainer = sCoolDaySecondaryContainer,
    tertiary = Color(0xFFFFB871),
    onTertiary = Color(0xFF4A2600),
    background = Color(0xFF131318),
    surface = Color(0xFF1C1C22),
    surfaceVariant = Color(0xFF2C2C35),
    onBackground = Color(0xFFE4E2E8),
    onSurface = Color(0xFFE4E2E8),
    onSurfaceVariant = Color(0xFFC7C5D0),
    outline = Color(0xFF8F8E99)
)

private val LightColorScheme = lightColorScheme(
    primary = sCoolDayPrimary,
    onPrimary = sCoolDayOnPrimary,
    primaryContainer = sCoolDayPrimaryContainer,
    onPrimaryContainer = sCoolDayOnPrimaryContainer,
    secondary = sCoolDaySecondary,
    onSecondary = sCoolDayOnSecondary,
    secondaryContainer = sCoolDaySecondaryContainer,
    onSecondaryContainer = sCoolDayOnSecondaryContainer,
    tertiary = sCoolDayTertiary,
    onTertiary = sCoolDayOnTertiary,
    tertiaryContainer = sCoolDayTertiaryContainer,
    onTertiaryContainer = sCoolDayOnTertiaryContainer,
    background = sCoolDayBackground,
    surface = sCoolDaySurface,
    surfaceVariant = sCoolDaySurfaceVariant,
    onBackground = sCoolDayOnSurface,
    onSurface = sCoolDayOnSurface,
    onSurfaceVariant = sCoolDayOnSurfaceVariant,
    outline = sCoolDayOutline
)

val sCoolDayShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun sCoolDayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = sCoolDayShapes,
        content = content
    )
}
