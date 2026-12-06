package com.example.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

private val LightColorScheme = lightColorScheme(
    primary = HotelGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = HotelGreenContainer,
    onPrimaryContainer = Color(0xFF451A03),
    secondary = HotelAmberPrimary,
    onSecondary = Color.White,
    secondaryContainer = HotelAmberLight,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = HotelExpenseRed,
    onTertiary = Color.White,
    tertiaryContainer = HotelExpenseRedLight,
    onTertiaryContainer = Color(0xFF7F1D1D),
    background = HotelBackgroundLight,
    onBackground = HotelTextPrimary,
    surface = HotelSurfaceLight,
    onSurface = HotelTextPrimary,
    surfaceVariant = HotelSurfaceVariant,
    onSurfaceVariant = HotelTextSecondary,
    outline = HotelOutline,
    error = HotelExpenseRed,
    onError = Color.White
)

@Composable
fun HotelCashTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides TextStyle(fontFamily = HindSiliguriFontFamily),
            content = content
        )
    }
}
