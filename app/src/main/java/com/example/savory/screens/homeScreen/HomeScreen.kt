import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.savory.Screens
import com.example.savory.models.Recipe
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    recipeViewModel: RecipeViewModel = getViewModel()
) {
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    val recipes by recipeViewModel.recipes
    val categories by recipeViewModel.categories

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
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { filter ->
                Button(onClick = { recipeViewModel.filterRecipes(filter) }) {
                    Text(filter)
                }
            }
        }

        // Horizontal swipeable card layout
        val pagerState = rememberPagerState(pageCount = { recipes.size })

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { page ->
            RecipeCard(
                recipe = recipes[page],
                onFavoriteToggle = { recipeViewModel.toggleFavorite(recipes[page]) },
                onClick = { navController.navigate(Screens.RecipeDetail.createRoute(recipes[page].recipeId)) }
            )
        }
    }
}

@Composable
fun RecipeCard(recipe: Recipe, onFavoriteToggle: () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .aspectRatio(10f / 15f)
            .fillMaxWidth()
            .clickable(onClick = onClick), // Make the entire card clickable
    ) {
        Box(Modifier.fillMaxSize()) {
            val painter = rememberAsyncImagePainter(recipe.imageUrl)
            androidx.compose.foundation.Image(
                painter = painter,
                contentDescription = recipe.title,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(
                text = recipe.title ?: "",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            IconButton(
                onClick = { onFavoriteToggle() }
            ) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (recipe.isFavorite) Color.Red else Color.White
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${recipe.favoritesCount}",
                style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }
    }
}
