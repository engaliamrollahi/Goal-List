package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AnimationLevel
import com.example.model.CardStyle
import com.example.ui.theme.LocalAppPreferences

data class CardPaletteVisual(
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color,
    val topBevelHighlight: Color,
    val contentColor: Color,
    val secondaryContentColor: Color,
    val accentColor: Color
)

@Composable
fun resolveCardPalette(
    styleOverride: CardStyle? = null
): CardPaletteVisual {
    val prefs = LocalAppPreferences.current
    val style = styleOverride ?: prefs.cardStyle
    val scheme = MaterialTheme.colorScheme

    return when (style) {
        CardStyle.QUIZ_BLUE -> CardPaletteVisual(
            topColor = Color(0xFF1D4ED8),
            bottomColor = Color(0xFF172554),
            lipColor = Color(0xFF0B1437),
            topBevelHighlight = Color(0x9993C5FD),
            contentColor = Color.White,
            secondaryContentColor = Color(0xFFE0F2FE),
            accentColor = Color(0xFFFCD34D)
        )
        CardStyle.SKY_BLUE -> CardPaletteVisual(
            topColor = Color(0xFF0284C7),
            bottomColor = Color(0xFF075985),
            lipColor = Color(0xFF0C4A6E),
            topBevelHighlight = Color(0x99BAE6FD),
            contentColor = Color.White,
            secondaryContentColor = Color(0xFFE0F2FE),
            accentColor = Color(0xFFFDE047)
        )
        CardStyle.NAVY_GOLD -> CardPaletteVisual(
            topColor = Color(0xFF1E293B),
            bottomColor = Color(0xFF0F172A),
            lipColor = Color(0xFF020617),
            topBevelHighlight = Color(0xAAFACD3D),
            contentColor = Color(0xFFFFFBEB),
            secondaryContentColor = Color(0xFFFDE68A),
            accentColor = Color(0xFFFBBF24)
        )
        CardStyle.LIGHT_GLASS -> CardPaletteVisual(
            topColor = Color(0xEEFFFFFF),
            bottomColor = Color(0xDDEFF6FF),
            lipColor = Color(0xFFCBD5E1),
            topBevelHighlight = Color(0xFFFFFFFF),
            contentColor = Color(0xFF0F172A),
            secondaryContentColor = Color(0xFF475569),
            accentColor = scheme.primary
        )
        CardStyle.THEME_MATCH -> CardPaletteVisual(
            topColor = scheme.surface,
            bottomColor = scheme.surfaceVariant.copy(alpha = 0.85f),
            lipColor = scheme.outline.copy(alpha = 0.75f),
            topBevelHighlight = Color.White.copy(alpha = 0.55f),
            contentColor = scheme.onSurface,
            secondaryContentColor = scheme.onSurfaceVariant,
            accentColor = scheme.primary
        )
    }
}

@Composable
fun Beveled3DCard(
    modifier: Modifier = Modifier,
    styleOverride: CardStyle? = null,
    cornerRadius: Dp? = null,
    enableShimmer: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.(CardPaletteVisual) -> Unit
) {
    val prefs = LocalAppPreferences.current
    val palette = resolveCardPalette(styleOverride)
    val radius = cornerRadius ?: prefs.cornerStyle.largeDp.dp
    val shape: Shape = RoundedCornerShape(radius)
    val is3D = prefs.enable3DCards
    val haptics = LocalHapticFeedback.current

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animEnabled = prefs.animationLevel != AnimationLevel.OFF && onClick != null

    val pressScale by animateFloatAsState(
        targetValue = if (animEnabled && isPressed) 0.982f else 1f,
        animationSpec = spring(stiffness = 550f),
        label = "bevel_scale"
    )
    val lipHeight by animateDpAsState(
        targetValue = when {
            !is3D -> 1.dp
            animEnabled && isPressed -> 2.dp
            else -> 6.dp
        },
        animationSpec = tween((120 * prefs.speedPreset.durationScale).toInt().coerceAtLeast(30)),
        label = "bevel_lip"
    )

    val shimmerProgress = if (enableShimmer && prefs.animationLevel == AnimationLevel.FULL && !prefs.batterySaver) {
        val transition = rememberInfiniteTransition(label = "card_shimmer")
        transition.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_x"
        ).value
    } else {
        -1f
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                if (prefs.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(palette.lipColor)
            .then(clickableModifier)
            .padding(bottom = lipHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.topColor, palette.bottomColor)
                    )
                )
                .border(
                    BorderStroke(
                        width = if (is3D) 1.25.dp else 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                palette.topBevelHighlight,
                                palette.lipColor.copy(alpha = 0.65f)
                            )
                        )
                    ),
                    shape = shape
                )
                .drawWithContent {
                    drawContent()
                    if (shimmerProgress in 0f..1.4f) {
                        val x = size.width * shimmerProgress
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.13f),
                                    Color.Transparent
                                ),
                                start = Offset(x - size.width * 0.28f, 0f),
                                end = Offset(x + size.width * 0.28f, size.height)
                            )
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding)
            ) {
                content(palette)
            }
        }
    }
}

@Composable
fun Beveled3DPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = Color(0xFF1D4ED8),
    bottomColor: Color = Color(0xFF1E3A8A),
    lipColor: Color = Color(0xFF0B1437),
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val prefs = LocalAppPreferences.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val is3D = prefs.enable3DCards
    val shape = RoundedCornerShape(cornerRadius)

    val lipDp by animateDpAsState(
        targetValue = if (!is3D) 1.dp else if (isPressed) 1.dp else 4.dp,
        animationSpec = tween(80),
        label = "pill_lip"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(lipColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (prefs.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                }
            )
            .padding(bottom = lipDp)
    ) {
        Surface(
            color = Color.Transparent,
            shape = shape,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier
                .background(
                    Brush.verticalGradient(colors = listOf(topColor, bottomColor)),
                    shape = shape
                )
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}
