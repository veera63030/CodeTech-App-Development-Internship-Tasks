package com.ridesharing.app.ui.splash

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridesharing.app.data.model.UserType
import com.ridesharing.app.data.repository.AuthRepository
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _navigationState = MutableLiveData<SplashNavigationState>()
    val navigationState: LiveData<SplashNavigationState> = _navigationState
    
    fun checkAuthState() {
        viewModelScope.launch {
            if (preferenceManager.isFirstTime) {
                _navigationState.value = SplashNavigationState.ToOnboarding
            } else if (authRepository.isUserLoggedIn) {
                // Get user data and navigate accordingly
                authRepository.getCurrentUserData().onSuccess { user ->
                    when (user.userType) {
                        UserType.DRIVER, UserType.BOTH -> {
                            _navigationState.value = SplashNavigationState.ToDriverMain
                        }
                        else -> {
                            _navigationState.value = SplashNavigationState.ToUserMain
                        }
                    }
                }.onFailure {
                    _navigationState.value = SplashNavigationState.ToAuth
                }
            } else {
                _navigationState.value = SplashNavigationState.ToAuth
            }
        }
    }
}

sealed class SplashNavigationState {
    object ToOnboarding : SplashNavigationState()
    object ToAuth : SplashNavigationState()
    object ToUserMain : SplashNavigationState()
    object ToDriverMain : SplashNavigationState()
}
