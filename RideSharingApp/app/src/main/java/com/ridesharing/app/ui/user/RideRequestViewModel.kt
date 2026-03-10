package com.ridesharing.app.ui.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.data.model.*
import com.ridesharing.app.data.repository.RideRepository
import com.ridesharing.app.utils.AppUtils
import com.ridesharing.app.utils.FareCalculator
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RideRequestViewModel @Inject constructor(
    private val rideRepository: RideRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _fareEstimates = MutableLiveData<Map<VehicleType, FareDetails>>()
    val fareEstimates: LiveData<Map<VehicleType, FareDetails>> = _fareEstimates
    
    private val _rideRequestState = MutableLiveData<RideRequestState>()
    val rideRequestState: LiveData<RideRequestState> = _rideRequestState
    
    fun calculateFares(pickup: LatLng, dropoff: LatLng) {
        viewModelScope.launch {
            val distance = AppUtils.calculateDistance(pickup, dropoff)
            val duration = FareCalculator.estimateDuration(distance)
            val fares = FareCalculator.calculateFareForAllTypes(distance, duration)
            _fareEstimates.value = fares
        }
    }
    
    fun requestRide(pickup: LatLng, dropoff: LatLng, vehicleType: VehicleType) {
        viewModelScope.launch {
            _rideRequestState.value = RideRequestState.Loading
            
            val distance = AppUtils.calculateDistance(pickup, dropoff)
            val duration = FareCalculator.estimateDuration(distance)
            
            val pickupLocation = Location(
                address = AppUtils.getAddressFromLatLng(null, pickup) ?: "",
                latitude = pickup.latitude,
                longitude = pickup.longitude
            )
            
            val dropoffLocation = Location(
                address = AppUtils.getAddressFromLatLng(null, dropoff) ?: "",
                latitude = dropoff.latitude,
                longitude = dropoff.longitude
            )
            
            preferenceManager.userId?.let { userId ->
                rideRepository.createRideRequest(
                    userId,
                    pickupLocation,
                    dropoffLocation,
                    vehicleType,
                    distance,
                    duration
                ).onSuccess {
                    _rideRequestState.value = RideRequestState.Success(it)
                }.onFailure {
                    _rideRequestState.value = RideRequestState.Error(it.message ?: "Failed to request ride")
                }
            }
        }
    }
}

sealed class RideRequestState {
    object Loading : RideRequestState()
    data class Success(val ride: Ride) : RideRequestState()
    data class Error(val message: String) : RideRequestState()
}
