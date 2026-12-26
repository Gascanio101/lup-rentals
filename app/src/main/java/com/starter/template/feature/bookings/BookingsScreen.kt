package com.starter.template.feature.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.EmptyView
import com.starter.template.styles.components.HairlineCard
import com.starter.template.styles.components.LoadingView
import com.starter.template.styles.components.StatusBadge
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ScreenPreviews
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.formatDate
import com.starter.template.ui.formatMoney
import com.starter.template.ui.labelRes
import com.starter.template.ui.previewVehicle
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
    Text(text, style = AppTheme.typography.label, color = AppTheme.color.onSurfaceVariant)
}

@Composable
fun BookingCard(booking: Booking, onClick: () -> Unit) {
    HairlineCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(booking.vehicleName, style = AppTheme.typography.title, color = AppTheme.color.onSurface)
            StatusBadge(stringResource(booking.status.labelRes()), booking.status.tone())
        }
        Text(booking.code, style = AppTheme.typography.label, color = AppTheme.color.onSurfaceVariant)
        Text(
            stringResource(R.string.pass_dates, formatDate(booking.startDate), formatDate(booking.endDate)),
            style = AppTheme.typography.body,
            color = AppTheme.color.onSurface,
        )
        Text(formatMoney(booking.price.totalCents), style = AppTheme.typography.priceSmall, color = AppTheme.color.onSurface)
    }
}

@ScreenPreviews
@Composable
private fun BookingsContentPreview() = ScreenPreview {
    val vehicle = previewVehicle()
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
                    pickupPoint = PickupPoint.LA_SAVINA,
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
