package com.example.savory.services

import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.google.firebase.auth.FirebaseAuth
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
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }
                val categories = snapshot?.documents?.mapNotNull { document ->
                    document.getString("category")
                } ?: emptyList()
                onSuccess(categories)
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