package com.example.savory.modules

import com.example.savory.services.AuthService
import com.example.savory.services.RecipeService
import com.example.savory.viewmodels.LoginViewModel
import com.example.savory.viewmodels.ProfileViewModel
import com.example.savory.viewmodels.RecipeDetailViewModel
import com.example.savory.viewmodels.RecipeViewModel
import com.example.savory.viewmodels.RegisterViewModel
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
}
