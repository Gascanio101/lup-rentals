package com.starter.template

import com.starter.template.data.bookings.InMemoryBookingRepository
import com.starter.template.data.fleet.InMemoryFleetRepository
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.time.DateProvider
import com.starter.template.feature.bookings.BookingsUiState
import com.starter.template.feature.bookings.BookingsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class BookingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 7, 10)

    @Test
    fun `lists seeded active and completed bookings`() = runTest {
        val repository = InMemoryBookingRepository(InMemoryFleetRepository(), DateProvider { today })
        val viewModel = BookingsViewModel(repository)
        val state = viewModel.uiState.first { it is BookingsUiState.Success } as BookingsUiState.Success
        assertTrue(state.active.any { it.code == "LUP-DEMO01" && it.status == BookingStatus.CONFIRMED })
        assertTrue(state.completed.any { it.code == "LUP-DEMO03" && it.status == BookingStatus.RETURNED })
    }

    @Test
    fun `a newly confirmed booking appears in the active list`() = runTest {
        val repository = InMemoryBookingRepository(InMemoryFleetRepository(), DateProvider { today })
        val created = repository.createBooking(
            vehicleId = "fiat-500",
            startDate = today.plusDays(1),
            endDate = today.plusDays(3),
            extras = setOf(RentalExtra.CHILD_SEAT),
            pickupPoint = com.starter.template.domain.model.PickupPoint.LA_SAVINA,
        ).getOrThrow()
        val viewModel = BookingsViewModel(repository)
        val state = viewModel.uiState.first { it is BookingsUiState.Success } as BookingsUiState.Success
        assertEquals(created.id, state.active.first { it.id == created.id }.id)
        assertEquals(6_500 * 2 + 400 * 2, created.price.totalCents)
    }
}
