package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Animation States
    var animatedScale by remember { mutableStateOf(0.5f) }
    var logoAlpha by remember { mutableStateOf(0f) }
    var textAlpha by remember { mutableStateOf(0f) }
    var currentStepIndex by remember { mutableStateOf(0) }

    val bootstrapSteps = listOf(
        "Warming up local caching engines...",
        "Configuring secure order token pipelines...",
        "Securing client database session...",
        "Loading gourmet recommended menus...",
        "Ready to feast!"
    )

    // Run entrance and progress simulation
    LaunchedEffect(Unit) {
        // Logo bounce animation
        animate(
            initialValue = 0.5f,
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) { value, _ ->
            animatedScale = value
        }
    }

    LaunchedEffect(Unit) {
        // Fades for Logo and labels
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing)
        ) { value, _ ->
            logoAlpha = value
        }
        delay(300)
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing)
        ) { value, _ ->
            textAlpha = value
        }
    }

    LaunchedEffect(Unit) {
        // Simulate bootstrap steps
        for (i in bootstrapSteps.indices) {
            currentStepIndex = i
            delay(500) // 500ms per high-tech diagnostic step
        }
        delay(400) // brief beat at the end for "Ready to feast!"
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E293B),
                        DarkBackground
                    )
                )
            )
            .testTag("app_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Elegant glowing circular container for logo icon
            Box(
                modifier = Modifier
                    .scale(animatedScale)
                    .alpha(logoAlpha)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PrimaryOrange,
                                Color(0xFFFF7A45)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeliveryDining,
                    contentDescription = "BiteSwift Logo",
                    tint = Color.White,
                    modifier = Modifier.size(68.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Brand Header Text
            Text(
                text = "BiteSwift",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier
                    .alpha(textAlpha)
                    .scale(if (textAlpha > 0f) 1f else 0.9f)
            )

            // Stylized tagline
            Text(
                text = "Feast Instantly • Live Swiftly",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = SecondaryGold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha)
                    .padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Loader component and step details
            AnimatedContent(
                targetState = currentStepIndex,
                transitionSpec = {
                    (slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut())
                        .using(SizeTransform(clip = false))
                },
                label = "step_step"
            ) { step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = bootstrapSteps[step],
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
