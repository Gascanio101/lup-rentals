package com.starter.template

import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.CarClass
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Season
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.model.VehicleSpecs
import com.starter.template.domain.pricing.RentalPricing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RentalPricingTest {

    private val vespa = Vehicle(
        id = "vespa",
        name = "Vespa Primavera 125",
        category = VehicleCategory.SCOOTER,
        lowDailyRateCents = 3_900,
        highDailyRateCents = 5_100,
        pickupPoints = setOf(PickupPoint.LA_SAVINA),
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(licence = LicenceKind.A1_OR_B_3_YEARS),
    )

    private val boat = vespa.copy(
        id = "rib",
        name = "Dipol",
        category = VehicleCategory.BOAT,
        lowDailyRateCents = 19_000,
        highDailyRateCents = 24_000,
        specs = VehicleSpecs(horsepower = 15, licence = LicenceKind.TITULIN_OR_SKIPPER),
    )

    private val cabrio = vespa.copy(
        id = "cabrio",
        name = "Fiat 500 Cabrio",
        category = VehicleCategory.CAR,
        lowDailyRateCents = 9_200,
        highDailyRateCents = 11_800,
        carClass = CarClass.SUV_OR_CABRIO,
        specs = VehicleSpecs(licence = LicenceKind.CAR_B),
    )

    private val highStart = LocalDate.of(2026, 7, 10)
    private val lowStart = LocalDate.of(2026, 6, 10)

    @Test
    fun `same-day range counts as one day`() {
        assertEquals(1, RentalPricing.daysBetween(highStart, highStart))
    }

    @Test
    fun `overnight stay counts calendar days`() {
        assertEquals(3, RentalPricing.daysBetween(highStart, highStart.plusDays(3)))
    }

    @Test
    fun `july and august are high season`() {
        assertEquals(Season.HIGH, RentalPricing.seasonOn(LocalDate.of(2026, 7, 1)))
        assertEquals(Season.HIGH, RentalPricing.seasonOn(LocalDate.of(2026, 8, 31)))
        assertEquals(Season.LOW, RentalPricing.seasonOn(LocalDate.of(2026, 6, 30)))
        assertEquals(Season.LOW, RentalPricing.seasonOn(LocalDate.of(2026, 9, 1)))
    }

    @Test
    fun `a stay that crosses july or september is mixed season`() {
        assertEquals(Season.MIXED, RentalPricing.seasonFor(LocalDate.of(2026, 6, 29), LocalDate.of(2026, 7, 2)))
        assertEquals(Season.MIXED, RentalPricing.seasonFor(LocalDate.of(2026, 8, 30), LocalDate.of(2026, 9, 2)))
        val mixed = RentalPricing.quote(vespa, LocalDate.of(2026, 6, 29), LocalDate.of(2026, 7, 2), emptySet())
        assertEquals(Season.MIXED, mixed.season)
        assertEquals(3_900 + 3_900 + 5_100, mixed.rentalCents)
    }

    @Test
    fun `quote uses high season daily rate`() {
        val quote = RentalPricing.quote(vespa, highStart, highStart.plusDays(2), emptySet())
        assertEquals(2, quote.days)
        assertEquals(10_200, quote.rentalCents)
        assertEquals(10_200, quote.totalCents)
        assertEquals(Season.HIGH, quote.season)
    }

    @Test
    fun `quote uses low season daily rate`() {
        val quote = RentalPricing.quote(vespa, lowStart, lowStart.plusDays(2), emptySet())
        assertEquals(7_800, quote.rentalCents)
        assertEquals(Season.LOW, quote.season)
    }

    @Test
    fun `scooter waiver is 15 euro for one day and 5 euro 20 per day after`() {
        val oneDay = RentalPricing.quote(vespa, highStart, highStart, setOf(RentalExtra.SCOOTER_EXCESS_WAIVER))
        assertEquals(1_500, oneDay.extrasCents)
        assertEquals(2_000, oneDay.depositCents)
        val twoDays = RentalPricing.quote(vespa, highStart, highStart.plusDays(2), setOf(RentalExtra.SCOOTER_EXCESS_WAIVER))
        assertEquals(1_040, twoDays.extrasCents)
    }

    @Test
    fun `scooter extras ignore boat-only add-ons`() {
        val quote = RentalPricing.quote(vespa, highStart, highStart.plusDays(1), setOf(RentalExtra.SKIPPER, RentalExtra.OUT_OF_HOURS))
        assertEquals(listOf(RentalExtra.OUT_OF_HOURS), quote.extras.map { it.extra })
        assertEquals(5_100 + 3_000, quote.totalCents)
    }

    @Test
    fun `boat extras include skipper and 15 hp fuel pack`() {
        assertTrue(RentalExtra.SKIPPER in RentalPricing.extrasFor(boat))
        assertTrue(RentalExtra.FLAT_FUEL in RentalPricing.extrasFor(boat))
        val quote = RentalPricing.quote(boat, highStart, highStart.plusDays(1), setOf(RentalExtra.SKIPPER))
        assertEquals(24_000 + 20_000, quote.totalCents)
    }

    @Test
    fun `cabrio waiver uses the suv daily rate`() {
        val quote = RentalPricing.quote(cabrio, lowStart, lowStart.plusDays(1), setOf(RentalExtra.CAR_EXCESS_WAIVER))
        assertEquals(1_400, quote.extrasCents)
        assertEquals(15_000, quote.depositCents)
    }

    @Test
    fun `rejects start dates in the past`() {
        assertFalse(RentalPricing.isValidRange(highStart.minusDays(1), highStart, today = highStart))
        assertTrue(RentalPricing.isValidRange(highStart, highStart.plusDays(1), today = highStart))
    }
}
