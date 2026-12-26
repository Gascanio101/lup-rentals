package com.starter.template.styles.theme.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic colors: name what a color is *for*, not what it looks like.
 * Material components get the same roles through `MaterialTheme.colorScheme`; this model adds
 * the app-specific ones Material doesn't have (e.g. [emphasis], [success]).
 */
@Immutable
data class ColorModel(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val emphasis: Color,
    val onEmphasis: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val danger: Color,
    val onDanger: Color,
    val success: Color,
    val isDark: Boolean,
)
