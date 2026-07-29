package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF004D4D),
    secondary = BentoBlueSecondary,
    secondaryContainer = Color(0xFF1E293B),
    tertiary = BentoBlueLight,
    background = BentoDarkBg,
    surface = BentoDarkSurface,
    surfaceVariant = BentoDarkCard,
    outline = Color(0xFF334155),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF8FAFC)
)

private val LightColorScheme = lightColorScheme(
    primary = BentoTealPrimary,
    onPrimary = BentoTealOnPrimary,
    primaryContainer = BentoTealContainer,
    secondary = BentoBlueSecondary,
    secondaryContainer = BentoBlueContainer,
    tertiary = BentoBlueLight,
    background = BentoBackground,
    surface = BentoSurface,
    surfaceVariant = BentoTealContainer,
    outline = BentoTealBorder,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our handcrafted medical scheme for visual consistency
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

