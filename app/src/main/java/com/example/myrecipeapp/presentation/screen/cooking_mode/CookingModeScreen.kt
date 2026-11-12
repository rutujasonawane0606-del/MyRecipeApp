package com.example.myrecipeapp.presentation.screen.cooking_mode

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myrecipeapp.presentation.componants.LoadingIndicator
import com.example.myrecipeapp.presentation.componants.MyTopBar
import com.example.myrecipeapp.presentation.viewmodels.CookingModeViewModel
import com.example.myrecipeapp.ui.theme.MyOrange

@Composable
fun CookingModeScreen(
    recipeId: Int,
    onBack: () -> Unit,
    viewModel: CookingModeViewModel = viewModel()
) {
    val context = LocalContext.current

    // Keep screen on while user is in cooking mode
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(recipeId) {
        viewModel.loadRecipe(recipeId)
    }

    val recipe = viewModel.recipe

    Scaffold(
        topBar = {
            MyTopBar(
                title = recipe?.name ?: "Cooking Mode",
                onBackClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading || recipe == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(strokeWidth = 2.dp)
            }
        } else {
            val totalSteps = recipe.instructions.size
            val currentStep = viewModel.currentStepIndex + 1
            val progress = currentStep.toFloat() / totalSteps.coerceAtLeast(1)
            val isLastStep = viewModel.currentStepIndex == totalSteps - 1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(color = MyOrange.copy(alpha = 0.03f))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Step Progress Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Step $currentStep of $totalSteps",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyOrange
                        )
                        Text(
                            text = "${(progress * 100).toInt()}% Done",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MyOrange,
                        trackColor = MyOrange.copy(alpha = 0.15f)
                    )
                }

                // Main Instruction Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MyOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$currentStep",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Instruction",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }

                        Text(
                            text = recipe.instructions[viewModel.currentStepIndex],
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                // Interactive Kitchen Timer Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (viewModel.isTimerFinished) Color(0xFFFFF3E0) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (viewModel.isTimerFinished) Icons.Default.NotificationsActive else Icons.Default.Timer,
                                contentDescription = "Timer",
                                tint = if (viewModel.isTimerFinished) Color(0xFFE65100) else MyOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (viewModel.isTimerFinished) "Time's Up! ⏰" else "Kitchen Timer",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewModel.isTimerFinished) Color(0xFFE65100) else Color.DarkGray
                            )
                        }

                        // Formatted MM:SS
                        val minutes = viewModel.timerSecondsRemaining / 60
                        val seconds = viewModel.timerSecondsRemaining % 60
                        val formattedTime = String.format("%02d:%02d", minutes, seconds)

                        Text(
                            text = formattedTime,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (viewModel.isTimerFinished) Color(0xFFE65100) else MyOrange,
                            letterSpacing = 2.sp
                        )

                        // Timer Controls (Play/Pause, Reset, +1m, +5m)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (viewModel.isTimerRunning) {
                                        viewModel.pauseTimer()
                                    } else {
                                        viewModel.startTimer()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (viewModel.isTimerRunning) Color.DarkGray else MyOrange
                                )
                            ) {
                                Icon(
                                    imageVector = if (viewModel.isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (viewModel.isTimerRunning) "Pause" else "Start"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (viewModel.isTimerRunning) "Pause" else "Start")
                            }

                            FilledTonalButton(
                                onClick = viewModel::resetTimer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }

                        // Quick adjust minutes
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SuggestionChip(
                                onClick = { viewModel.addTimerMinutes(1) },
                                label = { Text("+1 min") }
                            )
                            SuggestionChip(
                                onClick = { viewModel.addTimerMinutes(5) },
                                label = { Text("+5 min") }
                            )
                        }
                    }
                }

                // If Finished last step
                if (isLastStep) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Done",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Ready to serve! 🎉",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20),
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "You've completed all instructions.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::previousStep,
                        enabled = viewModel.currentStepIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Previous")
                    }

                    Button(
                        onClick = {
                            if (isLastStep) {
                                onBack()
                            } else {
                                viewModel.nextStep()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLastStep) Color(0xFF2E7D32) else MyOrange
                        )
                    ) {
                        Text(if (isLastStep) "Done 🎉" else "Next Step")
                    }
                }
            }
        }
    }
}
