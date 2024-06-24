// RecipeDetailViewModel.kt
// This file contains the RecipeDetailViewModel class that is used to handle the business logic of the recipe detail screen.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.recipeDetailScreen

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.example.savory.services.AuthService
import com.example.savory.services.RecipeService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    private val recipeService: RecipeService = RecipeService(
        FirebaseFirestore.getInstance(),
        FirebaseAuth.getInstance()
    ),
    authService: AuthService
) : ViewModel() {
    private val _recipe = MutableLiveData<Recipe?>(null)
    val recipe: LiveData<Recipe?> = _recipe


    private val _author = MutableLiveData<User?>(null)
    val author: LiveData<User?> = _author

    val currentUser = authService.currentUser

    fun loadRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeService.getRecipeById(recipeId,
                { fetchedRecipe ->
                    Log.d("RecipeDetailViewModel", "Fetched recipe: $fetchedRecipe")
                    _recipe.value = fetchedRecipe
                    fetchedRecipe?.authorId?.let { authorId ->
                        loadAuthor(authorId)
                    }
                },
                { error ->
                    // Handle error here
                }
            )
        }
    }

    private fun loadAuthor(authorId: String) {
        viewModelScope.launch {
            recipeService.getUserById(authorId,
                { fetchedAuthor ->
                    _author.value = fetchedAuthor
                },
                { error ->
                    // Handle error here
                }
            )
        }
    }


    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            recipe.recipeId?.let {
                recipeService.toggleFavorite(
                    it,
                    onSuccess = { updatedRecipe ->
                        val isFavorite = !recipe.isFavorite
                        val updatedRecipeCopy = recipe.copy(
                            isFavorite = isFavorite,
                            favoritesCount = if (isFavorite) recipe.favoritesCount + 1 else recipe.favoritesCount - 1
                        )
                        _recipe.value = updatedRecipeCopy
                    },
                    onFailure = { error ->
                    }
                )
            }
        }
    }

}


