// LoginViewModel.kt
// This file contains the ViewModel class for the LoginScreen.
// It is used to handle the login process and update the UI.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.loginScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.services.AuthService
import kotlinx.coroutines.launch

class LoginViewModel(private val authService: AuthService) : ViewModel() {
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        isLoading = true
        viewModelScope.launch {
            authService.signIn(email, password,
                onSuccess = {
                    isLoading = false
                    onSuccess()
                },
                onFailure = {
                    isLoading = false
                    errorMessage = it.localizedMessage
                }
            )
        }
    }
}
