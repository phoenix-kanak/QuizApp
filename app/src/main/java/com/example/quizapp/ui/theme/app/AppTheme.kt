package com.example.quizapp.ui.theme.app

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppDimensions = staticCompositionLocalOf { AppDimensions() }
val LocalAppColorScheme = staticCompositionLocalOf { AppColorScheme() }
val LocalAppTypography = staticCompositionLocalOf { AppTypography(Typography()) }

object AppTheme {
    val dimens: AppDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalAppDimensions.current

    val colors: AppColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColorScheme.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current
}