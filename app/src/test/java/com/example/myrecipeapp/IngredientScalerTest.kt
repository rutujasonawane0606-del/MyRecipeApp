package com.example.myrecipeapp

import com.example.myrecipeapp.presentation.utils.IngredientScaler
import org.junit.Assert.assertEquals
import org.junit.Test

class IngredientScalerTest {

    @Test
    fun testScale_wholeNumbers_scalingUp() {
        // 4 servings -> 8 servings (factor 2.0)
        val result = IngredientScaler.scale("2 cups flour", 4, 8)
        assertEquals("4 cups flour", result)
    }

    @Test
    fun testScale_wholeNumbers_scalingDown() {
        // 4 servings -> 2 servings (factor 0.5)
        val result = IngredientScaler.scale("2 cups flour", 4, 2)
        assertEquals("1 cups flour", result)
    }

    @Test
    fun testScale_fraction_scalingUp() {
        // 1/2 cup sugar scaled from 4 to 8 servings -> 1 cup sugar
        val result = IngredientScaler.scale("1/2 cup sugar", 4, 8)
        assertEquals("1 cup sugar", result)
    }

    @Test
    fun testScale_fraction_scalingDown() {
        // 1/2 cup olive oil scaled from 4 to 2 servings -> 1/4 cup olive oil
        val result = IngredientScaler.scale("1/2 cup olive oil", 4, 2)
        assertEquals("1/4 cup olive oil", result)
    }

    @Test
    fun testScale_mixedFraction() {
        // 1 1/2 cups milk scaled from 4 to 8 servings -> 3 cups milk
        val result = IngredientScaler.scale("1 1/2 cups milk", 4, 8)
        assertEquals("3 cups milk", result)
    }

    @Test
    fun testScale_prefixedFormat() {
        // "Flour: 2 cups" scaled from 4 to 2 servings -> "Flour: 1 cups"
        val result = IngredientScaler.scale("Flour: 2 cups", 4, 2)
        assertEquals("Flour: 1 cups", result)
    }

    @Test
    fun testScale_sameServings_returnsOriginal() {
        val original = "1 1/2 cups sugar"
        val result = IngredientScaler.scale(original, 4, 4)
        assertEquals(original, result)
    }

    @Test
    fun testScale_invalidServings_returnsOriginal() {
        val original = "2 cups flour"
        assertEquals(original, IngredientScaler.scale(original, 0, 4))
        assertEquals(original, IngredientScaler.scale(original, 4, 0))
        assertEquals(original, IngredientScaler.scale(original, -1, 4))
    }

    @Test
    fun testScaleInstruction_scalesIngredientsOnly() {
        // In instructions: "Add 2 cups milk and simmer for 15 mins"
        // 2 cups milk should become 4 cups, but "15 mins" must remain unchanged!
        val instruction = "Add 2 cups milk and simmer for 15 mins at 180 degrees"
        val scaled = IngredientScaler.scaleInstruction(instruction, 4, 8)
        assertEquals("Add 4 cups milk and simmer for 15 mins at 180 degrees", scaled)
    }

    @Test
    fun testScaleInstruction_scalesFractionIngredients() {
        val instruction = "Stir in 1/2 tsp salt and cook for 10 minutes"
        val scaled = IngredientScaler.scaleInstruction(instruction, 4, 8)
        assertEquals("Stir in 1 tsp salt and cook for 10 minutes", scaled)
    }
}
