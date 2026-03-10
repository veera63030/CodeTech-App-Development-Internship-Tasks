package com.ridesharing.app.ui.profile

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridesharing.app.data.model.User
import com.ridesharing.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user
    
    private val _updateState = MutableLiveData<ProfileUpdateState>()
    val updateState: LiveData<ProfileUpdateState> = _updateState
    
    fun loadProfile() {
        viewModelScope.launch {
            authRepository.getCurrentUserData().onSuccess { userData ->
                _user.value = userData
            }
        }
    }
    
    fun updateProfile(name: String, phone: String) {
        viewModelScope.launch {
            _updateState.value = ProfileUpdateState.Loading
            
            val currentUser = _user.value ?: return@launch
            val updatedUser = currentUser.copy(name = name, phone = phone)
            
            authRepository.updateProfile(updatedUser).onSuccess {
                _user.value = updatedUser
                _updateState.value = ProfileUpdateState.Success
            }.onFailure {
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Update failed")
            }
        }
    }
    
    fun uploadProfileImage(uri: Uri) {
        viewModelScope.launch {
            _updateState.value = ProfileUpdateState.Loading
            
            val currentUser = _user.value ?: return@launch
            
            authRepository.uploadProfileImage(currentUser.userId, uri).onSuccess { imageUrl ->
                val updatedUser = currentUser.copy(profileImage = imageUrl)
                authRepository.updateProfile(updatedUser).onSuccess {
                    _user.value = updatedUser
                    _updateState.value = ProfileUpdateState.Success
                }.onFailure {
                    _updateState.value = ProfileUpdateState.Error(it.message ?: "Failed to save image")
                }
            }.onFailure {
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Upload failed")
            }
        }
    }
}

sealed class ProfileUpdateState {
    object Idle : ProfileUpdateState()
    object Loading : ProfileUpdateState()
    object Success : ProfileUpdateState()
    data class Error(val message: String) : ProfileUpdateState()
}
