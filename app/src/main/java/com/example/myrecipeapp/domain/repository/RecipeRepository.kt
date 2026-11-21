package com.example.myrecipeapp.domain.repository

import com.example.myrecipeapp.data.local.ShoppingItem
import com.example.myrecipeapp.data.remote.dto.AddRecipeRequest
import com.example.myrecipeapp.data.remote.dto.RecipeDTO

interface RecipeRepository {

    suspend fun getAllRecipes(): List<RecipeDTO>

    suspend fun getRecipeById(id: Int): RecipeDTO

    suspend fun addRecipe(request: AddRecipeRequest): RecipeDTO

    suspend fun updateRecipe(id: Int, request: AddRecipeRequest): RecipeDTO

    suspend fun deleteRecipe(id: Int): Boolean

    fun isCustomRecipe(id: Int): Boolean

    fun getDeviceId(): String

    fun getFavoriteIds(): Set<Int>

    fun toggleFavorite(recipeId: Int): Boolean

    fun isFavorite(recipeId: Int): Boolean

    // Rating
    suspend fun updateRecipeRating(id: Int, newRating: Double, newReviewCount: Int)

    fun getUserRating(recipeId: Int): Int

    fun saveUserRating(recipeId: Int, rating: Int)

    // Shopping List
    fun getShoppingList(): List<ShoppingItem>

    fun addShoppingItems(items: List<ShoppingItem>)

    fun addShoppingItem(name: String, recipeName: String? = null): ShoppingItem

    fun toggleShoppingItem(id: String): Boolean

    fun removeShoppingItem(id: String)

    fun clearCompletedShoppingItems()
}
