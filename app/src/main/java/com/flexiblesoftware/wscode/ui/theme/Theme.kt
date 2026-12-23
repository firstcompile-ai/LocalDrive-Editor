package com.flexiblesoftware.wscode.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkPalette = darkColorScheme(
    primary = Color(0xFF4A9EFF),
    onPrimary = Color(0xFF0A192F),
    primaryContainer = Color(0xFF1B3A5C),
    onPrimaryContainer = Color(0xFFD6E9FF),
    background = Color(0xFF1E1E1E),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF252526),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF2D2D30),
    onSurfaceVariant = Color(0xFF9E9E9E),
    outlineVariant = Color(0xFF3C3F41),
    error = Color(0xFFF44747)
)

private val LightPalette = lightColorScheme(
    primary = Color(0xFF0969DA),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF4FF),
    onPrimaryContainer = Color(0xFF0A3069),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1F2328),
    surface = Color(0xFFF6F8FA),
    onSurface = Color(0xFF1F2328),
    surfaceVariant = Color(0xFFEAECEF),
    onSurfaceVariant = Color(0xFF57606A),
    outlineVariant = Color(0xFFD0D7DE),
    error = Color(0xFFCF222E)
)

@Composable
fun LocalDriveTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkPalette else LightPalette,
        content = content
    )
}
