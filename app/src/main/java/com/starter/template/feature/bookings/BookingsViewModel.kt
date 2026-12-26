package com.starter.template.feature.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface BookingsUiState {
    data object Loading : BookingsUiState
    data class Success(
        val active: List<Booking>,
        val completed: List<Booking>,
    ) : BookingsUiState
}

class BookingsViewModel(repository: BookingRepository) : ViewModel() {

    val uiState: StateFlow<BookingsUiState> = repository.bookings
        .map { bookings ->
            val sorted = bookings.sortedByDescending { it.startDate }
            BookingsUiState.Success(
                active = sorted.filter { it.status != BookingStatus.RETURNED },
                completed = sorted.filter { it.status == BookingStatus.RETURNED },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingsUiState.Loading)
}
