package com.starter.template.styles.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.starter.template.styles.theme.model.ColorModel
import com.starter.template.styles.theme.model.IconSizeModel
import com.starter.template.styles.theme.model.ShapeModel
import com.starter.template.styles.theme.model.SpacingModel
import com.starter.template.styles.theme.model.TypographyModel

/**
 * The app's single theme entry point. Provides the custom design system ([AppTheme.color],
 * [AppTheme.typography], [AppTheme.spacing]...) *and* a matching [MaterialTheme], so both custom
 * and stock Material components follow the same light/dark palette.
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides AppTypographyModel,
        LocalAppSpacing provides AppSpacing,
        LocalAppIconSizes provides AppIconSizes,
        LocalAppShapes provides AppShapes,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterial(),
            typography = AppTypographyModel.toMaterial(),
            shapes = AppShapes.toMaterial(),
            content = content,
        )
    }
}

/** Read the current theme values: `AppTheme.color.primary`, `AppTheme.spacing.screenPadding`... */
object AppTheme {
    val color: ColorModel
        @Composable @ReadOnlyComposable get() = LocalAppColors.current

    val typography: TypographyModel
        @Composable @ReadOnlyComposable get() = LocalAppTypography.current

    val spacing: SpacingModel
        @Composable @ReadOnlyComposable get() = LocalAppSpacing.current

    val iconSize: IconSizeModel
        @Composable @ReadOnlyComposable get() = LocalAppIconSizes.current

    val shape: ShapeModel
        @Composable @ReadOnlyComposable get() = LocalAppShapes.current
}
