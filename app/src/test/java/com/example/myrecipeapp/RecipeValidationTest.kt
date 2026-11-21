package com.example.myrecipeapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RecipeValidationTest {

    private fun validateRecipeSubmission(
        name: String,
        cuisine: String,
        ingredients: List<String>,
        instructions: List<String>
    ): String? {
        if (name.isBlank()) return "Please enter recipe name"
        if (cuisine.isBlank()) return "Please enter cuisine"
        if (ingredients.isEmpty()) return "Please add at least one ingredient"
        if (instructions.isEmpty()) return "Please add at least one instruction step"
        return null
    }

    @Test
    fun testValidation_blankName_fails() {
        val error = validateRecipeSubmission("", "Italian", listOf("Flour"), listOf("Bake"))
        assertEquals("Please enter recipe name", error)
    }

    @Test
    fun testValidation_blankCuisine_fails() {
        val error = validateRecipeSubmission("Pizza", "   ", listOf("Flour"), listOf("Bake"))
        assertEquals("Please enter cuisine", error)
    }

    @Test
    fun testValidation_emptyIngredients_fails() {
        val error = validateRecipeSubmission("Pizza", "Italian", emptyList(), listOf("Bake"))
        assertEquals("Please add at least one ingredient", error)
    }

    @Test
    fun testValidation_emptyInstructions_fails() {
        val error = validateRecipeSubmission("Pizza", "Italian", listOf("Flour"), emptyList())
        assertEquals("Please add at least one instruction step", error)
    }

    @Test
    fun testValidation_validData_succeeds() {
        val error = validateRecipeSubmission(
            name = "Paneer Tikka",
            cuisine = "Indian",
            ingredients = listOf("Paneer", "Yogurt", "Spices"),
            instructions = listOf("Marinate and grill for 15 minutes")
        )
        assertNull(error)
    }

    @Test
    fun testCookingTimerDetection_fromInstruction() {
        val regex = Regex("""(\d+)\s*(?:-|to)?\s*(?:\d+)?\s*(?:min|minute|mins)""", RegexOption.IGNORE_CASE)

        val text1 = "Simmer the sauce for 20 minutes on low heat"
        val match1 = regex.find(text1)
        assertNotNull(match1)
        assertEquals(20, match1?.groupValues?.get(1)?.toIntOrNull())

        val text2 = "Bake in the preheated oven for 15-20 mins"
        val match2 = regex.find(text2)
        assertNotNull(match2)
        assertEquals(15, match2?.groupValues?.get(1)?.toIntOrNull())
    }
}
