package com.example.myrecipeapp.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myrecipeapp.data.local.ShoppingItem
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.ktorClient
import com.example.myrecipeapp.data.repository.RecipeRepositoryImpl
import com.example.myrecipeapp.domain.repository.RecipeRepository

class ShoppingListViewModel : ViewModel() {

    private val repository: RecipeRepository =
        RecipeRepositoryImpl(apiService = RecipeAPIService(ktorClient.client))

    val items = mutableStateListOf<ShoppingItem>()
    var newItemName by mutableStateOf("")

    init {
        loadItems()
    }

    fun loadItems() {
        items.clear()
        items.addAll(repository.getShoppingList())
    }

    fun addItem() {
        if (newItemName.isNotBlank()) {
            val item = repository.addShoppingItem(newItemName.trim())
            items.add(0, item)
            newItemName = ""
        }
    }

    fun toggleItem(id: String) {
        val isNowChecked = repository.toggleShoppingItem(id)
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0) {
            items[index] = items[index].copy(isChecked = isNowChecked)
        }
    }

    fun removeItem(id: String) {
        repository.removeShoppingItem(id)
        items.removeAll { it.id == id }
    }

    fun clearCompleted() {
        repository.clearCompletedShoppingItems()
        items.removeAll { it.isChecked }
    }
}
