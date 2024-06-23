package com.example.savory.services

import android.net.Uri
import com.example.savory.models.User
import com.google.firebase.auth.FirebaseAuth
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
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = document.toObject(User::class.java)
                    user?.let { onSuccess(it) }
                } else {
                    onFailure(Exception("User not found"))
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
    
    fun fetchUser(
        onSuccess: (User) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firebaseAuth.currentUser?.let { currentUser ->
            db.collection("users").document(currentUser.uid)
                .addSnapshotListener { snapshot, exception ->
                    if (exception != null) {
                        onFailure(exception)
                    } else if (snapshot != null && snapshot.exists()) {
                        val user = snapshot.toObject<User>()
                        user?.let {
                            onSuccess(it)
                        }
                    } else {
                        onFailure(Exception("User not found"))
                    }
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
}
