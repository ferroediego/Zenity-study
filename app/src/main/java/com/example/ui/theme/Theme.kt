package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FocusDarkColorScheme = darkColorScheme(
    primary = VibrantIndigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = IndigoLight,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = EmeraldLight,
    tertiary = AmberAccent,
    onTertiary = Color(0xFF0F172A),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberLight,
    background = DeepNavyBackground,
    onBackground = TextPrimaryDark,
    surface = SlateCardSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateElevatedSurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateBorderDark,
    error = RoseError,
    onError = Color.White
)

private val FocusLightColorScheme = lightColorScheme(
    primary = VibrantIndigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = Color(0xFF312E81),
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = AmberAccent,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF92400E),
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightCardSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightElevatedSurface,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    error = RoseError,
    onError = Color.White
)

val FocusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FocusProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FocusDarkColorScheme else FocusLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FocusShapes,
        content = content
    )
}
