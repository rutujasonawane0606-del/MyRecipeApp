package com.example.myrecipeapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myrecipeapp.presentation.screen.add_recipe.AddRecipeScreen
import com.example.myrecipeapp.presentation.screen.cooking_mode.CookingModeScreen
import com.example.myrecipeapp.presentation.screen.home.HomeScreen
import com.example.myrecipeapp.presentation.screen.recipe_details.RecipeDetailsScreen
import com.example.myrecipeapp.presentation.screen.shopping_list.ShoppingListScreen
import com.example.myrecipeapp.presentation.screen.splash.SplashScreen
import com.example.myrecipeapp.presentation.viewmodels.HomeViewModel

@Composable
fun RecipeNavHost() {

    val navController = rememberNavController()
    // Pre-initialize HomeViewModel so data fetches immediately in background during Splash
    val homeViewModel: HomeViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {
        composable<SplashRoute> {
            SplashScreen(
                isLoading = homeViewModel.isLoading,
                onSplashFinished = {
                    navController.navigate(HomeRoute) {
                        popUpTo<SplashRoute> { inclusive = true }
                    }
                }
            )
        }

        composable<HomeRoute> { backStackEntry ->
            val refreshNeeded = backStackEntry.savedStateHandle.get<Boolean>("refresh_needed") ?: false
            if (refreshNeeded) {
                homeViewModel.refresh()
                backStackEntry.savedStateHandle["refresh_needed"] = false
            }

            HomeScreen(
                onRecipeClick = { id ->
                    navController.navigate(RecipeDetailsRoute(id))
                },
                onAddRecipeClick = {
                    navController.navigate(AddRecipeRoute(recipeIdToEdit = null))
                },
                onShoppingListClick = {
                    navController.navigate(ShoppingListRoute)
                },
                viewModel = homeViewModel
            )
        }

        composable<RecipeDetailsRoute> { backStackEntry ->
            val detailRoute = backStackEntry.toRoute<RecipeDetailsRoute>()

            RecipeDetailsScreen(
                recipeID = detailRoute.recipeId,
                onBack = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_needed", true)
                    navController.popBackStack()
                },
                onStartCooking = { id, servings ->
                    navController.navigate(CookingModeRoute(recipeId = id, scaledServings = servings))
                },
                onEditRecipe = { id ->
                    navController.navigate(AddRecipeRoute(recipeIdToEdit = id))
                }
            )
        }

        composable<AddRecipeRoute> { backStackEntry ->
            val addRoute = backStackEntry.toRoute<AddRecipeRoute>()

            AddRecipeScreen(
                recipeIdToEdit = addRoute.recipeIdToEdit,
                onBack = {
                    navController.popBackStack()
                },
                onRecipeAdded = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_needed", true)
                    navController.popBackStack()
                }
            )
        }

        composable<CookingModeRoute> { backStackEntry ->
            val cookingRoute = backStackEntry.toRoute<CookingModeRoute>()

            CookingModeScreen(
                recipeId = cookingRoute.recipeId,
                scaledServings = cookingRoute.scaledServings,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<ShoppingListRoute> {
            ShoppingListScreen(
                onBack = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_needed", true)
                    navController.popBackStack()
                }
            )
        }
    }
}
