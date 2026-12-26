package com.starter.template.di

import com.starter.template.MainViewModel
import com.starter.template.feature.booking.BookingFlowViewModel
import com.starter.template.feature.bookings.BookingPassViewModel
import com.starter.template.feature.bookings.BookingsViewModel
import com.starter.template.feature.settings.SettingsViewModel
import com.starter.template.feature.staff.StaffCheckInViewModel
import com.starter.template.feature.staff.StaffViewModel
import com.starter.template.feature.update.UpdateViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::BookingFlowViewModel)
    viewModelOf(::BookingsViewModel)
    viewModelOf(::BookingPassViewModel)
    viewModelOf(::StaffViewModel)
    viewModelOf(::StaffCheckInViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::UpdateViewModel)
}
