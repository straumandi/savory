import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.Recipe
import com.example.savory.services.RecipeService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val recipeService: RecipeService = RecipeService(
        FirebaseFirestore.getInstance(),
        FirebaseAuth.getInstance()
    )
) : ViewModel() {
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    private val _recipes = mutableStateOf<List<Recipe>>(emptyList())
    var recipes: State<List<Recipe>> = _recipes

    private val allRecipes = mutableListOf<Recipe>()

    private val _categories = mutableStateOf<List<String>>(emptyList())
    val categories: State<List<String>> = _categories

    private val _favoriteRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val favoriteRecipes: StateFlow<List<Recipe>> = _favoriteRecipes.asStateFlow()

    init {
        fetchRecipes()
    }

    private fun fetchRecipes() {
        isLoading = true
        viewModelScope.launch {
            recipeService.fetchRecipes(
                onSuccess = {
                    isLoading = false
                    allRecipes.clear()
                    allRecipes.addAll(it)
                    _recipes.value = it
                    updateCategories()
                },
                onFailure = {
                    isLoading = false
                    errorMessage = it.localizedMessage
                }
            )
        }
    }

    private fun updateCategories() {
        val allCategories = allRecipes.map { it.category }.distinct()
        _categories.value = listOf("All") + allCategories
    }

    fun filterRecipes(category: String) {
        _recipes.value = if (category == "All" || category.isEmpty()) {
            allRecipes
        } else {
            allRecipes.filter { it.category == category }
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            recipe.recipeId?.let {
                recipeService.toggleFavorite(
                    it,
                    onSuccess = {
                        // Update the local state
                        val updatedRecipes = _recipes.value.map {
                            if (it.recipeId == recipe.recipeId) {
                                it.copy(isFavorite = !it.isFavorite, favoritesCount = if (it.isFavorite) it.favoritesCount - 1 else it.favoritesCount + 1)
                            } else {
                                it
                            }
                        }
                        _recipes.value = updatedRecipes
                    },
                    onFailure = { /* Handle error */ }
                )
            }
        }
    }
}

