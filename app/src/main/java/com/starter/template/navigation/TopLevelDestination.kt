package com.starter.template.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.starter.template.R
import kotlin.reflect.KClass

/** Destinations shown in the bottom navigation bar. Add an entry here to add a tab. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    FLEET(FleetRoute, FleetRoute::class, R.string.nav_fleet, Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar),
    BOOKINGS(BookingsRoute, BookingsRoute::class, R.string.nav_bookings, Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
    STAFF(StaffRoute, StaffRoute::class, R.string.nav_staff, Icons.Filled.Badge, Icons.Outlined.Badge),
    SETTINGS(SettingsRoute, SettingsRoute::class, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
}
