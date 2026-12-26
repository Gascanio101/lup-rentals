package com.starter.template.feature.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.R
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.domain.model.Availability
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.EmptyView
import com.starter.template.styles.components.LoadingView
import com.starter.template.styles.components.StatusBadge
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ScreenPreviews
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.formatDate
import com.starter.template.ui.formatMoney
import com.starter.template.ui.labelRes
import com.starter.template.ui.tone
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate

@Composable
fun BookingsScreen(
    onBookingClick: (String) -> Unit,
    viewModel: BookingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookingsContent(uiState = uiState, onBookingClick = onBookingClick)
}

@Composable
fun BookingsContent(
    uiState: BookingsUiState,
    onBookingClick: (String) -> Unit,
) {
    AppScaffold(title = stringResource(R.string.nav_bookings)) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            BookingsUiState.Loading -> LoadingView(modifier)
            is BookingsUiState.Success ->
                if (uiState.active.isEmpty() && uiState.completed.isEmpty()) {
                    EmptyView(stringResource(R.string.bookings_empty), modifier)
                } else {
                    BookingList(uiState, onBookingClick, modifier)
                }
        }
    }
}

@Composable
private fun BookingList(
    state: BookingsUiState.Success,
    onBookingClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
    ) {
        if (state.active.isNotEmpty()) {
            item { SectionLabel(stringResource(R.string.bookings_active)) }
            items(state.active, key = { it.id }) { booking ->
                BookingCard(booking, onClick = { onBookingClick(booking.id) })
            }
        }
        if (state.completed.isNotEmpty()) {
            item { SectionLabel(stringResource(R.string.bookings_completed)) }
            items(state.completed, key = { it.id }) { booking ->
                BookingCard(booking, onClick = { onBookingClick(booking.id) })
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = AppTheme.typography.label, color = AppTheme.color.primary)
}

@Composable
fun BookingCard(booking: Booking, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = AppTheme.shape.card,
        colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.innerPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(booking.vehicleName, style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                StatusBadge(stringResource(booking.status.labelRes()), booking.status.tone())
            }
            Text(booking.code, style = AppTheme.typography.label, color = AppTheme.color.primary)
            Text(
                stringResource(R.string.pass_dates, formatDate(booking.startDate), formatDate(booking.endDate)),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurface,
            )
            Text(formatMoney(booking.price.totalCents), style = AppTheme.typography.label, color = AppTheme.color.onSurfaceVariant)
        }
    }
}

@ScreenPreviews
@Composable
private fun BookingsContentPreview() = ScreenPreview {
    val vehicle = Vehicle(
        id = "1",
        name = "Vespa Primavera 125",
        category = VehicleCategory.SCOOTER,
        dailyRateCents = 4_500,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(),
    )
    val start = LocalDate.of(2026, 7, 1)
    BookingsContent(
        uiState = BookingsUiState.Success(
            active = listOf(
                Booking(
                    id = "b1",
                    code = "LUP-DEMO01",
                    vehicleId = vehicle.id,
                    vehicleName = vehicle.name,
                    category = vehicle.category,
                    pickupPoint = vehicle.pickupPoint,
                    startDate = start,
                    endDate = start.plusDays(2),
                    extras = emptyList(),
                    price = RentalPricing.quote(vehicle, start, start.plusDays(2), emptySet()),
                    status = BookingStatus.CONFIRMED,
                ),
            ),
            completed = emptyList(),
        ),
        onBookingClick = {},
    )
}
