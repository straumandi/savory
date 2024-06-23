package com.example.savory.screens.profileScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.example.savory.services.AuthService
import com.example.savory.services.ProfileService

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
    private val _favoriteRecipes = mutableStateOf<List<Recipe>>(emptyList())
    val favoriteRecipes: State<List<Recipe>> = _favoriteRecipes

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

    private fun fetchFavoriteRecipes() {
        profileService.fetchFavoriteRecipes( onSuccess = { recipes ->
            _favoriteRecipes.value = recipes
        }, onFailure = { error -> errorMessage.value = error.localizedMessage })
    }

    fun logout() {
        authService.signOut()
    }
}
