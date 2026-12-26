package com.starter.template.data.fleet

import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.Transmission
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import kotlinx.coroutines.delay

/** Demo Formentera fleet so the prototype runs with no backend. */
class InMemoryFleetRepository : FleetRepository {

    private val vehicles = listOf(
        Vehicle(
            id = "vespa-primavera-125",
            name = "Vespa Primavera 125",
            category = VehicleCategory.SCOOTER,
            dailyRateCents = 4_500,
            pickupPoint = PickupPoint.LA_SAVINA,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 2, engineCc = 125, licenseRequired = true, transmission = Transmission.AUTOMATIC),
        ),
        Vehicle(
            id = "piaggio-liberty-125",
            name = "Piaggio Liberty 125",
            category = VehicleCategory.SCOOTER,
            dailyRateCents = 3_800,
            pickupPoint = PickupPoint.ES_PUJOLS,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 2, engineCc = 125, licenseRequired = true, transmission = Transmission.AUTOMATIC),
        ),
        Vehicle(
            id = "yamaha-nmax-125",
            name = "Yamaha NMAX 125",
            category = VehicleCategory.SCOOTER,
            dailyRateCents = 4_200,
            pickupPoint = PickupPoint.SANT_FRANCESC,
            availability = Availability.LIMITED,
            specs = VehicleSpecs(seats = 2, engineCc = 125, licenseRequired = true, transmission = Transmission.AUTOMATIC),
        ),
        Vehicle(
            id = "specialized-turbo-vado",
            name = "Specialized Turbo Vado",
            category = VehicleCategory.EBIKE,
            dailyRateCents = 2_800,
            pickupPoint = PickupPoint.ES_PUJOLS,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 1, rangeKm = 90, licenseRequired = false),
        ),
        Vehicle(
            id = "trek-allant",
            name = "Trek Allant+",
            category = VehicleCategory.EBIKE,
            dailyRateCents = 2_600,
            pickupPoint = PickupPoint.SANT_FRANCESC,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 1, rangeKm = 80, licenseRequired = false),
        ),
        Vehicle(
            id = "cube-reaction-hybrid",
            name = "Cube Reaction Hybrid",
            category = VehicleCategory.EBIKE,
            dailyRateCents = 2_400,
            pickupPoint = PickupPoint.LA_SAVINA,
            availability = Availability.LIMITED,
            specs = VehicleSpecs(seats = 1, rangeKm = 70, licenseRequired = false),
        ),
        Vehicle(
            id = "fiat-500",
            name = "Fiat 500",
            category = VehicleCategory.CAR,
            dailyRateCents = 6_500,
            pickupPoint = PickupPoint.LA_SAVINA,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 4, engineCc = 1_200, licenseRequired = true, transmission = Transmission.MANUAL),
        ),
        Vehicle(
            id = "jeep-wrangler",
            name = "Jeep Wrangler",
            category = VehicleCategory.CAR,
            dailyRateCents = 12_000,
            pickupPoint = PickupPoint.ES_PUJOLS,
            availability = Availability.LIMITED,
            specs = VehicleSpecs(seats = 4, engineCc = 2_000, licenseRequired = true, transmission = Transmission.AUTOMATIC),
        ),
        Vehicle(
            id = "mini-cooper",
            name = "Mini Cooper",
            category = VehicleCategory.CAR,
            dailyRateCents = 7_500,
            pickupPoint = PickupPoint.SANT_FRANCESC,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 4, engineCc = 1_500, licenseRequired = true, transmission = Transmission.AUTOMATIC),
        ),
        Vehicle(
            id = "rib-15hp",
            name = "License-free RIB 15hp",
            category = VehicleCategory.BOAT,
            dailyRateCents = 18_000,
            pickupPoint = PickupPoint.LA_SAVINA,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(seats = 5, horsepower = 15, lengthMeters = 4.8, licenseRequired = false),
        ),
        Vehicle(
            id = "zodiac-6m",
            name = "Zodiac 6m",
            category = VehicleCategory.BOAT,
            dailyRateCents = 22_000,
            pickupPoint = PickupPoint.LA_SAVINA,
            availability = Availability.LIMITED,
            specs = VehicleSpecs(seats = 8, horsepower = 115, lengthMeters = 6.0, licenseRequired = true),
        ),
        Vehicle(
            id = "capelli-tempest",
            name = "Capelli Tempest 6.5",
            category = VehicleCategory.BOAT,
            dailyRateCents = 25_000,
            pickupPoint = PickupPoint.ES_PUJOLS,
            availability = Availability.UNAVAILABLE,
            specs = VehicleSpecs(seats = 9, horsepower = 150, lengthMeters = 6.5, licenseRequired = true),
        ),
    )

    override suspend fun getVehicles(): Result<List<Vehicle>> {
        delay(SIMULATED_LATENCY_MS)
        return Result.success(vehicles)
    }

    override suspend fun getVehicle(id: String): Result<Vehicle> {
        delay(SIMULATED_LATENCY_MS / 2)
        return vehicles.firstOrNull { it.id == id }
            ?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("No vehicle with id $id"))
    }

    override fun find(id: String): Vehicle? = vehicles.firstOrNull { it.id == id }

    private companion object {
        const val SIMULATED_LATENCY_MS = 250L
    }
}
