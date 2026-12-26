package com.starter.template.data.bookings

import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.booking.BookingCodes
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.domain.time.DateProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

class InMemoryBookingRepository(
    private val fleet: FleetRepository,
    private val dates: DateProvider,
) : BookingRepository {

    private val _bookings = MutableStateFlow(seed(dates.today()))
    override val bookings: Flow<List<Booking>> = _bookings.asStateFlow()

    override suspend fun getBooking(id: String): Result<Booking> =
        _bookings.value.firstOrNull { it.id == id }
            ?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("No booking with id $id"))

    override suspend fun createBooking(
        vehicleId: String,
        startDate: LocalDate,
        endDate: LocalDate,
        extras: Set<RentalExtra>,
        pickupPoint: PickupPoint,
    ): Result<Booking> {
        val vehicle = fleet.find(vehicleId)
            ?: return Result.failure(NoSuchElementException("No vehicle with id $vehicleId"))
        if (!vehicle.isAvailableAt(pickupPoint)) {
            return Result.failure(IllegalStateException("Vehicle is unavailable at this pickup point"))
        }
        if (!RentalPricing.isValidRange(startDate, endDate, dates.today())) {
            return Result.failure(IllegalArgumentException("Invalid rental dates"))
        }
        val price = RentalPricing.quote(vehicle, startDate, endDate, extras)
        val booking = Booking(
            id = UUID.randomUUID().toString(),
            code = BookingCodes.next(_bookings.value.map { it.code }.toSet()),
            vehicleId = vehicle.id,
            vehicleName = vehicle.name,
            category = vehicle.category,
            pickupPoint = pickupPoint,
            startDate = startDate,
            endDate = endDate,
            extras = price.extras.map { it.extra },
            price = price,
            status = BookingStatus.CONFIRMED,
        )
        _bookings.update { it + booking }
        return Result.success(booking)
    }

    override suspend fun updateChecklist(id: String, checklist: CheckInChecklist): Result<Booking> =
        mutate(id) { it.copy(checklist = checklist) }

    override suspend fun markPickedUp(id: String): Result<Booking> = mutate(id) { booking ->
        if (booking.status != BookingStatus.CONFIRMED) {
            error("Only confirmed bookings can be picked up")
        }
        if (!booking.checklist.idVerified || !booking.checklist.depositConfirmed) {
            error("Pickup checklist is incomplete")
        }
        booking.copy(status = BookingStatus.PICKED_UP)
    }

    override suspend fun markReturned(id: String): Result<Booking> = mutate(id) { booking ->
        if (booking.status != BookingStatus.PICKED_UP) {
            error("Only picked-up bookings can be returned")
        }
        booking.copy(status = BookingStatus.RETURNED)
    }

    private fun mutate(id: String, transform: (Booking) -> Booking): Result<Booking> {
        val current = _bookings.value.firstOrNull { it.id == id }
            ?: return Result.failure(NoSuchElementException("No booking with id $id"))
        return try {
            val updated = transform(current)
            _bookings.update { list -> list.map { if (it.id == id) updated else it } }
            Result.success(updated)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private fun seed(today: LocalDate): List<Booking> {
        val vespa = fleet.find("vespa-primavera-125")!!
        val fiat = fleet.find("fiat-500")!!
        val bike = fleet.find("peugeot-ec01-500")!!
        return listOf(
            seeded(
                id = "seed-pickup",
                code = "LUP-DEMO01",
                vehicle = vespa,
                start = today,
                end = today.plusDays(2),
                extras = setOf(RentalExtra.SCOOTER_EXCESS_WAIVER),
                status = BookingStatus.CONFIRMED,
                pickupPoint = PickupPoint.LA_SAVINA,
            ),
            seeded(
                id = "seed-return",
                code = "LUP-DEMO02",
                vehicle = fiat,
                start = today.minusDays(1),
                end = today,
                extras = setOf(RentalExtra.CAR_EXCESS_WAIVER),
                status = BookingStatus.PICKED_UP,
                pickupPoint = PickupPoint.ES_PUJOLS,
                checklist = CheckInChecklist(idVerified = true, depositConfirmed = true, conditionNotes = "Clean, full tank"),
            ),
            seeded(
                id = "seed-done",
                code = "LUP-DEMO03",
                vehicle = bike,
                start = today.minusDays(5),
                end = today.minusDays(3),
                extras = emptySet(),
                status = BookingStatus.RETURNED,
                pickupPoint = PickupPoint.LA_SAVINA,
                checklist = CheckInChecklist(idVerified = true, depositConfirmed = true, conditionNotes = "Returned with charger"),
            ),
        )
    }

    private fun seeded(
        id: String,
        code: String,
        vehicle: Vehicle,
        start: LocalDate,
        end: LocalDate,
        extras: Set<RentalExtra>,
        status: BookingStatus,
        pickupPoint: PickupPoint,
        checklist: CheckInChecklist = CheckInChecklist(),
    ) = Booking(
        id = id,
        code = code,
        vehicleId = vehicle.id,
        vehicleName = vehicle.name,
        category = vehicle.category,
        pickupPoint = pickupPoint,
        startDate = start,
        endDate = end,
        extras = extras.toList(),
        price = RentalPricing.quote(vehicle, start, end, extras),
        status = status,
        checklist = checklist,
    )
}
