package com.starter.template

import com.starter.template.data.bookings.BookingRepository
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.booking.PickupSelection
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class PickupSelectionTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 7, 10)
    private val scooter = Vehicle(
        id = "s1",
        name = "Vespa",
        category = VehicleCategory.SCOOTER,
        lowDailyRateCents = 3_900,
        highDailyRateCents = 5_100,
        pickupPoints = PickupPoint.entries.toSet(),
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(licence = LicenceKind.A1_OR_B_3_YEARS),
    )

    @Test
    fun `store pins and hotel delivery are distinct selections`() {
        assertTrue(PickupSelection.isStore(PickupPoint.LA_SAVINA))
        assertTrue(PickupSelection.isStore(PickupPoint.ES_CALO))
        assertFalse(PickupSelection.isStore(PickupPoint.HOTEL_DELIVERY))
        assertEquals(PickupPoint.HOTEL_DELIVERY, PickupSelection.selectHotelDelivery())
        assertEquals(PickupPoint.MIGJORN, PickupSelection.selectStore(PickupPoint.MIGJORN))
    }

    @Test
    fun `selecting a store pin clears hotel delivery`() {
        val viewModel = viewModel()
        viewModel.selectHotelDelivery()
        var state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(PickupPoint.HOTEL_DELIVERY, state.pickupPoint)
        assertTrue(state.hotelDeliverySelected)

        viewModel.selectStorePickup(PickupPoint.ES_PUJOLS)
        state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(PickupPoint.ES_PUJOLS, state.pickupPoint)
        assertFalse(state.hotelDeliverySelected)
    }

    @Test
    fun `selecting hotel delivery deselects store pins`() {
        val viewModel = viewModel()
        viewModel.selectStorePickup(PickupPoint.MIGJORN)
        viewModel.selectHotelDelivery()
        val state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(PickupPoint.HOTEL_DELIVERY, state.pickupPoint)
        PickupSelection.storePoints.forEach { store ->
            assertFalse(state.pickupPoint == store)
        }
    }

    @Test
    fun `calendar taps fill pickup then drop-off and continue stays blocked until both exist`() {
        val viewModel = viewModel()
        var state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(null, state.startDate)
        assertEquals(null, state.endDate)
        assertFalse(state.canContinueFromDates)

        viewModel.onCalendarDateTapped(today.plusDays(1))
        state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(today.plusDays(1), state.startDate)
        assertEquals(null, state.endDate)
        assertFalse(state.canContinueFromDates)

        viewModel.onCalendarDateTapped(today.plusDays(4))
        state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(today.plusDays(1), state.startDate)
        assertEquals(today.plusDays(4), state.endDate)
        assertTrue(state.canContinueFromDates)
        assertEquals(3, state.days)

        viewModel.clearDates()
        state = viewModel.uiState.value as BookingFlowUiState.Ready
        assertEquals(null, state.startDate)
        assertFalse(state.canContinueFromDates)
    }

    private fun viewModel() = BookingFlowViewModel(
        StubFleetRepository(Result.success(listOf(scooter))),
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
