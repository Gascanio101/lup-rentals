package com.starter.template.feature.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starter.template.R
import com.starter.template.domain.booking.DateRangeSelection
import com.starter.template.domain.booking.DayRangeRole
import com.starter.template.domain.booking.RentalCalendar
import com.starter.template.domain.model.Season
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.currentLocale
import com.starter.template.ui.formatDate
import com.starter.template.ui.labelRes
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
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
    val locale = currentLocale()
    val currentMonth = YearMonth.from(today)

    var monthKey by rememberSaveable {
        mutableStateOf(
            RentalCalendar.clampBrowseStart(
                YearMonth.from(selection.pickup ?: today),
                today,
            ).toString(),
        )
    }
    var menuOpen by rememberSaveable { mutableStateOf(false) }

    val displayed = RentalCalendar.clampBrowseStart(
        runCatching { YearMonth.parse(monthKey) }.getOrDefault(currentMonth),
        today,
    )
    val canGoPrevious = RentalCalendar.canBrowsePrevious(displayed, today)
    val canGoNext = RentalCalendar.canBrowseNext(displayed, today)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shape.card,
        color = AppTheme.color.surface,
        contentColor = AppTheme.color.onSurface,
        border = BorderStroke(1.dp, AppTheme.color.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 10.dp,
                    bottom = 10.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MonthHeader(
                month = displayed,
                canGoPrevious = canGoPrevious,
                canGoNext = canGoNext,
                onPrevious = {
                    monthKey = RentalCalendar.clampBrowseStart(
                        displayed.minusMonths(1),
                        today,
                    ).toString()
                },
                onNext = {
                    monthKey = RentalCalendar.clampBrowseStart(
                        displayed.plusMonths(1),
                        today,
                    ).toString()
                },
                menuOpen = menuOpen,
                onMenuOpenChange = { menuOpen = it },
                onMonthSelected = { picked ->
                    monthKey = RentalCalendar.clampBrowseStart(picked, today).toString()
                    menuOpen = false
                },
                months = (0 until RentalCalendar.BROWSE_MONTHS_AHEAD).map {
                    currentMonth.plusMonths(it.toLong())
                },
            )

            WeekdayRow(locale = locale)

            MonthGrid(
                month = displayed,
                today = today,
                selection = selection,
                onDateTap = onDateTap,
            )

            HorizontalDivider(color = AppTheme.color.outline, thickness = 1.dp)

            DateCardFooter(
                selection = selection,
                days = days,
                season = season,
                locale = locale,
                onChange = {
                    monthKey = currentMonth.toString()
                    menuOpen = false
                    onClearDates()
                },
            )
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    months: List<YearMonth>,
) {
    val locale = currentLocale()
    val title = monthLabel(month, locale)
    val selectMonthLabel = stringResource(R.string.calendar_select_month)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArrowButton(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.calendar_prev_month),
            enabled = canGoPrevious,
            onClick = onPrevious,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(AppTheme.shape.button)
                    .semantics { contentDescription = selectMonthLabel }
                    .clickable(
                        role = Role.Button,
                        onClickLabel = selectMonthLabel,
                        onClick = { onMenuOpenChange(!menuOpen) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = AppTheme.typography.label.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = AppTheme.color.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = AppTheme.color.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { onMenuOpenChange(false) },
            ) {
                months.forEach { candidate ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = monthLabel(candidate, locale),
                                style = AppTheme.typography.label,
                                color = if (candidate == month) {
                                    AppTheme.color.onSurface
                                } else {
                                    AppTheme.color.onSurfaceVariant
                                },
                            )
                        },
                        modifier = if (candidate == month) {
                            Modifier.background(AppTheme.color.primaryContainer)
                        } else {
                            Modifier
                        },
                        onClick = { onMonthSelected(candidate) },
                    )
                }
            }
        }

        ArrowButton(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.calendar_next_month),
            enabled = canGoNext,
            onClick = onNext,
        )
    }
}

private fun monthLabel(month: YearMonth, locale: Locale): String =
    month.month.getDisplayName(TextStyle.FULL, locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() } +
        " " + month.year

