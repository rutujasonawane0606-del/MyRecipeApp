package com.example.myrecipeapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipeDTO(
    val caloriesPerServing: Int = 0,
    val cookTimeMinutes: Int = 0,
    val cuisine: String = "",
    val difficulty: String = "",
    val id: Int = 0,
    val image: String = "",
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val mealType: List<String> = emptyList(),
    val name: String = "",
    val prepTimeMinutes: Int = 0,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val servings: Int = 0,
    val tags: List<String> = emptyList(),
    val userId: Int = 0,
    val isPrivate: Boolean = false,
    val creatorId: String = ""
)
