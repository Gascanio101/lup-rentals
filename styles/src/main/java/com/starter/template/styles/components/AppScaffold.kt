package com.starter.template.styles.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ThemePreviews
import com.starter.template.styles.theme.AppTheme

/**
 * Per-screen layout: top bar (with optional back arrow and actions) + content.
 *
 * It only consumes the *top* and side insets. The app-level scaffold (bottom navigation) owns the
 * bottom inset, so screens shown with or without the bottom bar never get double padding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = AppTheme.color.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            TopAppBar(
                title = { Text(title, style = AppTheme.typography.title) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = { actions() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.color.background,
                    titleContentColor = AppTheme.color.onBackground,
                    scrolledContainerColor = AppTheme.color.background,
                ),
            )
        },
        content = content,
    )
}

@ThemePreviews
@Composable
private fun AppScaffoldPreview() = ScreenPreview {
    AppScaffold(title = "Title", onBack = {}) { }
}
