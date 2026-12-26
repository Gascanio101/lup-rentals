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
    primary = Brand.cobalt,
    onPrimary = Neutral.white,
    primaryContainer = Brand.cobaltSoft,
    onPrimaryContainer = Brand.cobalt,
    secondary = Neutral.inkSecondary,
    onSecondary = Neutral.white,
    emphasis = Neutral.ink,
    onEmphasis = Neutral.white,
    background = Neutral.canvas,
    onBackground = Neutral.ink,
    surface = Neutral.card,
    onSurface = Neutral.ink,
    surfaceVariant = Neutral.subtle,
    onSurfaceVariant = Neutral.inkSecondary,
    outline = Neutral.hairline,
    danger = Status.danger,
    onDanger = Neutral.white,
    success = Status.success,
    isDark = false,
)

internal val DarkColors = ColorModel(
    primary = Brand.cobaltDark,
    onPrimary = Brand.onCobaltDark,
    primaryContainer = Brand.cobaltSoftDark,
    onPrimaryContainer = Brand.cobaltDark,
    secondary = Neutral.inkSecondaryDark,
    onSecondary = Neutral.canvasDark,
    emphasis = Neutral.inkDark,
    onEmphasis = Neutral.canvasDark,
    background = Neutral.canvasDark,
    onBackground = Neutral.inkDark,
    surface = Neutral.cardDark,
    onSurface = Neutral.inkDark,
    surfaceVariant = Neutral.subtleDark,
    onSurfaceVariant = Neutral.inkSecondaryDark,
    outline = Neutral.hairlineDark,
    danger = Status.dangerLight,
    onDanger = Neutral.canvasDark,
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
    price = TypographyTokens.price,
    priceSmall = TypographyTokens.priceSmall,
)

internal val AppSpacing = SpacingModel(
    screenPadding = Spacing.xl,
    sectionSpacing = Spacing.xl,
    itemSpacing = Spacing.l,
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
    button = Radius.medium,
    textField = Radius.medium,
    pill = Radius.medium,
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
        secondaryContainer = surfaceVariant,
        onSecondaryContainer = onSurface,
        tertiary = emphasis,
        onTertiary = onEmphasis,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainer = surface,
        surfaceContainerLow = background,
        surfaceContainerHigh = surfaceVariant,
        outline = outline,
        outlineVariant = outline,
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
