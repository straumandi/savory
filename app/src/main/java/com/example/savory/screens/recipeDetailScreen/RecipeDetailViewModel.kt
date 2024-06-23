package com.example.savory.screens.recipeDetailScreen

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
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
        Log.d("RecipeDetailViewModel", "Toggling favorite for recipe: ${recipe.recipeId}")
        viewModelScope.launch {
            recipe.recipeId?.let {
                recipeService.toggleFavorite(
                    it,
                    onSuccess = { updatedRecipe ->
                        // Update the local state
                        val updatedRecipeCopy = updatedRecipe.copy(
                            isFavorite = !updatedRecipe.isFavorite,
                            favoritesCount = if (updatedRecipe.isFavorite) updatedRecipe.favoritesCount - 1 else updatedRecipe.favoritesCount + 1
                        )
                        _recipe.value = updatedRecipeCopy
                        Log.d("RecipeDetailViewModel", "Favorite toggled: $updatedRecipeCopy")
                    },
                    onFailure = { error ->
                        // Handle failure here if needed
                        Log.d("RecipeDetailViewModel", "Error toggling favorite: $error")
                    }
                )
            }
        }
    }

}


