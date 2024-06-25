// ProfileService.kt
// This file contains the ProfileService class that is responsible for fetching and updating user data from Firestore.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.services

import android.net.Uri
import com.example.savory.models.Recipe
import com.example.savory.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.toObject
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class ProfileService(
    private val db: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val storageRef: FirebaseStorage
) {

    fun fetchUserById(
        userId: String,
        onSuccess: (User) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }

                val user = snapshot?.toObject(User::class.java)
                if (user != null) {
                    onSuccess(user)
                } else {
                    onFailure(Exception("User not found"))
                }
            }
    }

    fun updateUser(
        updatedUser: User,
        onSuccess: (successMessage: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    ) {
        firebaseAuth.currentUser?.uid?.let { uid ->
            db.collection("users").document(uid)
                .set(updatedUser, SetOptions.merge())
                .addOnSuccessListener {
                    onSuccess("Profile updated successfully")
                }
                .addOnFailureListener { e ->
                    e.localizedMessage?.let { onFailure(it) }
                }
        }
    }

    suspend fun updateImageAndProfile(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        try {
            val userId = firebaseAuth.currentUser?.uid ?: throw Exception("User not authenticated")
            val imageRef = storageRef.reference.child("profile_pictures/$userId")
            val uploadTask = imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await().toString()
            val userDoc = db.collection("users").document(userId).get().await()
            val user = userDoc.toObject<User>()
            if (user != null) {
                val updatedUser = user.copy(profilePicture = downloadUrl)
                updateUser(updatedUser, onSuccess, onFailure)
            } else {
                throw Exception("User not found")
            }
        } catch (e: Exception) {
            onFailure(e.localizedMessage ?: "An error occurred")
        }
    }

    fun fetchFavoriteRecipes(
        userId: String,
        onSuccess: (List<Recipe>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("users").document(userId).collection("favorites")
            .addSnapshotListener { favoritesSnapshot, exception ->
                if (exception != null) {
                    onFailure(exception)
                    return@addSnapshotListener
                }

                val favoriteRecipeIds = favoritesSnapshot?.documents?.map { it.id }.orEmpty()
                if (favoriteRecipeIds.isEmpty()) {
                    onSuccess(emptyList())
                    return@addSnapshotListener
                }

                db.collection("recipes")
                    .whereIn(FieldPath.documentId(), favoriteRecipeIds)
                    .get()
                    .addOnSuccessListener { recipesSnapshot ->
                        val favoriteRecipes = recipesSnapshot.documents.map {
                            it.toObject(Recipe::class.java)!!.copy(
                                isFavorite = true,
                                recipeId = it.id,
                            )
                        }
                        onSuccess(favoriteRecipes)
                    }
                    .addOnFailureListener { onFailure(it) }
            }
    }

    fun followUser(
        currentUserId: String,
        targetUserId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val batch = db.batch()
        val currentUserRef = db.collection("users").document(currentUserId)
        val targetUserRef = db.collection("users").document(targetUserId)

        batch.update(currentUserRef, "following", FieldValue.arrayUnion(targetUserId))
        batch.update(currentUserRef, "followingCount", FieldValue.increment(1))
        batch.update(targetUserRef, "followers", FieldValue.arrayUnion(currentUserId))
        batch.update(targetUserRef, "followersCount", FieldValue.increment(1))

        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun unfollowUser(
        currentUserId: String,
        targetUserId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val batch = db.batch()
        val currentUserRef = db.collection("users").document(currentUserId)
        val targetUserRef = db.collection("users").document(targetUserId)

        batch.update(currentUserRef, "following", FieldValue.arrayRemove(targetUserId))
        batch.update(currentUserRef, "followingCount", FieldValue.increment(-1))
        batch.update(targetUserRef, "followers", FieldValue.arrayRemove(currentUserId))
        batch.update(targetUserRef, "followersCount", FieldValue.increment(-1))

        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun isFollowing(
        currentUserId: String,
        targetUserId: String,
        onResult: (Boolean) -> Unit
    ) {
        db.collection("users").document(currentUserId)
            .get()
            .addOnSuccessListener { document ->
                val user = document.toObject<User>()
                onResult(user?.following?.contains(targetUserId) == true)
            }
            .addOnFailureListener { onResult(false) }
    }

    fun fetchOwnRecipes(
        userId: String,
        onSuccess: (List<Recipe>) -> Unit,
        onFailure: (Exception) -> Unit,
    ) {
        db.collection("recipes")
            .whereEqualTo("authorId", userId)
            .get()
            .addOnSuccessListener { recipesSnapshot ->
                val ownRecipes = recipesSnapshot.documents.map {
                    it.toObject(Recipe::class.java)!!.copy(
                        recipeId = it.id,
                    )
                }
                onSuccess(ownRecipes)
            }
            .addOnFailureListener { onFailure(it) }
    }
}
