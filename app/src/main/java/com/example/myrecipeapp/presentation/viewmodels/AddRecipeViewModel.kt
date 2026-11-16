package com.example.myrecipeapp.presentation.viewmodels

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.dto.AddRecipeRequest
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.data.remote.ktorClient
import com.example.myrecipeapp.data.repository.RecipeRepositoryImpl
import com.example.myrecipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.launch
import java.io.File

class AddRecipeViewModel : ViewModel() {

    private val repository: RecipeRepository =
        RecipeRepositoryImpl(apiService = RecipeAPIService(ktorClient.client))

    var editingRecipeId by mutableStateOf<Int?>(null)
        private set

    val isEditing: Boolean
        get() = editingRecipeId != null

    var name by mutableStateOf("")
    var cuisine by mutableStateOf("")
    var difficulty by mutableStateOf("Easy")
    var prepTime by mutableStateOf("15")
    var cookTime by mutableStateOf("20")
    var servings by mutableStateOf("4")
    var calories by mutableStateOf("300")
    var selectedMealType by mutableStateOf("Dinner")
    var imageUri by mutableStateOf("")
    var isPrivate by mutableStateOf(false)

    val ingredients = mutableStateListOf<String>()
    var currentIngredient by mutableStateOf("")

    val instructions = mutableStateListOf<String>()
    var currentInstruction by mutableStateOf("")

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    fun initForEdit(recipeId: Int) {
        if (editingRecipeId == recipeId) return
        editingRecipeId = recipeId
        viewModelScope.launch {
            try {
                val r = repository.getRecipeById(recipeId)
                name = r.name
                cuisine = r.cuisine
                difficulty = r.difficulty
                prepTime = r.prepTimeMinutes.toString()
                cookTime = r.cookTimeMinutes.toString()
                servings = r.servings.toString()
                calories = r.caloriesPerServing.toString()
                selectedMealType = r.mealType.firstOrNull() ?: "Dinner"
                imageUri = if (r.image == "https://cdn.dummyjson.com/recipe-images/1.webp" && r.id > 100) "" else r.image
                isPrivate = r.isPrivate
                ingredients.clear()
                ingredients.addAll(r.ingredients)
                instructions.clear()
                instructions.addAll(r.instructions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setImageFromUri(context: Context, uri: Uri) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val file = File(context.filesDir, "recipe_${System.currentTimeMillis()}.jpg")
                file.outputStream().use { output ->
                    inputStream.copyTo(output)
                }
                imageUri = file.absolutePath
            } else {
                imageUri = uri.toString()
            }
        } catch (e: Exception) {
            imageUri = uri.toString()
        }
    }

    fun clearImage() {
        imageUri = ""
    }

    fun addIngredient() {
        if (currentIngredient.isNotBlank()) {
            ingredients.add(currentIngredient.trim())
            currentIngredient = ""
        }
    }

    fun removeIngredient(index: Int) {
        if (index in ingredients.indices) {
            ingredients.removeAt(index)
        }
    }

    fun addInstruction() {
        if (currentInstruction.isNotBlank()) {
            instructions.add(currentInstruction.trim())
            currentInstruction = ""
        }
    }

    fun removeInstruction(index: Int) {
        if (index in instructions.indices) {
            instructions.removeAt(index)
        }
    }

    fun submitRecipe(onSuccess: () -> Unit) {
        if (name.isBlank()) {
            errorMessage = "Please enter recipe name"
            return
        }
        if (cuisine.isBlank()) {
            errorMessage = "Please enter cuisine"
            return
        }
        if (ingredients.isEmpty()) {
            errorMessage = "Please add at least one ingredient"
            return
        }
        if (instructions.isEmpty()) {
            errorMessage = "Please add at least one instruction step"
            return
        }

        val prepTimeInt = prepTime.toIntOrNull() ?: 15
        val cookTimeInt = cookTime.toIntOrNull() ?: 20
        val servingsInt = servings.toIntOrNull() ?: 4
        val caloriesInt = calories.toIntOrNull() ?: 300

        val request = AddRecipeRequest(
            name = name.trim(),
            cuisine = cuisine.trim(),
            difficulty = difficulty,
            prepTimeMinutes = prepTimeInt,
            cookTimeMinutes = cookTimeInt,
            servings = servingsInt,
            caloriesPerServing = caloriesInt,
            ingredients = ingredients.toList(),
            instructions = instructions.toList(),
            mealType = listOf(selectedMealType),
            tags = listOf(cuisine.trim(), difficulty),
            image = imageUri.trim(),
            isPrivate = isPrivate,
            creatorId = repository.getDeviceId()
        )

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val editId = editingRecipeId
                if (editId != null) {
                    repository.updateRecipe(editId, request)
                } else {
                    repository.addRecipe(request)
                }
                isSuccess = true
                onSuccess()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to save recipe. Please try again."
            } finally {
                isLoading = false
            }
        }
    }
}
