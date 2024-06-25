// CreateRecipeViewModel.kt
// This file contains the implementation of the CreateRecipeViewModel class which serves data for the CreateRecipeScreen.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.createRecipeScreen

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.services.RecipeService
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CreateRecipeViewModel(private val recipeService: RecipeService) : ViewModel() {
    private val _imageUriState = mutableStateOf<Uri?>(null)
    val imageUriState: State<Uri?> = _imageUriState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _categories = mutableStateOf<List<String>>(emptyList())
    val categories: State<List<String>> = _categories

    init {
        fetchCategories()
    }

    private val storageRef = FirebaseStorage.getInstance().reference

    private fun fetchCategories() {
        recipeService.fetchCategories(
            onSuccess = {
                _categories.value = it
            },
            onFailure = {
                _errorMessage.value = it.message
            }
        )
    }

    fun updateImageUri(uri: Uri?) {
        _imageUriState.value = uri
    }

    fun createRecipe(
        recipe: Recipe,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val imageUrl = _imageUriState.value?.let { uploadImage(it) }

                recipeService.createRecipe(
                    recipe = recipe.copy(imageUrl = imageUrl ?: ""),
                    onSuccess = {
                        _isLoading.value = false
                        onSuccess()
                    },
                    onFailure = {
                        _isLoading.value = false
                        onFailure(it)
                    }
                )
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message
                onFailure(e)
            }
        }
    }

    private suspend fun uploadImage(imageUri: Uri): String {
        return try {
            val recipeId = UUID.randomUUID().toString()
            val imageRef = storageRef.child("recipe_images/$recipeId")
            val uploadTask = imageRef.putFile(imageUri).await()
            imageRef.downloadUrl.await().toString()
        } catch (e: Exception) {
            _errorMessage.value = e.message
            ""
        }
    }
}
