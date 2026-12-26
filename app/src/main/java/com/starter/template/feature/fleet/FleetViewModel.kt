package com.starter.template.feature.fleet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.data.fleet.FleetRepository
import com.starter.template.domain.model.Vehicle
import com.starter.template.domain.model.VehicleCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FleetUiState {
    data object Loading : FleetUiState
    data class Success(
        val vehicles: List<Vehicle>,
        val selectedCategory: VehicleCategory?,
    ) : FleetUiState {
        val visible: List<Vehicle>
            get() = selectedCategory?.let { category -> vehicles.filter { it.category == category } } ?: vehicles
    }
    data object Error : FleetUiState
}

class FleetViewModel(private val repository: FleetRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<FleetUiState>(FleetUiState.Loading)
    val uiState: StateFlow<FleetUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = FleetUiState.Loading
        viewModelScope.launch {
            _uiState.value = repository.getVehicles().fold(
                onSuccess = { FleetUiState.Success(it, selectedCategory = null) },
                onFailure = { FleetUiState.Error },
            )
        }
    }

    fun selectCategory(category: VehicleCategory?) {
        _uiState.update { state ->
            (state as? FleetUiState.Success)?.copy(selectedCategory = category) ?: state
        }
    }
}
