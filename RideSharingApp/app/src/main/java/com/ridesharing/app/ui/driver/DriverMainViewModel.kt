package com.ridesharing.app.ui.driver

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridesharing.app.data.model.Driver
import com.ridesharing.app.data.model.Ride
import com.ridesharing.app.data.repository.DriverRepository
import com.ridesharing.app.data.repository.RideRepository
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DriverMainViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val rideRepository: RideRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _driver = MutableLiveData<Driver?>()
    val driver: LiveData<Driver?> = _driver
    
    private val _todayEarnings = MutableLiveData<Double>(0.0)
    val todayEarnings: LiveData<Double> = _todayEarnings
    
    private val _activeRide = MutableLiveData<Ride?>()
    val activeRide: LiveData<Ride?> = _activeRide
    
    private var driverId: String? = null
    
    init {
        loadDriverProfile()
    }
    
    private fun loadDriverProfile() {
        viewModelScope.launch {
            preferenceManager.userId?.let { userId ->
                driverRepository.getDriverByUserId(userId).onSuccess { driver ->
                    driver?.let {
                        _driver.value = it
                        driverId = it.driverId
                        _todayEarnings.value = it.earnings.todayEarnings
                    }
                }
            }
        }
    }
    
    fun toggleOnlineStatus(isOnline: Boolean) {
        viewModelScope.launch {
            driverId?.let {
                driverRepository.toggleDriverStatus(it, isOnline)
            }
        }
    }
    
    fun checkActiveRide() {
        viewModelScope.launch {
            driverId?.let { id ->
                rideRepository.getActiveRideForDriver(id).onSuccess { ride ->
                    _activeRide.value = ride
                }
            }
        }
    }
    
    fun getDriverId(): String? = driverId
}
