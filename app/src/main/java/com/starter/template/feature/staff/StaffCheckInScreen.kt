package com.starter.template.feature.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.domain.model.Availability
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
fun StaffCheckInScreen(
    onBack: () -> Unit,
    viewModel: StaffCheckInViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StaffCheckInContent(
        uiState = uiState,
        onBack = onBack,
        onIdVerified = viewModel::setIdVerified,
        onDeposit = viewModel::setDepositConfirmed,
        onNotes = viewModel::setNotes,
        onSaveNotes = viewModel::saveNotes,
        onPickUp = viewModel::markPickedUp,
        onReturn = viewModel::markReturned,
    )
}

@Composable
fun StaffCheckInContent(
    uiState: StaffCheckInUiState,
    onBack: () -> Unit,
    onIdVerified: (Boolean) -> Unit,
    onDeposit: (Boolean) -> Unit,
    onNotes: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onPickUp: () -> Unit,
    onReturn: () -> Unit,
) {
    AppScaffold(title = stringResource(R.string.staff_checkin_title), onBack = onBack) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            StaffCheckInUiState.Loading -> LoadingView(modifier)
            StaffCheckInUiState.Error -> ErrorView(
                message = stringResource(R.string.error_generic),
                modifier = modifier,
            )
            is StaffCheckInUiState.Success -> CheckInBody(
                state = uiState,
                onIdVerified = onIdVerified,
                onDeposit = onDeposit,
                onNotes = onNotes,
                onSaveNotes = onSaveNotes,
                onPickUp = onPickUp,
                onReturn = onReturn,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun CheckInBody(
    state: StaffCheckInUiState.Success,
    onIdVerified: (Boolean) -> Unit,
    onDeposit: (Boolean) -> Unit,
    onNotes: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onPickUp: () -> Unit,
    onReturn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val booking = state.booking
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
    ) {
        Card(
            shape = AppTheme.shape.card,
            colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(AppTheme.spacing.innerPadding),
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
                Text(
                    stringResource(R.string.pickup_label, stringResource(booking.pickupPoint.labelRes())),
                    style = AppTheme.typography.label,
                    color = AppTheme.color.onSurfaceVariant,
                )
                Text(formatMoney(booking.price.totalCents), style = AppTheme.typography.body, color = AppTheme.color.onSurface)
            }
        }

        ChecklistRow(stringResource(R.string.staff_id_verified), state.checklist.idVerified, onIdVerified)
        ChecklistRow(stringResource(R.string.staff_deposit), state.checklist.depositConfirmed, onDeposit)
        OutlinedTextField(
            value = state.checklist.conditionNotes,
            onValueChange = onNotes,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.staff_notes)) },
            placeholder = { Text(stringResource(R.string.staff_notes_hint)) },
            shape = AppTheme.shape.textField,
        )
        OutlinedButton(onClick = onSaveNotes, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.staff_save_notes))
        }

        if (state.message == CheckInMessage.NEED_CHECKLIST) {
            Text(stringResource(R.string.staff_need_checklist), color = AppTheme.color.danger, style = AppTheme.typography.body)
        }
        if (state.message == CheckInMessage.FAILED) {
            Text(stringResource(R.string.error_generic), color = AppTheme.color.danger, style = AppTheme.typography.body)
        }

        if (booking.status == BookingStatus.CONFIRMED) {
            Button(
                onClick = onPickUp,
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
                shape = AppTheme.shape.button,
            ) { Text(stringResource(R.string.staff_mark_picked_up)) }
        }
        if (booking.status == BookingStatus.PICKED_UP) {
            Button(
                onClick = onReturn,
                enabled = state.canReturn,
                modifier = Modifier.fillMaxWidth(),
                shape = AppTheme.shape.button,
            ) { Text(stringResource(R.string.staff_mark_returned)) }
        }
    }
}

@Composable
private fun ChecklistRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, style = AppTheme.typography.body, color = AppTheme.color.onSurface)
    }
}

@ScreenPreviews
@Composable
private fun StaffCheckInPreview() = ScreenPreview {
    val vehicle = Vehicle(
        id = "1",
        name = "Fiat 500",
        category = VehicleCategory.CAR,
        dailyRateCents = 6_500,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(),
    )
    val start = LocalDate.of(2026, 7, 1)
    StaffCheckInContent(
        uiState = StaffCheckInUiState.Success(
            booking = Booking(
                id = "b1",
                code = "LUP-DEMO02",
                vehicleId = vehicle.id,
                vehicleName = vehicle.name,
                category = vehicle.category,
                pickupPoint = vehicle.pickupPoint,
                startDate = start,
                endDate = start.plusDays(1),
                extras = emptyList(),
                price = RentalPricing.quote(vehicle, start, start.plusDays(1), emptySet()),
                status = BookingStatus.CONFIRMED,
            ),
            checklist = CheckInChecklist(),
        ),
        onBack = {},
        onIdVerified = {},
        onDeposit = {},
        onNotes = {},
        onSaveNotes = {},
        onPickUp = {},
        onReturn = {},
    )
}
