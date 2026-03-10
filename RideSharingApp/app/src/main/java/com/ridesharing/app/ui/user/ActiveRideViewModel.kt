package com.ridesharing.app.ui.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.data.model.Driver
import com.ridesharing.app.data.model.Ride
import com.ridesharing.app.data.repository.DriverRepository
import com.ridesharing.app.data.repository.RideRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveRideViewModel @Inject constructor(
    private val rideRepository: RideRepository,
    private val driverRepository: DriverRepository
) : ViewModel() {
    
    private val _ride = MutableLiveData<Ride>()
    val ride: LiveData<Ride> = _ride
    
    private val _driver = MutableLiveData<Driver>()
    val driver: LiveData<Driver> = _driver
    
    private val _driverLocation = MutableLiveData<LatLng>()
    val driverLocation: LiveData<LatLng> = _driverLocation
    
    private val _driverPhone = MutableLiveData<String>()
    val driverPhone: LiveData<String> = _driverPhone
    
    fun loadRideDetails(rideId: String) {
        viewModelScope.launch {
            // Observe ride changes
            rideRepository.observeRide(rideId).collect { ride ->
                ride?.let {
                    _ride.value = it
                    
                    // Load driver details
                    it.driverId?.let { driverId ->
                        loadDriverDetails(driverId)
                    }
                }
            }
        }
    }
    
    private fun loadDriverDetails(driverId: String) {
        viewModelScope.launch {
            driverRepository.getDriver(driverId).onSuccess { driver ->
                _driver.value = driver
                
                // Observe driver location
                driverRepository.observeDriverLocation(driverId).collect { location ->
                    location?.let { _driverLocation.value = it }
                }
            }
        }
    }
    
    fun cancelRide(rideId: String) {
        viewModelScope.launch {
            rideRepository.cancelRide(rideId, "user", "Changed my mind")
        }
    }
}
