package com.starter.template.feature.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.R
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.ErrorView
import com.starter.template.styles.components.HairlineCard
import com.starter.template.styles.components.LoadingView
import com.starter.template.styles.components.StatusBadge
import com.starter.template.styles.theme.AppTheme
import com.starter.template.styles.tokens.Elevation
import com.starter.template.ui.formatDailyRate
import com.starter.template.ui.formatDate
import com.starter.template.ui.formatMoney
import com.starter.template.ui.labelRes
import com.starter.template.ui.tone
import com.starter.template.ui.vehicleSpecsLine
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun BookingFlowScreen(
    onBooked: (String) -> Unit,
    viewModel: BookingFlowViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val createdId = (uiState as? BookingFlowUiState.Ready)?.createdBookingId
    LaunchedEffect(createdId) {
        if (createdId != null) {
            viewModel.consumeCreatedBooking()
            onBooked(createdId)
        }
    }
    BookingFlowContent(
        uiState = uiState,
        onRetry = viewModel::load,
        onDates = viewModel::setDates,
        onPickup = viewModel::setPickup,
        onContinueToVehicles = viewModel::continueToVehicles,
        onCategory = viewModel::selectCategory,
        onSelectVehicle = viewModel::selectVehicle,
        onToggleExtra = viewModel::toggleExtra,
        onContinueToReview = viewModel::continueToReview,
        onBack = viewModel::back,
        onConfirm = viewModel::confirm,
    )
}

@Composable
fun BookingFlowContent(
    uiState: BookingFlowUiState,
    onRetry: () -> Unit,
    onDates: (LocalDate, LocalDate) -> Unit,
    onPickup: (PickupPoint) -> Unit,
    onContinueToVehicles: () -> Unit,
    onCategory: (VehicleCategory?) -> Unit,
    onSelectVehicle: (Vehicle) -> Unit,
    onToggleExtra: (RentalExtra) -> Unit,
    onContinueToReview: () -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
) {
    val title = stringResource(R.string.nav_fleet)
    val showBack = (uiState as? BookingFlowUiState.Ready)?.step?.let { it != BookingStep.DATES } == true
    AppScaffold(title = title, onBack = if (showBack) onBack else null) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            BookingFlowUiState.Loading -> LoadingView(modifier)
            BookingFlowUiState.Error -> ErrorView(
                message = stringResource(R.string.error_generic),
                retryLabel = stringResource(R.string.retry),
                onRetry = onRetry,
                modifier = modifier,
            )
            is BookingFlowUiState.Ready -> when (uiState.step) {
                BookingStep.DATES -> DatesStep(uiState, onDates, onPickup, onContinueToVehicles, modifier)
                BookingStep.VEHICLE -> VehicleStep(uiState, onCategory, onSelectVehicle, modifier)
                BookingStep.EXTRAS -> ExtrasStep(uiState, onToggleExtra, onContinueToReview, modifier)
                BookingStep.REVIEW -> ReviewStep(uiState, onConfirm, modifier)
            }
        }
    }
}

