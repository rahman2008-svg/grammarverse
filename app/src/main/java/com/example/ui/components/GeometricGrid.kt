package com.example.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * Draws a subtle geometric grid of lines behind the container,
 * perfectly echoing the "Geometric Balance" theme.
 */
fun Modifier.geometricGrid(
    color: Color = Color(0xFF4F46E5).copy(alpha = 0.04f),
    gridSize: Float = 64f
): Modifier = this.drawBehind {
    val width = size.width
    val height = size.height

    // Horizontal grid lines
    var y = 0f
    while (y < height) {
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1.2f
        )
        y += gridSize
    }

    // Vertical grid lines
    var x = 0f
    while (x < width) {
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x, height),
            strokeWidth = 1.2f
        )
        x += gridSize
    }
}
