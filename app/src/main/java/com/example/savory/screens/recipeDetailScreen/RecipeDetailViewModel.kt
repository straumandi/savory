package com.example.savory.screens.recipeDetailScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.example.savory.services.RecipeService
import kotlinx.coroutines.launch

class RecipeDetailViewModel(private val recipeService: RecipeService) : ViewModel() {
    private val _recipe = MutableLiveData<Recipe?>(null)
    val recipe: LiveData<Recipe?> = _recipe

    private val _author = MutableLiveData<User?>(null)
    val author: LiveData<User?> = _author

    fun loadRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeService.getRecipeById(recipeId,
                { fetchedRecipe ->
                    _recipe.value = fetchedRecipe
                    fetchedRecipe?.authorId?.let { authorId ->
                        loadAuthor(authorId)
                    }
                },
                { error ->
                    // TODO: Handle error here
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
                    // TODO: Handle error here
                }
            )
        }
    }
}
