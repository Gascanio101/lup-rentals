package com.starter.template.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.starter.template.R
import com.starter.template.domain.model.AppLanguage
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.LicenceKind
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Season
import com.starter.template.domain.model.Transmission
import com.starter.template.domain.model.Vehicle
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
    PickupPoint.MIGJORN -> R.string.pickup_migjorn
    PickupPoint.ES_CALO -> R.string.pickup_es_calo
    PickupPoint.HOTEL_DELIVERY -> R.string.pickup_hotel_delivery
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
    RentalExtra.SCOOTER_EXCESS_WAIVER -> R.string.extra_scooter_waiver
    RentalExtra.OUT_OF_HOURS -> R.string.extra_out_of_hours
    RentalExtra.CHILD_SEAT -> R.string.extra_child_seat
    RentalExtra.HOTEL_DELIVERY -> R.string.extra_hotel_delivery
    RentalExtra.CAR_EXCESS_WAIVER -> R.string.extra_car_waiver
    RentalExtra.ADDITIONAL_DRIVER -> R.string.extra_additional_driver
    RentalExtra.YOUNG_DRIVER -> R.string.extra_young_driver
    RentalExtra.SKIPPER -> R.string.extra_skipper
    RentalExtra.FLAT_FUEL -> R.string.extra_flat_fuel
    RentalExtra.SNORKEL_COOLER -> R.string.extra_snorkel
}

@StringRes
fun LicenceKind.labelRes(): Int = when (this) {
    LicenceKind.NONE -> R.string.licence_none
    LicenceKind.AM_OR_B -> R.string.licence_am_or_b
    LicenceKind.A1_OR_B_3_YEARS -> R.string.licence_a1_or_b
    LicenceKind.CAR_B -> R.string.licence_car_b
    LicenceKind.TITULIN_OR_SKIPPER -> R.string.licence_titulin
    LicenceKind.NAVIGATION_OR_SKIPPER -> R.string.licence_navigation
    LicenceKind.SKIPPER_INCLUDED -> R.string.licence_skipper_included
}

@StringRes
fun Season.labelRes(): Int = when (this) {
    Season.LOW -> R.string.season_low
    Season.HIGH -> R.string.season_high
    Season.MIXED -> R.string.season_mixed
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
fun vehicleSpecsLine(vehicle: Vehicle): String {
    val specs = vehicle.specs
    val parts = buildList {
        specs.seats?.let { add(pluralStringResource(R.plurals.spec_seats, it, it)) }
        specs.engineCc?.let { add(stringResource(R.string.spec_engine, it)) }
        specs.horsepower?.let { add(stringResource(R.string.spec_power, it)) }
        specs.rangeKm?.let { add(stringResource(R.string.spec_range, it)) }
        specs.batteryWh?.let { add(stringResource(R.string.spec_battery, it)) }
        specs.motorWatts?.let { add(stringResource(R.string.spec_motor, it)) }
        if (specs.electric) add(stringResource(R.string.spec_electric))
        if (specs.boatHours) add(stringResource(R.string.spec_boat_hours))
    }
    return parts.joinToString(" · ")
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
