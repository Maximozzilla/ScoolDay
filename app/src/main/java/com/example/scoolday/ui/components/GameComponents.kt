package com.example.scoolday.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoolday.data.ShapeType

@Composable
fun ShapeDrawer(shapeType: ShapeType) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (shapeType) {
            ShapeType.SQUARE -> {
                drawRect(color, size = Size(w, w))
            }
            ShapeType.CIRCLE -> {
                drawCircle(color, radius = w / 2)
            }
            ShapeType.RECTANGLE -> {
                drawRect(color, size = Size(w, w * 0.6f), topLeft = Offset(0f, w * 0.2f))
            }
            ShapeType.OVAL -> {
                drawOval(color, size = Size(w, w * 0.6f), topLeft = Offset(0f, w * 0.2f))
            }
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(w / 2, 0f)
                    lineTo(0f, h)
                    lineTo(w, h)
                    close()
                }
                drawPath(path, color, style = Fill)
            }
        }
    }
}

@Composable
fun LetterButton(letter: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(100.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiary
        )
    ) {
        Text(text = letter, fontSize = 36.sp)
    }
}
