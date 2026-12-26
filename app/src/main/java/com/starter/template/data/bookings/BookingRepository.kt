package com.starter.template.data.bookings

import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface BookingRepository {
    val bookings: Flow<List<Booking>>
    suspend fun getBooking(id: String): Result<Booking>
    suspend fun createBooking(
        vehicleId: String,
        startDate: LocalDate,
        endDate: LocalDate,
        extras: Set<RentalExtra>,
        pickupPoint: PickupPoint,
    ): Result<Booking>
    suspend fun updateChecklist(id: String, checklist: CheckInChecklist): Result<Booking>
    suspend fun markPickedUp(id: String): Result<Booking>
    suspend fun markReturned(id: String): Result<Booking>
}
