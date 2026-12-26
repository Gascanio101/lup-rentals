package com.starter.template.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.starter.template.feature.bookings.BookingPassScreen
import com.starter.template.feature.bookings.BookingsScreen
import com.starter.template.feature.fleet.FleetScreen
import com.starter.template.feature.settings.SettingsScreen
import com.starter.template.feature.staff.StaffCheckInScreen
import com.starter.template.feature.staff.StaffScreen
import com.starter.template.feature.update.UpdateUiState
import com.starter.template.feature.vehicle.VehicleDetailScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    updateState: UpdateUiState = UpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
) {
    NavHost(navController = navController, startDestination = FleetRoute, modifier = modifier) {
        composable<FleetRoute> {
            FleetScreen(onVehicleClick = { id -> navController.navigate(VehicleDetailRoute(id)) })
        }
        composable<VehicleDetailRoute> {
            VehicleDetailScreen(
                onBack = navController::navigateUp,
                onBooked = { bookingId ->
                    navController.navigate(BookingPassRoute(bookingId)) {
                        popUpTo(FleetRoute)
                    }
                },
            )
        }
        composable<BookingsRoute> {
            BookingsScreen(onBookingClick = { id -> navController.navigate(BookingPassRoute(id)) })
        }
        composable<BookingPassRoute> {
            BookingPassScreen(onBack = navController::navigateUp)
        }
        composable<StaffRoute> {
            StaffScreen(onBookingClick = { id -> navController.navigate(StaffCheckInRoute(id)) })
        }
        composable<StaffCheckInRoute> {
            StaffCheckInScreen(onBack = navController::navigateUp)
        }
        composable<SettingsRoute> {
            SettingsScreen(
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onInstallUpdate = onInstallUpdate,
            )
        }
    }
}
