package com.example.scoolday.data

import androidx.compose.ui.graphics.Color

enum class ShapeType(val displayName: String) {
    SQUARE("Square"),
    TRIANGLE("Triangle"),
    RECTANGLE("Rectangle"),
    CIRCLE("Circle"),
    OVAL("Oval")
}

data class ColorItem(val name: String, val color: Color)

val learningColors = listOf(
    ColorItem("Red", Color.Red),
    ColorItem("Blue", Color.Blue),
    ColorItem("Green", Color.Green),
    ColorItem("Yellow", Color.Yellow),
    ColorItem("Pink", Color(0xFFFFC0CB)),
    ColorItem("Orange", Color(0xFFFFA500)),
    ColorItem("Purple", Color(0xFF800080)),
    ColorItem("Brown", Color(0xFF8B4513))
)
