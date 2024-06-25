// Recipe.kt
// This file contains the dynamic input list composable which is used in the RecipeCreationScreen
// to add ingredients to a recipe in the CreateRecipeScreen.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.createRecipeScreen.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.savory.R
import com.example.savory.ui.theme.Primary

@Composable
fun DynamicInputList(
    items: List<String>, onItemsChanged: (List<String>) -> Unit, label: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
            ) {
                RecipeTextField(
                    value = item, onValueChange = { newValue ->
                        val newList = items.toMutableList()
                        newList[index] = newValue
                        onItemsChanged(newList)
                    }, label = "$label ${index + 1}", modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val newList = items.toMutableList()
                        newList.removeAt(index)
                        onItemsChanged(newList)
                    }, colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Primary, contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.remove))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedButton(
            onClick = { onItemsChanged(items + "") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Primary
            ),
            border = BorderStroke(1.dp, Primary)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = stringResource(R.string.add, label),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.add, label))
        }
    }
}