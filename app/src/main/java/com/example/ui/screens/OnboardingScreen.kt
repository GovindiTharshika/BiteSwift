package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import kotlinx.coroutines.launch

data class OnboardingSlide(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val emoji: String,
    val badgeText: String,
    val bgColors: List<Color>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val slides = listOf(
        OnboardingSlide(
            "Feast Instantly",
            "Satisfy your hunger with gourmet meals delivered straight from your favorite local dining hotspots with unmatched speed.",
            Icons.Default.Fastfood,
            "🍔",
            "PREMIUM PARTNERS",
            listOf(Color(0xFFFFF3F1), Color(0xFFFFCCBC))
        ),
        OnboardingSlide(
            "Crave & Customize",
            "Complete control over your toppings, portions, and size settings. Tailor your dishes precisely how you like them.",
            Icons.Default.MenuBook,
            "🍕",
            "CRAFTED FOR YOU",
            listOf(Color(0xFFFFFDF0), Color(0xFFFFECB3))
        ),
        OnboardingSlide(
            "Active Tracking",
            "Observe your active order's journey from kitchen preparation to your doorstep via real-time GPS simulations.",
            Icons.Default.DeliveryDining,
            "⚡",
            "REAL-TIME RADAR",
            listOf(Color(0xFFE8F8EE), Color(0xFFC8E6C9))
        )
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val coroutineScope = rememberCoroutineScope()
    val isDark = isSystemInDarkTheme()

    // Dynamic infinite pulsing animation for a glowing decorative background element
    val infiniteTransition = rememberInfiniteTransition(label = "glowPulse")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_screen")
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val slide = slides[page]
            
            // Resolve background gradients elegantly according to Dark or Light themes
            val resolvedBgColors = if (isDark) {
                listOf(
                    when (page) {
                        0 -> Color(0xFF33140C)
                        1 -> Color(0xFF2C2007)
                        else -> Color(0xFF0C2415)
                    },
                    MaterialTheme.colorScheme.background
                )
            } else {
                listOf(
                    slide.bgColors[0],
                    slide.bgColors[1],
                    MaterialTheme.colorScheme.background
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(resolvedBgColors))
                    .padding(24.dp)
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large stylized visual container with pulsing background rings
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .scale(ambientPulse),
                    contentAlignment = Alignment.Center
                ) {
                    // Decorative pulsing vector rings
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                drawCircle(
                                    color = if (isDark) Color.White.copy(alpha = 0.04f) else PrimaryOrange.copy(alpha = 0.05f),
                                    radius = size.minDimension / 2f
                                )
                                drawCircle(
                                    color = if (isDark) Color.White.copy(alpha = 0.02f) else PrimaryOrange.copy(alpha = 0.02f),
                                    radius = size.minDimension / 1.7f
                                )
                            }
                    )

                    // Main Overlay Card
                    Card(
                        modifier = Modifier
                            .size(170.dp)
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(36.dp)
                            ),
                        shape = RoundedCornerShape(36.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF1E293B) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = slide.emoji, 
                                    fontSize = 68.sp,
                                    modifier = Modifier.animateContentSize()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PrimaryOrange.copy(alpha = 0.1f))
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Floating micro-badge target tag
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-10).dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = slide.badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SecondaryGold,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // High-End Display Headers
                Text(
                    text = slide.title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Clean descriptive body
                Text(
                    text = slide.description,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }

        // Top Skip Button with neat semi-transparent pill base
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Button(
                onClick = onFinished,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f),
                    contentColor = PrimaryOrange
                ),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.testTag("onboarding_skip")
            ) {
                Text(
                    text = "Skip", 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Bottom Controls area
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Spring-Loaded Active Indicator Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val isActive = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isActive) 28.dp else 8.dp, 
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "dotWidth"
                    )
                    val color = if (isActive) PrimaryOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Action Button
            Button(
                onClick = {
                    if (pagerState.currentPage == slides.size - 1) {
                        onFinished()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_next"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(18.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (pagerState.currentPage == slides.size - 1) "GET STARTED" else "CONTINUE",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
