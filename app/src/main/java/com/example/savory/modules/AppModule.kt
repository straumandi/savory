package com.example.savory.modules

import com.example.savory.screens.forgotPasswordScreen.ForgotPasswordViewModel
import com.example.savory.screens.homeScreen.RecipeViewModel
import com.example.savory.screens.loginScreen.LoginViewModel
import com.example.savory.screens.profileScreen.ProfileViewModel
import com.example.savory.screens.recipeDetailScreen.RecipeDetailViewModel
import com.example.savory.screens.registerScreen.RegisterViewModel
import com.example.savory.services.AuthService
import com.example.savory.services.RecipeService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { AuthService(get(), get()) }
    single { RecipeService(get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { ProfileViewModel() }
    viewModel { RegisterViewModel(get()) }
    viewModel { RecipeViewModel(get()) }
    viewModel { RecipeDetailViewModel(get()) }
    viewModel { ForgotPasswordViewModel(get()) }
}
