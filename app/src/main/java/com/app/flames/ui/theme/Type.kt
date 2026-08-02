package com.app.flames.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.app.flames.R

// Handwritten script for the emotional, "cute" moments (titles, names, big reveals)
val CaveatFontFamily = FontFamily(
    Font(R.font.caveat_regular, FontWeight.Normal)
)

// Clean rounded sans for anything that needs to stay easily legible
val BodyFontFamily = FontFamily.Default

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = CaveatFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        color = BerryDark
    ),
    headlineMedium = TextStyle(
        fontFamily = CaveatFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = BerryDark
    ),
    titleLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = InkPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = InkPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = InkSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = InkPrimary
    )
)
