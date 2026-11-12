package com.example.myrecipeapp.data.local

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingItem(
    val id: String,
    val name: String,
    val isChecked: Boolean = false,
    val recipeName: String? = null
)
