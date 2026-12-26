package com.starter.template.domain.booking

import com.starter.template.domain.pricing.RentalPricing
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Pickup / drop-off pair while the guest is choosing dates. */
data class DateRangeSelection(
    val pickup: LocalDate? = null,
    val dropoff: LocalDate? = null,
) {
    val isComplete: Boolean get() = pickup != null && dropoff != null
}

enum class DayRangeRole { NONE, START, END, START_END, MIDDLE }

data class CalendarMonths(
    val months: List<YearMonth>,
    val hiddenBetween: Int,
    val browsing: Boolean,
)

/**
 * Calendar range rules for Step 1. Past days are ignored. A later tap after pickup sets
 * drop-off (clamped to [RentalPricing.MAX_DAYS]). An earlier tap moves pickup. A tap after a
 * complete range starts a fresh selection.
 */
object RentalCalendar {

    const val BROWSE_MONTHS_AHEAD = 12

    fun tap(
        current: DateRangeSelection,
        date: LocalDate,
        today: LocalDate,
    ): DateRangeSelection {
        if (date.isBefore(today)) return current
        val pickup = current.pickup
        val dropoff = current.dropoff
        if (pickup == null || dropoff != null) {
            return DateRangeSelection(pickup = date, dropoff = null)
        }
        if (date.isBefore(pickup)) {
            return DateRangeSelection(pickup = date, dropoff = null)
        }
        val maxDropoff = pickup.plusDays(RentalPricing.MAX_DAYS.toLong())
        val safeDropoff = if (date.isAfter(maxDropoff)) maxDropoff else date
        return DateRangeSelection(pickup = pickup, dropoff = safeDropoff)
    }

    fun role(date: LocalDate, selection: DateRangeSelection): DayRangeRole {
        val pickup = selection.pickup ?: return DayRangeRole.NONE
        val dropoff = selection.dropoff
        if (dropoff == null) {
            return if (date == pickup) DayRangeRole.START_END else DayRangeRole.NONE
        }
        return when {
            date == pickup && date == dropoff -> DayRangeRole.START_END
            date == pickup -> DayRangeRole.START
            date == dropoff -> DayRangeRole.END
            date.isAfter(pickup) && date.isBefore(dropoff) -> DayRangeRole.MIDDLE
            else -> DayRangeRole.NONE
        }
    }

    fun monthsSpanned(pickup: LocalDate, dropoff: LocalDate): Int {
        val start = YearMonth.from(pickup)
        val end = YearMonth.from(dropoff)
        return ChronoUnit.MONTHS.between(start, end).toInt() + 1
    }

    fun visibleMonths(
        today: LocalDate,
        browseStart: YearMonth,
        selection: DateRangeSelection,
        expanded: Boolean,
    ): CalendarMonths {
        val current = YearMonth.from(today)
        val safeBrowse = when {
            browseStart.isBefore(current) -> current
            browseStart.isAfter(current.plusMonths((BROWSE_MONTHS_AHEAD - 1).toLong())) ->
                current.plusMonths((BROWSE_MONTHS_AHEAD - 1).toLong())
            else -> browseStart
        }
        if (!selection.isComplete || expanded) {
            return CalendarMonths(
                months = listOf(safeBrowse, safeBrowse.plusMonths(1)),
                hiddenBetween = 0,
                browsing = true,
            )
        }
        val pickupMonth = YearMonth.from(selection.pickup!!)
        val dropoffMonth = YearMonth.from(selection.dropoff!!)
        val span = monthsSpanned(selection.pickup, selection.dropoff)
        return when {
            span <= 1 -> CalendarMonths(listOf(pickupMonth), hiddenBetween = 0, browsing = false)
            span == 2 -> CalendarMonths(
                months = listOf(pickupMonth, dropoffMonth),
                hiddenBetween = 0,
                browsing = false,
            )
            else -> CalendarMonths(
                months = listOf(pickupMonth, dropoffMonth),
                hiddenBetween = span - 2,
                browsing = false,
            )
        }
    }

    fun clampBrowseStart(browseStart: YearMonth, today: LocalDate): YearMonth {
        val current = YearMonth.from(today)
        val last = current.plusMonths((BROWSE_MONTHS_AHEAD - 1).toLong())
        return when {
            browseStart.isBefore(current) -> current
            browseStart.isAfter(last) -> last
            else -> browseStart
        }
    }

    fun canBrowsePrevious(browseStart: YearMonth, today: LocalDate): Boolean =
        clampBrowseStart(browseStart, today).isAfter(YearMonth.from(today))

    fun canBrowseNext(browseStart: YearMonth, today: LocalDate): Boolean {
        val last = YearMonth.from(today).plusMonths((BROWSE_MONTHS_AHEAD - 1).toLong())
        return clampBrowseStart(browseStart, today).isBefore(last)
    }
}