@Composable
private fun ArrowButton(
    imageVector: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(AppTheme.shape.button)
            .semantics { if (!enabled) disabled() }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (enabled) {
                AppTheme.color.onSurface
            } else {
                AppTheme.color.onSurfaceVariant.copy(alpha = 0.38f)
            },
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun WeekdayRow(locale: Locale) {
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(7) { offset ->
            val day = firstDay.plus(offset.toLong())
            Text(
                text = day.getDisplayName(TextStyle.NARROW, locale),
                style = AppTheme.typography.caption,
                color = AppTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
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
    val rows = (leading + daysInMonth + 6) / 7

    Column(modifier = Modifier.fillMaxWidth()) {
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val index = row * 7 + column
                    val dayNumber = index - leading + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = month.atDay(dayNumber)
                        DayCell(
                            date = date,
                            today = today,
                            role = RentalCalendar.role(
                                date = date,
                                selection = selection,
                            ),
                            onDateTap = onDateTap,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f))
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
    val isCap = role == DayRangeRole.START ||
        role == DayRangeRole.END ||
        role == DayRangeRole.START_END
    val inRange = role != DayRangeRole.NONE
    val description = formatDate(date)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .semantics {
                selected = inRange
                if (!enabled) disabled()
                contentDescription = description
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = { onDateTap(date) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (inRange && role != DayRangeRole.START_END) {
            val bandModifier = when (role) {
                DayRangeRole.START -> Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.5f)
                DayRangeRole.END -> Modifier.align(Alignment.CenterStart).fillMaxWidth(0.5f)
                else -> Modifier.fillMaxWidth()
            }
            Box(
                modifier = bandModifier
                    .height(30.dp)
                    .background(AppTheme.color.primaryContainer),
            )
        }

        if (isCap) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(AppTheme.color.primary),
            )
        } else if (enabled && date == today) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .border(1.dp, AppTheme.color.primary, CircleShape),
            )
        }

        Text(
            text = date.dayOfMonth.toString(),
            style = AppTheme.typography.priceSmall,
            color = when {
                isCap -> AppTheme.color.onPrimary
                !enabled -> AppTheme.color.onSurfaceVariant.copy(alpha = 0.38f)
                inRange -> AppTheme.color.onPrimaryContainer
                else -> AppTheme.color.onSurface
            },
            maxLines = 1,
        )
    }
}

@Composable
private fun DateCardFooter(
    selection: DateRangeSelection,
    days: Int,
    season: Season?,
    locale: Locale,
    onChange: () -> Unit,
) {
    val pickup = selection.pickup
    val dropoff = selection.dropoff
    val changeLabel = stringResource(R.string.calendar_change_dates)
    val daysLabel = pluralStringResource(R.plurals.detail_days, days, days)
    val seasonLabel = season?.let { stringResource(it.labelRes()) }
    val rangeLabel = when {
        pickup != null && dropoff != null -> stringResource(
            R.string.pass_dates,
            compactDate(pickup, dropoff, locale),
            compactDate(dropoff, pickup, locale),
        )
        pickup != null -> stringResource(
            R.string.calendar_pickup_selected,
            formatDate(pickup),
        )
        else -> stringResource(R.string.calendar_tap_prompt)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = rangeLabel,
            style = AppTheme.typography.label,
            color = if (pickup != null) AppTheme.color.onSurface else AppTheme.color.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (pickup != null) Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when {
                    dropoff == null -> stringResource(R.string.calendar_tap_dropoff)
                    seasonLabel != null -> "$daysLabel · $seasonLabel"
                    else -> daysLabel
                },
                style = AppTheme.typography.caption,
                color = AppTheme.color.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = changeLabel,
                style = AppTheme.typography.label,
                color = AppTheme.color.primary,
                maxLines = 1,
                modifier = Modifier
                    .clip(AppTheme.shape.button)
                    .semantics { contentDescription = changeLabel }
                    .clickable(
                        role = Role.Button,
                        onClickLabel = changeLabel,
                        onClick = onChange,
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

private fun compactDate(
    date: LocalDate,
    other: LocalDate,
    locale: Locale,
): String {
    val pattern = if (date.year != other.year) "d MMM yyyy" else "d MMM"
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}
