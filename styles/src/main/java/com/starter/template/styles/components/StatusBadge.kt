package com.starter.template.styles.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.starter.template.styles.previews.ComponentPreview
import com.starter.template.styles.previews.ThemePreviews
import com.starter.template.styles.theme.AppTheme

enum class BadgeTone { Positive, Warning, Neutral, Danger }

/** Compact status pill used on fleet cards, bookings and staff lists. */
@Composable
fun StatusBadge(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
) {
    val (background, foreground) = when (tone) {
        BadgeTone.Positive -> AppTheme.color.success to AppTheme.color.onPrimary
        BadgeTone.Warning -> AppTheme.color.emphasis to AppTheme.color.onEmphasis
        BadgeTone.Neutral -> AppTheme.color.surfaceVariant to AppTheme.color.onSurfaceVariant
        BadgeTone.Danger -> AppTheme.color.danger to AppTheme.color.onDanger
    }
    Text(
        text = text,
        style = AppTheme.typography.caption,
        color = foreground,
        modifier = modifier
            .background(background, AppTheme.shape.pill)
            .padding(horizontal = AppTheme.spacing.small, vertical = AppTheme.spacing.small / 2),
    )
}

@ThemePreviews
@Composable
private fun StatusBadgePreview() = ComponentPreview {
    StatusBadge(text = "Available", tone = BadgeTone.Positive)
}
