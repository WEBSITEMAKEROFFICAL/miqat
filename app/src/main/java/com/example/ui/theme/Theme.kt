package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = SlateTealSecondary,
    onTertiary = Color.White,
    tertiaryContainer = SlateTealContainerLight,
    onTertiaryContainer = OnSlateTealContainerLight,
    background = AlabasterBg,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = MutedInkOnLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF9F5),
    surfaceContainer = ParchmentSurfaceVariant,
    surfaceContainerHigh = ParchmentSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFDFD8C8),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE0DBCE),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF5D1313)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = GoldBright,
    onSecondary = Color(0xFF332600),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = Color(0xFF7EC9BC),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF174B44),
    onTertiaryContainer = Color(0xFFC2F0E8),
    background = MidnightBg,
    onBackground = InkOnDark,
    surface = MidnightSurface,
    onSurface = InkOnDark,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = MutedInkOnDark,
    surfaceContainerLowest = Color(0xFF08110D),
    surfaceContainerLow = Color(0xFF101D18),
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = OutlineDark,
    outlineVariant = Color(0xFF263A31),
    error = Color(0xFFFF8F8F),
    onError = Color(0xFF5E0B0B),
    errorContainer = Color(0xFF6B1E1E),
    onErrorContainer = Color(0xFFFFDAD9)
)

val MiqatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MiqatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MiqatTypography,
            shapes = MiqatShapes,
            content = content
        )
    }
}
