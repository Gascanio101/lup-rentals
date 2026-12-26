package com.starter.template.styles.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.starter.template.styles.theme.AppTheme
import com.starter.template.styles.tokens.BorderWidth
import com.starter.template.styles.tokens.Elevation

/** Flat card with a 1dp hairline and no drop shadow. */
@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface)
    val elevation = CardDefaults.cardElevation(defaultElevation = Elevation.none)
    val border = BorderStroke(BorderWidth.thin, AppTheme.color.outline)
    val body: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.innerPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            content = content,
        )
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = AppTheme.shape.card,
            colors = colors,
            elevation = elevation,
            border = border,
            content = body,
        )
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = AppTheme.shape.card,
            colors = colors,
            elevation = elevation,
            border = border,
            content = body,
        )
    }
}
