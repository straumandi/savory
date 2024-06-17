// AuthViewModel.kt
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
