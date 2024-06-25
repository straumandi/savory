// User.kt
// This file contains the model for Users.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.models

import java.util.Date

data class User(
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val profilePicture: String? = null,
    val bio: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList(),
    val createdAt: Date? = null,
    val updatedAt: Date? = null
)
