package com.starter.template.feature.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.time.DateProvider
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface StaffUiState {
    data object Loading : StaffUiState
    data class Success(
        val pickups: List<Booking>,
        val returns: List<Booking>,
    ) : StaffUiState
}

class StaffViewModel(
    repository: BookingRepository,
    dates: DateProvider,
) : ViewModel() {

    val uiState: StateFlow<StaffUiState> = repository.bookings
        .map { bookings ->
            val today = dates.today()
            StaffUiState.Success(
                pickups = bookings.filter { it.status == BookingStatus.CONFIRMED && it.startDate == today },
                returns = bookings.filter { it.status == BookingStatus.PICKED_UP && it.endDate == today },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StaffUiState.Loading)
}
