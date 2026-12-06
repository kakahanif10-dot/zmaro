package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ElectricCoral,
    onPrimary = PureWhite,
    primaryContainer = CoralSoft,
    onPrimaryContainer = CoralDeep,
    secondary = SunnyAmber,
    onSecondary = DeepCharcoal,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = AmberDeep,
    tertiary = MintFresh,
    onTertiary = PureWhite,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = MintDeep,
    background = WarmOffWhite,
    onBackground = DeepCharcoal,
    surface = PureWhite,
    onSurface = DeepCharcoal,
    surfaceVariant = SoftCream,
    onSurfaceVariant = SlateInk,
    outline = HairlineBorder,
    outlineVariant = MutedInk,
    error = Color(0xFFE53935),
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCoral,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF541C20),
    onPrimaryContainer = Color(0xFFFFD9DA),
    secondary = SunnyAmber,
    onSecondary = DeepCharcoal,
    secondaryContainer = Color(0xFF473300),
    onSecondaryContainer = Color(0xFFFFE5A3),
    tertiary = MintFresh,
    onTertiary = DeepCharcoal,
    tertiaryContainer = Color(0xFF00402D),
    onTertiaryContainer = Color(0xFFB5F5E0),
    background = NightSurface,
    onBackground = NightTextPrimary,
    surface = NightCard,
    onSurface = NightTextPrimary,
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = NightTextSecondary,
    outline = Color(0xFF343452),
    outlineVariant = NightTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = DeepCharcoal
)

val ZmaroShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ZmaroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZmaroTypography,
        shapes = ZmaroShapes,
        content = content
    )
}
