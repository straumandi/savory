// AuthService.kt
// This file contains the AuthService class that is used to handle authentication related operations.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.services

import androidx.compose.runtime.mutableStateOf
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class AuthService(private val firebaseAuth: FirebaseAuth, private val db: FirebaseFirestore) {

    val isLoggedIn = mutableStateOf(firebaseAuth.currentUser != null)

    val currentUser get() = firebaseAuth.currentUser

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    isLoggedIn.value = true
                    onSuccess()
                } else {
                    task.exception?.let { onFailure(it) }
                }
            }
    }

    fun signOut() {
        firebaseAuth.signOut()
        isLoggedIn.value = false
    }

    fun registerUser(
        email: String,
        password: String,
        username: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    user?.let {
                        val uid = it.uid
                        val userData = hashMapOf(
                            "username" to username,
                            "email" to email,
                            "followersCount" to 0,
                            "followingCount" to 0,
                            "createdAt" to Timestamp(Date()),
                            "updatedAt" to Timestamp(Date())
                        )
                        db.collection("users").document(uid).set(userData)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    onComplete(true, null)
                                } else {
                                    onComplete(false, task.exception?.localizedMessage)
                                }
                            }
                    } ?: run {
                        onComplete(false, "User is null")
                    }
                } else {
                    onComplete(false, task.exception?.localizedMessage)
                }
            }
    }

    fun sendForgotPasswordEmail(
        email: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onFailure(task.exception!!)
                }
            }
    }
}
