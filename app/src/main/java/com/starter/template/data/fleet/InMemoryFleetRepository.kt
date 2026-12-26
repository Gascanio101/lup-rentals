package com.starter.template.data.fleet

import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.CarClass
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.Transmission
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import kotlinx.coroutines.delay

/** Demo Formentera fleet so the prototype runs with no backend. */
class InMemoryFleetRepository : FleetRepository {

    private val landPickups = setOf(
        PickupPoint.LA_SAVINA,
        PickupPoint.ES_PUJOLS,
        PickupPoint.MIGJORN,
        PickupPoint.ES_CALO,
        PickupPoint.HOTEL_DELIVERY,
    )
    private val boatPickups = setOf(PickupPoint.LA_SAVINA)

    private val vehicles = listOf(
        scooter("piaggio-typhoon-50", "Piaggio Typhoon 50", 2_200, 4_200, 50, LicenceKind.AM_OR_B, 18),
        scooter("piaggio-liberty-125", "Piaggio Liberty 125", 3_200, 4_700, 125, LicenceKind.A1_OR_B_3_YEARS, 18),
        scooter("vespa-primavera-125", "Vespa Primavera 125", 3_900, 5_100, 125, LicenceKind.A1_OR_B_3_YEARS, 18),
        scooter("honda-sh-125", "Honda SH 125", 4_200, 5_600, 125, LicenceKind.A1_OR_B_3_YEARS, 18),
        Vehicle(
            id = "askoll-electric-125",
            name = "Askoll Electric 125",
            category = VehicleCategory.SCOOTER,
            lowDailyRateCents = 3_600,
            highDailyRateCents = 4_900,
            pickupPoints = landPickups,
            availability = Availability.AVAILABLE,
            specs = VehicleSpecs(
                seats = 2,
                engineCc = 125,
                rangeKm = 90,
                licence = LicenceKind.A1_OR_B_3_YEARS,
                minAge = 18,
                transmission = Transmission.AUTOMATIC,
                electric = true,
            ),
        ),
        bike("conor-sunday-vintage", "Conor Sunday Vintage City", 800, 1_100, electric = false),
        bike("peugeot-ec01-500", "Peugeot eC01 500Wh E-Bike", 2_300, 2_800, rangeKm = 90, batteryWh = 500),
        bike("fantic-living-city-630", "Fantic Living City 630Wh E-Bike", 2_700, 3_200, rangeKm = 110, batteryWh = 630),
        bike("fantic-xtf-15", "Fantic XTF 1.5 E-MTB", 3_400, 4_000, batteryWh = 630),
        bike("texas-wide-tyre", "Texas Wide-Tyre E-Bike", 3_600, 4_200, motorWatts = 250),
        car("fiat-500", "Fiat 500", 5_000, 6_500, 4, CarClass.COMPACT),
        car("fiat-panda", "Fiat Panda", 5_400, 7_000, 5, CarClass.COMPACT),
        car("fiat-500-cabrio", "Fiat 500 Cabrio", 9_200, 11_800, 4, CarClass.SUV_OR_CABRIO),
        car("peugeot-e-2008", "Peugeot e-2008 Electric", 8_500, 9_800, 5, CarClass.COMPACT, electric = true),
        car("citroen-e-mehari", "Citroën e-Mehari", 11_600, 14_500, 4, CarClass.SUV_OR_CABRIO, electric = true),
        car("jeep-wrangler-soft-top", "Jeep Wrangler Soft Top", 11_600, 16_800, 4, CarClass.SUV_OR_CABRIO),
        boat("dipol-d-400-alaska", "Dipol D-400 Alaska 15 hp", 19_000, 24_000, 4, 15, LicenceKind.TITULIN_OR_SKIPPER),
        boat("zodiac-pro-5m", "Zodiac Pro 5M 15 hp", 23_000, 29_500, 6, 15, LicenceKind.TITULIN_OR_SKIPPER),
        boat("monday-480-60", "Monday 480 60 hp", 30_000, 37_000, 6, 60, LicenceKind.NAVIGATION_OR_SKIPPER),
        boat("aqua-630-130", "Aqua 630 130 hp", 38_000, 53_000, 8, 130, LicenceKind.NAVIGATION_OR_SKIPPER),
        boat("catamaran-siloko", "Catamaran Siloko with skipper", 55_000, 75_000, 10, null, LicenceKind.SKIPPER_INCLUDED),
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

    private fun scooter(
        id: String,
        name: String,
        low: Int,
        high: Int,
        cc: Int,
        licence: LicenceKind,
        minAge: Int,
    ) = Vehicle(
        id = id,
        name = name,
        category = VehicleCategory.SCOOTER,
        lowDailyRateCents = low,
        highDailyRateCents = high,
        pickupPoints = landPickups,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(
            seats = 2,
            engineCc = cc,
            licence = licence,
            minAge = minAge,
            transmission = Transmission.AUTOMATIC,
        ),
    )

    private fun bike(
        id: String,
        name: String,
        low: Int,
        high: Int,
        rangeKm: Int? = null,
        batteryWh: Int? = null,
        motorWatts: Int? = null,
        electric: Boolean = true,
    ) = Vehicle(
        id = id,
        name = name,
        category = VehicleCategory.EBIKE,
        lowDailyRateCents = low,
        highDailyRateCents = high,
        pickupPoints = landPickups,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(
            seats = 1,
            rangeKm = rangeKm,
            batteryWh = batteryWh,
            motorWatts = motorWatts,
            licence = LicenceKind.NONE,
            electric = electric,
        ),
    )

    private fun car(
        id: String,
        name: String,
        low: Int,
        high: Int,
        seats: Int,
        carClass: CarClass,
        electric: Boolean = false,
    ) = Vehicle(
        id = id,
        name = name,
        category = VehicleCategory.CAR,
        lowDailyRateCents = low,
        highDailyRateCents = high,
        pickupPoints = landPickups,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(
            seats = seats,
            licence = LicenceKind.CAR_B,
            minAge = 21,
            transmission = if (electric) Transmission.AUTOMATIC else Transmission.MANUAL,
            electric = electric,
        ),
        carClass = carClass,
    )

    private fun boat(
        id: String,
        name: String,
        low: Int,
        high: Int,
        seats: Int,
        hp: Int?,
        licence: LicenceKind,
    ) = Vehicle(
        id = id,
        name = name,
        category = VehicleCategory.BOAT,
        lowDailyRateCents = low,
        highDailyRateCents = high,
        pickupPoints = boatPickups,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(
            seats = seats,
            horsepower = hp,
            licence = licence,
            boatHours = true,
        ),
    )

    private companion object {
        const val SIMULATED_LATENCY_MS = 250L
    }
}
