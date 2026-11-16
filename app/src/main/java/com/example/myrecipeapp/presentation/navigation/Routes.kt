package com.example.myrecipeapp.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object SplashRoute

@Serializable
object HomeRoute

@Serializable
data class RecipeDetailsRoute(val recipeId: Int)

@Serializable
data class AddRecipeRoute(val recipeIdToEdit: Int? = null)

@Serializable
data class CookingModeRoute(val recipeId: Int, val scaledServings: Int = 4)

@Serializable
object ShoppingListRoute
