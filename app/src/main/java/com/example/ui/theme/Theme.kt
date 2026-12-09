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
import com.example.model.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = SoftCobaltContainer,
    onPrimaryContainer = OnSoftCobaltContainer,
    secondary = AmberGold,
    onSecondary = Color.White,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = OnSoftGoldContainer,
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = SoftEmeraldContainer,
    onTertiaryContainer = OnSoftEmeraldContainer,
    background = WarmIvoryBg,
    onBackground = DeepSlateInk,
    surface = CrispSurface,
    onSurface = DeepSlateInk,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = MutedSlateInk,
    outline = SubtleOutline,
    error = PriorityHighRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = LightIndigoPrimary,
    onPrimary = OnSoftCobaltContainer,
    primaryContainer = RoyalIndigo,
    onPrimaryContainer = SoftCobaltContainer,
    secondary = LightGoldSecondary,
    onSecondary = OnSoftGoldContainer,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = SoftGoldContainer,
    tertiary = LightEmeraldTertiary,
    onTertiary = OnSoftEmeraldContainer,
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = SoftEmeraldContainer,
    background = DarkNavyBg,
    onBackground = CrispLightInk,
    surface = DarkSlateSurface,
    onSurface = CrispLightInk,
    surfaceVariant = DarkElevatedCard,
    onSurfaceVariant = MutedLightInk,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GoalsListTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
