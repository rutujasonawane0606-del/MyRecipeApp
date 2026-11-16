package com.example.myrecipeapp.presentation.screen.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myrecipeapp.R
import com.example.myrecipeapp.ui.theme.MyOrange
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isLoading: Boolean = false,
    onSplashFinished: () -> Unit
) {
    // Entrance animations
    val logoScale = remember { Animatable(0.3f) }
    val contentAlpha = remember { Animatable(0f) }

    // Infinite breathing and pulsing animations
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val pulseRingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringScale"
    )

    val pulseRingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    // Floating background food items drift animation
    val floatOffset1 by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float1"
    )

    val floatOffset2 by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float2"
    )

    // Three bouncing dots for loading indicator
    val dot1Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    LaunchedEffect(Unit) {
        // Bouncy spring entrance for logo
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700)
        )

        // Pre-fetch synchronization: Wait for minimum splash animation (2.5s)
        // and ensure data has loaded in the background before transitioning
        val startTime = System.currentTimeMillis()
        val minDuration = 2500L
        val maxTimeout = 4000L

        while (true) {
            val elapsed = System.currentTimeMillis() - startTime
            val minPassed = elapsed >= minDuration
            val loadingDone = !isLoading
            val timedOut = elapsed >= maxTimeout

            if (minPassed && (loadingDone || timedOut)) {
                break
            }
            delay(50L)
        }
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF9100), // Vibrant Amber-Orange
                        Color(0xFFFF5722), // Deep Sunset Orange
                        Color(0xFFE64A19), // Rich Terracotta
                        Color(0xFFBF360C)  // Warm Deep Auburn
                    )
                )
            )
    ) {
        // --- Ambient Floating Food Emojis (Background Layer) ---
        Text(
            text = "🌿",
            fontSize = 28.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 36.dp, top = 80.dp)
                .offset(y = floatOffset1.dp)
                .alpha(0.25f)
        )
        Text(
            text = "🍅",
            fontSize = 32.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 40.dp, top = 120.dp)
                .offset(y = floatOffset2.dp)
                .alpha(0.22f)
        )
        Text(
            text = "🍳",
            fontSize = 34.sp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp)
                .offset(y = floatOffset2.dp)
                .alpha(0.20f)
        )
        Text(
            text = "🍕",
            fontSize = 32.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 24.dp)
                .offset(y = floatOffset1.dp)
                .alpha(0.20f)
        )
        Text(
            text = "🧄",
            fontSize = 26.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 48.dp, bottom = 120.dp)
                .offset(y = floatOffset1.dp)
                .alpha(0.22f)
        )
        Text(
            text = "🌶️",
            fontSize = 28.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 48.dp, bottom = 140.dp)
                .offset(y = floatOffset2.dp)
                .alpha(0.25f)
        )

        // --- Main Center Brand Stack ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
                .alpha(contentAlpha.value)
        ) {
            // Logo Container with Pulsing Halo Rings
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(170.dp)
            ) {
                // Outer Pulse Halo
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(pulseRingScale)
                        .alpha(pulseRingAlpha)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.4f))
                )

                // Secondary Soft Ring
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .scale(pulseRingScale * 0.9f)
                        .alpha(pulseRingAlpha * 0.6f)
                        .border(BorderStroke(2.dp, Color.White), CircleShape)
                )

                // Central Elevated Logo Disc with 3D Chef Logo
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .scale(logoScale.value)
                        .shadow(elevation = 20.dp, shape = CircleShape, spotColor = Color(0xFF5D1000))
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(BorderStroke(3.5.dp, Color.White), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.playstore_icon_512),
                        contentDescription = "Recipe Studio Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App Name
            Text(
                text = "Recipe Studio",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Premium Chip Tagline
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)), RoundedCornerShape(50.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "✨ SMART KITCHEN ASSISTANT ✨",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.4.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle
            Text(
                text = "Cook Smart • Live Delicious",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.92f),
                letterSpacing = 0.6.sp
            )

            Spacer(modifier = Modifier.height(56.dp))

            // Modern 3-Dot Wave Loading Animation
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .offset(y = dot1Offset.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .offset(y = dot2Offset.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .offset(y = dot3Offset.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic background pre-loading status
            Text(
                text = if (isLoading) "Preparing your recipes..." else "Ready to cook! ✨",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 0.4.sp
            )
        }

        // --- Bottom Brand Footer ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .alpha(contentAlpha.value)
        ) {
            Text(
                text = "Crafted with ❤️ for Food Lovers",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 0.4.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Version 1.0 • Offline-First & Cloud Sync",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.60f)
            )
        }
    }
}
