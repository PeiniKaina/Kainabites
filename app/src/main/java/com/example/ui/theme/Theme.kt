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

private val DarkColorScheme = darkColorScheme(
    primary = GarifunaGoldPrimaryDark,
    onPrimary = OnGarifunaGoldPrimaryDark,
    primaryContainer = GarifunaGoldContainerDark,
    onPrimaryContainer = OnGarifunaGoldContainerDark,
    secondary = GarifunaWhiteSecondaryDark,
    onSecondary = OnGarifunaWhiteSecondaryDark,
    secondaryContainer = GarifunaCharcoalContainerDark,
    onSecondaryContainer = OnGarifunaCharcoalContainerDark,
    tertiary = GarifunaAmberTertiaryDark,
    onTertiary = OnGarifunaAmberDark,
    tertiaryContainer = GarifunaAmberContainerDark,
    onTertiaryContainer = OnGarifunaAmberContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = GarifunaObsidianPrimaryLight,
    onPrimary = OnGarifunaObsidianLight,
    primaryContainer = GarifunaGoldContainerLight,
    onPrimaryContainer = OnGarifunaGoldContainerLight,
    secondary = GarifunaGoldSecondaryLight,
    onSecondary = OnGarifunaGoldLight,
    secondaryContainer = GarifunaSunContainerLight,
    onSecondaryContainer = OnGarifunaSunContainerLight,
    tertiary = GarifunaAmberTertiaryLight,
    onTertiary = OnGarifunaAmberLight,
    tertiaryContainer = GarifunaAmberContainerLight,
    onTertiaryContainer = OnGarifunaAmberContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

val KainaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KainaBitesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KainaTypography,
        shapes = KainaShapes,
        content = content
    )
}
