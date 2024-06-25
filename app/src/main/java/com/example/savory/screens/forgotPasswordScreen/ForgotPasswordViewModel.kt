// ForgotPasswordViewModel.kt
// This file contains the ViewModel for the ForgotPasswordScreen.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.forgotPasswordScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.services.AuthService
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(private val authService: AuthService) : ViewModel() {
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun forgotPassword(email: String, onSuccess: () -> Unit) {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            authService.sendForgotPasswordEmail(email,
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
