package com.example.savory

/*
 * A sealed class is a special type of class in Kotlin
 * that is used to represent a restricted hierarchy of classes,
 * where each subclass is known and predefined.
 */
sealed class Screens(val route : String) {
    object Home : Screens("home_route")
    object Profile : Screens("profile_route")
    object Create : Screens("score_route")
}