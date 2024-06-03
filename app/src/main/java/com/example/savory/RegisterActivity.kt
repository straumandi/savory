package com.example.savory

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.savory.screens.RegisterScreen
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class RegisterActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var isLoading by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setContent {
            RegisterScreen(
                onRegister = { email, username, password ->
                    isLoading = true
                    registerUser(email, password, username)
                },
                onLoginClicked = {
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                },
                isLoading = isLoading,
                errorMessage = errorMessage,
            )
        }
    }

    private fun registerUser(email: String, password: String, username: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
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
                            .addOnCompleteListener(this) { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    val intent = Intent(this, MainActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                } else {
                                    errorMessage = task.exception?.localizedMessage
                                }
                            }
                    }
                } else {
                    isLoading = false
                    errorMessage = task.exception?.localizedMessage
                }
            }
    }
}