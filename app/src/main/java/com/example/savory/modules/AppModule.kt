// AppModule.kt
// This file contains all the modules for the app incl. Singletons, ViewModels, etc.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.modules

import com.example.savory.NavBarViewModel
import com.example.savory.screens.createRecipeScreen.CreateRecipeViewModel
import com.example.savory.screens.forgotPasswordScreen.ForgotPasswordViewModel
import com.example.savory.screens.homeScreen.RecipeViewModel
import com.example.savory.screens.loginScreen.LoginViewModel
import com.example.savory.screens.profileEditScreen.ProfileEditViewModel
import com.example.savory.screens.profileScreen.ProfileViewModel
import com.example.savory.screens.recipeDetailScreen.RecipeDetailViewModel
import com.example.savory.screens.registerScreen.RegisterViewModel
import com.example.savory.services.AuthService
import com.example.savory.services.ProfileService
import com.example.savory.services.RecipeService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseStorage.getInstance() }
    single { AuthService(get(), get()) }
    single { RecipeService(get(), get()) }
    single { ProfileService(get(), get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { ProfileEditViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { RecipeViewModel(get()) }
    viewModel { RecipeDetailViewModel(get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { CreateRecipeViewModel(get()) }
    viewModel { NavBarViewModel() }
}
