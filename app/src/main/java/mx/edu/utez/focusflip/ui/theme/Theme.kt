package mx.edu.utez.focusflip.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FocusFlipColorScheme = darkColorScheme(
    primary = AccentGreen,
    onPrimary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
    error = DangerRed
)

@Composable
fun FocusFlipTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FocusFlipColorScheme,
        typography = Typography,
        content = content
    )
}
