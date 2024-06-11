package com.example.savory.modules

import com.example.savory.services.AuthService
import com.example.savory.viewmodels.LoginViewModel
import com.example.savory.viewmodels.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { FirebaseAuth.getInstance() }
    single { AuthService(get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { ProfileViewModel() }
}
