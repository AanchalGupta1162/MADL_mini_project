package com.example.closet_iq.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val minimalistFont = FontFamily.SansSerif

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Light,
        fontSize = 57.sp,
        letterSpacing = 2.sp
    ),
    displayMedium = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Light,
        fontSize = 45.sp,
        letterSpacing = 2.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Light,
        fontSize = 32.sp,
        letterSpacing = 4.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Light,
        fontSize = 28.sp,
        letterSpacing = 3.sp
    ),
    titleLarge = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Light,
        fontSize = 22.sp,
        letterSpacing = 4.sp
    ),
    titleMedium = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 2.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.5.sp
    ),
    labelLarge = TextStyle(
        fontFamily = minimalistFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 1.sp
    )
)
