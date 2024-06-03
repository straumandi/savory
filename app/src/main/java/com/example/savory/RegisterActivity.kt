package com.example.savory

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.savory.screens.RegisterScreen
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class RegisterActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setContent {
            RegisterScreen(onRegister = { email, username, password ->
                registerUser(email, password, username)
            })
        }
    }

    private fun registerUser(email: String, username: String, password: String) {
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
                            .addOnSuccessListener {
                                val intent = Intent(this, MainActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener {
                                println("Failed to register user data")
                            }
                    }
                } else {
                    println("Failed to register user")
                }
            }
    }
}