package com.starter.template.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.BuildConfig
import com.starter.template.R
import com.starter.template.domain.model.AppLanguage
import com.starter.template.domain.model.ThemeMode
import com.starter.template.feature.update.UpdateStatus
import com.starter.template.feature.update.UpdateUiState
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ScreenPreviews
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.labelRes
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    updateState: UpdateUiState = UpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    SettingsContent(
        themeMode = themeMode,
        language = language,
        updateState = updateState,
        onThemeModeChange = viewModel::setThemeMode,
        onLanguageChange = viewModel::setLanguage,
        onCheckForUpdates = onCheckForUpdates,
        onInstallUpdate = onInstallUpdate,
    )
}

@Composable
fun SettingsContent(
    themeMode: ThemeMode,
    language: AppLanguage,
    updateState: UpdateUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onCheckForUpdates: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    AppScaffold(title = stringResource(R.string.nav_settings)) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
        ) {
            Text(
                stringResource(R.string.settings_appearance),
                style = AppTheme.typography.label,
                color = AppTheme.color.primary,
            )
            Card(
                shape = AppTheme.shape.card,
                colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
            ) {
                Column(Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        OptionRow(
                            label = stringResource(mode.label),
                            selected = mode == themeMode,
                            onClick = { onThemeModeChange(mode) },
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.settings_language),
                style = AppTheme.typography.label,
                color = AppTheme.color.primary,
            )
            Card(
                shape = AppTheme.shape.card,
                colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
            ) {
                Column(Modifier.selectableGroup()) {
                    AppLanguage.entries.forEach { option ->
                        OptionRow(
                            label = stringResource(option.labelRes()),
                            selected = option == language,
                            onClick = { onLanguageChange(option) },
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.settings_updates),
                style = AppTheme.typography.label,
                color = AppTheme.color.primary,
            )
            Card(
                shape = AppTheme.shape.card,
                colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCheckForUpdates),
            ) {
                Column(
                    Modifier.padding(AppTheme.spacing.innerPadding),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
                ) {
                    Text(
                        stringResource(R.string.settings_check_updates),
                        style = AppTheme.typography.body,
                        color = AppTheme.color.onSurface,
                    )
                    Text(
                        updateStatusText(updateState),
                        style = AppTheme.typography.caption,
                        color = AppTheme.color.onSurfaceVariant,
                    )
                    if (updateState.availableUpdate != null) {
                        Text(
                            stringResource(R.string.update_action),
                            style = AppTheme.typography.label,
                            color = AppTheme.color.primary,
                            modifier = Modifier.clickable(onClick = onInstallUpdate),
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = AppTheme.typography.caption,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun updateStatusText(state: UpdateUiState): String = when (val status = state.status) {
    UpdateStatus.Idle -> stringResource(R.string.settings_update_idle)
    UpdateStatus.Checking -> stringResource(R.string.settings_update_checking)
    UpdateStatus.UpToDate -> stringResource(R.string.settings_update_up_to_date)
    is UpdateStatus.Available -> stringResource(R.string.update_available, status.versionName)
    UpdateStatus.Unreachable -> stringResource(R.string.settings_update_unreachable)
    UpdateStatus.Failed -> stringResource(R.string.settings_update_failed)
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = AppTheme.spacing.innerPadding, vertical = AppTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, style = AppTheme.typography.body, color = AppTheme.color.onSurface)
    }
}

private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

@ScreenPreviews
@Composable
private fun SettingsContentPreview() = ScreenPreview {
    SettingsContent(
        themeMode = ThemeMode.SYSTEM,
        language = AppLanguage.ENGLISH,
        updateState = UpdateUiState(),
        onThemeModeChange = {},
        onLanguageChange = {},
        onCheckForUpdates = {},
        onInstallUpdate = {},
    )
}
