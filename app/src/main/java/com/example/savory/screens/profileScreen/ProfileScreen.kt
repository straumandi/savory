package com.example.savory.screens.profileScreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.savory.R
import com.example.savory.Screens
import com.example.savory.models.Recipe
import com.example.savory.models.User
import org.koin.androidx.compose.getViewModel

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
            ProfileTopAppBar(
                title = userProfileState?.username ?: stringResource(R.string.profile),
                onBackClick = { navController.popBackStack() },
                actions = {
                    if (isCurrentUser) {
                        IconButton(onClick = { navController.navigate(Screens.ProfileEdit.route) }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_profile))
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        ProfileContent(
            paddingValues = paddingValues,
            isLoading = isLoading,
            userProfile = userProfileState,
            isCurrentUser = isCurrentUser,
            favoriteRecipes = favoriteRecipes,
            ownRecipes = ownRecipes,
            onRecipeClick = { recipeId -> navController.navigate(Screens.RecipeDetail.createRoute(recipeId)) },
            onFollowToggle = { profileViewModel.toggleFollow(resolvedUserId) },
            isFollowing = profileViewModel.isFollowing.value,
            onLogout = {
                profileViewModel.logout()
                navController.navigate(Screens.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}

@Composable
fun ProfileContent(
    paddingValues: PaddingValues,
    isLoading: Boolean,
    userProfile: User?,
    isCurrentUser: Boolean,
    favoriteRecipes: List<Recipe>,
    ownRecipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
    onFollowToggle: () -> Unit,
    isFollowing: Boolean,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            userProfile?.let { profile ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    item { ProfileHeader(profile, isCurrentUser, isFollowing, onFollowToggle) }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    item { ProfileStats(profile, ownRecipesCount = ownRecipes.size) }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    item { ProfileBio(profile.bio) }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                    item { RecipesSection(stringResource(R.string.favorite_recipes), favoriteRecipes, onRecipeClick, onFavoriteToggle = {}, isCurrentUser) }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                    item {
                        RecipesSection(
                            title = if (isCurrentUser) stringResource(R.string.your_recipes)
                            else stringResource(R.string.users_recipes, profile.username),
                            recipes = ownRecipes,
                            onRecipeClick = onRecipeClick,
                            onFavoriteToggle = null,
                            isCurrentUser = isCurrentUser,
                            )
                    }
                    if (isCurrentUser) {
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            LogoutButton(onLogout)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopAppBar(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
        },
        actions = actions
    )
}

@Composable
fun ProfileHeader(
    profile: User,
    isCurrentUser: Boolean,
    isFollowing: Boolean,
    onFollowToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfilePicture(profile.profilePicture)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = profile.username,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = profile.email,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (!isCurrentUser) {
                FollowButton(isFollowing, onFollowToggle)
            }
        }
    }
}

@Composable
fun ProfilePicture(profilePictureUrl: String?) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        if (profilePictureUrl != null) {
            AsyncImage(
                model = profilePictureUrl,
                contentDescription = stringResource(R.string.profile_picture),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(R.string.default_profile_picture),
                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.Center),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun ProfileStats(profile: User, ownRecipesCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(stringResource(R.string.recipes), ownRecipesCount.toString(), icon = null)
        StatItem(stringResource(R.string.followers), profile.followersCount.toString(), icon = null)
        StatItem(stringResource(R.string.following), profile.followingCount.toString(), icon = null)
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ProfileBio(bio: String?) {
    bio?.let {
        Text(
            text = it,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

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
                    RecipeCard(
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

@Composable
fun RecipeCard(
    recipe: Recipe,
    onFavoriteToggle: (() -> Unit)?,
    onClick: () -> Unit,
    isCurrentUser: Boolean
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Column(
            modifier = Modifier
                .width(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.tertiary)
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
}

@Composable
fun FollowButton(isFollowing: Boolean, onFollowToggle: () -> Unit) {
    Button(
        onClick = onFollowToggle,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFollowing) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
            contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
        ),
        border = if (isFollowing) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Text(text = if (isFollowing) stringResource(R.string.following) else stringResource(R.string.follow))
    }
}

@Composable
fun LogoutButton(onLogout: () -> Unit) {
    Button(
        onClick = onLogout,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
    ) {
        Text(text = stringResource(R.string.log_out))
    }
}
