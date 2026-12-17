package com.example.myrecipeapp.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myrecipeapp.presentation.componants.ErrorMessage
import com.example.myrecipeapp.presentation.componants.LoadingIndicator
import com.example.myrecipeapp.presentation.viewmodels.HomeViewModel
import com.example.myrecipeapp.presentation.viewmodels.QuickFilter
import com.example.myrecipeapp.presentation.viewmodels.RecipeSort
import com.example.myrecipeapp.ui.theme.MyOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onRecipeClick: (Int) -> Unit,
    onAddRecipeClick: () -> Unit,
    onShoppingListClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Recipe Studio",
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                },
                actions = {
                    // Grocery / Shopping List Icon with Badge
                    IconButton(onClick = onShoppingListClick) {
                        BadgedBox(
                            badge = {
                                if (viewModel.shoppingListCount > 0) {
                                    Badge(
                                        containerColor = MyOrange,
                                        contentColor = Color.White
                                    ) {
                                        Text("${viewModel.shoppingListCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Shopping List",
                                tint = Color.DarkGray
                            )
                        }
                    }

                    // Refresh Recipes Button
                    IconButton(onClick = { viewModel.fetchRecipes() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Recipes",
                            tint = Color.DarkGray
                        )
                    }

                    // Sort menu button
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Sort Recipes",
                                tint = Color.DarkGray
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            RecipeSort.entries.forEach { sortOption ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = sortOption.label,
                                            fontWeight = if (viewModel.activeSort == sortOption) FontWeight.Bold else FontWeight.Normal,
                                            color = if (viewModel.activeSort == sortOption) MyOrange else Color.DarkGray
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSort(sortOption)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddRecipeClick,
                containerColor = MyOrange,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Recipe"
                )
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MyOrange.copy(alpha = 0.08f))
                .padding(innerPadding)
        ) {
            when {
                viewModel.isLoading -> LoadingIndicator(strokeWidth = 2.dp)
                viewModel.errorMessage != null -> ErrorMessage(
                    errorMessage = viewModel.errorMessage,
                    onRetry = { viewModel.fetchRecipes() }
                )
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                            HomeHeader()
                        }

                        // Search Bar
                        item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                            OutlinedTextField(
                                value = viewModel.searchQuery,
                                onValueChange = viewModel::onSearchQueryChange,
                                placeholder = { Text("Search recipes or ingredients...") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = Color.Gray
                                    )
                                },
                                trailingIcon = {
                                    if (viewModel.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear Search",
                                                tint = Color.Gray
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = MyOrange,
                                    unfocusedBorderColor = Color.Transparent,
                                    cursorColor = MyOrange
                                )
                            )
                        }

                        // Quick Filter Chips (All, Favorites, Quick, Low Cal, Top Rated, My Recipes)
                        item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickFilter.entries.forEach { filter ->
                                    val isSelected = viewModel.activeQuickFilter == filter
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.setQuickFilter(filter) },
                                        label = { Text(filter.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MyOrange,
                                            selectedLabelColor = Color.White,
                                            containerColor = Color.White,
                                            labelColor = Color.DarkGray
                                        )
                                    )
                                }
                            }
                        }

                        // Cuisine Category Filter
                        if (viewModel.categories.size > 1) {
                            item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                                CategorySection(
                                    categories = viewModel.categories,
                                    selected = viewModel.selectedCategory,
                                    onSelected = viewModel::onCategorySelected
                                )
                            }
                        }

                        // Section Title + Sort Label
                        item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionHeader(
                                    title = if (viewModel.selectedCategory == "All") viewModel.activeQuickFilter.label else viewModel.selectedCategory,
                                    icon = Icons.Default.Menu
                                )

                                if (viewModel.activeSort != RecipeSort.DEFAULT) {
                                    Text(
                                        text = viewModel.activeSort.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MyOrange
                                    )
                                }
                            }
                        }

                        // Empty State or Recipe Items
                        if (viewModel.recipes.isEmpty()) {
                            item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "🍳", fontSize = 48.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No recipes found",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MyOrange
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Try adjusting your filters or search query",
                                            fontSize = 13.sp,
                                            color = Color.Gray
                                        )
                                        if (viewModel.hasActiveFilters) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = { viewModel.resetFilters() },
                                                colors = ButtonDefaults.buttonColors(containerColor = MyOrange),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Reset Filters", color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(viewModel.recipes, key = { it.id }) { recipe ->
                                RecipeCard(
                                    recipe = recipe,
                                    onClick = { onRecipeClick(recipe.id) },
                                    isFavorite = viewModel.favoriteIds.contains(recipe.id),
                                    onFavoriteClick = { viewModel.toggleFavorite(recipe.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
