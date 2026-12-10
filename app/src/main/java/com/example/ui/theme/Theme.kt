package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.ColorPalette
import com.example.model.FullUserPreferences
import com.example.model.ThemeMode

val LocalAppPreferences = staticCompositionLocalOf { FullUserPreferences() }

@Composable
fun GoalsListTheme(
    preferences: FullUserPreferences = FullUserPreferences(),
    content: @Composable () -> Unit
) {
    val isDark = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val primarySeed = if (preferences.colorPalette == ColorPalette.CUSTOM) {
        Color(preferences.customAccentArgb.toInt())
    } else {
        preferences.colorPalette.primary
    }
    val secondarySeed = preferences.colorPalette.secondary
    val tertiarySeed = preferences.colorPalette.tertiary

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = lerp(primarySeed, Color.White, 0.42f),
            onPrimary = Color(0xFF0A142E),
            primaryContainer = lerp(primarySeed, Color.Black, 0.25f),
            onPrimaryContainer = lerp(primarySeed, Color.White, 0.85f),
            secondary = lerp(secondarySeed, Color.White, 0.35f),
            onSecondary = Color(0xFF3F1D03),
            secondaryContainer = lerp(secondarySeed, Color.Black, 0.55f),
            onSecondaryContainer = lerp(secondarySeed, Color.White, 0.85f),
            tertiary = lerp(tertiarySeed, Color.White, 0.38f),
            onTertiary = Color(0xFF022C22),
            tertiaryContainer = lerp(tertiarySeed, Color.Black, 0.52f),
            onTertiaryContainer = lerp(tertiarySeed, Color.White, 0.85f),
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
    } else {
        lightColorScheme(
            primary = primarySeed,
            onPrimary = Color.White,
            primaryContainer = lerp(primarySeed, Color.White, 0.84f),
            onPrimaryContainer = lerp(primarySeed, Color.Black, 0.55f),
            secondary = secondarySeed,
            onSecondary = Color.White,
            secondaryContainer = lerp(secondarySeed, Color.White, 0.84f),
            onSecondaryContainer = lerp(secondarySeed, Color.Black, 0.6f),
            tertiary = tertiarySeed,
            onTertiary = Color.White,
            tertiaryContainer = lerp(tertiarySeed, Color.White, 0.84f),
            onTertiaryContainer = lerp(tertiarySeed, Color.Black, 0.6f),
            background = WarmIvoryBg,
            onBackground = DeepSlateInk,
            surface = CrispSurface,
            onSurface = DeepSlateInk,
            surfaceVariant = lerp(primarySeed, Color.White, 0.90f),
            onSurfaceVariant = MutedSlateInk,
            outline = SubtleOutline,
            error = PriorityHighRed,
            onError = Color.White
        )
    }

    val corners = preferences.cornerStyle
    val dynamicShapes = Shapes(
        small = RoundedCornerShape(corners.smallDp.dp),
        medium = RoundedCornerShape(corners.mediumDp.dp),
        large = RoundedCornerShape(corners.largeDp.dp),
        extraLarge = RoundedCornerShape((corners.largeDp + 6).dp)
    )

    val dynamicTypography = buildAppTypography(
        fontChoice = preferences.fontChoice,
        customFontPath = preferences.customFontPath,
        scale = preferences.fontScale
    )

    val direction = if (preferences.languageTone.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalAppPreferences provides preferences
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = dynamicTypography,
            shapes = dynamicShapes,
            content = content
        )
    }
}
