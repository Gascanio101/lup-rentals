package com.starter.template.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.starter.template.R
import com.starter.template.domain.update.releaseNotesPreview
import com.starter.template.feature.update.UpdateUiState
import com.starter.template.styles.theme.AppTheme

@Composable
fun UpdateBanner(
    state: UpdateUiState,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val release = state.availableUpdate ?: return
    if (state.bannerDismissed && !state.downloading) return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AppTheme.color.primaryContainer,
    ) {
        Column(
            Modifier.padding(horizontal = AppTheme.spacing.screenPadding, vertical = AppTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.update_available, release.versionName),
                        style = AppTheme.typography.title,
                        color = AppTheme.color.onPrimaryContainer,
                    )
                    releaseNotesPreview(release.notes)?.let { preview ->
                        Text(
                            preview,
                            style = AppTheme.typography.caption,
                            color = AppTheme.color.onPrimaryContainer,
                            maxLines = 2,
                        )
                    }
                }
                if (!state.downloading) {
                    Button(onClick = onUpdate, shape = AppTheme.shape.button) {
                        Text(stringResource(R.string.update_action))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_dismiss), color = AppTheme.color.onPrimaryContainer)
                    }
                }
            }
            if (state.downloading) {
                val progress = state.progress
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = AppTheme.color.primary,
                    )
                    Text(
                        stringResource(R.string.update_downloading_percent, progress),
                        style = AppTheme.typography.caption,
                        color = AppTheme.color.onPrimaryContainer,
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = AppTheme.color.primary)
                    Text(
                        stringResource(R.string.update_downloading),
                        style = AppTheme.typography.caption,
                        color = AppTheme.color.onPrimaryContainer,
                    )
                }
            }
        }
    }
}
