package com.example.savory.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.savory.models.Recipe
import com.example.savory.viewmodels.RecipeDetailViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(navController: NavController, recipeId: String?, viewModel: RecipeDetailViewModel) {
    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            viewModel.loadRecipe(recipeId)
        }
    }

    val recipe by viewModel.recipe.observeAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = recipe?.title ?: "Loading...") } // show "Loading..." while fetching
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (recipe != null) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // recipe image
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(recipe!!.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = recipe!!.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )

                    // recipe title and description
                    Text(
                        text = recipe!!.title ?: "",
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .fillMaxWidth(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = recipe!!.description ?: "",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )

                    Text(
                        text = "Ingredients:",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(recipe!!.ingredients ?: emptyList()) { ingredient ->
                            Text(text = "- $ingredient")
                        }
                    }

                    // TODO: Display instructions

                }
            } else {
                // Show loading indicator while fetching
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center).padding())
            }
        }
    }
}

