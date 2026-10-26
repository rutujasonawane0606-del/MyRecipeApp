package com.example.myrecipeapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myrecipeapp.presentation.screen.home.HomeScreen
import com.example.myrecipeapp.presentation.screen.recipe_details.RecipeDetailsContent
import com.example.myrecipeapp.presentation.screen.recipe_details.RecipeDetailsScreen

@Composable
fun RecipeNavHost() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ){
        composable <HomeRoute>{
            HomeScreen(
                onRecipeClick = { id ->
                    navController.navigate(RecipeDetailsRoute(id))}
            )
        }

        composable<RecipeDetailsRoute> { backStackEntry ->

            val detailRoute = backStackEntry.toRoute<RecipeDetailsRoute>()

            RecipeDetailsScreen(
                recipeID = detailRoute.recipeId,
                onBack = {navController.popBackStack()
                }
            )
        }
    }
}