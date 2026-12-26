package com.starter.template.styles.tokens

import androidx.compose.ui.graphics.Color

/**
 * Raw brand colors. Screens never use these directly: they read semantic roles from
 * `AppTheme.color` (or `MaterialTheme.colorScheme`), which map onto these per light/dark theme.
 *
 * To rebrand an app, change the values here (the generator script can set [Brand.primary]).
 */
object Brand {
    // Formentera sea: turquoise water, warm sand, late-afternoon coral.
    val primary = Color(0xFF1A8A8C)
    val primaryLight = Color(0xFF8ED4D2)
    val primaryDark = Color(0xFF0C5558)

    val secondary = Color(0xFFC4A574)
    val secondaryLight = Color(0xFFE8D3B0)

    val emphasis = Color(0xFFE07A5F)
    val emphasisLight = Color(0xFFFFB4A2)
}

object Neutral {
    val white = Color(0xFFFFFFFF)
    val gray50 = Color(0xFFF7F1E8)
    val gray100 = Color(0xFFEDE4D6)
    val gray300 = Color(0xFFC9BBA8)
    val gray500 = Color(0xFF7A6F62)
    val gray700 = Color(0xFF4A433A)
    val gray800 = Color(0xFF2A2622)
    val gray900 = Color(0xFF1A1714)
    val black = Color(0xFF000000)
}

object Status {
    val danger = Color(0xFFCA2727)
    val dangerLight = Color(0xFFFFB4AB)
    val success = Color(0xFF2E7D32)
    val successLight = Color(0xFF8FD694)
}
