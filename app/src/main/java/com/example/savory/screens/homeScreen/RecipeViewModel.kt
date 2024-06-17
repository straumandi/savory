package com.example.savory.screens.homeScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.services.RecipeService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val recipeService: RecipeService = RecipeService(
        FirebaseFirestore.getInstance(),
        FirebaseAuth.getInstance()
    )
) : ViewModel() {
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    private val _recipes = mutableStateOf<List<Recipe>>(emptyList())
    var recipes: State<List<Recipe>> = _recipes

    init {
        fetchRecipes()
    }

    private fun fetchRecipes() {
        isLoading = true
        viewModelScope.launch {
            recipeService.fetchRecipes(
                onSuccess = {
                    isLoading = false
                    _recipes.value = it
                },
                onFailure = {
                    isLoading = false
                    errorMessage = it.localizedMessage
                }
            )
        }
    }
}