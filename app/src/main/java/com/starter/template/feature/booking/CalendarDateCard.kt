package com.starter.template.feature.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.starter.template.R
import com.starter.template.domain.booking.DateRangeSelection
import com.starter.template.domain.booking.DayRangeRole
import com.starter.template.domain.booking.RentalCalendar
import com.starter.template.domain.model.Season
import com.starter.template.styles.components.HairlineCard
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.currentLocale
import com.starter.template.ui.formatDate
import com.starter.template.ui.labelRes
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun CalendarDateCard(
    today: LocalDate,
    selection: DateRangeSelection,
    days: Int,
    season: Season?,
    onDateTap: (LocalDate) -> Unit,
    onClearDates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var browseStart by remember { mutableStateOf(YearMonth.from(today)) }
    LaunchedEffect(selection.pickup, selection.dropoff) {
        if (selection.isComplete) {
            expanded = false
            browseStart = YearMonth.from(selection.pickup ?: today)
        }
    }
    val months = RentalCalendar.visibleMonths(today, browseStart, selection, expanded)
    val locale = currentLocale()

    HairlineCard(modifier = modifier) {
        Text(
            stringResource(R.string.booking_dates_label),
            style = AppTheme.typography.caption,
            color = AppTheme.color.onSurfaceVariant,
        )
        months.months.forEachIndexed { index, month ->
            if (index == 1 && months.hiddenBetween > 0) {
                Text(
                    pluralStringResource(
                        R.plurals.calendar_months_between,
                        months.hiddenBetween,
                        months.hiddenBetween,
                    ),
                    style = AppTheme.typography.caption,
                    color = AppTheme.color.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            MonthHeader(
                month = month,
                showArrows = months.browsing && index == 0,
                canGoPrevious = RentalCalendar.canBrowsePrevious(browseStart, today),
                canGoNext = RentalCalendar.canBrowseNext(browseStart, today),
                onPrevious = {
                    browseStart = RentalCalendar.clampBrowseStart(browseStart.minusMonths(1), today)
                },
                onNext = {
                    browseStart = RentalCalendar.clampBrowseStart(browseStart.plusMonths(1), today)
                },
            )
            WeekdayRow(locale)
            MonthGrid(
                month = month,
                today = today,
                selection = selection,
                onDateTap = onDateTap,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selection.isComplete && !expanded) {
                TextButton(
                    onClick = {
                        expanded = true
                        browseStart = YearMonth.from(selection.pickup ?: today)
                    },
                ) {
                    Text(stringResource(R.string.calendar_show_more_months))
                }
            } else if (expanded && selection.isComplete) {
                TextButton(onClick = { expanded = false }) {
                    Text(stringResource(R.string.calendar_show_selected_months))
                }
            } else {
                Spacer(Modifier)
            }
            if (selection.pickup != null) {
                TextButton(
                    onClick = {
                        expanded = false
                        browseStart = YearMonth.from(today)
                        onClearDates()
                    },
                ) {
                    Text(stringResource(R.string.calendar_change_dates))
                }
            }
        }
        HorizontalDivider(color = AppTheme.color.outline)
        DateCardFooter(selection = selection, days = days, season = season)
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    showArrows: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val locale = currentLocale()
    val title = month.month.getDisplayName(TextStyle.FULL, locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() } +
        " " + month.year
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showArrows) {
            IconButton(onClick = onPrevious, enabled = canGoPrevious) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.calendar_prev_month),
                    tint = if (canGoPrevious) AppTheme.color.onSurface else AppTheme.color.onSurfaceVariant,
                )
            }
        }
        Text(
            title,
            style = AppTheme.typography.title,
            color = AppTheme.color.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = if (showArrows) TextAlign.Center else TextAlign.Start,
        )
        if (showArrows) {
            IconButton(onClick = onNext, enabled = canGoNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.calendar_next_month),
                    tint = if (canGoNext) AppTheme.color.onSurface else AppTheme.color.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeekdayRow(locale: Locale) {
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    Row(Modifier.fillMaxWidth()) {
        (0 until 7).forEach { offset ->
            val day = firstDay.plus(offset.toLong())
            Text(
                day.getDisplayName(TextStyle.NARROW, locale),
                style = AppTheme.typography.caption,
                color = AppTheme.color.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    selection: DateRangeSelection,
    onDateTap: (LocalDate) -> Unit,
) {
    val locale = currentLocale()
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    val firstOfMonth = month.atDay(1)
    val leading = ((firstOfMonth.dayOfWeek.value - firstDay.value) + 7) % 7
    val daysInMonth = month.lengthOfMonth()
    val cells = leading + daysInMonth
    val rows = (cells + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val index = row * 7 + column
                    val dayNumber = index - leading + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = month.atDay(dayNumber)
                        DayCell(
                            date = date,
                            today = today,
                            role = RentalCalendar.role(date, selection),
                            onDateTap = onDateTap,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    today: LocalDate,
    role: DayRangeRole,
    onDateTap: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !date.isBefore(today)
    val inRange = role != DayRangeRole.NONE
    val isCap = role == DayRangeRole.START || role == DayRangeRole.END || role == DayRangeRole.START_END
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .then(
                if (enabled) {
                    Modifier.clickable(role = Role.Button) { onDateTap(date) }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (inRange && role != DayRangeRole.START_END) {
            val trackModifier = when (role) {
                DayRangeRole.START -> Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.5f)
                DayRangeRole.END -> Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.5f)
                else -> Modifier.fillMaxWidth()
            }
            Box(
                modifier = trackModifier
                    .fillMaxHeight(0.72f)
                    .background(AppTheme.color.primaryContainer),
            )
        }
        if (isCap) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppTheme.spacing.small)
                    .clip(CircleShape)
                    .background(AppTheme.color.primary),
            )
        }
        Text(
            text = date.dayOfMonth.toString(),
            style = AppTheme.typography.priceSmall,
            color = when {
                isCap -> AppTheme.color.onPrimary
                !enabled -> AppTheme.color.onSurfaceVariant
                inRange -> AppTheme.color.onPrimaryContainer
                else -> AppTheme.color.onSurface
            },
        )
    }
}

@Composable
private fun DateCardFooter(
    selection: DateRangeSelection,
    days: Int,
    season: Season?,
) {
    val pickup = selection.pickup
    val dropoff = selection.dropoff
    when {
        pickup != null && dropoff != null && season != null -> {
            Text(
                stringResource(R.string.pass_dates, formatDate(pickup), formatDate(dropoff)),
                style = AppTheme.typography.title,
                color = AppTheme.color.onSurface,
            )
            Text(
                pluralStringResource(R.plurals.detail_days, days, days),
                style = AppTheme.typography.priceSmall,
                color = AppTheme.color.onSurface,
            )
            Text(
                stringResource(season.labelRes()),
                style = AppTheme.typography.label,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
        pickup != null -> {
            Text(
                stringResource(R.string.calendar_pickup_selected, formatDate(pickup)),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurface,
            )
            Text(
                stringResource(R.string.calendar_tap_dropoff),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
        else -> {
            Text(
                stringResource(R.string.calendar_tap_prompt),
                style = AppTheme.typography.body,
                color = AppTheme.color.onSurfaceVariant,
            )
        }
    }
}
