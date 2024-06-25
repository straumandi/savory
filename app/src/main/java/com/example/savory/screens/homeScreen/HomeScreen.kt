// HomeScreen.kt
// This file contains the composable function code for the HomeScreen, which is the main screen of the app.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.homeScreen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.savory.R
import com.example.savory.Screens
import com.example.savory.screens.homeScreen.widgets.RecipeCard
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    recipeViewModel: RecipeViewModel = getViewModel()
) {
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    val recipes by recipeViewModel.filteredRecipes
    val categories by recipeViewModel.categories

    Column {
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                recipeViewModel.searchRecipes(it.text)
            },
            label = { Text(stringResource(R.string.search_recipes)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )

        // Horizontal swipeable filters
        LazyRow(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { filter ->
                Button(onClick = { recipeViewModel.filterRecipes(filter) }) {
                    Text(filter)
                }
            }
        }

        // Vertical swipeable card layout
        val pagerState = rememberPagerState(pageCount = { recipes.size })

        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { page ->
            RecipeCard(
                recipe = recipes[page],
                onFavoriteToggle = { recipeViewModel.toggleFavorite(recipes[page]) },
                onClick = { navController.navigate(Screens.RecipeDetail.createRoute(recipes[page].recipeId)) },
                isCurrentUser = true,
            )
        }
    }
}