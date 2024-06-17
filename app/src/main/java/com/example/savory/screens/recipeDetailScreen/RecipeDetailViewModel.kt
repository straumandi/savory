package com.example.savory.screens.recipeDetailScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.services.RecipeService
import kotlinx.coroutines.launch

class RecipeDetailViewModel(private val recipeService: RecipeService) : ViewModel() {
    private val _recipe = MutableLiveData<Recipe?>(null)
    val recipe: LiveData<Recipe?> = _recipe

    fun loadRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeService.getRecipeById(recipeId,
                { fetchedRecipe ->
                    _recipe.value = fetchedRecipe
                },
                { error ->
                    // TODO: Handle error here
                }
            )
        }
    }
}
