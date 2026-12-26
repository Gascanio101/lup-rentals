package com.starter.template

import com.starter.template.data.bookings.BookingRepository
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.domain.time.DateProvider
import com.starter.template.feature.booking.BookingFlowUiState
import com.starter.template.feature.booking.BookingFlowViewModel
import com.starter.template.feature.booking.BookingStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class FleetViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 7, 10)
    private val scooter = Vehicle(
        id = "s1",
        name = "Vespa",
        category = VehicleCategory.SCOOTER,
        lowDailyRateCents = 3_900,
        highDailyRateCents = 5_100,
        pickupPoints = setOf(PickupPoint.LA_SAVINA, PickupPoint.ES_PUJOLS),
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(licence = LicenceKind.A1_OR_B_3_YEARS),
    )
    private val car = scooter.copy(id = "c1", name = "Fiat 500", category = VehicleCategory.CAR)
    private val boat = scooter.copy(
        id = "b1",
        name = "Zodiac",
        category = VehicleCategory.BOAT,
        pickupPoints = setOf(PickupPoint.LA_SAVINA),
    )

    @Test
    fun `starts on the dates step with the full fleet`() {
        val viewModel = viewModel()
        val state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(BookingStep.DATES, state.step)
        assertEquals(listOf(scooter, car, boat), state.vehicles)
        assertEquals(PickupPoint.LA_SAVINA, state.pickupPoint)
    }

    @Test
    fun `filters vehicles by category and pickup point`() {
        val viewModel = viewModel()
        viewModel.setDates(today, today.plusDays(2))
        viewModel.continueToVehicles()
        viewModel.selectCategory(VehicleCategory.CAR)
        var state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(listOf(car), state.visibleVehicles)

        viewModel.selectCategory(null)
        viewModel.setPickup(PickupPoint.ES_PUJOLS)
        state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(listOf(scooter, car), state.visibleVehicles)
    }

    @Test
    fun `selecting a vehicle moves to extras`() {
        val viewModel = viewModel()
        viewModel.setDates(today, today.plusDays(2))
        viewModel.continueToVehicles()
        viewModel.selectVehicle(scooter)
        val state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(BookingStep.EXTRAS, state.step)
        assertEquals(scooter, state.selectedVehicle)
        assertTrue(state.quote != null)
    }

    @Test
    fun `emits Error when repository fails`() {
        val viewModel = BookingFlowViewModel(
            StubFleetRepository(Result.failure(RuntimeException())),
            StubBookingRepository(),
            DateProvider { today },
        )
        assertEquals(BookingFlowUiState.Error, viewModel.uiState.value)
    }

    private fun viewModel() = BookingFlowViewModel(
        StubFleetRepository(Result.success(listOf(scooter, car, boat))),
        StubBookingRepository(),
        DateProvider { today },
    )

    private class StubFleetRepository(private val result: Result<List<Vehicle>>) : FleetRepository {
        override suspend fun getVehicles() = result
        override suspend fun getVehicle(id: String) = result.map { list -> list.first { it.id == id } }
        override fun find(id: String) = result.getOrNull()?.firstOrNull { it.id == id }
    }

    private class StubBookingRepository : BookingRepository {
        override val bookings: Flow<List<Booking>> = MutableStateFlow(emptyList())
        override suspend fun getBooking(id: String) = Result.failure<Booking>(NoSuchElementException())
        override suspend fun createBooking(
            vehicleId: String,
            startDate: LocalDate,
            endDate: LocalDate,
            extras: Set<RentalExtra>,
            pickupPoint: PickupPoint,
        ) = Result.failure<Booking>(UnsupportedOperationException())
        override suspend fun updateChecklist(id: String, checklist: CheckInChecklist) =
            Result.failure<Booking>(UnsupportedOperationException())
        override suspend fun markPickedUp(id: String) = Result.failure<Booking>(UnsupportedOperationException())
        override suspend fun markReturned(id: String) = Result.failure<Booking>(UnsupportedOperationException())
    }
}
