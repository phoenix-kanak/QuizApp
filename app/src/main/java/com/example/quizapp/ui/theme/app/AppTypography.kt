package com.example.quizapp.ui.theme.app

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

data class AppTypography(
    val displayMedium: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val labelLarge: TextStyle,
)

fun AppTypography(material: Typography) = AppTypography(
    displayMedium = material.displayMedium,
    headlineMedium = material.headlineMedium,
    headlineSmall = material.headlineSmall,
    titleMedium = material.titleMedium,
    bodyLarge = material.bodyLarge,
    bodyMedium = material.bodyMedium,
    labelLarge = material.labelLarge,
)