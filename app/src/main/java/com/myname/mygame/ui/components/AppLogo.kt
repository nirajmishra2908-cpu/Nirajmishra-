package com.myname.mygame.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myname.mygame.ui.theme.BallCoral
import com.myname.mygame.ui.theme.BallHighlight
import com.myname.mygame.ui.theme.CyanSecondaryDark

/**
 * Custom drawn colorful game logo used on both the Splash and Home screens.
 */
@Composable
fun AppLogo(
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Outer badge background
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81))
            ),
            radius = radius,
            center = center
        )

        // Electric cyan target ring
        drawCircle(
            color = CyanSecondaryDark,
            radius = radius * 0.72f,
            center = center,
            style = Stroke(width = radius * 0.11f)
        )

        // Coral game ball core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BallHighlight, BallCoral),
                center = Offset(center.x - radius * 0.16f, center.y - radius * 0.16f),
                radius = radius * 0.65f
            ),
            radius = radius * 0.44f,
            center = center
        )

        // Specular shine dot
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = radius * 0.11f,
            center = Offset(center.x - radius * 0.14f, center.y - radius * 0.14f)
        )
    }
}
