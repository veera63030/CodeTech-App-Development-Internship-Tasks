package com.ridesharing.app.ui.auth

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
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState
    
    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.loginWithEmail(email, password)
                .onSuccess { user ->
                    preferenceManager.userId = user.userId
                    preferenceManager.userType = user.userType.name
                    preferenceManager.isLoggedIn = true
                    
                    val isDriver = user.userType == UserType.DRIVER || user.userType == UserType.BOTH
                    _authState.value = AuthState.Success(isDriver)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "Login failed")
                }
        }
    }
    
    fun registerWithEmail(email: String, password: String, name: String, phone: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.registerWithEmail(email, password, name, phone)
                .onSuccess { user ->
                    preferenceManager.userId = user.userId
                    preferenceManager.userType = user.userType.name
                    preferenceManager.isLoggedIn = true
                    
                    _authState.value = AuthState.Success(isDriver = false)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "Registration failed")
                }
        }
    }
    
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.loginWithGoogle(idToken)
                .onSuccess { user ->
                    preferenceManager.userId = user.userId
                    preferenceManager.userType = user.userType.name
                    preferenceManager.isLoggedIn = true
                    
                    val isDriver = user.userType == UserType.DRIVER || user.userType == UserType.BOTH
                    _authState.value = AuthState.Success(isDriver)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "Google sign in failed")
                }
        }
    }
    
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.resetPassword(email)
                .onSuccess {
                    _authState.value = AuthState.PasswordResetSent
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "Password reset failed")
                }
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val isDriver: Boolean) : AuthState()
    data class Error(val message: String) : AuthState()
    object PasswordResetSent : AuthState()
}
