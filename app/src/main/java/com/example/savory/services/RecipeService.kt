package com.example.savory.services

import com.example.savory.models.Recipe
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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

        val recipeData = hashMapOf(
            "recipeId" to recipeId,
            "authorId" to authorId,
            "title" to title,
            "description" to description,
            "category" to category,
            "prepTime" to prepTime,
            "cookTime" to cookTime,
            "servings" to servings,
            "ingredients" to ingredients,
            "instructions" to instructions,
            "tags" to tags,
            "imageUrl" to imageUrl,
            "favoritesCount" to 0,
            "createdAt" to Timestamp(Date()),
            "updatedAt" to Timestamp(Date())
        )

        db.collection("recipes")
            .document(recipeId)
            .set(recipeData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun fetchRecipes(
        onSuccess: (List<Recipe>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("recipes")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val recipes = mutableListOf<Recipe>()
                for (document in querySnapshot.documents) {
                    val recipe = document.toObject(Recipe::class.java)
                    if (recipe != null) {
                        recipes.add(recipe)
                    }
                }
                onSuccess(recipes)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun getRecipeById(recipeId: String, onSuccess: (Recipe?) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection("recipes")
            .whereEqualTo("recipeId", recipeId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val recipe = querySnapshot.documents.firstOrNull()?.toObject(Recipe::class.java)
                onSuccess(recipe)
            }
            .addOnFailureListener { onFailure(it) }
    }
}