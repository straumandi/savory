package com.example.savory

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.savory.screens.loginScreen.LoginScreen
import com.example.savory.screens.loginScreen.LoginViewModel
import org.koin.android.ext.android.inject

class LoginActivity : ComponentActivity() {
    private val loginViewModel: LoginViewModel by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoginScreen(
                onLogin = { email, password ->
                    loginViewModel.signIn(email, password) {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                },
                isLoading = loginViewModel.isLoading,
                errorMessage = loginViewModel.errorMessage,
                onRegisterClicked = {
                    val intent = Intent(this, RegisterActivity::class.java)
                    startActivity(intent)
                    finish()
                },
                onForgotPasswordClicked = { email ->
                    val intent = Intent(this, ForgotPasswordActivity::class.java).apply {
                        putExtra("email", email)
                    }
                    startActivity(intent)
                    finish()
                }
            )
        }
    }
}