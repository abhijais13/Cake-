package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightBakeryColors = lightColorScheme(
    primary = RoseBerryPrimary,
    onPrimary = OnRoseBerry,
    primaryContainer = SoftRoseContainer,
    onPrimaryContainer = OnSoftRoseContainer,
    secondary = CocoaBrownSecondary,
    onSecondary = OnCocoaBrown,
    secondaryContainer = WarmCocoaContainer,
    onSecondaryContainer = OnWarmCocoaContainer,
    tertiary = CaramelGoldTertiary,
    onTertiary = OnCaramelGold,
    tertiaryContainer = WarmHoneyContainer,
    onTertiaryContainer = OnWarmHoneyContainer,
    background = CreamBackground,
    onBackground = DeepEspressoText,
    surface = WarmIvorySurface,
    onSurface = DeepEspressoText,
    surfaceVariant = CocoaTintSurface,
    onSurfaceVariant = WarmMutedText,
    surfaceContainerLowest = WarmIvorySurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = CocoaTintSurface,
    surfaceContainerHigh = SoftBlushContainer,
    surfaceContainerHighest = WarmCaramelContainer,
    outline = StrongOutline,
    outlineVariant = SubtleOutline,
    error = BakeryError,
    errorContainer = BakeryErrorContainer
)

private val DarkBakeryColors = darkColorScheme(
    primary = RosePinkLight,
    onPrimary = ColorTokens.OnRoseDark,
    primaryContainer = RoseBerryDark,
    onPrimaryContainer = SoftRoseContainer,
    secondary = WarmCocoaContainer,
    onSecondary = OnWarmCocoaContainer,
    secondaryContainer = CocoaBrownSecondary,
    onSecondaryContainer = WarmCocoaContainer,
    tertiary = WarmHoneyContainer,
    onTertiary = OnWarmHoneyContainer,
    tertiaryContainer = CaramelGoldTertiary,
    onTertiaryContainer = WarmHoneyContainer,
    background = DarkEspressoBackground,
    onBackground = CreamInk,
    surface = DarkCocoaSurface,
    onSurface = CreamInk,
    surfaceVariant = DarkCocoaContainer,
    onSurfaceVariant = WarmSandMuted,
    surfaceContainerLowest = DarkEspressoBackground,
    surfaceContainerLow = DarkCocoaSurface,
    surfaceContainer = DarkCocoaContainer,
    outline = WarmSandMuted,
    outlineVariant = CocoaBrownSecondary,
    error = BakeryErrorContainer,
    errorContainer = BakeryError
)

private object ColorTokens {
    val OnRoseDark = androidx.compose.ui.graphics.Color(0xFF5E0F28)
}

val PoonamCakeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PoonamCakeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkBakeryColors else LightBakeryColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PoonamCakeTypography,
        shapes = PoonamCakeShapes,
        content = content
    )
}
