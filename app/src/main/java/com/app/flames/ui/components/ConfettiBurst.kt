package com.app.flames.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private data class ConfettiPiece(
    val angle: Float,
    val distance: Float,
    val size: Float,
    val symbol: String,
    val spin: Float
)

/**
 * A one-shot radial burst of hearts/sparkles from the center-top of the screen,
 * meant to fire the moment a FLAMES result is revealed.
 */
@Composable
fun ConfettiBurst(
    trigger: Boolean,
    symbols: List<String> = listOf("❤️", "✨", "🎉", "💖", "💍")
) {
    val pieces = remember {
        List(30) {
            ConfettiPiece(
                angle = Random.nextFloat() * 360f,
                distance = Random.nextFloat() * 260f + 120f,
                size = Random.nextFloat() * 10f + 16f,
                symbol = symbols.random(),
                spin = Random.nextFloat() * 8f - 4f
            )
        }
    }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
        }
    }

    if (progress.value > 0f && progress.value < 1f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.3f
            val t = progress.value
            val fall = t * t * 220f
            val fade = (1f - t).coerceIn(0f, 1f)

            pieces.forEach { p ->
                val rad = Math.toRadians(p.angle.toDouble())
                val d = p.distance * t
                val x = cx + kotlin.math.cos(rad).toFloat() * d
                val y = cy + kotlin.math.sin(rad).toFloat() * d * 0.55f + fall

                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(x, y)
                    rotate(p.spin * t * 90f)
                    val paint = android.graphics.Paint().apply {
                        textSize = p.size.dp.toPx()
                        alpha = (fade * 255).toInt().coerceIn(0, 255)
                        isAntiAlias = true
                    }
                    drawText(p.symbol, 0f, 0f, paint)
                    restore()
                }
            }
        }
    }
}
