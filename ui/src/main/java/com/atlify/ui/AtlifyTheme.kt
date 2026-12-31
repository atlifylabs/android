package com.atlify.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.atlify.core.AtlifyColors

private val AtlifyDarkScheme = darkColorScheme(
    primary = AtlifyColors.DarkForeground,
    onPrimary = AtlifyColors.DarkCanvas,
    background = AtlifyColors.DarkCanvas,
    onBackground = AtlifyColors.DarkForeground,
    surface = AtlifyColors.DarkSurface,
    onSurface = AtlifyColors.DarkForeground,
    outline = AtlifyColors.DarkBorder,
    error = AtlifyColors.AccentRed,
)

private val AtlifyLightScheme = lightColorScheme(
    primary = AtlifyColors.LightForeground,
    onPrimary = AtlifyColors.LightCanvas,
    background = AtlifyColors.LightCanvas,
    onBackground = AtlifyColors.LightForeground,
    surface = AtlifyColors.LightSurface,
    onSurface = AtlifyColors.LightForeground,
    outline = AtlifyColors.LightBorder,
    error = AtlifyColors.AccentRed,
)

/**
 * Quiet monochrome Material 3 theme for standard OLED/LCD Android phones & tablets,
 * visually aligned with `atlify-gpui` desktop applications.
 */
@Composable
fun AtlifyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AtlifyDarkScheme else AtlifyLightScheme,
        content = content,
    )
}
