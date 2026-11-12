package com.example.myrecipeapp.data.remote

import android.util.Log
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreRecipeService {

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val recipesCollection by lazy { firestore.collection("custom_recipes") }

    suspend fun getCustomRecipes(): List<RecipeDTO> {
        return try {
            val snapshot = recipesCollection.get().await()
            val list = mutableListOf<RecipeDTO>()
            for (doc in snapshot.documents) {
                try {
                    val data = doc.data
                    if (data != null) {
                        val recipe = RecipeDTO(
                            id = (data["id"] as? Number)?.toInt() ?: doc.id.toIntOrNull() ?: 0,
                            name = data["name"] as? String ?: "",
                            cuisine = data["cuisine"] as? String ?: "",
                            difficulty = data["difficulty"] as? String ?: "Easy",
                            prepTimeMinutes = (data["prepTimeMinutes"] as? Number)?.toInt() ?: 0,
                            cookTimeMinutes = (data["cookTimeMinutes"] as? Number)?.toInt() ?: 0,
                            servings = (data["servings"] as? Number)?.toInt() ?: 4,
                            caloriesPerServing = (data["caloriesPerServing"] as? Number)?.toInt() ?: 0,
                            rating = (data["rating"] as? Number)?.toDouble() ?: 5.0,
                            reviewCount = (data["reviewCount"] as? Number)?.toInt() ?: 1,
                            userId = (data["userId"] as? Number)?.toInt() ?: 0,
                            image = data["image"] as? String ?: "",
                            ingredients = (data["ingredients"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                            instructions = (data["instructions"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                            mealType = (data["mealType"] as? List<*>)?.mapNotNull { it?.toString() } ?: listOf("Dinner"),
                            tags = (data["tags"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                        )
                        list.add(recipe)
                    }
                } catch (e: Exception) {
                    Log.e("FirestoreRecipeService", "Error converting doc: ${doc.id}", e)
                }
            }
            Log.d("FirestoreRecipeService", "Fetched ${list.size} recipes from Firestore")
            list
        } catch (e: Exception) {
            Log.e("FirestoreRecipeService", "Failed to fetch recipes from Firestore", e)
            emptyList()
        }
    }

    suspend fun saveRecipe(recipe: RecipeDTO): RecipeDTO {
        return try {
            val docRef = recipesCollection.document(recipe.id.toString())
            docRef.set(recipe, SetOptions.merge()).await()
            Log.d("FirestoreRecipeService", "Recipe saved successfully to Firestore with ID: ${recipe.id}")
            recipe
        } catch (e: Exception) {
            Log.e("FirestoreRecipeService", "Failed to save recipe to Firestore", e)
            recipe
        }
    }

    suspend fun deleteRecipe(id: Int): Boolean {
        return try {
            recipesCollection.document(id.toString()).delete().await()
            Log.d("FirestoreRecipeService", "Recipe deleted successfully from Firestore with ID: $id")
            true
        } catch (e: Exception) {
            Log.e("FirestoreRecipeService", "Failed to delete recipe from Firestore", e)
            false
        }
    }
}
