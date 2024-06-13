package com.example.savory.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.savory.models.Recipe
import com.example.savory.services.RecipeService
import com.example.savory.viewmodels.RecipeViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.compose.get

@Composable
fun HomeScreen(
    navController: NavController,
    context: Context = LocalContext.current,
    recipeService: RecipeService = get()
) {
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    var recipes by remember { mutableStateOf(emptyList<Recipe>()) }

    LaunchedEffect(Unit) {
        recipeService.fetchRecipes(
            onSuccess = { fetchedRecipes ->
                recipes = fetchedRecipes
            },
            onFailure = { exception ->
                // TODO: show an error message
            }
        )
    }
    Column {
        // Search Bar
        BasicTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(Color.LightGray, shape = MaterialTheme.shapes.small)
                .padding(8.dp),
            decorationBox = { innerTextField ->
                Row(Modifier.padding(8.dp)) {
                    if (searchText.text.isEmpty()) {
                        Text("Search recipes", color = Color.Gray)
                    }
                    innerTextField()
                }
            }
        )

        // Horizontal swipeable filters
        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("Salad", "Breakfast", "Appetizer")) { filter ->
                Button(onClick = { /* TODO: Handle filter click */ }) {
                    Text(filter)
                }
            }
        }

        // Horizontal swipeable card layout
        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp).height(300.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(recipes) { recipe ->
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .aspectRatio(10f / 15f)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(recipe.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Text(
                            text = recipe.title ?: "",
                            modifier = Modifier
                                .padding(8.dp)
                                .background(Color.White) // Text background for contrast
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .fillMaxWidth(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis, // for long titles
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

    }
}