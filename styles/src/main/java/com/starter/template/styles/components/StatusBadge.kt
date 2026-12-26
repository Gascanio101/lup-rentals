package com.starter.template.styles.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.starter.template.styles.previews.ComponentPreview
import com.starter.template.styles.previews.ThemePreviews
import com.starter.template.styles.theme.AppTheme

enum class BadgeTone { Positive, Warning, Neutral, Danger }

/** Quiet status row: a small dot plus label, never a filled pill. */
@Composable
fun StatusBadge(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
) {
    val dot = when (tone) {
        BadgeTone.Positive -> AppTheme.color.success
        BadgeTone.Warning -> AppTheme.color.onSurfaceVariant
        BadgeTone.Neutral -> AppTheme.color.onSurfaceVariant
        BadgeTone.Danger -> AppTheme.color.danger
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        BoxDot(dot)
        Text(
            text = text,
            style = AppTheme.typography.caption,
            color = AppTheme.color.onSurfaceVariant,
        )
    }
}

@Composable
private fun BoxDot(color: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(8.dp)
            .background(color, CircleShape),
    )
}

@ThemePreviews
@Composable
private fun StatusBadgePreview() = ComponentPreview {
    StatusBadge(text = "Available", tone = BadgeTone.Positive)
}
