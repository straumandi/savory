// Recipe.kt
// This file contains the model for recipes.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.models

import com.google.firebase.Timestamp

data class Recipe(
    val recipeId: String? = null,
    val authorId: String,
    val category: String,
    val cookTime: Int,
    val createdAt: Timestamp,
    val description: String,
    var favoritesCount: Int,
    var isFavorite: Boolean,
    val imageUrl: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTime: Int,
    val servings: String,
    val tags: List<String>,
    val title: String,
    val updatedAt: Timestamp
) {
    constructor() : this(
        recipeId = "",
        authorId = "",
        category = "",
        cookTime = 0,
        createdAt = Timestamp.now(),
        description = "",
        favoritesCount = 0,
        isFavorite = false,
        imageUrl = "",
        ingredients = emptyList(),
        instructions = emptyList(),
        prepTime = 0,
        servings = "0",
        tags = emptyList(),
        title = "",
        updatedAt = Timestamp.now()
    )
}
