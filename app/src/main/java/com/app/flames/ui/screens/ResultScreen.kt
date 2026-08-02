package com.app.flames.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.flames.ui.components.AdBanner
import com.app.flames.ui.components.ConfettiBurst
import com.app.flames.ui.components.FlamesRevealCeremony
import com.app.flames.ui.components.PaperBackground
import com.app.flames.ui.components.ParticleEffects
import com.app.flames.ui.theme.*
import com.app.flames.util.FlamesCalculation
import com.app.flames.util.ShareHelper
import com.app.flames.util.SoundHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    calculation: FlamesCalculation,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val soundHelper = remember { SoundHelper(context) }
    DisposableEffect(Unit) { onDispose { soundHelper.release() } }

    var ceremonyDone by remember { mutableStateOf(calculation.eliminationSteps.isEmpty()) }
    var confettiTrigger by remember { mutableStateOf(false) }

    // Animated score count-up, starts once the ceremony finishes
    val animatedScore = remember { Animatable(0f) }
    LaunchedEffect(ceremonyDone) {
        if (ceremonyDone) {
            confettiTrigger = true
            animatedScore.animateTo(
                targetValue = calculation.matchPercentage.toFloat(),
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FLAMES Result", fontFamily = CaveatFontFamily, fontSize = 28.sp, color = BerryDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BerryDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = { AdBanner() }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            PaperBackground()

            AnimatedContent(
                targetState = ceremonyDone,
                transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(250)) },
                label = "ceremonyToResult",
                modifier = Modifier.fillMaxSize()
            ) { done ->
                if (!done) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        FlamesRevealCeremony(
                            eliminationSteps = calculation.eliminationSteps,
                            onTick = {
                                soundHelper.playButtonSound()
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onComplete = { ceremonyDone = true }
                        )
                    }
                } else {
                    ParticleEffects()
                    ConfettiBurst(trigger = confettiTrigger)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${calculation.yourName}  ❤️  ${calculation.partnerName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = BerryDark,
                            textAlign = TextAlign.Center
                        )

                        // Result Badge Card, styled like a taped-in sticker
                        Box {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .rotate(-1.5f)
                                    .shadow(18.dp, shape = RoundedCornerShape(32.dp)),
                                shape = RoundedCornerShape(32.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(android.graphics.Color.parseColor(calculation.result.colorHex)).copy(alpha = 0.15f),
                                        modifier = Modifier.size(100.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = calculation.result.emoji, fontSize = 54.sp)
                                        }
                                    }

                                    Text(
                                        text = calculation.result.title,
                                        fontFamily = CaveatFontFamily,
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(android.graphics.Color.parseColor(calculation.result.colorHex))
                                    )

                                    LoveMeter(progress = animatedScore.value / 100f, label = "${animatedScore.value.toInt()}%")

                                    Text(
                                        text = "\"${calculation.result.description}\"",
                                        fontSize = 16.sp,
                                        color = InkSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                            // washi tape corners
                            TapeStrip(Modifier.align(Alignment.TopStart).offset(x = 18.dp, y = (-10).dp), GoldAccent)
                            TapeStrip(Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = (-10).dp), CoralPrimary)
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    ShareHelper.shareResult(
                                        context = context,
                                        yourName = calculation.yourName,
                                        partnerName = calculation.partnerName,
                                        resultType = calculation.result,
                                        percentage = calculation.matchPercentage
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .shadow(8.dp, shape = RoundedCornerShape(27.dp)),
                                shape = RoundedCornerShape(27.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Share Result",
                                        fontFamily = CaveatFontFamily,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BerryDark)
                            ) {
                                Text(
                                    text = "Calculate Another Pair",
                                    fontFamily = CaveatFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LoveMeter(progress: Float, label: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Love Meter",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InkPrimary
            )
            Text(
                text = label,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CoralDeep
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(BlushCard, RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(listOf(CoralPrimary, GoldAccent)),
                        RoundedCornerShape(50)
                    )
            )
        }
    }
}

@Composable
private fun TapeStrip(modifier: Modifier, color: Color) {
    Box(
        modifier = modifier
            .size(width = 44.dp, height = 16.dp)
            .rotate(-6f)
            .background(color.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
    )
}
