package com.example.savory.services

import com.example.savory.models.Recipe
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import java.util.Date
import java.util.UUID

class RecipeService(
    private val db: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) {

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
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentUser = firebaseAuth.currentUser
        val authorId = currentUser?.uid ?: ""
        val recipeId = UUID.randomUUID().toString()

        // Provide a default value for imageUrl if it is null
        val nonNullImageUrl = imageUrl ?: ""

        val recipe = Recipe(
            recipeId = recipeId,
            authorId = authorId,
            title = title,
            description = description,
            category = category,
            prepTime = prepTime,
            cookTime = cookTime,
            servings = servings,
            ingredients = ingredients,
            instructions = instructions,
            tags = tags,
            imageUrl = nonNullImageUrl,
            favoritesCount = 0,
            createdAt = Timestamp(Date()),
            updatedAt = Timestamp(Date())
        )

        db.collection("recipes")
            .document(recipeId)
            .set(recipe)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun fetchRecipes(
        onSuccess: (List<Recipe>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("recipes")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }
                val recipes = snapshot?.documents?.mapNotNull { document ->
                    document.toObject<Recipe>()?.copy(recipeId = document.id)
                } ?: emptyList()
                onSuccess(recipes)
            }
    }

    fun getRecipeById(
        recipeId: String,
        onSuccess: (Recipe?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("recipes")
            .document(recipeId)
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val recipe = documentSnapshot.toObject(Recipe::class.java)
                onSuccess(recipe)
            }
            .addOnFailureListener { onFailure(it) }
    }
}