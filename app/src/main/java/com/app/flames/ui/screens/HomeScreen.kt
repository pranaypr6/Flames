package com.app.flames.ui.screens

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.app.flames.ui.components.AdBanner
import com.app.flames.ui.components.PaperBackground
import com.app.flames.ui.theme.*
import com.app.flames.util.AdMobHelper
import com.app.flames.util.FlamesCalculation
import com.app.flames.util.FlamesEngine
import com.app.flames.util.SoundHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCalculate: (FlamesCalculation) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val soundHelper = remember { SoundHelper(context) }
    DisposableEffect(Unit) { onDispose { soundHelper.release() } }

    var yourName by remember { mutableStateOf("") }
    var partnerName by remember { mutableStateOf("") }
    var yourError by remember { mutableStateOf(false) }
    var partnerError by remember { mutableStateOf(false) }
    var yourShakeTrigger by remember { mutableStateOf(0) }
    var partnerShakeTrigger by remember { mutableStateOf(0) }

    val heartPulse = rememberInfiniteTransition(label = "heartPulse")
    val heartScale by heartPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartScale"
    )

    val ctaInteraction = remember { MutableInteractionSource() }
    val ctaPressed by ctaInteraction.collectIsPressedAsState()
    val ctaScale by animateFloatAsState(
        targetValue = if (ctaPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ctaScale"
    )

    Scaffold(
        bottomBar = { AdBanner() }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            PaperBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 28.dp, bottom = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FLAMES",
                            style = Typography.displayLarge,
                            fontSize = 54.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier
                                .size(28.dp)
                                .scale(heartScale)
                        )
                    }
                    Text(
                        text = "find your love destiny, one letter at a time",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = InkSecondary,
                        letterSpacing = 0.3.sp
                    )
                }

                // Input "sticker" tags
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NameTagField(
                        value = yourName,
                        onValueChange = {
                            yourName = it
                            yourError = false
                        },
                        label = "Your Name",
                        icon = Icons.Default.Person,
                        pinColor = CoralPrimary,
                        rotationDeg = -2.5f,
                        isError = yourError,
                        errorText = "your name is missing!",
                        shakeTrigger = yourShakeTrigger
                    )

                    // Pulsing heart divider linking the two name tags
                    Box(
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .zIndex(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BlushCard,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .scale(heartScale)
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier
                                    .padding(9.dp)
                                    .fillMaxSize()
                            )
                        }
                    }

                    NameTagField(
                        value = partnerName,
                        onValueChange = {
                            partnerName = it
                            partnerError = false
                        },
                        label = "Partner's Name",
                        icon = Icons.Default.Favorite,
                        pinColor = GoldAccent,
                        rotationDeg = 2.5f,
                        isError = partnerError,
                        errorText = "partner's name is missing!",
                        shakeTrigger = partnerShakeTrigger
                    )
                }

                // Calculate Action Button
                Button(
                    onClick = {
                        val n1 = yourName.trim()
                        val n2 = partnerName.trim()
                        if (n1.isEmpty()) {
                            yourError = true
                            yourShakeTrigger++
                            soundHelper.playErrorSound()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            return@Button
                        }
                        if (n2.isEmpty()) {
                            partnerError = true
                            partnerShakeTrigger++
                            soundHelper.playErrorSound()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            return@Button
                        }

                        soundHelper.playButtonSound()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)

                        val calculation = FlamesEngine.calculate(n1, n2)

                        val activity = context as? Activity
                        if (activity != null) {
                            AdMobHelper.showInterstitialAd(activity) {
                                onCalculate(calculation)
                            }
                        } else {
                            onCalculate(calculation)
                        }
                    },
                    interactionSource = ctaInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .scale(ctaScale)
                        .shadow(10.dp, shape = RoundedCornerShape(29.dp)),
                    shape = RoundedCornerShape(29.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "💘  Calculate FLAMES",
                            fontFamily = CaveatFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun NameTagField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    pinColor: Color,
    rotationDeg: Float,
    isError: Boolean,
    errorText: String,
    shakeTrigger: Int
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val seq = listOf(-10f, 10f, -7f, 7f, -3f, 0f)
            for (v in seq) {
                shakeOffset.animateTo(v, animationSpec = tween(45))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = shakeOffset.value.dp)
                .rotate(rotationDeg)
                .shadow(8.dp, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = pinColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = pinColor,
                        modifier = Modifier
                            .padding(7.dp)
                            .fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = {
                        Text(label, fontFamily = CaveatFontFamily, fontSize = 22.sp, color = InkSecondary)
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = CaveatFontFamily,
                        fontSize = 24.sp,
                        color = InkPrimary
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        // Little washi-tape corner accent
        Box(
            modifier = Modifier
                .padding(start = 24.dp)
                .size(width = 30.dp, height = 12.dp)
                .rotate(rotationDeg + 45f)
                .background(pinColor.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                .align(Alignment.TopStart)
        )
    }
    if (isError) {
        Text(
            text = errorText,
            fontFamily = CaveatFontFamily,
            fontSize = 16.sp,
            color = CoralDeep,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
