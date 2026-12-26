package com.starter.template.domain.model

enum class VehicleCategory { SCOOTER, EBIKE, CAR, BOAT }

enum class PickupPoint { LA_SAVINA, ES_PUJOLS, MIGJORN, ES_CALO, HOTEL_DELIVERY }

enum class Availability { AVAILABLE, LIMITED, UNAVAILABLE }

enum class Transmission { AUTOMATIC, MANUAL }

enum class Season { LOW, HIGH, MIXED }

enum class LicenceKind {
    NONE,
    AM_OR_B,
    A1_OR_B_3_YEARS,
    CAR_B,
    TITULIN_OR_SKIPPER,
    NAVIGATION_OR_SKIPPER,
    SKIPPER_INCLUDED,
}

enum class CarClass { COMPACT, SUV_OR_CABRIO }

data class VehicleSpecs(
    val seats: Int? = null,
    val engineCc: Int? = null,
    val horsepower: Int? = null,
    val rangeKm: Int? = null,
    val batteryWh: Int? = null,
    val motorWatts: Int? = null,
    val lengthMeters: Double? = null,
    val licence: LicenceKind = LicenceKind.NONE,
    val minAge: Int? = null,
    val transmission: Transmission? = null,
    val electric: Boolean = false,
    val boatHours: Boolean = false,
)

data class Vehicle(
    val id: String,
    val name: String,
    val category: VehicleCategory,
    val lowDailyRateCents: Int,
    val highDailyRateCents: Int,
    val pickupPoints: Set<PickupPoint>,
    val availability: Availability,
    val specs: VehicleSpecs,
    val carClass: CarClass? = null,
) {
    fun rateCents(season: Season): Int = when (season) {
        Season.HIGH -> highDailyRateCents
        Season.LOW, Season.MIXED -> lowDailyRateCents
    }

    fun isAvailableAt(point: PickupPoint): Boolean =
        availability != Availability.UNAVAILABLE && point in pickupPoints
}
