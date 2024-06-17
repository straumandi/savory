package com.example.savory.screens.createRecipeScreen

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    private val _isUploadingImage = MutableStateFlow(false)
    val isUploadingImage: StateFlow<Boolean> = _isUploadingImage

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val storageRef = FirebaseStorage.getInstance().reference


    fun updateImageUri(uri: Uri?) {
        _imageUriState.value = uri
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
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isUploadingImage.value = true
                val imageUrl = _imageUriState.value?.let { uploadImage(it) }

                recipeService.createRecipe(
                    title = title,
                    description = description,
                    category = category,
                    prepTime = prepTime,
                    cookTime = cookTime,
                    servings = servings,
                    ingredients = ingredients,
                    instructions = instructions,
                    tags = tags,
                    imageUrl = imageUrl,
                    onSuccess = onSuccess,
                    onFailure = onFailure
                )
            } catch (e: Exception) {
                _errorMessage.value = e.message
                onFailure(e)
            } finally {
                _isUploadingImage.value = false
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