@Composable
private fun StepHeader(step: BookingStep) {
    val index = step.ordinal + 1
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
        Text(
            stringResource(R.string.booking_step_of, index, 4),
            style = AppTheme.typography.label,
            color = AppTheme.color.primary,
        )
        LinearProgressIndicator(
            progress = { index / 4f },
            modifier = Modifier.fillMaxWidth(),
            color = AppTheme.color.primary,
            trackColor = AppTheme.color.surfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatesStep(
    state: BookingFlowUiState.Ready,
    onDates: (LocalDate, LocalDate) -> Unit,
    onPickup: (PickupPoint) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
    ) {
            StepHeader(BookingStep.DATES)
            Text(stringResource(R.string.app_tagline), style = AppTheme.typography.label, color = AppTheme.color.onSurfaceVariant)
            Text(stringResource(R.string.booking_dates_prompt), style = AppTheme.typography.headline, color = AppTheme.color.onBackground)
        Text(stringResource(R.string.booking_dates_clue), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
        HairlineCard(onClick = { showPicker = true }) {
            Text(stringResource(R.string.booking_dates_label), style = AppTheme.typography.caption, color = AppTheme.color.onSurfaceVariant)
            Text(
                stringResource(R.string.pass_dates, formatDate(state.startDate), formatDate(state.endDate)),
                style = AppTheme.typography.title,
                color = AppTheme.color.onSurface,
            )
            Text(
                pluralStringResource(R.plurals.detail_days, state.days, state.days),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurface,
            )
            Text(stringResource(state.season.labelRes()), style = AppTheme.typography.label, color = AppTheme.color.onSurfaceVariant)
        }
        Text(stringResource(R.string.booking_pickup_label), style = AppTheme.typography.title, color = AppTheme.color.onBackground)
        PickupPoint.entries.forEach { point ->
            val selected = point == state.pickupPoint
            HairlineCard(onClick = { onPickup(point) }) {
                Text(
                    stringResource(point.labelRes()),
                    style = AppTheme.typography.body,
                    color = if (selected) AppTheme.color.primary else AppTheme.color.onSurface,
                )
                if (selected) {
                    Text(stringResource(R.string.booking_pickup_selected), style = AppTheme.typography.caption, color = AppTheme.color.primary)
                }
            }
        }
        Button(
            onClick = onContinue,
            enabled = state.canContinueFromDates,
            modifier = Modifier.fillMaxWidth(),
            shape = AppTheme.shape.button,
        ) { Text(stringResource(R.string.booking_choose_vehicle)) }
    }

    if (showPicker) {
        val pickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = state.startDate.toUtcMillis(),
            initialSelectedEndDateMillis = state.endDate.toUtcMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = pickerState.selectedStartDateMillis?.toUtcDate()
                        val end = pickerState.selectedEndDateMillis?.toUtcDate() ?: start
                        if (start != null && end != null) onDates(start, end)
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_ok)) }
            },
        ) {
            DateRangePicker(state = pickerState, modifier = Modifier.height(480.dp))
        }
    }
}

@Composable
private fun VehicleStep(
    state: BookingFlowUiState.Ready,
    onCategory: (VehicleCategory?) -> Unit,
    onSelectVehicle: (Vehicle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        Column(
            Modifier.padding(horizontal = AppTheme.spacing.screenPadding, vertical = AppTheme.spacing.itemSpacing),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            StepHeader(BookingStep.VEHICLE)
            Text(stringResource(R.string.booking_vehicle_prompt), style = AppTheme.typography.headline, color = AppTheme.color.onBackground)
            Text(
                stringResource(
                    R.string.booking_vehicle_clue,
                    formatDate(state.startDate),
                    stringResource(state.pickupPoint.labelRes()),
                    stringResource(state.season.labelRes()),
                ),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurfaceVariant,
            )
            CategoryChips(state.selectedCategory, onCategory)
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = AppTheme.spacing.screenPadding,
                end = AppTheme.spacing.screenPadding,
                bottom = AppTheme.spacing.screenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
        ) {
            if (state.visibleVehicles.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.fleet_empty),
                        style = AppTheme.typography.body,
                        color = AppTheme.color.onSurfaceVariant,
                    )
                }
            }
            items(state.visibleVehicles, key = { it.id }) { vehicle ->
                VehicleChoiceCard(
                    vehicle = vehicle,
                    seasonRateCents = vehicle.rateCents(
                        if (state.season == com.starter.template.domain.model.Season.HIGH) {
                            com.starter.template.domain.model.Season.HIGH
                        } else {
                            com.starter.template.domain.model.Season.LOW
                        },
                    ).let { lowOrHigh ->
                        if (state.season == com.starter.template.domain.model.Season.MIXED) {
                            RentalPricing.quote(vehicle, state.startDate, state.endDate, emptySet()).dailyRateCents
                        } else {
                            lowOrHigh
                        }
                    },
                    available = vehicle.isAvailableAt(state.pickupPoint),
                    onSelect = { onSelectVehicle(vehicle) },
                )
            }
        }
    }
}

@Composable
private fun CategoryChips(selected: VehicleCategory?, onCategory: (VehicleCategory?) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        CategoryChip(stringResource(R.string.filter_all), selected == null) { onCategory(null) }
        VehicleCategory.entries.forEach { category ->
            CategoryChip(stringResource(category.labelRes()), selected == category) { onCategory(category) }
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = AppTheme.shape.pill,
        border = BorderStroke(1.dp, if (selected) AppTheme.color.primary else AppTheme.color.outline),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AppTheme.color.surface,
            labelColor = AppTheme.color.onSurface,
            selectedContainerColor = AppTheme.color.primary,
            selectedLabelColor = AppTheme.color.onPrimary,
        ),
        elevation = FilterChipDefaults.filterChipElevation(elevation = Elevation.none),
    )
}

