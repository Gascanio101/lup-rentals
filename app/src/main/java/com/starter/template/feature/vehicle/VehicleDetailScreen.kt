package com.starter.template.feature.vehicle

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.R
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Transmission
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
import com.starter.template.ui.formatDailyRate
import com.starter.template.ui.formatDate
import com.starter.template.ui.formatMoney
import com.starter.template.ui.labelRes
import com.starter.template.ui.tone
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun VehicleDetailScreen(
    onBack: () -> Unit,
    onBooked: (String) -> Unit,
    viewModel: VehicleDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val createdId = (uiState as? VehicleDetailUiState.Success)?.createdBookingId
    LaunchedEffect(createdId) {
        if (createdId != null) {
            viewModel.consumeCreatedBooking()
            onBooked(createdId)
        }
    }
    VehicleDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::load,
        onStartDate = viewModel::setStartDate,
        onDays = viewModel::setDays,
        onToggleExtra = viewModel::toggleExtra,
        onConfirm = viewModel::confirm,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailContent(
    uiState: VehicleDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onStartDate: (LocalDate) -> Unit,
    onDays: (Int) -> Unit,
    onToggleExtra: (RentalExtra) -> Unit,
    onConfirm: () -> Unit,
) {
    val title = (uiState as? VehicleDetailUiState.Success)?.vehicle?.name
        ?: stringResource(R.string.nav_fleet)
    AppScaffold(title = title, onBack = onBack) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            VehicleDetailUiState.Loading -> LoadingView(modifier)
            VehicleDetailUiState.Error -> ErrorView(
                message = stringResource(R.string.error_generic),
                retryLabel = stringResource(R.string.retry),
                onRetry = onRetry,
                modifier = modifier,
            )
            is VehicleDetailUiState.Success -> DetailBody(
                state = uiState,
                onStartDate = onStartDate,
                onDays = onDays,
                onToggleExtra = onToggleExtra,
                onConfirm = onConfirm,
                modifier = modifier,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailBody(
    state: VehicleDetailUiState.Success,
    onStartDate: (LocalDate) -> Unit,
    onDays: (Int) -> Unit,
    onToggleExtra: (RentalExtra) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(formatDailyRate(state.vehicle.dailyRateCents), style = AppTheme.typography.headline, color = AppTheme.color.onBackground)
            StatusBadge(stringResource(state.vehicle.availability.labelRes()), state.vehicle.availability.tone())
        }
        Text(
            stringResource(R.string.pickup_label, stringResource(state.vehicle.pickupPoint.labelRes())),
            style = AppTheme.typography.body,
            color = AppTheme.color.onSurfaceVariant,
        )

        SectionTitle(stringResource(R.string.detail_specs))
        SpecsCard(state.vehicle)

        SectionTitle(stringResource(R.string.detail_dates))
        Card(shape = AppTheme.shape.card, colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface)) {
            Column(
                Modifier.padding(AppTheme.spacing.innerPadding),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            ) {
                OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("${stringResource(R.string.detail_start)}: ${formatDate(state.startDate)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.detail_duration), style = AppTheme.typography.body, color = AppTheme.color.onSurface)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onDays(state.days - 1) }, enabled = state.days > RentalPricing.MIN_DAYS) {
                            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.detail_decrease_days))
                        }
                        Text(
                            pluralStringResource(R.plurals.detail_days, state.days, state.days),
                            style = AppTheme.typography.title,
                            color = AppTheme.color.onSurface,
                        )
                        IconButton(onClick = { onDays(state.days + 1) }, enabled = state.days < RentalPricing.MAX_DAYS) {
                            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.detail_increase_days))
                        }
                    }
                }
                Text(
                    "${stringResource(R.string.detail_end)}: ${formatDate(state.endDate)}",
                    style = AppTheme.typography.label,
                    color = AppTheme.color.onSurfaceVariant,
                )
            }
        }

        SectionTitle(stringResource(R.string.detail_extras))
        Card(shape = AppTheme.shape.card, colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface)) {
            Column(Modifier.padding(AppTheme.spacing.small)) {
                state.availableExtras.forEach { extra ->
                    ExtraRow(
                        extra = extra,
                        checked = extra in state.extras,
                        onToggle = { onToggleExtra(extra) },
                    )
                }
            }
        }

        SectionTitle(stringResource(R.string.detail_breakdown))
        PriceCard(state)

        if (state.vehicle.availability == Availability.UNAVAILABLE) {
            Text(stringResource(R.string.detail_unavailable), color = AppTheme.color.danger, style = AppTheme.typography.body)
        }
        if (state.confirmError) {
            Text(stringResource(R.string.error_generic), color = AppTheme.color.danger, style = AppTheme.typography.body)
        }
        Button(
            onClick = onConfirm,
            enabled = state.canConfirm,
            modifier = Modifier.fillMaxWidth(),
            shape = AppTheme.shape.button,
        ) {
            Text(stringResource(R.string.detail_confirm))
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.startDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onStartDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_ok)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = AppTheme.typography.label, color = AppTheme.color.primary)
}

