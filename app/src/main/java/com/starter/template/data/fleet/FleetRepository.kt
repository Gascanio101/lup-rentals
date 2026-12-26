package com.starter.template.data.fleet

import com.starter.template.domain.model.Vehicle

interface FleetRepository {
    suspend fun getVehicles(): Result<List<Vehicle>>
    suspend fun getVehicle(id: String): Result<Vehicle>
    fun find(id: String): Vehicle?
}
