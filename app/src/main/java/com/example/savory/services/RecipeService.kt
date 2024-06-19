package com.example.savory.services

import com.example.savory.models.Recipe
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject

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

        val newRecipe = recipe.copy(authorId = authorId)

        db.collection("recipes")
            .add(newRecipe)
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

    fun toggleFavorite(recipeId: String, isFavorite: Boolean, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val currentUser = firebaseAuth.currentUser
        val userId = currentUser?.uid ?: return

        db.collection("users").document(userId)
            .collection("favorites").document(recipeId)
            .set(mapOf("isFavorite" to isFavorite))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun fetchFavoriteRecipes(
        onSuccess: (List<Recipe>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentUser = firebaseAuth.currentUser
        val userId = currentUser?.uid ?: return

        db.collection("users").document(userId)
            .collection("favorites")
            .whereEqualTo("isFavorite", true)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }
                val favoriteRecipeIds = snapshot?.documents?.mapNotNull { it.id } ?: emptyList()

                db.collection("recipes")
                    .whereIn(FieldPath.documentId(), favoriteRecipeIds)
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        val favoriteRecipes = querySnapshot.documents.mapNotNull { it.toObject<Recipe>() }
                        onSuccess(favoriteRecipes)
                    }
                    .addOnFailureListener { onFailure(it) }
            }
    }

}