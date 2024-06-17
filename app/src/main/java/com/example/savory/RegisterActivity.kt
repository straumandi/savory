package com.example.savory

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.savory.screens.registerScreen.RegisterScreen
import com.example.savory.screens.registerScreen.RegisterViewModel
import org.koin.android.ext.android.inject

class RegisterActivity : ComponentActivity() {
    private val registerViewModel: RegisterViewModel by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val isLoading by registerViewModel.isLoading.collectAsState()
            val errorMessage by registerViewModel.errorMessage.collectAsState()

            RegisterScreen(
                onRegister = { email, username, password ->
                    registerViewModel.registerUser(email, password, username)
                },
                onLoginClicked = {
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                },
                isLoading = isLoading,
                errorMessage = errorMessage,
            )
        }
    }
}
