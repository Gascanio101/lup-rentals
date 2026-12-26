package com.starter.template.feature.fleet

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.R
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.EmptyView
import com.starter.template.styles.components.ErrorView
import com.starter.template.styles.components.LoadingView
import com.starter.template.styles.components.StatusBadge
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ScreenPreviews
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.formatDailyRate
import com.starter.template.ui.labelRes
import com.starter.template.ui.tone
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FleetScreen(
    onVehicleClick: (String) -> Unit,
    viewModel: FleetViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FleetContent(
        uiState = uiState,
        onVehicleClick = onVehicleClick,
        onRetry = viewModel::load,
        onCategorySelected = viewModel::selectCategory,
    )
}

@Composable
fun FleetContent(
    uiState: FleetUiState,
    onVehicleClick: (String) -> Unit,
    onRetry: () -> Unit,
    onCategorySelected: (VehicleCategory?) -> Unit,
) {
    AppScaffold(title = stringResource(R.string.app_name)) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            FleetUiState.Loading -> LoadingView(modifier)
            FleetUiState.Error -> ErrorView(
                message = stringResource(R.string.error_generic),
                retryLabel = stringResource(R.string.retry),
                onRetry = onRetry,
                modifier = modifier,
            )
            is FleetUiState.Success -> Column(modifier) {
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = AppTheme.typography.body,
                    color = AppTheme.color.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = AppTheme.spacing.screenPadding),
                )
                CategoryFilters(
                    selected = uiState.selectedCategory,
                    onCategorySelected = onCategorySelected,
                )
                if (uiState.visible.isEmpty()) {
                    EmptyView(stringResource(R.string.fleet_empty))
                } else {
                    VehicleList(uiState.visible, onVehicleClick)
                }
            }
        }
    }
}

@Composable
private fun CategoryFilters(
    selected: VehicleCategory?,
    onCategorySelected: (VehicleCategory?) -> Unit,
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AppTheme.spacing.screenPadding, vertical = AppTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onCategorySelected(null) },
            label = { Text(stringResource(R.string.filter_all)) },
        )
        VehicleCategory.entries.forEach { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onCategorySelected(category) },
                label = { Text(stringResource(category.labelRes())) },
            )
        }
    }
}

@Composable
private fun VehicleList(vehicles: List<Vehicle>, onVehicleClick: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(AppTheme.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
    ) {
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleCard(vehicle = vehicle, onClick = { onVehicleClick(vehicle.id) })
        }
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onClick: () -> Unit) {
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
                Text(vehicle.name, style = AppTheme.typography.title, color = AppTheme.color.onSurface)
                StatusBadge(text = stringResource(vehicle.availability.labelRes()), tone = vehicle.availability.tone())
            }
            Text(
                stringResource(vehicle.category.labelRes()),
                style = AppTheme.typography.label,
                color = AppTheme.color.primary,
            )
            Text(formatDailyRate(vehicle.dailyRateCents), style = AppTheme.typography.body, color = AppTheme.color.onSurface)
            Text(
                stringResource(R.string.pickup_label, stringResource(vehicle.pickupPoint.labelRes())),
                style = AppTheme.typography.label,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
    }
}

@ScreenPreviews
@Composable
private fun FleetContentPreview() = ScreenPreview {
    FleetContent(
        uiState = FleetUiState.Success(
            vehicles = listOf(
                Vehicle(
                    id = "1",
                    name = "Vespa Primavera 125",
                    category = VehicleCategory.SCOOTER,
                    dailyRateCents = 4_500,
                    pickupPoint = PickupPoint.LA_SAVINA,
                    availability = Availability.AVAILABLE,
                    specs = VehicleSpecs(seats = 2, engineCc = 125),
                ),
            ),
            selectedCategory = null,
        ),
        onVehicleClick = {},
        onRetry = {},
        onCategorySelected = {},
    )
}
