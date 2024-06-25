// RegisterViewModel.kt
// This file contains the RegisterViewModel class that is used to handle the business logic of the register screen.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.registerScreen

import androidx.lifecycle.ViewModel
import com.example.savory.services.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RegisterViewModel(private val authService: AuthService) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun registerUser(email: String, password: String, username: String, onSuccess: () -> Unit) {
        _isLoading.value = true
        authService.registerUser(email, password, username) { success, error ->
            _isLoading.value = false
            if (!success) {
                _errorMessage.value = error
            } else {
                onSuccess()
            }
        }
    }
}
