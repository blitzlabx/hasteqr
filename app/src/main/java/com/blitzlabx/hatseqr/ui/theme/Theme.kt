package com.blitzlabx.hatseqr.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HasteDarkColorScheme = darkColorScheme(
    primary = EmeraldNeon,
    onPrimary = TextOnEmerald,
    primaryContainer = EmeraldDim,
    onPrimaryContainer = EmeraldNeon,
    secondary = EmeraldVibrant,
    onSecondary = TextOnEmerald,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianCardBorder,
    outlineVariant = ObsidianButtonBorder,
    error = DangerRed,
    onError = TextPrimary
)

val HasteShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HasteQrTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HasteDarkColorScheme,
        typography = HasteTypography,
        shapes = HasteShapes,
        content = content
    )
}
