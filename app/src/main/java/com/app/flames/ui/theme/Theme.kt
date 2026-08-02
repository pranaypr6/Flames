package com.app.flames.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    secondary = CoralDeep,
    onSecondary = Color.White,
    tertiary = GoldAccent,
    onTertiary = BerryDark,
    background = PaperCream,
    onBackground = InkPrimary,
    surface = BlushCard,
    onSurface = InkPrimary,
    error = CoralDeep
)

@Composable
fun FlamesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
