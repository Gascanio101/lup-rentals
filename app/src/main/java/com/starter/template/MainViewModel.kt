package com.starter.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.data.preferences.UserPreferencesRepository
import com.starter.template.domain.model.AppLanguage
import com.starter.template.domain.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(preferences: UserPreferencesRepository) : ViewModel() {

    /** `null` until preferences have loaded from disk. */
    val themeMode: StateFlow<ThemeMode?> = preferences.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val language: StateFlow<AppLanguage?> = preferences.language
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
