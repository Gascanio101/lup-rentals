package com.starter.template.styles.tokens

import androidx.compose.ui.graphics.Color

/**
 * Swiss Minimal palette. Screens never use these directly: they read semantic roles from
 * `AppTheme.color` (or `MaterialTheme.colorScheme`).
 */
object Brand {
    val cobalt = Color(0xFF1D4ED8)
    val cobaltSoft = Color(0xFFEFF6FF)
    val cobaltDark = Color(0xFF60A5FA)
    val cobaltSoftDark = Color(0xFF172554)
    val onCobaltDark = Color(0xFF081226)
}

object Neutral {
    val canvas = Color(0xFFFFFFFF)
    val subtle = Color(0xFFF5F5F7)
    val card = Color(0xFFFFFFFF)
    val ink = Color(0xFF111111)
    val inkSecondary = Color(0xFF6E6E73)
    val hairline = Color(0xFFE5E5EA)

    val canvasDark = Color(0xFF0A0A0C)
    val subtleDark = Color(0xFF1C1C21)
    val cardDark = Color(0xFF121215)
    val inkDark = Color(0xFFF5F5F7)
    val inkSecondaryDark = Color(0xFF8E8E93)
    val hairlineDark = Color(0xFF26262C)

    val white = Color(0xFFFFFFFF)
    val black = Color(0xFF000000)
}

object Status {
    val danger = Color(0xFFDC2626)
    val dangerLight = Color(0xFFFCA5A5)
    val success = Color(0xFF16A34A)
    val successLight = Color(0xFF4ADE80)
}
