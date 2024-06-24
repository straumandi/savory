package com.example.savory.screens.profileScreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.example.savory.R
import com.example.savory.Screens
import com.example.savory.models.Recipe
import org.koin.androidx.compose.getViewModel
import com.example.savory.models.User as UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    userId: String? = null,
    profileViewModel: ProfileViewModel = getViewModel(),
) {
    val currentUser = profileViewModel.currentUser
    val resolvedUserId = userId ?: currentUser?.uid ?: return
    val userProfileState by profileViewModel.profileData
    val favoriteRecipes by profileViewModel.favoriteRecipes
    val ownRecipes by profileViewModel.ownRecipes
    val isLoading by profileViewModel.isLoading
    val successMessage by profileViewModel.successMessage
    val errorMessage by profileViewModel.errorMessage
    val snackbarHostState = remember { SnackbarHostState() }

    val isCurrentUser = currentUser?.uid == resolvedUserId

    LaunchedEffect(resolvedUserId) {
        profileViewModel.fetchUserProfile(resolvedUserId)
        if (currentUser?.uid != resolvedUserId) {
            profileViewModel.checkIfFollowing(resolvedUserId)
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            profileViewModel.successMessage.value = null
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            profileViewModel.errorMessage.value = null
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(stringResource(R.string.profile))
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                userProfileState?.let { userProfile ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        item {
                            ProfileContent(
                                userProfile,
                                onLogOut = {
                                    profileViewModel.logout()
                                    navController.navigate(Screens.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                showLogout = currentUser?.uid == resolvedUserId,
                                navController = navController,
                                isCurrentUser = currentUser?.uid == resolvedUserId,
                                isFollowing = profileViewModel.isFollowing.value,
                                onFollowToggle = { profileViewModel.toggleFollow(resolvedUserId) }
                            )
                        }
                        if (favoriteRecipes.isNotEmpty()) {
                            item {
                                RecipesSection(
                                    title = stringResource(R.string.favorite_recipes),
                                    recipes = favoriteRecipes,
                                    onRecipeClick = { recipeId ->
                                        navController.navigate(
                                            Screens.RecipeDetail.createRoute(recipeId)
                                        )
                                    },
                                    onFavoriteToggle = {},
                                    isCurrentUser = isCurrentUser,
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = stringResource(R.string.no_favorites_yet),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (ownRecipes.isNotEmpty()) {
                            item {
                                RecipesSection(
                                    title = if (isCurrentUser) {
                                        stringResource(R.string.your_recipes)
                                    } else {
                                        stringResource(R.string.users_recipes, userProfile.username)
                                    },
                                    recipes = ownRecipes,
                                    onRecipeClick = { recipeId ->
                                        navController.navigate(
                                            Screens.RecipeDetail.createRoute(recipeId)
                                        )
                                    },
                                    onFavoriteToggle = null,
                                    isCurrentUser = isCurrentUser,
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "You have not made any recipes yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (currentUser?.uid == resolvedUserId) {
                            item {
                                Button(
                                    onClick = {
                                        profileViewModel.logout()
                                        navController.navigate(Screens.Login.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Text(text = stringResource(R.string.log_out))
                                }
                            }
                        }
                    }
                } ?: run {
                    Text(
                        stringResource(R.string.profile_not_found),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileContent(
    userProfile: UserProfile,
    onLogOut: () -> Unit = {},
    showLogout: Boolean = false,
    navController: NavController,
    isCurrentUser: Boolean,
    isFollowing: Boolean,
    onFollowToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            ProfilePicture(userProfile.profilePicture)
            Spacer(modifier = Modifier.size(16.dp))
            ProfileDetails(userProfile, navController, isCurrentUser)

            if (!isCurrentUser) {
                Spacer(modifier = Modifier.size(16.dp))

                val buttonColor by animateColorAsState(
                    targetValue = if (isFollowing)
                        MaterialTheme.colorScheme.secondary
                    else
                        MaterialTheme.colorScheme.primary,
                    animationSpec = tween(durationMillis = 300)
                )

                Button(
                    onClick = onFollowToggle,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(text = if (isFollowing) "Unfollow" else "Follow")
                }
            }
        }
    }
}

@Composable
fun ProfilePicture(profilePicture: String?) {
    Box(
        modifier = Modifier
            .size(150.dp)
            .clip(CircleShape)
            .background(Color.Gray.copy(alpha = 0.2f)), contentAlignment = Alignment.Center
    ) {
        profilePicture?.let {
            val painter = rememberAsyncImagePainter(it)
            val loading = painter.state is AsyncImagePainter.State.Loading

            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun ProfileDetails(userProfile: UserProfile, navController: NavController, isCurrentUser: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ProfileText(label = "Followers", value = userProfile.followersCount.toString())
            ProfileText(label = "Following", value = userProfile.followingCount.toString())
            if (isCurrentUser) {
                IconButton(onClick = {
                    navController.navigate(Screens.ProfileEdit.route)
                }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(16.dp))
        ProfileText(
            label = stringResource(R.string.username), value = userProfile.username
        )
        ProfileText(
            label = stringResource(R.string.email), value = userProfile.email
        )
        ProfileText(
            label = stringResource(R.string.bio),
            value = userProfile.bio ?: stringResource(R.string.no_bio)
        )
        Spacer(modifier = Modifier.size(16.dp))
    }
}

@Composable
fun ProfileText(label: String, value: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    )
    Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 8.dp),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun RecipesSection(
    title: String,
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
    onFavoriteToggle: ((Recipe) -> Unit)?,
    isCurrentUser: Boolean,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                count = recipes.size,
                key = { index -> recipes[index].recipeId!! },
                itemContent = { index ->
                    val recipe = recipes[index]
                    CompactRecipeCard(
                        recipe = recipe,
                        onFavoriteToggle = if (isCurrentUser && onFavoriteToggle != null) {
                            { onFavoriteToggle(recipe) }
                        } else null,
                        onClick = { recipe.recipeId?.let { onRecipeClick(it) } },
                        isCurrentUser = isCurrentUser,
                    )
                }
            )
        }
    }
}

@Composable
fun CompactRecipeCard(
    recipe: Recipe,
    onFavoriteToggle: (() -> Unit)?,
    onClick: () -> Unit,
    isCurrentUser: Boolean
) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .height(100.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Gray.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            val painter = rememberAsyncImagePainter(recipe.imageUrl)
            Image(
                painter = painter,
                contentDescription = recipe.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = recipe.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        if (isCurrentUser && onFavoriteToggle != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onFavoriteToggle) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (recipe.isFavorite) Color.Red else Color.Gray
                    )
                }
                Text(
                    text = "${recipe.favoritesCount}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
