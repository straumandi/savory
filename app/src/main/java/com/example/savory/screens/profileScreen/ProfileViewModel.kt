package com.example.savory.screens.profileScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.User
import com.example.savory.services.AuthService
import com.example.savory.services.ProfileService
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileService: ProfileService,
    private val authService: AuthService
) : ViewModel() {
    private val _profileData = mutableStateOf<User?>(null)
    val profileData: State<User?> = _profileData
    var isLoading = mutableStateOf(true)
    var errorMessage = mutableStateOf<String?>(null)
    var successMessage = mutableStateOf<String?>(null)

    val currentUser = authService.currentUser

    fun fetchUserProfile(userId: String) {
        viewModelScope.launch {
            profileService.fetchUserById(userId, onSuccess = {
                _profileData.value = it
                isLoading.value = false
            }, onFailure = {
                errorMessage.value = it.localizedMessage
                isLoading.value = false
            })
        }
    }

    fun logout() {
        authService.signOut()
    }
}