package com.starter.template

import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.feature.fleet.FleetUiState
import com.starter.template.feature.fleet.FleetViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FleetViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val scooter = Vehicle(
        id = "s1",
        name = "Vespa",
        category = VehicleCategory.SCOOTER,
        dailyRateCents = 4_500,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(),
    )
    private val car = scooter.copy(id = "c1", name = "Fiat 500", category = VehicleCategory.CAR)

    @Test
    fun `emits Success with vehicles when repository succeeds`() {
        val viewModel = FleetViewModel(StubFleetRepository(Result.success(listOf(scooter, car))))
        val state = viewModel.uiState.value as FleetUiState.Success
        assertEquals(listOf(scooter, car), state.vehicles)
    }

    @Test
    fun `filters the visible fleet by category`() {
        val viewModel = FleetViewModel(StubFleetRepository(Result.success(listOf(scooter, car))))
        viewModel.selectCategory(VehicleCategory.CAR)
        val state = viewModel.uiState.value as FleetUiState.Success
        assertEquals(listOf(car), state.visible)
    }

    @Test
    fun `emits Error when repository fails`() {
        val viewModel = FleetViewModel(StubFleetRepository(Result.failure(RuntimeException())))
        assertEquals(FleetUiState.Error, viewModel.uiState.value)
    }

    private class StubFleetRepository(private val result: Result<List<Vehicle>>) : FleetRepository {
        override suspend fun getVehicles() = result
        override suspend fun getVehicle(id: String) = result.map { list -> list.first { it.id == id } }
        override fun find(id: String) = result.getOrNull()?.firstOrNull { it.id == id }
    }
}
