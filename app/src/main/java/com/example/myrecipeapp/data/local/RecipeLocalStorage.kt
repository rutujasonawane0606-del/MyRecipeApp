package com.example.myrecipeapp.data.local

import android.content.Context
import com.example.myrecipeapp.RecipeApplication
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class RecipeLocalStorage(
    private val context: Context = RecipeApplication.appContext
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    private val customRecipesFile = File(context.filesDir, "custom_recipes.json")
    private val shoppingListFile = File(context.filesDir, "shopping_list.json")
    private val prefs = context.getSharedPreferences("recipe_prefs", Context.MODE_PRIVATE)

    // --- Device / User Identity ---

    fun getOrCreateDeviceId(): String {
        var id = prefs.getString("user_device_id", null)
        if (id.isNullOrBlank()) {
            id = UUID.randomUUID().toString()
            prefs.edit().putString("user_device_id", id).apply()
        }
        return id
    }

    // --- Custom (Added) Recipes Persistence ---

    @Synchronized
    fun getCustomRecipes(): List<RecipeDTO> {
        if (!customRecipesFile.exists()) return emptyList()
        return try {
            val text = customRecipesFile.readText()
            if (text.isBlank()) emptyList() else json.decodeFromString(text)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun isCustomRecipe(recipeId: Int): Boolean {
        return getCustomRecipes().any { it.id == recipeId }
    }

    @Synchronized
    fun saveCustomRecipe(recipe: RecipeDTO): RecipeDTO {
        val current = getCustomRecipes().toMutableList()

        // Ensure unique ID for custom recipes
        val existingIds = current.map { it.id }.toSet()
        val finalRecipe = if (recipe.id == 0 || (existingIds.contains(recipe.id) && current.none { it.id == recipe.id })) {
            val nextId = (current.maxOfOrNull { it.id } ?: 50) + 1
            recipe.copy(id = nextId)
        } else {
            recipe
        }

        // If exists, replace in place, else add at top
        val existingIndex = current.indexOfFirst { it.id == finalRecipe.id }
        if (existingIndex >= 0) {
            current[existingIndex] = finalRecipe
        } else {
            current.add(0, finalRecipe)
        }

        try {
            customRecipesFile.writeText(json.encodeToString(current))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return finalRecipe
    }

    @Synchronized
    fun updateCustomRecipe(recipe: RecipeDTO): Boolean {
        val current = getCustomRecipes().toMutableList()
        val index = current.indexOfFirst { it.id == recipe.id }
        if (index >= 0) {
            current[index] = recipe
            try {
                customRecipesFile.writeText(json.encodeToString(current))
                return true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return false
    }

    @Synchronized
    fun deleteCustomRecipe(recipeId: Int): Boolean {
        val current = getCustomRecipes().toMutableList()
        val removed = current.removeAll { it.id == recipeId }
        if (removed) {
            try {
                customRecipesFile.writeText(json.encodeToString(current))
            } catch (e: Exception) {
                e.printStackTrace()
            }
            // Also remove from favorites if present
            val favs = getFavoriteIds().toMutableSet()
            if (favs.remove(recipeId)) {
                prefs.edit().putStringSet("favorite_ids", favs.map { it.toString() }.toSet()).apply()
            }
        }
        return removed
    }

    // --- Favorites Persistence ---

    fun getFavoriteIds(): Set<Int> {
        val stringSet = prefs.getStringSet("favorite_ids", emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun isFavorite(recipeId: Int): Boolean {
        return getFavoriteIds().contains(recipeId)
    }

    fun toggleFavorite(recipeId: Int): Boolean {
        val current = getFavoriteIds().toMutableSet()
        val isNowFavorite = if (current.contains(recipeId)) {
            current.remove(recipeId)
            false
        } else {
            current.add(recipeId)
            true
        }
        prefs.edit().putStringSet("favorite_ids", current.map { it.toString() }.toSet()).apply()
        return isNowFavorite
    }

    // --- Recipe Ratings Persistence ---

    fun getUserRating(recipeId: Int): Int {
        return prefs.getInt("user_rating_$recipeId", 0)
    }

    fun saveUserRating(recipeId: Int, rating: Int) {
        prefs.edit().putInt("user_rating_$recipeId", rating).apply()
    }

    @Synchronized
    fun updateRecipeRating(recipeId: Int, newRating: Double, newReviewCount: Int): RecipeDTO? {
        val current = getCustomRecipes().toMutableList()
        val index = current.indexOfFirst { it.id == recipeId }
        if (index >= 0) {
            val updated = current[index].copy(
                rating = newRating,
                reviewCount = newReviewCount
            )
            current[index] = updated
            try {
                customRecipesFile.writeText(json.encodeToString(current))
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return updated
        }
        // Also cache override for standard API recipes
        prefs.edit().putString("rating_override_$recipeId", "$newRating:$newReviewCount").apply()
        return null
    }

    fun getRecipeRatingOverride(recipeId: Int): Pair<Double, Int>? {
        val saved = prefs.getString("rating_override_$recipeId", null) ?: return null
        val parts = saved.split(":")
        if (parts.size == 2) {
            val r = parts[0].toDoubleOrNull()
            val c = parts[1].toIntOrNull()
            if (r != null && c != null) return Pair(r, c)
        }
        return null
    }

    // --- Shopping List Persistence ---

    @Synchronized
    fun getShoppingList(): List<ShoppingItem> {
        if (!shoppingListFile.exists()) return emptyList()
        return try {
            val text = shoppingListFile.readText()
            if (text.isBlank()) emptyList() else json.decodeFromString(text)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun addShoppingItems(newItems: List<ShoppingItem>) {
        val current = getShoppingList().toMutableList()
        current.addAll(0, newItems)
        saveShoppingListInternal(current)
    }

    @Synchronized
    fun addShoppingItem(name: String, recipeName: String? = null): ShoppingItem {
        val item = ShoppingItem(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            isChecked = false,
            recipeName = recipeName
        )
        val current = getShoppingList().toMutableList()
        current.add(0, item)
        saveShoppingListInternal(current)
        return item
    }

    @Synchronized
    fun toggleShoppingItem(id: String): Boolean {
        val current = getShoppingList().toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val updated = current[index].copy(isChecked = !current[index].isChecked)
            current[index] = updated
            saveShoppingListInternal(current)
            return updated.isChecked
        }
        return false
    }

    @Synchronized
    fun removeShoppingItem(id: String) {
        val current = getShoppingList().toMutableList()
        current.removeAll { it.id == id }
        saveShoppingListInternal(current)
    }

    @Synchronized
    fun clearCompletedShoppingItems() {
        val current = getShoppingList().toMutableList()
        current.removeAll { it.isChecked }
        saveShoppingListInternal(current)
    }

    @Synchronized
    fun clearAllShoppingItems() {
        saveShoppingListInternal(emptyList())
    }

    private fun saveShoppingListInternal(items: List<ShoppingItem>) {
        try {
            shoppingListFile.writeText(json.encodeToString(items))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
