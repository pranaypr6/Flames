package com.app.flames.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlin.random.Random

data class Particle(
    val x: Float,
    val initialY: Float,
    val speed: Float,
    val size: Float,
    val symbol: String
)

@Composable
fun ParticleEffects(modifier: Modifier = Modifier) {
    val particles = remember {
        List(16) {
            Particle(
                x = Random.nextFloat(),
                initialY = Random.nextFloat() * 1000f,
                speed = Random.nextFloat() * 200f + 150f,
                size = Random.nextFloat() * 14f + 18f,
                symbol = listOf("❤️", "💖", "✨").random()
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "particles")
    val offsetY = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleY"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        particles.forEach { particle ->
            val currentY = (particle.initialY + offsetY.value * (particle.speed / 200f)) % height
            val currentX = particle.x * width

            drawContext.canvas.nativeCanvas.drawText(
                particle.symbol,
                currentX,
                height - currentY,
                android.graphics.Paint().apply {
                    textSize = particle.size.dp.toPx()
                    isAntiAlias = true
                }
            )
        }
    }
}
