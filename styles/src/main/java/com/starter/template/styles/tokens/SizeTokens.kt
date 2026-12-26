package com.starter.template.styles.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 4dp grid with generous Swiss spacing. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object IconSizes {
    val small = 16.dp
    val medium = 24.dp
    val large = 48.dp
    val xl = 72.dp
}

object Radius {
    val small = RoundedCornerShape(10.dp)
    val medium = RoundedCornerShape(10.dp)
    val large = RoundedCornerShape(14.dp)
    val xl = RoundedCornerShape(14.dp)
    val full = RoundedCornerShape(percent = 50)
}

object BorderWidth {
    val thin = 1.dp
    val standard = 1.dp
}

object Elevation {
    val none = 0.dp
}
