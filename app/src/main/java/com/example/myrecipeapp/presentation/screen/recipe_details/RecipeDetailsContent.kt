package com.example.myrecipeapp.presentation.screen.recipe_details

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myrecipeapp.R
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.presentation.utils.IngredientScaler
import com.example.myrecipeapp.ui.theme.MyOrange
import com.example.myrecipeapp.ui.theme.MyOrange

@Composable
fun RecipeDetailsContent(
    details: RecipeDTO,
    currentServings: Int,
    userRating: Int = 0,
    onIncrementServings: () -> Unit,
    onDecrementServings: () -> Unit,
    onRateRecipe: (Int) -> Unit = {},
    onAddAllToShoppingList: (List<String>) -> Unit,
    onAddSingleIngredientToShoppingList: (String) -> Unit,
    onStartCookingClick: () -> Unit
) {
    val context = LocalContext.current
    val originalServings = if (details.servings > 0) details.servings else 4

    // Dynamically scaled ingredients based on portion scaler
    val scaledIngredients = details.ingredients.map { ingredient ->
        IngredientScaler.scale(ingredient, originalServings, currentServings)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .background(color = MyOrange.copy(alpha = 0.02f)),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (details.image.isNotBlank()) {
            AsyncImage(
                model = details.image,
                contentDescription = details.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop,
                error = painterResource(id = R.drawable.playstore_icon_512)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MyOrange.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp), spotColor = MyOrange.copy(alpha = 0.3f))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(width = 1.dp, color = MyOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.playstore_icon_512),
                        contentDescription = "Default Recipe Image",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Recipe Title & Tags
        DetailSection(title = "Recipe Details", icon = Icons.Default.RemoveRedEye) {
            Text(
                text = details.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                InfoChip(label = details.cuisine, icon = Icons.Default.Public)
                Spacer(modifier = Modifier.width(10.dp))
                InfoChip(
                    label = if (details.rating > 0.0) String.format("%.1f ⭐", details.rating) else details.difficulty,
                    icon = Icons.Default.Star
                )
                Spacer(modifier = Modifier.width(10.dp))
                if (details.isPrivate) {
                    InfoChip(label = "Private", icon = Icons.Default.Lock)
                } else {
                    InfoChip(
                        label = details.mealType.firstOrNull() ?: "Dish",
                        icon = Icons.Default.Bolt
                    )
                }
            }
        }

        // At a Glance Stats with Interactive Portion / Servings Scaler
        DetailSection(title = "At a Glance", icon = Icons.Default.Timer) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    icon = Icons.Default.Schedule,
                    label = "Prep",
                    value = "${details.prepTimeMinutes}m"
                )

                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    thickness = 1.dp,
                    color = Color.Gray.copy(alpha = 0.5f)
                )

                StatItem(
                    icon = Icons.Default.Whatshot,
                    label = "Cook",
                    value = "${details.cookTimeMinutes}m"
                )

                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    thickness = 1.dp,
                    color = Color.Gray.copy(alpha = 0.5f)
                )

                StatItem(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "Cal",
                    value = "${details.caloriesPerServing}"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Serving Size Adjuster Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MyOrange.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Servings / Portions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                        if (currentServings != originalServings) {
                            val factor = String.format("%.1fx", currentServings.toDouble() / originalServings.toDouble())
                            Text(
                                text = "Scaled from $originalServings ($factor)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MyOrange
                            )
                        } else {
                            Text(
                                text = "Default ($originalServings servings)",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { onDecrementServings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease",
                                tint = MyOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "$currentServings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyOrange
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { onIncrementServings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase",
                                tint = MyOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Prominent "Start Cooking Mode" Button (placed below "At a Glance" box)
        Button(
            onClick = onStartCookingClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MyOrange)
        ) {
            Icon(
                imageVector = Icons.Default.RestaurantMenu,
                contentDescription = "Start Cooking",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (currentServings != originalServings) "Start Cooking Mode ($currentServings Servings)" else "Start Cooking Mode",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Ingredients with Grocery List Integration
        val ingredientsTitle = if (currentServings != originalServings) {
            "Ingredients (Scaled for $currentServings people)"
        } else {
            "Ingredients (${scaledIngredients.size})"
        }
        DetailSection(title = ingredientsTitle, icon = Icons.Default.Restaurant) {
            scaledIngredients.forEach { ingredient ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MyOrange)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = ingredient,
                        color = Color.DarkGray.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )

                    // Individual Add to Grocery List icon button
                    IconButton(
                        onClick = {
                            onAddSingleIngredientToShoppingList(ingredient)
                            Toast.makeText(context, "Added to list: $ingredient", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = "Add to list",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // "Add All to Grocery List" action (placed below the points)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = {
                        onAddAllToShoppingList(scaledIngredients)
                        Toast.makeText(context, "Added all ingredients to Grocery List! 🛒", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = "Add all to list",
                        modifier = Modifier.size(16.dp),
                        tint = MyOrange
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add to Grocery List",
                        fontSize = 12.sp,
                        color = MyOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Instructions
        val instructionsTitle = if (currentServings != originalServings) {
            "Instructions (Scaled for $currentServings people)"
        } else {
            "Instructions"
        }
        DetailSection(title = instructionsTitle, icon = Icons.Default.Info) {
            details.instructions.forEachIndexed { index, instruction ->
                val displayInstruction = IngredientScaler.scaleInstruction(
                    instruction,
                    originalServings,
                    currentServings
                )
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(color = MyOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = displayInstruction,
                        color = Color.DarkGray.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Rating & Feedback Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (details.rating > 0.0) String.format("%.1f / 5.0", details.rating) else "Not Rated Yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    if (details.reviewCount > 0) {
                        Text(
                            text = " (${details.reviewCount} ${if (details.reviewCount == 1) "review" else "reviews"})",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }

                Text(
                    text = if (userRating > 0) "Your Rating: $userRating ⭐ (Tap to change)" else "Tap a star to rate this recipe",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (userRating > 0) MyOrange else Color.Gray
                )

                // 5 Interactive Rating Stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val isFilled = if (userRating > 0) star <= userRating else star <= details.rating.toInt()
                        IconButton(
                            onClick = { onRateRecipe(star) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rate $star Stars",
                                tint = if (isFilled) Color(0xFFFFB300) else Color(0xFFE0E0E0),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
