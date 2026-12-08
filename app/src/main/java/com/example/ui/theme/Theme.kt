package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CreativeEmpireColorScheme = darkColorScheme(
    primary = GoldMetallic,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldSubtle,
    onPrimaryContainer = GoldHighlight,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedCharcoal,
    onSecondaryContainer = WarmIvory,
    tertiary = GoldHighlight,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = ElevatedCharcoal,
    onSurfaceVariant = MutedSlate,
    outline = BorderHairline,
    outlineVariant = GoldDeep,
    error = CrimsonError,
    onError = PureWhite
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CreativeEmpireTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CreativeEmpireColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content
    )
}
