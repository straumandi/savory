package com.example.savory.screens.profileScreen

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savory.models.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel : ViewModel() {
    private val _profileData = mutableStateOf<User?>(null)
    val profileData: State<User?> = _profileData
    var isLoading = mutableStateOf(true)
    var errorMessage = mutableStateOf<String?>(null)
    var successMessage = mutableStateOf<String?>(null)
    private val storageRef = FirebaseStorage.getInstance().reference

    init {
        fetchUserProfile()
    }

    private fun fetchUserProfile() {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                Firebase.firestore.collection("users").document(user.uid)
                    .addSnapshotListener { snapshot, exception ->
                        if (exception != null) {
                            errorMessage.value = exception.localizedMessage
                            isLoading.value = false
                        } else if (snapshot != null && snapshot.exists()) {
                            _profileData.value = snapshot.toObject<User>()
                            isLoading.value = false
                        } else {
                            errorMessage.value = "User not found"
                            isLoading.value = false
                        }
                    }
            }
        }
    }

    fun updateUserProfile(updatedUser: User) {
        viewModelScope.launch {
            val auth = Firebase.auth
            auth.currentUser?.uid?.let { uid ->
                Firebase.firestore.collection("users").document(uid)
                    .set(updatedUser, SetOptions.merge())
                    .addOnSuccessListener {
                        successMessage.value = "Profile updated successfully"
                    }
                    .addOnFailureListener { e ->
                        errorMessage.value = e.localizedMessage
                    }
            }
        }
    }

    suspend fun uploadImageAndUpdateProfile(imageUri: Uri) {
        isLoading.value = true
        try {
            val userId = Firebase.auth.currentUser?.uid ?: throw Exception("User not authenticated")
            val imageRef = storageRef.child("profile_pictures/$userId")
            val uploadTask = imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await().toString()
            val updatedUser = _profileData.value?.copy(profilePicture = downloadUrl)
            if (updatedUser != null) {
                updateUserProfile(updatedUser)
            }
        } catch (e: Exception) {
            errorMessage.value = e.localizedMessage
        } finally {
            isLoading.value = false
        }
    }
}