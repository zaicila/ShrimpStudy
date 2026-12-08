package com.zaicila.shrimpstudy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFB92338), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2E5), onPrimaryContainer = Color(0xFF790D20),
    secondary = Color(0xFF9A3946), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5E7), onSecondaryContainer = Color(0xFF781B2B),
    tertiary = Color(0xFF9A3946), onTertiary = Color.White,
    background = Color(0xFFFAF7F7), onBackground = Color(0xFF21191B),
    surface = Color.White, onSurface = Color(0xFF21191B),
    surfaceVariant = Color(0xFFF5E9EA), onSurfaceVariant = Color(0xFF67565A),
    surfaceContainer = Color(0xFFFFF0F1), surfaceContainerHigh = Color(0xFFF5E9EA),
    outline = Color(0xFF89777B), outlineVariant = Color(0xFFE8DADD)
)
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8793), onPrimary = Color(0xFF510715),
    primaryContainer = Color(0xFF551D28), onPrimaryContainer = Color(0xFFFFD9DD),
    secondary = Color(0xFFFFA6AF), onSecondary = Color(0xFF53141E),
    secondaryContainer = Color(0xFF49252C), onSecondaryContainer = Color(0xFFFFD9DD),
    tertiary = Color(0xFFFFA6AF), onTertiary = Color(0xFF53141E),
    background = Color(0xFF101012), onBackground = Color(0xFFF8F2F3),
    surface = Color(0xFF1C1B1E), onSurface = Color(0xFFF8F2F3),
    surfaceVariant = Color(0xFF30272B), onSurfaceVariant = Color(0xFFD1BFC3),
    surfaceContainer = Color(0xFF211E22), surfaceContainerHigh = Color(0xFF30272B),
    outline = Color(0xFFAA969B), outlineVariant = Color(0xFF44383D)
)
@Composable
fun ShrimpStudyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp)),
        content = content
    )
}