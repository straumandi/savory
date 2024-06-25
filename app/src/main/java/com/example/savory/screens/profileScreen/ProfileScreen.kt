// ProfileScreen.kt
// This file contains the ProfileScreen composable that is used to display the profile screen.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.profileScreen

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.savory.R
import com.example.savory.Screens
import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.example.savory.screens.profileScreen.widgets.LogoutButton
import com.example.savory.screens.profileScreen.widgets.ProfileBio
import com.example.savory.screens.profileScreen.widgets.ProfileHeader
import com.example.savory.screens.profileScreen.widgets.ProfileStats
import com.example.savory.screens.profileScreen.widgets.ProfileTopAppBar
import com.example.savory.screens.profileScreen.widgets.RecipesSection
import org.koin.androidx.compose.getViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    userId: String? = null,
    profileViewModel: ProfileViewModel = getViewModel(),
    context: Context = LocalContext.current,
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
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.edit_profile)
                            )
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
            onRecipeClick = { recipeId ->
                navController.navigate(
                    Screens.RecipeDetail.createRoute(
                        recipeId
                    )
                )
            },
            onFollowToggle = { profileViewModel.toggleFollow(resolvedUserId, context) },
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
                    item {
                        RecipesSection(
                            stringResource(R.string.favorite_recipes),
                            favoriteRecipes,
                            onRecipeClick,
                            onFavoriteToggle = {},
                            isCurrentUser,
                            stringResource(R.string.no_favorites_yet),
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                    item {
                        RecipesSection(
                            title = if (isCurrentUser) stringResource(R.string.your_recipes)
                            else stringResource(R.string.users_recipes, profile.username),
                            recipes = ownRecipes,
                            onRecipeClick = onRecipeClick,
                            onFavoriteToggle = null,
                            isCurrentUser = isCurrentUser,
                            stringResource(R.string.no_recipes_yet),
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