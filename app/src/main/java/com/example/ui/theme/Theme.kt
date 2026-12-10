package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = TrustBlue,
    onPrimary = PureWhite,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = DeepNavy,
    secondary = EmeraldSuccess,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldSuccessLight,
    onSecondaryContainer = EmeraldSuccessText,
    tertiary = TrustBlueDark,
    onTertiary = PureWhite,
    tertiaryContainer = IceBlueSurface,
    onTertiaryContainer = DeepNavy,
    background = SlateBackground,
    onBackground = SlateTextPrimary,
    surface = PureWhite,
    onSurface = SlateTextPrimary,
    surfaceVariant = IceBlueSurface,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SlateBackground,
    surfaceContainer = IceBlueSurface,
    surfaceContainerHigh = SkyBlueLight,
    outline = SoftBlueBorder,
    outlineVariant = SlateDivider,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonErrorLight,
    onErrorContainer = CrimsonErrorText
)

private val DarkColorScheme = darkColorScheme(
    primary = LightBlueAccent,
    onPrimary = DeepNavy,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = SkyBlueLight,
    secondary = EmeraldSuccess,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldSuccessText,
    onSecondaryContainer = EmeraldSuccessLight,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SoftBlueBorder,
    outline = DarkSurfaceVariant,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonErrorText,
    onErrorContainer = CrimsonErrorLight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TradeLedgerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
