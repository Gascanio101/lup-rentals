package com.starter.template.di

import com.starter.template.data.bookings.BookingRepository
import com.starter.template.data.bookings.InMemoryBookingRepository
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.data.fleet.InMemoryFleetRepository
import com.starter.template.data.preferences.DataStoreUserPreferencesRepository
import com.starter.template.data.preferences.UserPreferencesRepository
import com.starter.template.data.preferences.userPreferencesDataStore
import com.starter.template.data.update.GitHubReleaseApi
import com.starter.template.data.update.GitHubReleaseConfig
import com.starter.template.data.update.GitHubUpdateRepository
import com.starter.template.data.update.UpdateRepository
import com.starter.template.domain.time.DateProvider
import com.starter.template.domain.time.SystemDateProvider
import com.starter.template.BuildConfig
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {
    single { androidContext().userPreferencesDataStore }
    singleOf(::DataStoreUserPreferencesRepository) { bind<UserPreferencesRepository>() }
    singleOf(::SystemDateProvider) { bind<DateProvider>() }
    singleOf(::InMemoryFleetRepository) { bind<FleetRepository>() }
    singleOf(::InMemoryBookingRepository) { bind<BookingRepository>() }
    single {
        GitHubReleaseApi(
            client = get(),
            versionName = BuildConfig.VERSION_NAME,
            latestUrl = GitHubReleaseConfig.latestUrl,
        )
    }
    singleOf(::GitHubUpdateRepository) { bind<UpdateRepository>() }
}
