package com.example.savory.screens.profileScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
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
    private val _favoriteRecipes = mutableStateOf<List<Recipe>>(emptyList())
    val favoriteRecipes: State<List<Recipe>> = _favoriteRecipes

    private val _isFollowing = mutableStateOf(false)
    val isFollowing: State<Boolean> = _isFollowing

    fun fetchUserProfile(userId: String) {
        viewModelScope.launch {
            isLoading.value = true
            profileService.fetchUserById(userId,
                onSuccess = { user ->
                    _profileData.value = user
                    isLoading.value = false
                    fetchFavoriteRecipes(userId)
                },
                onFailure = { error ->
                    errorMessage.value = "Failed to load profile: ${error.localizedMessage}"
                    isLoading.value = false
                }
            )
        }
    }

    private fun fetchFavoriteRecipes(userId: String) {
        profileService.fetchFavoriteRecipes(
            userId = userId,
            onSuccess = { recipes ->
                _favoriteRecipes.value = recipes
            },
            onFailure = { error -> errorMessage.value = error.localizedMessage },
        )
    }

    fun checkIfFollowing(targetUserId: String) {
        viewModelScope.launch {
            currentUser?.uid?.let { currentUserId ->
                profileService.isFollowing(currentUserId, targetUserId) { result ->
                    _isFollowing.value = result
                }
            }
        }
    }

    fun toggleFollow(targetUserId: String) {
        viewModelScope.launch {
            currentUser?.uid?.let { currentUserId ->
                if (_isFollowing.value) {
                    profileService.unfollowUser(
                        currentUserId,
                        targetUserId,
                        onSuccess = {
                            _isFollowing.value = false
                            _profileData.value = _profileData.value?.copy(
                                followersCount = (_profileData.value?.followersCount ?: 0) - 1
                            )
                            successMessage.value = "Unfollowed successfully"
                        },
                        onFailure = { errorMessage.value = it.localizedMessage }
                    )
                } else {
                    profileService.followUser(
                        currentUserId,
                        targetUserId,
                        onSuccess = {
                            _isFollowing.value = true
                            _profileData.value = _profileData.value?.copy(
                                followersCount = (_profileData.value?.followersCount ?: 0) + 1
                            )
                            successMessage.value = "Followed successfully"
                        },
                        onFailure = { errorMessage.value = it.localizedMessage }
                    )
                }
            }
        }
    }

    fun logout() {
        authService.signOut()
    }
}
