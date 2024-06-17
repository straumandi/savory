package com.example.savory.services

import com.example.savory.models.Recipe
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import java.util.Date

class RecipeService(
    private val db: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) {

    fun createRecipe(
        recipe: Recipe,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentUser = firebaseAuth.currentUser
        val authorId = currentUser?.uid ?: ""

        val nonNullImageUrl = recipe.imageUrl

        val recipe = Recipe(
            authorId = authorId,
            title = recipe.title,
            description = recipe.description,
            category = recipe.category,
            prepTime = recipe.prepTime,
            cookTime = recipe.cookTime,
            servings = recipe.servings,
            ingredients = recipe.ingredients,
            instructions = recipe.instructions,
            tags = recipe.tags,
            imageUrl = nonNullImageUrl,
            favoritesCount = 0,
            createdAt = Timestamp(Date()),
            updatedAt = Timestamp(Date())
        )

        db.collection("recipes")
            .add(recipe)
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

    fun fetchCategories(
        onSuccess: (List<String>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("recipes")
            .addSnapshotListener(
                { snapshot, exception ->
                    if (exception != null) {
                        onFailure(exception)
                        return@addSnapshotListener
                    }
                    val categories = snapshot?.documents?.mapNotNull { document ->
                        document.getString("category")
                    } ?: emptyList()
                    onSuccess(categories)
                })

    }
}