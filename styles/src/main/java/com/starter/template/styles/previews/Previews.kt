package com.starter.template.styles.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.starter.template.styles.theme.AppTheme

/** Wrap a single component's preview: themed background, sized to the content. */
@Composable
fun ComponentPreview(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    AppTheme(darkTheme = darkTheme) {
        Box(Modifier.background(AppTheme.color.background)) { content() }
    }
}

/** Wrap a whole screen's preview: themed, full-size background. */
@Composable
fun ScreenPreview(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    AppTheme(darkTheme = darkTheme) {
        Box(Modifier.fillMaxSize().background(AppTheme.color.background)) { content() }
    }
}

/** Renders a preview in light and dark. Pair with [ComponentPreview] / [ScreenPreview]. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
annotation class ThemePreviews

/** Full-device preview in light and dark, for screens. */
@Preview(name = "Light", showSystemUi = true)
@Preview(name = "Dark", showSystemUi = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
annotation class ScreenPreviews
