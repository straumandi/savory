package com.example.savory.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController


@Composable
fun HomeScreen(
    navController: NavController,
    context: Context = LocalContext.current
) {
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    Column {
        // Search Bar
        BasicTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(Color.LightGray, shape = MaterialTheme.shapes.small)
                .padding(8.dp),
            decorationBox = { innerTextField ->
                Row(Modifier.padding(8.dp)) {
                    if (searchText.text.isEmpty()) {
                        Text("Search recipes", color = Color.Gray)
                    }
                    innerTextField()
                }
            }
        )

        // Horizontal swipeable filters
        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("Salad", "Breakfast", "Appetizer")) { filter ->
                Button(onClick = { /* TODO: Handle filter click */ }) {
                    Text(filter)
                }
            }
        }

        // Horizontal swipeable card layout
        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(10) { index ->
                Card(
                    modifier = Modifier
                        .width(200.dp)
                        .height(250.dp)
                        .padding(8.dp)
                ) {
                    // TODO: Replace with actual recipe content
                    Box(Modifier.fillMaxSize()) {
                        Text("Recipe $index", Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}