// RecipeDetailScreen.kt
// This file contains the RecipeDetailScreen composable that is used to display the details of a recipe.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.recipeDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.wear.compose.material.Chip
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.savory.R
import com.example.savory.Screens
import com.example.savory.screens.recipeDetailScreen.widgets.RecipeInfoItem
import com.example.savory.screens.recipeDetailScreen.widgets.SectionTitle
import com.google.accompanist.flowlayout.FlowRow
import org.koin.androidx.compose.getViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    navController: NavController,
    recipeId: String?,
    viewModel: RecipeDetailViewModel = getViewModel()
) {
    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            viewModel.loadRecipe(recipeId)
        }
    }

    val recipe by viewModel.recipe.observeAsState()
    val author by viewModel.author.observeAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = recipe?.title ?: stringResource(R.string.loading),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (recipe != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    item {
                        // Recipe Image
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(recipe!!.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = recipe!!.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Recipe Title, Favorite Icon, and Favorites Count
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = recipe!!.title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.toggleFavorite(recipe!!)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (recipe!!.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = stringResource(id = R.string.favorite),
                                        tint = if (recipe!!.isFavorite) Color.Red else Color.Gray
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${recipe!!.favoritesCount}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Author and Category
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "By ${author?.username ?: stringResource(R.string.unknown)}",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    val route = Screens.Profile.createRoute(recipe?.authorId)
                                    navController.navigate(route)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "•",
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = recipe!!.category,
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Recipe Info
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RecipeInfoItem(
                                icon = Icons.Default.Schedule,
                                label = stringResource(R.string.prep),
                                value = stringResource(R.string.min, recipe!!.prepTime)
                            )
                            RecipeInfoItem(
                                icon = Icons.Default.Schedule,
                                label = stringResource(R.string.cook),
                                value = stringResource(R.string.min, recipe!!.cookTime)
                            )
                            RecipeInfoItem(
                                icon = Icons.Default.Schedule,
                                label = stringResource(R.string.total),
                                value = stringResource(
                                    R.string.min,
                                    recipe!!.prepTime + recipe!!.cookTime
                                )
                            )
                            RecipeInfoItem(
                                icon = Icons.Default.LocalDining,
                                label = stringResource(R.string.servings),
                                value = recipe!!.servings
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Description
                        Text(
                            text = recipe!!.description,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            mainAxisSpacing = 8.dp,
                            crossAxisSpacing = 8.dp
                        ) {
                            recipe!!.tags.forEach { tag ->
                                Chip(
                                    onClick = {},
                                    label = { Text(text = tag) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        SectionTitle(title = stringResource(R.string.ingredients))
                    }

                    items(recipe!!.ingredients) { ingredient ->
                        Text(
                            text = "• $ingredient",
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        SectionTitle(title = stringResource(R.string.instructions))
                    }

                    itemsIndexed(recipe!!.instructions) { index, instruction ->
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                    .wrapContentSize(Alignment.Center),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = instruction)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))

                        // Additional Date Info
                        Text(
                            text = stringResource(
                                R.string.created,
                                formatTimestamp(recipe!!.createdAt.toDate())
                            ),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = stringResource(
                                R.string.last_updated,
                                formatTimestamp(recipe!!.updatedAt.toDate())
                            ),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

fun formatTimestamp(date: Date): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(date)
}
