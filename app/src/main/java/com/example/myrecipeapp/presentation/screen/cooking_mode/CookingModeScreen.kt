package com.example.myrecipeapp.presentation.screen.cooking_mode

import android.app.Activity
import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.myrecipeapp.presentation.utils.IngredientScaler
import com.example.myrecipeapp.presentation.viewmodels.CookingModeViewModel
import com.example.myrecipeapp.ui.theme.MyOrange

@Composable
fun CookingModeScreen(
    recipeId: Int,
    scaledServings: Int = 4,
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

    var currentRingtone by remember { mutableStateOf<Ringtone?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    // Initialize TextToSpeech engine
    DisposableEffect(context) {
        var textToSpeech: TextToSpeech? = null
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.ENGLISH
                isTtsReady = true
            }
        }
        tts = textToSpeech

        onDispose {
            try {
                currentRingtone?.stop()
            } catch (_: Exception) {}
            try {
                textToSpeech?.stop()
                textToSpeech?.shutdown()
            } catch (_: Exception) {}
            tts = null
            isTtsReady = false
        }
    }

    LaunchedEffect(recipeId, scaledServings) {
        viewModel.loadRecipe(recipeId, scaledServings)
    }

    val currentStepNumber = viewModel.currentStepIndex + 1

    // Trigger Alarm sound, Haptic Vibration, and TTS Voice announcement when timer hits 0
    LaunchedEffect(viewModel.isTimerFinished) {
        if (viewModel.isTimerFinished) {
            // 1. Haptic Vibration pattern: 3 pulses
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vibratorManager?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0, 500, 250, 500, 250, 500)
                    vibrator?.vibrate(VibrationEffect.createWaveform(timings, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(longArrayOf(0, 500, 250, 500, 250, 500), -1)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Play Alarm Chime / Notification sound
            try {
                val alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                val ringtone = RingtoneManager.getRingtone(context, alertUri)
                currentRingtone = ringtone
                ringtone?.play()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 3. TextToSpeech Voice announcement
            if (isTtsReady && tts != null) {
                val speechText = "Time's up! Step $currentStepNumber is complete. Please check your food."
                tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "CookingTimerAlarm")
            }
        } else {
            try {
                currentRingtone?.stop()
            } catch (_: Exception) {}
            try {
                tts?.stop()
            } catch (_: Exception) {}
        }
    }

    val recipe = viewModel.recipe

    Scaffold(
        topBar = {
            MyTopBar(
                title = recipe?.name ?: "Cooking Mode",
                onBackClick = {
                    try {
                        currentRingtone?.stop()
                        tts?.stop()
                    } catch (_: Exception) {}
                    onBack()
                },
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

                // Serving Banner with Expandable Scaled Ingredients View
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MyOrange.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, MyOrange.copy(alpha = 0.2f))
                ) {
                    var showIngredients by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = MyOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cooking for $scaledServings Servings",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MyOrange
                                )
                            }

                            TextButton(
                                onClick = { showIngredients = !showIngredients },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (showIngredients) "Hide Ingredients ▲" else "View Ingredients ▼",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MyOrange
                                )
                            }
                        }

                        if (scaledServings != viewModel.originalServings) {
                            val factor = String.format("%.1fx", scaledServings.toDouble() / viewModel.originalServings.toDouble())
                            Text(
                                text = "⚡ Ingredients scaled from ${viewModel.originalServings} servings ($factor)",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Collapsible Scaled Ingredients List
                        AnimatedVisibility(visible = showIngredients) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HorizontalDivider(
                                    color = MyOrange.copy(alpha = 0.2f),
                                    thickness = 1.dp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                viewModel.scaledIngredients.forEach { ingredient ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MyOrange)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = ingredient,
                                            fontSize = 13.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }
                    }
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

                        val currentInstruction = recipe.instructions.getOrNull(viewModel.currentStepIndex) ?: ""
                        val displayInstruction = IngredientScaler.scaleInstruction(
                            currentInstruction,
                            viewModel.originalServings,
                            viewModel.scaledServings
                        )

                        Text(
                            text = displayInstruction,
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                // Attention-Grabbing Alert Banner when Timer Completes
                AnimatedVisibility(
                    visible = viewModel.isTimerFinished,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = BorderStroke(2.dp, Color(0xFFE53935))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Alert",
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Time's Up! Step $currentStep Done ⏰",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFFB71C1C)
                                    )
                                    Text(
                                        text = "Check your food and proceed to the next step.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFC62828)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        try {
                                            currentRingtone?.stop()
                                            tts?.stop()
                                        } catch (_: Exception) {}
                                        if (isLastStep) {
                                            onBack()
                                        } else {
                                            viewModel.nextStep()
                                        }
                                    },
                                    modifier = Modifier.weight(1.3f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (isLastStep) "Finish Recipe 🎉" else "Proceed to Step ${currentStep + 1} ➔",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        try {
                                            currentRingtone?.stop()
                                            tts?.stop()
                                        } catch (_: Exception) {}
                                        viewModel.dismissTimerAlert()
                                    },
                                    modifier = Modifier.weight(0.9f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Silence 🔕", fontSize = 12.sp)
                                }
                            }
                        }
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
                        onClick = {
                            try {
                                currentRingtone?.stop()
                                tts?.stop()
                            } catch (_: Exception) {}
                            viewModel.previousStep()
                        },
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
                            try {
                                currentRingtone?.stop()
                                tts?.stop()
                            } catch (_: Exception) {}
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
