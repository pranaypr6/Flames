package com.app.flames.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.flames.ui.theme.BerryDark
import com.app.flames.ui.theme.CaveatFontFamily
import com.app.flames.ui.theme.CoralPrimary
import com.app.flames.ui.theme.CoralDeep
import com.app.flames.ui.theme.GoldAccent
import com.app.flames.ui.theme.InkSecondary
import kotlinx.coroutines.delay

private val FlamesLetters = listOf('F', 'L', 'A', 'M', 'E', 'S')

/**
 * Recreates the pen-and-paper ritual of crossing out F-L-A-M-E-S letters one by one,
 * building suspense before the final result is revealed.
 */
@Composable
fun FlamesRevealCeremony(
    eliminationSteps: List<String>,
    onTick: () -> Unit = {},
    onComplete: () -> Unit
) {
    var struckCount by remember { mutableStateOf(0) }
    val struckLetters = eliminationSteps.take(struckCount).map { it[0] }.toSet()
    val winner = FlamesLetters.firstOrNull { it !in eliminationSteps.map { s -> s[0] } }
    val isDone = struckCount >= eliminationSteps.size

    LaunchedEffect(eliminationSteps) {
        delay(450)
        for (i in eliminationSteps.indices) {
            struckCount = i + 1
            onTick()
            delay(430)
        }
        delay(750)
        onComplete()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Text(
            text = "Let's see...",
            fontFamily = CaveatFontFamily,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = BerryDark
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlamesLetters.forEach { letter ->
                LetterTile(
                    letter = letter,
                    struck = letter in struckLetters,
                    winner = isDone && letter == winner
                )
            }
        }
    }
}

@Composable
private fun LetterTile(letter: Char, struck: Boolean, winner: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (winner) 1.28f else if (struck) 0.86f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tileScale"
    )
    val strikeProgress by animateFloatAsState(
        targetValue = if (struck) 1f else 0f,
        animationSpec = tween(300),
        label = "strike"
    )
    val bg = when {
        winner -> GoldAccent
        struck -> Color(0xFFEBDFDA)
        else -> Color.White
    }
    val textColor = when {
        winner -> BerryDark
        struck -> InkSecondary.copy(alpha = 0.55f)
        else -> CoralPrimary
    }

    Box(
        modifier = Modifier
            .size(46.dp)
            .scale(scale)
            .shadow(if (winner) 10.dp else 3.dp, RoundedCornerShape(14.dp))
            .background(bg, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.toString(),
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = textColor
        )
        if (strikeProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(strikeProgress)
                    .height(3.dp)
                    .rotate(-14f)
                    .background(CoralDeep, RoundedCornerShape(2.dp))
            )
        }
    }
}
