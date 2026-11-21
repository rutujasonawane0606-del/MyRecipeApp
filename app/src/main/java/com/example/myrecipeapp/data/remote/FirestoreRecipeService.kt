package com.example.myrecipeapp.data.remote

import android.util.Log
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreRecipeService {

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val recipesCollection by lazy { firestore.collection("custom_recipes") }

    suspend fun getCustomRecipes(currentDeviceId: String = ""): List<RecipeDTO> {
        return try {
            val snapshot = recipesCollection.get().await()
            val list = mutableListOf<RecipeDTO>()
            for (doc in snapshot.documents) {
                try {
                    val data = doc.data
                    if (data != null) {
                        val isPrivate = (data["isPrivate"] as? Boolean)
                            ?: (data["private"] as? Boolean)
                            ?: false
                        val creatorId = (data["creatorId"] as? String)?.trim() ?: ""

                        // Privacy rule: If private and belongs to another device, hide from this user
                        if (isPrivate && creatorId.isNotBlank() && creatorId != currentDeviceId) {
                            continue
                        }

                        val parsedName = ((data["name"] ?: data["title"]) as? String)?.trim()
                        val finalName = if (!parsedName.isNullOrBlank()) {
                            parsedName
                        } else {
                            val c = (data["cuisine"] as? String)?.trim()
                            if (!c.isNullOrBlank()) "$c Dish" else "Recipe #${doc.id}"
                        }

                        val rawPrep = (data["prepTimeMinutes"] ?: data["prepTime"] ?: data["prep"]).toIntSafe(0)
                        val rawCook = (data["cookTimeMinutes"] ?: data["cookTime"] ?: data["cook"]).toIntSafe(0)
                        val rawCal = (data["caloriesPerServing"] ?: data["calories"] ?: data["cal"]).toIntSafe(0)

                        val recipe = RecipeDTO(
                            id = (data["id"] ?: doc.id).toIntSafe(doc.id.toIntOrNull() ?: 0),
                            name = finalName,
                            cuisine = (data["cuisine"] as? String)?.trim() ?: "",
                            difficulty = (data["difficulty"] ?: data["diff"]) as? String ?: "Easy",
                            prepTimeMinutes = if (rawPrep > 0) rawPrep else 15,
                            cookTimeMinutes = if (rawCook > 0) rawCook else 20,
                            servings = (data["servings"] ?: data["serving"]).toIntSafe(4),
                            caloriesPerServing = if (rawCal > 0) rawCal else 300,
                            rating = (data["rating"] ?: data["rate"]).toDoubleSafe(5.0),
                            reviewCount = data["reviewCount"].toIntSafe(1),
                            userId = data["userId"].toIntSafe(0),
                            image = (data["image"] as? String)?.trim() ?: "",
                            ingredients = when (val ing = data["ingredients"]) {
                                is List<*> -> ing.mapNotNull { it?.toString() }
                                is String -> if (ing.isNotBlank()) listOf(ing) else emptyList()
                                else -> emptyList()
                            },
                            instructions = when (val ins = data["instructions"]) {
                                is List<*> -> ins.mapNotNull { it?.toString() }
                                is String -> if (ins.isNotBlank()) listOf(ins) else emptyList()
                                else -> emptyList()
                            },
                            mealType = when (val mt = data["mealType"]) {
                                is List<*> -> mt.mapNotNull { it?.toString() }
                                is String -> if (mt.isNotBlank()) listOf(mt) else listOf("Dinner")
                                else -> listOf("Dinner")
                            },
                            tags = when (val tg = data["tags"]) {
                                is List<*> -> tg.mapNotNull { it?.toString() }
                                is String -> if (tg.isNotBlank()) listOf(tg) else emptyList()
                                else -> emptyList()
                            },
                            isPrivate = isPrivate,
                            creatorId = creatorId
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

    suspend fun updateRecipeRating(id: Int, rating: Double, reviewCount: Int): Boolean {
        return try {
            recipesCollection.document(id.toString())
                .update(
                    mapOf(
                        "rating" to rating,
                        "reviewCount" to reviewCount
                    )
                ).await()
            Log.d("FirestoreRecipeService", "Rating updated for recipe $id in Firestore: $rating ($reviewCount reviews)")
            true
        } catch (e: Exception) {
            Log.e("FirestoreRecipeService", "Failed to update rating in Firestore", e)
            false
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

    companion object {
        internal fun Any?.toIntSafe(default: Int = 0): Int {
            return when (this) {
                is Number -> this.toInt()
                is String -> {
                    val trimmed = this.trim()
                    trimmed.toIntOrNull()
                        ?: Regex("""\d+""").find(trimmed)?.value?.toIntOrNull()
                        ?: default
                }
                else -> default
            }
        }

        internal fun Any?.toDoubleSafe(default: Double = 0.0): Double {
            return when (this) {
                is Number -> this.toDouble()
                is String -> {
                    val trimmed = this.trim()
                    trimmed.toDoubleOrNull()
                        ?: Regex("""\d+(\.\d+)?""").find(trimmed)?.value?.toDoubleOrNull()
                        ?: default
                }
                else -> default
            }
        }
    }
}
