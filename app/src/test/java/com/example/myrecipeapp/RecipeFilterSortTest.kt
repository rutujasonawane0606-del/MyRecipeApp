package com.example.myrecipeapp

import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RecipeFilterSortTest {

    private lateinit var sampleRecipes: List<RecipeDTO>

    @Before
    fun setup() {
        sampleRecipes = listOf(
            RecipeDTO(
                id = 1,
                name = "Classic Margherita Pizza",
                cuisine = "Italian",
                difficulty = "Easy",
                prepTimeMinutes = 15,
                cookTimeMinutes = 10,
                caloriesPerServing = 300,
                rating = 4.8,
                reviewCount = 50,
                ingredients = listOf("Pizza dough", "Tomato sauce", "Mozzarella cheese", "Fresh basil"),
                isPrivate = false,
                creatorId = ""
            ),
            RecipeDTO(
                id = 2,
                name = "Spicy Chicken Biryani",
                cuisine = "Indian",
                difficulty = "Medium",
                prepTimeMinutes = 20,
                cookTimeMinutes = 40,
                caloriesPerServing = 550,
                rating = 4.9,
                reviewCount = 120,
                ingredients = listOf("Basmati rice", "Chicken", "Yogurt", "Biryani spices", "Onions"),
                isPrivate = false,
                creatorId = ""
            ),
            RecipeDTO(
                id = 3,
                name = "Healthy Green Salad",
                cuisine = "Mediterranean",
                difficulty = "Easy",
                prepTimeMinutes = 10,
                cookTimeMinutes = 0,
                caloriesPerServing = 150,
                rating = 4.2,
                reviewCount = 20,
                ingredients = listOf("Cucumber", "Tomatoes", "Olive oil", "Feta cheese"),
                isPrivate = false,
                creatorId = ""
            ),
            RecipeDTO(
                id = 4,
                name = "Secret Family Curry",
                cuisine = "Indian",
                difficulty = "Hard",
                prepTimeMinutes = 25,
                cookTimeMinutes = 35,
                caloriesPerServing = 450,
                rating = 5.0,
                reviewCount = 1,
                ingredients = listOf("Secret spice blend", "Coconut milk", "Paneer"),
                isPrivate = true,
                creatorId = "user_device_123"
            )
        )
    }

    @Test
    fun testQuickFilter_quickRecipesUnder30Mins() {
        // Total time = prepTimeMinutes + cookTimeMinutes <= 30
        val quick = sampleRecipes.filter { (it.prepTimeMinutes + it.cookTimeMinutes) <= 30 }
        // Pizza: 15+10 = 25m (<= 30)
        // Salad: 10+0 = 10m (<= 30)
        assertEquals(2, quick.size)
        assertTrue(quick.any { it.name.contains("Pizza") })
        assertTrue(quick.any { it.name.contains("Salad") })
    }

    @Test
    fun testQuickFilter_healthyRecipesUnder400Cal() {
        val healthy = sampleRecipes.filter { it.caloriesPerServing in 1..400 }
        // Pizza: 300 cal
        // Salad: 150 cal
        assertEquals(2, healthy.size)
        assertTrue(healthy.all { it.caloriesPerServing <= 400 })
    }

    @Test
    fun testQuickFilter_topRated45Plus() {
        val topRated = sampleRecipes.filter { it.rating >= 4.5 }
        // Pizza (4.8), Biryani (4.9), Secret Curry (5.0)
        assertEquals(3, topRated.size)
        assertTrue(topRated.all { it.rating >= 4.5 })
    }

    @Test
    fun testQuickFilter_privateRecipesOnly() {
        val privateOnly = sampleRecipes.filter { it.isPrivate }
        assertEquals(1, privateOnly.size)
        assertEquals("Secret Family Curry", privateOnly.first().name)
    }

    @Test
    fun testSearchQuery_matchesNameCuisineOrIngredients() {
        // Search by ingredient: "basil" -> matches Pizza
        val byIngredient = sampleRecipes.filter {
            it.name.contains("basil", ignoreCase = true) ||
            it.cuisine.contains("basil", ignoreCase = true) ||
            it.ingredients.any { ing -> ing.contains("basil", ignoreCase = true) }
        }
        assertEquals(1, byIngredient.size)
        assertEquals("Classic Margherita Pizza", byIngredient.first().name)

        // Search by cuisine: "Indian" -> matches Biryani and Secret Curry
        val byCuisine = sampleRecipes.filter {
            it.name.contains("indian", ignoreCase = true) ||
            it.cuisine.contains("indian", ignoreCase = true) ||
            it.ingredients.any { ing -> ing.contains("indian", ignoreCase = true) }
        }
        assertEquals(2, byCuisine.size)
    }

    @Test
    fun testSort_fastestFirst() {
        val sorted = sampleRecipes.sortedBy { it.prepTimeMinutes + it.cookTimeMinutes }
        // Salad (10m), Pizza (25m), Biryani and Curry (60m)
        assertEquals("Healthy Green Salad", sorted.first().name)
    }

    @Test
    fun testSort_highestRatedFirst() {
        val sorted = sampleRecipes.sortedByDescending { it.rating }
        assertEquals("Secret Family Curry", sorted[0].name) // 5.0
        assertEquals("Spicy Chicken Biryani", sorted[1].name) // 4.9
        assertEquals("Classic Margherita Pizza", sorted[2].name) // 4.8
    }

    @Test
    fun testSort_alphabeticalAtoZ() {
        val sorted = sampleRecipes.sortedBy { it.name.lowercase() }
        assertEquals("Classic Margherita Pizza", sorted[0].name)
        assertEquals("Healthy Green Salad", sorted[1].name)
        assertEquals("Secret Family Curry", sorted[2].name)
        assertEquals("Spicy Chicken Biryani", sorted[3].name)
    }

    @Test
    fun testSort_lowestCaloriesFirst() {
        val sorted = sampleRecipes.sortedBy { it.caloriesPerServing }
        assertEquals(150, sorted.first().caloriesPerServing)
        assertEquals(550, sorted.last().caloriesPerServing)
    }
}
