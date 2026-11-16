package com.example.myrecipeapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddRecipeRequest(
    val name: String,
    val cuisine: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val mealType: List<String> = listOf("Dinner"),
    val tags: List<String> = emptyList(),
    val image: String = "",
    val isPrivate: Boolean = false,
    val creatorId: String = ""
)

