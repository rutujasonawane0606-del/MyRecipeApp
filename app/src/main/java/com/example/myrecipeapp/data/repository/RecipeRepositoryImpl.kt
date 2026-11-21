package com.example.myrecipeapp.data.repository

import com.example.myrecipeapp.data.local.RecipeLocalStorage
import com.example.myrecipeapp.data.local.ShoppingItem
import com.example.myrecipeapp.data.remote.FirestoreRecipeService
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.dto.AddRecipeRequest
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.domain.repository.RecipeRepository

class RecipeRepositoryImpl(
    private val apiService: RecipeAPIService,
    private val localStorage: RecipeLocalStorage = RecipeLocalStorage(),
    private val firestoreService: FirestoreRecipeService = FirestoreRecipeService()
) : RecipeRepository {

    override fun getDeviceId(): String = localStorage.getOrCreateDeviceId()

    override suspend fun getAllRecipes(): List<RecipeDTO> {
        val deviceId = localStorage.getOrCreateDeviceId()
        val firestoreRecipes = try {
            firestoreService.getCustomRecipes(deviceId)
        } catch (e: Exception) {
            emptyList()
        }

        // Cache firestore recipes locally so they are always available offline
        firestoreRecipes.forEach { localStorage.saveCustomRecipe(it) }

        // Merge both firestore and local recipes, filtering out any foreign private recipes
        val localRecipes = localStorage.getCustomRecipes().filter {
            !it.isPrivate || it.creatorId.isBlank() || it.creatorId == deviceId
        }
        val customRecipes = (firestoreRecipes + localRecipes).distinctBy { it.id }

        return try {
            val remoteRecipes = apiService.getALlRecipes().recipes
            (customRecipes + remoteRecipes).distinctBy { it.id }.map { applyRatingOverride(it) }
        } catch (e: Exception) {
            if (customRecipes.isNotEmpty()) {
                customRecipes.distinctBy { it.id }.map { applyRatingOverride(it) }
            } else {
                throw e
            }
        }
    }

    override suspend fun getRecipeById(id: Int): RecipeDTO {
        val localMatch = localStorage.getCustomRecipes().find { it.id == id }
        if (localMatch != null) {
            return applyRatingOverride(localMatch)
        }
        val remote = apiService.getALlRecipesById(id)
        return applyRatingOverride(remote)
    }

    private fun applyRatingOverride(recipe: RecipeDTO): RecipeDTO {
        val override = localStorage.getRecipeRatingOverride(recipe.id)
        return if (override != null) {
            recipe.copy(rating = override.first, reviewCount = override.second)
        } else {
            recipe
        }
    }

    override suspend fun addRecipe(request: AddRecipeRequest): RecipeDTO {
        val deviceId = localStorage.getOrCreateDeviceId()
        val recipeToSave = RecipeDTO(
            caloriesPerServing = request.caloriesPerServing,
            cookTimeMinutes = request.cookTimeMinutes,
            cuisine = request.cuisine,
            difficulty = request.difficulty,
            id = 0,
            image = request.image,
            ingredients = request.ingredients,
            instructions = request.instructions,
            mealType = request.mealType,
            name = request.name,
            prepTimeMinutes = request.prepTimeMinutes,
            rating = 5.0,
            reviewCount = 1,
            servings = request.servings,
            tags = request.tags,
            isPrivate = request.isPrivate,
            creatorId = request.creatorId.ifBlank { deviceId }
        )

        val savedLocal = localStorage.saveCustomRecipe(recipeToSave)

        try {
            firestoreService.saveRecipe(savedLocal)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return savedLocal
    }

    override suspend fun updateRecipe(id: Int, request: AddRecipeRequest): RecipeDTO {
        val existing = getRecipeById(id)
        val deviceId = localStorage.getOrCreateDeviceId()
        val updated = existing.copy(
            name = request.name,
            cuisine = request.cuisine,
            difficulty = request.difficulty,
            prepTimeMinutes = request.prepTimeMinutes,
            cookTimeMinutes = request.cookTimeMinutes,
            servings = request.servings,
            caloriesPerServing = request.caloriesPerServing,
            ingredients = request.ingredients,
            instructions = request.instructions,
            mealType = request.mealType,
            tags = request.tags,
            image = request.image,
            isPrivate = request.isPrivate,
            creatorId = if (existing.creatorId.isNotBlank()) existing.creatorId else deviceId
        )
        localStorage.updateCustomRecipe(updated)
        try {
            firestoreService.saveRecipe(updated)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return updated
    }

    override suspend fun deleteRecipe(id: Int): Boolean {
        val localDeleted = localStorage.deleteCustomRecipe(id)
        try {
            firestoreService.deleteRecipe(id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return localDeleted
    }

    override fun isCustomRecipe(id: Int): Boolean = localStorage.isCustomRecipe(id)

    override fun getFavoriteIds(): Set<Int> = localStorage.getFavoriteIds()

    override fun toggleFavorite(recipeId: Int): Boolean = localStorage.toggleFavorite(recipeId)

    override fun isFavorite(recipeId: Int): Boolean = localStorage.isFavorite(recipeId)

    // Rating
    override suspend fun updateRecipeRating(id: Int, newRating: Double, newReviewCount: Int) {
        localStorage.updateRecipeRating(id, newRating, newReviewCount)
        try {
            firestoreService.updateRecipeRating(id, newRating, newReviewCount)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getUserRating(recipeId: Int): Int = localStorage.getUserRating(recipeId)

    override fun saveUserRating(recipeId: Int, rating: Int) = localStorage.saveUserRating(recipeId, rating)

    // Shopping List
    override fun getShoppingList(): List<ShoppingItem> = localStorage.getShoppingList()

    override fun addShoppingItems(items: List<ShoppingItem>) = localStorage.addShoppingItems(items)

    override fun addShoppingItem(name: String, recipeName: String?): ShoppingItem =
        localStorage.addShoppingItem(name, recipeName)

    override fun toggleShoppingItem(id: String): Boolean = localStorage.toggleShoppingItem(id)

    override fun removeShoppingItem(id: String) = localStorage.removeShoppingItem(id)

    override fun clearCompletedShoppingItems() = localStorage.clearCompletedShoppingItems()
}
