package com.starter.template

import com.starter.template.data.bookings.InMemoryBookingRepository
import com.starter.template.data.fleet.InMemoryFleetRepository
import com.starter.template.domain.booking.BookingCodes
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.time.DateProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

class BookingRepositoryTest {

    private val today = LocalDate.of(2026, 7, 10)
    private val dates = DateProvider { today }

    @Test
    fun `creates a confirmed booking with a unique Lup code and priced extras`() = runTest {
        val repository = InMemoryBookingRepository(InMemoryFleetRepository(), dates)

        val booking = repository.createBooking(
            vehicleId = "vespa-primavera-125",
            startDate = today,
            endDate = today.plusDays(2),
            extras = setOf(RentalExtra.SCOOTER_EXCESS_WAIVER),
            pickupPoint = com.starter.template.domain.model.PickupPoint.LA_SAVINA,
        ).getOrThrow()

        assertTrue(booking.code.startsWith("LUP-"))
        assertEquals(BookingStatus.CONFIRMED, booking.status)
        assertEquals(2, booking.price.days)
        assertEquals(5_100 * 2 + 520 * 2, booking.price.totalCents)
        assertTrue(repository.bookings.first().any { it.id == booking.id })
    }

    @Test
    fun `pickup requires checklist then return completes the booking`() = runTest {
        val repository = InMemoryBookingRepository(InMemoryFleetRepository(), dates)
        val created = repository.createBooking(
            vehicleId = "fiat-500",
            startDate = today,
            endDate = today.plusDays(1),
            extras = emptySet(),
            pickupPoint = com.starter.template.domain.model.PickupPoint.LA_SAVINA,
        ).getOrThrow()

        val blocked = repository.markPickedUp(created.id)
        assertTrue(blocked.isFailure)

        repository.updateChecklist(
            created.id,
            CheckInChecklist(idVerified = true, depositConfirmed = true, conditionNotes = "OK"),
        )
        val pickedUp = repository.markPickedUp(created.id).getOrThrow()
        assertEquals(BookingStatus.PICKED_UP, pickedUp.status)

        val returned = repository.markReturned(created.id).getOrThrow()
        assertEquals(BookingStatus.RETURNED, returned.status)
    }

    @Test
    fun `booking codes stay unique against existing values`() {
        val first = BookingCodes.next(emptySet(), Random(1))
        val second = BookingCodes.next(setOf(first), Random(1))
        assertNotEquals(first, second)
        assertTrue(first.startsWith("LUP-"))
    }
}
