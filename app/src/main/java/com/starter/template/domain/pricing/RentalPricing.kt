package com.starter.template.domain.pricing

import com.starter.template.domain.model.ExtraCharge
import com.starter.template.domain.model.PriceBreakdown
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Daily rental pricing. A stay from Monday to Tuesday is one day; same-day returns still count
 * as one day so a pickup always has a charge.
 */
object RentalPricing {

    const val MIN_DAYS = 1
    const val MAX_DAYS = 14

    fun daysBetween(start: LocalDate, end: LocalDate): Int {
        val raw = ChronoUnit.DAYS.between(start, end).toInt()
        return raw.coerceAtLeast(MIN_DAYS)
    }

    fun extrasFor(category: VehicleCategory): List<RentalExtra> = when (category) {
        VehicleCategory.SCOOTER, VehicleCategory.EBIKE ->
            listOf(RentalExtra.EXTRA_HELMET, RentalExtra.FULL_INSURANCE)
        VehicleCategory.CAR ->
            listOf(RentalExtra.FULL_INSURANCE, RentalExtra.CHILD_SEAT)
        VehicleCategory.BOAT ->
            listOf(RentalExtra.FULL_INSURANCE, RentalExtra.SNORKEL_PACK, RentalExtra.SKIPPER)
    }

    fun extraDailyRateCents(extra: RentalExtra): Int = when (extra) {
        RentalExtra.EXTRA_HELMET -> 500
        RentalExtra.FULL_INSURANCE -> 1_200
        RentalExtra.CHILD_SEAT -> 600
        RentalExtra.SNORKEL_PACK -> 800
        RentalExtra.SKIPPER -> 8_000
    }

    fun quote(
        vehicle: Vehicle,
        start: LocalDate,
        end: LocalDate,
        extras: Collection<RentalExtra>,
    ): PriceBreakdown {
        val days = daysBetween(start, end).coerceAtMost(MAX_DAYS)
        val allowed = extrasFor(vehicle.category).toSet()
        val selected = extras.filter { it in allowed }.distinct()
        val extraCharges = selected.map { extra ->
            val daily = extraDailyRateCents(extra)
            ExtraCharge(extra = extra, dailyRateCents = daily, totalCents = daily * days)
        }
        val rentalCents = vehicle.dailyRateCents * days
        val extrasCents = extraCharges.sumOf { it.totalCents }
        return PriceBreakdown(
            days = days,
            dailyRateCents = vehicle.dailyRateCents,
            rentalCents = rentalCents,
            extras = extraCharges,
            extrasCents = extrasCents,
            totalCents = rentalCents + extrasCents,
        )
    }

    fun isValidRange(start: LocalDate, end: LocalDate, today: LocalDate): Boolean {
        if (start.isBefore(today)) return false
        if (end.isBefore(start)) return false
        val days = daysBetween(start, end)
        return days in MIN_DAYS..MAX_DAYS
    }
}
