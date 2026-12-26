package com.starter.template.feature.bookings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.domain.model.Booking
import com.starter.template.navigation.BookingPassRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface BookingPassUiState {
    data object Loading : BookingPassUiState
    data class Success(val booking: Booking) : BookingPassUiState
    data object Error : BookingPassUiState
}

class BookingPassViewModel(
    savedStateHandle: SavedStateHandle,
    repository: BookingRepository,
) : ViewModel() {

    private val bookingId = savedStateHandle.toRoute<BookingPassRoute>().id

    val uiState: StateFlow<BookingPassUiState> = repository.bookings
        .map { bookings ->
            bookings.firstOrNull { it.id == bookingId }
                ?.let { BookingPassUiState.Success(it) }
                ?: BookingPassUiState.Error
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingPassUiState.Loading)
}
