package com.starter.template.ui

import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs

internal fun previewVehicle(
    id: String = "1",
    name: String = "Vespa Primavera 125",
    category: VehicleCategory = VehicleCategory.SCOOTER,
    low: Int = 3_900,
    high: Int = 5_100,
) = Vehicle(
    id = id,
    name = name,
    category = category,
    lowDailyRateCents = low,
    highDailyRateCents = high,
    pickupPoints = setOf(PickupPoint.LA_SAVINA, PickupPoint.ES_PUJOLS),
    availability = Availability.AVAILABLE,
    specs = VehicleSpecs(seats = 2, engineCc = 125, licence = LicenceKind.A1_OR_B_3_YEARS, minAge = 18),
)
