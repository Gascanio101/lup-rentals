package com.starter.template.styles.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.starter.template.styles.previews.ComponentPreview
import com.starter.template.styles.previews.ThemePreviews
import com.starter.template.styles.theme.AppTheme

/** Full-area spinner for screens that are waiting on data. */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AppTheme.color.primary)
    }
}

/** Full-area error message with an optional retry action. */
@Composable
fun ErrorView(
    message: String,
    modifier: Modifier = Modifier,
    retryLabel: String = "Retry",
    onRetry: (() -> Unit)? = null,
) {
    MessageView(
        modifier = modifier,
        title = message,
        isError = true,
        actionLabel = retryLabel.takeIf { onRetry != null },
        onAction = onRetry,
    )
}

/** Full-area "nothing here yet" message. */
@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
    MessageView(modifier = modifier, title = message, isError = false)
}

@Composable
private fun MessageView(
    title: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (isError) Icons.Filled.Warning else Icons.Filled.Info,
            contentDescription = null,
            tint = if (isError) AppTheme.color.danger else AppTheme.color.onSurfaceVariant,
            modifier = Modifier.size(AppTheme.iconSize.large),
        )
        Text(
            text = title,
            style = AppTheme.typography.body,
            color = AppTheme.color.onBackground,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction, shape = AppTheme.shape.button) { Text(actionLabel) }
        }
    }
}

@ThemePreviews
@Composable
private fun ErrorViewPreview() = ComponentPreview {
    ErrorView(message = "Something went wrong", onRetry = {})
}

@ThemePreviews
@Composable
private fun EmptyViewPreview() = ComponentPreview {
    EmptyView(message = "Nothing here yet")
}
