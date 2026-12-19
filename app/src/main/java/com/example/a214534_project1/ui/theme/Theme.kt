package com.example.a214534_project1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light Theme
private val LightColorScheme = lightColorScheme(

    primary = ForestGreen,
    onPrimary = PureWhite,

    secondary = LeafGreen,
    onSecondary = PureWhite,

    tertiary = TextGreen,
    onTertiary = PureWhite,

    background = PageBackground,
    onBackground = PureBlack,

    surface = PureWhite,
    onSurface = ForestGreen,

    error = ExpenseRed,
    onError = PureWhite
)

// Dark Theme
private val DarkColorScheme = darkColorScheme(

    primary = LeafGreen,
    onPrimary = PureBlack,

    secondary = ForestGreen,
    onSecondary = PureWhite,

    tertiary = LightGreen,
    onTertiary = PureBlack,

    background = Color(0xFF121A15),
    onBackground = PureWhite,

    surface = Color(0xFF1C2921),
    onSurface = PureWhite,

    error = ExpenseRed,
    onError = PureWhite
)

@Composable
fun A214534_project1Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}