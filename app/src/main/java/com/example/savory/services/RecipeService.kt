// RecipeService.kt
// This file contains the RecipeService class that is used to interact with the Firestore database to perform operations on recipes.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.services

import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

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
        val currentUser = firebaseAuth.currentUser
        val userId = currentUser?.uid

        db.collection("recipes")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }
                if (userId != null) {
                    db.collection("users").document(userId).collection("favorites")
                        .get()
                        .addOnSuccessListener { favoritesSnapshot ->
                            val favoriteRecipeIds =
                                favoritesSnapshot.documents.map { it.id }.toSet()
                            val recipes = snapshot?.documents?.mapNotNull { document ->
                                try {
                                    document.toObject(Recipe::class.java)?.copy(
                                        recipeId = document.id,
                                        isFavorite = favoriteRecipeIds.contains(document.id)
                                    )
                                } catch (e: Exception) {
                                    null
                                }
                            } ?: emptyList()
                            onSuccess(recipes)
                        }
                        .addOnFailureListener { onFailure(it) }
                } else {
                    val recipes = snapshot?.documents?.mapNotNull { document ->
                        document.toObject(Recipe::class.java)?.copy(recipeId = document.id)
                    } ?: emptyList()
                    onSuccess(recipes)
                }
            }
    }

    fun getRecipeById(
        recipeId: String,
        onSuccess: (Recipe?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentUser = firebaseAuth.currentUser
        val userId = currentUser?.uid

        val recipeRef = db.collection("recipes").document(recipeId)

        recipeRef.addSnapshotListener { recipeSnapshot, exception ->
            if (exception != null) {
                onFailure(exception)
                return@addSnapshotListener
            }

            val recipe = recipeSnapshot?.toObject(Recipe::class.java)?.copy(
                recipeId = recipeSnapshot.id
            )

            if (userId != null && recipe != null) {
                db.collection("users").document(userId).collection("favorites")
                    .document(recipeId)
                    .get()
                    .addOnSuccessListener { userFavoriteSnapshot ->
                        if (userFavoriteSnapshot.exists()) {
                            recipe.isFavorite = true
                        }
                        onSuccess(recipe)
                    }
                    .addOnFailureListener { onFailure(it) }
            } else {
                onSuccess(recipe)
            }
        }
    }

    fun fetchCategories(
        onSuccess: (List<String>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("recipes")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }
                val categories = snapshot?.documents?.mapNotNull { document ->
                    document.getString("category")
                } ?: emptyList()
                onSuccess(categories.distinct())
            }
    }

    fun toggleFavorite(
        recipeId: String,
        onSuccess: (Recipe) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentUser = firebaseAuth.currentUser
        val userId = currentUser?.uid ?: throw Exception("User not authenticated")

        val userFavoritesRef = db.collection("users").document(userId).collection("favorites")
        val recipeRef = db.collection("recipes").document(recipeId)

        val userFavoriteDoc = userFavoritesRef.document(recipeId)

        db.runTransaction { transaction ->
            val userFavoriteSnapshot = transaction.get(userFavoriteDoc)
            val recipeSnapshot = transaction.get(recipeRef)
            val recipe =
                recipeSnapshot.toObject(Recipe::class.java) ?: throw Exception("Recipe not found")

            if (userFavoriteSnapshot.exists()) {
                // User is unfavoriting the recipe
                transaction.delete(userFavoriteDoc)
                transaction.update(recipeRef, "favoritesCount", FieldValue.increment(-1))
                recipe.isFavorite = false
                recipe.favoritesCount -= 1
            } else {
                // User is favoriting the recipe
                transaction.set(userFavoriteDoc, mapOf("timestamp" to FieldValue.serverTimestamp()))
                transaction.update(recipeRef, "favoritesCount", FieldValue.increment(1))
                recipe.isFavorite = true
                recipe.favoritesCount += 1
            }
            recipe
        }.addOnSuccessListener { updatedRecipe ->
            onSuccess(updatedRecipe)
        }.addOnFailureListener { e ->
            onFailure(e)
        }
    }

    fun getUserById(
        userId: String,
        onSuccess: (User?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val user = documentSnapshot.toObject(User::class.java)
                onSuccess(user)
            }
            .addOnFailureListener { onFailure(it) }
    }

}