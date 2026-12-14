package com.example.braintease.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Indigo80,
    onPrimary = Indigo20,
    primaryContainer = Indigo40,
    onPrimaryContainer = Indigo90,
    secondary = Teal80,
    tertiary = Amber80
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo40,
    primaryContainer = Indigo90,
    onPrimaryContainer = Indigo20,
    secondary = Teal40,
    tertiary = Amber40
)

/** The app uses its own colors, so it looks the same on every phone. */
@Composable
fun BrainTeaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
