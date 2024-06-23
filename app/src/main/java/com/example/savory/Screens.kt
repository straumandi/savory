package com.example.savory

/*
 * A sealed class is a special type of class in Kotlin
 * that is used to represent a restricted hierarchy of classes,
 * where each subclass is known and predefined.
 */
sealed class Screens(val route: String) {
    object Home : Screens("home_route")
    object Profile : Screens("profile_route?userId={userId}") {
        fun createRoute(userId: String? = null): String {
            val route = userId?.let { "profile_route?userId=$it" } ?: "profile_route"
            return route
        }
    }

    object ProfileEdit : Screens("profile_edit_route")
    object Create : Screens("create_route")
    object RecipeDetail : Screens("recipe_detail_route/{recipeId}") {
        fun createRoute(recipeId: String?) = "recipe_detail_route/$recipeId"
    }

    object Login : Screens("login_route")
    object Register : Screens("register_route")
    object ForgotPassword : Screens("forgot_password_route")
    object Splash : Screens("splash_route")
}