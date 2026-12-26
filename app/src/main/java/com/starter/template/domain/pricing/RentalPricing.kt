package com.starter.template.domain.pricing

import com.starter.template.domain.model.CarClass
import com.starter.template.domain.model.ExtraCharge
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PriceBreakdown
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Season
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import java.time.LocalDate
import java.time.Month
import java.time.temporal.ChronoUnit

/**
 * Daily rental pricing. A stay from Monday to Tuesday is one day; same-day returns still count
 * as one day so a pickup always has a charge. High season is 1 July through 31 August.
 */
object RentalPricing {

    const val MIN_DAYS = 1
    const val MAX_DAYS = 14

    fun daysBetween(start: LocalDate, end: LocalDate): Int {
        val raw = ChronoUnit.DAYS.between(start, end).toInt()
        return raw.coerceAtLeast(MIN_DAYS)
    }

    fun rentalDates(start: LocalDate, end: LocalDate): List<LocalDate> {
        val days = daysBetween(start, end).coerceAtMost(MAX_DAYS)
        return (0 until days).map { start.plusDays(it.toLong()) }
    }

    fun seasonOn(date: LocalDate): Season =
        if (date.month == Month.JULY || date.month == Month.AUGUST) Season.HIGH else Season.LOW

    fun seasonFor(start: LocalDate, end: LocalDate): Season {
        val seasons = rentalDates(start, end).map(::seasonOn).toSet()
        return when {
            seasons.size > 1 -> Season.MIXED
            Season.HIGH in seasons -> Season.HIGH
            else -> Season.LOW
        }
    }

    fun extrasFor(vehicle: Vehicle): List<RentalExtra> = when (vehicle.category) {
        VehicleCategory.SCOOTER -> listOf(RentalExtra.SCOOTER_EXCESS_WAIVER, RentalExtra.OUT_OF_HOURS)
        VehicleCategory.EBIKE -> listOf(RentalExtra.CHILD_SEAT, RentalExtra.HOTEL_DELIVERY)
        VehicleCategory.CAR -> listOf(
            RentalExtra.CAR_EXCESS_WAIVER,
            RentalExtra.CHILD_SEAT,
            RentalExtra.ADDITIONAL_DRIVER,
            RentalExtra.YOUNG_DRIVER,
            RentalExtra.OUT_OF_HOURS,
        )
        VehicleCategory.BOAT -> buildList {
            if (vehicle.specs.licence != LicenceKind.SKIPPER_INCLUDED) add(RentalExtra.SKIPPER)
            if ((vehicle.specs.horsepower ?: 0) <= 15) add(RentalExtra.FLAT_FUEL)
            add(RentalExtra.SNORKEL_COOLER)
        }
    }

    fun extraTotalCents(vehicle: Vehicle, extra: RentalExtra, days: Int): Int = when (extra) {
        RentalExtra.SCOOTER_EXCESS_WAIVER -> if (days <= 1) 1_500 else 520 * days
        RentalExtra.OUT_OF_HOURS -> 3_000
        RentalExtra.CHILD_SEAT -> 400 * days
        RentalExtra.HOTEL_DELIVERY -> 1_000
        RentalExtra.CAR_EXCESS_WAIVER -> {
            val daily = if (vehicle.carClass == CarClass.SUV_OR_CABRIO) 1_400 else 1_200
            daily * days
        }
        RentalExtra.ADDITIONAL_DRIVER -> 350 * days
        RentalExtra.YOUNG_DRIVER -> 300 * days
        RentalExtra.SKIPPER -> 20_000 * days
        RentalExtra.FLAT_FUEL -> 3_500
        RentalExtra.SNORKEL_COOLER -> 1_500
    }

    fun extraDailyRateCents(vehicle: Vehicle, extra: RentalExtra, days: Int): Int {
        val total = extraTotalCents(vehicle, extra, days)
        return if (days <= 0) total else total / days
    }

    fun depositCents(vehicle: Vehicle, extras: Collection<RentalExtra>): Int {
        val waiver = RentalExtra.SCOOTER_EXCESS_WAIVER in extras || RentalExtra.CAR_EXCESS_WAIVER in extras
        return when (vehicle.category) {
            VehicleCategory.SCOOTER -> if (waiver) 2_000 else 30_000
            VehicleCategory.EBIKE -> 15_000
            VehicleCategory.CAR -> if (waiver) 15_000 else 80_000
            VehicleCategory.BOAT -> 50_000
        }
    }

    fun quote(
        vehicle: Vehicle,
        start: LocalDate,
        end: LocalDate,
        extras: Collection<RentalExtra>,
    ): PriceBreakdown {
        val dates = rentalDates(start, end)
        val days = dates.size
        val rentalCents = dates.sumOf { date ->
            if (seasonOn(date) == Season.HIGH) vehicle.highDailyRateCents else vehicle.lowDailyRateCents
        }
        val allowed = extrasFor(vehicle).toSet()
        val selected = extras.filter { it in allowed }.distinct()
        val extraCharges = selected.map { extra ->
            val total = extraTotalCents(vehicle, extra, days)
            ExtraCharge(
                extra = extra,
                dailyRateCents = extraDailyRateCents(vehicle, extra, days),
                totalCents = total,
            )
        }
        val extrasCents = extraCharges.sumOf { it.totalCents }
        val season = seasonFor(start, end)
        val displayDaily = if (days == 0) vehicle.lowDailyRateCents else rentalCents / days
        return PriceBreakdown(
            days = days,
            dailyRateCents = displayDaily,
            rentalCents = rentalCents,
            extras = extraCharges,
            extrasCents = extrasCents,
            totalCents = rentalCents + extrasCents,
            season = season,
            depositCents = depositCents(vehicle, selected),
        )
    }

    fun isValidRange(start: LocalDate, end: LocalDate, today: LocalDate): Boolean {
        if (start.isBefore(today)) return false
        if (end.isBefore(start)) return false
        val days = daysBetween(start, end)
        return days in MIN_DAYS..MAX_DAYS
    }
}
