package com.example.myrecipeapp.presentation.screen.recipe_details

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.presentation.componants.ErrorMessage
import com.example.myrecipeapp.presentation.componants.LoadingIndicator
import com.example.myrecipeapp.presentation.componants.MyTopBar
import com.example.myrecipeapp.presentation.utils.IngredientScaler
import com.example.myrecipeapp.presentation.viewmodels.RecipeDetailsViewModel
import com.example.myrecipeapp.ui.theme.MyOrange

@Composable
fun RecipeDetailsScreen(
    recipeID: Int,
    onBack: () -> Unit,
    onStartCooking: (Int, Int) -> Unit,
    onEditRecipe: (Int) -> Unit,
    viewModel: RecipeDetailsViewModel = viewModel()
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(recipeID) {
        viewModel.fetchRecipeDetail(recipeID)
    }

    Scaffold(
        topBar = {
            MyTopBar(
                title = "Recipe Details",
                onBackClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                actions = {
                    if (viewModel.recipe != null) {
                        // If it's a user-created recipe, show Edit and Delete buttons!
                        if (viewModel.isCustomRecipe) {
                            IconButton(onClick = { onEditRecipe(recipeID) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Recipe",
                                    tint = Color.DarkGray
                                )
                            }

                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Recipe",
                                    tint = Color(0xFFD32F2F)
                                )
                            }
                        }

                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = if (viewModel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (viewModel.isFavorite) Color.Red else Color.DarkGray
                            )
                        }

                        IconButton(onClick = { shareRecipe(context, viewModel.recipe, viewModel.currentServings) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color.DarkGray
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(color = MyOrange.copy(alpha = 0.02f))
        ) {
            when {
                viewModel.isLoading -> LoadingIndicator(strokeWidth = 1.dp)

                viewModel.errorMessage != null -> ErrorMessage(
                    errorMessage = viewModel.errorMessage,
                    onRetry = { viewModel.fetchRecipeDetail(recipeID) }
                )

                viewModel.recipe != null -> {
                    RecipeDetailsContent(
                        details = viewModel.recipe!!,
                        currentServings = viewModel.currentServings,
                        userRating = viewModel.userRating,
                        onIncrementServings = viewModel::incrementServings,
                        onDecrementServings = viewModel::decrementServings,
                        onRateRecipe = { star ->
                            viewModel.rateRecipe(star)
                            Toast.makeText(context, "Rated $star ⭐! Thank you!", Toast.LENGTH_SHORT).show()
                        },
                        onAddAllToShoppingList = { scaledList ->
                            viewModel.addAllToShoppingList(scaledList)
                        },
                        onAddSingleIngredientToShoppingList = { ingredient ->
                            viewModel.addSingleIngredientToShoppingList(ingredient)
                        },
                        onStartCookingClick = { onStartCooking(recipeID, viewModel.currentServings) }
                    )
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Recipe") },
            text = { Text("Are you sure you want to delete '${viewModel.recipe?.name}'? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteRecipe {
                            Toast.makeText(context, "Recipe deleted", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    }
                ) {
                    Text("Delete", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun shareRecipe(context: Context, recipe: RecipeDTO?, currentServings: Int = 4) {
    if (recipe == null) return
    val originalServings = if (recipe.servings > 0) recipe.servings else 4
    val isScaled = currentServings != originalServings
    val factor = currentServings.toDouble() / originalServings.toDouble()

    val shareText = buildString {
        appendLine("🍳 ${recipe.name}")
        appendLine("━━━━━━━━━━━━━━━━━━━")
        appendLine("🌍 Cuisine: ${recipe.cuisine} | ⭐ Rating: ${if (recipe.rating > 0) "${recipe.rating}/5" else "N/A"}")
        if (isScaled) {
            appendLine("👥 Servings: $currentServings (Scaled from $originalServings, ${String.format("%.1fx", factor)})")
        } else {
            appendLine("👥 Servings: $originalServings")
        }
        appendLine("⏱️ Prep: ${recipe.prepTimeMinutes}m | Cook: ${recipe.cookTimeMinutes}m | 🔥 ${recipe.caloriesPerServing} kcal")
        appendLine()
        appendLine("🛒 Ingredients:")
        recipe.ingredients.forEach {
            val scaled = IngredientScaler.scale(it, originalServings, currentServings)
            appendLine("  • $scaled")
        }
        appendLine()
        appendLine("👩‍🍳 Instructions:")
        recipe.instructions.forEachIndexed { index, step ->
            val scaledStep = IngredientScaler.scaleInstruction(step, originalServings, currentServings)
            appendLine("  ${index + 1}. $scaledStep")
        }
        appendLine()
        appendLine("Shared from Recipe Studio ✨")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, recipe.name)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Recipe via"))
}
