package com.ridesharing.app.ui.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.data.model.Ride
import com.ridesharing.app.data.model.User
import com.ridesharing.app.data.repository.AuthRepository
import com.ridesharing.app.data.repository.RideRepository
import com.ridesharing.app.utils.AppUtils
import com.ridesharing.app.utils.FareCalculator
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserMainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val rideRepository: RideRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _userProfile = MutableLiveData<User?>()
    val userProfile: LiveData<User?> = _userProfile
    
    private val _activeRide = MutableLiveData<Ride?>()
    val activeRide: LiveData<Ride?> = _activeRide
    
    private val _fareEstimates = MutableLiveData<Map<com.ridesharing.app.data.model.VehicleType, com.ridesharing.app.data.model.FareDetails>>()
    val fareEstimates: LiveData<Map<com.ridesharing.app.data.model.VehicleType, com.ridesharing.app.data.model.FareDetails>> = _fareEstimates
    
    init {
        loadUserProfile()
    }
    
    private fun loadUserProfile() {
        viewModelScope.launch {
            authRepository.getCurrentUserData().onSuccess { user ->
                _userProfile.value = user
            }
        }
    }
    
    fun checkActiveRide() {
        viewModelScope.launch {
            preferenceManager.userId?.let { userId ->
                rideRepository.getActiveRideForUser(userId).onSuccess { ride ->
                    _activeRide.value = ride
                }
            }
        }
    }
    
    fun calculateFareEstimate(pickup: LatLng, dropoff: LatLng) {
        viewModelScope.launch {
            val distance = AppUtils.calculateDistance(pickup, dropoff)
            val duration = FareCalculator.estimateDuration(distance)
            
            val fares = FareCalculator.calculateFareForAllTypes(distance, duration)
            _fareEstimates.value = fares
        }
    }
    
    fun logout() {
        authRepository.logout()
        preferenceManager.clear()
    }
}
