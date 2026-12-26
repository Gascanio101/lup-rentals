package com.starter.template.domain.model

enum class VehicleCategory { SCOOTER, EBIKE, CAR, BOAT }

enum class PickupPoint { LA_SAVINA, ES_PUJOLS, SANT_FRANCESC }

enum class Availability { AVAILABLE, LIMITED, UNAVAILABLE }

enum class Transmission { AUTOMATIC, MANUAL }

data class VehicleSpecs(
    val seats: Int? = null,
    val engineCc: Int? = null,
    val horsepower: Int? = null,
    val rangeKm: Int? = null,
    val lengthMeters: Double? = null,
    val licenseRequired: Boolean = false,
    val transmission: Transmission? = null,
)

data class Vehicle(
    val id: String,
    val name: String,
    val category: VehicleCategory,
    val dailyRateCents: Int,
    val pickupPoint: PickupPoint,
    val availability: Availability,
    val specs: VehicleSpecs,
)
