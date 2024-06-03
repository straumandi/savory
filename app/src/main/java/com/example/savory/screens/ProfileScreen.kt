package com.example.savory.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter

@Composable
fun ProfileScreen(
    navController: NavController,
    context: Context = LocalContext.current
) {
    // Mock data, replace with actual data fetching logic
    val userId = "12345"
    val username = "JohnDoe"
    val email = "john.doe@example.com"
    val profilePicture = "https://img.freepik.com/fotos-premium/foto-leeres-holzdock-in-einem-see-waehrend-eines-atemberaubenden-sonnenuntergangs-ein-kuehler-hintergrund-friedliche-landschaft_136558-70957.jpg?w=2000"
    val bio = "Food lover and home cook."
    val followersCount = 150
    val followingCount = 100
    val createdAt = "2021-01-01"
    val updatedAt = "2021-06-01"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Picture
        Image(
            painter = rememberAsyncImagePainter(profilePicture),
            contentDescription = null,
            modifier = Modifier
                .size(128.dp)
                .padding(16.dp),
            contentScale = ContentScale.Crop
        )

        // Username
        Text(
            text = username,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )

        // Email
        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Bio
        Text(
            text = bio,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Followers and Following Count
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = followersCount.toString(), fontWeight = FontWeight.Bold)
                Text(text = "Followers", color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = followingCount.toString(), fontWeight = FontWeight.Bold)
                Text(text = "Following", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Timestamps
        Text(
            text = "Joined on $createdAt",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Last updated on $updatedAt",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}
