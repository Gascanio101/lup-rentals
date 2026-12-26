package com.starter.template.feature.vehicle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.model.Availability
import com.starter.template.domain.model.PriceBreakdown
import com.starter.template.domain.model.RentalExtra
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.pricing.RentalPricing
import com.starter.template.domain.time.DateProvider
import com.starter.template.navigation.VehicleDetailRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface VehicleDetailUiState {
    data object Loading : VehicleDetailUiState
    data class Success(
        val vehicle: Vehicle,
        val startDate: LocalDate,
        val days: Int,
        val extras: Set<RentalExtra>,
        val quote: PriceBreakdown,
        val confirming: Boolean = false,
        val createdBookingId: String? = null,
        val confirmError: Boolean = false,
    ) : VehicleDetailUiState {
        val endDate: LocalDate get() = startDate.plusDays(days.toLong())
        val canConfirm: Boolean
            get() = vehicle.availability != Availability.UNAVAILABLE && !confirming
        val availableExtras: List<RentalExtra>
            get() = RentalPricing.extrasFor(vehicle.category)
    }
    data object Error : VehicleDetailUiState
}

class VehicleDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val fleet: FleetRepository,
    private val bookings: BookingRepository,
    private val dates: DateProvider,
) : ViewModel() {

    private val vehicleId = savedStateHandle.toRoute<VehicleDetailRoute>().id

    private val _uiState = MutableStateFlow<VehicleDetailUiState>(VehicleDetailUiState.Loading)
    val uiState: StateFlow<VehicleDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = VehicleDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = fleet.getVehicle(vehicleId).fold(
                onSuccess = { vehicle ->
                    val start = dates.today()
                    val days = 1
                    VehicleDetailUiState.Success(
                        vehicle = vehicle,
                        startDate = start,
                        days = days,
                        extras = emptySet(),
                        quote = RentalPricing.quote(vehicle, start, start.plusDays(days.toLong()), emptySet()),
                    )
                },
                onFailure = { VehicleDetailUiState.Error },
            )
        }
    }

    fun setStartDate(start: LocalDate) {
        updateSuccess { state ->
            val safeStart = if (start.isBefore(dates.today())) dates.today() else start
            requote(state.copy(startDate = safeStart, confirmError = false))
        }
    }

    fun setDays(days: Int) {
        updateSuccess { state ->
            requote(state.copy(days = days.coerceIn(RentalPricing.MIN_DAYS, RentalPricing.MAX_DAYS), confirmError = false))
        }
    }

    fun toggleExtra(extra: RentalExtra) {
        updateSuccess { state ->
            val extras = if (extra in state.extras) state.extras - extra else state.extras + extra
            requote(state.copy(extras = extras, confirmError = false))
        }
    }

    fun confirm() {
        val state = _uiState.value as? VehicleDetailUiState.Success ?: return
        if (!state.canConfirm) return
        _uiState.value = state.copy(confirming = true, confirmError = false)
        viewModelScope.launch {
            val result = bookings.createBooking(
                vehicleId = state.vehicle.id,
                startDate = state.startDate,
                endDate = state.endDate,
                extras = state.extras,
            )
            _uiState.value = result.fold(
                onSuccess = { booking -> state.copy(confirming = false, createdBookingId = booking.id) },
                onFailure = { state.copy(confirming = false, confirmError = true) },
            )
        }
    }

    fun consumeCreatedBooking() {
        updateSuccess { it.copy(createdBookingId = null) }
    }

    private fun requote(state: VehicleDetailUiState.Success) = state.copy(
        quote = RentalPricing.quote(state.vehicle, state.startDate, state.endDate, state.extras),
    )

    private fun updateSuccess(transform: (VehicleDetailUiState.Success) -> VehicleDetailUiState.Success) {
        val state = _uiState.value as? VehicleDetailUiState.Success ?: return
        _uiState.value = transform(state)
    }
}
