package com.starter.template.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.starter.template.R
import com.starter.template.domain.model.AppLanguage
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Transmission
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.styles.components.BadgeTone
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@StringRes
fun VehicleCategory.labelRes(): Int = when (this) {
    VehicleCategory.SCOOTER -> R.string.category_scooter
    VehicleCategory.EBIKE -> R.string.category_ebike
    VehicleCategory.CAR -> R.string.category_car
    VehicleCategory.BOAT -> R.string.category_boat
}

@StringRes
fun PickupPoint.labelRes(): Int = when (this) {
    PickupPoint.LA_SAVINA -> R.string.pickup_la_savina
    PickupPoint.ES_PUJOLS -> R.string.pickup_es_pujols
    PickupPoint.SANT_FRANCESC -> R.string.pickup_sant_francesc
}

@StringRes
fun Availability.labelRes(): Int = when (this) {
    Availability.AVAILABLE -> R.string.availability_available
    Availability.LIMITED -> R.string.availability_limited
    Availability.UNAVAILABLE -> R.string.availability_unavailable
}

fun Availability.tone(): BadgeTone = when (this) {
    Availability.AVAILABLE -> BadgeTone.Positive
    Availability.LIMITED -> BadgeTone.Warning
    Availability.UNAVAILABLE -> BadgeTone.Danger
}

@StringRes
fun BookingStatus.labelRes(): Int = when (this) {
    BookingStatus.CONFIRMED -> R.string.status_confirmed
    BookingStatus.PICKED_UP -> R.string.status_picked_up
    BookingStatus.RETURNED -> R.string.status_returned
}

fun BookingStatus.tone(): BadgeTone = when (this) {
    BookingStatus.CONFIRMED -> BadgeTone.Positive
    BookingStatus.PICKED_UP -> BadgeTone.Warning
    BookingStatus.RETURNED -> BadgeTone.Neutral
}

@StringRes
fun RentalExtra.labelRes(): Int = when (this) {
    RentalExtra.EXTRA_HELMET -> R.string.extra_helmet
    RentalExtra.FULL_INSURANCE -> R.string.extra_insurance
    RentalExtra.CHILD_SEAT -> R.string.extra_child_seat
    RentalExtra.SNORKEL_PACK -> R.string.extra_snorkel
    RentalExtra.SKIPPER -> R.string.extra_skipper
}

@StringRes
fun Transmission.labelRes(): Int = when (this) {
    Transmission.AUTOMATIC -> R.string.spec_automatic
    Transmission.MANUAL -> R.string.spec_manual
}

@StringRes
fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.ENGLISH -> R.string.settings_language_en
    AppLanguage.SPANISH -> R.string.settings_language_es
    AppLanguage.CATALAN -> R.string.settings_language_ca
}

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.ENGLISH

@Composable
fun formatMoney(cents: Int): String {
    val locale = currentLocale()
    val amount = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = if (cents % 100 == 0) 0 else 2
        maximumFractionDigits = 2
    }.format(cents / 100.0)
    return stringResource(R.string.price_euros, amount)
}

@Composable
fun formatDailyRate(cents: Int): String {
    val locale = currentLocale()
    val amount = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = if (cents % 100 == 0) 0 else 2
        maximumFractionDigits = 2
    }.format(cents / 100.0)
    return stringResource(R.string.price_per_day, amount)
}

@Composable
fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(currentLocale())
    return date.format(formatter)
}
