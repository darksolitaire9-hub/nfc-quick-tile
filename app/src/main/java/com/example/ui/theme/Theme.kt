package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldPrimaryContainerDark,
    onPrimaryContainer = EmeraldOnPrimaryContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = TealOnSecondaryDark,
    secondaryContainer = TealSecondaryContainerDark,
    onSecondaryContainer = TealOnSecondaryContainerDark,
    tertiary = SageTertiaryDark,
    onTertiary = SageOnTertiaryDark,
    tertiaryContainer = SageTertiaryContainerDark,
    onTertiaryContainer = SageOnTertiaryContainerDark,
    error = WarmErrorDark,
    onError = WarmOnErrorDark,
    errorContainer = WarmErrorContainerDark,
    onErrorContainer = WarmOnErrorContainerDark,
    background = PineBackgroundDark,
    onBackground = PineOnBackgroundDark,
    surface = PineSurfaceDark,
    onSurface = PineOnSurfaceDark,
    surfaceVariant = PineSurfaceVariantDark,
    onSurfaceVariant = PineOnSurfaceVariantDark,
    surfaceContainerLow = PineSurfaceContainerLowDark,
    surfaceContainer = PineSurfaceContainerDark,
    surfaceContainerHigh = PineSurfaceContainerHighDark,
    outline = PineOutlineDark,
    outlineVariant = PineOutlineVariantDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldPrimaryContainerLight,
    onPrimaryContainer = EmeraldOnPrimaryContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = TealOnSecondaryLight,
    secondaryContainer = TealSecondaryContainerLight,
    onSecondaryContainer = TealOnSecondaryContainerLight,
    tertiary = SageTertiaryLight,
    onTertiary = SageOnTertiaryLight,
    tertiaryContainer = SageTertiaryContainerLight,
    onTertiaryContainer = SageOnTertiaryContainerLight,
    error = WarmErrorLight,
    onError = WarmOnErrorLight,
    errorContainer = WarmErrorContainerLight,
    onErrorContainer = WarmOnErrorContainerLight,
    background = AlabasterBackgroundLight,
    onBackground = AlabasterOnBackgroundLight,
    surface = AlabasterSurfaceLight,
    onSurface = AlabasterOnSurfaceLight,
    surfaceVariant = AlabasterSurfaceVariantLight,
    onSurfaceVariant = AlabasterOnSurfaceVariantLight,
    surfaceContainerLow = AlabasterSurfaceContainerLowLight,
    surfaceContainer = AlabasterSurfaceContainerLight,
    surfaceContainerHigh = AlabasterSurfaceContainerHighLight,
    outline = AlabasterOutlineLight,
    outlineVariant = AlabasterOutlineVariantLight,
  )

private val ExpressiveShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun NfcQuickTileTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = ExpressiveShapes,
    content = content,
  )
}
