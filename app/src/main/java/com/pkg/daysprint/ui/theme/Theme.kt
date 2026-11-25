package com.pkg.daysprint.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DaySprintColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val subtleBorder: Color,
    val primary: Color,
    val onPrimaryAccent: Color,
    val orangeAccent: Color,
    val redAccent: Color,
    val blueAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
)

private val DarkDaySprintColors = DaySprintColors(
    isDark = true,
    background = DarkBg,
    surface = DarkSurface,
    elevated = DarkElevated,
    subtleBorder = DarkSubtleBorder,
    primary = EmeraldPrimary,
    onPrimaryAccent = Color.Black,
    orangeAccent = OrangeAccent,
    redAccent = RedAccent,
    blueAccent = BlueAccent,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
)

private val LightDaySprintColors = DaySprintColors(
    isDark = false,
    background = LightBg,
    surface = LightSurface,
    elevated = LightElevated,
    subtleBorder = LightSubtleBorder,
    primary = LightEmeraldPrimary,
    onPrimaryAccent = Color.White,
    orangeAccent = LightOrangeAccent,
    redAccent = LightRedAccent,
    blueAccent = LightBlueAccent,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
)

val LocalDaySprintColors = staticCompositionLocalOf { DarkDaySprintColors }

object DaySprintTheme {
    val colors: DaySprintColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDaySprintColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.Black,
    primaryContainer = DarkElevated,
    onPrimaryContainer = TextPrimary,
    secondary = BlueAccent,
    onSecondary = Color.Black,
    secondaryContainer = DarkElevated,
    onSecondaryContainer = TextSecondary,
    background = DarkBg,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = TextSecondary,
    outline = DarkSubtleBorder,
    error = RedAccent,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = LightEmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF7E6),
    onPrimaryContainer = Color(0xFF00210B),
    secondary = LightBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = LightElevated,
    onSecondaryContainer = LightTextSecondary,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightSubtleBorder,
    error = LightRedAccent,
    onError = Color.White,
)

@Composable
fun DaySprintTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) DarkDaySprintColors else LightDaySprintColors

    CompositionLocalProvider(LocalDaySprintColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
