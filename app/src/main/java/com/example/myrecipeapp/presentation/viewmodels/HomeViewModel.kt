package com.example.myrecipeapp.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.data.remote.ktorClient
import com.example.myrecipeapp.data.repository.RecipeRepositoryImpl
import com.example.myrecipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.launch

enum class QuickFilter(val label: String) {
    ALL("All"),
    FAVORITES("❤️ Favorites"),
    MY_RECIPES("👨‍🍳 My Recipes"),
    PRIVATE("🔒 Private"),
    QUICK("⏱️ < 30 Mins"),
    HEALTHY("🥗 < 400 Cal"),
    TOP_RATED("⭐ 4.5+")
}

enum class RecipeSort(val label: String) {
    DEFAULT("Default"),
    FASTEST("⏱️ Fastest"),
    RATING("⭐ Highest Rated"),
    NAME("🔤 A to Z"),
    CALORIES("🔥 Lowest Cal")
}

class HomeViewModel : ViewModel() {

    private val repository: RecipeRepository = RecipeRepositoryImpl(
        apiService = RecipeAPIService(ktorClient.client)
    )

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var recipes by mutableStateOf<List<RecipeDTO>>(emptyList())
        private set

    var favoriteIds by mutableStateOf<Set<Int>>(emptySet())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var categories by mutableStateOf<List<String>>(listOf("All"))
        private set

    var selectedCategory by mutableStateOf("All")
        private set

    var activeQuickFilter by mutableStateOf(QuickFilter.ALL)
        private set

    var activeSort by mutableStateOf(RecipeSort.DEFAULT)
        private set

    var shoppingListCount by mutableIntStateOf(0)
        private set

    private var allRecipes: List<RecipeDTO> = emptyList()

    init {
        fetchRecipes()
    }

    fun fetchRecipes() {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                favoriteIds = repository.getFavoriteIds()
                shoppingListCount = repository.getShoppingList().count { !it.isChecked }
                val result = repository.getAllRecipes()
                allRecipes = result

                val cuisines = result.map { it.cuisine }.distinct().sorted()
                categories = listOf("All") + cuisines

                applyFilters()
            } catch (e: Exception) {
                errorMessage = e.message ?: "An unexpected error occurred"
            } finally {
                isLoading = false
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                favoriteIds = repository.getFavoriteIds()
                shoppingListCount = repository.getShoppingList().count { !it.isChecked }
                val result = repository.getAllRecipes()
                allRecipes = result
                val cuisines = result.map { it.cuisine }.distinct().sorted()
                categories = listOf("All") + cuisines
                applyFilters()
            } catch (e: Exception) {
                // Keep existing recipes on silent refresh
            }
        }
    }

    fun toggleFavorite(recipeId: Int) {
        repository.toggleFavorite(recipeId)
        favoriteIds = repository.getFavoriteIds()
        if (activeQuickFilter == QuickFilter.FAVORITES) {
            applyFilters()
        }
    }

    fun setQuickFilter(filter: QuickFilter) {
        activeQuickFilter = filter
        applyFilters()
    }

    fun setSort(sort: RecipeSort) {
        activeSort = sort
        applyFilters()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilters()
    }

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != "All" ||
            activeQuickFilter != QuickFilter.ALL ||
            activeSort != RecipeSort.DEFAULT

    fun resetFilters() {
        searchQuery = ""
        selectedCategory = "All"
        activeQuickFilter = QuickFilter.ALL
        activeSort = RecipeSort.DEFAULT
        applyFilters()
    }

    fun onCategorySelected(category: String) {
        selectedCategory = category
        applyFilters()
    }

    private fun applyFilters() {
        var list = allRecipes

        // 1. Quick Filters
        list = when (activeQuickFilter) {
            QuickFilter.ALL -> list
            QuickFilter.FAVORITES -> list.filter { favoriteIds.contains(it.id) }
            QuickFilter.MY_RECIPES -> list.filter { repository.isCustomRecipe(it.id) }
            QuickFilter.PRIVATE -> list.filter { it.isPrivate }
            QuickFilter.QUICK -> list.filter { (it.prepTimeMinutes + it.cookTimeMinutes) <= 30 }
            QuickFilter.HEALTHY -> list.filter { it.caloriesPerServing in 1..400 }
            QuickFilter.TOP_RATED -> list.filter { it.rating >= 4.5 }
        }

        // 2. Cuisine Category Filter
        if (selectedCategory != "All") {
            list = list.filter { it.cuisine.equals(selectedCategory, ignoreCase = true) }
        }

        // 3. Search Query Filter
        if (searchQuery.isNotBlank()) {
            list = list.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.cuisine.contains(searchQuery, ignoreCase = true) ||
                it.ingredients.any { ing -> ing.contains(searchQuery, ignoreCase = true) }
            }
        }

        // 4. Sorting
        recipes = when (activeSort) {
            RecipeSort.DEFAULT -> list
            RecipeSort.FASTEST -> list.sortedBy { it.prepTimeMinutes + it.cookTimeMinutes }
            RecipeSort.RATING -> list.sortedByDescending { it.rating }
            RecipeSort.NAME -> list.sortedBy { it.name.lowercase() }
            RecipeSort.CALORIES -> list.sortedBy { it.caloriesPerServing }
        }
    }
}
