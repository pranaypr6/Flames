package com.app.flames.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.app.flames.ui.theme.LinePink
import com.app.flames.ui.theme.PaperCream
import com.app.flames.ui.theme.PaperCreamDeep

/**
 * A warm cream gradient with faint notebook rule-lines, evoking a love letter / diary page.
 */
@Composable
fun PaperBackground(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PaperCream, PaperCreamDeep)
                )
            )
    ) {
        val lineSpacing = 42f
        var y = 140f
        while (y < size.height) {
            drawLine(
                color = LinePink.copy(alpha = 0.5f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f
            )
            y += lineSpacing
        }
        // left margin rule, like a notebook page
        drawLine(
            color = LinePink.copy(alpha = 0.7f),
            start = Offset(48f, 0f),
            end = Offset(48f, size.height),
            strokeWidth = 2f
        )
    }
}
