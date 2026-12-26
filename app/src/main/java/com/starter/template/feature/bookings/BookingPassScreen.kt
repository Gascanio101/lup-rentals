package com.starter.template.feature.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.ErrorView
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
fun BookingPassScreen(
    onBack: () -> Unit,
    viewModel: BookingPassViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookingPassContent(uiState = uiState, onBack = onBack)
}

@Composable
fun BookingPassContent(
    uiState: BookingPassUiState,
    onBack: () -> Unit,
) {
    AppScaffold(title = stringResource(R.string.pass_title), onBack = onBack) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            BookingPassUiState.Loading -> LoadingView(modifier)
            BookingPassUiState.Error -> ErrorView(
                message = stringResource(R.string.error_generic),
                modifier = modifier,
            )
            is BookingPassUiState.Success -> PassBody(uiState.booking, modifier)
        }
    }
}

@Composable
private fun PassBody(booking: Booking, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            shape = AppTheme.shape.card,
            colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(AppTheme.spacing.innerPadding),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusBadge(stringResource(booking.status.labelRes()), booking.status.tone())
                QrPass(
                    code = booking.code,
                    contentDescription = stringResource(R.string.pass_qr_description),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.pass_code), style = AppTheme.typography.caption, color = AppTheme.color.onSurfaceVariant)
                Text(booking.code, style = AppTheme.typography.headline, color = AppTheme.color.primary)
            }
        }
        Card(
            shape = AppTheme.shape.card,
            colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(AppTheme.spacing.innerPadding),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            ) {
                PassLine(stringResource(R.string.pass_vehicle), booking.vehicleName)
                PassLine(
                    stringResource(R.string.detail_dates),
                    stringResource(R.string.pass_dates, formatDate(booking.startDate), formatDate(booking.endDate)),
                )
                PassLine(stringResource(R.string.pass_pickup), stringResource(booking.pickupPoint.labelRes()))
                val extras = if (booking.extras.isEmpty()) {
                    stringResource(R.string.pass_no_extras)
                } else {
                    booking.extras.map { stringResource(it.labelRes()) }.joinToString()
                }
                PassLine(stringResource(R.string.pass_extras), extras)
                PassLine(stringResource(R.string.detail_total), formatMoney(booking.price.totalCents))
            }
        }
    }
}

@Composable
private fun PassLine(label: String, value: String) {
    Column {
        Text(label, style = AppTheme.typography.caption, color = AppTheme.color.onSurfaceVariant)
        Text(value, style = AppTheme.typography.body, color = AppTheme.color.onSurface)
    }
}

@ScreenPreviews
@Composable
private fun BookingPassPreview() = ScreenPreview {
    val vehicle = Vehicle(
        id = "1",
        name = "Zodiac 6m",
        category = VehicleCategory.BOAT,
        dailyRateCents = 22_000,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(),
    )
    val start = LocalDate.of(2026, 7, 1)
    BookingPassContent(
        uiState = BookingPassUiState.Success(
            Booking(
                id = "b1",
                code = "LUP-DEMO02",
                vehicleId = vehicle.id,
                vehicleName = vehicle.name,
                category = vehicle.category,
                pickupPoint = vehicle.pickupPoint,
                startDate = start,
                endDate = start.plusDays(1),
                extras = listOf(RentalExtra.SNORKEL_PACK),
                price = RentalPricing.quote(vehicle, start, start.plusDays(1), setOf(RentalExtra.SNORKEL_PACK)),
                status = BookingStatus.CONFIRMED,
            ),
        ),
        onBack = {},
    )
}
