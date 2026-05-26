package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Ride
import com.example.data.RideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GiroViewModel(private val repository: RideRepository) : ViewModel() {

    private val _isNavyTheme = MutableStateFlow(false)
    val isNavyTheme: StateFlow<Boolean> = _isNavyTheme.asStateFlow()

    fun setInitialTheme(isNavy: Boolean) {
        _isNavyTheme.value = isNavy
    }
    
    fun toggleTheme() {
        _isNavyTheme.value = !_isNavyTheme.value
    }

    val uiState: StateFlow<List<Ride>> = repository.allRides
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insert(ride: Ride) = viewModelScope.launch {
        repository.insert(ride)
    }
    
    fun delete(id: Int) = viewModelScope.launch {
        repository.deleteById(id)
    }

    fun analyzeRide(
        category: String,
        rideType: String,
        period: String,
        value: Double,
        distanceKm: Double,
        durationMinutes: Double,
        fuelType: String,
        fuelPrice: Double,
        vehicleConsumption: Double
    ): Ride {
        val valuePerKm = if (distanceKm > 0) value / distanceKm else 0.0
        val valuePerMinute = if (durationMinutes > 0) value / durationMinutes else 0.0
        
        // Calculate displacement cost for the trip
        val fuelNeeded = if (vehicleConsumption > 0) distanceKm / vehicleConsumption else 0.0
        val displacementCost = fuelNeeded * fuelPrice
        
        val isKmGood = valuePerKm >= 2.00
        val isMinuteGood = valuePerMinute >= 0.85
        
        val status = when {
            isKmGood && isMinuteGood -> "Boa"
            valuePerKm >= 1.50 && valuePerMinute >= 0.60 -> "Viável"
            else -> "Ruim"
        }
        
        return Ride(
            category = category,
            rideType = rideType,
            period = period,
            value = value,
            distanceKm = distanceKm,
            durationMinutes = durationMinutes,
            valuePerKm = valuePerKm,
            valuePerMinute = valuePerMinute,
            fuelType = fuelType,
            fuelPrice = fuelPrice,
            vehicleConsumption = vehicleConsumption,
            displacementCost = displacementCost,
            status = status
        )
    }
}

class GiroViewModelFactory(private val repository: RideRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GiroViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GiroViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
