package com.starter.template.styles.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.starter.template.styles.theme.model.ColorModel
import com.starter.template.styles.theme.model.IconSizeModel
import com.starter.template.styles.theme.model.ShapeModel
import com.starter.template.styles.theme.model.SpacingModel
import com.starter.template.styles.theme.model.TypographyModel
import com.starter.template.styles.tokens.Brand
import com.starter.template.styles.tokens.IconSizes
import com.starter.template.styles.tokens.Neutral
import com.starter.template.styles.tokens.Radius
import com.starter.template.styles.tokens.Spacing
import com.starter.template.styles.tokens.Status
import com.starter.template.styles.tokens.TypographyTokens

internal val LightColors = ColorModel(
    primary = Brand.primaryDark,
    onPrimary = Neutral.white,
    primaryContainer = Brand.primaryLight,
    onPrimaryContainer = Neutral.gray900,
    secondary = Brand.secondary,
    onSecondary = Neutral.white,
    emphasis = Brand.emphasis,
    onEmphasis = Neutral.white,
    background = Neutral.gray50,
    onBackground = Neutral.gray900,
    surface = Neutral.white,
    onSurface = Neutral.gray900,
    surfaceVariant = Neutral.gray100,
    onSurfaceVariant = Neutral.gray700,
    outline = Neutral.gray300,
    danger = Status.danger,
    onDanger = Neutral.white,
    success = Status.success,
    isDark = false,
)

internal val DarkColors = ColorModel(
    primary = Brand.primaryLight,
    onPrimary = Neutral.gray900,
    primaryContainer = Brand.primaryDark,
    onPrimaryContainer = Neutral.white,
    secondary = Brand.secondaryLight,
    onSecondary = Neutral.gray900,
    emphasis = Brand.emphasisLight,
    onEmphasis = Neutral.gray900,
    background = Neutral.gray900,
    onBackground = Neutral.gray100,
    surface = Neutral.gray800,
    onSurface = Neutral.gray100,
    surfaceVariant = Neutral.gray700,
    onSurfaceVariant = Neutral.gray300,
    outline = Neutral.gray500,
    danger = Status.dangerLight,
    onDanger = Neutral.gray900,
    success = Status.successLight,
    isDark = true,
)

internal val AppTypographyModel = TypographyModel(
    display = TypographyTokens.display,
    headline = TypographyTokens.headline,
    title = TypographyTokens.title,
    body = TypographyTokens.body,
    label = TypographyTokens.label,
    caption = TypographyTokens.caption,
)

internal val AppSpacing = SpacingModel(
    screenPadding = Spacing.l,
    sectionSpacing = Spacing.xl,
    itemSpacing = Spacing.m,
    innerPadding = Spacing.l,
    small = Spacing.s,
)

internal val AppIconSizes = IconSizeModel(
    small = IconSizes.small,
    medium = IconSizes.medium,
    large = IconSizes.large,
    xl = IconSizes.xl,
)

internal val AppShapes = ShapeModel(
    card = Radius.large,
    button = Radius.full,
    textField = Radius.medium,
    pill = Radius.full,
)

/** Maps our semantic colors onto Material 3 so stock components (Button, TopAppBar...) match. */
internal fun ColorModel.toMaterial(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        // Selected-state indicators (NavigationBar, chips...) use the brand container color.
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = emphasis,
        onTertiary = onEmphasis,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainer = surfaceVariant,
        outline = outline,
        error = danger,
        onError = onDanger,
    )
}

internal fun TypographyModel.toMaterial(): Typography = Typography(
    displaySmall = display,
    headlineMedium = headline,
    titleLarge = title,
    titleMedium = title.copy(fontSize = body.fontSize),
    bodyLarge = body,
    bodyMedium = body.copy(fontSize = label.fontSize, lineHeight = label.lineHeight),
    labelLarge = label,
    labelMedium = caption,
    bodySmall = caption,
)

internal fun ShapeModel.toMaterial(): Shapes = Shapes(
    small = Radius.small,
    medium = Radius.medium,
    large = Radius.large,
    extraLarge = Radius.xl,
)
