package com.example.savory

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.savory.screens.forgotPasswordScreen.ForgotPasswordScreen
import com.example.savory.screens.forgotPasswordScreen.ForgotPasswordViewModel
import org.koin.android.ext.android.inject

class ForgotPasswordActivity : ComponentActivity() {
    private val forgotPasswordViewModel: ForgotPasswordViewModel by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialEmail = intent.getStringExtra("email")
        setContent {
            ForgotPasswordScreen(
                onPasswordReset = { email ->
                    forgotPasswordViewModel.forgotPassword(email) {
                        val intent = Intent(this, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                },
                viewModel = forgotPasswordViewModel,
                initialEmail = initialEmail ?: ""
            )
        }
    }
}