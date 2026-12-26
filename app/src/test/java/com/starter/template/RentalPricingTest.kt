package com.starter.template

import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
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
        dailyRateCents = 4_500,
        pickupPoint = PickupPoint.LA_SAVINA,
        availability = Availability.AVAILABLE,
        specs = VehicleSpecs(),
    )

    private val boat = vespa.copy(
        id = "rib",
        name = "RIB",
        category = VehicleCategory.BOAT,
        dailyRateCents = 18_000,
    )

    private val start = LocalDate.of(2026, 7, 10)

    @Test
    fun `same-day range counts as one day`() {
        assertEquals(1, RentalPricing.daysBetween(start, start))
    }

    @Test
    fun `overnight stay counts calendar days`() {
        assertEquals(3, RentalPricing.daysBetween(start, start.plusDays(3)))
    }

    @Test
    fun `quote multiplies daily rate by days`() {
        val quote = RentalPricing.quote(vespa, start, start.plusDays(2), emptySet())
        assertEquals(2, quote.days)
        assertEquals(9_000, quote.rentalCents)
        assertEquals(9_000, quote.totalCents)
    }

    @Test
    fun `quote adds extras for each day`() {
        val quote = RentalPricing.quote(
            vespa,
            start,
            start.plusDays(2),
            setOf(RentalExtra.EXTRA_HELMET, RentalExtra.FULL_INSURANCE),
        )
        assertEquals(2, quote.extras.size)
        assertEquals(1_000 + 2_400, quote.extrasCents)
        assertEquals(9_000 + 3_400, quote.totalCents)
    }

    @Test
    fun `scooter extras ignore boat-only add-ons`() {
        val quote = RentalPricing.quote(vespa, start, start.plusDays(1), setOf(RentalExtra.SKIPPER, RentalExtra.EXTRA_HELMET))
        assertEquals(listOf(RentalExtra.EXTRA_HELMET), quote.extras.map { it.extra })
    }

    @Test
    fun `boat extras include skipper`() {
        assertTrue(RentalExtra.SKIPPER in RentalPricing.extrasFor(VehicleCategory.BOAT))
        val quote = RentalPricing.quote(boat, start, start.plusDays(1), setOf(RentalExtra.SKIPPER))
        assertEquals(18_000 + 8_000, quote.totalCents)
    }

    @Test
    fun `rejects start dates in the past`() {
        assertFalse(RentalPricing.isValidRange(start.minusDays(1), start, today = start))
        assertTrue(RentalPricing.isValidRange(start, start.plusDays(1), today = start))
    }
}
