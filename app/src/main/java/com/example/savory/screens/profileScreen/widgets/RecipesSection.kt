// RecipesSection.kt
// This file contains the RecipesSection composable that is used to display a section of recipes in the profile screen.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.profileScreen.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.savory.R
import com.example.savory.models.Recipe

@Composable
fun RecipesSection(
    title: String,
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
    onFavoriteToggle: ((Recipe) -> Unit)?,
    isCurrentUser: Boolean
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (recipes.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recipes) { recipe ->
                    CompactRecipeCard(
                        recipe = recipe,
                        onClick = { recipe.recipeId?.let { onRecipeClick(it) } },
                        onFavoriteToggle = if (isCurrentUser && onFavoriteToggle != null) {
                            { onFavoriteToggle(recipe) }
                        } else null,
                        isCurrentUser = isCurrentUser
                    )
                }
            }
        } else {
            Text(
                text = stringResource(R.string.no_recipes_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}