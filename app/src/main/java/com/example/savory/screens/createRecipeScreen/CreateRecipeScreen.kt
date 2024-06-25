// CreateRecipeScreen.kt
// This file contains the main UI for the Create Recipe screen.
// Last change: 25.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory.screens.createRecipeScreen

import SectionHeader
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.savory.R
import com.example.savory.models.Recipe
import com.example.savory.screens.createRecipeScreen.widgets.CategoryDropdown
import com.example.savory.screens.createRecipeScreen.widgets.DynamicInputList
import com.example.savory.screens.createRecipeScreen.widgets.ImagePicker
import com.example.savory.screens.createRecipeScreen.widgets.RecipeTextField
import org.koin.androidx.compose.getViewModel
import java.io.File

@Composable
fun CreateRecipeScreen(
    navController: NavController,
    context: Context = LocalContext.current,
    createRecipeViewModel: CreateRecipeViewModel = getViewModel()
) {
    val imageUriState = createRecipeViewModel.imageUriState
    val categories by createRecipeViewModel.categories

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf(listOf("")) }
    var instructions by remember { mutableStateOf(listOf("")) }
    var category by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var prepTime by remember { mutableStateOf("") }
    var cookTime by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("") }

    val isLoading by createRecipeViewModel.isLoading.collectAsState()

    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        createRecipeViewModel.updateImageUri(uri)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempImageUri?.let { uri ->
                createRecipeViewModel.updateImageUri(uri)
            }
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            tempImageUri?.let { uri ->
                takePictureLauncher.launch(uri)
            }
        } else {
            Toast.makeText(
                context,
                context.getString(R.string.camera_permission_is_needed_to_take_a_photo),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val focusManager = LocalFocusManager.current

    fun getTemporaryFileUri(context: Context): Uri {
        val tempFile = File.createTempFile("temp_image", ".jpg", context.cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
    }

    tempImageUri = remember { getTemporaryFileUri(context) }

    fun validateInputs(): Boolean {
        return title.isNotBlank() &&
                description.isNotBlank() &&
                ingredients.isNotEmpty() &&
                ingredients.all { it.isNotBlank() } &&
                instructions.isNotEmpty() &&
                instructions.all { it.isNotBlank() } &&
                category.isNotBlank() &&
                prepTime.isNotBlank() &&
                cookTime.isNotBlank() &&
                servings.isNotBlank()
    }

    fun createRecipe() {
        var recipe = Recipe()
        recipe = recipe.copy(title = title,
            description = description,
            category = category,
            prepTime = prepTime.toIntOrNull() ?: 0,
            cookTime = cookTime.toIntOrNull() ?: 0,
            servings = servings,
            ingredients = ingredients,
            instructions = instructions,
            tags = tags.split(",").map { it.trim() })

        createRecipeViewModel.createRecipe(recipe = recipe, onSuccess = {
            Toast.makeText(context, "Recipe Created", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }, onFailure = { exception ->
            Toast.makeText(context, exception.message, Toast.LENGTH_SHORT).show()
        })
    }


    if (isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.create_recipe),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            ImagePicker(
                imageUri = imageUriState.value,
                onImagePicked = { pickImageLauncher.launch("image/*") },
                onCameraCapture = {
                    val permissionCheckResult = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    )
                    if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                        tempImageUri?.let { uri ->
                            takePictureLauncher.launch(uri)
                        }
                    } else {
                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            SectionHeader(stringResource(R.string.basic_information))
            RecipeTextField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(R.string.title)
            )
            RecipeTextField(
                value = description,
                onValueChange = { description = it },
                label = stringResource(R.string.description)
            )
            CategoryDropdown(categories = categories,
                selectedCategory = category,
                onCategorySelected = { category = it })

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(stringResource(id = R.string.ingredients))
            DynamicInputList(
                items = ingredients,
                onItemsChanged = { ingredients = it },
                label = stringResource(R.string.ingredient)
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(stringResource(id = R.string.instructions))
            DynamicInputList(
                items = instructions,
                onItemsChanged = { instructions = it },
                label = stringResource(
                    R.string.instruction
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(stringResource(R.string.additional_details))
            RecipeTextField(
                value = tags,
                onValueChange = { tags = it },
                label = stringResource(R.string.tags_comma_separated)
            )

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RecipeTextField(
                    value = prepTime,
                    onValueChange = { prepTime = it },
                    label = stringResource(R.string.prep_time_min),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                RecipeTextField(
                    value = cookTime,
                    onValueChange = { cookTime = it },
                    label = stringResource(R.string.cook_time_min),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            RecipeTextField(
                value = servings,
                onValueChange = { servings = it },
                label = stringResource(R.string.servings),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (validateInputs()
                    ) {
                        createRecipe()
                    } else {
                        Toast.makeText(
                            context,
                            context.getString(R.string.please_fill_in_all_fields),
                            Toast.LENGTH_SHORT
                        )
                            .show()
                    }
                }, modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(stringResource(R.string.create_recipe))
            }
        }
    }

}