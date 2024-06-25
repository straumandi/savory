// ProfileEditViewModel.kt
// This file contains the ViewModel class for the ProfileEditScreen.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.profileEditScreen

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.User
import com.example.savory.services.AuthService
import com.example.savory.services.ProfileService
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch

class ProfileEditViewModel(
    private val profileService: ProfileService, private val authService: AuthService,
) : ViewModel() {
    private val _profileData = mutableStateOf<User?>(null)
    val profileData: State<User?> = _profileData
    var isLoading = mutableStateOf(true)
    var errorMessage = mutableStateOf<String?>(null)
    var successMessage = mutableStateOf<String?>(null)
    private val storageRef = FirebaseStorage.getInstance().reference

    init {
        fetchUserProfile()
    }

    private fun fetchUserProfile() {
        viewModelScope.launch {
            if (authService.currentUser == null) {
                errorMessage.value = "User not found"
                isLoading.value = false
                return@launch
            }
            profileService.fetchUserById(
                authService.currentUser!!.uid,
                onSuccess = {
                    _profileData.value = it
                    isLoading.value = false
                },
                onFailure = {
                    errorMessage.value = it.localizedMessage
                    isLoading.value = false
                },
            )
        }
    }

    fun updateUserProfile(updatedUser: User) {
        viewModelScope.launch {
            profileService.updateUser(
                updatedUser,
                onSuccess = {
                    successMessage.value = it
                },
                onFailure = {
                    errorMessage.value = it
                },
            )
        }
    }

    fun uploadImageAndUpdateProfile(imageUri: Uri) {
        isLoading.value = true
        viewModelScope.launch {
            profileService.updateImageAndProfile(imageUri,
                onSuccess = {
                    successMessage.value = it
                    isLoading.value = false
                },
                onFailure = {
                    errorMessage.value = it
                    isLoading.value = false
                }
            )
        }
    }
}