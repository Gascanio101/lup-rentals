package com.starter.template.navigation

import kotlinx.serialization.Serializable

@Serializable data object FleetRoute
@Serializable data object BookingsRoute
@Serializable data object StaffRoute
@Serializable data object SettingsRoute
@Serializable data class VehicleDetailRoute(val id: String)
@Serializable data class BookingPassRoute(val id: String)
@Serializable data class StaffCheckInRoute(val id: String)
