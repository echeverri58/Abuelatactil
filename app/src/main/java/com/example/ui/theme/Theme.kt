package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ExplotaGlobitosColorScheme =
  lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryWhite,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = DeepNavy,
    secondary = SuccessGreen,
    onSecondary = OnPrimaryWhite,
    secondaryContainer = SoftMintContainer,
    onSecondaryContainer = DeepNavy,
    tertiary = WarmAmber,
    onTertiary = OnPrimaryWhite,
    tertiaryContainer = SoftAmberContainer,
    onTertiaryContainer = DeepNavy,
    background = SkyTop,
    onBackground = DeepNavy,
    surface = CardSurface,
    onSurface = DeepNavy,
    surfaceVariant = SoftBlueContainer,
    onSurfaceVariant = SlateText,
    outline = SoftOutline,
    error = CoralRed,
    onError = OnPrimaryWhite,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun ExplotaGlobitosTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = ExplotaGlobitosColorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
