package com.starter.template.feature.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.booking.DateRangeSelection
import com.starter.template.domain.booking.PickupSelection
import com.starter.template.domain.booking.RentalCalendar
import com.starter.template.domain.model.PickupPoint
import com.starter.template.domain.model.PriceBreakdown
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Season
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.domain.time.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class BookingStep { DATES, VEHICLE, EXTRAS, REVIEW }

sealed interface BookingFlowUiState {
    data object Loading : BookingFlowUiState
    data object Error : BookingFlowUiState
    data class Ready(
        val step: BookingStep,
        val vehicles: List<Vehicle>,
        val today: LocalDate,
        val startDate: LocalDate?,
        val endDate: LocalDate?,
        val pickupPoint: PickupPoint,
        val selectedCategory: VehicleCategory?,
        val selectedVehicle: Vehicle?,
        val extras: Set<RentalExtra>,
        val quote: PriceBreakdown?,
        val confirming: Boolean = false,
        val confirmError: Boolean = false,
        val createdBookingId: String? = null,
    ) : BookingFlowUiState {
        val dateSelection: DateRangeSelection
            get() = DateRangeSelection(pickup = startDate, dropoff = endDate)
        val hasCompleteDates: Boolean
            get() = startDate != null && endDate != null
        val days: Int
            get() = if (startDate != null && endDate != null) {
                RentalPricing.daysBetween(startDate, endDate)
            } else {
                0
            }
        val season: Season?
            get() = if (startDate != null && endDate != null) {
                RentalPricing.seasonFor(startDate, endDate)
            } else {
                null
            }
        val visibleVehicles: List<Vehicle>
            get() = vehicles
                .filter { selectedCategory == null || it.category == selectedCategory }
                .filter { pickupPoint in it.pickupPoints }
        val availableExtras: List<RentalExtra>
            get() = selectedVehicle?.let(RentalPricing::extrasFor).orEmpty()
        val canContinueFromDates: Boolean
            get() = hasCompleteDates && endDate != null && startDate != null && !endDate.isBefore(startDate)
        val canConfirm: Boolean
            get() = selectedVehicle != null && quote != null && !confirming && hasCompleteDates
        val hotelDeliverySelected: Boolean
            get() = PickupSelection.isHotelDelivery(pickupPoint)
    }
}

