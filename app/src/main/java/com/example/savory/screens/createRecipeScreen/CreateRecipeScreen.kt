package com.example.savory.screens.createRecipeScreen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.savory.R
import com.example.savory.models.Recipe
import com.example.savory.ui.theme.Primary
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
    var selectedCategory by remember { mutableStateOf("") }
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
                "Camera permission is needed to take a photo",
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
                text = "Create Recipe",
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

            SectionHeader("Basic Information")
            RecipeTextField(value = title, onValueChange = { title = it }, label = "Title")
            RecipeTextField(
                value = description, onValueChange = { description = it }, label = "Description"
            )
            CategoryDropdown(categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it })

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Ingredients")
            DynamicInputList(
                items = ingredients, onItemsChanged = { ingredients = it }, label = "Ingredient"
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Instructions")
            DynamicInputList(
                items = instructions, onItemsChanged = { instructions = it }, label = "Instruction"
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Additional Details")
            RecipeTextField(
                value = tags, onValueChange = { tags = it }, label = "Tags (comma separated)"
            )

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RecipeTextField(
                    value = prepTime,
                    onValueChange = { prepTime = it },
                    label = "Prep Time (min)",
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                RecipeTextField(
                    value = cookTime,
                    onValueChange = { cookTime = it },
                    label = "Cook Time (min)",
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            RecipeTextField(
                value = servings,
                onValueChange = { servings = it },
                label = "Servings",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (validateInputs(
                            title,
                            description,
                            ingredients,
                            instructions,
                            selectedCategory,
                            prepTime,
                            cookTime,
                            servings,
                        )
                    ) {
                        createRecipe(
                            createRecipeViewModel,
                            navController,
                            context,
                            title,
                            description,
                            ingredients,
                            instructions,
                            selectedCategory,
                            tags,
                            prepTime,
                            cookTime,
                            servings
                        )
                    } else {
                        Toast.makeText(context, "Please fill in all fields.", Toast.LENGTH_SHORT)
                            .show()
                    }
                }, modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Create Recipe")
            }
        }
    }

}

@Composable
fun SectionHeader(title: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Divider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)
    }
}

@Composable
fun ImagePicker(
    imageUri: Uri?,
    onImagePicked: () -> Unit,
    onCameraCapture: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = stringResource(R.string.recipe_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = stringResource(R.string.add_photo),
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.Center)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onImagePicked) {
                Text("Gallery")
            }
            Button(onClick = onCameraCapture) {
                Text("Camera")
            }
        }
    }
}

@Composable
fun RecipeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        keyboardOptions = keyboardOptions
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    categories: List<String>, selectedCategory: String, onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var textFieldValue by remember { mutableStateOf(selectedCategory) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = {
                textFieldValue = it
                onCategorySelected(it)
            },
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { category ->
                DropdownMenuItem(text = { Text(category) }, onClick = {
                    textFieldValue = category
                    onCategorySelected(category)
                    expanded = false
                })
            }
        }
    }
}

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
                contentDescription = "Add $label",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add $label")
        }
    }
}

fun validateInputs(
    title: String,
    description: String,
    ingredients: List<String>,
    instructions: List<String>,
    category: String,
    prepTime: String,
    cookTime: String,
    servings: String
): Boolean {
    return title.isNotBlank() && description.isNotBlank() && ingredients.isNotEmpty() && ingredients.all { it.isNotBlank() } && instructions.isNotEmpty() && instructions.all { it.isNotBlank() } && category.isNotBlank() && prepTime.isNotBlank() && cookTime.isNotBlank() && servings.isNotBlank()
}

fun createRecipe(
    viewModel: CreateRecipeViewModel,
    navController: NavController,
    context: Context,
    title: String,
    description: String,
    ingredients: List<String>,
    instructions: List<String>,
    category: String,
    tags: String,
    prepTime: String,
    cookTime: String,
    servings: String
) {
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

    viewModel.createRecipe(recipe = recipe, onSuccess = {
        Toast.makeText(context, "Recipe Created", Toast.LENGTH_SHORT).show()
        navController.popBackStack()
    }, onFailure = { exception ->
        Toast.makeText(context, exception.message, Toast.LENGTH_SHORT).show()
    })
}