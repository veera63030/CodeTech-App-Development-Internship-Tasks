package com.ridesharing.app.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridesharing.app.data.model.Ride
import com.ridesharing.app.data.repository.RideRepository
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RideHistoryViewModel @Inject constructor(
    private val rideRepository: RideRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _rides = MutableLiveData<List<Ride>>()
    val rides: LiveData<List<Ride>> = _rides
    
    private val _loadingState = MutableLiveData<Boolean>()
    val loadingState: LiveData<Boolean> = _loadingState
    
    fun loadRideHistory() {
        viewModelScope.launch {
            _loadingState.value = true
            
            preferenceManager.userId?.let { userId ->
                rideRepository.getRideHistory(userId, limit = 50).onSuccess { rideList ->
                    _rides.value = rideList
                }.onFailure {
                    _rides.value = emptyList()
                }
            }
            
            _loadingState.value = false
        }
    }
}
