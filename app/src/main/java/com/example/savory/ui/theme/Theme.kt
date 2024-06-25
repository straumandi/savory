// Theme.kt
// This file contains the customLightColorScheme function that defines the color scheme used in the app.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun customLightColorScheme(): ColorScheme {
    return lightColorScheme(
        primary = CustomPrimary,
        onPrimary = CustomOnPrimary,
        primaryContainer = CustomPrimaryContainer,
        onPrimaryContainer = CustomOnPrimaryContainer,
        inversePrimary = CustomInversePrimary,
        secondary = CustomSecondary,
        onSecondary = CustomOnSecondary,
        secondaryContainer = CustomSecondaryContainer,
        onSecondaryContainer = CustomOnSecondaryContainer,
        tertiary = CustomTertiary,
        onTertiary = CustomOnTertiary,
        tertiaryContainer = CustomTertiaryContainer,
        onTertiaryContainer = CustomOnTertiaryContainer,
        background = CustomBackground,
        onBackground = CustomOnBackground,
        surface = CustomSurface,
        onSurface = CustomOnSurface,
        surfaceVariant = CustomSurfaceVariant,
        onSurfaceVariant = CustomOnSurfaceVariant,
        surfaceTint = CustomSurfaceTint,
        inverseSurface = CustomInverseSurface,
        inverseOnSurface = CustomInverseOnSurface,
        error = CustomError,
        onError = CustomOnError,
        errorContainer = CustomErrorContainer,
        onErrorContainer = CustomOnErrorContainer,
        outline = CustomOutline,
        outlineVariant = CustomOutlineVariant,
        scrim = CustomScrim,
    )
}

@Composable
fun SavoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = customLightColorScheme()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
