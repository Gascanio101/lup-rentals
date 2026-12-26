package com.starter.template.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.starter.template.domain.model.AppLanguage
import com.starter.template.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.Locale

interface UserPreferencesRepository {
    val themeMode: Flow<ThemeMode>
    val language: Flow<AppLanguage>
    suspend fun lastUpdateCheckEpochMs(): Long?
    suspend fun setLastUpdateCheckEpochMs(epochMs: Long)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
}

val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        prefs[THEME_MODE]?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
            ?: ThemeMode.SYSTEM
    }

    override val language: Flow<AppLanguage> = dataStore.data.map { prefs ->
        AppLanguage.fromTag(prefs[LANGUAGE])
            ?: AppLanguage.fromDeviceTag(Locale.getDefault().language)
    }

    override suspend fun lastUpdateCheckEpochMs(): Long? =
        dataStore.data.map { prefs -> prefs[UPDATE_CHECK_AT] }.firstOrNull()?.takeIf { it > 0L }

    override suspend fun setLastUpdateCheckEpochMs(epochMs: Long) {
        dataStore.edit { it[UPDATE_CHECK_AT] = epochMs }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[LANGUAGE] = language.tag }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val UPDATE_CHECK_AT = longPreferencesKey("update_check_at")
    }
}
