package com.example.savory.models

import com.google.firebase.Timestamp

data class Recipe(
    val recipeId: String? = null,
    val authorId: String? = null,
    val category: String? = null,
    val cookTime: Int? = null,
    val createdAt: Timestamp? = null,
    val description: String? = null,
    val favoritesCount: Int? = null,
    val imageUrl: String? = null,
    val ingredients: List<String>? = null,
    val instructions: List<String>? = null,
    val prepTime: Int? = null,
    val servings: Int? = null,
    val tags: List<String>? = null,
    val title: String? = null,
    val updatedAt: Timestamp? = null
)
