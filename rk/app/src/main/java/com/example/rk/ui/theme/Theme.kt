package com.example.rk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AmbientAmber,
    secondary = WarnOrange,
    tertiary = CautionYellow,
    error = DangerRed,
    background = DarkNavy,
    surface = SurfaceDark,
    onPrimary = TextOnAmber,
    onBackground = TextOnDark,
    onSurface = TextOnDark,
    onError = White
)

@Composable
fun RakshaKavachTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
