package com.example.myrecipeapp.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipeapp.data.local.ShoppingItem
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.data.remote.ktorClient
import com.example.myrecipeapp.data.repository.RecipeRepositoryImpl
import com.example.myrecipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.launch
import java.util.UUID

class RecipeDetailsViewModel : ViewModel() {

    private val repository: RecipeRepository =
        RecipeRepositoryImpl(apiService = RecipeAPIService(ktorClient.client))

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var recipe by mutableStateOf<RecipeDTO?>(null)
        private set

    var isFavorite by mutableStateOf(false)
        private set

    var isCustomRecipe by mutableStateOf(false)
        private set

    // Portion / Serving scaler state
    var currentServings by mutableIntStateOf(4)
        private set

    // User's own rating for this recipe (0 if not rated yet, 1..5 if rated)
    var userRating by mutableIntStateOf(0)
        private set

    fun fetchRecipeDetail(id: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            isFavorite = repository.isFavorite(id)
            isCustomRecipe = repository.isCustomRecipe(id)
            userRating = repository.getUserRating(id)
            try {
                val fetched = repository.getRecipeById(id)
                recipe = fetched
                currentServings = if (fetched.servings > 0) fetched.servings else 4
            } catch (e: Exception) {
                errorMessage = e.message ?: "An unexpected error occurred"
            } finally {
                isLoading = false
            }
        }
    }

    fun rateRecipe(selectedRating: Int) {
        val current = recipe ?: return
        val previousUserRating = userRating
        userRating = selectedRating
        repository.saveUserRating(current.id, selectedRating)

        // Compute updated rating and review count
        val newReviewCount: Int
        val newRatingVal: Double

        if (previousUserRating == 0) {
            // First time rating by this user
            newReviewCount = if (current.reviewCount > 0) current.reviewCount + 1 else 1
            val totalScore = (current.rating * current.reviewCount) + selectedRating
            newRatingVal = Math.round((totalScore / newReviewCount) * 10.0) / 10.0
        } else {
            // User updating their previous rating
            newReviewCount = if (current.reviewCount > 0) current.reviewCount else 1
            val totalScore = (current.rating * newReviewCount) - previousUserRating + selectedRating
            newRatingVal = Math.round((totalScore / newReviewCount) * 10.0) / 10.0
        }

        val updated = current.copy(
            rating = newRatingVal.coerceIn(1.0, 5.0),
            reviewCount = newReviewCount
        )
        recipe = updated

        viewModelScope.launch {
            try {
                repository.updateRecipeRating(current.id, updated.rating, updated.reviewCount)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun incrementServings() {
        if (currentServings < 50) currentServings++
    }

    fun decrementServings() {
        if (currentServings > 1) currentServings--
    }

    fun toggleFavorite() {
        val id = recipe?.id ?: return
        isFavorite = repository.toggleFavorite(id)
    }

    fun deleteRecipe(onSuccess: () -> Unit) {
        val id = recipe?.id ?: return
        viewModelScope.launch {
            repository.deleteRecipe(id)
            onSuccess()
        }
    }

    fun addAllToShoppingList(scaledIngredients: List<String>): Int {
        val r = recipe ?: return 0
        val items = scaledIngredients.map {
            ShoppingItem(
                id = UUID.randomUUID().toString(),
                name = it,
                isChecked = false,
                recipeName = r.name
            )
        }
        repository.addShoppingItems(items)
        return items.size
    }

    fun addSingleIngredientToShoppingList(ingredient: String): Boolean {
        val r = recipe ?: return false
        repository.addShoppingItem(ingredient, r.name)
        return true
    }
}