class BookingFlowViewModel(
    private val fleet: FleetRepository,
    private val bookings: BookingRepository,
    private val dates: DateProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingFlowUiState>(BookingFlowUiState.Loading)
    val uiState: StateFlow<BookingFlowUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = BookingFlowUiState.Loading
        viewModelScope.launch {
            _uiState.value = fleet.getVehicles().fold(
                onSuccess = { vehicles ->
                    BookingFlowUiState.Ready(
                        step = BookingStep.DATES,
                        vehicles = vehicles,
                        today = dates.today(),
                        startDate = null,
                        endDate = null,
                        pickupPoint = PickupPoint.LA_SAVINA,
                        selectedCategory = null,
                        selectedVehicle = null,
                        extras = emptySet(),
                        quote = null,
                    )
                },
                onFailure = { BookingFlowUiState.Error },
            )
        }
    }

    fun onCalendarDateTapped(date: LocalDate) {
        updateReady { state ->
            val next = RentalCalendar.tap(state.dateSelection, date, dates.today())
            requote(
                state.copy(
                    startDate = next.pickup,
                    endDate = next.dropoff,
                    confirmError = false,
                ),
            )
        }
    }

    fun clearDates() {
        updateReady { state ->
            requote(state.copy(startDate = null, endDate = null, confirmError = false))
        }
    }

    fun setDates(start: LocalDate, end: LocalDate) {
        updateReady { state ->
            val today = dates.today()
            val safeStart = if (start.isBefore(today)) today else start
            var safeEnd = if (end.isBefore(safeStart)) safeStart else end
            val days = RentalPricing.daysBetween(safeStart, safeEnd)
            if (days > RentalPricing.MAX_DAYS) {
                safeEnd = safeStart.plusDays(RentalPricing.MAX_DAYS.toLong())
            }
            requote(state.copy(startDate = safeStart, endDate = safeEnd, confirmError = false))
        }
    }

    fun setPickup(point: PickupPoint) {
        updateReady { state ->
            val vehicle = state.selectedVehicle?.takeIf { point in it.pickupPoints }
            requote(
                state.copy(
                    pickupPoint = point,
                    selectedVehicle = vehicle,
                    extras = if (vehicle == null) emptySet() else state.extras,
                    confirmError = false,
                ),
            )
        }
    }

    fun selectStorePickup(point: PickupPoint) {
        if (!PickupSelection.isStore(point)) return
        setPickup(PickupSelection.selectStore(point))
    }

    fun selectHotelDelivery() {
        setPickup(PickupSelection.selectHotelDelivery())
    }

    fun selectCategory(category: VehicleCategory?) {
        updateReady { it.copy(selectedCategory = category) }
    }

    fun continueToVehicles() {
        updateReady { state ->
            if (!state.canContinueFromDates) state else state.copy(step = BookingStep.VEHICLE)
        }
    }

    fun selectVehicle(vehicle: Vehicle) {
        updateReady { state ->
            if (!vehicle.isAvailableAt(state.pickupPoint)) return@updateReady state
            val extras = buildSet {
                if (state.pickupPoint == PickupPoint.HOTEL_DELIVERY && vehicle.category == VehicleCategory.EBIKE) {
                    add(RentalExtra.HOTEL_DELIVERY)
                }
            }
            requote(
                state.copy(
                    selectedVehicle = vehicle,
                    extras = extras,
                    step = BookingStep.EXTRAS,
                    confirmError = false,
                ),
            )
        }
    }

    fun toggleExtra(extra: RentalExtra) {
        updateReady { state ->
            val extras = if (extra in state.extras) state.extras - extra else state.extras + extra
            requote(state.copy(extras = extras, confirmError = false))
        }
    }

    fun continueToReview() {
        updateReady { state ->
            if (state.selectedVehicle == null) state else state.copy(step = BookingStep.REVIEW)
        }
    }

    fun back() {
        updateReady { state ->
            val previous = when (state.step) {
                BookingStep.DATES -> BookingStep.DATES
                BookingStep.VEHICLE -> BookingStep.DATES
                BookingStep.EXTRAS -> BookingStep.VEHICLE
                BookingStep.REVIEW -> BookingStep.EXTRAS
            }
            state.copy(step = previous, confirmError = false)
        }
    }

    fun confirm() {
        val state = _uiState.value as? BookingFlowUiState.Ready ?: return
        val vehicle = state.selectedVehicle ?: return
        val start = state.startDate ?: return
        val end = state.endDate ?: return
        if (!state.canConfirm) return
        _uiState.value = state.copy(confirming = true, confirmError = false)
        viewModelScope.launch {
            val result = bookings.createBooking(
                vehicleId = vehicle.id,
                startDate = start,
                endDate = end,
                extras = state.extras,
                pickupPoint = state.pickupPoint,
            )
            _uiState.value = result.fold(
                onSuccess = { booking -> state.copy(confirming = false, createdBookingId = booking.id) },
                onFailure = { state.copy(confirming = false, confirmError = true) },
            )
        }
    }

    fun consumeCreatedBooking() {
        updateReady { it.copy(createdBookingId = null) }
    }

    private fun requote(state: BookingFlowUiState.Ready): BookingFlowUiState.Ready {
        val vehicle = state.selectedVehicle ?: return state.copy(quote = null)
        val start = state.startDate ?: return state.copy(quote = null)
        val end = state.endDate ?: return state.copy(quote = null)
        return state.copy(quote = RentalPricing.quote(vehicle, start, end, state.extras))
    }

    private fun updateReady(transform: (BookingFlowUiState.Ready) -> BookingFlowUiState.Ready) {
        val state = _uiState.value as? BookingFlowUiState.Ready ?: return
        _uiState.value = transform(state)
    }
}
