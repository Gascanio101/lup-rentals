package com.starter.template.feature.staff

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.starter.template.data.bookings.BookingRepository
import com.starter.template.domain.model.Booking
import com.starter.template.domain.model.BookingStatus
import com.starter.template.domain.model.CheckInChecklist
import com.starter.template.navigation.StaffCheckInRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StaffCheckInUiState {
    data object Loading : StaffCheckInUiState
    data class Success(
        val booking: Booking,
        val checklist: CheckInChecklist,
        val message: CheckInMessage? = null,
        val saving: Boolean = false,
    ) : StaffCheckInUiState {
        val canPickUp: Boolean
            get() = booking.status == BookingStatus.CONFIRMED &&
                checklist.idVerified &&
                checklist.depositConfirmed &&
                !saving
        val canReturn: Boolean
            get() = booking.status == BookingStatus.PICKED_UP && !saving
    }
    data object Error : StaffCheckInUiState
}

enum class CheckInMessage { NEED_CHECKLIST, FAILED }

class StaffCheckInViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BookingRepository,
) : ViewModel() {

    private val bookingId = savedStateHandle.toRoute<StaffCheckInRoute>().id

    private val _uiState = MutableStateFlow<StaffCheckInUiState>(StaffCheckInUiState.Loading)
    val uiState: StateFlow<StaffCheckInUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.bookings.collect { bookings ->
                val booking = bookings.firstOrNull { it.id == bookingId }
                val current = _uiState.value as? StaffCheckInUiState.Success
                _uiState.value = if (booking == null) {
                    StaffCheckInUiState.Error
                } else {
                    StaffCheckInUiState.Success(
                        booking = booking,
                        checklist = current?.checklist ?: booking.checklist,
                        message = current?.message,
                        saving = current?.saving ?: false,
                    )
                }
            }
        }
    }

    fun setIdVerified(verified: Boolean) = updateChecklist { it.copy(idVerified = verified) }

    fun setDepositConfirmed(confirmed: Boolean) = updateChecklist { it.copy(depositConfirmed = confirmed) }

    fun setNotes(notes: String) = updateChecklist { it.copy(conditionNotes = notes) }

    fun saveNotes() {
        val state = _uiState.value as? StaffCheckInUiState.Success ?: return
        viewModelScope.launch { repository.updateChecklist(bookingId, state.checklist) }
    }

    fun markPickedUp() {
        val state = _uiState.value as? StaffCheckInUiState.Success ?: return
        if (!state.checklist.idVerified || !state.checklist.depositConfirmed) {
            _uiState.value = state.copy(message = CheckInMessage.NEED_CHECKLIST)
            return
        }
        transition { repository.markPickedUp(bookingId) }
    }

    fun markReturned() {
        transition { repository.markReturned(bookingId) }
    }

    private fun updateChecklist(transform: (CheckInChecklist) -> CheckInChecklist) {
        val state = _uiState.value as? StaffCheckInUiState.Success ?: return
        _uiState.value = state.copy(checklist = transform(state.checklist), message = null)
    }

    private fun transition(block: suspend () -> Result<Booking>) {
        val state = _uiState.value as? StaffCheckInUiState.Success ?: return
        _uiState.value = state.copy(saving = true, message = null)
        viewModelScope.launch {
            repository.updateChecklist(bookingId, state.checklist)
            val result = block()
            val latest = _uiState.value as? StaffCheckInUiState.Success ?: return@launch
            _uiState.value = result.fold(
                onSuccess = { booking -> latest.copy(booking = booking, checklist = booking.checklist, saving = false) },
                onFailure = { latest.copy(saving = false, message = CheckInMessage.FAILED) },
            )
        }
    }
}
