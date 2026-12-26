package com.starter.template.domain.model

import java.time.LocalDate

enum class RentalExtra { EXTRA_HELMET, FULL_INSURANCE, CHILD_SEAT, SNORKEL_PACK, SKIPPER }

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