@Composable
private fun SpecsCard(vehicle: Vehicle) {
    val specs = vehicle.specs
    Card(shape = AppTheme.shape.card, colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface)) {
        Column(
            Modifier.padding(AppTheme.spacing.innerPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            specs.seats?.let { SpecLine(pluralStringResource(R.plurals.spec_seats, it, it)) }
            specs.engineCc?.let { SpecLine(stringResource(R.string.spec_engine, it)) }
            specs.horsepower?.let { SpecLine(stringResource(R.string.spec_power, it)) }
            specs.rangeKm?.let { SpecLine(stringResource(R.string.spec_range, it)) }
            specs.lengthMeters?.let { SpecLine(stringResource(R.string.spec_length, it.toString())) }
            specs.transmission?.let { SpecLine(stringResource(it.labelRes())) }
            if (vehicle.category == VehicleCategory.BOAT) {
                SpecLine(
                    stringResource(
                        if (specs.licenseRequired) R.string.spec_license_required else R.string.spec_license_free,
                    ),
                )
            } else if (specs.licenseRequired) {
                SpecLine(stringResource(R.string.spec_license_required))
            }
        }
    }
}

@Composable
private fun SpecLine(text: String) {
    Text(text, style = AppTheme.typography.body, color = AppTheme.color.onSurface)
}

@Composable
private fun ExtraRow(extra: RentalExtra, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Column(Modifier.weight(1f)) {
            Text(stringResource(extra.labelRes()), style = AppTheme.typography.body, color = AppTheme.color.onSurface)
            Text(
                stringResource(R.string.extra_price, formatMoney(RentalPricing.extraDailyRateCents(extra))),
                style = AppTheme.typography.caption,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PriceCard(state: VehicleDetailUiState.Success) {
    Card(shape = AppTheme.shape.card, colors = CardDefaults.cardColors(containerColor = AppTheme.color.surface)) {
        Column(
            Modifier.padding(AppTheme.spacing.innerPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            PriceLine(
                pluralStringResource(
                    R.plurals.detail_rental_line,
                    state.quote.days,
                    formatMoney(state.quote.dailyRateCents),
                    state.quote.days,
                ),
                formatMoney(state.quote.rentalCents),
            )
            state.quote.extras.forEach { charge ->
                PriceLine(stringResource(charge.extra.labelRes()), formatMoney(charge.totalCents))
            }
            PriceLine(stringResource(R.string.detail_total), formatMoney(state.quote.totalCents), emphasize = true)
        }
    }
}

@Composable
private fun PriceLine(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = if (emphasize) AppTheme.typography.title else AppTheme.typography.body,
            color = AppTheme.color.onSurface,
        )
        Text(
            value,
            style = if (emphasize) AppTheme.typography.title else AppTheme.typography.body,
            color = if (emphasize) AppTheme.color.primary else AppTheme.color.onSurface,
        )
    }
}

@ScreenPreviews
@Composable
private fun VehicleDetailPreview() = ScreenPreview {
    val vehicle = Vehicle(
        id = "1",
        name = "Vespa Primavera 125",
        category = VehicleCategory.SCOOTER,
        dailyRateCents = 4_500,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(seats = 2, engineCc = 125, licenseRequired = true, transmission = Transmission.AUTOMATIC),
    )
    val start = LocalDate.of(2026, 7, 1)
    VehicleDetailContent(
        uiState = VehicleDetailUiState.Success(
            vehicle = vehicle,
            startDate = start,
            days = 2,
            extras = setOf(RentalExtra.EXTRA_HELMET),
            quote = RentalPricing.quote(vehicle, start, start.plusDays(2), setOf(RentalExtra.EXTRA_HELMET)),
        ),
        onBack = {},
        onRetry = {},
        onStartDate = {},
        onDays = {},
        onToggleExtra = {},
        onConfirm = {},
    )
}
