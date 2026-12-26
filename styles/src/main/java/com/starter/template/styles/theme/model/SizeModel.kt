package com.starter.template.styles.theme.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/** Semantic spacing: use `screenPadding` for screen edges, `itemSpacing` between list items... */
@Immutable
data class SpacingModel(
    val screenPadding: Dp,
    val sectionSpacing: Dp,
    val itemSpacing: Dp,
    val innerPadding: Dp,
    val small: Dp,
)

@Immutable
data class IconSizeModel(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val xl: Dp,
)

@Immutable
data class ShapeModel(
    val card: Shape,
    val button: Shape,
    val textField: Shape,
    val pill: Shape,
)
