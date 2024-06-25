// BottomNavigationBar.kt
// This file contains the BottomNavigationBar composable that is used to display the bottom navigation bar in the app. It also contains the logic for navigating between screens.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory

import SplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.savory.screens.createRecipeScreen.CreateRecipeScreen
import com.example.savory.screens.forgotPasswordScreen.ForgotPasswordScreen
import com.example.savory.screens.homeScreen.HomeScreen
import com.example.savory.screens.loginScreen.LoginScreen
import com.example.savory.screens.profileEditScreen.ProfileEditScreen
import com.example.savory.screens.profileScreen.ProfileScreen
import com.example.savory.screens.recipeDetailScreen.RecipeDetailScreen
import com.example.savory.screens.registerScreen.RegisterScreen
import com.example.savory.services.AuthService
import org.koin.androidx.compose.get
import org.koin.androidx.compose.getViewModel

@Composable
fun BottomNavigationBar(navBarViewModel: NavBarViewModel = getViewModel()) {
    var selectedItemIndex by rememberSaveable { mutableStateOf(0) }
    val navController = rememberNavController()
    val authService = get<AuthService>()
    val splashLoaded = rememberSaveable { mutableStateOf(false) }
    val isNavBarVisible by navBarViewModel.isNavBarVisible.observeAsState(true)

    fun checkUserStatusAndNavigate() {
        if (!authService.isLoggedIn.value) {
            navController.navigate(Screens.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        } else {
            navController.navigate(Screens.Home.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(navController) {
        navController.addOnDestinationChangedListener { _, destination, arguments ->
            when (destination.route) {
                Screens.Home.route -> {
                    selectedItemIndex = 0
                    navBarViewModel.setNavBarVisible(true)
                }

                Screens.Create.route -> {
                    selectedItemIndex = 1
                    navBarViewModel.setNavBarVisible(true)
                }

                Screens.Profile.route -> {
                    selectedItemIndex = 2
                    // Hide the navigation bar if viewing someone else's profile
                    val argumentUserId = arguments?.getString("userId")
                    navBarViewModel.setNavBarVisible(argumentUserId == null || argumentUserId == authService.currentUser?.uid)
                }

                else -> navBarViewModel.setNavBarVisible(false)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (authService.isLoggedIn.value && splashLoaded.value && isNavBarVisible)
                NavigationBar {
                    BottomNavigationItem(
                        homeText = stringResource(R.string.home),
                        createText = stringResource(R.string.create),
                        profileText = stringResource(R.string.profile)
                    ).bottomNavigationItems()
                        .forEachIndexed { index, navigationItem ->
                            NavigationBarItem(
                                selected = index == selectedItemIndex,
                                label = { Text(navigationItem.title) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (navigationItem.badgeCount !== null) {
                                                Badge { Text(text = navigationItem.badgeCount.toString()) }
                                            } else if (navigationItem.hasNews) {
                                                Badge()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector =
                                            if (index == selectedItemIndex) {
                                                navigationItem.selectedIcon
                                            } else navigationItem.unselectedIcon,
                                            contentDescription = navigationItem.title
                                        )
                                    }
                                },
                                onClick = {
                                    selectedItemIndex = index
                                    navController.navigate(navigationItem.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screens.Splash.route,
            modifier = Modifier.padding(paddingValues = paddingValues)
        ) {
            composable(Screens.Splash.route) {
                SplashScreen {
                    checkUserStatusAndNavigate()
                    splashLoaded.value = true
                }
            }
            composable(Screens.Login.route) { LoginScreen(navController = navController) }
            composable(Screens.Register.route) { RegisterScreen(navController = navController) }
            composable(Screens.ForgotPassword.route) { ForgotPasswordScreen(navController = navController) }
            composable(Screens.Home.route) { HomeScreen(navController = navController) }
            composable(Screens.Create.route) { CreateRecipeScreen(navController = navController) }
            composable(
                Screens.Profile.route,
                arguments = listOf(navArgument("userId") {
                    nullable = true; type = NavType.StringType
                })
            ) {
                ProfileScreen(
                    navController = navController,
                    userId = it.arguments?.getString("userId"),
                )
            }
            composable(Screens.ProfileEdit.route) { ProfileEditScreen(navController = navController) }
            composable(
                Screens.RecipeDetail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) {
                RecipeDetailScreen(
                    navController = navController,
                    recipeId = it.arguments?.getString("recipeId") ?: "",
                )
            }
        }
    }
}

