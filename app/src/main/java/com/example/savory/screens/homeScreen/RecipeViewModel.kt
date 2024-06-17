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

    fun createRecipe(
        title: String,
        description: String,
        category: String,
        prepTime: Int,
        cookTime: Int,
        servings: Int,
        ingredients: List<String>,
        instructions: List<String>,
        tags: List<String>,
        imageUrl: String?,
        onSuccess: () -> Unit
    ) {
        isLoading = true
        viewModelScope.launch {
            recipeService.createRecipe(
                title,
                description,
                category,
                prepTime,
                cookTime,
                servings,
                ingredients,
                instructions,
                tags,
                imageUrl,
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