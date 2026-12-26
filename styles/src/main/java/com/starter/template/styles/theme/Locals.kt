package com.starter.template.styles.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.starter.template.styles.theme.model.ColorModel
import com.starter.template.styles.theme.model.IconSizeModel
import com.starter.template.styles.theme.model.ShapeModel
import com.starter.template.styles.theme.model.SpacingModel
import com.starter.template.styles.theme.model.TypographyModel

// No defaults on purpose: reading these outside AppTheme is a bug, so fail loudly.
private fun missing(name: String): Nothing =
    error("$name not provided. Wrap your content (or @Preview) in AppTheme { } or a preview theme.")

internal val LocalAppColors = staticCompositionLocalOf<ColorModel> { missing("AppTheme.color") }
internal val LocalAppTypography = staticCompositionLocalOf<TypographyModel> { missing("AppTheme.typography") }
internal val LocalAppSpacing = staticCompositionLocalOf<SpacingModel> { missing("AppTheme.spacing") }
internal val LocalAppIconSizes = staticCompositionLocalOf<IconSizeModel> { missing("AppTheme.iconSize") }
internal val LocalAppShapes = staticCompositionLocalOf<ShapeModel> { missing("AppTheme.shape") }