@Composable
private fun VehicleChoiceCard(
    vehicle: Vehicle,
    seasonRateCents: Int,
    available: Boolean,
    onSelect: () -> Unit,
) {
    HairlineCard(onClick = if (available) onSelect else null) {
        Text(vehicle.name, style = AppTheme.typography.title, color = AppTheme.color.onSurface)
        Text(vehicleSpecsLine(vehicle), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
        Text(stringResource(vehicle.specs.licence.labelRes()), style = AppTheme.typography.label, color = AppTheme.color.onSurface)
        Text(formatDailyRate(seasonRateCents), style = AppTheme.typography.price, color = AppTheme.color.onSurface)
        StatusBadge(
            text = stringResource(if (available) R.string.availability_available_here else R.string.availability_unavailable),
            tone = if (available) vehicle.availability.tone() else com.starter.template.styles.components.BadgeTone.Danger,
        )
        if (available) {
            OutlinedButton(onClick = onSelect, modifier = Modifier.fillMaxWidth(), shape = AppTheme.shape.button) {
                Text(stringResource(R.string.booking_select))
            }
        }
    }
}

@Composable
private fun ExtrasStep(
    state: BookingFlowUiState.Ready,
    onToggleExtra: (RentalExtra) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vehicle = state.selectedVehicle ?: return
    val quote = state.quote ?: return
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
        ) {
            StepHeader(BookingStep.EXTRAS)
            Text(stringResource(R.string.booking_extras_prompt), style = AppTheme.typography.headline, color = AppTheme.color.onBackground)
            Text(
                stringResource(R.string.booking_extras_clue, vehicle.name),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurfaceVariant,
            )
            HairlineCard {
                Text(stringResource(R.string.booking_included_free), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                includedFreeLines(vehicle.category, vehicle.specs.electric).forEach { line ->
                    Text(line, style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
                }
            }
            state.availableExtras.forEach { extra ->
                HairlineCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = AppTheme.spacing.small)) {
                            Text(stringResource(extra.labelRes()), style = AppTheme.typography.body, color = AppTheme.color.onSurface)
                            Text(
                                extraPriceLabel(vehicle, extra, state.days),
                                style = AppTheme.typography.priceSmall,
                                color = AppTheme.color.onSurfaceVariant,
                            )
                        }
                        Switch(checked = extra in state.extras, onCheckedChange = { onToggleExtra(extra) })
                    }
                }
            }
        }
        HorizontalDivider(color = AppTheme.color.outline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.screenPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(stringResource(R.string.detail_total), style = AppTheme.typography.caption, color = AppTheme.color.onSurfaceVariant)
                Text(formatMoney(quote.totalCents), style = AppTheme.typography.price, color = AppTheme.color.onSurface)
            }
            Button(onClick = onContinue, shape = AppTheme.shape.button) {
                Text(stringResource(R.string.booking_review_rules))
            }
        }
    }
}

@Composable
private fun extraPriceLabel(vehicle: Vehicle, extra: RentalExtra, days: Int): String {
    val total = RentalPricing.extraTotalCents(vehicle, extra, days)
    return when (extra) {
        RentalExtra.SCOOTER_EXCESS_WAIVER ->
            if (days <= 1) stringResource(R.string.extra_price_flat, formatMoney(total))
            else stringResource(R.string.extra_price_day, formatMoney(520))
        RentalExtra.OUT_OF_HOURS, RentalExtra.HOTEL_DELIVERY, RentalExtra.FLAT_FUEL, RentalExtra.SNORKEL_COOLER ->
            stringResource(R.string.extra_price_flat, formatMoney(total))
        else -> stringResource(R.string.extra_price_day, formatMoney(RentalPricing.extraDailyRateCents(vehicle, extra, days)))
    }
}

@Composable
private fun includedFreeLines(category: VehicleCategory, electric: Boolean): List<String> = when (category) {
    VehicleCategory.SCOOTER -> buildList {
        add(stringResource(R.string.included_scooter_helmets))
        add(stringResource(R.string.included_scooter_gloves))
        add(stringResource(R.string.included_scooter_lock))
        add(stringResource(R.string.included_basic_insurance))
        add(stringResource(R.string.included_unlimited_km))
        if (electric) add(stringResource(R.string.included_ev_illetes))
    }
    VehicleCategory.EBIKE -> listOf(
        stringResource(R.string.included_bike_helmet),
        stringResource(R.string.included_bike_lock),
    )
    VehicleCategory.CAR -> buildList {
        add(stringResource(R.string.included_car_cdw))
        add(stringResource(R.string.included_unlimited_km))
        if (electric) {
            add(stringResource(R.string.included_ev_illetes))
            add(stringResource(R.string.included_ev_parking))
        }
    }
    VehicleCategory.BOAT -> listOf(
        stringResource(R.string.included_boat_bimini),
        stringResource(R.string.included_boat_safety),
        stringResource(R.string.included_boat_briefing),
    )
}

