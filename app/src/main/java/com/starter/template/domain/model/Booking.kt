package com.starter.template.domain.model

import java.time.LocalDate

enum class RentalExtra {
    SCOOTER_EXCESS_WAIVER,
    OUT_OF_HOURS,
    CHILD_SEAT,
    HOTEL_DELIVERY,
    CAR_EXCESS_WAIVER,
    ADDITIONAL_DRIVER,
    YOUNG_DRIVER,
    SKIPPER,
    FLAT_FUEL,
    SNORKEL_COOLER,
}

enum class BookingStatus { CONFIRMED, PICKED_UP, RETURNED }

data class CheckInChecklist(
    val idVerified: Boolean = false,
    val depositConfirmed: Boolean = false,
    val conditionNotes: String = "",
)

data class PriceBreakdown(
    val days: Int,
    val dailyRateCents: Int,
    val rentalCents: Int,
    val extras: List<ExtraCharge>,
    val extrasCents: Int,
    val totalCents: Int,
    val season: Season,
    val depositCents: Int,
)

data class ExtraCharge(
    val extra: RentalExtra,
    val dailyRateCents: Int,
    val totalCents: Int,
)

data class Booking(
    val id: String,
    val code: String,
    val vehicleId: String,
    val vehicleName: String,
    val category: VehicleCategory,
    val pickupPoint: PickupPoint,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val extras: List<RentalExtra>,
    val price: PriceBreakdown,
    val status: BookingStatus,
    val checklist: CheckInChecklist = CheckInChecklist(),
)
