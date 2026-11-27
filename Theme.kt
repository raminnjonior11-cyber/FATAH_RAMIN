package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val FathDarkColorScheme = darkColorScheme(
    primary = TelemetryCyan,
    onPrimary = DeepSpaceVoid,
    primaryContainer = TelemetryCyanDim,
    onPrimaryContainer = TextIcePrimary,
    secondary = SolarGold,
    onSecondary = DeepSpaceVoid,
    secondaryContainer = SolarGoldDark,
    onSecondaryContainer = TextIcePrimary,
    tertiary = NominalEmerald,
    onTertiary = DeepSpaceVoid,
    background = SpaceNavyDark,
    onBackground = TextIcePrimary,
    surface = SpaceNavySurface,
    onSurface = TextIcePrimary,
    surfaceVariant = TitaniumPanel,
    onSurfaceVariant = TextSlateSecondary,
    outline = PanelBorder,
    outlineVariant = TitaniumPanelElevated,
    error = AlertCoral,
    onError = DeepSpaceVoid
)

private val FathShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FathTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = FathDarkColorScheme,
            typography = FathTypography,
            shapes = FathShapes,
            content = content
        )
    }
}
