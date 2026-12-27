package com.starter.template

import com.starter.template.domain.booking.DateRangeSelection
import com.starter.template.domain.booking.DayRangeRole
import com.starter.template.domain.booking.RentalCalendar
import com.starter.template.domain.model.Season
import com.starter.template.domain.pricing.RentalPricing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class RentalCalendarTest {

    private val today = LocalDate.of(2026, 6, 10)

    @Test
    fun `first tap sets pickup and ignores past dates`() {
        val afterPast = RentalCalendar.tap(DateRangeSelection(), today.minusDays(1), today)
        assertEquals(DateRangeSelection(), afterPast)

        val afterPickup = RentalCalendar.tap(DateRangeSelection(), today.plusDays(2), today)
        assertEquals(today.plusDays(2), afterPickup.pickup)
        assertEquals(null, afterPickup.dropoff)
    }

    @Test
    fun `later tap sets drop-off and earlier tap resets pickup`() {
        val pickup = DateRangeSelection(pickup = today.plusDays(4))
        val range = RentalCalendar.tap(pickup, today.plusDays(7), today)
        assertEquals(today.plusDays(4), range.pickup)
        assertEquals(today.plusDays(7), range.dropoff)

        val reset = RentalCalendar.tap(pickup, today.plusDays(1), today)
        assertEquals(today.plusDays(1), reset.pickup)
        assertEquals(null, reset.dropoff)
    }

    @Test
    fun `tap after a complete range starts a fresh selection`() {
        val complete = DateRangeSelection(today.plusDays(1), today.plusDays(3))
        val next = RentalCalendar.tap(complete, today.plusDays(8), today)
        assertEquals(today.plusDays(8), next.pickup)
        assertEquals(null, next.dropoff)
    }

    @Test
    fun `drop-off is clamped to the maximum rental length`() {
        val pickup = DateRangeSelection(pickup = today)
        val range = RentalCalendar.tap(pickup, today.plusDays(30), today)
        assertEquals(today.plusDays(RentalPricing.MAX_DAYS.toLong()), range.dropoff)
    }

    @Test
    fun `range roles cover start middle and end`() {
        val selection = DateRangeSelection(today, today.plusDays(3))
        assertEquals(DayRangeRole.START, RentalCalendar.role(today, selection))
        assertEquals(DayRangeRole.MIDDLE, RentalCalendar.role(today.plusDays(1), selection))
        assertEquals(DayRangeRole.END, RentalCalendar.role(today.plusDays(3), selection))
        assertEquals(DayRangeRole.NONE, RentalCalendar.role(today.plusDays(4), selection))
    }

    @Test
    fun `before a complete range the calendar shows the current and next month`() {
        val months = RentalCalendar.visibleMonths(
            today = today,
            browseStart = YearMonth.from(today),
            selection = DateRangeSelection(),
            expanded = false,
        )
        assertEquals(listOf(YearMonth.of(2026, 6), YearMonth.of(2026, 7)), months.months)
        assertTrue(months.browsing)
        assertEquals(0, months.hiddenBetween)
    }

    @Test
    fun `a range inside one month collapses to that month`() {
        val selection = DateRangeSelection(LocalDate.of(2026, 7, 4), LocalDate.of(2026, 7, 10))
        val months = RentalCalendar.visibleMonths(today, YearMonth.from(today), selection, expanded = false)
        assertEquals(listOf(YearMonth.of(2026, 7)), months.months)
        assertFalse(months.browsing)
        assertEquals(0, months.hiddenBetween)
    }

    @Test
    fun `a range across two months shows both affected months`() {
        val selection = DateRangeSelection(LocalDate.of(2026, 6, 28), LocalDate.of(2026, 7, 3))
        val months = RentalCalendar.visibleMonths(today, YearMonth.from(today), selection, expanded = false)
        assertEquals(listOf(YearMonth.of(2026, 6), YearMonth.of(2026, 7)), months.months)
        assertEquals(0, months.hiddenBetween)
        assertFalse(months.browsing)
    }

    @Test
    fun `a range across three or more months shows pickup and drop-off with a gap note`() {
        val selection = DateRangeSelection(LocalDate.of(2026, 6, 20), LocalDate.of(2026, 8, 2))
        val months = RentalCalendar.visibleMonths(today, YearMonth.from(today), selection, expanded = false)
        assertEquals(listOf(YearMonth.of(2026, 6), YearMonth.of(2026, 8)), months.months)
        assertEquals(1, months.hiddenBetween)
        assertEquals(3, RentalCalendar.monthsSpanned(selection.pickup!!, selection.dropoff!!))
    }

    @Test
    fun `show more months returns to the two-month browser`() {
        val selection = DateRangeSelection(LocalDate.of(2026, 7, 4), LocalDate.of(2026, 7, 10))
        val months = RentalCalendar.visibleMonths(
            today = today,
            browseStart = YearMonth.of(2026, 7),
            selection = selection,
            expanded = true,
        )
        assertEquals(listOf(YearMonth.of(2026, 7), YearMonth.of(2026, 8)), months.months)
        assertTrue(months.browsing)
    }

    @Test
    fun `clampBrowseStart rejects past months and months beyond plus eleven`() {
        val current = YearMonth.from(today)
        assertEquals(current, RentalCalendar.clampBrowseStart(current.minusMonths(1), today))
        assertEquals(current, RentalCalendar.clampBrowseStart(YearMonth.of(2026, 5), today))
        assertEquals(current, RentalCalendar.clampBrowseStart(current, today))

        val last = current.plusMonths((RentalCalendar.BROWSE_MONTHS_AHEAD - 1).toLong())
        assertEquals(last, RentalCalendar.clampBrowseStart(last, today))
        assertEquals(last, RentalCalendar.clampBrowseStart(last.plusMonths(1), today))
        assertEquals(YearMonth.of(2027, 5), last)
    }

    @Test
    fun `clampBrowseStart accepts December to January rollover`() {
        val december = LocalDate.of(2026, 12, 27)
        assertEquals(
            YearMonth.of(2027, 1),
            RentalCalendar.clampBrowseStart(YearMonth.of(2027, 1), december),
        )
        assertEquals(
            YearMonth.of(2026, 12),
            RentalCalendar.clampBrowseStart(YearMonth.of(2026, 11), december),
        )
        assertEquals(
            YearMonth.of(2027, 11),
            RentalCalendar.clampBrowseStart(YearMonth.of(2027, 12), december),
        )
    }

    @Test
    fun `canBrowsePrevious is false on the current month`() {
        val current = YearMonth.from(today)
        assertFalse(RentalCalendar.canBrowsePrevious(current, today))
        assertFalse(RentalCalendar.canBrowsePrevious(current.minusMonths(1), today))
        assertTrue(RentalCalendar.canBrowsePrevious(current.plusMonths(1), today))
    }

    @Test
    fun `canBrowseNext is false on the last month`() {
        val current = YearMonth.from(today)
        val last = current.plusMonths((RentalCalendar.BROWSE_MONTHS_AHEAD - 1).toLong())
        assertTrue(RentalCalendar.canBrowseNext(current, today))
        assertTrue(RentalCalendar.canBrowseNext(last.minusMonths(1), today))
        assertFalse(RentalCalendar.canBrowseNext(last, today))
        assertFalse(RentalCalendar.canBrowseNext(last.plusMonths(1), today))
    }

    @Test
    fun `season is low high or mixed from the selected dates`() {
        assertEquals(Season.LOW, RentalPricing.seasonFor(LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 14)))
        assertEquals(Season.HIGH, RentalPricing.seasonFor(LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 14)))
        assertEquals(Season.MIXED, RentalPricing.seasonFor(LocalDate.of(2026, 6, 28), LocalDate.of(2026, 7, 3)))
        assertEquals(Season.MIXED, RentalPricing.seasonFor(LocalDate.of(2026, 8, 30), LocalDate.of(2026, 9, 2)))
        assertEquals(Season.LOW, RentalPricing.seasonFor(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 4)))
    }
}
