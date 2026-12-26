package com.starter.template.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.starter.template.domain.model.AppLanguage
import java.util.Locale

/** Makes [stringResource] and date/number formats follow the in-app language setting. */
@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(language) { Locale.forLanguageTag(language.tag) }
    val localizedContext = remember(context, configuration, locale) {
        val config = Configuration(configuration)
        config.setLocale(locale)
        context.createConfigurationContext(config)
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        content = content,
    )
}