@Composable
private fun ReviewStep(
    state: BookingFlowUiState.Ready,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vehicle = state.selectedVehicle ?: return
    val quote = state.quote ?: return
    val waiver = RentalExtra.SCOOTER_EXCESS_WAIVER in state.extras || RentalExtra.CAR_EXCESS_WAIVER in state.extras
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
        ) {
            StepHeader(BookingStep.REVIEW)
            Text(stringResource(R.string.booking_review_prompt), style = AppTheme.typography.headline, color = AppTheme.color.onBackground)
            Text(stringResource(R.string.booking_review_clue), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
            HairlineCard {
                Text(stringResource(R.string.rule_licence_title), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                Text(licenceRule(vehicle), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
            }
            HairlineCard {
                Text(stringResource(R.string.rule_deposit_title), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                Text(
                    stringResource(
                        if (waiver) R.string.rule_deposit_waiver else R.string.rule_deposit_standard,
                        formatMoney(quote.depositCents),
                    ),
                    style = AppTheme.typography.body,
                    color = AppTheme.color.onSurfaceVariant,
                )
            }
            HairlineCard {
                Text(stringResource(R.string.rule_fuel_title), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                Text(fuelRule(vehicle, state.extras), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
            }
            HairlineCard {
                Text(stringResource(R.string.rule_pickup_title), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                Text(stringResource(R.string.rule_pickup_body), style = AppTheme.typography.body, color = AppTheme.color.onSurfaceVariant)
            }
            HairlineCard {
                Text(stringResource(R.string.detail_breakdown), style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                PriceLine(vehicle.name, formatMoney(quote.rentalCents))
                quote.extras.forEach { charge ->
                    PriceLine(stringResource(charge.extra.labelRes()), formatMoney(charge.totalCents))
                }
                PriceLine(stringResource(R.string.detail_total), formatMoney(quote.totalCents), emphasize = true)
            }
            if (state.confirmError) {
                Text(stringResource(R.string.error_generic), color = AppTheme.color.danger, style = AppTheme.typography.body)
            }
        }
        HorizontalDivider(color = AppTheme.color.outline)
        Button(
            onClick = onConfirm,
            enabled = state.canConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.screenPadding),
            shape = AppTheme.shape.button,
        ) { Text(stringResource(R.string.detail_confirm)) }
    }
}

@Composable
private fun licenceRule(vehicle: Vehicle): String {
    val base = stringResource(vehicle.specs.licence.labelRes())
    val age = vehicle.specs.minAge?.let { stringResource(R.string.rule_min_age, it) }
    val decree = if (vehicle.category == VehicleCategory.BOAT) stringResource(R.string.rule_boat_decree) else null
    return listOfNotNull(base, age, decree).joinToString(" ")
}

@Composable
private fun fuelRule(vehicle: Vehicle, extras: Set<RentalExtra>): String = when (vehicle.category) {
    VehicleCategory.SCOOTER ->
        if (vehicle.specs.electric) stringResource(R.string.rule_fuel_ev_scooter)
        else stringResource(R.string.rule_fuel_scooter)
    VehicleCategory.EBIKE -> stringResource(R.string.rule_fuel_bike)
    VehicleCategory.CAR ->
        if (vehicle.specs.electric) stringResource(R.string.rule_fuel_ev_car)
        else stringResource(R.string.rule_fuel_car)
    VehicleCategory.BOAT ->
        if (RentalExtra.FLAT_FUEL in extras) stringResource(R.string.rule_fuel_boat_flat)
        else stringResource(R.string.rule_fuel_boat_metered)
}

@Composable
private fun PriceLine(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (emphasize) AppTheme.typography.title else AppTheme.typography.body, color = AppTheme.color.onSurface)
        Text(
            value,
            style = if (emphasize) AppTheme.typography.price else AppTheme.typography.priceSmall,
            color = AppTheme.color.onSurface,
        )
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

private fun Long.toUtcDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
